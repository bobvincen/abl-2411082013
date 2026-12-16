package com.habibi.product.query.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "jenis_produk")
public class JenisProdukRead {
    @Id
    private Long id;
    private String jenis;

    public JenisProdukRead() {
    }

    public JenisProdukRead(Long id, String jenis) {
        this.id = id;
        this.jenis = jenis;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }
}

