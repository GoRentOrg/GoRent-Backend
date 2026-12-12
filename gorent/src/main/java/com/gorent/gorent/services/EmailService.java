package com.gorent.gorent.services;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final String from;

    @Value("${app.mail.enabled:true}")
    private boolean mailEnabled;

    // Local mode: print one-time codes in the console instead of sending email.
    @Value("${app.mail.log-codes:false}")
    private boolean logCodes;

    // Optional: send through Brevo's HTTPS API (works on hosts that block SMTP ports).
    @Value("${BREVO_API_KEY:}")
    private String brevoApiKey;

    // Optional: send through Resend's HTTPS API (needs a verified domain). Takes priority over Brevo.
    @Value("${RESEND_API_KEY:}")
    private String resendApiKey;

    @Autowired
    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine,
            @Value("${spring.mail.username}") String from) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.from = from;
    }

    // Plain text
    @Async
    public void sendSimple(String to, String subject, String text) {
        if (!mailEnabled) {
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }

    // HTML rendered from a Thymeleaf template
    @Async
    public void sendHtml(String to, String subject, String template,
            Map<String, Object> variables) {
        if (logCodes && variables != null && variables.get("code") != null) {
            log.warn("\n=====================================\n  GoRent code for {}:  {}\n=====================================", to, variables.get("code"));
        }
        if (!mailEnabled) {
            return;
        }
        try {
            Context context = new Context();
            context.setVariables(variables);
            String html = templateEngine.process(template, context);

            if (resendApiKey != null && !resendApiKey.isBlank()) {
                sendViaResend(to, subject, html);
                return;
            }
            if (brevoApiKey != null && !brevoApiKey.isBlank()) {
                sendViaBrevo(to, subject, html);
                return;
            }

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true); // true = HTML
            mailSender.send(message);
        } catch (MailException | MessagingException e) {
            log.error("Failed to send email using template {}", template, e);
        }
    }

    private void sendViaResend(String to, String subject, String html) {
        try {
            String body = "{\"from\":" + json("GoRent <" + from + ">") + ",\"to\":[" + json(to) + "],"
                    + "\"subject\":" + json(subject) + ",\"html\":" + json(html) + "}";
            java.net.http.HttpRequest req = java.net.http.HttpRequest
                    .newBuilder(java.net.URI.create("https://api.resend.com/emails"))
                    .header("Authorization", "Bearer " + resendApiKey.trim())
                    .header("Content-Type", "application/json")
                    .timeout(java.time.Duration.ofSeconds(15))
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(body)).build();
            var res = java.net.http.HttpClient.newHttpClient().send(req,
                    java.net.http.HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 300) {
                log.error("Resend email failed: HTTP {} {}", res.statusCode(), res.body());
            } else {
                log.info("Verification email sent via Resend to {}", to);
            }
        } catch (Exception e) {
            log.error("Resend email failed", e);
        }
    }

    private void sendViaBrevo(String to, String subject, String html) {
        try {
            String body = "{\"sender\":{\"email\":" + json(from) + ",\"name\":\"GoRent\"},"
                    + "\"to\":[{\"email\":" + json(to) + "}],"
                    + "\"subject\":" + json(subject) + ","
                    + "\"htmlContent\":" + json(html) + "}";
            java.net.http.HttpRequest req = java.net.http.HttpRequest
                    .newBuilder(java.net.URI.create("https://api.brevo.com/v3/smtp/email"))
                    .header("api-key", brevoApiKey.trim())
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .timeout(java.time.Duration.ofSeconds(15))
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofString(body)).build();
            var res = java.net.http.HttpClient.newHttpClient().send(req,
                    java.net.http.HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() >= 300) {
                log.error("Brevo email failed: HTTP {} {}", res.statusCode(), res.body());
            } else {
                log.info("Verification email sent via Brevo to {}", to);
            }
        } catch (Exception e) {
            log.error("Brevo email failed", e);
        }
    }

    private static String json(String v) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : v.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> { if (c < 0x20) sb.append(String.format("\\u%04x", (int) c)); else sb.append(c); }
            }
        }
        return sb.append('"').toString();
    }
}
