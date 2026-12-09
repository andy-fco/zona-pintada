package com.zonapintada.zona_pintada.controller;

import com.zonapintada.zona_pintada.dto.CrearLigaPrivadaRequest;
import com.zonapintada.zona_pintada.dto.LigaPrivadaResponse;
import com.zonapintada.zona_pintada.dto.RankingLigaPrivadaResponse;
import com.zonapintada.zona_pintada.dto.UnirseLigaPrivadaRequest;
import com.zonapintada.zona_pintada.service.LigaPrivadaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ligas-privadas")
public class LigaPrivadaController {

    private final LigaPrivadaService ligaPrivadaService;

    public LigaPrivadaController(LigaPrivadaService ligaPrivadaService) {
        this.ligaPrivadaService = ligaPrivadaService;
    }

    @PostMapping
    public ResponseEntity<LigaPrivadaResponse> crear(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CrearLigaPrivadaRequest request
    ) {
        LigaPrivadaResponse response = ligaPrivadaService.crear(
                Integer.valueOf(jwt.getSubject()),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/unirse")
    public ResponseEntity<LigaPrivadaResponse> unirse(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody UnirseLigaPrivadaRequest request
    ) {
        return ResponseEntity.ok(
                ligaPrivadaService.unirse(
                        Integer.valueOf(jwt.getSubject()),
                        request
                )
        );
    }

    @GetMapping("/me")
    public ResponseEntity<List<LigaPrivadaResponse>> listarMias(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(
                ligaPrivadaService.listarMias(Integer.valueOf(jwt.getSubject()))
        );
    }

    @GetMapping("/{id}/ranking")
    public ResponseEntity<RankingLigaPrivadaResponse> obtenerRanking(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Integer id
    ) {
        return ResponseEntity.ok(
                ligaPrivadaService.obtenerRanking(
                        Integer.valueOf(jwt.getSubject()),
                        id
                )
        );
    }
}