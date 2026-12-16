package com.habibi.order.query;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.habibi.order.config.RabbitMQConfig;
import com.habibi.order.event.OrderSyncEvent;
import com.habibi.order.query.entity.OrderRead;
import com.habibi.order.query.repository.OrderQueryRepository;

@Component
public class OrderEventHandler {

    @Autowired
    private OrderQueryRepository orderQueryRepository;

    @RabbitListener(queues = RabbitMQConfig.SYNC_QUEUE_NAME, containerFactory = "syncRabbitListenerContainerFactory")
    @Transactional("readTransactionManager")
    public void handleOrderSync(OrderSyncEvent event) {
        System.out.println("[Order CQRS Read-DB Sync] Event diterima: Action="
                + event.getAction() + ", ID=" + event.getId());

        if (event.getAction() == OrderSyncEvent.ActionType.DELETE) {
            if (event.getId() != null && orderQueryRepository.existsById(event.getId())) {
                orderQueryRepository.deleteById(event.getId());
            }
            return;
        }

        OrderRead readModel = new OrderRead(
            event.getId(),
            event.getProdukId(),
            event.getPelangganId(),
            event.getTglTrans(),
            event.getJumlah(),
            event.getTotal()
        );
        orderQueryRepository.save(readModel);
    }
}

