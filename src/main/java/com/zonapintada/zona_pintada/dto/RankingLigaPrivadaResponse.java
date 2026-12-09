package com.zonapintada.zona_pintada.dto;

import java.util.List;

public class RankingLigaPrivadaResponse {

    private final LigaPrivadaResponse liga;
    private final PosicionRankingResponse miPosicion;
    private final List<PosicionRankingResponse> posiciones;

    public RankingLigaPrivadaResponse(
            LigaPrivadaResponse liga,
            PosicionRankingResponse miPosicion,
            List<PosicionRankingResponse> posiciones
    ) {
        this.liga = liga;
        this.miPosicion = miPosicion;
        this.posiciones = posiciones;
    }

    public LigaPrivadaResponse getLiga() {
        return liga;
    }

    public PosicionRankingResponse getMiPosicion() {
        return miPosicion;
    }

    public List<PosicionRankingResponse> getPosiciones() {
        return posiciones;
    }
}