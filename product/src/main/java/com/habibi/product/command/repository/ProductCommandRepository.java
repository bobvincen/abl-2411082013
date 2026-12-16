package com.habibi.product.command.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.habibi.product.entity.Produk;

@Repository
public interface ProductCommandRepository extends JpaRepository<Produk, Long> {
}

