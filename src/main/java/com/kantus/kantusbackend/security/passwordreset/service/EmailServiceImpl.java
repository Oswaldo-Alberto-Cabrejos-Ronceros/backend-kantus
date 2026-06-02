package com.kantus.kantusbackend.security.passwordreset.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailServiceImpl implements IEmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.mail.from-name}")
    private String fromName;

    @Value("${app.password-reset.expiration-minutes}")
    private int expirationMinutes;

    public EmailServiceImpl(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    /**
     * Envía el correo con el código de recuperación de forma asíncrona
     * para no bloquear el hilo HTTP del controlador.
     */
    @Override
    @Async
    public void sendPasswordResetCode(String toEmail, String recipientName, String code) {
        try {
            Context ctx = new Context();
            ctx.setVariable("name", recipientName);
            ctx.setVariable("code", code);
            ctx.setVariable("expirationMinutes", expirationMinutes);

            String htmlContent = templateEngine.process("password-reset-email", ctx);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromAddress, fromName);
            helper.setTo(toEmail);
            helper.setSubject("Código de recuperación – Kantus");
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Correo de recuperación enviado a: {}", toEmail);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            // Logueamos el error pero no lo propagamos al cliente
            // (la respuesta siempre es genérica para no revelar información)
            log.error("Error enviando correo de recuperación a {}: {}", toEmail, e.getMessage());
        }
    }
}
