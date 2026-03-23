package com.realestate.v1.tools;

import com.realestate.v1.domain.Property;
import com.realestate.v1.dto.DocumentDto;
import com.realestate.v1.dto.MaklerVertragDto;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Knows how to fill each specific PDF template used in the application.
 * Delegates the low-level AcroForm field-setting to {@link PdfFormFiller}.
 *
 * Add one method per template as new document types are introduced.
 */
@Component
public class PdfTemplateService {

    private static final String KAUFABSICHTSERKLAERUNG_TEMPLATE = "templates/kaufabsichtserklaerung-template.pdf";
    private static final String MAKLERVERTRAG_TEMPLATE           = "templates/maklervertrag-template.pdf";
    private static final DateTimeFormatter dtf = DateTimeFormatter
            .ofPattern("dd. MMMM yyyy, HH:mm 'Uhr'")
            .withLocale(Locale.GERMAN)
            .withZone(ZoneId.of("Europe/Berlin"));

    private final PdfFormFiller pdfFormFiller;

    public PdfTemplateService(PdfFormFiller pdfFormFiller) {
        this.pdfFormFiller = pdfFormFiller;
    }

    /**
     * Fills the Kaufabsichtserklärung und Reservierungsgebühr PDF template.
     *
     * @param property the property the document relates to
     * @param dto      the document data containing buyer details and reservation info
     * @return filled and flattened PDF bytes
     * @throws IOException if the template cannot be read or written
     */
    public byte[] fillKaufabsichtserklaerungTemplate(Property property, DocumentDto dto) throws IOException {
        String buyerAddressLine = safe(dto.getBuyerStrasse())
                + (dto.getBuyerHausnummer() != null ? " " + dto.getBuyerHausnummer() : "");

        String immobilieAdresse = safe(property.getStrasse())
                + (property.getHausnummer() != null ? " " + property.getHausnummer() : "");

        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("immobilie-adresse",  immobilieAdresse.trim());
        fields.put("immobilie-plz",      safe(property.getPlz()));
        fields.put("immobilie-ort",      safe(property.getOrt()));
        fields.put("immobilie-kaufpreis", formatPrice(dto.getKaufpreis()));

        fields.put("kaufinteressent-name", dto.getBuyerName());
        fields.put("kaufinteressent-adresse", buyerAddressLine);
        fields.put("kaufinteressent-plz", dto.getBuyerPlz());
        fields.put("kaufinteressent-ort", dto.getBuyerOrt());

        fields.put("reservierungsgebuehr", formatPrice(dto.getReservierungsgebuehr()));
        fields.put("gebuehr-in-worten", safe(dto.getGebuehrInWorten()));
        fields.put("checkbox-uberweisung", "Barzahlung".equalsIgnoreCase(dto.getZahlungsart()) ? "Off"     : "On");
        fields.put("checkbox-barzahlung",  "Barzahlung".equalsIgnoreCase(dto.getZahlungsart()) ? "On" : "Off");
        fields.put("von-datum", dto.getReservierungVon() != null ? dto.getReservierungVon().toString() : "");
        fields.put("bis-datum", dto.getReservierungBis() != null ? dto.getReservierungBis().toString() : "");

        fields.put("unterschrift-makler-datum", dtf.format(Instant.now()));

        Map<String, byte[]> signatures = new LinkedHashMap<>();
        if (dto.getMaklerSignatureBase64() != null) {
            signatures.put("unterschrift-makler", decodeBase64(dto.getMaklerSignatureBase64()));
        }
        if (dto.getKaeuferSignatureBase64() != null) {
            signatures.put("unterschrift-kaufinteressent", decodeBase64(dto.getKaeuferSignatureBase64()));
        }

        return pdfFormFiller.fill(KAUFABSICHTSERKLAERUNG_TEMPLATE, fields, signatures);
    }

    /**
     * Fills the Maklervertrag PDF template.
     *
     * @param property the property the contract relates to
     * @param dto      the contract data containing seller details and contract terms
     * @return filled and flattened PDF bytes
     * @throws IOException if the template cannot be read or written
     */
    public byte[] fillMaklervertragTemplate(Property property, MaklerVertragDto dto) throws IOException {
        String anschrift = safe(dto.getVerkaeuferStrasse())
                + (dto.getVerkaeuferHausnummer() != null && !dto.getVerkaeuferHausnummer().isBlank()
                   ? " " + dto.getVerkaeuferHausnummer() : "");
        String plzOrt = safe(dto.getVerkaeuferPlz())
                + (dto.getVerkaeuferOrt() != null && !dto.getVerkaeuferOrt().isBlank()
                   ? " " + dto.getVerkaeuferOrt() : "");

        String objektAdresse = dto.getObjektAdresse() != null ? dto.getObjektAdresse()
                : (property != null ? property.getAdresseobjekt() : "");
        String objektArt     = dto.getObjektArt()     != null ? dto.getObjektArt()
                : (property != null ? safe(property.getObjektart()) : "");
        String verkaufspreis = dto.getObjektVerkaufspreis() != null ? dto.getObjektVerkaufspreis()
                : (property != null && property.getPreisvorstellung() != null
                   ? property.getPreisvorstellung().toPlainString() : "");

        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("verkaeufer-name-firma",      safe(dto.getVerkaeuferNameFirma()));
        fields.put("verkaeufer-geburtsdatum",    safe(dto.getVerkaeuferGeburtsdatum()));
        fields.put("verkaeufer-anschrift",       anschrift.trim());
        fields.put("verkaeufer-plz-ort",         plzOrt.trim());
        fields.put("verkaeufer-telefon",         safe(dto.getVerkaeuferTelefon()));
        fields.put("verkaeufer-email",           safe(dto.getVerkaeuferEmail()));
        fields.put("legitdok-personalausweis",   boolToCheckbox(dto.getLegitdokPersonalausweis()));
        fields.put("legitdok-reisepass",         boolToCheckbox(dto.getLegitdokReisepass()));
        fields.put("verkaeufer-ausweisnummer",   safe(dto.getVerkaeuferAusweisnummer()));
        fields.put("objekt-art",                 objektArt);
        fields.put("objekt-adresse",             objektAdresse);
        fields.put("objekt-grundbuch-flurstuck", safe(dto.getObjektGrundbuchFlurstuck()));
        fields.put("objekt-verkaufspreis",       verkaufspreis);
        fields.put("vertragsart-alleinauftrag",  boolToCheckbox(dto.getVertragsartAlleinauftrag()));
        fields.put("vertrag-beginn",             safe(dto.getVertragBeginn()));
        fields.put("vertrag-ende",               safe(dto.getVertragEnde()));
        fields.put("widerruf-bestaetigung",      boolToCheckbox(dto.getWiderrufBestaetigung()));
        fields.put("widerruf-sofortbeginn",      boolToCheckbox(dto.getWiderrufSofortbeginn()));
        fields.put("sonstige-vereinbarungen",    safe(dto.getSonstigeVereinbarungen()));
        fields.put("ort-datum",                  safe(dto.getOrtDatum()));

        Map<String, byte[]> signatures = new LinkedHashMap<>();
        if (dto.getMaklerSignatureBase64() != null) {
            signatures.put("unterschrift-makler", decodeBase64(dto.getMaklerSignatureBase64()));
        }
        if (dto.getVerkaeuferSignatureBase64() != null) {
            signatures.put("unterschrift-verkaeufer", decodeBase64(dto.getVerkaeuferSignatureBase64()));
        }

        return pdfFormFiller.fill(MAKLERVERTRAG_TEMPLATE, fields, signatures);
    }

    // ── Shared helpers ────────────────────────────────────────────────────────

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private String boolToCheckbox(Boolean value) {
        return Boolean.TRUE.equals(value) ? "Yes" : "Off";
    }

    private String formatPrice(BigDecimal price) {
        if (price == null) return "";
        return NumberFormat.getCurrencyInstance(Locale.GERMANY).format(price)
                .replace('\u00A0', ' ').replace('\u202F', ' ');
    }

    private byte[] decodeBase64(String base64) {
        // Strip the data URI prefix if present (e.g. "data:image/png;base64,...")
        String data = base64.contains(",") ? base64.split(",", 2)[1] : base64;
        return Base64.getDecoder().decode(data);
    }
}

