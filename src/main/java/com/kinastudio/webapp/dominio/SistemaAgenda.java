package com.kinastudio.webapp.dominio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.kinastudio.webapp.dominio.excepciones.TurnoException;
import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.PagoRepository;
import com.kinastudio.webapp.dominio.repositorios.ServicioRepository;
import com.kinastudio.webapp.dominio.repositorios.TurnoRepository;
import com.kinastudio.webapp.dominio.repositorios.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service 
public class SistemaAgenda {

    private static final int PLAZO_VENCIMIENTO_HORAS = 48;

    private final TurnoRepository turnoRepository;
    private final PagoRepository pagoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ServicioRepository servicioRepository;
    private final ClienteRepository clienteRepository;

    public SistemaAgenda(TurnoRepository turnoRepository, PagoRepository pagoRepository,
                        UsuarioRepository usuarioRepository, ServicioRepository servicioRepository,
                        ClienteRepository clienteRepository) {
        this.turnoRepository = turnoRepository;
        this.pagoRepository = pagoRepository;
        this.usuarioRepository = usuarioRepository;
        this.servicioRepository = servicioRepository;
        this.clienteRepository = clienteRepository;
    }

    public Turno crearTurno(LocalDate fecha, LocalTime hora, Long idEsteticista, long idServicio, Long idCliente, String nombreCliente, String mailCliente) throws TurnoException {
        if(fecha == null || hora == null) {
            throw new TurnoException("La fecha y la hora son obligatorias.");
        }
        if(LocalDateTime.of(fecha, hora).isBefore(LocalDateTime.now())) {
            throw new TurnoException("No se puede agendar un turno en el pasado.");
        }
        Servicio servicio = servicioRepository.findById(idServicio).orElseThrow(() -> new TurnoException("Servicio no encontrado"));

        Usuario esteticista = usuarioRepository.findById(idEsteticista)
            .orElseThrow(() -> new TurnoException("Esteticista no encontrada"));
        validarEsteticistaHabilitada(servicio, esteticista);
        Cliente cliente = null;
        if(idCliente != null) {
            cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new TurnoException("Cliente no encontrado"));
            nombreCliente = cliente.getNombreCompleto();
            mailCliente = cliente.getEmail();
        }else{
            if(esVacio(nombreCliente)) {
                throw new TurnoException("El nombre de la clienta es obligatorio.");
            }
            if(esVacio(mailCliente) || !ValidadorEmail.esValido(mailCliente)) {
                throw new TurnoException("El email de la clienta no es válido.");
            }
        }
        LocalTime horaFin = hora.plusMinutes(servicio.getTiempoEstimado());
        LocalDateTime fechaVencimientoSenia = LocalDateTime.now().plusHours(PLAZO_VENCIMIENTO_HORAS);
        Turno nuevo = new Turno(fecha, hora, esteticista, servicio, servicio.getPrecioBase(), cliente,
            nombreCliente.trim(), mailCliente.trim(), fechaVencimientoSenia, horaFin);
        return turnoRepository.save(nuevo);
    }

    private boolean esVacio(String texto) {
        return texto == null || texto.isBlank();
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
    public Turno modificarTurno(long id, LocalDate fecha, LocalTime hora, Long idEsteticista, long idServicio) throws TurnoException {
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
        Usuario esteticista = usuarioRepository.findById(idEsteticista).orElseThrow(() -> new TurnoException("Esteticista no encontrada"));
        validarEsteticistaHabilitada(servicio, esteticista);
        //si cambia el servicio el precio pasa a ser el del servicio nuevo
        if (turno.getServicio().getId() != servicio.getId()) {
            turno.setPrecioFinal(servicio.getPrecioBase());
        }
        turno.setFecha(fecha);
        turno.setHora(hora);
        turno.setEsteticista(esteticista);
        turno.setServicio(servicio);
        turno.setHoraFin(hora.plusMinutes(servicio.getTiempoEstimado()));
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
