package com.realestate.v1.service;

import com.realestate.v1.enums.SignatureStatus;
import com.realestate.v1.domain.Property;
import com.realestate.v1.repository.PropertyRepository;
import com.realestate.v1.domain.Document;
import com.realestate.v1.dto.DocumentDto;
import com.realestate.v1.mapper.DocumentMapper;
import com.realestate.v1.repository.DocumentRepository;
import com.realestate.v1.tools.EmailSender;
import com.realestate.v1.tools.PdfFormFiller;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);
    private static final String TEMPLATE_PATH = "templates/kaufabsichtserklaerung-template.pdf";

    private final PropertyRepository propertyRepository;
    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;
    private final PdfFormFiller pdfFormFiller;
    private final EmailSender emailSender;
    private final Path outputDir;

    public DocumentService(PropertyRepository propertyRepository,
                           DocumentRepository documentRepository,
                           DocumentMapper documentMapper,
                           PdfFormFiller pdfFormFiller,
                           EmailSender emailSender,
                           @Value("${document.output-dir:./documents}") String outputDirStr) {
        this.propertyRepository = propertyRepository;
        this.documentRepository = documentRepository;
        this.documentMapper     = documentMapper;
        this.pdfFormFiller      = pdfFormFiller;
        this.emailSender        = emailSender;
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
            String subject = "Kaufabsichtserklärung – " + property.getAdresseobjekt();
            String body    = "Sehr geehrte/r " + dto.getBuyerName() + ",\n\nanbei erhalten Sie die Kaufabsichtserklärung für das Objekt:\n"
                           + property.getAdresseobjekt()
                           + "\n\nBitte drucken Sie das Dokument aus, unterschreiben Sie es und senden Sie es an uns zurück."
                           + "\n\nMit freundlichen Grüßen\nTraum Immobilien Projekt\ninfo@traumimmobilien-projekt.de";
            emailSender.sendWithAttachment(dto.getBuyerEmail(), subject, body, filledPdf, filename);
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
        String buyerAddressLine = safe(dto.getBuyerStrasse())
                + (dto.getBuyerHausnummer() != null ? " " + dto.getBuyerHausnummer() : "");
        String buyerCityLine = safe(dto.getBuyerPlz())
                + (dto.getBuyerOrt() != null ? " " + dto.getBuyerOrt() : "");

        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("dhFormfield-6245261982", property.getAdresseobjekt());
        fields.put("dhFormfield-6245261969", formatPrice(dto.getKaufpreis()));
        fields.put("dhFormfield-6245263417", buyerAddressLine.trim());
        fields.put("dhFormfield-6245263559", buyerCityLine.trim());
        fields.put("dhFormfield-6245268506", dto.getBuyerName());
        fields.put("dhFormfield-6245263608", formatPrice(dto.getReservierungsgebuehr()));
        fields.put("dhFormfield-6245263919", safe(dto.getGebuehrInWorten()));
        fields.put("dhFormfield-6245270108", "Barzahlung".equalsIgnoreCase(dto.getZahlungsart()) ? "Off" : "on");
        fields.put("dhFormfield-6245270292", "Barzahlung".equalsIgnoreCase(dto.getZahlungsart()) ? "on"  : "Off");
        fields.put("dhFormfield-6245264732", dto.getReservierungVon() != null ? dto.getReservierungVon().toString() : "");
        fields.put("dhFormfield-6245264850", dto.getReservierungBis() != null ? dto.getReservierungBis().toString() : "");

        return pdfFormFiller.fill(TEMPLATE_PATH, fields);
    }

    private String safe(String s) { return s == null ? "" : s; }

    private String formatPrice(BigDecimal price) {
        if (price == null) return "";
        return NumberFormat.getCurrencyInstance(Locale.GERMANY).format(price)
                .replace('\u00A0', ' ').replace('\u202F', ' ');
    }
}
