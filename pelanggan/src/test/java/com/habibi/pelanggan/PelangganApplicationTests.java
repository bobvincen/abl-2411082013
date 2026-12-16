package com.habibi.pelanggan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.habibi.pelanggan.command.PelangganCommandService;
import com.habibi.pelanggan.config.PelangganRabbitMQConfig;
import com.habibi.pelanggan.entity.Pelanggan;
import com.habibi.pelanggan.event.PelangganSyncEvent;
import com.habibi.pelanggan.query.PelangganEventHandler;
import com.habibi.pelanggan.query.PelangganQueryService;
import com.habibi.pelanggan.query.entity.PelangganRead;

@SpringBootTest(properties = {
    "spring.rabbitmq.listener.simple.auto-startup=false",
    "eureka.client.enabled=false"
})
class PelangganApplicationTests {

    @Autowired
    private PelangganCommandService pelangganCommandService;

    @Autowired
    private PelangganQueryService pelangganQueryService;

    @Autowired
    private PelangganEventHandler pelangganEventHandler;

    @MockitoBean
    private RabbitTemplate rabbitTemplate;

    @Test
    void testCqrsWriteSyncAndReadFlow() {
        Pelanggan p = new Pelanggan();
        p.setNama("Habibi");
        p.setEmail("habibi@example.com");
        p.setNoHp("081234567890");
        p.setAlamat("Padang");

        Pelanggan saved = pelangganCommandService.savePelanggan(p);
        assertThat(saved.getId()).isNotNull();
        assertThat(pelangganQueryService.findPelangganById(saved.getId())).isNull();

        ArgumentCaptor<PelangganSyncEvent> captor = ArgumentCaptor.forClass(PelangganSyncEvent.class);
        verify(rabbitTemplate).convertAndSend(eq(PelangganRabbitMQConfig.QUEUE_NAME), captor.capture());

        pelangganEventHandler.handlePelangganSync(captor.getValue());

        PelangganRead read = pelangganQueryService.findPelangganById(saved.getId());
        assertThat(read).isNotNull();
        assertThat(read.getEmail()).isEqualTo("habibi@example.com");

        // Update
        Pelanggan updateReq = new Pelanggan();
        updateReq.setNama("Habibi Updated");
        updateReq.setEmail("habibi.new@example.com");
        updateReq.setNoHp("0899999999");
        updateReq.setAlamat("Jakarta");
        Pelanggan updated = pelangganCommandService.updatePelanggan(saved.getId(), updateReq);
        pelangganEventHandler.handlePelangganSync(
            new PelangganSyncEvent(PelangganSyncEvent.ActionType.UPDATE, updated.getId(), updated)
        );
        assertThat(pelangganQueryService.findPelangganById(saved.getId()).getNama()).isEqualTo("Habibi Updated");

        // Delete
        pelangganCommandService.deletePelanggan(saved.getId());
        pelangganEventHandler.handlePelangganSync(
            new PelangganSyncEvent(PelangganSyncEvent.ActionType.DELETE, saved.getId(), null)
        );
        assertThat(pelangganQueryService.findPelangganById(saved.getId())).isNull();
    }
}
