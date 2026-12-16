package com.habibi.pelanggan.query;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.habibi.pelanggan.config.PelangganRabbitMQConfig;
import com.habibi.pelanggan.entity.Pelanggan;
import com.habibi.pelanggan.event.PelangganSyncEvent;
import com.habibi.pelanggan.query.entity.PelangganRead;
import com.habibi.pelanggan.query.repository.PelangganQueryRepository;

@Component
public class PelangganEventHandler {

    @Autowired
    private PelangganQueryRepository pelangganQueryRepository;

    @RabbitListener(queues = PelangganRabbitMQConfig.QUEUE_NAME)
    @Transactional("readTransactionManager")
    public void handlePelangganSync(PelangganSyncEvent event) {
        System.out.println("[Pelanggan CQRS Read-DB Sync] Event diterima: Action="
                + event.getAction() + ", ID=" + event.getId());

        if (event.getAction() == PelangganSyncEvent.ActionType.DELETE) {
            if (event.getId() != null && pelangganQueryRepository.existsById(event.getId())) {
                pelangganQueryRepository.deleteById(event.getId());
            }
            return;
        }

        Pelanggan p = event.getPelanggan();
        if (p != null) {
            PelangganRead readModel = new PelangganRead(
                p.getId(), p.getNama(), p.getEmail(), p.getNoHp(), p.getAlamat()
            );
            pelangganQueryRepository.save(readModel);
        }
    }
}

