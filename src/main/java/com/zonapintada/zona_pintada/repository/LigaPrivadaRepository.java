package com.zonapintada.zona_pintada.repository;

import com.zonapintada.zona_pintada.entity.LigaPrivada;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LigaPrivadaRepository extends JpaRepository<LigaPrivada, Integer> {

    boolean existsByCodigoInvitacion(String codigoInvitacion);

    @EntityGraph(attributePaths = {"temporada", "semanaInicio", "semanaFin"})
    Optional<LigaPrivada> findByCodigoInvitacion(String codigoInvitacion);
}