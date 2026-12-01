package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.kinastudio.webapp.dominio.excepciones.PagoException;
import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.PagoRepository;
import com.kinastudio.webapp.dominio.repositorios.TurnoRepository;

@Service 
public class SistemaPago {

    private final PagoRepository pagoRepository;
    private final ClienteRepository clienteRepository;
    private final TurnoRepository turnoRepository;
    
    public SistemaPago(PagoRepository pagoRepository, ClienteRepository clienteRepository, TurnoRepository turnoRepository) {
        this.pagoRepository = pagoRepository;
        this.clienteRepository = clienteRepository;
        this.turnoRepository = turnoRepository;
    }

    public void registrarPago(MetodoPago metodoPago, BigDecimal monto, LocalDateTime fechaPago, TipoPago tipo, long idTurno) throws PagoException {
    Turno turno = turnoRepository.findById(idTurno)
        .orElseThrow(() -> new PagoException("Turno no encontrado"));
    Pago pago = new Pago(metodoPago, monto, fechaPago, tipo, turno);
    pagoRepository.save(pago);
}
}
