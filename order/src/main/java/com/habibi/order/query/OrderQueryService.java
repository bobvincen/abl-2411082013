package com.habibi.order.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.habibi.order.query.entity.OrderRead;
import com.habibi.order.query.repository.OrderQueryRepository;

@Service
@Transactional(value = "readTransactionManager", readOnly = true)
public class OrderQueryService {

    @Autowired
    private OrderQueryRepository orderQueryRepository;

    public List<OrderRead> getAllOrder() {
        return orderQueryRepository.findAll();
    }

    public OrderRead getOrderById(Long id) {
        return orderQueryRepository.findById(id).orElse(null);
    }
}

