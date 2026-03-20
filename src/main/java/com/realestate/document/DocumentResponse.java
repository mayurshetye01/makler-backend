package com.realestate.document;

import java.time.Instant;

public record DocumentResponse(
        Long id,
        Long propertyId,
        String propertyAddress,
        String buyerName,
        String buyerEmail,
        String skribbleDocumentId,
        SignatureStatus status,
        Instant createdAt
) {
    public static DocumentResponse from(Document d) {
        return new DocumentResponse(
                d.getId(),
                d.getProperty().getId(),
                d.getProperty().getAddress(),
                d.getBuyerName(),
                d.getBuyerEmail(),
                d.getSkribbleDocumentId(),
                d.getStatus(),
                d.getCreatedAt()
        );
    }
}

