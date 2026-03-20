package com.realestate.document;

import com.realestate.integration.skribble.SkribbleClient;
import com.realestate.integration.skribble.SkribbleException;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class DocumentService {

    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);
    private static final String TEMPLATE_PATH = "templates/kaufvertrag_template.pdf";

    private final PropertyRepository propertyRepository;
    private final DocumentRepository documentRepository;
    private final SkribbleClient skribbleClient;
    private final Path outputDir;

    public DocumentService(
            PropertyRepository propertyRepository,
            DocumentRepository documentRepository,
            SkribbleClient skribbleClient,
            @Value("${document.output-dir:./documents}") String outputDirStr) {
        this.propertyRepository = propertyRepository;
        this.documentRepository = documentRepository;
        this.skribbleClient = skribbleClient;
        this.outputDir = Paths.get(outputDirStr);
    }

    /**
     * Main workflow:
     * 1. Load property from DB
     * 2. Fill PDF template (PDFBox)
     * 3. Save filled PDF locally
     * 4. Send to Skribble for e-signature
     * 5. Persist Document entity
     */
    public DocumentResponse sendDocument(DocumentRequest request) throws IOException {
        // 1. Load property
        Property property = propertyRepository.findById(request.propertyId())
                .orElseThrow(() -> new EntityNotFoundException("Immobilie nicht gefunden: " + request.propertyId()));

        // 2. Fill PDF template
        byte[] filledPdfBytes = fillTemplate(property, request.buyerName(), request.buyerEmail());

        // 3. Save to local filesystem
        Files.createDirectories(outputDir);
        String filename = "kaufabsichtserklaerung-" + UUID.randomUUID() + ".pdf";
        Path outputPath = outputDir.resolve(filename);
        Files.write(outputPath, filledPdfBytes);
        log.info("Filled PDF saved to: {}", outputPath.toAbsolutePath());

        // 4. Call Skribble
        String base64Pdf = Base64.getEncoder().encodeToString(filledPdfBytes);
        String title = "Kaufabsichtserklärung – " + property.getAddress();
        String skribbleId;
        try {
            skribbleId = skribbleClient.createSignatureRequest(title, base64Pdf, request.buyerEmail());
        } catch (SkribbleException e) {
            log.error("Skribble call failed: {}", e.getMessage(), e);
            throw e;
        }

        // 5. Persist
        Document document = new Document();
        document.setProperty(property);
        document.setBuyerName(request.buyerName());
        document.setBuyerEmail(request.buyerEmail());
        document.setLocalPdfPath(outputPath.toAbsolutePath().toString());
        document.setSkribbleDocumentId(skribbleId);
        document.setStatus(SignatureStatus.PENDING);
        document = documentRepository.save(document);

        log.info("Document id={} created, skribbleId={}", document.getId(), skribbleId);
        return DocumentResponse.from(document);
    }

    // ── helpers ───────────────────────────────────────────────────────────

    private byte[] fillTemplate(Property property, String buyerName, String buyerEmail) throws IOException {
        ClassPathResource templateResource = new ClassPathResource(TEMPLATE_PATH);

        try (PDDocument pdf = Loader.loadPDF(templateResource.getContentAsByteArray());
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDAcroForm acroForm = pdf.getDocumentCatalog().getAcroForm();
            if (acroForm == null) {
                throw new IllegalStateException("PDF template has no AcroForm fields");
            }

            // Property fields — names match PdfTemplateGenerator AcroForm field names
            setField(acroForm, "objektart",       property.getObjektart());
            setField(acroForm, "adresseobjekt",   property.getAdresseobjekt());
            setField(acroForm, "wohnflache",      property.getWohnflache() != null ? property.getWohnflache() + " m²" : "");
            setField(acroForm, "grundstuckgrosse",property.getGrundstueckgrosse() != null ? property.getGrundstueckgrosse() + " m²" : "");
            setField(acroForm, "anzahizimmer",    property.getAnzahizimmer() != null ? property.getAnzahizimmer().toString() : "");
            setField(acroForm, "anzahlbadezimmer",property.getAnzahlbadezimmer() != null ? property.getAnzahlbadezimmer().toString() : "");
            setField(acroForm, "baujahr",         property.getBaujahr() != null ? property.getBaujahr().toString() : "");
            setField(acroForm, "etage",           property.getEtage() != null ? property.getEtage().toString() : "");
            setField(acroForm, "etagenzahigesamt",property.getEtagenzahigesamt() != null ? property.getEtagenzahigesamt().toString() : "");
            setField(acroForm, "zustand",         property.getZustand());
            setField(acroForm, "heizung",         property.getHeizung());
            setField(acroForm, "eigentumers",     formatPrice(property.getEigentumers()));
            // Buyer fields
            setField(acroForm, "buyerName",       buyerName);
            setField(acroForm, "buyerEmail",      buyerEmail);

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

    private String formatPrice(BigDecimal price) {
        if (price == null) return "";
        NumberFormat fmt = NumberFormat.getCurrencyInstance(Locale.GERMANY);
        return fmt.format(price);
    }
}

