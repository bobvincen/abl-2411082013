package com.habibi.product.query.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.habibi.product.query.entity.ProdukRead;

@Repository
public interface ProductQueryRepository extends JpaRepository<ProdukRead, Long> {
    @Query(value = "SELECT * FROM produk WHERE idjenis = :idjenis", nativeQuery = true)
    List<ProdukRead> getAllBarangByIdJenis(@Param("idjenis") Long idjenis);
}

