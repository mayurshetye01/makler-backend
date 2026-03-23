package com.realestate.v1.dto;

import lombok.Data;

import com.realestate.v1.enums.DocumentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Single DTO for Document (Kaufabsichtserklärung) — used for both request and response.
 * Server-only fields (id, propertyAddress, status, createdAt) are null on inbound requests.
 */
@Data
public class DocumentDto {

    // ── Server-assigned (null on request) ────────────────────────────────
    private Long id;
    private String propertyAddress;
    private DocumentStatus status;
    private Instant createdAt;

    // ── Required on request ───────────────────────────────────────────────
    private Long propertyId;
    private String buyerName;
    private String buyerEmail;

    // ── Buyer address ─────────────────────────────────────────────────────
    private String buyerStrasse;
    private String buyerHausnummer;
    private String buyerPlz;
    private String buyerOrt;

    // ── Pricing & reservation ─────────────────────────────────────────────
    private BigDecimal kaufpreis;
    private BigDecimal reservierungsgebuehr;
    private String gebuehrInWorten;
    private String zahlungsart;
    private LocalDate reservierungVon;
    private LocalDate reservierungBis;

    // ── Signatures (base64 PNG, inbound only) ─────────────────────────────
    private String maklerSignatureBase64;
    private String kaeuferSignatureBase64;
}
