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

    private static final String KAUFABSICHTSERKLAERUNG_TEMPLATE =
            "templates/kaufabsichtserklaerung-template.pdf";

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

