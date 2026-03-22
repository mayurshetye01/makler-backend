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
) {}
