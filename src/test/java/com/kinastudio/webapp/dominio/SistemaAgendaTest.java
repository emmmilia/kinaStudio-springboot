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

import com.kinastudio.webapp.dominio.excepciones.ClienteException;
import com.kinastudio.webapp.dominio.excepciones.PagoException;
import com.kinastudio.webapp.dominio.excepciones.TurnoException;
import com.kinastudio.webapp.dominio.repositorios.ClienteRepository;
import com.kinastudio.webapp.dominio.repositorios.PagoRepository;
import com.kinastudio.webapp.dominio.repositorios.ServicioRepository;
import com.kinastudio.webapp.dominio.repositorios.TurnoRepository;
import com.kinastudio.webapp.dominio.repositorios.UsuarioRepository;
import com.kinastudio.webapp.dominio.repositorios.BloqueoHorarioRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

// Pruebas de la agenda: crear (RF.14), ver (RF.15), modificar y cancelar (RF.16)
// y el borrado automático de turnos sin confirmar con la seña vencida.
// Al agendar, la clienta se busca por teléfono y, si no existe, se crea en el momento.
// Corren contra la base H2 en memoria; @Transactional deshace lo que guarda cada test.
@SpringBootTest(properties = { "KINA_ADMIN_EMAIL=", "KINA_ADMIN_PASSWORD=", "KINA_MAIL_USER=" })
@Transactional
class SistemaAgendaTest {

    private static final BigDecimal PRECIO = new BigDecimal("1200.00");
    private static final BigDecimal SENIA = new BigDecimal("600.00");
    private static final int TIEMPO = 60;
    private static final LocalDate EN_UNA_SEMANA = LocalDate.now().plusDays(7);
    private static final LocalTime DIEZ = LocalTime.of(10, 0);
    private static final long ID_INEXISTENTE = 999999L;
    private static final String TELEFONO = "099123456";
    private static final LocalTime CATORCE = LocalTime.of(14, 0);
    private static final LocalTime DIECISEIS = LocalTime.of(16, 0);
    // Así queda guardado después de Telefonos.normalizar
    private static final String TELEFONO_NORMALIZADO = "59899123456";

    @Autowired
    private BloqueoHorarioRepository bloqueoRepository;

    @Autowired
    private SistemaAgenda sistema;

    @Autowired
    private SistemaStudio sistemaStudio;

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

    @Autowired
    private SistemaPago sistemaPago;

    @PersistenceContext
    private EntityManager entityManager;

    private Usuario ana;
    private Usuario bea;
    private Usuario admin;
    private Servicio manicura;
    private static final BigDecimal MITAD = new BigDecimal("600.00");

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

    private Turno agendarLucia(LocalDate fecha, LocalTime hora) throws Exception {
        return sistema.crearTurno(fecha, hora, ana.getId(), manicura.getId(),
                "Lucía Pérez", "lucia@kina.test", TELEFONO, null, null);
    }

    private Turno agendarLucia() throws Exception {
        return agendarLucia(EN_UNA_SEMANA, DIEZ);
    }

    private void pagarSenia(Turno turno) {
        turno.getPagos().add(new Pago(MetodoPago.TRANSFERENCIA, SENIA, LocalDateTime.now(), TipoPago.SENA));
        turno.setEstado(Estado.CONFIRMADO);
        turnoRepository.save(turno);
    }

    private BloqueoHorario bloquearComoAna(LocalTime desde, LocalTime hasta) throws Exception {
        return sistema.crearBloqueo(null, EN_UNA_SEMANA, desde, hasta, null, ana.getNombreUsuario());
    }

    // Registra un pago con las reglas reales de Turno y lo guarda
    private Turno pagar(Turno turno, String monto, TipoPago tipo) throws Exception {
        turno.registrarPago(MetodoPago.TRANSFERENCIA, new BigDecimal(monto), LocalDateTime.now(), tipo, LocalDateTime.now());
        turnoRepository.save(turno);
        return releer(turno.getId());
    }

    // Turno sin guardar, de 10 a 11 dentro de una semana, para probar REALIZADO con la hora que queramos
    private Turno turnoDeDiezAOnce() {
        return new Turno(EN_UNA_SEMANA, DIEZ, ana, manicura, PRECIO, null, "Lucía Pérez", "lucia@kina.test",
            TELEFONO_NORMALIZADO, LocalDateTime.of(EN_UNA_SEMANA, DIEZ), LocalTime.of(11, 0));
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

    private Turno hacerQueYaEmpezo(Turno turno) {
        turno.setFecha(LocalDate.now().minusDays(1));
        return turnoRepository.save(turno);
    }

    private void pagar(Turno turno, BigDecimal monto, TipoPago tipo) throws Exception {
        sistemaPago.registrarPago(turno.getId(), MetodoPago.TRANSFERENCIA, monto, LocalDateTime.now(), tipo);
    }

    // Crea a Lucía antes de agendar, con saldo a favor. agendarLucia la reusa por el teléfono.
    private Cliente luciaConSaldo(String saldo) throws Exception {
        Cliente lucia = sistemaStudio.crearCliente("Lucía Pérez", "lucia@kina.test", TELEFONO, null);
        lucia.setSaldoAFavor(new BigDecimal(saldo));
        return clienteRepository.save(lucia);
    }

    private BigDecimal saldoDe(Cliente cliente) {
        sincronizar();
        return clienteRepository.findById(cliente.getId()).orElseThrow().getSaldoAFavor();
    }

    // Si "inicio + duración" pasa la medianoche, corta a las 23:59 para que no parezca un turno ya terminado
    private LocalTime finSinPasarMedianoche(LocalTime inicio) {
        LocalTime fin = inicio.plusMinutes(TIEMPO);
        return fin.isBefore(inicio) ? LocalTime.of(23, 59) : fin;
    }

    // ---------- Crear (RF.14) ----------

    @Test
    void creaTurnoSinConfirmar() throws Exception {
        Turno t = releer(agendarLucia().getId());

        assertTrue(t.getId() > 0);
        assertEquals(Estado.SIN_CONFIRMAR, t.getEstado());
        assertEquals(ana.getId(), t.getEsteticista().getId());
        assertEquals(manicura.getId(), t.getServicio().getId());
    }

    @Test
    void conClientaNuevaLaCreaConElTelefonoNormalizado() throws Exception {
        Turno t = agendarLucia();

        assertNotNull(t.getCliente());
        assertEquals("Lucía Pérez", t.getCliente().getNombreCompleto());
        assertEquals(TELEFONO_NORMALIZADO, t.getCliente().getTelefono());
        assertEquals(1, clienteRepository.count());
    }

    @Test
    void conClientaExistenteLaReusaSinCrearOtra() throws Exception {
        Cliente lucia = sistemaStudio.crearCliente("Lucía Pérez", "lucia@kina.test", TELEFONO, null);

        Turno t = agendarLucia();

        assertEquals(lucia.getId(), t.getCliente().getId());
        assertEquals(1, clienteRepository.count());
    }

    @Test
    void laMismaClientaPuedeTenerVariosTurnos() throws Exception {
        Turno primero = agendarLucia(EN_UNA_SEMANA, DIEZ);
        Turno segundo = agendarLucia(EN_UNA_SEMANA.plusDays(1), DIEZ);
        sincronizar();

        assertTrue(turnoRepository.existsById(segundo.getId()));
        assertEquals(primero.getCliente().getId(), segundo.getCliente().getId());
        assertEquals(1, clienteRepository.count());
    }

    @Test
    void calculaHoraFinConLaDuracionDelServicio() throws Exception {
        Turno t = agendarLucia();

        assertEquals(LocalTime.of(11, 0), t.getHoraFin());
    }

    @Test
    void elPrecioFinalArrancaIgualAlPrecioBase() throws Exception {
        Turno t = agendarLucia();

        assertEquals(0, PRECIO.compareTo(t.getPrecioFinal()));
    }

    @Test
    void laSeniaVenceEn24Horas() throws Exception {
        LocalDateTime antes = LocalDateTime.now();
        Turno t = agendarLucia();

        assertFalse(t.getFechaVencimientoSenia().isBefore(antes.plusHours(24)));
        assertTrue(t.getFechaVencimientoSenia().isBefore(antes.plusHours(25)));
    }

    @Test
    void noCreaSinFecha() {
        assertThrows(TurnoException.class, () -> agendarLucia(null, DIEZ));
    }

    @Test
    void noCreaSinHora() {
        assertThrows(TurnoException.class, () -> agendarLucia(EN_UNA_SEMANA, null));
    }

    @Test
    void noCreaEnElPasado() {
        assertThrows(TurnoException.class, () -> agendarLucia(LocalDate.now().minusDays(1), DIEZ));
    }

    @Test
    void noCreaConServicioInexistente() {
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ana.getId(), ID_INEXISTENTE, "Lucía", "lucia@kina.test", TELEFONO, null, null));
    }

    @Test
    void noCreaConEsteticistaInexistente() {
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ID_INEXISTENTE, manicura.getId(), "Lucía", "lucia@kina.test", TELEFONO, null, null));
    }

    @Test
    void noCreaConEsteticistaNoHabilitada() {
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                bea.getId(), manicura.getId(), "Lucía", "lucia@kina.test", TELEFONO, null, null));
    }

    @Test
    void noCreaClientaNuevaSinNombre() {
        assertThrows(ClienteException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ana.getId(), manicura.getId(), "   ", "lucia@kina.test", TELEFONO, null, null));
    }

    @Test
    void noCreaClientaNuevaSinEmail() {
        assertThrows(ClienteException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ana.getId(), manicura.getId(), "Lucía", null, TELEFONO, null, null));
    }

    @Test
    void noCreaClientaNuevaConEmailInvalido() {
        assertThrows(ClienteException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ana.getId(), manicura.getId(), "Lucía", "no-es-un-mail", TELEFONO, null, null));
    }

    @Test
    void noCreaSinTelefono() {
        assertThrows(ClienteException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ana.getId(), manicura.getId(), "Lucía", "lucia@kina.test", "  ", null, null));
    }

    @Test
    void conDuracionPropiaCalculaHoraFinConEsa() throws Exception {
        Turno t = sistema.crearTurno(EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId(),
                "Lucía Pérez", "lucia@kina.test", TELEFONO, 90, null);

        assertEquals(LocalTime.of(11, 30), t.getHoraFin());
    }

    @Test
    void noCreaConDuracionCeroONegativa() {
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ, ana.getId(),
                manicura.getId(), "Lucía Pérez", "lucia@kina.test", TELEFONO, 0, null));
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ, ana.getId(),
                manicura.getId(), "Lucía Pérez", "lucia@kina.test", TELEFONO, -30, null));
    }

    @Test
    void noCreaSinEsteticista() {
        TurnoException ex = assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                null, manicura.getId(), "Lucía Pérez", "lucia@kina.test", TELEFONO, null, null));
        assertEquals("La esteticista es obligatoria.", ex.getMessage());
    }

    // ---------- Precio editable al crear ----------

    @Test
    void sinPrecioPropioUsaElPrecioDelServicio() throws Exception {
        Turno t = agendarLucia();

        assertEquals(0, PRECIO.compareTo(t.getPrecioFinal()));
    }

    @Test
    void conPrecioPropioLoUsaComoPrecioFinal() throws Exception {
        BigDecimal precioEditado = new BigDecimal("1000.00");

        Turno t = sistema.crearTurno(EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId(),
                "Lucía Pérez", "lucia@kina.test", TELEFONO, null, precioEditado);

        assertEquals(0, precioEditado.compareTo(releer(t.getId()).getPrecioFinal()));
    }

    @Test
    void noCreaConPrecioCeroONegativo() {
        TurnoException ex = assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ,
                ana.getId(), manicura.getId(), "Lucía Pérez", "lucia@kina.test", TELEFONO, null, BigDecimal.ZERO));
        assertEquals("El precio debe ser mayor a cero.", ex.getMessage());
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ, ana.getId(),
                manicura.getId(), "Lucía Pérez", "lucia@kina.test", TELEFONO, null, new BigDecimal("-100.00")));
    }

    @Test
    void laSeniaSeCalculaConElPrecioEditado() throws Exception {
        // Con precio editado a 800 la seña es 400, aunque el servicio salga 1200
        Turno t = sistema.crearTurno(EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId(),
                "Lucía Pérez", "lucia@kina.test", TELEFONO, null, new BigDecimal("800.00"));

        t.registrarPago(MetodoPago.TRANSFERENCIA, new BigDecimal("400.00"), LocalDateTime.now(), TipoPago.SENA, LocalDateTime.now());

        assertEquals(Estado.CONFIRMADO, t.getEstado());
    }

    // ---------- Horario máximo (por ahora 23:00, a definir con Camila) ----------

    @Test
    void puedeTerminarALas23() throws Exception {
        Turno t = agendarLucia(EN_UNA_SEMANA, LocalTime.of(22, 0));

        assertEquals(LocalTime.of(23, 0), t.getHoraFin());
    }

    @Test
    void noPuedeTerminarDespuesDeLas23() {
        TurnoException ex = assertThrows(TurnoException.class, () -> agendarLucia(EN_UNA_SEMANA, LocalTime.of(22, 30)));
        assertEquals("El turno tiene que terminar a las 23:00 como máximo.", ex.getMessage());
    }

    @Test
    void unaDuracionEnormeNoDaLaVueltaAlDia() {
        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, DIEZ, ana.getId(),
                manicura.getId(), "Lucía Pérez", "lucia@kina.test", TELEFONO, Integer.MAX_VALUE, null));
    }

    // ---------- Disponibilidad de la esteticista ----------

    @Test
    void noCreaUnTurnoQueSeSolapaConOtroDeLaMismaEsteticista() throws Exception {
        agendarLucia(EN_UNA_SEMANA, DIEZ);

        TurnoException ex = assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA,
                LocalTime.of(10, 30), ana.getId(), manicura.getId(), "Sofía Gómez", "sofia@kina.test", "099654321", null, null));
        assertEquals("La esteticista ya tiene un turno en ese horario.", ex.getMessage());
    }

    @Test
    void elTurnoRechazadoPorSolapamientoNoDejaClientaCreada() throws Exception {
        agendarLucia(EN_UNA_SEMANA, DIEZ);

        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, LocalTime.of(10, 30),
                ana.getId(), manicura.getId(), "Sofía Gómez", "sofia@kina.test", "099654321", null, null));
        sincronizar();

        assertEquals(1, clienteRepository.count());
    }

    @Test
    void sePuedeAgendarJustoCuandoTerminaOtroTurno() throws Exception {
        agendarLucia(EN_UNA_SEMANA, DIEZ);

        Turno t = sistema.crearTurno(EN_UNA_SEMANA, LocalTime.of(11, 0), ana.getId(), manicura.getId(),
                "Sofía Gómez", "sofia@kina.test", "099654321", null, null);

        assertEquals(LocalTime.of(11, 0), t.getHora());
    }

    @Test
    void otraEsteticistaPuedeTenerTurnoALaMismaHora() throws Exception {
        Servicio pedicura = crearServicio("Pedicura", List.of(bea), TIEMPO, PRECIO);
        agendarLucia(EN_UNA_SEMANA, DIEZ);

        Turno t = sistema.crearTurno(EN_UNA_SEMANA, DIEZ, bea.getId(), pedicura.getId(),
                "Sofía Gómez", "sofia@kina.test", "099654321", null, null);

        assertEquals(bea.getId(), t.getEsteticista().getId());
    }

    @Test
    void unTurnoCanceladoLiberaElHorario() throws Exception {
        Turno t = agendarLucia(EN_UNA_SEMANA, DIEZ);
        t.setEstado(Estado.CANCELADO);
        turnoRepository.save(t);
        sincronizar();

        Turno nuevo = agendarLucia(EN_UNA_SEMANA, DIEZ);

        assertEquals(Estado.SIN_CONFIRMAR, nuevo.getEstado());
    }

        // ---------- Disponibilidad de la clienta ----------

    // Lucía con bea (pedicura), así el choque es por la clienta y no por la esteticista
    private Turno agendarLuciaConBea(LocalTime hora) throws Exception {
        Servicio pedicura = crearServicio("Pedicura", List.of(bea), TIEMPO, PRECIO);
        return sistema.crearTurno(EN_UNA_SEMANA, hora, bea.getId(), pedicura.getId(),
                "Lucía Pérez", "lucia@kina.test", TELEFONO, null, null);
    }

    @Test
    void noCreaUnTurnoQueSeSolapaConOtroDeLaMismaClienta() throws Exception {
        agendarLucia(EN_UNA_SEMANA, DIEZ);

        TurnoException ex = assertThrows(TurnoException.class, () -> agendarLuciaConBea(LocalTime.of(10, 30)));
        assertEquals("La clienta ya tiene un turno en ese horario.", ex.getMessage());
    }

    @Test
    void laClientaPuedeAgendarJustoCuandoTerminaOtroTurno() throws Exception {
        agendarLucia(EN_UNA_SEMANA, DIEZ);

        Turno t = agendarLuciaConBea(LocalTime.of(11, 0));

        assertEquals(LocalTime.of(11, 0), t.getHora());
    }

    @Test
    void unTurnoCanceladoDeLaClientaNoLaBloquea() throws Exception {
        Turno t = agendarLucia(EN_UNA_SEMANA, DIEZ);
        t.setEstado(Estado.CANCELADO);
        turnoRepository.save(t);
        sincronizar();

        Turno nuevo = agendarLuciaConBea(DIEZ);

        assertEquals(bea.getId(), nuevo.getEsteticista().getId());
    }

    @Test
    void noMueveUnTurnoSobreOtroDeLaMismaClienta() throws Exception {
        agendarLucia(EN_UNA_SEMANA, DIEZ);
        Turno conBea = agendarLuciaConBea(LocalTime.of(14, 0));

        TurnoException ex = assertThrows(TurnoException.class, () -> sistema.modificarTurno(conBea.getId(),
                EN_UNA_SEMANA, LocalTime.of(10, 30), bea.getId(), conBea.getServicio().getId(), null, null));
        assertEquals("La clienta ya tiene un turno en ese horario.", ex.getMessage());
    }

    @Test
    void sePuedeModificarUnTurnoSinClienta() throws Exception {
        // Un turno viejo sin clienta asociada (la columna id_cliente admite null)
        Turno sinClienta = turnoRepository.save(new Turno(EN_UNA_SEMANA, DIEZ, ana, manicura, PRECIO, null,
                "Sin Clienta", "sin@kina.test", TELEFONO_NORMALIZADO, LocalDateTime.now().plusHours(48),
                LocalTime.of(11, 0)));

        Turno modificado = sistema.modificarTurno(sinClienta.getId(), EN_UNA_SEMANA, LocalTime.of(15, 0),
                ana.getId(), manicura.getId(), null, null);

        assertEquals(LocalTime.of(15, 0), modificado.getHora());
    }

    // ---------- Ver agenda (RF.15) ----------

    // Un turno de ana (manicura) y uno de bea (pedicura), el mismo día
    private void agendarUnoDeCadaUna() throws Exception {
        Servicio pedicura = crearServicio("Pedicura", List.of(bea), TIEMPO, PRECIO);
        agendarLucia();
        sistema.crearTurno(EN_UNA_SEMANA, DIEZ, bea.getId(), pedicura.getId(),
                "Sofía Gómez", "sofia@kina.test", "099654321", null, null);
    }

    @Test
    void laAdminVeTodosLosTurnosDelRango() throws Exception {
        agendarUnoDeCadaUna();

        List<Turno> turnos = sistema.listarTurnos(EN_UNA_SEMANA, EN_UNA_SEMANA, null, admin.getNombreUsuario());

        assertEquals(2, turnos.size());
    }

    @Test
    void laAdminPuedeFiltrarPorEsteticista() throws Exception {
        agendarUnoDeCadaUna();

        List<Turno> turnos = sistema.listarTurnos(EN_UNA_SEMANA, EN_UNA_SEMANA, ana.getId(), admin.getNombreUsuario());

        assertEquals(1, turnos.size());
        assertEquals(ana.getId(), turnos.get(0).getEsteticista().getId());
    }

    @Test
    void laEsteticistaSoloVeSusTurnosAunquePidaLosDeOtra() throws Exception {
        agendarUnoDeCadaUna();

        List<Turno> turnos = sistema.listarTurnos(EN_UNA_SEMANA, EN_UNA_SEMANA, ana.getId(), bea.getNombreUsuario());

        assertEquals(1, turnos.size());
        assertEquals(bea.getId(), turnos.get(0).getEsteticista().getId());
    }

    @Test
    void noIncluyeTurnosFueraDelRango() throws Exception {
        agendarLucia();
        LocalDate otroDia = EN_UNA_SEMANA.plusDays(1);

        List<Turno> turnos = sistema.listarTurnos(otroDia, otroDia, null, admin.getNombreUsuario());

        assertTrue(turnos.isEmpty());
    }

    @Test
    void devuelveLosTurnosOrdenadosPorHora() throws Exception {
        agendarLucia(EN_UNA_SEMANA, LocalTime.of(15, 0));
        agendarLucia(EN_UNA_SEMANA, LocalTime.of(9, 0));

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
    void reprogramaYRecalculaHoraFin() throws Exception {
        Turno t = agendarLucia();
        LocalDate nuevaFecha = EN_UNA_SEMANA.plusDays(1);

        sistema.modificarTurno(t.getId(), nuevaFecha, LocalTime.of(15, 0), ana.getId(), manicura.getId(), null, null);
        Turno modificado = releer(t.getId());

        assertEquals(nuevaFecha, modificado.getFecha());
        assertEquals(LocalTime.of(15, 0), modificado.getHora());
        assertEquals(LocalTime.of(16, 0), modificado.getHoraFin());
    }

    @Test
    void siCambiaElServicioTomaElPrecioNuevo() throws Exception {
        BigDecimal precioKapping = new BigDecimal("2000.00");
        Servicio kapping = crearServicio("Kapping", List.of(ana), 90, precioKapping);
        Turno t = agendarLucia();

        Turno modificado = sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ, ana.getId(), kapping.getId(), null, null);

        assertEquals(0, precioKapping.compareTo(modificado.getPrecioFinal()));
        assertEquals(LocalTime.of(11, 30), modificado.getHoraFin());
    }

    @Test
    void siNoCambiaElServicioRespetaElPrecioAjustado() throws Exception {
        BigDecimal precioAjustado = new BigDecimal("1000.00");
        Turno t = agendarLucia();
        t.setPrecioFinal(precioAjustado);
        turnoRepository.save(t);

        Turno modificado = sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, LocalTime.of(12, 0), ana.getId(), manicura.getId(), null, null);

        assertEquals(0, precioAjustado.compareTo(modificado.getPrecioFinal()));
    }

    @Test
    void noModificaUnTurnoCancelado() throws Exception {
        Turno t = agendarLucia();
        t.setEstado(Estado.CANCELADO);
        turnoRepository.save(t);

        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId(), null, null));
    }

    @Test
    void noModificaUnTurnoInexistente() {
        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(ID_INEXISTENTE, EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId(), null, null));
    }

    @Test
    void noModificaSinFecha() throws Exception {
        Turno t = agendarLucia();

        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(t.getId(), null, DIEZ, ana.getId(), manicura.getId(), null, null));
    }

    @Test
    void noMueveUnTurnoAlPasado() throws Exception {
        Turno t = agendarLucia();

        assertThrows(TurnoException.class, () -> sistema.modificarTurno(t.getId(),
                LocalDate.now().minusDays(1), DIEZ, ana.getId(), manicura.getId(), null, null));
    }

    @Test
    void noModificaConServicioInexistente() throws Exception {
        Turno t = agendarLucia();

        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ, ana.getId(), ID_INEXISTENTE, null, null));
    }

    @Test
    void noModificaConEsteticistaInexistente() throws Exception {
        Turno t = agendarLucia();

        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ, ID_INEXISTENTE, manicura.getId(), null, null));
    }

    @Test
    void noModificaConEsteticistaNoHabilitada() throws Exception {
        Turno t = agendarLucia();

        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ, bea.getId(), manicura.getId(), null, null));
    }

    @Test
    void sePuedeReprogramarSobreSuPropioHorario() throws Exception {
        Turno t = agendarLucia(EN_UNA_SEMANA, DIEZ);

        // 10:30 se solapa con el propio turno (10:00-11:00), que no cuenta como ocupado
        Turno modificado = sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, LocalTime.of(10, 30),
                ana.getId(), manicura.getId(), null, null);

        assertEquals(LocalTime.of(10, 30), modificado.getHora());
    }

    @Test
    void sinDuracionNuevaMantieneLaQueTeniaElTurno() throws Exception {
        Turno t = sistema.crearTurno(EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId(),
                "Lucía Pérez", "lucia@kina.test", TELEFONO, 90, null);

        Turno modificado = sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, LocalTime.of(14, 0),
                ana.getId(), manicura.getId(), null, null);

        assertEquals(LocalTime.of(15, 30), modificado.getHoraFin());
    }

    @Test
    void conDuracionNuevaLaCambia() throws Exception {
        Turno t = agendarLucia();

        Turno modificado = sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId(), 45, null);

        assertEquals(LocalTime.of(10, 45), modificado.getHoraFin());
    }

    @Test
    void noMueveUnTurnoSobreOtroDeLaMismaEsteticista() throws Exception {
        agendarLucia(EN_UNA_SEMANA, DIEZ);
        Turno otro = sistema.crearTurno(EN_UNA_SEMANA, LocalTime.of(12, 0), ana.getId(), manicura.getId(),
                "Sofía Gómez", "sofia@kina.test", "099654321", null, null);

        TurnoException ex = assertThrows(TurnoException.class, () -> sistema.modificarTurno(otro.getId(),
                EN_UNA_SEMANA, LocalTime.of(10, 30), ana.getId(), manicura.getId(), null, null));
        assertEquals("La esteticista ya tiene un turno en ese horario.", ex.getMessage());
    }

    @Test
    void noMueveUnTurnoParaQueTermineDespuesDeLas23() throws Exception {
        Turno t = agendarLucia();

        assertThrows(TurnoException.class, () -> sistema.modificarTurno(t.getId(), EN_UNA_SEMANA,
                LocalTime.of(22, 30), ana.getId(), manicura.getId(), null, null));
    }

    @Test
    void noModificaSinEsteticista() throws Exception {
        Turno t = agendarLucia();

        assertThrows(TurnoException.class,
                () -> sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ, null, manicura.getId(), null, null));
    }

    // ---------- Cancelar (RF.16, RF.33, RF.52) ----------

    private Turno turnoSinPagarParaDentroDeTresHoras() {
        LocalDateTime enTresHoras = LocalDateTime.now().plusHours(3).withNano(0);
        Cliente lucia = clienteRepository.save(new Cliente("Lucía Pérez", "lucia@kina.test", TELEFONO_NORMALIZADO, null));
        return turnoRepository.save(new Turno(enTresHoras.toLocalDate(), enTresHoras.toLocalTime(), ana, manicura,
                PRECIO, lucia, lucia.getNombreCompleto(), lucia.getEmail(), lucia.getTelefono(),
                LocalDateTime.now().plusHours(48), finSinPasarMedianoche(enTresHoras.toLocalTime())));
    }

    // Un turno confirmado con seña paga, dentro de 3 horas (menos de 24 h de anticipación)
    private Turno agendarConSeniaParaDentroDeTresHoras() throws Exception {
        // Se guarda directo en el repositorio: crearTurno exige terminar a las 23:00 como máximo
        // y, según la hora en que corra el test, "dentro de 3 horas" podría pasarse de ese límite.
        LocalDateTime enTresHoras = LocalDateTime.now().plusHours(3).withNano(0);
        Cliente lucia = clienteRepository.save(new Cliente("Lucía Pérez", "lucia@kina.test", TELEFONO_NORMALIZADO, null));
        Turno t = turnoRepository.save(new Turno(enTresHoras.toLocalDate(), enTresHoras.toLocalTime(), ana, manicura,
                PRECIO, lucia, lucia.getNombreCompleto(), lucia.getEmail(), lucia.getTelefono(),
                LocalDateTime.now().plusHours(48), finSinPasarMedianoche(enTresHoras.toLocalTime())));
        pagarSenia(t);
        sincronizar();
        return t;
    }

    // Un turno confirmado con seña paga, dentro de una semana (con anticipación)
    private Turno agendarConSeniaParaLaSemanaQueViene() throws Exception {
        Turno t = agendarLucia();
        pagarSenia(t);
        sincronizar();
        return t;
    }

    private BigDecimal saldoDeLaClientaDe(Turno turno) {
        sincronizar();
        Turno releido = turnoRepository.findById(turno.getId()).orElseThrow();
        return clienteRepository.findById(releido.getCliente().getId()).orElseThrow().getSaldoAFavor();
    }

    @Test
    void sinSeniaQuedaCanceladoSinSenia() throws Exception {
        Turno t = agendarLucia();

        sistema.cancelarTurno(t.getId(), false);
        Turno cancelado = releer(t.getId());

        assertEquals(Estado.CANCELADO, cancelado.getEstado());
        assertEquals(DestinoSenia.SIN_SENIA, cancelado.getDestinoSenia());
    }

    @Test
    void sinSeniaNoSePuedeMarcarComoDevuelta() throws Exception {
        Turno t = agendarLucia();

        assertThrows(TurnoException.class, () -> sistema.cancelarTurno(t.getId(), true));
    }

    @Test
    void conMasDe24HorasLaSeniaQuedaComoSaldoAFavor() throws Exception {
        Turno t = agendarConSeniaParaLaSemanaQueViene();

        sistema.cancelarTurno(t.getId(), false);

        assertEquals(0, SENIA.compareTo(saldoDeLaClientaDe(t)));
        assertEquals(DestinoSenia.SALDO_A_FAVOR, turnoRepository.findById(t.getId()).orElseThrow().getDestinoSenia());
    }

    @Test
    void conMasDe24HorasSePuedeDevolverYNoSumaSaldo() throws Exception {
        Turno t = agendarConSeniaParaLaSemanaQueViene();

        sistema.cancelarTurno(t.getId(), true);

        assertEquals(0, BigDecimal.ZERO.compareTo(saldoDeLaClientaDe(t)));
        assertEquals(DestinoSenia.DEVUELTA, turnoRepository.findById(t.getId()).orElseThrow().getDestinoSenia());
    }

    @Test
    void conMenosDe24HorasLaSeniaQuedaRetenida() throws Exception {
        Turno t = agendarConSeniaParaDentroDeTresHoras();

        sistema.cancelarTurno(t.getId(), false);

        assertEquals(0, BigDecimal.ZERO.compareTo(saldoDeLaClientaDe(t)));
        Turno cancelado = turnoRepository.findById(t.getId()).orElseThrow();
        assertEquals(Estado.CANCELADO, cancelado.getEstado());
        assertEquals(DestinoSenia.RETENIDA, cancelado.getDestinoSenia());
    }

    @Test
    void conMenosDe24HorasNoSePuedeDevolverLaSenia() throws Exception {
        Turno t = agendarConSeniaParaDentroDeTresHoras();

        assertThrows(TurnoException.class, () -> sistema.cancelarTurno(t.getId(), true));
    }

    @Test
    void elTurnoCanceladoNoSeBorraYConservaSusPagos() throws Exception {
        Turno t = agendarConSeniaParaLaSemanaQueViene();

        sistema.cancelarTurno(t.getId(), false);

        assertEquals(1, releer(t.getId()).getPagos().size());
    }

    @Test
    void noCancelaUnTurnoRealizado() throws Exception {
        Turno t = agendarLucia();
        t.setEstado(Estado.REALIZADO);
        turnoRepository.save(t);

        assertThrows(TurnoException.class, () -> sistema.cancelarTurno(t.getId(), false));
    }

    @Test
    void noCancelaUnTurnoInexistente() {
        assertThrows(TurnoException.class, () -> sistema.cancelarTurno(ID_INEXISTENTE, false));
    }

    @Test
    void conMasDe24HorasConTodoPagoTodoQuedaComoSaldoAFavor() throws Exception {
        Turno t = pagar(agendarLucia(), "600.00", TipoPago.SENA);
        pagar(t, "600.00", TipoPago.SALDO);

        sistema.cancelarTurno(t.getId(), false);

        assertEquals(0, PRECIO.compareTo(saldoDeLaClientaDe(t)));
    }

    @Test
    void conMenosDe24HorasConTodoPagoSeRetieneLaSeniaYElRestoQuedaASaldo() throws Exception {
        LocalDateTime enTresHoras = LocalDateTime.now().plusHours(3).withNano(0);
        Turno t = pagar(turnoSinPagarParaDentroDeTresHoras(), "1200.00", TipoPago.SENA);

        sistema.cancelarTurno(t.getId(), false);

        assertEquals(0, SENIA.compareTo(saldoDeLaClientaDe(t)));
        assertEquals(DestinoSenia.RETENIDA, releer(t.getId()).getDestinoSenia());
    }

    @Test
    void conMenosDe24HorasSoloVuelveLoQuePagoDeMas() throws Exception {
        LocalDateTime enTresHoras = LocalDateTime.now().plusHours(3).withNano(0);
        Turno t = pagar(turnoSinPagarParaDentroDeTresHoras(), "800.00", TipoPago.SENA);

        sistema.cancelarTurno(t.getId(), false);

        assertEquals(0, new BigDecimal("200.00").compareTo(saldoDeLaClientaDe(t)));
    }

    // ---------- Borrado automático de sin confirmar vencidos ----------

    private Turno agendarConSeniaVencida() throws Exception {
        Turno t = agendarLucia();
        t.setFechaVencimientoSenia(LocalDateTime.now().minusHours(1));
        return turnoRepository.save(t);
    }

    @Test
    void borraLosSinConfirmarConLaSeniaVencida() throws Exception {
        Turno t = agendarConSeniaVencida();
        sincronizar();

        sistema.borrarTurnosSinConfirmarVencidos();
        sincronizar();

        assertFalse(turnoRepository.existsById(t.getId()));
    }

    @Test
    void noBorraLosQueTodaviaNoVencieron() throws Exception {
        Turno t = agendarLucia();
        sincronizar();

        sistema.borrarTurnosSinConfirmarVencidos();
        sincronizar();

        assertTrue(turnoRepository.existsById(t.getId()));
    }

    @Test
    void noBorraLosConfirmadosAunqueHayaPasadoElPlazo() throws Exception {
        Turno t = agendarConSeniaVencida();
        t.setEstado(Estado.CONFIRMADO);
        turnoRepository.save(t);
        sincronizar();

        sistema.borrarTurnosSinConfirmarVencidos();
        sincronizar();

        assertTrue(turnoRepository.existsById(t.getId()));
    }

    @Test
    void noBorraUnSinConfirmarQueTengaPagos() throws Exception {
        Turno t = agendarConSeniaVencida();
        t.getPagos().add(new Pago(MetodoPago.EFECTIVO, SENIA, LocalDateTime.now(), TipoPago.SENA));
        turnoRepository.save(t);
        sincronizar();

        sistema.borrarTurnosSinConfirmarVencidos();
        sincronizar();

        assertTrue(turnoRepository.existsById(t.getId()));
    }

    // ---------- A través de la Fachada ----------
    // La Fachada solo delega, pero este test confirma que cada método llega al sistema.

    @Test
    void laFachadaCreaListaModificaYCancela() throws Exception {
        Turno t = fachada.crearTurno(EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId(),
                "Lucía Pérez", "lucia@kina.test", TELEFONO, null, null);

        assertEquals(1, fachada.listarTurnos(EN_UNA_SEMANA, EN_UNA_SEMANA, null, admin.getNombreUsuario()).size());

        Turno modificado = fachada.modificarTurno(t.getId(), EN_UNA_SEMANA, LocalTime.of(12, 0), ana.getId(), manicura.getId(), null, null);
        assertEquals(LocalTime.of(12, 0), modificado.getHora());

        Turno cancelado = fachada.cancelarTurno(t.getId(), false);
        assertEquals(Estado.CANCELADO, cancelado.getEstado());
    }

    @Test
    void laEsteticistaBloqueaSuPropiaAgenda() throws Exception {
        BloqueoHorario creado = sistema.crearBloqueo(null, EN_UNA_SEMANA, CATORCE, DIECISEIS, "  Trámite ", ana.getNombreUsuario());
        sincronizar();

        BloqueoHorario b = bloqueoRepository.findById(creado.getId()).orElseThrow();
        assertEquals(ana.getId(), b.getEsteticista().getId());
        assertEquals(EN_UNA_SEMANA, b.getFecha());
        assertEquals(CATORCE, b.getHoraInicio());
        assertEquals(DIECISEIS, b.getHoraFin());
        assertEquals("Trámite", b.getMotivo());
    }

    @Test
    void laEsteticistaNoPuedeBloquearLaAgendaDeOtra() {
        TurnoException ex = assertThrows(TurnoException.class,
                () -> sistema.crearBloqueo(bea.getId(), EN_UNA_SEMANA, CATORCE, DIECISEIS, null, ana.getNombreUsuario()));
        assertEquals("Solo podés bloquear tu propia agenda.", ex.getMessage());
        assertEquals(0, bloqueoRepository.count());
    }

    @Test
    void laAdminBloqueaLaAgendaDeUnaEsteticista() throws Exception {
        BloqueoHorario b = sistema.crearBloqueo(bea.getId(), EN_UNA_SEMANA, CATORCE, DIECISEIS, "Licencia", admin.getNombreUsuario());

        assertEquals(bea.getId(), b.getEsteticista().getId());
    }

    @Test
    void laAdminTieneQueElegirEsteticista() {
        TurnoException ex = assertThrows(TurnoException.class,
                () -> sistema.crearBloqueo(null, EN_UNA_SEMANA, CATORCE, DIECISEIS, null, admin.getNombreUsuario()));
        assertEquals("La esteticista es obligatoria.", ex.getMessage());
    }

    @Test
    void noBloqueaConEsteticistaInexistente() {
        assertThrows(TurnoException.class,
                () -> sistema.crearBloqueo(ID_INEXISTENTE, EN_UNA_SEMANA, CATORCE, DIECISEIS, null, admin.getNombreUsuario()));
    }

    @Test
    void noBloqueaSinFechaNiHoras() {
        String ana = this.ana.getNombreUsuario();
        assertThrows(TurnoException.class, () -> sistema.crearBloqueo(null, null, CATORCE, DIECISEIS, null, ana));
        assertThrows(TurnoException.class, () -> sistema.crearBloqueo(null, EN_UNA_SEMANA, null, DIECISEIS, null, ana));
        assertThrows(TurnoException.class, () -> sistema.crearBloqueo(null, EN_UNA_SEMANA, CATORCE, null, null, ana));
    }

    @Test
    void elFinTieneQueSerPosteriorAlInicio() {
        String ana = this.ana.getNombreUsuario();
        TurnoException ex = assertThrows(TurnoException.class,
                () -> sistema.crearBloqueo(null, EN_UNA_SEMANA, DIECISEIS, CATORCE, null, ana));
        assertEquals("La hora de fin tiene que ser posterior a la de inicio.", ex.getMessage());
        assertThrows(TurnoException.class, () -> sistema.crearBloqueo(null, EN_UNA_SEMANA, CATORCE, CATORCE, null, ana));
    }

    @Test
    void noSePuedeBloquearElPasado() {
        TurnoException ex = assertThrows(TurnoException.class, () -> sistema.crearBloqueo(null,
                LocalDate.now().minusDays(1), CATORCE, DIECISEIS, null, ana.getNombreUsuario()));
        assertEquals("No se puede bloquear un horario en el pasado.", ex.getMessage());
    }

    @Test
    void elMotivoNoPuedeSuperarLos100Caracteres() {
        assertThrows(TurnoException.class, () -> sistema.crearBloqueo(null, EN_UNA_SEMANA, CATORCE, DIECISEIS,
                "x".repeat(101), ana.getNombreUsuario()));
    }

    // ---- Bloquear contra turnos y otros bloqueos

    @Test
    void noSePuedeBloquearSiHayTurnosEnEseHorario() throws Exception {
        agendarLucia(EN_UNA_SEMANA, DIEZ); // 10:00 a 11:00

        TurnoException ex = assertThrows(TurnoException.class, () -> sistema.crearBloqueo(null, EN_UNA_SEMANA,
                LocalTime.of(10, 30), LocalTime.of(12, 0), null, ana.getNombreUsuario()));
        assertEquals("Hay turnos agendados en ese horario. Reprogramalos o cancelalos antes de bloquearlo.", ex.getMessage());
        assertEquals(0, bloqueoRepository.count());
    }

    @Test
    void sePuedeBloquearJustoCuandoTerminaUnTurno() throws Exception {
        agendarLucia(EN_UNA_SEMANA, DIEZ);

        BloqueoHorario b = bloquearComoAna(LocalTime.of(11, 0), LocalTime.of(12, 0));

        assertEquals(LocalTime.of(11, 0), b.getHoraInicio());
    }

    @Test
    void unTurnoCanceladoNoImpideBloquear() throws Exception {
        Turno t = agendarLucia(EN_UNA_SEMANA, DIEZ);
        t.setEstado(Estado.CANCELADO);
        turnoRepository.save(t);
        sincronizar();

        BloqueoHorario b = bloquearComoAna(DIEZ, LocalTime.of(11, 0));

        assertTrue(b.getId() > 0);
    }

    @Test
    void elTurnoDeOtraEsteticistaNoImpideBloquear() throws Exception {
        Servicio pedicura = crearServicio("Pedicura", List.of(bea), TIEMPO, PRECIO);
        sistema.crearTurno(EN_UNA_SEMANA, DIEZ, bea.getId(), pedicura.getId(),
                "Sofía Gómez", "sofia@kina.test", "099654321", null, null);

        BloqueoHorario b = bloquearComoAna(DIEZ, LocalTime.of(11, 0));

        assertEquals(ana.getId(), b.getEsteticista().getId());
    }

    @Test
    void noSePuedeBloquearSobreOtroBloqueo() throws Exception {
        bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        TurnoException ex = assertThrows(TurnoException.class,
                () -> bloquearComoAna(LocalTime.of(15, 0), LocalTime.of(17, 0)));
        assertEquals("Ya hay un horario bloqueado que se superpone con ese.", ex.getMessage());
    }

    @Test
    void sePuedeBloquearJustoCuandoTerminaOtroBloqueo() throws Exception {
        bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        BloqueoHorario b = bloquearComoAna(DIECISEIS, LocalTime.of(17, 0));

        assertEquals(DIECISEIS, b.getHoraInicio());
    }

    @Test
    void otraEsteticistaPuedeBloquearElMismoHorario() throws Exception {
        bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        BloqueoHorario b = sistema.crearBloqueo(null, EN_UNA_SEMANA, CATORCE, DIECISEIS, null, bea.getNombreUsuario());

        assertEquals(bea.getId(), b.getEsteticista().getId());
    }

    @Test
    void elMismoHorarioEnOtroDiaSePuedeBloquear() throws Exception {
        bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        BloqueoHorario b = sistema.crearBloqueo(null, EN_UNA_SEMANA.plusDays(1), CATORCE, DIECISEIS, null, ana.getNombreUsuario());

        assertEquals(EN_UNA_SEMANA.plusDays(1), b.getFecha());
    }

    // ---- Los bloqueos impiden agendar y mover turnos

    @Test
    void noAgendaUnTurnoDentroDeUnBloqueo() throws Exception {
        bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        TurnoException ex = assertThrows(TurnoException.class, () -> agendarLucia(EN_UNA_SEMANA, LocalTime.of(14, 30)));
        assertEquals("La esteticista tiene ese horario bloqueado.", ex.getMessage());
    }

    @Test
    void noAgendaUnTurnoQueEmpiezaAntesYTerminaDentroDelBloqueo() throws Exception {
        bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        assertThrows(TurnoException.class, () -> agendarLucia(EN_UNA_SEMANA, LocalTime.of(13, 30)));
    }

    @Test
    void elTurnoRechazadoPorBloqueoNoDejaClientaCreada() throws Exception {
        bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        assertThrows(TurnoException.class, () -> sistema.crearTurno(EN_UNA_SEMANA, CATORCE, ana.getId(), manicura.getId(),
                "Sofía Gómez", "sofia@kina.test", "099654321", null, null));
        sincronizar();

        assertEquals(0, clienteRepository.count());
    }

    @Test
    void sePuedeAgendarJustoAntesYJustoDespuesDelBloqueo() throws Exception {
        bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        Turno antes = agendarLucia(EN_UNA_SEMANA, LocalTime.of(13, 0)); // 13:00 a 14:00
        Turno despues = agendarLucia(EN_UNA_SEMANA, DIECISEIS);

        assertEquals(LocalTime.of(14, 0), antes.getHoraFin());
        assertEquals(DIECISEIS, despues.getHora());
    }

    @Test
    void elBloqueoDeUnaEsteticistaNoImpideTurnosDeOtra() throws Exception {
        Servicio pedicura = crearServicio("Pedicura", List.of(bea), TIEMPO, PRECIO);
        bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        Turno t = sistema.crearTurno(EN_UNA_SEMANA, LocalTime.of(14, 30), bea.getId(), pedicura.getId(),
                "Sofía Gómez", "sofia@kina.test", "099654321", null, null);

        assertEquals(bea.getId(), t.getEsteticista().getId());
    }

    @Test
    void noMueveUnTurnoHaciaUnBloqueo() throws Exception {
        Turno t = agendarLucia(EN_UNA_SEMANA, DIEZ);
        bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        TurnoException ex = assertThrows(TurnoException.class, () -> sistema.modificarTurno(t.getId(),
                EN_UNA_SEMANA, LocalTime.of(15, 0), ana.getId(), manicura.getId(), null, null));
        assertEquals("La esteticista tiene ese horario bloqueado.", ex.getMessage());
    }

    @Test
    void unTurnoQueNoTocaElBloqueoSePuedeSeguirModificando() throws Exception {
        Turno t = agendarLucia(EN_UNA_SEMANA, DIEZ);
        bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        Turno modificado = sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, LocalTime.of(11, 0),
                ana.getId(), manicura.getId(), null, null);

        assertEquals(LocalTime.of(11, 0), modificado.getHora());
    }

    // ---- Realizado

    @Test
    void pagarTodoPorAdelantadoNoLoPasaARealizado() throws Exception {
        Turno t = turnoDeDiezAOnce();
        t.registrarPago(MetodoPago.EFECTIVO, PRECIO, LocalDateTime.now(), TipoPago.SENA, LocalDateTime.now());

        assertEquals(Estado.CONFIRMADO, t.getEstado());
    }

    @Test
    void conTodoPagoNoPasaARealizadoMientrasElTurnoEstaEnCurso() throws Exception {
        Turno t = turnoDeDiezAOnce();
        t.registrarPago(MetodoPago.EFECTIVO, PRECIO, LocalDateTime.now(), TipoPago.SENA, LocalDateTime.now());

        assertFalse(t.pasarARealizadoSiCorresponde(LocalDateTime.of(EN_UNA_SEMANA, LocalTime.of(10, 30))));
        assertEquals(Estado.CONFIRMADO, t.getEstado());
    }

    @Test
    void conTodoPagoPasaARealizadoCuandoTermina() throws Exception {
        Turno t = turnoDeDiezAOnce();
        t.registrarPago(MetodoPago.EFECTIVO, PRECIO, LocalDateTime.now(), TipoPago.SENA, LocalDateTime.now());

        assertTrue(t.pasarARealizadoSiCorresponde(LocalDateTime.of(EN_UNA_SEMANA, LocalTime.of(11, 0))));
        assertEquals(Estado.REALIZADO, t.getEstado());
    }

    @Test
    void sinTodoPagoNoPasaARealizadoAunqueHayaTerminado() throws Exception {
        Turno t = turnoDeDiezAOnce();
        t.registrarPago(MetodoPago.EFECTIVO, SENIA, LocalDateTime.now(), TipoPago.SENA, LocalDateTime.now());

        assertFalse(t.pasarARealizadoSiCorresponde(LocalDateTime.of(EN_UNA_SEMANA, LocalTime.of(12, 0))));
    }

    // ---- Listar

    // Un bloqueo de ana y uno de bea el mismo día
    private void bloquearUnoDeCadaUna() throws Exception {
        bloquearComoAna(CATORCE, DIECISEIS);
        sistema.crearBloqueo(null, EN_UNA_SEMANA, CATORCE, DIECISEIS, null, bea.getNombreUsuario());
        sincronizar();
    }

    @Test
    void laAdminVeTodosLosBloqueosDelRango() throws Exception {
        bloquearUnoDeCadaUna();

        List<BloqueoHorario> lista = sistema.listarBloqueos(EN_UNA_SEMANA, EN_UNA_SEMANA, null, admin.getNombreUsuario());

        assertEquals(2, lista.size());
    }

    @Test
    void laAdminPuedeFiltrarLosBloqueosPorEsteticista() throws Exception {
        bloquearUnoDeCadaUna();

        List<BloqueoHorario> lista = sistema.listarBloqueos(EN_UNA_SEMANA, EN_UNA_SEMANA, bea.getId(), admin.getNombreUsuario());

        assertEquals(1, lista.size());
        assertEquals(bea.getId(), lista.get(0).getEsteticista().getId());
    }

    @Test
    void laEsteticistaSoloVeSusBloqueosAunquePidaLosDeOtra() throws Exception {
        bloquearUnoDeCadaUna();

        List<BloqueoHorario> lista = sistema.listarBloqueos(EN_UNA_SEMANA, EN_UNA_SEMANA, bea.getId(), ana.getNombreUsuario());

        assertEquals(1, lista.size());
        assertEquals(ana.getId(), lista.get(0).getEsteticista().getId());
    }

    @Test
    void noIncluyeBloqueosFueraDelRangoYLosOrdenaPorHora() throws Exception {
        bloquearComoAna(LocalTime.of(18, 0), LocalTime.of(19, 0));
        bloquearComoAna(LocalTime.of(9, 0), LocalTime.of(10, 0));
        sistema.crearBloqueo(null, EN_UNA_SEMANA.plusDays(3), CATORCE, DIECISEIS, null, ana.getNombreUsuario());
        sincronizar();

        List<BloqueoHorario> lista = sistema.listarBloqueos(EN_UNA_SEMANA, EN_UNA_SEMANA, null, admin.getNombreUsuario());

        assertEquals(2, lista.size());
        assertEquals(LocalTime.of(9, 0), lista.get(0).getHoraInicio());
        assertEquals(LocalTime.of(18, 0), lista.get(1).getHoraInicio());
    }

    @Test
    void noListaBloqueosSinFechasOConDesdePosteriorAHasta() {
        String adm = admin.getNombreUsuario();
        assertThrows(TurnoException.class, () -> sistema.listarBloqueos(null, EN_UNA_SEMANA, null, adm));
        assertThrows(TurnoException.class, () -> sistema.listarBloqueos(EN_UNA_SEMANA, EN_UNA_SEMANA.minusDays(1), null, adm));
    }

    // ---- Eliminar

    @Test
    void laEsteticistaEliminaSuBloqueoYElHorarioQuedaLibre() throws Exception {
        BloqueoHorario b = bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        sistema.eliminarBloqueo(b.getId(), ana.getNombreUsuario());
        sincronizar();

        assertFalse(bloqueoRepository.existsById(b.getId()));
        assertEquals(CATORCE, agendarLucia(EN_UNA_SEMANA, CATORCE).getHora());
    }

    @Test
    void laEsteticistaNoEliminaElBloqueoDeOtra() throws Exception {
        BloqueoHorario deBea = sistema.crearBloqueo(null, EN_UNA_SEMANA, CATORCE, DIECISEIS, null, bea.getNombreUsuario());
        sincronizar();

        TurnoException ex = assertThrows(TurnoException.class,
                () -> sistema.eliminarBloqueo(deBea.getId(), ana.getNombreUsuario()));
        assertEquals("Solo podés eliminar los bloqueos de tu propia agenda.", ex.getMessage());
        assertTrue(bloqueoRepository.existsById(deBea.getId()));
    }

    @Test
    void laAdminEliminaElBloqueoDeCualquiera() throws Exception {
        BloqueoHorario b = bloquearComoAna(CATORCE, DIECISEIS);
        sincronizar();

        sistema.eliminarBloqueo(b.getId(), admin.getNombreUsuario());
        sincronizar();

        assertFalse(bloqueoRepository.existsById(b.getId()));
    }

    @Test
    void noEliminaUnBloqueoInexistente() {
        TurnoException ex = assertThrows(TurnoException.class,
                () -> sistema.eliminarBloqueo(ID_INEXISTENTE, admin.getNombreUsuario()));
        assertEquals("Bloqueo no encontrado", ex.getMessage());
    }

    @Test
    void noBloqueaNiListaNiEliminaConUsuarioInexistente() {
        assertThrows(TurnoException.class, () -> sistema.crearBloqueo(null, EN_UNA_SEMANA, CATORCE, DIECISEIS, null, "nadie"));
        assertThrows(TurnoException.class, () -> sistema.listarBloqueos(EN_UNA_SEMANA, EN_UNA_SEMANA, null, "nadie"));
        assertThrows(TurnoException.class, () -> sistema.eliminarBloqueo(1L, "nadie"));
    }

    @Test
    void laFachadaCreaListaYEliminaBloqueos() throws Exception {
        BloqueoHorario b = fachada.crearBloqueo(null, EN_UNA_SEMANA, CATORCE, DIECISEIS, "Feriado", ana.getNombreUsuario());

        assertEquals(1, fachada.listarBloqueos(EN_UNA_SEMANA, EN_UNA_SEMANA, null, admin.getNombreUsuario()).size());

        fachada.eliminarBloqueo(b.getId(), ana.getNombreUsuario());
        assertTrue(fachada.listarBloqueos(EN_UNA_SEMANA, EN_UNA_SEMANA, null, admin.getNombreUsuario()).isEmpty());
    }


    // ---------- Estados del turno: pagos y confirmación ----------

    @Test
    void laSeniaDelCincuentaPorCientoConfirmaElTurno() throws Exception {
        Turno t = agendarLucia();

        pagar(t, MITAD, TipoPago.SENA);

        Turno releido = releer(t.getId());
        assertEquals(Estado.CONFIRMADO, releido.getEstado());
        assertEquals(1, releido.getPagos().size());
    }

    @Test
    void laSeniaPorEncimaDelCincuentaPorCientoTambienConfirma() throws Exception {
        Turno t = agendarLucia();

        pagar(t, new BigDecimal("800.00"), TipoPago.SENA);

        assertEquals(Estado.CONFIRMADO, releer(t.getId()).getEstado());
    }

    @Test
    void rechazaUnaSeniaMenorAlCincuentaPorCiento() throws Exception {
        Turno t = agendarLucia();

        assertThrows(PagoException.class, () -> pagar(t, new BigDecimal("599.99"), TipoPago.SENA));

        Turno releido = releer(t.getId());
        assertEquals(Estado.SIN_CONFIRMAR, releido.getEstado());
        assertTrue(releido.getPagos().isEmpty());
    }

    @Test
    void rechazaUnPagoQueSuperaElPrecioFinal() throws Exception {
        Turno t = agendarLucia();

        assertThrows(PagoException.class, () -> pagar(t, new BigDecimal("1200.01"), TipoPago.SENA));
    }

    @Test
    void rechazaUnPagoConMontoCeroONegativo() throws Exception {
        Turno t = agendarLucia();

        assertThrows(PagoException.class, () -> pagar(t, BigDecimal.ZERO, TipoPago.SENA));
        assertThrows(PagoException.class, () -> pagar(t, new BigDecimal("-10"), TipoPago.SENA));
    }

    @Test
    void noAceptaElSaldoSiElTurnoNoEstaConfirmado() throws Exception {
        Turno t = agendarLucia();

        assertThrows(PagoException.class, () -> pagar(t, MITAD, TipoPago.SALDO));
        assertTrue(releer(t.getId()).getPagos().isEmpty());
    }

    @Test
    void noAceptaOtraSeniaSiElTurnoYaEstaConfirmado() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);

        assertThrows(PagoException.class, () -> pagar(t, new BigDecimal("100.00"), TipoPago.SENA));
    }

    @Test
    void noAceptaLaSeniaSiYaVencioElPlazo() throws Exception {
        Turno t = agendarLucia();
        t.setFechaVencimientoSenia(LocalDateTime.now().minusMinutes(1));
        turnoRepository.save(t);

        assertThrows(PagoException.class, () -> pagar(t, MITAD, TipoPago.SENA));
        assertEquals(Estado.SIN_CONFIRMAR, releer(t.getId()).getEstado());
    }

    @Test
    void noAceptaPagosEnUnTurnoCancelado() throws Exception {
        Turno t = agendarLucia();
        sistema.cancelarTurno(t.getId(), false);

        assertThrows(PagoException.class, () -> pagar(t, MITAD, TipoPago.SENA));
    }

    @Test
    void noAceptaPagosEnUnTurnoRealizadoNiNoAsistio() throws Exception {
        Turno realizado = agendarLucia(EN_UNA_SEMANA, DIEZ);
        realizado.setEstado(Estado.REALIZADO);
        turnoRepository.save(realizado);
        Turno noAsistio = agendarLucia(EN_UNA_SEMANA.plusDays(1), DIEZ);
        noAsistio.setEstado(Estado.NO_ASISTIO);
        turnoRepository.save(noAsistio);

        assertThrows(PagoException.class, () -> pagar(realizado, MITAD, TipoPago.SALDO));
        assertThrows(PagoException.class, () -> pagar(noAsistio, MITAD, TipoPago.SALDO));
    }

    @Test
    void elSaldoParcialNoCambiaElEstado() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);

        pagar(t, new BigDecimal("300.00"), TipoPago.SALDO);

        Turno releido = releer(t.getId());
        assertEquals(Estado.CONFIRMADO, releido.getEstado());
        assertEquals(2, releido.getPagos().size());
    }

    @Test
    void rechazaUnSaldoQueSuperaLoQueFalta() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);

        assertThrows(PagoException.class, () -> pagar(t, new BigDecimal("600.01"), TipoPago.SALDO));
    }

    // ---------- Estados del turno: realizado ----------

    @Test
    void siSePagaTodoAntesDeLaHoraElTurnoSigueConfirmado() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);

        pagar(t, MITAD, TipoPago.SALDO);

        assertEquals(Estado.CONFIRMADO, releer(t.getId()).getEstado());
    }

    @Test
    void siSePagaElSaldoConElTurnoYaEmpezadoPasaARealizado() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);
        hacerQueYaEmpezo(t);

        pagar(t, MITAD, TipoPago.SALDO);

        assertEquals(Estado.REALIZADO, releer(t.getId()).getEstado());
    }

    @Test
    void elJobPasaARealizadoLosConfirmadosPagadosQueYaEmpezaron() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);
        pagar(t, MITAD, TipoPago.SALDO);
        hacerQueYaEmpezo(t);

        sistema.marcarTurnosRealizados();

        assertEquals(Estado.REALIZADO, releer(t.getId()).getEstado());
    }

    @Test
    void elJobNoTocaLosTurnosConSaldoPendienteNiLosQueNoEmpezaron() throws Exception {
        Turno conSaldoPendiente = agendarLucia(EN_UNA_SEMANA, DIEZ);
        pagar(conSaldoPendiente, MITAD, TipoPago.SENA);
        hacerQueYaEmpezo(conSaldoPendiente);
        Turno futuroPagado = agendarLucia(EN_UNA_SEMANA.plusDays(1), DIEZ);
        pagar(futuroPagado, MITAD, TipoPago.SENA);
        pagar(futuroPagado, MITAD, TipoPago.SALDO);

        sistema.marcarTurnosRealizados();

        assertEquals(Estado.CONFIRMADO, releer(conSaldoPendiente.getId()).getEstado());
        assertEquals(Estado.CONFIRMADO, releer(futuroPagado.getId()).getEstado());
    }

    // ---------- Estados del turno: no asistió ----------

    @Test
    void marcaNoAsistioYLaSeniaQuedaRetenidaPorDefecto() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);
        hacerQueYaEmpezo(t);

        sistema.marcarNoAsistio(t.getId(), null);

        Turno releido = releer(t.getId());
        assertEquals(Estado.NO_ASISTIO, releido.getEstado());
        assertEquals(DestinoSenia.RETENIDA, releido.getDestinoSenia());
        assertEquals(0, BigDecimal.ZERO.compareTo(releido.getCliente().getSaldoAFavor()));
    }

    @Test
    void marcaNoAsistioPasandoLaSeniaASaldoAFavor() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);
        hacerQueYaEmpezo(t);

        sistema.marcarNoAsistio(t.getId(), DestinoSenia.SALDO_A_FAVOR);

        Turno releido = releer(t.getId());
        assertEquals(DestinoSenia.SALDO_A_FAVOR, releido.getDestinoSenia());
        assertEquals(0, MITAD.compareTo(releido.getCliente().getSaldoAFavor()));
    }

    @Test
    void marcaNoAsistioDevolviendoLaSenia() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);
        hacerQueYaEmpezo(t);

        sistema.marcarNoAsistio(t.getId(), DestinoSenia.DEVUELTA);

        Turno releido = releer(t.getId());
        assertEquals(DestinoSenia.DEVUELTA, releido.getDestinoSenia());
        assertEquals(0, BigDecimal.ZERO.compareTo(releido.getCliente().getSaldoAFavor()));
    }

    @Test
    void noMarcaNoAsistioAntesDeQueEmpieceElTurno() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);

        assertThrows(TurnoException.class, () -> sistema.marcarNoAsistio(t.getId(), null));
        assertEquals(Estado.CONFIRMADO, releer(t.getId()).getEstado());
    }

    @Test
    void noMarcaNoAsistioUnTurnoSinConfirmar() throws Exception {
        Turno t = agendarLucia();
        hacerQueYaEmpezo(t);

        assertThrows(TurnoException.class, () -> sistema.marcarNoAsistio(t.getId(), null));
    }

    @Test
    void noMarcaNoAsistioDosVeces() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);
        hacerQueYaEmpezo(t);
        sistema.marcarNoAsistio(t.getId(), null);

        assertThrows(TurnoException.class, () -> sistema.marcarNoAsistio(t.getId(), null));
    }

    @Test
    void noMarcaNoAsistioUnTurnoPagadoPorCompleto() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);
        pagar(t, MITAD, TipoPago.SALDO);
        hacerQueYaEmpezo(t);

        assertThrows(TurnoException.class, () -> sistema.marcarNoAsistio(t.getId(), null));
    }

    @Test
    void noMarcaNoAsistioConUnDestinoInvalido() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);
        hacerQueYaEmpezo(t);

        assertThrows(TurnoException.class, () -> sistema.marcarNoAsistio(t.getId(), DestinoSenia.SIN_SENIA));
        assertEquals(Estado.CONFIRMADO, releer(t.getId()).getEstado());
    }

    @Test
    void noMarcaNoAsistioUnTurnoInexistente() {
        assertThrows(TurnoException.class, () -> sistema.marcarNoAsistio(ID_INEXISTENTE, null));
    }

    @Test
    void unTurnoCanceladoNoVuelveAConfirmarse() throws Exception {
        Turno t = agendarLucia();
        sistema.cancelarTurno(t.getId(), false);

        assertThrows(PagoException.class, () -> pagar(t, MITAD, TipoPago.SENA));
        assertEquals(Estado.CANCELADO, releer(t.getId()).getEstado());
    }

    // ---------- Saldo a favor al agendar (RF.34) ----------

    @Test
    void sinSaldoNoRegistraPagos() throws Exception {
        Turno t = releer(agendarLucia().getId());

        assertTrue(t.getPagos().isEmpty());
        assertEquals(Estado.SIN_CONFIRMAR, t.getEstado());
    }

    @Test
    void conSaldoMenorALaSeniaLoUsaYQuedaSinConfirmar() throws Exception {
        Cliente lucia = luciaConSaldo("200.00");

        Turno t = releer(agendarLucia().getId());

        assertEquals(1, t.getPagos().size());
        assertEquals(MetodoPago.SALDO_A_FAVOR, t.getPagos().get(0).getMetodoPago());
        assertEquals(0, new BigDecimal("200.00").compareTo(t.totalPagado()));
        assertEquals(Estado.SIN_CONFIRMAR, t.getEstado());
        assertEquals(0, BigDecimal.ZERO.compareTo(saldoDe(lucia)));
    }

    @Test
    void conSaldoQueCubreLaSeniaConfirma() throws Exception {
        Cliente lucia = luciaConSaldo("800.00");

        Turno t = releer(agendarLucia().getId());

        assertEquals(Estado.CONFIRMADO, t.getEstado());
        assertEquals(0, new BigDecimal("800.00").compareTo(t.totalPagado()));
        assertEquals(0, BigDecimal.ZERO.compareTo(saldoDe(lucia)));
    }

    @Test
    void conSaldoMayorAlPrecioUsaSoloElPrecioYNoLoPasaARealizado() throws Exception {
        Cliente lucia = luciaConSaldo("1500.00");

        Turno t = releer(agendarLucia().getId());

        assertEquals(0, PRECIO.compareTo(t.totalPagado()));
        assertEquals(Estado.CONFIRMADO, t.getEstado());
        assertEquals(0, new BigDecimal("300.00").compareTo(saldoDe(lucia)));
    }

    @Test
    void despuesDelSaldoPagaElRestoDeLaSeniaYConfirma() throws Exception {
        luciaConSaldo("200.00");
        Turno t = releer(agendarLucia().getId());

        t.registrarPago(MetodoPago.TRANSFERENCIA, new BigDecimal("400.00"), LocalDateTime.now(), TipoPago.SENA, LocalDateTime.now());

        assertEquals(Estado.CONFIRMADO, t.getEstado());
    }

    @Test
    void siElRestoNoCompletaLaSeniaNoSeAcepta() throws Exception {
        luciaConSaldo("200.00");
        Turno t = releer(agendarLucia().getId());

        assertThrows(PagoException.class, () -> t.registrarPago(MetodoPago.TRANSFERENCIA,
            new BigDecimal("300.00"), LocalDateTime.now(), TipoPago.SENA, LocalDateTime.now()));
    }

    @Test
    void sinSaldoUnaSeniaParcialSigueSinAceptarse() throws Exception {
        Turno t = agendarLucia();

        assertThrows(PagoException.class, () -> t.registrarPago(MetodoPago.TRANSFERENCIA,
            new BigDecimal("300.00"), LocalDateTime.now(), TipoPago.SENA, LocalDateTime.now()));
    }

    @Test
    void alVencerConSeniaParcialLeDevuelveElSaldoYCancela() throws Exception {
        Cliente lucia = luciaConSaldo("200.00");
        Turno t = agendarLucia();
        t.setFechaVencimientoSenia(LocalDateTime.now().minusHours(1));
        turnoRepository.save(t);
        sincronizar();

        sistema.borrarTurnosSinConfirmarVencidos();

        Turno vencido = releer(t.getId());
        assertEquals(Estado.CANCELADO, vencido.getEstado());
        assertEquals(DestinoSenia.SALDO_A_FAVOR, vencido.getDestinoSenia());
        assertEquals(0, new BigDecimal("200.00").compareTo(saldoDe(lucia)));
    }

    @Test
    void elSaldoAFavorSeTopeaConElPrecioEditado() throws Exception {
        Cliente lucia = luciaConSaldo("1500.00");

        Turno t = releer(sistema.crearTurno(EN_UNA_SEMANA, DIEZ, ana.getId(), manicura.getId(),
                "Lucía Pérez", "lucia@kina.test", TELEFONO, null, new BigDecimal("1000.00")).getId());

        assertEquals(0, new BigDecimal("1000.00").compareTo(t.totalPagado()));
        assertEquals(0, new BigDecimal("500.00").compareTo(saldoDe(lucia)));
    }

    @Test
    void noAceptaUnPrecioMenorALoPagado() throws Exception {
        Turno t = agendarLucia();
        pagar(t, MITAD, TipoPago.SENA);

        assertThrows(TurnoException.class, () -> sistema.modificarTurno(t.getId(), EN_UNA_SEMANA, DIEZ,
                ana.getId(), manicura.getId(), null, new BigDecimal("500.00")));
    }

    @Test
    void cancelaLosSinPagosQueYaEmpezaron() throws Exception {
        Turno t = hacerQueYaEmpezo(agendarLucia());
        sincronizar();

        sistema.borrarTurnosSinConfirmarVencidos();

        assertEquals(Estado.CANCELADO, releer(t.getId()).getEstado());
    }
}
