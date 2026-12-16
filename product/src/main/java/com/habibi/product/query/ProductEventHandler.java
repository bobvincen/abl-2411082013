package com.habibi.product.query;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.habibi.product.config.ProductRabbitMQConfig;
import com.habibi.product.entity.JenisProduk;
import com.habibi.product.entity.Produk;
import com.habibi.product.event.ProductSyncEvent;
import com.habibi.product.query.entity.JenisProdukRead;
import com.habibi.product.query.entity.ProdukRead;
import com.habibi.product.query.repository.JenisProdukQueryRepository;
import com.habibi.product.query.repository.ProductQueryRepository;

@Component
public class ProductEventHandler {

    @Autowired
    private ProductQueryRepository productQueryRepository;

    @Autowired
    private JenisProdukQueryRepository jenisProdukQueryRepository;

    @RabbitListener(queues = ProductRabbitMQConfig.QUEUE_NAME)
    @Transactional("readTransactionManager")
    public void handleProductSync(ProductSyncEvent event) {
        System.out.println("[Product CQRS Read-DB Sync] Event diterima: Action="
                + event.getAction() + ", Target=" + event.getTargetType() + ", ID=" + event.getId());

        if (event.getTargetType() == ProductSyncEvent.TargetType.PRODUCT) {
            handleProduct(event);
        } else if (event.getTargetType() == ProductSyncEvent.TargetType.JENIS_PRODUCT) {
            handleJenisProduk(event);
        }
    }

    private void handleProduct(ProductSyncEvent event) {
        if (event.getAction() == ProductSyncEvent.ActionType.DELETE) {
            if (event.getId() != null && productQueryRepository.existsById(event.getId())) {
                productQueryRepository.deleteById(event.getId());
            }
            return;
        }
        Produk p = event.getProduk();
        if (p != null) {
            ProdukRead readModel = new ProdukRead(p.getId(), p.getNama(), p.getHarga(), p.getDeskripsi(), p.getIdJenis());
            productQueryRepository.save(readModel);
        }
    }

    private void handleJenisProduk(ProductSyncEvent event) {
        if (event.getAction() == ProductSyncEvent.ActionType.DELETE) {
            if (event.getId() != null && jenisProdukQueryRepository.existsById(event.getId())) {
                jenisProdukQueryRepository.deleteById(event.getId());
            }
            return;
        }
        JenisProduk jp = event.getJenisProduk();
        if (jp != null) {
            JenisProdukRead readModel = new JenisProdukRead(jp.getId(), jp.getJenis());
            jenisProdukQueryRepository.save(readModel);
        }
    }
}

