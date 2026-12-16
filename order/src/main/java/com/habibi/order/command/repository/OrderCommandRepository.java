package com.habibi.order.command.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.habibi.order.Entity.Order;

@Repository
public interface OrderCommandRepository extends JpaRepository<Order, Long> {
}

