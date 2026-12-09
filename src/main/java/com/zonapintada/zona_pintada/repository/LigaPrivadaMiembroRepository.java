package com.zonapintada.zona_pintada.repository;

import com.zonapintada.zona_pintada.entity.LigaPrivadaMiembro;
import com.zonapintada.zona_pintada.entity.LigaPrivadaMiembroId;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LigaPrivadaMiembroRepository
        extends JpaRepository<LigaPrivadaMiembro, LigaPrivadaMiembroId> {

    interface PuntosMiembro {
        Integer getEquipoFantasyId();

        Long getPuntos();
    }

    boolean existsByLigaPrivada_IdAndEquipoFantasy_Id(Integer ligaPrivadaId, Integer equipoFantasyId);

    long countByLigaPrivada_Id(Integer ligaPrivadaId);

    @EntityGraph(attributePaths = {"equipoFantasy", "equipoFantasy.usuario"})
    List<LigaPrivadaMiembro> findByLigaPrivada_Id(Integer ligaPrivadaId);

    @EntityGraph(attributePaths = {"ligaPrivada", "ligaPrivada.semanaInicio", "ligaPrivada.semanaFin"})
    List<LigaPrivadaMiembro> findByEquipoFantasy_IdOrderByFechaUnionAsc(Integer equipoFantasyId);

    @Query(nativeQuery = true, value = """
            select m.equipo_fantasy_id as "equipoFantasyId",
                   coalesce(sum(r.puntos_semana), 0) as "puntos"
            from liga_privada_miembro m
            left join semana_competencia s
                   on s.temporada_id = m.temporada_id
                  and s.numero_semana between :numeroDesde and :numeroHasta
            left join equipo_fantasy_resultado_semanal r
                   on r.equipo_fantasy_id = m.equipo_fantasy_id
                  and r.semana_id = s.id
            where m.liga_privada_id = :ligaPrivadaId
            group by m.equipo_fantasy_id
            """)
    List<PuntosMiembro> sumarPuntosSemanasCerradas(
            @Param("ligaPrivadaId") Integer ligaPrivadaId,
            @Param("numeroDesde") Integer numeroDesde,
            @Param("numeroHasta") Integer numeroHasta
    );
}