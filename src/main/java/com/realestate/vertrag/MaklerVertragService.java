package com.realestate.vertrag;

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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class MaklerVertragService {

    private static final Logger log = LoggerFactory.getLogger(MaklerVertragService.class);
    private static final String TEMPLATE_PATH = "templates/maklervertrag_template.pdf";

    private final PropertyRepository propertyRepository;
    private final MaklerVertragRepository vertragRepository;
    private final SkribbleClient skribbleClient;
    private final Path outputDir;

    public MaklerVertragService(
            PropertyRepository propertyRepository,
            MaklerVertragRepository vertragRepository,
            SkribbleClient skribbleClient,
            @Value("${document.output-dir:./documents}") String outputDirStr) {
        this.propertyRepository = propertyRepository;
        this.vertragRepository = vertragRepository;
        this.skribbleClient = skribbleClient;
        this.outputDir = Paths.get(outputDirStr);
    }

    /**
     * Creates a Maklervertrag: fills the PDF template, saves it locally,
     * sends it to the seller via Skribble for e-signature, persists the record.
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

        String base64Pdf = Base64.getEncoder().encodeToString(filledPdf);
        String title = "Maklervertrag – " + property.getAdresseobjekt();
        String skribbleId;
        try {
            skribbleId = skribbleClient.createSignatureRequest(title, base64Pdf, request.email());
        } catch (SkribbleException e) {
            log.error("Skribble call failed for Maklervertrag: {}", e.getMessage(), e);
            throw e;
        }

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
        vertrag.setSkribbleDocumentId(skribbleId);
        vertrag.setLocalPdfPath(outputPath.toAbsolutePath().toString());
        vertrag.setStatus(VertragStatus.SENT_FOR_SIGNATURE);
        vertrag = vertragRepository.save(vertrag);

        log.info("MaklerVertrag id={} created, skribbleId={}", vertrag.getId(), skribbleId);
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

            setField(acroForm, "vor",                          req.vor());
            setField(acroForm, "strasse",                      req.strasse());
            setField(acroForm, "postleitzahl",                 req.postleitzahl());
            setField(acroForm, "legitimationsdokument",        req.legitimationsdokument());
            setField(acroForm, "geburtsdatum",                 req.geburtsdatum());
            setField(acroForm, "ort",                          req.ort());
            setField(acroForm, "staatsangehorigkeit",          req.staatsangehorigkeit());
            setField(acroForm, "objektart",                    req.objektart() != null ? req.objektart() : property.getObjektart());
            setField(acroForm, "grandbuch",                    req.grandbuch());
            setField(acroForm, "angestrebter",                 req.angestrebter() != null ? req.angestrebter()
                    : (property.getEigentumers() != null ? property.getEigentumers().toPlainString() : ""));
            setField(acroForm, "vertragslaufzeit",             req.vertragslaufzeit());
            setField(acroForm, "hausnummer",                   req.hausnummer() != null ? req.hausnummer() : property.getAdresseobjekt());
            setField(acroForm, "zusatzliche",                  req.zusatzliche());
            setField(acroForm, "ortdatum",                     req.ortdatum());
            setField(acroForm, "email",                        req.email());
            setField(acroForm, "anmerkungen",                  req.anmerkungen());
            setField(acroForm, "bestelltam",                   req.bestelltam());
            setField(acroForm, "namedesverbrauchers",          req.namedesverbrauchers());
            setField(acroForm, "anschriftdesverbrauchers",     req.anschriftdesverbrauchers());
            setField(acroForm, "eintragung",                   req.eintragung());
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
}

