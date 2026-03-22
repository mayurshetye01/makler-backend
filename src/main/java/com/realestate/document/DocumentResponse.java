package com.realestate.document;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record DocumentResponse(
        Long id,
        Long propertyId,
        String propertyAddress,
        String buyerName,
        String buyerEmail,
        String buyerStrasse,
        String buyerHausnummer,
        String buyerPlz,
        String buyerOrt,
        BigDecimal kaufpreis,
        BigDecimal reservierungsgebuehr,
        String gebuehrInWorten,
        String zahlungsart,
        LocalDate reservierungVon,
        LocalDate reservierungBis,
        SignatureStatus status,
        Instant createdAt
) {
    public static DocumentResponse from(Document d) {
        return new DocumentResponse(
                d.getId(),
                d.getProperty().getId(),
                d.getProperty().getAdresseobjekt(),   // fix: was getAddress()
                d.getBuyerName(),
                d.getBuyerEmail(),
                d.getBuyerStrasse(),
                d.getBuyerHausnummer(),
                d.getBuyerPlz(),
                d.getBuyerOrt(),
                d.getKaufpreis(),
                d.getReservierungsgebuehr(),
                d.getGebuehrInWorten(),
                d.getZahlungsart(),
                d.getReservierungVon(),
                d.getReservierungBis(),
                d.getStatus(),
                d.getCreatedAt()
        );
    }
}
