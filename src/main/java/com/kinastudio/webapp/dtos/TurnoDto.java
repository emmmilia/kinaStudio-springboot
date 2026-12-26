package com.kinastudio.webapp.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.kinastudio.webapp.dominio.DestinoSenia;
import com.kinastudio.webapp.dominio.Estado;
import com.kinastudio.webapp.dominio.Turno;

public record TurnoDto(
        long id,
        LocalDate fecha,
        LocalTime hora,
        LocalTime horaFin,
        Estado estado,
        DestinoSenia destinoSenia,
        BigDecimal precioFinal,
        BigDecimal montoPagado,
        Long idEsteticista,
        String nombreEsteticista,
        long idServicio,
        String nombreServicio,
        Long idCliente,
        String telefonoCliente,
        String nombreCliente,
        String mailCliente,
        LocalDateTime fechaVencimientoSenia,
        String metodoPago
        ) {

    public TurnoDto(Turno turno) {
        this(turno.getId(),
                turno.getFecha(),
                turno.getHora(),
                turno.getHoraFin(),
                turno.getEstado(),
                turno.getDestinoSenia(),
                turno.getPrecioFinal(),
                turno.totalPagado(),
                turno.getEsteticista().getId(),
                turno.getEsteticista().getNombreCompleto(),
                turno.getServicio().getId(),
                turno.getServicio().getNombre(),
                turno.getCliente() != null ? turno.getCliente().getId() : null,
                turno.getTelefonoCliente(),
                turno.getNombreCliente(),
                turno.getMailCliente(),
                turno.getFechaVencimientoSenia(),
                turno.getPagos().isEmpty() ? null : turno.getPagos().get(0).getMetodoPago().toString()
        );
    }
}
