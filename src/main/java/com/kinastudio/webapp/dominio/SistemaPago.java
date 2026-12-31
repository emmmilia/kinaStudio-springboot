package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kinastudio.webapp.dominio.excepciones.PagoException;
import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.PagoRepository;
import com.kinastudio.webapp.dominio.repositorios.TurnoRepository;

@Service
public class SistemaPago {

    private final PagoRepository pagoRepository;
    private final ClienteRepository clienteRepository;
    private final TurnoRepository turnoRepository;
    private final ServicioEmail servicioEmail;

    public SistemaPago(PagoRepository pagoRepository, ClienteRepository clienteRepository, TurnoRepository turnoRepository, ServicioEmail servicioEmail) {
        this.pagoRepository = pagoRepository;
        this.clienteRepository = clienteRepository;
        this.turnoRepository = turnoRepository;
        this.servicioEmail = servicioEmail;
    }

    @Transactional
    public Pago registrarPago(Long idTurno, MetodoPago metodoPago, BigDecimal monto,
                        LocalDateTime fechaPago, TipoPago tipo) throws PagoException {
        if(metodoPago == MetodoPago.SALDO_A_FAVOR) {
            throw new PagoException("El saldo a favor se aplica automáticamente al agendar el turno, no se puede registrar a mano.");
        }
        Turno turno = turnoRepository.findById(idTurno)
            .orElseThrow(() -> new PagoException("Turno no encontrado"));
        // las reglas de estado y de montos viven en Turno (el mismo criterio que usa SistemaAgenda)
        Pago pago = turno.registrarPago(metodoPago, monto, fechaPago, tipo, LocalDateTime.now());
        turnoRepository.save(turno);
        if(tipo == TipoPago.SENA && turno.getEstado() != Estado.SIN_CONFIRMAR) {
            servicioEmail.enviarConfirmacion(turno);
        }
        return pago;
    }

    public Pago modificarPago(Long id, MetodoPago metodoPago, BigDecimal monto, LocalDateTime fechaPago, TipoPago tipo) throws PagoException {
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new PagoException("Pago no encontrado"));
            pago.setMetodoPago(metodoPago);
            pago.setMonto(monto);
            pago.setFechaPago(fechaPago);
            pago.setTipo(tipo);
        return pagoRepository.save(pago);
        }
    }

