package com.habibi.order.event;

import java.io.Serializable;
import java.util.Date;

public class OrderSyncEvent implements Serializable {

    public enum ActionType {
        CREATE, UPDATE, DELETE
    }

    private ActionType action;
    private Long id;
    private Long produkId;
    private Long pelangganId;
    private Date tglTrans;
    private int jumlah;
    private double total;

    public OrderSyncEvent() {
    }

    public OrderSyncEvent(ActionType action, Long id, Long produkId, Long pelangganId, Date tglTrans, int jumlah, double total) {
        this.action = action;
        this.id = id;
        this.produkId = produkId;
        this.pelangganId = pelangganId;
        this.tglTrans = tglTrans;
        this.jumlah = jumlah;
        this.total = total;
    }

    public ActionType getAction() {
        return action;
    }

    public void setAction(ActionType action) {
        this.action = action;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProdukId() {
        return produkId;
    }

    public void setProdukId(Long produkId) {
        this.produkId = produkId;
    }

    public Long getPelangganId() {
        return pelangganId;
    }

    public void setPelangganId(Long pelangganId) {
        this.pelangganId = pelangganId;
    }

    public Date getTglTrans() {
        return tglTrans;
    }

    public void setTglTrans(Date tglTrans) {
        this.tglTrans = tglTrans;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }
}

