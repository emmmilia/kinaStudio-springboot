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

import com.kinastudio.webapp.dominio.excepciones.PagoException;
import com.kinastudio.webapp.dominio.repositorios.ServicioRepository;
import com.kinastudio.webapp.dominio.repositorios.TurnoRepository;
import com.kinastudio.webapp.dominio.repositorios.UsuarioRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

// Pruebas del registro de pagos de un turno, a través de la Fachada.
// Corren contra la base H2 en memoria; @Transactional deshace lo que guarda cada test.
@SpringBootTest(properties = { "KINA_ADMIN_EMAIL=", "KINA_ADMIN_PASSWORD=", "KINA_MAIL_USER=" })
@Transactional
class SistemaPagoTest {

    private static final BigDecimal SENIA = new BigDecimal("600.00");

    @Autowired
    private Fachada fachada;

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private SistemaPago sistemaPago;

    @PersistenceContext
    private EntityManager entityManager;

    private Turno agendarTurno() throws Exception {
        Usuario ana = usuarioRepository.save(new Usuario("ana.pagos@kina.test", "ana.pagos",
                "hash-de-prueba", "Ana", TipoUsuario.ESTETICISTA));
        Servicio manicura = servicioRepository.save(new Servicio("Manicura", List.of(ana), 60,
                List.of(), new BigDecimal("1200.00")));
        return fachada.crearTurno(LocalDate.now().plusDays(7), LocalTime.of(10, 0), ana.getId(),
                manicura.getId(), "Lucía Pérez", "lucia@kina.test", "099123456", null, null);
    }

    @Test
    void registraUnPagoAsociadoAlTurno() throws Exception {
        Turno turno = agendarTurno();

        fachada.registrarPago(MetodoPago.TRANSFERENCIA, SENIA, LocalDateTime.now(), TipoPago.SENA, turno.getId());

        // Se vacía la memoria de JPA para leer el turno de nuevo desde la base
        entityManager.flush();
        entityManager.clear();
        List<Pago> pagos = turnoRepository.findById(turno.getId()).orElseThrow().getPagos();

        assertEquals(1, pagos.size());
        assertEquals(TipoPago.SENA, pagos.get(0).getTipo());
        assertEquals(0, SENIA.compareTo(pagos.get(0).getMonto()));
    }

    @Test
    void noRegistraUnPagoDeUnTurnoInexistente() {
        assertThrows(PagoException.class, () -> fachada.registrarPago(MetodoPago.EFECTIVO, SENIA,
                LocalDateTime.now(), TipoPago.SENA, 999L));
    }

    // ---------- Modificar ----------

    // Registra una seña y devuelve el pago, leído de nuevo desde la base
    private Pago registrarSenia() throws Exception {
        Turno turno = agendarTurno();
        fachada.registrarPago(MetodoPago.TRANSFERENCIA, SENIA, LocalDateTime.now(), TipoPago.SENA, turno.getId());
        entityManager.flush();
        entityManager.clear();
        return turnoRepository.findById(turno.getId()).orElseThrow().getPagos().get(0);
    }

    @Test
    void modificaLosDatosDelPago() throws Exception {
        Pago pago = registrarSenia();
        BigDecimal nuevoMonto = new BigDecimal("1200.00");
        LocalDateTime nuevaFecha = LocalDateTime.now().minusDays(1).withNano(0);

        Pago modificado = sistemaPago.modificarPago(pago.getId(), MetodoPago.EFECTIVO, nuevoMonto,
                nuevaFecha, TipoPago.SENA);

        assertEquals(MetodoPago.EFECTIVO, modificado.getMetodoPago());
        assertEquals(0, nuevoMonto.compareTo(modificado.getMonto()));
        assertEquals(nuevaFecha, modificado.getFechaPago());
        assertEquals(TipoPago.SENA, modificado.getTipo());
    }

    @Test
    void elPagoModificadoSigueEnElTurno() throws Exception {
        Pago pago = registrarSenia();

        sistemaPago.modificarPago(pago.getId(), MetodoPago.EFECTIVO, SENIA, LocalDateTime.now(), TipoPago.SENA);
        entityManager.flush();
        entityManager.clear();

        Turno turno = turnoRepository.findAll().get(0);
        assertEquals(1, turno.getPagos().size());
        assertEquals(MetodoPago.EFECTIVO, turno.getPagos().get(0).getMetodoPago());
    }

    @Test
    void noModificaUnPagoInexistente() {
        assertThrows(PagoException.class, () -> sistemaPago.modificarPago(999999L, MetodoPago.EFECTIVO,
                SENIA, LocalDateTime.now(), TipoPago.SENA));
    }

    @Test
    void noSePuedeRegistrarSaldoAFavorAMano() throws Exception {
        Turno turno = agendarTurno();

        assertThrows(PagoException.class, () -> fachada.registrarPago(MetodoPago.SALDO_A_FAVOR, SENIA,
                LocalDateTime.now(), TipoPago.SENA, turno.getId()));
    }
}
