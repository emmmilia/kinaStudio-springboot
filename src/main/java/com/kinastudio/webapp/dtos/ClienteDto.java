package com.kinastudio.webapp.dtos;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.kinastudio.webapp.dominio.Cliente;
import com.kinastudio.webapp.dominio.Turno;

public class ClienteDto {
    private Long id;
    private String nombreCompleto;
    private String email;
    private String telefono;
    private String notas;
    private BigDecimal saldoAFavor;
    private List<TurnoDto> turnos;

    public ClienteDto(Cliente cliente) {
        this.id = cliente.getId();
        this.nombreCompleto = cliente.getNombreCompleto();
        this.email = cliente.getEmail();
        this.telefono = cliente.getTelefono();
        this.notas = cliente.getNotas();
        this.saldoAFavor = cliente.getSaldoAFavor();
        this.turnos = this.turnos = cliente.getTurnos().stream()
        .sorted(Comparator.comparing(Turno::getFecha)
                .thenComparing(Turno::getHora)
                .reversed())
        .map(TurnoDto::new)
        .toList();
    }
    
    public Long getId() {
        return id;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getNotas() {
        return notas;
    }

    public BigDecimal getSaldoAFavor() {
        return saldoAFavor;
    }

    public List<TurnoDto> getTurnos() {
        return turnos;
    }
}
