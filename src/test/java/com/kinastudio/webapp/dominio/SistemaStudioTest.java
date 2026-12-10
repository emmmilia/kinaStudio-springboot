package com.kinastudio.webapp.dominio;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.kinastudio.webapp.dominio.excepciones.ClienteException;
import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.ServicioRepository;
import com.kinastudio.webapp.dominio.repositorios.TurnoRepository;
import com.kinastudio.webapp.dominio.repositorios.UsuarioRepository;

@SpringBootTest(properties = { "KINA_ADMIN_EMAIL=", "KINA_ADMIN_PASSWORD=" })
@Transactional
class SistemaStudioTest {

    @Autowired
    private SistemaStudio sistema;

    @Autowired
    private ClienteRepository repositorio;

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    // Un turno de la clienta, guardado directo (lo que importa acá es que el cliente tenga turnos)
    private void agendarTurnoDe(Cliente cliente) {
        Usuario ana = usuarioRepository.save(new Usuario("ana.clientes@kina.test", "ana.clientes",
                "hash-de-prueba", "Ana", TipoUsuario.ESTETICISTA));
        Servicio manicura = servicioRepository.save(new Servicio("Manicura", List.of(ana), 60,
                List.of(), new BigDecimal("1200.00")));
        turnoRepository.save(new Turno(LocalDate.now().plusDays(7), LocalTime.of(10, 0), ana, manicura,
                manicura.getPrecioBase(), cliente, cliente.getNombreCompleto(), cliente.getEmail(),
                cliente.getTelefono(), LocalDateTime.now().plusHours(48), LocalTime.of(11, 0)));
    }

    // ---------- Crear ----------

    @Test
    void creaUnClienteValido() throws ClienteException {
        Cliente c = sistema.crearCliente("Ana Pérez", "ana@mail.com", "099123456", "notas");
        assertNotNull(c.getId());
        assertEquals("Ana Pérez", c.getNombreCompleto());
        assertEquals(1, repositorio.count());
    }

    @Test
    void rechazaNombreVacio() {
        ClienteException ex = assertThrows(ClienteException.class, () ->
            sistema.crearCliente("  ", "ana@mail.com", "099123456", null));
        assertEquals("El nombre completo es obligatorio.", ex.getMessage());
    }

    @Test
    void rechazaTelefonoVacio() {
        ClienteException ex = assertThrows(ClienteException.class, () ->
            sistema.crearCliente("Ana Pérez", "ana@mail.com", " ", null));
        assertEquals("El teléfono es obligatorio.", ex.getMessage());
    }

    @Test
    void rechazaEmailInvalido() {
        for (String invalido : new String[] { "no-es-un-mail", "ana@", "@mail.com", "ana@mail", "ana@@mail.com" }) {
            ClienteException ex = assertThrows(ClienteException.class, () ->
                sistema.crearCliente("Ana Pérez", invalido, "099123456", null));
            assertEquals("El email no es válido.", ex.getMessage());
        }
    }

    @Test
    void guardaElTelefonoNormalizado() throws ClienteException {
        Cliente c = sistema.crearCliente("Ana Pérez", "ana@mail.com", "+598 99 123 456", null);
        assertEquals("59899123456", c.getTelefono());
    }

    @Test
    void rechazaTelefonoRepetidoAunqueVengaEscritoDistinto() throws ClienteException {
        sistema.crearCliente("Ana Pérez", "ana@mail.com", "099123456", null);

        ClienteException ex = assertThrows(ClienteException.class, () ->
            sistema.crearCliente("Otra Ana", "otra@mail.com", "+598 99 123 456", null));

        assertEquals("Ya existe un cliente con ese teléfono.", ex.getMessage());
        assertEquals(1, repositorio.count());
    }

        // ---------- Listar ----------

    @Test
    void listarSinClientesDevuelveVacio() throws ClienteException {
        assertTrue(sistema.listarClientes().isEmpty());
    }

    @Test
    void listarDevuelveTodosLosClientes() throws ClienteException {
        sistema.crearCliente("Ana Pérez", "ana@mail.com", "099123456", null);
        sistema.crearCliente("Luz Gómez", "luz@mail.com", "099654321", null);
        assertEquals(2, sistema.listarClientes().size());
    }


        // ---------- Buscar ----------

    @Test
    void buscarDevuelveLaClientaConSaldoEnCero() throws ClienteException {
        Cliente c = sistema.crearCliente("Ana Pérez", "ana@mail.com", "099123456", null);

        Cliente encontrada = sistema.buscarCliente(c.getId());

        assertEquals("Ana Pérez", encontrada.getNombreCompleto());
        assertEquals(0, BigDecimal.ZERO.compareTo(encontrada.getSaldoAFavor()));
    }

    @Test
    void buscarDevuelveElSaldoAFavorGuardado() throws ClienteException {
        Cliente c = sistema.crearCliente("Ana Pérez", "ana@mail.com", "099123456", null);
        c.setSaldoAFavor(new BigDecimal("500.00"));
        repositorio.save(c);

        Cliente encontrada = sistema.buscarCliente(c.getId());

        assertEquals(0, new BigDecimal("500.00").compareTo(encontrada.getSaldoAFavor()));
    }

    @Test
    void buscarFallaSiNoExiste() {
        ClienteException ex = assertThrows(ClienteException.class, () ->
            sistema.buscarCliente(9999L));
        assertEquals("Cliente no encontrado", ex.getMessage());
    }

        // ---------- Modificar ----------

    @Test
    void modificarGuardaLosDatosNuevos() throws ClienteException {
        Cliente c = sistema.crearCliente("Ana Pérez", "ana@mail.com", "099123456", null);

        Cliente modificado = sistema.modificarCliente(c.getId(), "Ana Gómez", "nuevo@mail.com", "098000000", "vip");

        assertEquals("Ana Gómez", modificado.getNombreCompleto());
        assertEquals("nuevo@mail.com", modificado.getEmail());
        assertEquals("59898000000", modificado.getTelefono());
        assertEquals("vip", modificado.getNotas());
    }

    @Test
    void modificarRechazaElTelefonoDeOtroCliente() throws ClienteException {
        sistema.crearCliente("Ana Pérez", "ana@mail.com", "099123456", null);
        Cliente luz = sistema.crearCliente("Luz Gómez", "luz@mail.com", "099654321", null);

        ClienteException ex = assertThrows(ClienteException.class, () ->
            sistema.modificarCliente(luz.getId(), "Luz Gómez", "luz@mail.com", "099 123 456", null));

        assertEquals("Ya existe un cliente con ese teléfono.", ex.getMessage());
    }

    @Test
    void modificarPermiteConservarElPropioTelefono() throws ClienteException {
        Cliente c = sistema.crearCliente("Ana Pérez", "ana@mail.com", "099123456", null);

        Cliente modificado = sistema.modificarCliente(c.getId(), "Ana Gómez", "ana@mail.com", "099 123 456", null);

        assertEquals("Ana Gómez", modificado.getNombreCompleto());
        assertEquals("59899123456", modificado.getTelefono());
    }

    @Test
    void modificarConTelefonoInvalidoNoCambiaNada() throws ClienteException {
        Cliente c = sistema.crearCliente("Ana Pérez", "ana@mail.com", "099123456", null);

        assertThrows(ClienteException.class, () ->
            sistema.modificarCliente(c.getId(), "Otro Nombre", "ana@mail.com", "123", null));

        assertEquals("Ana Pérez", c.getNombreCompleto());
    }

    @Test
    void modificarFallaSiNoExiste() {
        ClienteException ex = assertThrows(ClienteException.class, () ->
            sistema.modificarCliente(9999L, "Ana", "a@mail.com", "099", null));
        assertEquals("Cliente no encontrado", ex.getMessage());
    }

        // ---------- Eliminar ----------

    @Test
    void eliminarBorraElCliente() throws ClienteException {
        Cliente c = sistema.crearCliente("Ana Pérez", "ana@mail.com", "099123456", null);

        sistema.eliminarCliente(c.getId());

        assertFalse(repositorio.existsById(c.getId()));
        assertEquals(0, repositorio.count());
    }

    @Test
    void noEliminaUnClienteQueTieneTurnos() throws ClienteException {
        Cliente c = sistema.crearCliente("Ana Pérez", "ana@mail.com", "099123456", null);
        agendarTurnoDe(c);

        ClienteException ex = assertThrows(ClienteException.class, () -> sistema.eliminarCliente(c.getId()));

        assertEquals("No se puede eliminar un cliente que tiene turnos.", ex.getMessage());
        assertTrue(repositorio.existsById(c.getId()));
    }

    @Test
    void eliminarFallaSiNoExiste() {
        ClienteException ex = assertThrows(ClienteException.class, () ->
            sistema.eliminarCliente(9999L));
        assertEquals("Cliente no encontrado", ex.getMessage());
    }
}