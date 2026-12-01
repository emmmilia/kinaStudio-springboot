package com.kinastudio.webapp.dominio.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kinastudio.webapp.dominio.Pago;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    
}
