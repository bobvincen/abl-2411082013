package com.habibi.pelanggan.event;

import java.io.Serializable;

import com.habibi.pelanggan.entity.Pelanggan;

public class PelangganSyncEvent implements Serializable {

    public enum ActionType {
        CREATE, UPDATE, DELETE
    }

    private ActionType action;
    private Long id;
    private Pelanggan pelanggan;

    public PelangganSyncEvent() {
    }

    public PelangganSyncEvent(ActionType action, Long id, Pelanggan pelanggan) {
        this.action = action;
        this.id = id;
        this.pelanggan = pelanggan;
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

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        this.pelanggan = pelanggan;
    }
}

