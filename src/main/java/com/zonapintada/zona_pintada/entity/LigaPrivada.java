package com.zonapintada.zona_pintada.entity;

import com.zonapintada.zona_pintada.enums.ModoPuntajeLiga;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "liga_privada")
public class LigaPrivada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "codigo_invitacion", nullable = false, unique = true, length = 12)
    private String codigoInvitacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creador_usuario_id", nullable = false)
    private Usuario creador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "temporada_id", nullable = false)
    private Temporada temporada;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "modo_puntaje", nullable = false, columnDefinition = "modo_puntaje_liga")
    private ModoPuntajeLiga modoPuntaje;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "semana_inicio_id")
    private SemanaCompetencia semanaInicio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "semana_fin_id")
    private SemanaCompetencia semanaFin;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public LigaPrivada() {
    }

    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCodigoInvitacion() {
        return codigoInvitacion;
    }

    public void setCodigoInvitacion(String codigoInvitacion) {
        this.codigoInvitacion = codigoInvitacion;
    }

    public Usuario getCreador() {
        return creador;
    }

    public void setCreador(Usuario creador) {
        this.creador = creador;
    }

    public Temporada getTemporada() {
        return temporada;
    }

    public void setTemporada(Temporada temporada) {
        this.temporada = temporada;
    }

    public ModoPuntajeLiga getModoPuntaje() {
        return modoPuntaje;
    }

    public void setModoPuntaje(ModoPuntajeLiga modoPuntaje) {
        this.modoPuntaje = modoPuntaje;
    }

    public SemanaCompetencia getSemanaInicio() {
        return semanaInicio;
    }

    public void setSemanaInicio(SemanaCompetencia semanaInicio) {
        this.semanaInicio = semanaInicio;
    }

    public SemanaCompetencia getSemanaFin() {
        return semanaFin;
    }

    public void setSemanaFin(SemanaCompetencia semanaFin) {
        this.semanaFin = semanaFin;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}