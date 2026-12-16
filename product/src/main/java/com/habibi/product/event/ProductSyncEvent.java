package com.habibi.product.event;

import java.io.Serializable;

import com.habibi.product.entity.JenisProduk;
import com.habibi.product.entity.Produk;

public class ProductSyncEvent implements Serializable {

    public enum ActionType {
        CREATE, UPDATE, DELETE
    }

    public enum TargetType {
        PRODUCT, JENIS_PRODUCT
    }

    private ActionType action;
    private TargetType targetType;
    private Long id;
    private Produk produk;
    private JenisProduk jenisProduk;

    public ProductSyncEvent() {
    }

    public ProductSyncEvent(ActionType action, TargetType targetType, Long id, Produk produk, JenisProduk jenisProduk) {
        this.action = action;
        this.targetType = targetType;
        this.id = id;
        this.produk = produk;
        this.jenisProduk = jenisProduk;
    }

    public static ProductSyncEvent forProduct(ActionType action, Long id, Produk produk) {
        return new ProductSyncEvent(action, TargetType.PRODUCT, id, produk, null);
    }

    public static ProductSyncEvent forJenisProduk(ActionType action, Long id, JenisProduk jenisProduk) {
        return new ProductSyncEvent(action, TargetType.JENIS_PRODUCT, id, null, jenisProduk);
    }

    public ActionType getAction() {
        return action;
    }

    public void setAction(ActionType action) {
        this.action = action;
    }

    public TargetType getTargetType() {
        return targetType;
    }

    public void setTargetType(TargetType targetType) {
        this.targetType = targetType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Produk getProduk() {
        return produk;
    }

    public void setProduk(Produk produk) {
        this.produk = produk;
    }

    public JenisProduk getJenisProduk() {
        return jenisProduk;
    }

    public void setJenisProduk(JenisProduk jenisProduk) {
        this.jenisProduk = jenisProduk;
    }
}

