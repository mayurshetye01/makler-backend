package com.realestate.v1.tools;

import com.realestate.v1.domain.Property;
import com.realestate.v1.dto.KaufabsichtserklaerungDto;
import com.realestate.v1.dto.MaklerVertragDto;
import com.realestate.v1.dto.UbergabeprotokollDto;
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
    private static final String UBERGABEPROTOKOLL_TEMPLATE       = "templates/ubergabeprotokoll-template.pdf";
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
    public byte[] fillKaufabsichtserklaerungTemplate(Property property, KaufabsichtserklaerungDto dto) throws IOException {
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
        fields.put("name-firma",                        safe(dto.getVerkaeuferNameFirma()));
        fields.put("geburtsdatum",                      safe(dto.getVerkaeuferGeburtsdatum()));
        fields.put("anschrift",                         anschrift.trim());
        fields.put("plz-ort",                           plzOrt.trim());
        fields.put("telefon",                           safe(dto.getVerkaeuferTelefon()));
        fields.put("e-mail",                            safe(dto.getVerkaeuferEmail()));
        fields.put("legitimation-personalausweis",      boolToCheckbox(dto.getLegitdokPersonalausweis()));
        fields.put("legitimation-reisepass",            boolToCheckbox(dto.getLegitdokReisepass()));
        fields.put("ausweisnummer",                     safe(dto.getVerkaeuferAusweisnummer()));
        fields.put("objektart",                         objektArt);
        fields.put("adresse",                           objektAdresse);
        fields.put("grundbuch-flurstuck",               safe(dto.getObjektGrundbuchFlurstuck()));
        fields.put("angestrebter-verkaufspreis",        verkaufspreis);
        fields.put("makler-alleinauftrag",              boolToCheckbox(dto.getVertragsartAlleinauftrag()));
        fields.put("vertragsbeginn",                    safe(dto.getVertragBeginn()));
        fields.put("vertragsende",                      safe(dto.getVertragEnde()));
        fields.put("provision-prozent",                 safe(dto.getProvisionProzent()));
        fields.put("widerrufsbelehrung-bestatigung",    boolToCheckbox(dto.getWiderrufBestaetigung()));
        fields.put("tatigkeit-sofort-beginnt",          boolToCheckbox(dto.getWiderrufSofortbeginn()));
        String[] sonstigeLines = splitLines(safe(dto.getSonstigeVereinbarungen()), 3);
        fields.put("sonstige-vereinbarungen-1",         sonstigeLines[0]);
        fields.put("sonstige-vereinbarungen-2",         sonstigeLines[1]);
        fields.put("sonstige-vereinbarungen-3",         sonstigeLines[2]);
        fields.put("ort-datum",                         safe(dto.getOrtDatum()));

        Map<String, byte[]> signatures = new LinkedHashMap<>();
        if (dto.getMaklerSignatureBase64() != null) {
            signatures.put("unterschrift-traum-immobilien-projekt", decodeBase64(dto.getMaklerSignatureBase64()));
        }
        if (dto.getVerkaeuferSignatureBase64() != null) {
            signatures.put("unterschrift-auftraggeber", decodeBase64(dto.getVerkaeuferSignatureBase64()));
        }

        return pdfFormFiller.fill(MAKLERVERTRAG_TEMPLATE, fields, signatures);
    }

    /**
     * Fills the Übergabeprotokoll PDF template.
     *
     * @param property the property the handover relates to
     * @param dto      the handover protocol data containing all handover details
     * @return filled and flattened PDF bytes
     * @throws IOException if the template cannot be read or written
     */
    public byte[] fillUbergabeprotokollTemplate(Property property, UbergabeprotokollDto dto) throws IOException {
        Map<String, String> fields = new LinkedHashMap<>();

        // ── Basic Information ──────────────────────────────────────────────
        fields.put("immobilien-adresse",    safe(dto.getImmobilienAdresse()));
        fields.put("datum-ortstermin",      safe(dto.getDatumOrtstermin()));

        // ── Participants ───────────────────────────────────────────────────
        fields.put("uebergeber-name",       safe(dto.getUebergeberName()));
        fields.put("verkaeufer-name",       safe(dto.getVerkaeuferName()));
        fields.put("kaeufer-name",          safe(dto.getKaeuferName()));
        fields.put("vertreter-name",        safe(dto.getVertreterName()));
        fields.put("zeugen",                safe(dto.getZeugen()));

        // ── Condition & Issues ─────────────────────────────────────────────
        fields.put("beanstandung-text",     safe(dto.getBeanstandungText()));

        // ── Keys ───────────────────────────────────────────────────────────
        fields.put("schlussel-verbleibt-bei", safe(dto.getSchlusselVerbleibtBei()));
        fields.put("schlussel-keine-weiteren", boolToCheckbox(dto.getSchlusselKeineWeiteren()));
        fields.put("schlussel-kaufpreis-bezahlt", boolToCheckbox(dto.getSchlusselKaufpreisBezahlt()));
        fields.put("schlussel-kaufpreis-nicht-bezahlt", boolToCheckbox(dto.getSchlusselKaufpreisNichtBezahlt()));
        fields.put("schlussel-verbleib-vereinbart", boolToCheckbox(dto.getSchlusselVerbleibVereinbart()));

        // ── Condition Checkboxes ───────────────────────────────────────────
        fields.put("zustand-vertraglich-ok",  boolToCheckbox(dto.getZustandVertraglichOk()));
        fields.put("zustand-beanstandung",    boolToCheckbox(dto.getZustandBeanstandung()));

        // ── Ownership ──────────────────────────────────────────────────────
        fields.put("im-namen-des-eigentuemers", boolToCheckbox(dto.getImNamenDesEigentuemers()));
        fields.put("an-den-kaeufer",            boolToCheckbox(dto.getAnDenKaeufer()));
        fields.put("in-vertretung",             boolToCheckbox(dto.getInVertretung()));

        // ── Financial ──────────────────────────────────────────────────────
        fields.put("vorausvergutete-kosten-betrag", formatPrice(dto.getVorausverguteteKostenBetrag()));
        fields.put("iban-verkaeufer",               safe(dto.getIbanVerkaeufer()));

        // ── Utility Meters ─────────────────────────────────────────────────
        fields.put("gas-zahlernummer",      safe(dto.getGasZahlernummer()));
        fields.put("gas-zahlerstand",       safe(dto.getGasZahlerstand()));

        fields.put("wasser-zahlernummer",   safe(dto.getWasserZahlernummer()));
        fields.put("wasser-zahlerstand",    safe(dto.getWasserZahlerstand()));

        fields.put("strom-zahlernummer",    safe(dto.getStromZahlernummer()));
        fields.put("strom-zahlerstand",     safe(dto.getStromZahlerstand()));

        fields.put("vierter-zahler-zahlernummer", safe(dto.getVierterZahlerZahlernummer()));
        fields.put("vierter-zahler-zahlerstand",  safe(dto.getVierterZahlerZahlerstand()));

        // ── Signature ──────────────────────────────────────────────────────
        // Populate current date if not provided
        String datumUnterschrift = dto.getDatumUnterschrift();
        if (datumUnterschrift == null || datumUnterschrift.trim().isEmpty()) {
            datumUnterschrift = dtf.format(Instant.now());
        }
        fields.put("datum-unterschrift", safe(datumUnterschrift));

        Map<String, byte[]> signatures = new LinkedHashMap<>();
        if (dto.getUebergeberSignatureBase64() != null) {
            signatures.put("unterschrift-uebergeber", decodeBase64(dto.getUebergeberSignatureBase64()));
        }
        if (dto.getUebernehmERSignatureBase64() != null) {
            signatures.put("unterschrift-uebernehmer", decodeBase64(dto.getUebernehmERSignatureBase64()));
        }

        return pdfFormFiller.fill(UBERGABEPROTOKOLL_TEMPLATE, fields, signatures);
    }

    // ── Shared helpers ────────────────────────────────────────────────────────

    private String safe(String s) {
        return s == null ? "" : s;
    }

    /**
     * Splits a multi-line string into exactly {@code count} buckets by newline.
     * Lines beyond the last bucket are appended to the last bucket.
     * Returns an array of length {@code count}; empty string for missing lines.
     */
    private String[] splitLines(String text, int count) {
        String[] result = new String[count];
        java.util.Arrays.fill(result, "");
        if (text == null || text.isBlank()) return result;
        String[] lines = text.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            if (i < count - 1) {
                result[i] = lines[i].trim();
            } else {
                // append remaining lines (with newline) into last bucket
                result[count - 1] = (result[count - 1].isEmpty() ? "" : result[count - 1] + "\n")
                        + lines[i].trim();
            }
        }
        return result;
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

