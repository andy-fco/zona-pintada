package com.zonapintada.zona_pintada.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "liga_privada_miembro")
@IdClass(LigaPrivadaMiembroId.class)
public class LigaPrivadaMiembro {

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "liga_privada_id", nullable = false)
    private LigaPrivada ligaPrivada;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipo_fantasy_id", nullable = false)
    private EquipoFantasy equipoFantasy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "temporada_id", nullable = false)
    private Temporada temporada;

    @CreationTimestamp
    @Column(name = "fecha_union", nullable = false, updatable = false)
    private Instant fechaUnion;

    public LigaPrivadaMiembro() {
    }

    public LigaPrivada getLigaPrivada() {
        return ligaPrivada;
    }

    public void setLigaPrivada(LigaPrivada ligaPrivada) {
        this.ligaPrivada = ligaPrivada;
    }

    public EquipoFantasy getEquipoFantasy() {
        return equipoFantasy;
    }

    public void setEquipoFantasy(EquipoFantasy equipoFantasy) {
        this.equipoFantasy = equipoFantasy;
    }

    public Temporada getTemporada() {
        return temporada;
    }

    public void setTemporada(Temporada temporada) {
        this.temporada = temporada;
    }

    public Instant getFechaUnion() {
        return fechaUnion;
    }
}