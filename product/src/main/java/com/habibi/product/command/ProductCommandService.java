package com.habibi.product.command;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.habibi.product.command.repository.JenisProdukCommandRepository;
import com.habibi.product.command.repository.ProductCommandRepository;
import com.habibi.product.config.ProductRabbitMQConfig;
import com.habibi.product.entity.JenisProduk;
import com.habibi.product.entity.Produk;
import com.habibi.product.event.ProductSyncEvent;

@Service
@Transactional("writeTransactionManager")
public class ProductCommandService {

    @Autowired
    private ProductCommandRepository productCommandRepository;

    @Autowired
    private JenisProdukCommandRepository jenisProdukCommandRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public Produk saveProduk(Produk produk) {
        produk.setId(null);
        Produk saved = productCommandRepository.save(produk);
        publishSyncEvent(ProductSyncEvent.forProduct(ProductSyncEvent.ActionType.CREATE, saved.getId(), saved));
        return saved;
    }

    public Produk updateProduk(Long id, Produk produk) {
        Produk existing = productCommandRepository.findById(id).orElse(null);
        if (existing != null) {
            existing.setNama(produk.getNama());
            existing.setHarga(produk.getHarga());
            existing.setDeskripsi(produk.getDeskripsi());
            existing.setIdJenis(produk.getIdJenis());
            Produk updated = productCommandRepository.save(existing);
            publishSyncEvent(ProductSyncEvent.forProduct(ProductSyncEvent.ActionType.UPDATE, updated.getId(), updated));
            return updated;
        }
        return null;
    }

    public void deleteProduk(Long id) {
        productCommandRepository.deleteById(id);
        publishSyncEvent(ProductSyncEvent.forProduct(ProductSyncEvent.ActionType.DELETE, id, null));
    }

    public JenisProduk saveJenisProduk(JenisProduk jenisProduk) {
        jenisProduk.setId(null);
        JenisProduk saved = jenisProdukCommandRepository.save(jenisProduk);
        publishSyncEvent(ProductSyncEvent.forJenisProduk(ProductSyncEvent.ActionType.CREATE, saved.getId(), saved));
        return saved;
    }

    public JenisProduk updateJenisProduk(Long id, JenisProduk jenisProduk) {
        JenisProduk existing = jenisProdukCommandRepository.findById(id).orElse(null);
        if (existing != null) {
            existing.setJenis(jenisProduk.getJenis());
            JenisProduk updated = jenisProdukCommandRepository.save(existing);
            publishSyncEvent(ProductSyncEvent.forJenisProduk(ProductSyncEvent.ActionType.UPDATE, updated.getId(), updated));
            return updated;
        }
        return null;
    }

    public void deleteJenisProduk(Long id) {
        jenisProdukCommandRepository.deleteById(id);
        publishSyncEvent(ProductSyncEvent.forJenisProduk(ProductSyncEvent.ActionType.DELETE, id, null));
    }

    private void publishSyncEvent(ProductSyncEvent event) {
        try {
            rabbitTemplate.convertAndSend(ProductRabbitMQConfig.QUEUE_NAME, event);
            System.out.println("[Product CQRS Write-DB] Kirim event " + event.getAction() + " (" + event.getTargetType() + ") ID=" + event.getId());
        } catch (Exception e) {
            System.err.println("[Product CQRS Write-DB] Gagal mengirim event ke RabbitMQ: " + e.getMessage());
        }
    }
}

