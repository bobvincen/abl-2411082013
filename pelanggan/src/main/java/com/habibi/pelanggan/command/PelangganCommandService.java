package com.habibi.pelanggan.command;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.habibi.pelanggan.command.repository.PelangganCommandRepository;
import com.habibi.pelanggan.config.PelangganRabbitMQConfig;
import com.habibi.pelanggan.entity.Pelanggan;
import com.habibi.pelanggan.event.PelangganSyncEvent;

@Service
@Transactional("writeTransactionManager")
public class PelangganCommandService {

    @Autowired
    private PelangganCommandRepository pelangganCommandRepository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public Pelanggan savePelanggan(Pelanggan pelanggan) {
        pelanggan.setId(null);
        Pelanggan saved = pelangganCommandRepository.save(pelanggan);
        publishSyncEvent(new PelangganSyncEvent(PelangganSyncEvent.ActionType.CREATE, saved.getId(), saved));
        return saved;
    }

    public Pelanggan updatePelanggan(Long id, Pelanggan pelanggan) {
        Pelanggan existing = pelangganCommandRepository.findById(id).orElse(null);
        if (existing != null) {
            existing.setNama(pelanggan.getNama());
            existing.setEmail(pelanggan.getEmail());
            existing.setNoHp(pelanggan.getNoHp());
            existing.setAlamat(pelanggan.getAlamat());
            Pelanggan updated = pelangganCommandRepository.save(existing);
            publishSyncEvent(new PelangganSyncEvent(PelangganSyncEvent.ActionType.UPDATE, updated.getId(), updated));
            return updated;
        }
        return null;
    }

    public void deletePelanggan(Long id) {
        pelangganCommandRepository.deleteById(id);
        publishSyncEvent(new PelangganSyncEvent(PelangganSyncEvent.ActionType.DELETE, id, null));
    }

    private void publishSyncEvent(PelangganSyncEvent event) {
        try {
            rabbitTemplate.convertAndSend(PelangganRabbitMQConfig.QUEUE_NAME, event);
            System.out.println("[Pelanggan CQRS Write-DB] Kirim event " + event.getAction() + " ID=" + event.getId());
        } catch (Exception e) {
            System.err.println("[Pelanggan CQRS Write-DB] Gagal mengirim event ke RabbitMQ: " + e.getMessage());
        }
    }
}

