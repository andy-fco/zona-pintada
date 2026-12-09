package com.zonapintada.zona_pintada.service;

import com.zonapintada.zona_pintada.dto.CrearLigaPrivadaRequest;
import com.zonapintada.zona_pintada.dto.LigaPrivadaResponse;
import com.zonapintada.zona_pintada.dto.PosicionRankingResponse;
import com.zonapintada.zona_pintada.dto.RankingLigaPrivadaResponse;
import com.zonapintada.zona_pintada.dto.UnirseLigaPrivadaRequest;
import com.zonapintada.zona_pintada.entity.EquipoFantasy;
import com.zonapintada.zona_pintada.entity.LigaPrivada;
import com.zonapintada.zona_pintada.entity.LigaPrivadaMiembro;
import com.zonapintada.zona_pintada.entity.SemanaCompetencia;
import com.zonapintada.zona_pintada.entity.Temporada;
import com.zonapintada.zona_pintada.enums.ModoPuntajeLiga;
import com.zonapintada.zona_pintada.repository.EquipoFantasyRepository;
import com.zonapintada.zona_pintada.repository.LigaPrivadaMiembroRepository;
import com.zonapintada.zona_pintada.repository.LigaPrivadaMiembroRepository.PuntosMiembro;
import com.zonapintada.zona_pintada.repository.LigaPrivadaRepository;
import com.zonapintada.zona_pintada.repository.SemanaCompetenciaRepository;
import com.zonapintada.zona_pintada.repository.TemporadaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class LigaPrivadaService {

    private static final ZoneId ZONA_LIGA =
            ZoneId.of("America/Argentina/Buenos_Aires");

    private static final String CARACTERES_CODIGO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LARGO_CODIGO = 8;
    private static final int INTENTOS_CODIGO = 10;

    private static final Comparator<FilaRanking> ORDEN = Comparator
            .comparingInt(FilaRanking::puntos)
            .reversed()
            .thenComparing(fila -> fila.equipo().getCreatedAt())
            .thenComparing(fila -> fila.equipo().getNombre(), String.CASE_INSENSITIVE_ORDER)
            .thenComparing(fila -> fila.equipo().getId());

    private final SecureRandom random = new SecureRandom();

    private final LigaPrivadaRepository ligaRepository;
    private final LigaPrivadaMiembroRepository miembroRepository;
    private final EquipoFantasyRepository equipoFantasyRepository;
    private final TemporadaRepository temporadaRepository;
    private final SemanaCompetenciaRepository semanaRepository;
    private final PuntosEquipoFantasyService puntosService;

    public LigaPrivadaService(
            LigaPrivadaRepository ligaRepository,
            LigaPrivadaMiembroRepository miembroRepository,
            EquipoFantasyRepository equipoFantasyRepository,
            TemporadaRepository temporadaRepository,
            SemanaCompetenciaRepository semanaRepository,
            PuntosEquipoFantasyService puntosService) {
        this.ligaRepository = ligaRepository;
        this.miembroRepository = miembroRepository;
        this.equipoFantasyRepository = equipoFantasyRepository;
        this.temporadaRepository = temporadaRepository;
        this.semanaRepository = semanaRepository;
        this.puntosService = puntosService;
    }

    @Transactional
    public LigaPrivadaResponse crear(Integer usuarioId, CrearLigaPrivadaRequest request) {
        Temporada temporada = obtenerTemporadaActiva();
        EquipoFantasy equipo = obtenerEquipoDelUsuario(usuarioId, temporada.getId());

        LocalDate hoy = LocalDate.now(ZONA_LIGA);
        SemanaCompetencia semanaActual = semanaRepository
                .findByTemporada_IdAndFechaInicioLessThanEqualAndFechaFinGreaterThanEqual(
                        temporada.getId(), hoy, hoy)
                .orElse(null);

        SemanaCompetencia semanaInicio = null;

        if (request.getModoPuntaje() == ModoPuntajeLiga.desde_creacion) {
            if (semanaActual == null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No hay una semana en curso para iniciar la liga."
                );
            }

            semanaInicio = semanaActual;
        }

        SemanaCompetencia semanaFin =
                resolverSemanaFin(request.getSemanaFinId(), temporada, semanaActual);

        LigaPrivada liga = new LigaPrivada();
        liga.setNombre(request.getNombre().trim());
        liga.setCodigoInvitacion(generarCodigo());
        liga.setCreador(equipo.getUsuario());
        liga.setTemporada(temporada);
        liga.setModoPuntaje(request.getModoPuntaje());
        liga.setSemanaInicio(semanaInicio);
        liga.setSemanaFin(semanaFin);
        ligaRepository.save(liga);

        agregarMiembro(liga, equipo);

        return LigaPrivadaResponse.desde(liga, 1);
    }

    @Transactional
    public LigaPrivadaResponse unirse(Integer usuarioId, UnirseLigaPrivadaRequest request) {
        String codigo = request.getCodigoInvitacion().trim().toUpperCase();

        LigaPrivada liga = ligaRepository.findByCodigoInvitacion(codigo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe una liga con ese código de invitación."
                ));

        if (liga.getSemanaFin() != null && liga.getSemanaFin().getCerradaAt() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "La liga ya finalizó."
            );
        }

        EquipoFantasy equipo = obtenerEquipoDelUsuario(usuarioId, liga.getTemporada().getId());

        if (miembroRepository.existsByLigaPrivada_IdAndEquipoFantasy_Id(liga.getId(), equipo.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tu equipo ya forma parte de esta liga."
            );
        }

        agregarMiembro(liga, equipo);

        return LigaPrivadaResponse.desde(liga, miembroRepository.countByLigaPrivada_Id(liga.getId()));
    }

    @Transactional(readOnly = true)
    public List<LigaPrivadaResponse> listarMias(Integer usuarioId) {
        Temporada temporada = obtenerTemporadaActiva();

        return equipoFantasyRepository
                .findByUsuario_IdAndTemporada_Id(usuarioId, temporada.getId())
                .map(equipo -> miembroRepository
                        .findByEquipoFantasy_IdOrderByFechaUnionAsc(equipo.getId())
                        .stream()
                        .map(miembro -> LigaPrivadaResponse.desde(
                                miembro.getLigaPrivada(),
                                miembroRepository.countByLigaPrivada_Id(
                                        miembro.getLigaPrivada().getId())
                        ))
                        .toList())
                .orElse(List.of());
    }

    @Transactional(readOnly = true)
    public RankingLigaPrivadaResponse obtenerRanking(Integer usuarioId, Integer ligaPrivadaId) {
        LigaPrivada liga = ligaRepository.findById(ligaPrivadaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe la liga indicada."
                ));

        List<LigaPrivadaMiembro> miembros = miembroRepository.findByLigaPrivada_Id(ligaPrivadaId);

        boolean esMiembro = miembros.stream()
                .anyMatch(miembro -> miembro.getEquipoFantasy().getUsuario().getId().equals(usuarioId));

        if (!esMiembro) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No formás parte de esta liga."
            );
        }

        int numeroDesde = liga.getSemanaInicio() != null
                ? liga.getSemanaInicio().getNumeroSemana()
                : 1;

        int numeroHasta = liga.getSemanaFin() != null
                ? liga.getSemanaFin().getNumeroSemana()
                : Integer.MAX_VALUE;

        Map<Integer, Long> puntosCerrados = miembroRepository
                .sumarPuntosSemanasCerradas(ligaPrivadaId, numeroDesde, numeroHasta)
                .stream()
                .collect(Collectors.toMap(PuntosMiembro::getEquipoFantasyId, PuntosMiembro::getPuntos));

        Set<Integer> semanasEnRango = semanaRepository
                .findAllByTemporada_IdOrderByNumeroSemanaAsc(liga.getTemporada().getId())
                .stream()
                .filter(semana -> semana.getNumeroSemana() >= numeroDesde
                        && semana.getNumeroSemana() <= numeroHasta)
                .map(SemanaCompetencia::getId)
                .collect(Collectors.toSet());

        List<Integer> equipoIds = miembros.stream()
                .map(miembro -> miembro.getEquipoFantasy().getId())
                .toList();

        Map<Integer, Integer> puntosAbiertos =
                puntosService.calcularSemanasAbiertasEnRango(equipoIds, semanasEnRango);

        List<FilaRanking> ordenadas = miembros.stream()
                .map(miembro -> {
                    EquipoFantasy equipo = miembro.getEquipoFantasy();
                    int puntos = puntosCerrados.getOrDefault(equipo.getId(), 0L).intValue()
                            + puntosAbiertos.getOrDefault(equipo.getId(), 0);
                    return new FilaRanking(equipo, puntos);
                })
                .sorted(ORDEN)
                .toList();

        List<PosicionRankingResponse> posiciones = new ArrayList<>();
        PosicionRankingResponse miPosicion = null;

        for (int i = 0; i < ordenadas.size(); i++) {
            FilaRanking fila = ordenadas.get(i);
            PosicionRankingResponse posicion =
                    PosicionRankingResponse.desde(i + 1, fila.equipo(), fila.puntos());

            posiciones.add(posicion);

            if (fila.equipo().getUsuario().getId().equals(usuarioId)) {
                miPosicion = posicion;
            }
        }

        return new RankingLigaPrivadaResponse(
                LigaPrivadaResponse.desde(liga, miembros.size()),
                miPosicion,
                posiciones
        );
    }

    private SemanaCompetencia resolverSemanaFin(
            Integer semanaFinId,
            Temporada temporada,
            SemanaCompetencia semanaActual) {

        if (semanaFinId == null) {
            return null;
        }

        SemanaCompetencia semanaFin = semanaRepository.findById(semanaFinId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe la semana de fin indicada."
                ));

        if (!semanaFin.getTemporada().getId().equals(temporada.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La semana de fin no pertenece a la temporada activa."
            );
        }

        if (semanaActual != null && semanaFin.getNumeroSemana() < semanaActual.getNumeroSemana()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La semana de fin no puede ser anterior a la semana en curso."
            );
        }

        return semanaFin;
    }

    private void agregarMiembro(LigaPrivada liga, EquipoFantasy equipo) {
        LigaPrivadaMiembro miembro = new LigaPrivadaMiembro();
        miembro.setLigaPrivada(liga);
        miembro.setEquipoFantasy(equipo);
        miembro.setTemporada(liga.getTemporada());
        miembroRepository.save(miembro);
    }

    private EquipoFantasy obtenerEquipoDelUsuario(Integer usuarioId, Integer temporadaId) {
        return equipoFantasyRepository.findByUsuario_IdAndTemporada_Id(usuarioId, temporadaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Necesitás un equipo fantasy en la temporada de la liga."
                ));
    }

    private Temporada obtenerTemporadaActiva() {
        return temporadaRepository.findByActivaTrue()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No hay una temporada activa."
                ));
    }

    private String generarCodigo() {
        for (int intento = 0; intento < INTENTOS_CODIGO; intento++) {
            StringBuilder codigo = new StringBuilder(LARGO_CODIGO);

            for (int i = 0; i < LARGO_CODIGO; i++) {
                codigo.append(CARACTERES_CODIGO.charAt(random.nextInt(CARACTERES_CODIGO.length())));
            }

            if (!ligaRepository.existsByCodigoInvitacion(codigo.toString())) {
                return codigo.toString();
            }
        }

        throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "No se pudo generar un código de invitación."
        );
    }

    private record FilaRanking(EquipoFantasy equipo, int puntos) {
    }
}