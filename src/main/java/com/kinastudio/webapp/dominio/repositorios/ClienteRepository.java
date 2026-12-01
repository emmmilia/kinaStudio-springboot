package com.kinastudio.webapp.dominio.repositorios;

import java.util.ArrayList;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kinastudio.webapp.dominio.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Cliente findByTelefono(String telefono);
    ArrayList<Cliente> findByNombreCompletoContainingIgnoreCase(String nombre);

    boolean existsByTelefono(String telefono);

    boolean existsByTelefonoAndIdNot(String telefono, Long id);
}