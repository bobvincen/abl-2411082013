package com.habibi.pelanggan.query.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.habibi.pelanggan.query.entity.PelangganRead;

@Repository
public interface PelangganQueryRepository extends JpaRepository<PelangganRead, Long> {
}

