package com.realestate.v1.tools;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;

@Component
public class EmailSender {

    private static final Logger log = LoggerFactory.getLogger(EmailSender.class);

    private final JavaMailSender mailSender;

    @Value("${mail.from:info@traumimmobilien-projekt.de}")
    private String mailFrom;

    public EmailSender(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Sends an email with a PDF attachment.
     *
     * @param to          recipient email address
     * @param subject     email subject
     * @param body        plain-text email body
     * @param pdf         PDF bytes to attach
     * @param filename    attachment filename
     * @throws Exception  if the message cannot be constructed or sent
     */
    public void sendWithAttachment(String to, String subject, String body, byte[] pdf, String filename) throws Exception {
        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(msg, true, "UTF-8");
        helper.setFrom(mailFrom);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body);
        helper.addAttachment(filename, () -> new ByteArrayInputStream(pdf));
        mailSender.send(msg);
        log.info("Email sent to {} — subject: {}", to, subject);
    }
}

