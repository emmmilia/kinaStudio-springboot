package com.kinastudio.webapp.dtos;

import java.time.LocalDate;
import java.time.LocalTime;

import com.kinastudio.webapp.dominio.BloqueoHorario;

public record BloqueoHorarioDto(
        long id,
        LocalDate fecha,
        LocalTime horaInicio,
        LocalTime horaFin,
        Long idEsteticista,
        String nombreEsteticista,
        String motivo) {

    public BloqueoHorarioDto(BloqueoHorario bloqueo) {
        this(bloqueo.getId(),
                bloqueo.getFecha(),
                bloqueo.getHoraInicio(),
                bloqueo.getHoraFin(),
                bloqueo.getEsteticista().getId(),
                bloqueo.getEsteticista().getNombreCompleto(),
                bloqueo.getMotivo());
    }
}