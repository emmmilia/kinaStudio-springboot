package com.kinastudio.webapp.dominio;

import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Envía los mails por SMTP (Brevo). Si no hay usuario SMTP configurado (KINA_MAIL_USER vacía),
 * escribe el enlace en el log para poder probar el flujo en desarrollo sin mandar mails.
 */
@Component
public class ServicioEmailSmtp implements ServicioEmail {

    private static final Logger LOG = LoggerFactory.getLogger(ServicioEmailSmtp.class);
    private static final String ASUNTO = "Kina Studio - Restablecer contraseña";

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String remitente;
    private final String urlFront;
    private final String usuarioSmtp;

    public ServicioEmailSmtp(ObjectProvider<JavaMailSender> mailSender,
            @Value("${kina.mail.remitente:}") String remitente,
            @Value("${kina.front.url:http://localhost:5173}") String urlFront,
            @Value("${spring.mail.username:}") String usuarioSmtp) {
        this.mailSender = mailSender;
        this.remitente = remitente;
        this.urlFront = quitarBarrasFinales(urlFront);
        this.usuarioSmtp = usuarioSmtp;
    }

    @Override
    public void enviarRecuperacion(String destinatario, String nombreCompleto, String token) {
        String enlace = this.urlFront + "/?token=" + token;
        JavaMailSender sender = this.mailSender.getIfAvailable();

        if (sender == null || this.usuarioSmtp.isBlank()) {
            LOG.warn("SMTP sin configurar: no se envió el mail. Enlace de recuperación para {}: {}",
                    destinatario, enlace);
            return;
        }

        SimpleMailMessage mensaje = new SimpleMailMessage();
        if (!this.remitente.isBlank()) {
            mensaje.setFrom(this.remitente);
        }
        mensaje.setTo(destinatario);
        mensaje.setSubject(ASUNTO);
        mensaje.setText("Hola " + nombreCompleto + ",\n\n"
                + "Recibimos un pedido para restablecer la contraseña de tu cuenta de Kina Studio.\n"
                + "Para elegir una contraseña nueva ingresá al siguiente enlace (vale 30 minutos):\n\n"
                + enlace + "\n\n"
                + "Si no fuiste vos, ignorá este mensaje: tu contraseña no se modifica.");
        try {
            sender.send(mensaje);
        } catch (MailException e) {
            LOG.error("No se pudo enviar el mail de recuperación a {}: {}", destinatario, e.getMessage());
        }
    }

    private static String quitarBarrasFinales(String url) {
        String limpia = url;
        while (limpia.endsWith("/")) {
            limpia = limpia.substring(0, limpia.length() - 1);
        }
        return limpia;
    }

    @Async
    @Override
    public void enviarConfirmacion(Turno turno) {
        String destinatario = turno.getMailCliente();
        JavaMailSender sender = this.mailSender.getIfAvailable();

        if (sender == null || this.usuarioSmtp.isBlank()) {
            LOG.warn("SMTP sin configurar: no se envió la confirmación del turno {} a {}",
                    turno.getId(), destinatario);
            return;
        }

        SimpleMailMessage mensaje = new SimpleMailMessage();
        if (!this.remitente.isBlank()) {
            mensaje.setFrom(this.remitente);
        }
        mensaje.setTo(destinatario);
        mensaje.setSubject("Kina Studio: tu turno está confirmado");
        mensaje.setText("Hola " + turno.getNombreCliente() + ",\n\n"
                + "Recibimos tu seña y tu turno quedó confirmado.\n\n"
                + "Servicio: " + turno.getServicio().getNombre() + "\n"
                + "Fecha: " + turno.getFecha().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "\n"
                + "Hora: " + turno.getHora().format(DateTimeFormatter.ofPattern("HH:mm")) + "\n"
                + "Esteticista: " + turno.getEsteticista().getNombreCompleto() + "\n"
                + "Precio: $ " + turno.getPrecioFinal().toPlainString() + "\n"
                + "Seña pagada: $ " + turno.totalPagado(TipoPago.SENA).toPlainString() + "\n"
                + "Saldo pendiente: $ " + turno.getPrecioFinal().subtract(turno.totalPagado()).toPlainString() + "\n\n"
                + "Si necesitás cancelar, avisanos con más de 24 horas de anticipación. "
                + "Con menos tiempo, la seña no se devuelve.\n\n"
                + "¡Te esperamos!");
        try {
            sender.send(mensaje);
        } catch (MailException e) {
            LOG.error("No se pudo enviar la confirmación a {}: {}", destinatario, e.getMessage());
        }
    }
}