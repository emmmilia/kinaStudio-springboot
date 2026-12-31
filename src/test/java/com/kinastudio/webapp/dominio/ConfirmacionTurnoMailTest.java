package com.kinastudio.webapp.dominio;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.ServicioRepository;
import com.kinastudio.webapp.dominio.repositorios.UsuarioRepository;

//El servicio de mail es falso (mock): no se envía nada, solo se cuentan las llamadas.
@SpringBootTest(properties = { "KINA_ADMIN_EMAIL=", "KINA_ADMIN_PASSWORD=" })
@Transactional
class ConfirmacionTurnoMailTest {

    private static final LocalDate FECHA = LocalDate.now().plusDays(7);
    private static final LocalTime DIEZ = LocalTime.of(10, 0);
    private static final BigDecimal MITAD = new BigDecimal("600.00");
    private static final String TELEFONO = "099123456";

    @MockitoBean
    private ServicioEmail servicioEmail;

    @Autowired
    private Fachada fachada;

    @Autowired
    private SistemaStudio sistemaStudio;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    private Usuario ana;
    private Servicio manicura;

    @BeforeEach
    void preparar() {
        ana = usuarioRepository.save(new Usuario("ana.mail@kina.test", "ana.mail",
                "hash-de-prueba", "Ana", TipoUsuario.ESTETICISTA));
        manicura = servicioRepository.save(new Servicio("Manicura", List.of(ana), 60,
                List.of(), new BigDecimal("1200.00")));
    }

    private Turno agendar() throws Exception {
        return fachada.crearTurno(FECHA, DIEZ, ana.getId(), manicura.getId(),
                "Lucía Pérez", "lucia@kina.test", TELEFONO, null, null);
    }

    private void darSaldoALucia(String saldo) throws Exception {
        Cliente lucia = sistemaStudio.crearCliente("Lucía Pérez", "lucia@kina.test", TELEFONO, null);
        lucia.setSaldoAFavor(new BigDecimal(saldo));
        clienteRepository.save(lucia);
    }

    @Test
    void laSeniaMandaElMailYElSaldoNoLoRepite() throws Exception {
        Turno turno = agendar();
        verify(servicioEmail, never()).enviarConfirmacion(any());

        fachada.registrarPago(MetodoPago.TRANSFERENCIA, MITAD, LocalDateTime.now(), TipoPago.SENA, turno.getId());
        fachada.registrarPago(MetodoPago.TRANSFERENCIA, MITAD, LocalDateTime.now(), TipoPago.SALDO, turno.getId());

        verify(servicioEmail, times(1)).enviarConfirmacion(turno);
    }

    @Test
    void siElSaldoAFavorCubreLaSeniaMandaElMailAlAgendar() throws Exception {
        darSaldoALucia("800.00");

        Turno turno = agendar();

        verify(servicioEmail, times(1)).enviarConfirmacion(turno);
    }

    @Test
    void siAlBajarElPrecioSeConfirmaMandaElMail() throws Exception {
        darSaldoALucia("500.00");
        Turno turno = agendar();
        verify(servicioEmail, never()).enviarConfirmacion(any());

        //Con el precio en 1000, los 500 ya pagados son el 50%
        fachada.modificarTurno(turno.getId(), FECHA, DIEZ, ana.getId(), manicura.getId(),
                null, new BigDecimal("1000.00"));

        verify(servicioEmail, times(1)).enviarConfirmacion(turno);
    }
}