package com.habibi.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import com.habibi.order.Entity.Order;
import com.habibi.order.command.OrderCommandService;
import com.habibi.order.config.RabbitMQConfig;
import com.habibi.order.event.OrderSyncEvent;
import com.habibi.order.query.OrderEventHandler;
import com.habibi.order.query.OrderQueryService;
import com.habibi.order.query.entity.OrderRead;
import com.habibi.order.vo.OrderVO;
import com.habibi.order.vo.PelangganVO;
import com.habibi.order.vo.ProdukVO;

@SpringBootTest(properties = {
    "spring.rabbitmq.listener.simple.auto-startup=false",
    "eureka.client.enabled=false"
})
class OrderApplicationTests {

    @MockitoSpyBean
    private OrderCommandService orderCommandService;

    @Autowired
    private OrderQueryService orderQueryService;

    @Autowired
    private OrderEventHandler orderEventHandler;

    @MockitoBean(name = "rabbitTemplate")
    private RabbitTemplate rabbitTemplate;

    @MockitoBean(name = "syncRabbitTemplate")
    private RabbitTemplate syncRabbitTemplate;

    @Test
    void testCqrsOrderWriteSyncEmailAndReadFlow() {
        PelangganVO pelangganVO = new PelangganVO();
        pelangganVO.setId(1L);
        pelangganVO.setNama("Habibi");
        pelangganVO.setEmail("customer@example.com");
        pelangganVO.setNoHp("0812345");
        pelangganVO.setAlamat("Padang");

        ProdukVO produkVO = new ProdukVO();
        produkVO.setId(1L);
        produkVO.setNama("Laptop");
        produkVO.setHarga(10000000.0);

        doReturn(pelangganVO).when(orderCommandService).getPelanggan(1L);
        doReturn(produkVO).when(orderCommandService).getProduk(1L);

        Order order = new Order();
        order.setPelanggan_id(1L);
        order.setProduk_id(1L);
        order.setJumlah(2);

        OrderVO savedVO = orderCommandService.saveOrder(order);
        assertThat(savedVO.getId()).isNotNull();
        assertThat(savedVO.getTotal()).isEqualTo(20000000.0);

        // Read DB should not have it before sync event is handled
        assertThat(orderQueryService.getOrderById(savedVO.getId())).isNull();

        // Verify sync event and email notification were sent
        ArgumentCaptor<OrderSyncEvent> syncCaptor = ArgumentCaptor.forClass(OrderSyncEvent.class);
        verify(syncRabbitTemplate).convertAndSend(eq(RabbitMQConfig.SYNC_QUEUE_NAME), syncCaptor.capture());

        ArgumentCaptor<String> emailCaptor = ArgumentCaptor.forClass(String.class);
        verify(rabbitTemplate).convertAndSend(eq(RabbitMQConfig.QUEUE_NAME), emailCaptor.capture());
        assertThat(emailCaptor.getValue()).contains("EMAIL_TUJUAN:customer@example.com");

        // Simulate RabbitMQ sync delivery to Read DB
        orderEventHandler.handleOrderSync(syncCaptor.getValue());

        OrderRead readOrder = orderQueryService.getOrderById(savedVO.getId());
        assertThat(readOrder).isNotNull();
        assertThat(readOrder.getTotal()).isEqualTo(20000000.0);

        // Delete & Sync
        orderCommandService.deleteOrder(savedVO.getId());
        orderEventHandler.handleOrderSync(
            new OrderSyncEvent(OrderSyncEvent.ActionType.DELETE, savedVO.getId(), null, null, null, 0, 0.0)
        );
        assertThat(orderQueryService.getOrderById(savedVO.getId())).isNull();
    }
}
