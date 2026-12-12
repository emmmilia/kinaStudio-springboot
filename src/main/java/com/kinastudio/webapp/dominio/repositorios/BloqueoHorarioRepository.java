package com.kinastudio.webapp.dominio.repositorios;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.kinastudio.webapp.dominio.BloqueoHorario;

public interface BloqueoHorarioRepository extends JpaRepository<BloqueoHorario, Long> {

    List<BloqueoHorario> findByFechaBetweenOrderByFechaAscHoraInicioAsc(LocalDate desde, LocalDate hasta);

    List<BloqueoHorario> findByEsteticistaIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(Long idEsteticista, LocalDate desde, LocalDate hasta);

    /**
     * Cuenta los bloqueos de la esteticista ese dia que se pisan con el horario [horaInicio, horaFin).
     * Un bloqueo que termina justo cuando empieza el otro horario no se cuenta.
     */
    @Query("""
        select count(b) from BloqueoHorario b
        where b.esteticista.id = :idEsteticista
          and b.fecha = :fecha
          and b.horaInicio < :horaFin
          and b.horaFin > :horaInicio
        """)
    long contarSolapamientos(@Param("idEsteticista") Long idEsteticista,
                             @Param("fecha") LocalDate fecha,
                             @Param("horaInicio") LocalTime horaInicio,
                             @Param("horaFin") LocalTime horaFin);
}