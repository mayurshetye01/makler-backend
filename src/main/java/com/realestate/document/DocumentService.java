package com.realestate.document;

import com.realestate.property.Property;
import com.realestate.property.PropertyRepository;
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

import jakarta.mail.internet.MimeMessage;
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
    private final JavaMailSender mailSender;
    private final Path outputDir;

    @Value("${mail.from:info@traumimmobilien-projekt.de}")
    private String mailFrom;

    public DocumentService(
            PropertyRepository propertyRepository,
            DocumentRepository documentRepository,
            JavaMailSender mailSender,
            @Value("${document.output-dir:./documents}") String outputDirStr) {
        this.propertyRepository = propertyRepository;
        this.documentRepository = documentRepository;
        this.mailSender = mailSender;
        this.outputDir = Paths.get(outputDirStr);
    }

    /**
     * Workflow:
     * 1. Load property from DB
     * 2. Generate filled PDF (overlay text on the static template)
     * 3. Save filled PDF locally
     * 4. Send PDF as email attachment to the buyer
     * 5. Persist Document entity with status SENT
     */
    public DocumentResponse sendDocument(DocumentRequest request) throws IOException {
        Property property = propertyRepository.findById(request.propertyId())
                .orElseThrow(() -> new EntityNotFoundException("Immobilie nicht gefunden: " + request.propertyId()));

        byte[] filledPdf = fillTemplate(property, request);

        Files.createDirectories(outputDir);
        String filename = "kaufabsichtserklaerung-" + UUID.randomUUID() + ".pdf";
        Path outputPath = outputDir.resolve(filename);
        Files.write(outputPath, filledPdf);
        log.info("Filled PDF saved to: {}", outputPath.toAbsolutePath());

        Document document = new Document();
        document.setProperty(property);
        document.setBuyerName(request.buyerName());
        document.setBuyerEmail(request.buyerEmail());
        document.setBuyerStrasse(request.buyerStrasse());
        document.setBuyerHausnummer(request.buyerHausnummer());
        document.setBuyerPlz(request.buyerPlz());
        document.setBuyerOrt(request.buyerOrt());
        document.setKaufpreis(request.kaufpreis());
        document.setReservierungsgebuehr(request.reservierungsgebuehr());
        document.setGebuehrInWorten(request.gebuehrInWorten());
        document.setZahlungsart(request.zahlungsart());
        document.setReservierungVon(request.reservierungVon());
        document.setReservierungBis(request.reservierungBis());        document.setLocalPdfPath(outputPath.toAbsolutePath().toString());

        try {
            sendEmail(request.buyerEmail(), request.buyerName(), property.getAdresseobjekt(), filledPdf, filename);
            document.setStatus(SignatureStatus.SENT);
            log.info("Email sent to {}", request.buyerEmail());
        } catch (Exception e) {
            log.error("Email sending failed: {}", e.getMessage(), e);
            document.setStatus(SignatureStatus.FAILED);
        }

        document = documentRepository.save(document);
        return DocumentResponse.from(document);
    }

    // ── PDF generation ────────────────────────────────────────────────────

    /**
     * Fills the AcroForm fields in the PDF template.
     * Field IDs were extracted from kaufabsichtserklrung-template.pdf.
     */
    private byte[] fillTemplate(Property property, DocumentRequest req) throws IOException {
        ClassPathResource res = new ClassPathResource(TEMPLATE_PATH);

        try (PDDocument pdf = Loader.loadPDF(res.getContentAsByteArray());
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDAcroForm acroForm = pdf.getDocumentCatalog().getAcroForm();
            if (acroForm == null) {
                throw new IllegalStateException("PDF template has no AcroForm fields");
            }

            // ── Die Immobilie ─────────────────────────────────────────────
            // Field at x=232, doctop=189 → property Straße+Hausnummer+PLZ+Ort
            setField(acroForm, "dhFormfield-6245261982", property.getAdresseobjekt());
            // Field at x=410, doctop=189 → Kaufpreis (right side)
            setField(acroForm, "dhFormfield-6245261969", formatPrice(req.kaufpreis()));

            // ── Kaufinteressent ───────────────────────────────────────────
            // Field at x=137, doctop=238 → Käufer Straße + Hausnummer
            String buyerLine1 = safe(req.buyerStrasse()) + (req.buyerHausnummer() != null ? " " + req.buyerHausnummer() : "");
            setField(acroForm, "dhFormfield-6245263417", buyerLine1.trim());
            // Field at x=137, doctop=267 → Käufer PLZ + Ort
            String buyerLine2 = safe(req.buyerPlz()) + (req.buyerOrt() != null ? " " + req.buyerOrt() : "");
            setField(acroForm, "dhFormfield-6245263559", buyerLine2.trim());

            // ── Käufer Name (doctop=605, left field) ─────────────────────
            setField(acroForm, "dhFormfield-6245268506", req.buyerName());

            // ── Reservierungsgebühr ───────────────────────────────────────
            // Field at x=137, doctop=303 → EURO amount
            setField(acroForm, "dhFormfield-6245263608", formatPrice(req.reservierungsgebuehr()));
            // Field at x=341, doctop=303 → in Worten
            setField(acroForm, "dhFormfield-6245263919", safe(req.gebuehrInWorten()));

            // ── Zahlungsart checkboxes ────────────────────────────────────
            PDField ueberweisung = acroForm.getField("dhFormfield-6245270108");
            PDField barzahlung   = acroForm.getField("dhFormfield-6245270292");
            if ("Barzahlung".equalsIgnoreCase(req.zahlungsart())) {
                if (ueberweisung != null) ueberweisung.setValue("Off");
                if (barzahlung   != null) barzahlung.setValue("on");
            } else {
                // Default: Überweisung
                if (ueberweisung != null) ueberweisung.setValue("on");
                if (barzahlung   != null) barzahlung.setValue("Off");
            }

            // ── Reservierungsdauer ────────────────────────────────────────
            // Field at x=70, doctop=431 → Von
            setField(acroForm, "dhFormfield-6245264732", req.reservierungVon() != null ? req.reservierungVon().toString() : "");
            // Field at x=307, doctop=431 → Bis
            setField(acroForm, "dhFormfield-6245264850", req.reservierungBis() != null ? req.reservierungBis().toString() : "");

            // ── Agent signature placeholder ───────────────────────────────
            // The signature field (dhFormfield-6245267042) is for the buyer's
            // physical signature — we leave it blank so the buyer can sign.
            // Agent details are already pre-printed on the PDF template.

            acroForm.flatten();
            pdf.save(out);
            return out.toByteArray();
        }
    }

    private void setField(PDAcroForm acroForm, String fieldName, String value) {
        PDField field = acroForm.getField(fieldName);
        if (field != null) {
            try {
                field.setValue(value != null ? value : "");
            } catch (IOException e) {
                log.warn("Could not set field '{}': {}", fieldName, e.getMessage());
            }
        } else {
            log.debug("AcroForm field '{}' not found — skipping", fieldName);
        }
    }

    private String safe(String s) { return s == null ? "" : s; }

    private String formatPrice(BigDecimal price) {
        if (price == null) return "";
        // German locale uses U+00A0 (non-breaking space) as thousands/currency separator,
        // but Helvetica StandardEncoding in the PDF template does not support U+00A0.
        // Replace ALL occurrences (thousands separator AND currency symbol separator) with regular space.
        String formatted = NumberFormat.getCurrencyInstance(Locale.GERMANY).format(price);
        // Replace non-breaking space (U+00A0) and narrow no-break space (U+202F) with regular space
        return formatted.replace('\u00A0', ' ').replace('\u202F', ' ');
    }

    // ── Email ─────────────────────────────────────────────────────────────

    private void sendEmail(String toEmail, String buyerName, String propertyAddress,
                           byte[] pdfBytes, String filename) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(mailFrom);
        helper.setTo(toEmail);
        helper.setSubject("Kaufabsichtserklärung – " + propertyAddress);
        helper.setText(
            "Sehr geehrte/r " + buyerName + ",\n\n" +
            "anbei erhalten Sie die Kaufabsichtserklärung für das Objekt:\n" +
            propertyAddress + "\n\n" +
            "Bitte drucken Sie das Dokument aus, unterschreiben Sie es und senden " +
            "Sie es an uns zurück.\n\n" +
            "Mit freundlichen Grüßen\n" +
            "Traum Immobilien Projekt\n" +
            "Tuncer ERZURUM\n" +
            "info@traumimmobilien-projekt.de\n" +
            "+49 178 722 3330"
        );

        helper.addAttachment(filename, () -> new java.io.ByteArrayInputStream(pdfBytes));
        mailSender.send(message);
    }

    @Transactional(readOnly = true)
    public List<DocumentResponse> getAllDocuments() {
        return documentRepository.findAll().stream().map(DocumentResponse::from).toList();
    }
}
