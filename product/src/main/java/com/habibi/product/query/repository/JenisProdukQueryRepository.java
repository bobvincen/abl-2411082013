package com.habibi.product.query.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.habibi.product.query.entity.JenisProdukRead;

@Repository
public interface JenisProdukQueryRepository extends JpaRepository<JenisProdukRead, Long> {
}

