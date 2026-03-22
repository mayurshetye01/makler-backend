package com.realestate.v1.service;

import com.realestate.v1.domain.Property;
import com.realestate.v1.domain.MaklerVertrag;
import com.realestate.v1.dto.MaklerVertragDto;
import com.realestate.v1.mapper.MaklerVertragMapper;
import com.realestate.v1.repository.PropertyRepository;
import com.realestate.v1.repository.MaklerVertragRepository;
import com.realestate.v1.enums.VertragStatus;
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
    private final MaklerVertragMapper vertragMapper;
    private final JavaMailSender mailSender;
    private final Path outputDir;

    @Value("${mail.from:info@traumimmobilien-projekt.de}")
    private String mailFrom;

    public MaklerVertragService(PropertyRepository propertyRepository,
                                MaklerVertragRepository vertragRepository,
                                MaklerVertragMapper vertragMapper,
                                JavaMailSender mailSender,
                                @Value("${document.output-dir:./documents}") String outputDirStr) {
        this.propertyRepository = propertyRepository;
        this.vertragRepository  = vertragRepository;
        this.vertragMapper      = vertragMapper;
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
    public MaklerVertragDto sendVertrag(MaklerVertragDto dto) throws IOException {
        Property property = propertyRepository.findById(dto.getPropertyId())
                .orElseThrow(() -> new EntityNotFoundException("Immobilie nicht gefunden: " + dto.getPropertyId()));

        byte[] filledPdf = fillTemplate(dto, property);

        Files.createDirectories(outputDir);
        String filename = "maklervertrag-" + UUID.randomUUID() + ".pdf";
        Path outputPath = outputDir.resolve(filename);
        Files.write(outputPath, filledPdf);
        log.info("Maklervertrag PDF saved: {}", outputPath.toAbsolutePath());

        MaklerVertrag vertrag = vertragMapper.toEntity(dto);
        vertrag.setProperty(property);
        vertrag.setLocalPdfPath(outputPath.toAbsolutePath().toString());

        try {
            sendEmail(dto.getEmail(), dto.getVor(), property.getAdresseobjekt(), filledPdf, filename);
            vertrag.setStatus(VertragStatus.SENT);
            log.info("Maklervertrag email sent to {}", dto.getEmail());
        } catch (Exception e) {
            log.error("Email sending failed: {}", e.getMessage(), e);
            vertrag.setStatus(VertragStatus.DRAFT);
        }

        vertrag = vertragRepository.save(vertrag);
        log.info("MaklerVertrag id={} persisted with status={}", vertrag.getId(), vertrag.getStatus());
        return vertragMapper.toDto(vertrag);
    }

    @Transactional(readOnly = true)
    public List<MaklerVertragDto> getAll() {
        return vertragRepository.findAll().stream().map(vertragMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<MaklerVertragDto> getByProperty(Long propertyId) {
        return vertragRepository.findByPropertyId(propertyId).stream()
                .map(vertragMapper::toDto).toList();
    }

    // ── PDF filling ───────────────────────────────────────────────────────

    private byte[] fillTemplate(MaklerVertragDto dto, Property property) throws IOException {
        try (PDDocument pdf = Loader.loadPDF(new ClassPathResource(TEMPLATE_PATH).getContentAsByteArray());
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDAcroForm acroForm = pdf.getDocumentCatalog().getAcroForm();
            if (acroForm == null) throw new IllegalStateException("No AcroForm in template");

            setField(acroForm, "vor",                           dto.getVor());
            setField(acroForm, "strasse",                       dto.getStrasse());
            setField(acroForm, "postleitzahl",                  dto.getPostleitzahl());
            setField(acroForm, "ort",                           dto.getOrt());
            setField(acroForm, "legitimationsdokument",         dto.getLegitimationsdokument());
            setField(acroForm, "geburtsdatum",                  dto.getGeburtsdatum());
            setField(acroForm, "staatsangehorigkeit",           dto.getStaatsangehorigkeit());
            setField(acroForm, "objektart",                     dto.getObjektart() != null ? dto.getObjektart() : property.getObjektart());
            setField(acroForm, "grandbuch",                     dto.getGrandbuch());
            setField(acroForm, "hausnummer",                    dto.getHausnummer() != null ? dto.getHausnummer() : property.getAdresseobjekt());
            setField(acroForm, "angestrebter",                  dto.getAngestrebter() != null ? dto.getAngestrebter()
                    : (property.getPreisvorstellung() != null ? property.getPreisvorstellung().toPlainString() : ""));
            setField(acroForm, "vertragslaufzeit",              dto.getVertragslaufzeit());
            setField(acroForm, "zusatzliche",                   dto.getZusatzliche());
            setField(acroForm, "ortdatum",                      dto.getOrtdatum());
            setField(acroForm, "email",                         dto.getEmail());
            setField(acroForm, "anmerkungen",                   dto.getAnmerkungen());
            setField(acroForm, "bestelltam",                    dto.getBestelltam());
            setField(acroForm, "namedesverbrauchers",           dto.getNamedesverbrauchers());
            setField(acroForm, "anschriftdesverbrauchers",      dto.getAnschriftdesverbrauchers());
            setField(acroForm, "eintragung",                    dto.getEintragung());
            setField(acroForm, "berufshaftpflichtversicherung", dto.getBerufshaftpflichtversicherung());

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

    // ── Email ─────────────────────────────────────────────────────────────

    private void sendEmail(String to, String name, String address, byte[] pdf, String filename) throws Exception {
        MimeMessage msg = mailSender.createMimeMessage();
        MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
        h.setFrom(mailFrom);
        h.setTo(to);
        h.setSubject("Maklervertrag – " + address);
        h.setText("Sehr geehrte/r " + name + ",\n\nanbei erhalten Sie den Maklervertrag für das Objekt:\n" + address +
                  "\n\nBitte drucken Sie das Dokument aus, unterschreiben Sie es und senden Sie es an uns zurück." +
                  "\n\nMit freundlichen Grüßen\nTraum Immobilien Projekt\ninfo@traumimmobilien-projekt.de");
        h.addAttachment(filename, () -> new java.io.ByteArrayInputStream(pdf));
        mailSender.send(msg);
    }
}
