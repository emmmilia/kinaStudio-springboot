package com.kinastudio.webapp.dominio.repositorios;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kinastudio.webapp.dominio.Estado;
import com.kinastudio.webapp.dominio.Turno;

public interface TurnoRepository extends JpaRepository<Turno, Long>{
    List<Turno> findByEstadoAndFechaVencimientoSeniaBefore(Estado estado, LocalDateTime fecha);

    List<Turno> findByEstadoAndFechaLessThanEqual(Estado estado, LocalDate fecha);

    List<Turno> findByFechaBetweenOrderByFechaAscHoraAsc(LocalDate desde, LocalDate hasta);

    List<Turno> findByEsteticistaIdAndFechaBetweenOrderByFechaAscHoraAsc(Long idEsteticista, LocalDate desde, LocalDate hasta);

    boolean existsByClienteId(Long idCliente);

    /**
 * Cuenta los turnos de la esteticista ese dia que se pisan con el horario [hora, horaFin),
 * sin contar los del estado indicado (los cancelados) ni el turno idExcluido
 * (al modificar un turno, para que no se pise consigo mismo).
  */
    @Query("""
        select count(t) from Turno t
        where t.esteticista.id = :idEsteticista
          and t.fecha = :fecha
          and t.estado <> :estadoExcluido
          and t.hora < :horaFin
          and t.horaFin > :hora
          and t.id <> :idExcluido
        """)
    long contarSolapamientos(@Param("idEsteticista") Long idEsteticista,
                             @Param("fecha") LocalDate fecha,
                             @Param("hora") LocalTime hora,
                             @Param("horaFin") LocalTime horaFin,
                             @Param("estadoExcluido") Estado estadoExcluido,
                             @Param("idExcluido") long idExcluido);

    /**
 * Cuenta los turnos de la clienta ese dia que se pisan con el horario [hora, horaFin),
 * sin contar los del estado indicado (los cancelados) ni el turno idExcluido
 * (al modificar un turno, para que no se pise consigo mismo).
  */
    @Query("""
        select count(t) from Turno t
        where t.cliente.id = :idCliente
          and t.fecha = :fecha
          and t.estado <> :estadoExcluido
          and t.hora < :horaFin
          and t.horaFin > :hora
          and t.id <> :idExcluido
        """)
    long contarSolapamientosDeCliente(@Param("idCliente") Long idCliente,
                                      @Param("fecha") LocalDate fecha,
                                      @Param("hora") LocalTime hora,
                                      @Param("horaFin") LocalTime horaFin,
                                      @Param("estadoExcluido") Estado estadoExcluido,
                                      @Param("idExcluido") long idExcluido);
}