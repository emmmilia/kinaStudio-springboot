package com.kinastudio.webapp.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.kinastudio.webapp.dominio.excepciones.PagoException;
import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.PagoRepository;

@Service 
public class SistemaPago {

    private final PagoRepository pagoRepository;
    private final ClienteRepository clienteRepository;
    
    public SistemaPago(PagoRepository pagoRepository, ClienteRepository clienteRepository) {
        this.pagoRepository = pagoRepository;
        this.clienteRepository = clienteRepository;
    }

    public void registrarPago(MetodoPago metodoPago, BigDecimal monto, LocalDateTime fechaPago, TipoPago type, Turno turno) throws PagoException {
        Pago pago = new Pago(metodoPago, monto, fechaPago, type, turno);
        pagoRepository.save(pago);
    }
}
