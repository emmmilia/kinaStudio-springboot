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
import com.kinastudio.webapp.dominio.excepciones.TurnoException;
import com.kinastudio.webapp.dominio.repositorios.PagoRepository;
import com.kinastudio.webapp.dominio.repositorios.ServicioRepository;
import com.kinastudio.webapp.dominio.repositorios.UsuarioRepository;

// Pruebas del registro de pagos de un turno, a través de la Fachada.
// Corren contra la base H2 en memoria; @Transactional deshace lo que guarda cada test.
@SpringBootTest(properties = { "KINA_ADMIN_EMAIL=", "KINA_ADMIN_PASSWORD=" })
@Transactional
class SistemaPagoTest {

    private static final BigDecimal SENIA = new BigDecimal("600.00");

    @Autowired
    private Fachada fachada;

    @Autowired
    private PagoRepository pagoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    private Turno agendarTurno() throws TurnoException {
        Usuario ana = usuarioRepository.save(new Usuario("ana.pagos@kina.test", "ana.pagos",
                "hash-de-prueba", "Ana", TipoUsuario.ESTETICISTA));
        Servicio manicura = servicioRepository.save(new Servicio("Manicura", List.of(ana), 60,
                List.of(), new BigDecimal("1200.00")));
        return fachada.crearTurno(LocalDate.now().plusDays(7), LocalTime.of(10, 0), ana.getId(),
                manicura.getId(), null, "Lucía Pérez", "lucia@kina.test");
    }

    @Test
    void registraUnPagoAsociadoAlTurno() throws TurnoException, PagoException {
        Turno turno = agendarTurno();

        fachada.registrarPago(MetodoPago.TRANSFERENCIA, SENIA, LocalDateTime.now(), TipoPago.SENA, turno.getId());

        List<Pago> pagos = pagoRepository.findAll();
        assertEquals(1, pagos.size());
        assertEquals(turno.getId(), pagos.get(0).getTurno().getId());
        assertEquals(TipoPago.SENA, pagos.get(0).getTipo());
        assertEquals(0, SENIA.compareTo(pagos.get(0).getMonto()));
    }

    @Test
    void noRegistraUnPagoDeUnTurnoInexistente() {
        assertThrows(PagoException.class, () -> fachada.registrarPago(MetodoPago.EFECTIVO, SENIA,
                LocalDateTime.now(), TipoPago.SENA, 999999L));
    }
}
