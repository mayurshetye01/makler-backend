package com.realestate.vertrag;

import com.realestate.property.Property;
import com.realestate.property.PropertyRepository;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MaklerVertragService {

    private static final Logger log = LoggerFactory.getLogger(MaklerVertragService.class);
    private static final String TEMPLATE_PATH = "templates/maklervertrag_template.pdf";

    private final PropertyRepository propertyRepository;
    private final MaklerVertragRepository vertragRepository;
    private final JavaMailSender mailSender;
    private final Path outputDir;

    @Value("${mail.from:info@traumimmobilien-projekt.de}")
    private String mailFrom;

    public MaklerVertragService(
            PropertyRepository propertyRepository,
            MaklerVertragRepository vertragRepository,
            JavaMailSender mailSender,
            @Value("${document.output-dir:./documents}") String outputDirStr) {
        this.propertyRepository = propertyRepository;
        this.vertragRepository  = vertragRepository;
        this.mailSender         = mailSender;
        this.outputDir          = Paths.get(outputDirStr);
    }

    /**
     * Workflow:
     * 1. Load property from DB
     * 2. Fill the Maklervertrag PDF template
     * 3. Save filled PDF locally
     * 4. Send PDF as email attachment to the seller (Auftraggeber)
     * 5. Persist MaklerVertrag entity with status SENT
     */
    public MaklerVertragResponse sendVertrag(MaklerVertragRequest request) throws IOException {
        Property property = propertyRepository.findById(request.propertyId())
                .orElseThrow(() -> new EntityNotFoundException("Immobilie nicht gefunden: " + request.propertyId()));

        byte[] filledPdf = fillTemplate(request, property);

        Files.createDirectories(outputDir);
        String filename = "maklervertrag-" + UUID.randomUUID() + ".pdf";
        Path outputPath = outputDir.resolve(filename);
        Files.write(outputPath, filledPdf);
        log.info("Maklervertrag PDF saved: {}", outputPath.toAbsolutePath());

        MaklerVertrag vertrag = new MaklerVertrag();
        vertrag.setProperty(property);
        vertrag.setVor(request.vor());
        vertrag.setStrasse(request.strasse());
        vertrag.setPostleitzahl(request.postleitzahl());
        vertrag.setOrt(request.ort());
        vertrag.setLegitimationsdokument(request.legitimationsdokument());
        vertrag.setGeburtsdatum(request.geburtsdatum());
        vertrag.setStaatsangehorigkeit(request.staatsangehorigkeit());
        vertrag.setObjektart(request.objektart());
        vertrag.setGrandbuch(request.grandbuch());
        vertrag.setHausnummer(request.hausnummer());
        vertrag.setAngestrebter(request.angestrebter());
        vertrag.setVertragslaufzeit(request.vertragslaufzeit());
        vertrag.setZusatzliche(request.zusatzliche());
        vertrag.setAnmerkungen(request.anmerkungen());
        vertrag.setOrtdatum(request.ortdatum());
        vertrag.setEmail(request.email());
        vertrag.setBestelltam(request.bestelltam());
        vertrag.setNamedesverbrauchers(request.namedesverbrauchers());
        vertrag.setAnschriftdesverbrauchers(request.anschriftdesverbrauchers());
        vertrag.setEintragung(request.eintragung());
        vertrag.setBerufshaftpflichtversicherung(request.berufshaftpflichtversicherung());
        vertrag.setLocalPdfPath(outputPath.toAbsolutePath().toString());

        try {
            sendEmail(request.email(), request.vor(), property.getAdresseobjekt(), filledPdf, filename);
            vertrag.setStatus(VertragStatus.SENT);
            log.info("Maklervertrag email sent to {}", request.email());
        } catch (Exception e) {
            log.error("Email sending failed for Maklervertrag: {}", e.getMessage(), e);
            vertrag.setStatus(VertragStatus.DRAFT);
        }

        vertrag = vertragRepository.save(vertrag);
        log.info("MaklerVertrag id={} persisted with status={}", vertrag.getId(), vertrag.getStatus());
        return MaklerVertragResponse.from(vertrag);
    }

    @Transactional(readOnly = true)
    public List<MaklerVertragResponse> getAll() {
        return vertragRepository.findAll().stream().map(MaklerVertragResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MaklerVertragResponse> getByProperty(Long propertyId) {
        return vertragRepository.findByPropertyId(propertyId).stream()
                .map(MaklerVertragResponse::from).toList();
    }

    // ── PDF filling ───────────────────────────────────────────────────────

    private byte[] fillTemplate(MaklerVertragRequest req, Property property) throws IOException {
        ClassPathResource templateResource = new ClassPathResource(TEMPLATE_PATH);

        try (PDDocument pdf = Loader.loadPDF(templateResource.getContentAsByteArray());
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDAcroForm acroForm = pdf.getDocumentCatalog().getAcroForm();
            if (acroForm == null) {
                throw new IllegalStateException("Maklervertrag PDF template has no AcroForm fields");
            }

            setField(acroForm, "vor",                           req.vor());
            setField(acroForm, "strasse",                       req.strasse());
            setField(acroForm, "postleitzahl",                  req.postleitzahl());
            setField(acroForm, "ort",                           req.ort());
            setField(acroForm, "legitimationsdokument",         req.legitimationsdokument());
            setField(acroForm, "geburtsdatum",                  req.geburtsdatum());
            setField(acroForm, "staatsangehorigkeit",           req.staatsangehorigkeit());
            setField(acroForm, "objektart",                     req.objektart() != null ? req.objektart() : property.getObjektart());
            setField(acroForm, "grandbuch",                     req.grandbuch());
            setField(acroForm, "hausnummer",                    req.hausnummer() != null ? req.hausnummer() : property.getAdresseobjekt());
            setField(acroForm, "angestrebter",                  req.angestrebter() != null ? req.angestrebter()
                    : (property.getPreisvorstellung() != null ? property.getPreisvorstellung().toPlainString() : ""));
            setField(acroForm, "vertragslaufzeit",              req.vertragslaufzeit());
            setField(acroForm, "zusatzliche",                   req.zusatzliche());
            setField(acroForm, "ortdatum",                      req.ortdatum());
            setField(acroForm, "email",                         req.email());
            setField(acroForm, "anmerkungen",                   req.anmerkungen());
            setField(acroForm, "bestelltam",                    req.bestelltam());
            setField(acroForm, "namedesverbrauchers",           req.namedesverbrauchers());
            setField(acroForm, "anschriftdesverbrauchers",      req.anschriftdesverbrauchers());
            setField(acroForm, "eintragung",                    req.eintragung());
            setField(acroForm, "berufshaftpflichtversicherung", req.berufshaftpflichtversicherung());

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
            log.debug("AcroForm field '{}' not found in template — skipping", fieldName);
        }
    }

    // ── Email ─────────────────────────────────────────────────────────────

    private void sendEmail(String toEmail, String sellerName, String propertyAddress,
                           byte[] pdfBytes, String filename) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(mailFrom);
        helper.setTo(toEmail);
        helper.setSubject("Maklervertrag – " + propertyAddress);
        helper.setText(
            "Sehr geehrte/r " + sellerName + ",\n\n" +
            "anbei erhalten Sie den Maklervertrag für das Objekt:\n" +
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
}
