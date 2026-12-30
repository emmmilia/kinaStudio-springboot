package com.kinastudio.webapp.presentadores;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kinastudio.webapp.dominio.BloqueoHorario;
import com.kinastudio.webapp.dominio.DestinoSenia;
import com.kinastudio.webapp.dominio.Fachada;
import com.kinastudio.webapp.dominio.Turno;
import com.kinastudio.webapp.dominio.excepciones.ClienteException;
import com.kinastudio.webapp.dominio.excepciones.TurnoException;
import com.kinastudio.webapp.dtos.BloqueoHorarioDto;
import com.kinastudio.webapp.dtos.TurnoDto;

@RestController
@RequestMapping("/agenda")
public class PresentadorAgenda {

    private Fachada fachada;

    public PresentadorAgenda(Fachada fachada) {
        this.fachada = fachada;
    }

    @PostMapping("/turnos/crear")
    public Commands crearTurno(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime hora, @RequestParam Long idEsteticista,
        @RequestParam long idServicio, @RequestParam String telefonoCliente, @RequestParam(required = false) String nombreCliente, @RequestParam(required = false) String mailCliente,
        @RequestParam(required = false) Integer duracionMin, @RequestParam(required = false) BigDecimal precioFinal) throws TurnoException, ClienteException {
        Turno nuevo = fachada.crearTurno(fecha, hora, idEsteticista, idServicio, nombreCliente, mailCliente, telefonoCliente, duracionMin, precioFinal);
        return Commands.create(new Command("nuevoTurno", new TurnoDto(nuevo)));
    }

    @GetMapping("/turnos")
    public Commands listarTurnos(Authentication auth, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        @RequestParam(required = false) Long idEsteticista) throws TurnoException {
        List<TurnoDto> turnos = fachada.listarTurnos(desde, hasta, idEsteticista, auth.getName()).stream().map(TurnoDto::new).toList();
        return Commands.create(new Command("listarTurnos", turnos));
    }

    @PutMapping("/turnos/{id}")
    public Commands modificarTurno(@PathVariable long id, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime hora,
        @RequestParam Long idEsteticista, @RequestParam long idServicio,
        @RequestParam(required = false) Integer duracionMin, @RequestParam(required = false) BigDecimal precioFinal) throws TurnoException {
        Turno turno = fachada.modificarTurno(id, fecha, hora, idEsteticista, idServicio, duracionMin, precioFinal);
        return Commands.create(new Command("modificarTurno", new TurnoDto(turno)));
    }

    @PutMapping("/turnos/{id}/cancelar")
    public Commands cancelarTurno(@PathVariable long id, @RequestParam(defaultValue = "false") boolean devolverSenia) throws TurnoException {
        Turno turno = fachada.cancelarTurno(id, devolverSenia);
        return Commands.create(new Command("cancelarTurno", new TurnoDto(turno)));
    }

    @PutMapping("/turnos/{id}/noasistio")
    public Commands marcarNoAsistio(@PathVariable long id, @RequestParam(required = false) DestinoSenia destinoSenia) throws TurnoException {
        Turno turno = fachada.marcarNoAsistio(id, destinoSenia);
        return Commands.create(new Command("noAsistio", new TurnoDto(turno)));
    }

    @PostMapping("/bloqueos/crear")
    public Commands crearBloqueo(Authentication auth, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaInicio, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaFin,
        @RequestParam(required = false) Long idEsteticista, @RequestParam(required = false) String motivo) throws TurnoException {
        BloqueoHorario nuevo = fachada.crearBloqueo(idEsteticista, fecha, horaInicio, horaFin, motivo, auth.getName());
        return Commands.create(new Command("nuevoBloqueo", new BloqueoHorarioDto(nuevo)));
    }

    @GetMapping("/bloqueos")
    public Commands listarBloqueos(Authentication auth, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
        @RequestParam(required = false) Long idEsteticista) throws TurnoException {
        List<BloqueoHorarioDto> bloqueos = fachada.listarBloqueos(desde, hasta, idEsteticista, auth.getName()).stream().map(BloqueoHorarioDto::new).toList();
        return Commands.create(new Command("listarBloqueos", bloqueos));
    }

    @DeleteMapping("/bloqueos/{id}")
    public Commands eliminarBloqueo(Authentication auth, @PathVariable long id) throws TurnoException {
        fachada.eliminarBloqueo(id, auth.getName());
        return Commands.create(new Command("eliminarBloqueo", id));
    }
}