package com.habibi.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.habibi.product.command.ProductCommandService;
import com.habibi.product.config.ProductRabbitMQConfig;
import com.habibi.product.entity.JenisProduk;
import com.habibi.product.entity.Produk;
import com.habibi.product.event.ProductSyncEvent;
import com.habibi.product.query.ProductEventHandler;
import com.habibi.product.query.ProductQueryService;
import com.habibi.product.query.entity.ProdukRead;

@SpringBootTest(properties = {
    "spring.rabbitmq.listener.simple.auto-startup=false",
    "eureka.client.enabled=false"
})
class ProductApplicationTests {

    @Autowired
    private ProductCommandService productCommandService;

    @Autowired
    private ProductQueryService productQueryService;

    @Autowired
    private ProductEventHandler productEventHandler;

    @MockitoBean
    private RabbitTemplate rabbitTemplate;

    @Test
    void testCqrsWriteSyncAndReadFlow() {
        JenisProduk jenis = new JenisProduk(null, "Elektronik");
        JenisProduk savedJenis = productCommandService.saveJenisProduk(jenis);
        assertThat(savedJenis.getId()).isNotNull();

        ArgumentCaptor<ProductSyncEvent> captor = ArgumentCaptor.forClass(ProductSyncEvent.class);
        verify(rabbitTemplate).convertAndSend(eq(ProductRabbitMQConfig.QUEUE_NAME), captor.capture());
        productEventHandler.handleProductSync(captor.getValue());

        assertThat(productQueryService.getJenisProdukById(savedJenis.getId())).isNotNull();

        Produk produk = new Produk(null, "Laptop", 12000000.0, "RAM 16GB", savedJenis.getId());
        Produk savedProduk = productCommandService.saveProduk(produk);

        // Before sync, Read DB does not have the product
        assertThat(productQueryService.getProdukById(savedProduk.getId())).isNull();

        // Simulate RabbitMQ delivery to EventHandler
        productEventHandler.handleProductSync(
            ProductSyncEvent.forProduct(ProductSyncEvent.ActionType.CREATE, savedProduk.getId(), savedProduk)
        );

        ProdukRead readProduk = productQueryService.getProdukById(savedProduk.getId());
        assertThat(readProduk).isNotNull();
        assertThat(readProduk.getNama()).isEqualTo("Laptop");
        assertThat(productQueryService.getAllBarangByIdJenis(savedJenis.getId())).hasSize(1);

        // Update & Sync
        Produk updateReq = new Produk(null, "Laptop Pro", 15000000.0, "RAM 32GB", savedJenis.getId());
        Produk updated = productCommandService.updateProduk(savedProduk.getId(), updateReq);
        productEventHandler.handleProductSync(
            ProductSyncEvent.forProduct(ProductSyncEvent.ActionType.UPDATE, updated.getId(), updated)
        );
        assertThat(productQueryService.getProdukById(savedProduk.getId()).getNama()).isEqualTo("Laptop Pro");

        // Delete & Sync
        productCommandService.deleteProduk(savedProduk.getId());
        productEventHandler.handleProductSync(
            ProductSyncEvent.forProduct(ProductSyncEvent.ActionType.DELETE, savedProduk.getId(), null)
        );
        assertThat(productQueryService.getProdukById(savedProduk.getId())).isNull();
    }
}
