package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "turno")
public class Turno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;

    @Column(name = "hora", nullable = false)
    private LocalTime hora;

    @OneToMany(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_turno")
    private List<Pago> pagos = new ArrayList<>();

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_esteticista", nullable = false)
    private Usuario esteticista;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_servicio", nullable = false)
    private Servicio servicio;

    @Column(name = "precio_final", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioFinal;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private Estado estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "destino_senia")
    private DestinoSenia destinoSenia;

    @ManyToOne
    @JoinColumn(name = "id_cliente")
    private Cliente cliente;

    @Column(name = "nombre_cliente", nullable = false)
    private String nombreCliente;

    @Column(name = "mail_cliente", nullable = false)
    private String mailCliente;

    @Column(name = "telefono_cliente", nullable = false)
    private String telefonoCliente;

    @Column(name = "fecha_vencimiento_senia", nullable = false)
    private LocalDateTime fechaVencimientoSenia;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    protected Turno() {
    }

    public Turno(LocalDate fecha, LocalTime hora, Usuario esteticista, Servicio servicio, BigDecimal precioFinal,
            Cliente cliente, String nombreCliente, String mailCliente, String telefonoCliente,
            LocalDateTime fechaVencimientoSenia, LocalTime horaFin) {
        this.fecha = fecha;
        this.hora = hora;
        this.esteticista = esteticista;
        this.servicio = servicio;
        this.precioFinal = precioFinal;
        this.cliente = cliente;
        this.nombreCliente = nombreCliente;
        this.mailCliente = mailCliente;
        this.telefonoCliente = telefonoCliente;
        this.fechaVencimientoSenia = fechaVencimientoSenia;
        this.horaFin = horaFin;
        this.estado = Estado.SIN_CONFIRMAR;
    }

    public long getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public LocalTime getHora() {
        return hora;
    }

    public void setHora(LocalTime hora) {
        this.hora = hora;
    }

    public List<Pago> getPagos() {
        return pagos;
    }

    public Usuario getEsteticista() {
        return esteticista;
    }

    public void setEsteticista(Usuario esteticista) {
        this.esteticista = esteticista;
    }

    public Servicio getServicio() {
        return servicio;
    }

    public void setServicio(Servicio servicio) {
        this.servicio = servicio;
    }

    public BigDecimal getPrecioFinal() {
        return precioFinal;
    }

    public void setPrecioFinal(BigDecimal precioFinal) {
        this.precioFinal = precioFinal;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public DestinoSenia getDestinoSenia() {
        return destinoSenia;
    }

    public void setDestinoSenia(DestinoSenia destinoSenia) {
        this.destinoSenia = destinoSenia;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getMailCliente() {
        return mailCliente;
    }

    public void setMailCliente(String mailCliente) {
        this.mailCliente = mailCliente;
    }

    public String getTelefonoCliente() {
        return telefonoCliente;
    }

    public void setTelefonoCliente(String telefonoCliente) {
        this.telefonoCliente = telefonoCliente;
    }

    public LocalDateTime getFechaVencimientoSenia() {
        return fechaVencimientoSenia;
    }

    public void setFechaVencimientoSenia(LocalDateTime fechaVencimientoSenia) {
        this.fechaVencimientoSenia = fechaVencimientoSenia;
    }

    public LocalTime getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(LocalTime horaFin) {
        this.horaFin = horaFin;
    }
}
