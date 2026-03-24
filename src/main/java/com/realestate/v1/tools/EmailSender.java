package com.realestate.v1.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Base64;
import java.util.List;
import java.util.Map;

@Component
public class EmailSender {

    private static final Logger log = LoggerFactory.getLogger(EmailSender.class);
    private static final String RESEND_URL = "https://api.resend.com/emails";

    private final TemplateEngine templateEngine;
    private final RestClient restClient;

    @Value("${resend.api.key}")
    private String apiKey;

    @Value("${mail.from:onboarding@resend.dev}")
    private String mailFrom;

    public EmailSender(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
        this.restClient     = RestClient.create();
    }

    /**
     * Renders a Thymeleaf HTML template and sends it via the Resend HTTP API
     * with a PDF attachment. No SMTP ports used — works on any cloud platform.
     *
     * @param to           recipient email address
     * @param subject      email subject
     * @param templateName Thymeleaf template path (e.g. {@code "email/kaufabsichtserklaerung-email"})
     * @param variables    model variables passed to the template
     * @param pdf          PDF bytes to attach
     * @param filename     attachment filename shown to recipient
     */
    public void sendWithAttachment(String to,
                                   String subject,
                                   String templateName,
                                   Map<String, Object> variables,
                                   byte[] pdf,
                                   String filename) {
        Context ctx = new Context();
        ctx.setVariables(variables);
        String html = templateEngine.process(templateName, ctx);

        Map<String, Object> body = Map.of(
                "from",        mailFrom,
                "to",          List.of(to),
                "cc",          List.of(mailFrom),  // CC the sender for record-keeping
                "subject",         subject,
                "html",        html,
                "attachments", List.of(Map.of(
                        "filename", filename,
                        "content",  Base64.getEncoder().encodeToString(pdf)
                ))
        );

        restClient.post()
                .uri(RESEND_URL)
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();

        log.info("Email sent via Resend API to {} — subject: {}", to, subject);
    }
}
