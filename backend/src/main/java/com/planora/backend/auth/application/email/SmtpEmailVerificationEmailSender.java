package com.planora.backend.auth.application.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailPreparationException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;

@Component
public class SmtpEmailVerificationEmailSender implements EmailVerificationEmailSender {

    private static final Logger log = LoggerFactory.getLogger(SmtpEmailVerificationEmailSender.class);
    private final JavaMailSender mailSender;
    private final EmailTemplateService emailTemplateService;
    private final String fromAddress;

    public SmtpEmailVerificationEmailSender(JavaMailSender mailSender, EmailTemplateService emailTemplateService, @Value("${planora.mail.from}") String fromAddress) {
        this.mailSender = mailSender;
        this.emailTemplateService = emailTemplateService;
        this.fromAddress = fromAddress;
    }

    @Override
    public void sendVerificationCode(
        String firstName,
        String email,
        String code,
        Instant expiresAt
    ) {
        Objects.requireNonNull(expiresAt, "expiresAt must not be null");

        Duration remaining = Duration.between(Instant.now(), expiresAt);

        if (remaining.isZero() || remaining.isNegative()) {
            log.warn("Email verification code for {} has already expired. Code not sent.", email);
            return;
        }

        long remainingMinutes = remaining.toMinutes();

        String expirationMessage = remainingMinutes > 0
            ? "Este código vence en %d minutos.".formatted(remainingMinutes)
            : "Este código vence en menos de un minuto.";

        sendHtmlVerificationMessage(firstName, email, code, expirationMessage);
    }

    private void sendHtmlVerificationMessage(
        String firstName,
        String email,
        String code,
        String expirationMessage
    ) {
        Map<String, Object> variables = Map.of(
            "firstName", firstName,
            "verificationCode", code,
            "expirationMessage", expirationMessage
        );

        String htmlContent = emailTemplateService.process(
            "emails/email-verification",
            variables
        );

        String plainText = """
            Hola, %s,

            Tu código de verificación de Planora es: %s

            %s

            Si no solicitaste este código, puedes ignorar este correo.

            Por seguridad, no compartas este código con nadie.
            """.formatted(
            firstName,
            code,
            expirationMessage
        );

        MimeMessage mimeMessage = mailSender.createMimeMessage();

        try {
            MimeMessageHelper helper = new MimeMessageHelper(
                mimeMessage,
                true,
                StandardCharsets.UTF_8.name()
            );

            helper.setFrom(fromAddress);
            helper.setTo(email);
            helper.setSubject("Verifica tu correo electrónico - Planora");
            helper.setText(plainText, htmlContent);

            mailSender.send(mimeMessage);

        } catch (MessagingException e) {
            throw new MailPreparationException(
                "Could not prepare email message.", e
            );
        }
    }

}
