package com.habibi.pelanggan.query.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pelanggan")
public class PelangganRead {
    @Id
    private Long id;
    private String nama;
    private String email;
    private String noHp;
    private String alamat;

    public PelangganRead() {
    }

    public PelangganRead(Long id, String nama, String email, String noHp, String alamat) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.noHp = noHp;
        this.alamat = alamat;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }
}

