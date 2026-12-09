package com.zonapintada.zona_pintada.entity;

import java.io.Serializable;
import java.util.Objects;

public class LigaPrivadaMiembroId implements Serializable {

    private Integer ligaPrivada;
    private Integer equipoFantasy;

    public LigaPrivadaMiembroId() {
    }

    public LigaPrivadaMiembroId(Integer ligaPrivada, Integer equipoFantasy) {
        this.ligaPrivada = ligaPrivada;
        this.equipoFantasy = equipoFantasy;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LigaPrivadaMiembroId that)) return false;

        return Objects.equals(ligaPrivada, that.ligaPrivada)
                && Objects.equals(equipoFantasy, that.equipoFantasy);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ligaPrivada, equipoFantasy);
    }
}