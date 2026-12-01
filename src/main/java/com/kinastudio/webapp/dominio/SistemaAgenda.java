package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.kinastudio.webapp.dominio.excepciones.ClienteException;
import com.kinastudio.webapp.dominio.excepciones.TurnoException;
import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.PagoRepository;
import com.kinastudio.webapp.dominio.repositorios.ServicioRepository;
import com.kinastudio.webapp.dominio.repositorios.TurnoRepository;
import com.kinastudio.webapp.dominio.repositorios.UsuarioRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class SistemaAgenda {

    private static final int PLAZO_VENCIMIENTO_HORAS = 48;
    private static final int PLAZO_CANCELACION_HORAS = 24;
    // Por ahora un turno tiene que terminar a esta hora como máximo (pendiente de definir con Camila)
    private static final LocalTime HORA_LIMITE = LocalTime.of(23, 0);
    // Para el turno que se está creando: todavía no hay un id que excluir al buscar solapamientos
    private static final long SIN_TURNO = -1L;

    private final SistemaStudio sistemaStudio;
    private final TurnoRepository turnoRepository;
    private final PagoRepository pagoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ServicioRepository servicioRepository;
    private final ClienteRepository clienteRepository;

    public SistemaAgenda(TurnoRepository turnoRepository, PagoRepository pagoRepository,
                        UsuarioRepository usuarioRepository, ServicioRepository servicioRepository,
                        ClienteRepository clienteRepository, SistemaStudio sistemaStudio) {
        this.turnoRepository = turnoRepository;
        this.pagoRepository = pagoRepository;
        this.usuarioRepository = usuarioRepository;
        this.servicioRepository = servicioRepository;
        this.clienteRepository = clienteRepository;
        this.sistemaStudio = sistemaStudio;
    }

    public Turno crearTurno(LocalDate fecha, LocalTime hora, Long idEsteticista, long idServicio,
        String nombreCliente, String mailCliente, String telefonoCliente, Integer duracionMin)
        throws TurnoException, ClienteException {
        if(fecha == null || hora == null) {
            throw new TurnoException("La fecha y la hora son obligatorias.");
        }
        if(LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now())) {
            throw new TurnoException("No se puede agendar un turno en el pasado.");
        }
        String telefono = Telefonos.normalizar(telefonoCliente);
        Servicio servicio = servicioRepository.findById(idServicio).orElseThrow(() -> new TurnoException("Servicio no encontrado"));

        if(idEsteticista == null) {
            throw new TurnoException("La esteticista es obligatoria.");
        }
        Usuario esteticista = usuarioRepository.findById(idEsteticista)
            .orElseThrow(() -> new TurnoException("Esteticista no encontrada"));
        validarEsteticistaHabilitada(servicio, esteticista);
        LocalTime horaFin = calcularHoraFin(servicio, hora, duracionMin);
        validarDisponibilidad(esteticista, fecha, hora, horaFin, SIN_TURNO);

        // Se crea la clienta recién ahora, para no dejarla cargada si el turno no se puede agendar
        Cliente cliente = clienteRepository.findByTelefono(telefono);
        if(cliente == null) {
            cliente = sistemaStudio.crearCliente(nombreCliente, mailCliente, telefono, null);
        }
        LocalDateTime fechaVencimientoSenia = LocalDateTime.now().plusHours(PLAZO_VENCIMIENTO_HORAS);
        Turno nuevo = new Turno(fecha, hora, esteticista, servicio, servicio.getPrecioBase(), cliente,
            cliente.getNombreCompleto(), cliente.getEmail(), cliente.getTelefono(), fechaVencimientoSenia, horaFin);
        return turnoRepository.save(nuevo);
    }

    /**
     * Hora en que termina el turno. Si no se indica duración se usa el tiempo estimado del servicio.
     * Tiene que terminar a más tardar a HORA_LIMITE del mismo día.
     */
    private LocalTime calcularHoraFin(Servicio servicio, LocalTime hora, Integer duracionMin) throws TurnoException {
        int duracion = duracionMin != null ? duracionMin : servicio.getTiempoEstimado();
        if(duracion <= 0) {
            throw new TurnoException("La duración debe ser mayor a cero.");
        }
        // Se compara en segundos (con long) para que una duración enorme no dé la vuelta al día
        if(hora.toSecondOfDay() + duracion * 60L > HORA_LIMITE.toSecondOfDay()) {
            throw new TurnoException("El turno tiene que terminar a las " + HORA_LIMITE + " como máximo.");
        }
        return hora.plusMinutes(duracion);
    }

    private void validarDisponibilidad(Usuario esteticista, LocalDate fecha, LocalTime hora, LocalTime horaFin,
        long idTurnoExcluido) throws TurnoException {
        long solapados = turnoRepository.contarSolapamientos(esteticista.getId(), fecha, hora, horaFin,
            Estado.CANCELADO, idTurnoExcluido);
        if(solapados > 0) {
            throw new TurnoException("La esteticista ya tiene un turno en ese horario.");
        }
    }

    public List<Turno> listarTurnos(LocalDate desde, LocalDate hasta, Long idEsteticista,
                                String nombreUsuarioLogueado) throws TurnoException {
        if(desde == null || hasta == null) {
            throw new TurnoException("Las fechas desde y hasta son obligatorias.");
        }
        if(desde.isAfter(hasta)) {
            throw new TurnoException("La fecha desde no puede ser posterior a la fecha hasta.");
        }
        Usuario logueado = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuarioLogueado);
        if(logueado == null) {
            throw new TurnoException("Usuario no encontrado");
        }
        //la esteticista solo ve su propia agenda
        if(logueado.getRol() == TipoUsuario.ESTETICISTA) {
            idEsteticista = logueado.getId();
        }
        if(idEsteticista == null) {
            return turnoRepository.findByFechaBetweenOrderByFechaAscHoraAsc(desde, hasta);
        }
        return turnoRepository.findByEsteticistaIdAndFechaBetweenOrderByFechaAscHoraAsc(idEsteticista, desde, hasta);
    }

    private void validarEsteticistaHabilitada(Servicio servicio, Usuario esteticista) throws TurnoException {
    boolean habilitada = servicio.getEsteticistasHabilitadas().stream().anyMatch(e -> e.getId().equals(esteticista.getId()));
    if(!habilitada) {
        throw new TurnoException("La esteticista no está habilitada para este servicio.");
        }
    }
    public Turno modificarTurno(long id, LocalDate fecha, LocalTime hora, Long idEsteticista, long idServicio,
        Integer duracionMin) throws TurnoException {
        Turno turno = turnoRepository.findById(id).orElseThrow(() -> new TurnoException("Turno no encontrado"));
        if(turno.getEstado() != Estado.SIN_CONFIRMAR && turno.getEstado() != Estado.CONFIRMADO) {
            throw new TurnoException("Solo se pueden modificar turnos sin confirmar o confirmados.");
        }
        if(fecha == null || hora == null) {
            throw new TurnoException("La fecha y la hora son obligatorias.");
        }
        if(LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now())) {
            throw new TurnoException("No se puede mover un turno al pasado.");
        }
        Servicio servicio = servicioRepository.findById(idServicio).orElseThrow(() -> new TurnoException("Servicio no encontrado"));
        if(idEsteticista == null) {
            throw new TurnoException("La esteticista es obligatoria.");
        }
        Usuario esteticista = usuarioRepository.findById(idEsteticista).orElseThrow(() -> new TurnoException("Esteticista no encontrada"));
        validarEsteticistaHabilitada(servicio, esteticista);
        boolean cambiaServicio = turno.getServicio().getId() != servicio.getId();
        // Sin duración nueva: si el servicio es el mismo se mantiene la que ya tenía el turno
        // y si cambió se usa el tiempo estimado del servicio nuevo
        Integer duracion = duracionMin;
        if (duracion == null && !cambiaServicio) {
            duracion = (int) Duration.between(turno.getHora(), turno.getHoraFin()).toMinutes();
        }
        LocalTime horaFin = calcularHoraFin(servicio, hora, duracion);
        validarDisponibilidad(esteticista, fecha, hora, horaFin, turno.getId());
        //si cambia el servicio el precio pasa a ser el del servicio nuevo
        if (cambiaServicio) {
            turno.setPrecioFinal(servicio.getPrecioBase());
        }
        turno.setFecha(fecha);
        turno.setHora(hora);
        turno.setEsteticista(esteticista);
        turno.setServicio(servicio);
        turno.setHoraFin(horaFin);
        return turnoRepository.save(turno);
    }

    @Transactional
    public Turno cancelarTurno(long id, boolean devolverSenia) throws TurnoException {
        Turno turno = turnoRepository.findById(id)
            .orElseThrow(() -> new TurnoException("Turno no encontrado"));
        if(turno.getEstado() != Estado.SIN_CONFIRMAR && turno.getEstado() != Estado.CONFIRMADO) {
            throw new TurnoException("Solo se pueden cancelar turnos sin confirmar o confirmados.");
        }
        BigDecimal senia = turno.getPagos().stream()
            .filter(p -> p.getTipo() == TipoPago.SENA)
            .map(Pago::getMonto)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDateTime inicioTurno = LocalDateTime.of(turno.getFecha(), turno.getHora());
        boolean conAnticipacion = LocalDateTime.now().plusHours(PLAZO_CANCELACION_HORAS).isBefore(inicioTurno);
        // El sistema decide qué pasa con la seña; Cami solo indica si la devolvió,
        // y eso únicamente se permite cuando cancelaron con tiempo (RF.33, RF.52)
        if(senia.signum() == 0) {
            if(devolverSenia) {
                throw new TurnoException("El turno no tiene seña para devolver.");
            }
            turno.setDestinoSenia(DestinoSenia.SIN_SENIA);
        } else if(!conAnticipacion) {
            if(devolverSenia) {
                throw new TurnoException("La seña solo se devuelve si se cancela con más de 24 horas de anticipación.");
            }
            turno.setDestinoSenia(DestinoSenia.RETENIDA);
        } else if(devolverSenia) {
            turno.setDestinoSenia(DestinoSenia.DEVUELTA);
        } else {
            Cliente cliente = turno.getCliente();
            if(cliente == null) {
                throw new TurnoException("El turno no tiene una clienta asociada para acreditarle el saldo a favor.");
            }
            cliente.setSaldoAFavor(cliente.getSaldoAFavor().add(senia));
            clienteRepository.save(cliente);
            turno.setDestinoSenia(DestinoSenia.SALDO_A_FAVOR);
        }
        turno.setEstado(Estado.CANCELADO);
        return turnoRepository.save(turno);
    }

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void borrarTurnosSinConfirmarVencidos() {
        List<Turno> vencidos = turnoRepository
            .findByEstadoAndFechaVencimientoSeniaBefore(Estado.SIN_CONFIRMAR, LocalDateTime.now());

        //x si alguno llegara a tener un pago registrado
        List<Turno> aBorrar = vencidos.stream()
            .filter(t -> t.getPagos().isEmpty())
            .toList();

        turnoRepository.deleteAll(aBorrar);
    }
}