package com.realestate.v1.tools;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayInputStream;
import java.util.Map;

@Component
public class EmailSender {

    private static final Logger log = LoggerFactory.getLogger(EmailSender.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${mail.from:info@traumimmobilien-projekt.de}")
    private String mailFrom;

    public EmailSender(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender     = mailSender;
        this.templateEngine = templateEngine;
    }

    /**
     * Renders a Thymeleaf HTML email template and sends it with a PDF attachment.
     *
     * @param to           recipient email address
     * @param subject      email subject
     * @param templateName template path relative to {@code templates/} (e.g. {@code "email/kaufabsichtserklaerung-email"})
     * @param variables    model variables passed to the template
     * @param pdf          PDF bytes to attach
     * @param filename     attachment filename
     */
    public void sendWithAttachment(String to,
                                   String subject,
                                   String templateName,
                                   Map<String, Object> variables,
                                   byte[] pdf,
                                   String filename) throws Exception {
        Context ctx = new Context();
        ctx.setVariables(variables);
        String html = templateEngine.process(templateName, ctx);

        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
        helper.setFrom(mailFrom);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(html, true);   // true = isHtml
        helper.addAttachment(filename, () -> new ByteArrayInputStream(pdf));
        mailSender.send(msg);
        log.info("HTML email sent to {} — subject: {}", to, subject);
    }
}
