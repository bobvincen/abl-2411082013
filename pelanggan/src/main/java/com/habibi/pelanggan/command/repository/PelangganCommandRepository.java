package com.habibi.pelanggan.command.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.habibi.pelanggan.entity.Pelanggan;

@Repository
public interface PelangganCommandRepository extends JpaRepository<Pelanggan, Long> {
}

