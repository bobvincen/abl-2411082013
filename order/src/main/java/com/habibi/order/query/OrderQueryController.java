package com.habibi.order.query;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.habibi.order.query.entity.OrderRead;

@RestController
@RequestMapping("api/order")
public class OrderQueryController {

    @Autowired
    private OrderQueryService orderQueryService;

    @GetMapping
    public List<OrderRead> getAllOrder() {
        return orderQueryService.getAllOrder();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderRead> getOrderById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(orderQueryService.getOrderById(id));
    }
}

