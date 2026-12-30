package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.kinastudio.webapp.dominio.excepciones.PagoException;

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

    //ESTADOS Y PAGOS:
    //Reglas (las usan SistemaPago y SistemaAgenda):
    //SIN_CONFIRMAR -> CONFIRMADO: automático al registrar una seña de al menos el 50% del precio final.
    //CONFIRMADO -> REALIZADO: automático cuando lo pagado cubre el precio final y el turno ya empezó.
    //CONFIRMADO -> NO_ASISTIO y SIN_CONFIRMAR/CONFIRMADO -> CANCELADO los decide la admin (SistemaAgenda).

    public BigDecimal totalPagado(TipoPago tipo) {
        return pagos.stream()
            .filter(p -> p.getTipo() == tipo)
            .map(Pago::getMonto)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal totalPagado() {
        return totalPagado(TipoPago.SENA).add(totalPagado(TipoPago.SALDO));
    }

    private boolean llegaAlMinimo(BigDecimal sena) {
        return sena.multiply(BigDecimal.valueOf(2)).compareTo(precioFinal) >= 0;
    }      

    public boolean empezo(LocalDateTime ahora) {
        return !LocalDateTime.of(fecha, hora).isAfter(ahora);
    }

    public boolean termino(LocalDateTime ahora) {
        return !LocalDateTime.of(fecha, horaFin).isAfter(ahora);
    }

    public Pago registrarPago(MetodoPago metodoPago, BigDecimal monto, LocalDateTime fechaPago, TipoPago tipo,
            LocalDateTime ahora) throws PagoException {
        if(metodoPago == null || monto == null || fechaPago == null || tipo == null) {
            throw new PagoException("El método de pago, el monto, la fecha y el tipo son obligatorios.");
        }
        if(monto.signum() <= 0) {
            throw new PagoException("El monto del pago tiene que ser mayor a cero.");
        }
        if(estado == Estado.CANCELADO || estado == Estado.REALIZADO || estado == Estado.NO_ASISTIO) {
            throw new PagoException("No se pueden registrar pagos en un turno " + descripcion(estado) + ".");
        }
        if(totalPagado().add(monto).compareTo(precioFinal) > 0) {
            throw new PagoException("El pago supera lo que falta pagar del turno.");
        }
        if(tipo == TipoPago.SENA) {
            if(estado != Estado.SIN_CONFIRMAR) {
                throw new PagoException("La seña solo se registra en turnos sin confirmar.");
            }
            if(ahora.isAfter(fechaVencimientoSenia)) {
                throw new PagoException("El plazo para pagar la seña de este turno venció.");
            }
            //la seña tiene que llegar al menos al 50% del precio final
            //la seña tiene que llegar al menos al 50% del precio final
            //(salvo que se pague con saldo a favor: ahí puede quedar por debajo y el turno sigue sin confirmar)
        BigDecimal sena = totalPagado(TipoPago.SENA).add(monto);
        if(!llegaAlMinimo(sena) && metodoPago != MetodoPago.SALDO_A_FAVOR) {
            throw new PagoException("La seña tiene que ser al menos el 50% del precio del turno.");
        }
        } else {
            if(estado != Estado.CONFIRMADO) {
                throw new PagoException("El saldo solo se registra en turnos confirmados. Primero hay que pagar la seña.");
            }
        }
        Pago pago = new Pago(metodoPago, monto, fechaPago, tipo);
        pagos.add(pago);
       if(tipo == TipoPago.SENA && llegaAlMinimo(totalPagado(TipoPago.SENA))) {
            estado = Estado.CONFIRMADO;
        }
        pasarARealizadoSiCorresponde(ahora);
        return pago;
    }

    //Si el turno está confirmado, ya empezó y está pagado por completo, pasa a REALIZADO
    public boolean pasarARealizadoSiCorresponde(LocalDateTime ahora) {
        if(estado == Estado.CONFIRMADO && termino(ahora) && totalPagado().compareTo(precioFinal) >= 0) {
            estado = Estado.REALIZADO;
            return true;
        }
        return false;
    }

    //Si cambia el precio, una seña parcial (por ejemplo, de saldo a favor) puede pasar a cubrir el 50%
    public void confirmarSiCorresponde() {
        if(estado == Estado.SIN_CONFIRMAR && llegaAlMinimo(totalPagado(TipoPago.SENA))) {
            estado = Estado.CONFIRMADO;
        }
    }

    private static String descripcion(Estado estado) {
        return switch (estado) {
            case CANCELADO -> "cancelado";
            case REALIZADO -> "realizado";
            case NO_ASISTIO -> "marcado como no asistió";
            case CONFIRMADO -> "confirmado";
            case SIN_CONFIRMAR -> "sin confirmar";
        };
    }
}
