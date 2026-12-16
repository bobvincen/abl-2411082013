package com.habibi.order.query.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.habibi.order.query.entity.OrderRead;

@Repository
public interface OrderQueryRepository extends JpaRepository<OrderRead, Long> {

    @Query(value = "SELECT * FROM orders WHERE id = :id", nativeQuery = true)
    List<OrderRead> getOrderById(@Param("id") Long id);
}

