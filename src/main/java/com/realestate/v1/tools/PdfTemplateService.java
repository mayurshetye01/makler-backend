package com.realestate.v1.tools;

import com.realestate.v1.domain.Property;
import com.realestate.v1.dto.DocumentDto;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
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

        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("immobilie_adresse", property.getAdresseobjekt());
        //fields.put("immobilie_plz", property.getPlz());
        //fields.put("immobilie_ort", property.getOrt());
        fields.put("immobilie_kaufpreis", formatPrice(dto.getKaufpreis()));

        fields.put("kaufinteressent_name", dto.getBuyerName());
        fields.put("kaufinteressent_adresse", buyerAddressLine);
        fields.put("kaufinteressent_plz", dto.getBuyerPlz());
        fields.put("kaufinteressent_ort", dto.getBuyerOrt());

        fields.put("reservierungsgebuehr", formatPrice(dto.getReservierungsgebuehr()));
        fields.put("gebuehr_in_worten", safe(dto.getGebuehrInWorten()));
        fields.put("checkbox_uberweisung", "Barzahlung".equalsIgnoreCase(dto.getZahlungsart()) ? "Off"     : "Yes_syos");
        fields.put("checkbox_barzahlung",  "Barzahlung".equalsIgnoreCase(dto.getZahlungsart()) ? "Yes_syos" : "Off");
        fields.put("von_datum", dto.getReservierungVon() != null ? dto.getReservierungVon().toString() : "");
        fields.put("bis_datum", dto.getReservierungBis() != null ? dto.getReservierungBis().toString() : "");

        return pdfFormFiller.fill(KAUFABSICHTSERKLAERUNG_TEMPLATE, fields);
    }

    // ── Shared helpers ────────────────────────────────────────────────────────

    private String safe(String s) {
        return s == null ? "" : s;
    }

    private String formatPrice(BigDecimal price) {
        if (price == null) return "";
        return NumberFormat.getCurrencyInstance(Locale.GERMANY).format(price)
                .replace('\u00A0', ' ').replace('\u202F', ' ');
    }
}

