package com.kinastudio.webapp.dominio;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@ExtendWith(MockitoExtension.class)
class ServicioEmailConfirmacionTest {

    @Mock
    private ObjectProvider<JavaMailSender> proveedor;

    @Mock
    private JavaMailSender sender;

    private ServicioEmailSmtp servicio(String remitente, String usuarioSmtp) {
        when(proveedor.getIfAvailable()).thenReturn(sender);
        return new ServicioEmailSmtp(proveedor, remitente, "http://localhost:5173", usuarioSmtp);
    }

    // Turno de 1200 con una seña de 600
    private Turno turnoConSenia() throws Exception {
        Usuario ana = new Usuario("ana@kina.test", "ana", "hash", "Ana López", TipoUsuario.ESTETICISTA);
        Servicio manicura = new Servicio("Manicura", List.of(ana), 60, List.of(), new BigDecimal("1200.00"));
        LocalDate fecha = LocalDate.now().plusDays(7);
        Turno turno = new Turno(fecha, LocalTime.of(10, 0), ana, manicura, new BigDecimal("1200.00"), null,
                "Lucía Pérez", "lucia@kina.test", "59899123456",
                LocalDateTime.now().plusHours(24), LocalTime.of(11, 0));
        turno.registrarPago(MetodoPago.TRANSFERENCIA, new BigDecimal("600.00"), LocalDateTime.now(),
                TipoPago.SENA, LocalDateTime.now());
        return turno;
    }

    @Test
    void mandaLaConfirmacionConLosDatosDelTurno() throws Exception {
        servicio("turnos@kina.test", "usuario").enviarConfirmacion(turnoConSenia());

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(sender).send(captor.capture());
        SimpleMailMessage mensaje = captor.getValue();

        assertEquals("turnos@kina.test", mensaje.getFrom());
        assertArrayEquals(new String[] { "lucia@kina.test" }, mensaje.getTo());
        assertTrue(mensaje.getText().contains("Manicura"));
        assertTrue(mensaje.getText().contains("Seña pagada: $ 600.00"));
        assertTrue(mensaje.getText().contains("Saldo pendiente: $ 600.00"));
    }

    @Test
    void sinRemitenteNoLoCompleta() throws Exception {
        servicio("", "usuario").enviarConfirmacion(turnoConSenia());

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(sender).send(captor.capture());
        assertNull(captor.getValue().getFrom());
    }

    @Test
    void sinSmtpConfiguradoNoManda() throws Exception {
        servicio("", "").enviarConfirmacion(turnoConSenia());

        verify(sender, never()).send(any(SimpleMailMessage.class));
    }

    @Test
    void siElEnvioFallaNoLanzaError() throws Exception {
        ServicioEmailSmtp servicio = servicio("", "usuario");
        doThrow(new MailSendException("fallo")).when(sender).send(any(SimpleMailMessage.class));
        Turno turno = turnoConSenia();

        assertDoesNotThrow(() -> servicio.enviarConfirmacion(turno));
    }
}