package com.kinastudio.webapp.dominio.repositorios;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kinastudio.webapp.dominio.Estado;
import com.kinastudio.webapp.dominio.Turno;

public interface TurnoRepository extends JpaRepository<Turno, Long>{
    List<Turno> findByEstadoAndFechaVencimientoSeniaBefore(Estado estado, LocalDateTime fecha);

    List<Turno> findByFechaBetweenOrderByFechaAscHoraAsc(LocalDate desde, LocalDate hasta);

    List<Turno> findByEsteticistaIdAndFechaBetweenOrderByFechaAscHoraAsc(Long idEsteticista, LocalDate desde, LocalDate hasta);
}
