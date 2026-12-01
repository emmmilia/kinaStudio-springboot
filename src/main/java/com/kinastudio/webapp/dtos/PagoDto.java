package com.kinastudio.webapp.dtos;

import com.kinastudio.webapp.dominio.MetodoPago;
import com.kinastudio.webapp.dominio.Pago;
import com.kinastudio.webapp.dominio.TipoPago;

public class PagoDto {
    public long id;
    public MetodoPago metodoPago;
    public String monto;
    public String fechaPago;
    public TipoPago tipo;

    public PagoDto(Pago pago) {
        this.id = pago.getId();
        this.metodoPago = pago.getMetodoPago();
        this.monto = pago.getMonto().toString();
        this.fechaPago = pago.getFechaPago().toString();
        this.tipo = pago.getTipo();
    }

}
