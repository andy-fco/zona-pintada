package com.zonapintada.zona_pintada.dto;

import com.zonapintada.zona_pintada.entity.LigaPrivada;
import com.zonapintada.zona_pintada.enums.ModoPuntajeLiga;

import java.time.Instant;

public class LigaPrivadaResponse {

    private final Integer id;
    private final String nombre;
    private final String codigoInvitacion;
    private final Integer creadorUsuarioId;
    private final String creadorUsuario;
    private final Integer temporadaId;
    private final ModoPuntajeLiga modoPuntaje;
    private final Integer semanaInicioNumero;
    private final Integer semanaFinNumero;
    private final Long cantidadMiembros;
    private final Instant createdAt;

    public LigaPrivadaResponse(
            Integer id,
            String nombre,
            String codigoInvitacion,
            Integer creadorUsuarioId,
            String creadorUsuario,
            Integer temporadaId,
            ModoPuntajeLiga modoPuntaje,
            Integer semanaInicioNumero,
            Integer semanaFinNumero,
            Long cantidadMiembros,
            Instant createdAt
    ) {
        this.id = id;
        this.nombre = nombre;
        this.codigoInvitacion = codigoInvitacion;
        this.creadorUsuarioId = creadorUsuarioId;
        this.creadorUsuario = creadorUsuario;
        this.temporadaId = temporadaId;
        this.modoPuntaje = modoPuntaje;
        this.semanaInicioNumero = semanaInicioNumero;
        this.semanaFinNumero = semanaFinNumero;
        this.cantidadMiembros = cantidadMiembros;
        this.createdAt = createdAt;
    }

    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCodigoInvitacion() {
        return codigoInvitacion;
    }

    public Integer getCreadorUsuarioId() {
        return creadorUsuarioId;
    }

    public String getCreadorUsuario() {
        return creadorUsuario;
    }

    public Integer getTemporadaId() {
        return temporadaId;
    }

    public ModoPuntajeLiga getModoPuntaje() {
        return modoPuntaje;
    }

    public Integer getSemanaInicioNumero() {
        return semanaInicioNumero;
    }

    public Integer getSemanaFinNumero() {
        return semanaFinNumero;
    }

    public Long getCantidadMiembros() {
        return cantidadMiembros;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public static LigaPrivadaResponse desde(LigaPrivada liga, long cantidadMiembros) {
        return new LigaPrivadaResponse(
                liga.getId(),
                liga.getNombre(),
                liga.getCodigoInvitacion(),
                liga.getCreador().getId(),
                liga.getCreador().getUsuario(),
                liga.getTemporada().getId(),
                liga.getModoPuntaje(),
                liga.getSemanaInicio() != null ? liga.getSemanaInicio().getNumeroSemana() : null,
                liga.getSemanaFin() != null ? liga.getSemanaFin().getNumeroSemana() : null,
                cantidadMiembros,
                liga.getCreatedAt()
        );
    }
}