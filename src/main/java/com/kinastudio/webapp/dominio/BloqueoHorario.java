package com.kinastudio.webapp.dominio;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Franja horaria de un día en la que una esteticista no atiende (feriado, licencia, trámite).
 * Mientras exista, no se pueden agendar turnos suyos que se superpongan con [horaInicio, horaFin).
 */
@Entity
@Table(name = "bloqueo_horario")
public class BloqueoHorario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_esteticista", nullable = false)
    private Usuario esteticista;

    @Column(name = "motivo", length = 100)
    private String motivo;

    protected BloqueoHorario() {
    }

    public BloqueoHorario(Usuario esteticista, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String motivo) {
        this.esteticista = esteticista;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.motivo = motivo;
    }

    public long getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public Usuario getEsteticista() {
        return esteticista;
    }

    public String getMotivo() {
        return motivo;
    }
}