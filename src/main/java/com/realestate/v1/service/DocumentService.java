package com.realestate.v1.service;

import com.realestate.v1.enums.SignatureStatus;
import com.realestate.v1.domain.Property;
import com.realestate.v1.repository.PropertyRepository;
import com.realestate.v1.domain.Document;
import com.realestate.v1.dto.DocumentDto;
import com.realestate.v1.mapper.DocumentMapper;
import com.realestate.v1.repository.DocumentRepository;
import jakarta.mail.internet.MimeMessage;
import jakarta.persistence.EntityNotFoundException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);
    private static final String TEMPLATE_PATH = "templates/kaufabsichtserklaerung-template.pdf";

    private final PropertyRepository propertyRepository;
    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;
    private final JavaMailSender mailSender;
    private final Path outputDir;

    @Value("${mail.from:info@traumimmobilien-projekt.de}")
    private String mailFrom;

    public DocumentService(PropertyRepository propertyRepository,
                           DocumentRepository documentRepository,
                           DocumentMapper documentMapper,
                           JavaMailSender mailSender,
                           @Value("${document.output-dir:./documents}") String outputDirStr) {
        this.propertyRepository = propertyRepository;
        this.documentRepository = documentRepository;
        this.documentMapper     = documentMapper;
        this.mailSender         = mailSender;
        this.outputDir          = Paths.get(outputDirStr);
    }

    public DocumentDto sendDocument(DocumentDto dto) throws IOException {
        Property property = propertyRepository.findById(dto.getPropertyId())
                .orElseThrow(() -> new EntityNotFoundException("Immobilie nicht gefunden: " + dto.getPropertyId()));

        byte[] filledPdf = fillTemplate(property, dto);

        Files.createDirectories(outputDir);
        String filename = "kaufabsichtserklaerung-" + UUID.randomUUID() + ".pdf";
        Path outputPath = outputDir.resolve(filename);
        Files.write(outputPath, filledPdf);

        Document document = documentMapper.toEntity(dto);
        document.setProperty(property);
        document.setLocalPdfPath(outputPath.toAbsolutePath().toString());

        try {
            sendEmail(dto.getBuyerEmail(), dto.getBuyerName(), property.getAdresseobjekt(), filledPdf, filename);
            document.setStatus(SignatureStatus.SENT);
            log.info("Email sent to {}", dto.getBuyerEmail());
        } catch (Exception e) {
            log.error("Email sending failed: {}", e.getMessage(), e);
            document.setStatus(SignatureStatus.FAILED);
        }

        document = documentRepository.save(document);
        return documentMapper.toDto(document);
    }

    @Transactional(readOnly = true)
    public List<DocumentDto> getAllDocuments() {
        return documentRepository.findAll().stream().map(documentMapper::toDto).toList();
    }

    // ── PDF generation ────────────────────────────────────────────────────

    private byte[] fillTemplate(Property property, DocumentDto dto) throws IOException {
        try (PDDocument pdf = Loader.loadPDF(new ClassPathResource(TEMPLATE_PATH).getContentAsByteArray());
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDAcroForm acroForm = pdf.getDocumentCatalog().getAcroForm();
            if (acroForm == null) throw new IllegalStateException("PDF template has no AcroForm fields");

            setField(acroForm, "dhFormfield-6245261982", property.getAdresseobjekt());
            setField(acroForm, "dhFormfield-6245261969", formatPrice(dto.getKaufpreis()));

            String buyerLine1 = safe(dto.getBuyerStrasse()) + (dto.getBuyerHausnummer() != null ? " " + dto.getBuyerHausnummer() : "");
            setField(acroForm, "dhFormfield-6245263417", buyerLine1.trim());
            String buyerLine2 = safe(dto.getBuyerPlz()) + (dto.getBuyerOrt() != null ? " " + dto.getBuyerOrt() : "");
            setField(acroForm, "dhFormfield-6245263559", buyerLine2.trim());
            setField(acroForm, "dhFormfield-6245268506", dto.getBuyerName());

            setField(acroForm, "dhFormfield-6245263608", formatPrice(dto.getReservierungsgebuehr()));
            setField(acroForm, "dhFormfield-6245263919", safe(dto.getGebuehrInWorten()));

            PDField ueberweisung = acroForm.getField("dhFormfield-6245270108");
            PDField barzahlung   = acroForm.getField("dhFormfield-6245270292");
            if ("Barzahlung".equalsIgnoreCase(dto.getZahlungsart())) {
                if (ueberweisung != null) ueberweisung.setValue("Off");
                if (barzahlung   != null) barzahlung.setValue("on");
            } else {
                if (ueberweisung != null) ueberweisung.setValue("on");
                if (barzahlung   != null) barzahlung.setValue("Off");
            }

            setField(acroForm, "dhFormfield-6245264732", dto.getReservierungVon() != null ? dto.getReservierungVon().toString() : "");
            setField(acroForm, "dhFormfield-6245264850", dto.getReservierungBis() != null ? dto.getReservierungBis().toString() : "");

            acroForm.flatten();
            pdf.save(out);
            return out.toByteArray();
        }
    }

    private void setField(PDAcroForm form, String name, String value) {
        PDField field = form.getField(name);
        if (field != null) {
            try { field.setValue(value != null ? value : ""); }
            catch (IOException e) { log.warn("Could not set field '{}': {}", name, e.getMessage()); }
        }
    }

    private String safe(String s) { return s == null ? "" : s; }

    private String formatPrice(BigDecimal price) {
        if (price == null) return "";
        return NumberFormat.getCurrencyInstance(Locale.GERMANY).format(price)
                .replace('\u00A0', ' ').replace('\u202F', ' ');
    }

    // ── Email ─────────────────────────────────────────────────────────────

    private void sendEmail(String to, String buyerName, String address, byte[] pdf, String filename) throws Exception {
        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
        h.setFrom(mailFrom);
        h.setTo(to);
        h.setSubject("Kaufabsichtserklärung – " + address);
        h.setText("Sehr geehrte/r " + buyerName + ",\n\nanbei erhalten Sie die Kaufabsichtserklärung für das Objekt:\n" + address +
                  "\n\nBitte drucken Sie das Dokument aus, unterschreiben Sie es und senden Sie es an uns zurück." +
                  "\n\nMit freundlichen Grüßen\nTraum Immobilien Projekt\ninfo@traumimmobilien-projekt.de");
        h.addAttachment(filename, () -> new java.io.ByteArrayInputStream(pdf));
        mailSender.send(msg);
    }
}
