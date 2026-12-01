package com.kinastudio.webapp.presentadores;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.kinastudio.webapp.dominio.Fachada;
import com.kinastudio.webapp.dominio.MetodoPago;
import com.kinastudio.webapp.dominio.TipoPago;
import com.kinastudio.webapp.dominio.Turno;
import com.kinastudio.webapp.dominio.excepciones.PagoException;

@RestController 
@RequestMapping("/pagos")
public class PresentadorPago {
    private Fachada fachada;

    public PresentadorPago(Fachada fachada) {
        this.fachada = fachada;
    }

    @PostMapping("/registrarPago")
    public Commands registrarPago(@RequestParam MetodoPago metodoPago, @RequestParam BigDecimal monto,
            @RequestParam LocalDateTime fechaPago, @RequestParam TipoPago tipo,
            @RequestParam long idTurno) throws PagoException {
        fachada.registrarPago(metodoPago, monto, fechaPago, tipo, idTurno);
        return Commands.create(new Command("pagoRegistrado", "El pago ha sido registrado exitosamente."));
    }
    
}
