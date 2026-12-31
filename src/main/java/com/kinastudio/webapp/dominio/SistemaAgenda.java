package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.kinastudio.webapp.dominio.excepciones.ClienteException;
import com.kinastudio.webapp.dominio.excepciones.PagoException;
import com.kinastudio.webapp.dominio.excepciones.TurnoException;
import com.kinastudio.webapp.dominio.repositorios.BloqueoHorarioRepository;
import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.PagoRepository;
import com.kinastudio.webapp.dominio.repositorios.ServicioRepository;
import com.kinastudio.webapp.dominio.repositorios.TurnoRepository;
import com.kinastudio.webapp.dominio.repositorios.UsuarioRepository;

import org.springframework.transaction.annotation.Transactional;

@Service
public class SistemaAgenda {

    private static final int PLAZO_VENCIMIENTO_HORAS = 24;
    private static final int PLAZO_CANCELACION_HORAS = 24;
    // Por ahora un turno tiene que terminar a esta hora como máximo (pendiente de definir con Camila)
    private static final LocalTime HORA_LIMITE = LocalTime.of(23, 0);
    // Para el turno que se está creando: todavía no hay un id que excluir al buscar solapamientos
    private static final long SIN_TURNO = -1L;

    private static final int MAXIMO_MOTIVO = 100;

    private final SistemaStudio sistemaStudio;
    private final TurnoRepository turnoRepository;
    private final PagoRepository pagoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ServicioRepository servicioRepository;
    private final ClienteRepository clienteRepository;
    private final BloqueoHorarioRepository bloqueoHorarioRepository;
    private final ServicioEmail servicioEmail;

    public SistemaAgenda(TurnoRepository turnoRepository, PagoRepository pagoRepository,
                        UsuarioRepository usuarioRepository, ServicioRepository servicioRepository,
                        ClienteRepository clienteRepository, BloqueoHorarioRepository bloqueoHorarioRepository, SistemaStudio sistemaStudio, ServicioEmail servicioEmail) {
        this.turnoRepository = turnoRepository;
        this.pagoRepository = pagoRepository;
        this.usuarioRepository = usuarioRepository;
        this.servicioRepository = servicioRepository;
        this.clienteRepository = clienteRepository;
        this.bloqueoHorarioRepository = bloqueoHorarioRepository;
        this.sistemaStudio = sistemaStudio;
        this.servicioEmail = servicioEmail;
    }

    @Transactional
    public Turno crearTurno(LocalDate fecha, LocalTime hora, Long idEsteticista, long idServicio,
        String nombreCliente, String mailCliente, String telefonoCliente, Integer duracionMin, BigDecimal precioFinal)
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
         validarSinBloqueo(esteticista, fecha, hora, horaFin);

        Cliente cliente = clienteRepository.findByTelefono(telefono);
        if(cliente != null) {
            validarDisponibilidadCliente(cliente, fecha, hora, horaFin, SIN_TURNO);
        } else {
            cliente = sistemaStudio.crearCliente(nombreCliente, mailCliente, telefono, null);
        }
        LocalDateTime inicioTurno = LocalDateTime.of(fecha, hora);
        LocalDateTime vencePorPlazo = LocalDateTime.now().plusHours(PLAZO_VENCIMIENTO_HORAS);
        LocalDateTime fechaVencimientoSenia = vencePorPlazo.isBefore(inicioTurno) ? vencePorPlazo : inicioTurno;
        Turno nuevo = new Turno(fecha, hora, esteticista, servicio, calcularPrecio(servicio, precioFinal), cliente,
            cliente.getNombreCompleto(), cliente.getEmail(), cliente.getTelefono(), fechaVencimientoSenia, horaFin);
        aplicarSaldoAFavor(nuevo, cliente);
        cliente.getTurnos().add(nuevo);
        Turno guardado = turnoRepository.save(nuevo);
        if(guardado.getEstado() == Estado.CONFIRMADO) {
            servicioEmail.enviarConfirmacion(guardado);
        }
        return guardado;
    }

    private LocalTime calcularHoraFin(Servicio servicio, LocalTime hora, Integer duracionMin) throws TurnoException {
        int duracion = duracionMin != null ? duracionMin : servicio.getTiempoEstimado();
        if(duracion <= 0) {
            throw new TurnoException("La duración debe ser mayor a cero.");
        }
        if(hora.toSecondOfDay() + duracion * 60L > HORA_LIMITE.toSecondOfDay()) {
            throw new TurnoException("El turno tiene que terminar a las " + HORA_LIMITE + " como máximo.");
        }
        return hora.plusMinutes(duracion);
    }

    private BigDecimal calcularPrecio(Servicio servicio, BigDecimal precioFinal) throws TurnoException {
        BigDecimal precio = precioFinal != null ? precioFinal : servicio.getPrecioBase();
        if(precio.signum() <= 0) {
            throw new TurnoException("El precio debe ser mayor a cero.");
        }
        return precio;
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

    @Transactional
    public Turno modificarTurno(long id, LocalDate fecha, LocalTime hora, Long idEsteticista, long idServicio,
        Integer duracionMin, BigDecimal precioFinal) throws TurnoException {
        Turno turno = turnoRepository.findById(id).orElseThrow(() -> new TurnoException("Turno no encontrado"));
        Estado estadoAnterior = turno.getEstado();
        if(turno.getEstado() != Estado.SIN_CONFIRMAR && turno.getEstado() != Estado.CONFIRMADO) {
            throw new TurnoException("Solo se pueden modificar turnos sin confirmar o confirmados.");
        }
        if(fecha == null || hora == null) {
            throw new TurnoException("La fecha y la hora son obligatorias.");
        }
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime inicio = LocalDateTime.of(fecha, hora);
        boolean cambiaHorario = !fecha.equals(turno.getFecha()) || !hora.equals(turno.getHora());
        if(cambiaHorario && inicio.isBefore(ahora)) {
            throw new TurnoException("No se puede mover un turno al pasado.");
        }
        Servicio servicio = servicioRepository.findById(idServicio).orElseThrow(() -> new TurnoException("Servicio no encontrado"));
        if(idEsteticista == null) {
            throw new TurnoException("La esteticista es obligatoria.");
        }
        Usuario esteticista = usuarioRepository.findById(idEsteticista).orElseThrow(() -> new TurnoException("Esteticista no encontrada"));
        validarEsteticistaHabilitada(servicio, esteticista);
        boolean cambiaServicio = turno.getServicio().getId() != servicio.getId();
        Integer duracion = duracionMin;
        if (duracion == null && !cambiaServicio) {
            duracion = (int) Duration.between(turno.getHora(), turno.getHoraFin()).toMinutes();
        }
        LocalTime horaFin = calcularHoraFin(servicio, hora, duracion);
        validarDisponibilidad(esteticista, fecha, hora, horaFin, turno.getId());
        validarSinBloqueo(esteticista, fecha, hora, horaFin);
        if(turno.getCliente() != null) {
            validarDisponibilidadCliente(turno.getCliente(), fecha, hora, horaFin, turno.getId());
        }
        BigDecimal precio = turno.getPrecioFinal();
        if(precioFinal != null || cambiaServicio) {
            precio = calcularPrecio(servicio, precioFinal);
        }
        if(precio.compareTo(turno.totalPagado()) < 0) {
            throw new TurnoException("El precio no puede ser menor a lo que ya se pagó.");
        }

        turno.setFecha(fecha);
        turno.setHora(hora);
        turno.setEsteticista(esteticista);
        turno.setServicio(servicio);
        turno.setHoraFin(horaFin);
        turno.setPrecioFinal(precio);
        if(cambiaHorario && turno.getEstado() == Estado.SIN_CONFIRMAR) {
            LocalDateTime vencePorPlazo = ahora.plusHours(PLAZO_VENCIMIENTO_HORAS);
            turno.setFechaVencimientoSenia(vencePorPlazo.isBefore(inicio) ? vencePorPlazo : inicio);
        }
        turno.confirmarSiCorresponde();
        turno.pasarARealizadoSiCorresponde(ahora);
        Turno guardado = turnoRepository.save(turno);
        if(estadoAnterior == Estado.SIN_CONFIRMAR && guardado.getEstado() == Estado.CONFIRMADO) {
            servicioEmail.enviarConfirmacion(guardado);
        }
        return guardado;
    }

    @Transactional
    public Turno cancelarTurno(long id, boolean devolverSenia) throws TurnoException {
        Turno turno = turnoRepository.findById(id)
            .orElseThrow(() -> new TurnoException("Turno no encontrado"));
        if(turno.getEstado() != Estado.SIN_CONFIRMAR && turno.getEstado() != Estado.CONFIRMADO) {
            throw new TurnoException("Solo se pueden cancelar turnos sin confirmar o confirmados.");
        }
        BigDecimal senia = turno.totalPagado();
        LocalDateTime inicioTurno = LocalDateTime.of(turno.getFecha(), turno.getHora());
        boolean conAnticipacion = LocalDateTime.now().plusHours(PLAZO_CANCELACION_HORAS).isBefore(inicioTurno);
        if(senia.signum() == 0) {
            if(devolverSenia) {
                throw new TurnoException("El turno no tiene seña para devolver.");
            }
            turno.setDestinoSenia(DestinoSenia.SIN_SENIA);
        } else if(!conAnticipacion) {
        if(devolverSenia) {
            throw new TurnoException("La seña solo se devuelve si se cancela con más de 24 horas de anticipación.");
        }
        // se retiene la seña (50% del precio); lo que pagó de más pasa a saldo a favor
        BigDecimal seniaRetenida = turno.getPrecioFinal()
            .divide(BigDecimal.valueOf(2), 2, RoundingMode.UP)
            .min(senia);
        BigDecimal extra = senia.subtract(seniaRetenida);
        if(extra.signum() > 0) {
            Cliente cliente = turno.getCliente();
            if(cliente == null) {
                throw new TurnoException("El turno no tiene una clienta asociada para acreditarle el saldo a favor.");
            }
            cliente.setSaldoAFavor(cliente.getSaldoAFavor().add(extra));
            clienteRepository.save(cliente);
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

    // Si la clienta tiene saldo a favor, se usa solo como seña (como mucho, el precio del turno).
    // Si no llega al 50%, el turno sigue sin confirmar y paga el resto de la seña.
    private void aplicarSaldoAFavor(Turno turno, Cliente cliente) throws TurnoException {
        BigDecimal saldo = cliente.getSaldoAFavor();
        if(saldo == null) {
            return;
        }
        BigDecimal monto = saldo.min(turno.getPrecioFinal());
        if(monto.signum() <= 0) {
            return;
        }
        LocalDateTime ahora = LocalDateTime.now();
        try {
            turno.registrarPago(MetodoPago.SALDO_A_FAVOR, monto, ahora, TipoPago.SENA, ahora);
        } catch(PagoException e) {
            throw new TurnoException(e.getMessage());
        }
        cliente.setSaldoAFavor(saldo.subtract(monto));
        clienteRepository.save(cliente);
    }

    @Scheduled(cron = "0 */15 * * * *")
    @Transactional
    public void borrarTurnosSinConfirmarVencidos() {
        LocalDateTime ahora = LocalDateTime.now();
        List<Turno> yaEmpezados = turnoRepository
        .findByEstadoAndFechaLessThanEqual(Estado.SIN_CONFIRMAR, ahora.toLocalDate()).stream()
        .filter(t -> t.empezo(ahora) && t.getPagos().isEmpty())
        .toList();
        yaEmpezados.forEach(t -> {
        t.setEstado(Estado.CANCELADO);
        t.setDestinoSenia(DestinoSenia.SIN_SENIA);
        });
        turnoRepository.saveAll(yaEmpezados);
        List<Turno> vencidos = turnoRepository
            .findByEstadoAndFechaVencimientoSeniaBefore(Estado.SIN_CONFIRMAR, ahora);
        List<Turno> aBorrar = vencidos.stream()
            .filter(t -> t.getPagos().isEmpty())
            .toList();

        turnoRepository.deleteAll(aBorrar);
        // Los vencidos con una seña parcial (pagada con saldo a favor) no se borran:
        // el saldo vuelve a la clienta y el turno queda cancelado
        List<Turno> conSeniaParcial = vencidos.stream()
            .filter(t -> !t.getPagos().isEmpty())
            .toList();
        for(Turno t : conSeniaParcial) {
            Cliente cliente = t.getCliente();
            cliente.setSaldoAFavor(cliente.getSaldoAFavor().add(t.totalPagado()));
            clienteRepository.save(cliente);
            t.setEstado(Estado.CANCELADO);
            t.setDestinoSenia(DestinoSenia.SALDO_A_FAVOR);
        }
        turnoRepository.saveAll(conSeniaParcial);
    }

    // Marca como realizados los turnos confirmados que ya empezaron y están pagados por completo
    // (el saldo se puede registrar antes de la hora del turno).
    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void marcarTurnosRealizados() {
        LocalDateTime ahora = LocalDateTime.now();
        List<Turno> candidatos = turnoRepository.findByEstadoAndFechaLessThanEqual(Estado.CONFIRMADO, ahora.toLocalDate());
        List<Turno> cambiados = candidatos.stream()
            .filter(t -> t.pasarARealizadoSiCorresponde(ahora))
            .toList();
        turnoRepository.saveAll(cambiados);
    }

    // La admin marca que la clienta no vino. La seña queda retenida salvo que elija otra cosa.
    @Transactional
    public Turno marcarNoAsistio(long id, DestinoSenia destinoSenia) throws TurnoException {
        Turno turno = turnoRepository.findById(id)
            .orElseThrow(() -> new TurnoException("Turno no encontrado"));
        LocalDateTime ahora = LocalDateTime.now();
        if(turno.getEstado() != Estado.CONFIRMADO) {
            throw new TurnoException("Solo se puede marcar como no asistió un turno confirmado.");
        }
        if(!turno.empezo(ahora)) {
            throw new TurnoException("Todavía no se puede marcar como no asistió: el turno no empezó.");
        }
        if(turno.totalPagado().compareTo(turno.getPrecioFinal()) >= 0) {
            throw new TurnoException("El turno ya está pagado por completo, no se puede marcar como no asistió.");
        }
        DestinoSenia destino = destinoSenia == null ? DestinoSenia.RETENIDA : destinoSenia;
        if(destino != DestinoSenia.RETENIDA && destino != DestinoSenia.DEVUELTA && destino != DestinoSenia.SALDO_A_FAVOR) {
            throw new TurnoException("Destino de la seña inválido: puede quedar retenida, devuelta o pasar a saldo a favor.");
        }
        if(destino == DestinoSenia.SALDO_A_FAVOR) {
            Cliente cliente = turno.getCliente();
            if(cliente == null) {
                throw new TurnoException("El turno no tiene una clienta asociada para acreditarle el saldo a favor.");
            }
            cliente.setSaldoAFavor(cliente.getSaldoAFavor().add(turno.totalPagado(TipoPago.SENA)));
            clienteRepository.save(cliente);
        }
        turno.setDestinoSenia(destino);
        turno.setEstado(Estado.NO_ASISTIO);
        return turnoRepository.save(turno);
    }

    public BloqueoHorario crearBloqueo(Long idEsteticista, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
        String motivo, String nombreUsuarioLogueado) throws TurnoException {
        Usuario logueado = usuarioLogueado(nombreUsuarioLogueado);
        Long idDestino = idEsteticista;
        if(logueado.getRol() == TipoUsuario.ESTETICISTA) {
            if(idEsteticista != null && !idEsteticista.equals(logueado.getId())) {
                throw new TurnoException("Solo podés bloquear tu propia agenda.");
            }
            idDestino = logueado.getId();
        }
        if(idDestino == null) {
            throw new TurnoException("La esteticista es obligatoria.");
        }
        if(fecha == null || horaInicio == null || horaFin == null) {
            throw new TurnoException("La fecha, la hora de inicio y la hora de fin son obligatorias.");
        }
        if(!horaFin.isAfter(horaInicio)) {
            throw new TurnoException("La hora de fin tiene que ser posterior a la de inicio.");
        }
        if(LocalDateTime.of(fecha, horaFin).isBefore(LocalDateTime.now())) {
            throw new TurnoException("No se puede bloquear un horario en el pasado.");
        }
        Usuario esteticista = usuarioRepository.findById(idDestino)
            .orElseThrow(() -> new TurnoException("Esteticista no encontrada"));
        if(turnoRepository.contarSolapamientos(esteticista.getId(), fecha, horaInicio, horaFin,
            Estado.CANCELADO, SIN_TURNO) > 0) {
            throw new TurnoException("Hay turnos agendados en ese horario. Reprogramalos o cancelalos antes de bloquearlo.");
        }
        if(bloqueoHorarioRepository.contarSolapamientos(esteticista.getId(), fecha, horaInicio, horaFin) > 0) {
            throw new TurnoException("Ya hay un horario bloqueado que se superpone con ese.");
        }
        String motivoLimpio = motivo == null || motivo.isBlank() ? null : motivo.trim();
        if(motivoLimpio != null && motivoLimpio.length() > MAXIMO_MOTIVO) {
        throw new TurnoException("El motivo no puede superar los " + MAXIMO_MOTIVO + " caracteres.");
        }
        return bloqueoHorarioRepository.save(new BloqueoHorario(esteticista, fecha, horaInicio, horaFin, motivoLimpio));
    }

    public List<BloqueoHorario> listarBloqueos(LocalDate desde, LocalDate hasta, Long idEsteticista,
                                String nombreUsuarioLogueado) throws TurnoException {
        if(desde == null || hasta == null) {
            throw new TurnoException("Las fechas desde y hasta son obligatorias.");
        }
        if(desde.isAfter(hasta)) {
            throw new TurnoException("La fecha desde no puede ser posterior a la fecha hasta.");
        }
        Usuario logueado = usuarioLogueado(nombreUsuarioLogueado);
        //la esteticista solo ve sus propios bloqueos
        Long idFiltro = logueado.getRol() == TipoUsuario.ESTETICISTA ? logueado.getId() : idEsteticista;
        if(idFiltro == null) {
            return bloqueoHorarioRepository.findByFechaBetweenOrderByFechaAscHoraInicioAsc(desde, hasta);
        }
        return bloqueoHorarioRepository.findByEsteticistaIdAndFechaBetweenOrderByFechaAscHoraInicioAsc(idFiltro, desde, hasta);
    }

    public void eliminarBloqueo(long id, String nombreUsuarioLogueado) throws TurnoException {
        Usuario logueado = usuarioLogueado(nombreUsuarioLogueado);
        BloqueoHorario bloqueo = bloqueoHorarioRepository.findById(id)
            .orElseThrow(() -> new TurnoException("Bloqueo no encontrado"));
        if(logueado.getRol() == TipoUsuario.ESTETICISTA && !bloqueo.getEsteticista().getId().equals(logueado.getId())) {
            throw new TurnoException("Solo podés eliminar los bloqueos de tu propia agenda.");
        }
        bloqueoHorarioRepository.delete(bloqueo);
    }

    private Usuario usuarioLogueado(String nombreUsuario) throws TurnoException {
        Usuario logueado = usuarioRepository.findByNombreUsuarioIgnoreCase(nombreUsuario);
        if(logueado == null) {
            throw new TurnoException("Usuario no encontrado");
        }
        return logueado;
    }

    


// MÉTODOS DE VALIDACIONES

     private void validarDisponibilidad(Usuario esteticista, LocalDate fecha, LocalTime hora, LocalTime horaFin, long idTurnoExcluido) throws TurnoException {
        long solapados = turnoRepository.contarSolapamientos(esteticista.getId(), fecha, hora, horaFin,
            Estado.CANCELADO, idTurnoExcluido);
        if(solapados > 0) {
            throw new TurnoException("La esteticista ya tiene un turno en ese horario.");
        }
    }

    private void validarSinBloqueo(Usuario esteticista, LocalDate fecha, LocalTime hora, LocalTime horaFin) throws TurnoException {
        if(bloqueoHorarioRepository.contarSolapamientos(esteticista.getId(), fecha, hora, horaFin) > 0) {
            throw new TurnoException("La esteticista tiene ese horario bloqueado.");
        }
    }

    private void validarDisponibilidadCliente(Cliente cliente, LocalDate fecha, LocalTime hora, LocalTime horaFin, long idTurnoExcluido) throws TurnoException {
        long solapados = turnoRepository.contarSolapamientosDeCliente(cliente.getId(), fecha, hora, horaFin,
            Estado.CANCELADO, idTurnoExcluido);
        if(solapados > 0) {
            throw new TurnoException("La clienta ya tiene un turno en ese horario.");
        }
    }

    private void validarEsteticistaHabilitada(Servicio servicio, Usuario esteticista) throws TurnoException {
    boolean habilitada = servicio.getEsteticistasHabilitadas().stream().anyMatch(e -> e.getId().equals(esteticista.getId()));
    if(!habilitada) {
        throw new TurnoException("La esteticista no está habilitada para este servicio.");
        }
    }
}