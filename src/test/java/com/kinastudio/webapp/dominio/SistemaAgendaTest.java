package com.kinastudio.webapp.dominio;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.kinastudio.webapp.dominio.excepciones.TurnoException;
import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.PagoRepository;
import com.kinastudio.webapp.dominio.repositorios.ServicioRepository;
import com.kinastudio.webapp.dominio.repositorios.TurnoRepository;
import com.kinastudio.webapp.dominio.repositorios.UsuarioRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

// Pruebas de la agenda: crear (RF.14), ver (RF.15), modificar y cancelar (RF.16)
// y el borrado automático de turnos sin confirmar con la seña vencida.
// Corren contra la base H2 en memoria; @Transactional deshace lo que guarda cada test.
@SpringBootTest(properties = { "KINA_ADMIN_EMAIL=", "KINA_ADMIN_PASSWORD=" })
@Transactional
class SistemaAgendaTest {

    private static final BigDecimal PRECIO = new BigDecimal("1200.00");
    private static final BigDecimal SENIA = new BigDecimal("600.00");
    private static final int TIEMPO = 60;
    private static final LocalDate EN_UNA_SEMANA = LocalDate.now().plusDays(7);
    private static final LocalTime DIEZ = LocalTime.of(10, 0);
    private static final long ID_INEXISTENTE = 999999L;

    @Autowired
    private SistemaAgenda sistema;

    @Autowired
    private Fachada fachada;

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PagoRepository pagoRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private Usuario ana;
    private Usuario bea;
    private Usuario admin;
    private Servicio manicura;

    @BeforeEach
    void preparar() {
        ana = crearUsuario("ana", TipoUsuario.ESTETICISTA);
        bea = crearUsuario("bea", TipoUsuario.ESTETICISTA);
        admin = crearUsuario("admin.agenda", TipoUsuario.ADMINISTRADOR);
        // Solo ana está habilitada para la manicura
        manicura = crearServicio("Manicura", List.of(ana), TIEMPO, PRECIO);
    }

    // ---------- Ayudas ----------

    private Usuario crearUsuario(String usuario, TipoUsuario rol) {
        return usuarioRepository.save(new Usuario(usuario + "@kina.test", usuario,
                "hash-de-prueba", "Usuario " + usuario, rol));
    }

    private Servicio crearServicio(String nombre, List<Usuario> habilitadas, int tiempo, BigDecimal precio) {
        return servicioRepository.save(new Servicio(nombre, habilitadas, tiempo, List.of(), precio));
    }

    private Cliente crearCliente() {
        return clienteRepository.save(new Cliente("Lucía Pérez", "lucia@kina.test", "099123456", null));
    }

    private Turno agendarClientaNueva(LocalDate fecha, LocalTime hora) throws TurnoException {
        return sistema.crearTurno(fecha, hora, ana.getId(), manicura.getId(), null,
                "Lucía Pérez", "lucia@kina.test");
    }

    private Turno agendarClientaNueva() throws TurnoException {
        return agendarClientaNueva(EN_UNA_SEMANA, DIEZ);
    }

    private void pagarSenia(Turno turno) {
        pagoRepository.save(new Pago(MetodoPago.TRANSFERENCIA, SENIA, LocalDateTime.now(), TipoPago.SENA, turno));
        turno.setEstado(Estado.CONFIRMADO);
        turnoRepository.save(turno);
    }

    // Guarda lo pendiente y vacía la memoria de JPA, así lo próximo se lee de la base
    // (por ejemplo, para que la lista de pagos del turno incluya los recién guardados).
    private void sincronizar() {
        entityManager.flush();
        entityManager.clear();
    }

    private Turno releer(long id) {
        sincronizar();
        return turnoRepository.findById(id).orElseThrow();
    }

    // ---------- Crear (RF.14) ----------

    @Test
    void creaTurnoSinConfirmarParaClientaNueva() throws TurnoException {
        Turno t = releer(agendarClientaNueva().getId());

        assertTrue(t.getId() > 0);
        assertEquals(Estado.SIN_CONFIRMAR, t.getEstado());
        assertNull(t.getCliente());
        assertEquals("Lucía Pérez", t.getNombreCliente());
        assertEquals("lucia@kina.test", t.getMailCliente());
        assertEquals(ana.getId(), t.getEsteticista().getId());
        assertEquals(manicura.getId(), t.getServicio().getId());
    }

    @Test
    void calculaHoraFinConLaDuracionDelServicio() throws TurnoException {
        Turno t = agendarClientaNueva();

        assertEquals(LocalTime.of(11, 0), t.getHoraFin());
    }

    @Test
    void elPrecioFinalArrancaIgualAlPrecioBase() throws TurnoException {
        Turno t = agendarClientaNueva();

        assertEquals(0, PRECIO.compareTo(t.getPrecioFinal()));
    }

    @Test
    void laSeniaVenceEn48Horas() throws TurnoException {
        LocalDateTime antes = LocalDateTime.now();
        Turno t = agendarClientaNueva();

        assertFalse(t.getFechaVencimientoSenia().isBefore(antes.plusHours(48)));
        assertTrue(t.getFechaVencimientoSenia().isBefore(antes.plusHours(49)));
    }

    @Test
    void conClientaExistenteUsaSusDatos() throws TurnoException {
        Cliente lucia = crearCliente();

        Turno t = sistema.crearTurno(EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId(),
                lucia.getId(), "Otro nombre", "otro@kina.test");

        assertEquals(lucia.getId(), t.getCliente().getId());
        assertEquals("Lucía Pérez", t.getNombreCliente());
        assertEquals("lucia@kina.test", t.getMailCliente());
    }

    @Test
    void noCreaSinFecha() {
        assertThrows(TurnoException.class, () -> agendarClientaNueva(null, DIEZ));
    }

    @Test
    void noCreaSinHora() {
        assertThrows(TurnoException.class, () -> agendarClientaNueva(EN_UNA_SEMANA, null));
    }

    @Test
    void noCreaEnElPasado() {
        assertThrows(TurnoException.class, () -> agendarClientaNueva(LocalDate.now().minusDays(1), DIEZ));
    }

    @Test
    void noCreaConServicioInexistente() {
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ana.getId(), ID_INEXISTENTE, null, "Lucía", "lucia@kina.test"));
    }

    @Test
    void noCreaConEsteticistaInexistente() {
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ID_INEXISTENTE, manicura.getId(), null, "Lucía", "lucia@kina.test"));
    }

    @Test
    void noCreaConEsteticistaNoHabilitada() {
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                bea.getId(), manicura.getId(), null, "Lucía", "lucia@kina.test"));
    }

    @Test
    void noCreaConClienteInexistente() {
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ana.getId(), manicura.getId(), ID_INEXISTENTE, null, null));
    }

    @Test
    void noCreaClientaNuevaSinNombre() {
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ana.getId(), manicura.getId(), null, "   ", "lucia@kina.test"));
    }

    @Test
    void noCreaClientaNuevaSinEmail() {
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ana.getId(), manicura.getId(), null, "Lucía", null));
    }

    @Test
    void noCreaClientaNuevaConEmailInvalido() {
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ana.getId(), manicura.getId(), null, "Lucía", "no-es-un-mail"));
    }

    // ---------- Ver agenda (RF.15) ----------

    // Un turno de ana (manicura) y uno de bea (pedicura), el mismo día
    private void agendarUnoDeCadaUna() throws TurnoException {
        Servicio pedicura = crearServicio("Pedicura", List.of(bea), TIEMPO, PRECIO);
        agendarClientaNueva();
        sistema.crearTurno(EN_UNA_SEMANA, DIEZ, bea.getId(), pedicura.getId(), null,
                "Sofía Gómez", "sofia@kina.test");
    }

    @Test
    void laAdminVeTodosLosTurnosDelRango() throws TurnoException {
        agendarUnoDeCadaUna();

        List<Turno> turnos = sistema.listarTurnos(EN_UNA_SEMANA, EN_UNA_SEMANA, null, admin.getNombreUsuario());

        assertEquals(2, turnos.size());
    }

    @Test
    void laAdminPuedeFiltrarPorEsteticista() throws TurnoException {
        agendarUnoDeCadaUna();

        List<Turno> turnos = sistema.listarTurnos(EN_UNA_SEMANA, EN_UNA_SEMANA, ana.getId(), admin.getNombreUsuario());

        assertEquals(1, turnos.size());
        assertEquals(ana.getId(), turnos.get(0).getEsteticista().getId());
    }

    @Test
    void laEsteticistaSoloVeSusTurnosAunquePidaLosDeOtra() throws TurnoException {
        agendarUnoDeCadaUna();

        List<Turno> turnos = sistema.listarTurnos(EN_UNA_SEMANA, EN_UNA_SEMANA, ana.getId(), bea.getNombreUsuario());

        assertEquals(1, turnos.size());
        assertEquals(bea.getId(), turnos.get(0).getEsteticista().getId());
    }

    @Test
    void noIncluyeTurnosFueraDelRango() throws TurnoException {
        agendarClientaNueva();
        LocalDate otroDia = EN_UNA_SEMANA.plusDays(1);

        List<Turno> turnos = sistema.listarTurnos(otroDia, otroDia, null, admin.getNombreUsuario());

        assertTrue(turnos.isEmpty());
    }

    @Test
    void devuelveLosTurnosOrdenadosPorHora() throws TurnoException {
        agendarClientaNueva(EN_UNA_SEMANA, LocalTime.of(15, 0));
        agendarClientaNueva(EN_UNA_SEMANA, LocalTime.of(9, 0));

        List<Turno> turnos = sistema.listarTurnos(EN_UNA_SEMANA, EN_UNA_SEMANA, null, admin.getNombreUsuario());

        assertEquals(LocalTime.of(9, 0), turnos.get(0).getHora());
        assertEquals(LocalTime.of(15, 0), turnos.get(1).getHora());
    }

    @Test
    void noListaSinFechas() {
        assertThrows(TurnoException.class,
                () -> sistema.listarTurnos(null, EN_UNA_SEMANA, null, admin.getNombreUsuario()));
    }

    @Test
    void noListaSiDesdeEsPosteriorAHasta() {
        assertThrows(TurnoException.class,
                () -> sistema.listarTurnos(EN_UNA_SEMANA, EN_UNA_SEMANA.minusDays(1), null, admin.getNombreUsuario()));
    }

    @Test
    void noListaConUsuarioInexistente() {
        assertThrows(TurnoException.class,
                () -> sistema.listarTurnos(EN_UNA_SEMANA, EN_UNA_SEMANA, null, "nadie"));
    }

    // ---------- Modificar (RF.16) ----------

    @Test
    void reprogramaYRecalculaHoraFin() throws TurnoException {
        Turno t = agendarClientaNueva();
        LocalDate nuevaFecha = EN_UNA_SEMANA.plusDays(1);

        sistema.modificarTurno(t.getId(), nuevaFecha, LocalTime.of(15, 0), ana.getId(), manicura.getId());
        Turno modificado = releer(t.getId());

        assertEquals(nuevaFecha, modificado.getFecha());
        assertEquals(LocalTime.of(15, 0), modificado.getHora());
        assertEquals(LocalTime.of(16, 0), modificado.getHoraFin());
    }

    @Test
    void siCambiaElServicioTomaElPrecioNuevo() throws TurnoException {
        BigDecimal precioKapping = new BigDecimal("2000.00");
        Servicio kapping = crearServicio("Kapping", List.of(ana), 90, precioKapping);
        Turno t = agendarClientaNueva();

        Turno modificado = sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ, ana.getId(), kapping.getId());

        assertEquals(0, precioKapping.compareTo(modificado.getPrecioFinal()));
        assertEquals(LocalTime.of(11, 30), modificado.getHoraFin());
    }

    @Test
    void siNoCambiaElServicioRespetaElPrecioAjustado() throws TurnoException {
        BigDecimal precioAjustado = new BigDecimal("1000.00");
        Turno t = agendarClientaNueva();
        t.setPrecioFinal(precioAjustado);
        turnoRepository.save(t);

        Turno modificado = sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, LocalTime.of(12, 0), ana.getId(), manicura.getId());

        assertEquals(0, precioAjustado.compareTo(modificado.getPrecioFinal()));
    }

    @Test
    void noModificaUnTurnoCancelado() throws TurnoException {
        Turno t = agendarClientaNueva();
        t.setEstado(Estado.CANCELADO);
        turnoRepository.save(t);

        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId()));
    }

    @Test
    void noModificaUnTurnoInexistente() {
        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(ID_INEXISTENTE, EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId()));
    }

    @Test
    void noModificaSinFecha() throws TurnoException {
        Turno t = agendarClientaNueva();

        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(t.getId(), null, DIEZ, ana.getId(), manicura.getId()));
    }

    @Test
    void noMueveUnTurnoAlPasado() throws TurnoException {
        Turno t = agendarClientaNueva();

        assertThrows(TurnoException.class, () -> sistema.modificarTurno(t.getId(),
                LocalDate.now().minusDays(1), DIEZ, ana.getId(), manicura.getId()));
    }

    @Test
    void noModificaConServicioInexistente() throws TurnoException {
        Turno t = agendarClientaNueva();

        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ, ana.getId(), ID_INEXISTENTE));
    }

    @Test
    void noModificaConEsteticistaInexistente() throws TurnoException {
        Turno t = agendarClientaNueva();

        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ, ID_INEXISTENTE, manicura.getId()));
    }

    @Test
    void noModificaConEsteticistaNoHabilitada() throws TurnoException {
        Turno t = agendarClientaNueva();

        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ, bea.getId(), manicura.getId()));
    }

    // ---------- Cancelar (RF.16, RF.33, RF.52) ----------

    private Turno agendarConClienta(Cliente cliente, LocalDate fecha, LocalTime hora) throws TurnoException {
        return sistema.crearTurno(fecha, hora, ana.getId(), manicura.getId(), cliente.getId(), null, null);
    }

    // Un turno confirmado con seña paga, dentro de 3 horas (menos de 24 h de anticipación)
    private Turno agendarConSeniaParaDentroDeTresHoras(Cliente cliente) throws TurnoException {
        LocalDateTime enTresHoras = LocalDateTime.now().plusHours(3).withNano(0);
        Turno t = agendarConClienta(cliente, enTresHoras.toLocalDate(), enTresHoras.toLocalTime());
        pagarSenia(t);
        sincronizar();
        return t;
    }

    // Un turno confirmado con seña paga, dentro de una semana (con anticipación)
    private Turno agendarConSeniaParaLaSemanaQueViene(Cliente cliente) throws TurnoException {
        Turno t = agendarConClienta(cliente, EN_UNA_SEMANA, DIEZ);
        pagarSenia(t);
        sincronizar();
        return t;
    }

    private BigDecimal saldoDe(Cliente cliente) {
        sincronizar();
        return clienteRepository.findById(cliente.getId()).orElseThrow().getSaldoAFavor();
    }

    @Test
    void sinSeniaQuedaCanceladoSinSenia() throws TurnoException {
        Turno t = agendarClientaNueva();

        sistema.cancelarTurno(t.getId(), false);
        Turno cancelado = releer(t.getId());

        assertEquals(Estado.CANCELADO, cancelado.getEstado());
        assertEquals(DestinoSenia.SIN_SENIA, cancelado.getDestinoSenia());
    }

    @Test
    void sinSeniaNoSePuedeMarcarComoDevuelta() throws TurnoException {
        Turno t = agendarClientaNueva();

        assertThrows(TurnoException.class, () -> sistema.cancelarTurno(t.getId(), true));
    }

    @Test
    void conMasDe24HorasLaSeniaQuedaComoSaldoAFavor() throws TurnoException {
        Cliente lucia = crearCliente();
        Turno t = agendarConSeniaParaLaSemanaQueViene(lucia);

        sistema.cancelarTurno(t.getId(), false);

        assertEquals(0, SENIA.compareTo(saldoDe(lucia)));
        assertEquals(DestinoSenia.SALDO_A_FAVOR, turnoRepository.findById(t.getId()).orElseThrow().getDestinoSenia());
    }

    @Test
    void conMasDe24HorasSePuedeDevolverYNoSumaSaldo() throws TurnoException {
        Cliente lucia = crearCliente();
        Turno t = agendarConSeniaParaLaSemanaQueViene(lucia);

        sistema.cancelarTurno(t.getId(), true);

        assertEquals(0, BigDecimal.ZERO.compareTo(saldoDe(lucia)));
        assertEquals(DestinoSenia.DEVUELTA, turnoRepository.findById(t.getId()).orElseThrow().getDestinoSenia());
    }

    @Test
    void conMenosDe24HorasLaSeniaQuedaRetenida() throws TurnoException {
        Cliente lucia = crearCliente();
        Turno t = agendarConSeniaParaDentroDeTresHoras(lucia);

        sistema.cancelarTurno(t.getId(), false);

        assertEquals(0, BigDecimal.ZERO.compareTo(saldoDe(lucia)));
        Turno cancelado = turnoRepository.findById(t.getId()).orElseThrow();
        assertEquals(Estado.CANCELADO, cancelado.getEstado());
        assertEquals(DestinoSenia.RETENIDA, cancelado.getDestinoSenia());
    }

    @Test
    void conMenosDe24HorasNoSePuedeDevolverLaSenia() throws TurnoException {
        Turno t = agendarConSeniaParaDentroDeTresHoras(crearCliente());

        assertThrows(TurnoException.class, () -> sistema.cancelarTurno(t.getId(), true));
    }

    @Test
    void conSeniaYSinClientaNoPuedeAcreditarSaldo() throws TurnoException {
        Turno t = agendarClientaNueva();
        pagarSenia(t);
        sincronizar();

        assertThrows(TurnoException.class, () -> sistema.cancelarTurno(t.getId(), false));
    }

    @Test
    void elTurnoCanceladoNoSeBorraYConservaSusPagos() throws TurnoException {
        Turno t = agendarConSeniaParaLaSemanaQueViene(crearCliente());

        sistema.cancelarTurno(t.getId(), false);

        assertEquals(1, releer(t.getId()).getPagos().size());
    }

    @Test
    void noCancelaUnTurnoRealizado() throws TurnoException {
        Turno t = agendarClientaNueva();
        t.setEstado(Estado.REALIZADO);
        turnoRepository.save(t);

        assertThrows(TurnoException.class, () -> sistema.cancelarTurno(t.getId(), false));
    }

    @Test
    void noCancelaUnTurnoInexistente() {
        assertThrows(TurnoException.class, () -> sistema.cancelarTurno(ID_INEXISTENTE, false));
    }

    // ---------- Borrado automático de sin confirmar vencidos ----------

    private Turno agendarConSeniaVencida() throws TurnoException {
        Turno t = agendarClientaNueva();
        t.setFechaVencimientoSenia(LocalDateTime.now().minusHours(1));
        return turnoRepository.save(t);
    }

    @Test
    void borraLosSinConfirmarConLaSeniaVencida() throws TurnoException {
        Turno t = agendarConSeniaVencida();
        sincronizar();

        sistema.borrarTurnosSinConfirmarVencidos();
        sincronizar();

        assertFalse(turnoRepository.existsById(t.getId()));
    }

    @Test
    void noBorraLosQueTodaviaNoVencieron() throws TurnoException {
        Turno t = agendarClientaNueva();
        sincronizar();

        sistema.borrarTurnosSinConfirmarVencidos();
        sincronizar();

        assertTrue(turnoRepository.existsById(t.getId()));
    }

    @Test
    void noBorraLosConfirmadosAunqueHayaPasadoElPlazo() throws TurnoException {
        Turno t = agendarConSeniaVencida();
        t.setEstado(Estado.CONFIRMADO);
        turnoRepository.save(t);
        sincronizar();

        sistema.borrarTurnosSinConfirmarVencidos();
        sincronizar();

        assertTrue(turnoRepository.existsById(t.getId()));
    }

    @Test
    void noBorraUnSinConfirmarQueTengaPagos() throws TurnoException {
        Turno t = agendarConSeniaVencida();
        pagoRepository.save(new Pago(MetodoPago.EFECTIVO, SENIA, LocalDateTime.now(), TipoPago.SENA, t));
        sincronizar();

        sistema.borrarTurnosSinConfirmarVencidos();
        sincronizar();

        assertTrue(turnoRepository.existsById(t.getId()));
    }

    // ---------- A través de la Fachada ----------
    // La Fachada solo delega, pero estos tests confirman que cada método llega al sistema.

    @Test
    void laFachadaCreaListaYModifica() throws TurnoException {
        Turno t = fachada.crearTurno(EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId(), null,
                "Lucía Pérez", "lucia@kina.test");

        assertEquals(1, fachada.listarTurnos(EN_UNA_SEMANA, EN_UNA_SEMANA, null, admin.getNombreUsuario()).size());

        Turno cancelado = fachada.cancelarTurno(t.getId(), false);
        assertEquals(Estado.CANCELADO, cancelado.getEstado());
    }

    
}
