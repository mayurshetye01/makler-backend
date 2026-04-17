package com.realestate.v1.dto;

import com.realestate.v1.enums.DocumentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * DTO for Kaufabsichtserklärung document.
 * Used for both request and response.
 * Server-only fields (id, status, createdAt) are null on inbound requests.
 */
@Data
public class KaufabsichtserklaerungDto {

    // ── Server-assigned (null on request) ────────────────────────────────
    private Long id;
    private DocumentStatus status;
    private Instant createdAt;

    // ── Immobilie address ──────────────────────────────────────────────────
    private String immobilieStrasse;
    private String immobilieHausnummer;
    private String immobiliePlz;
    private String immobilieOrt;

    // ── Buyer contact ──────────────────────────────────────────────────────
    private String buyerName;
    private String buyerEmail;

    // ── Buyer address ──────────────────────────────────────────────────────
    private String buyerStrasse;
    private String buyerHausnummer;
    private String buyerPlz;
    private String buyerOrt;

    // ── Pricing & reservation ──────────────────────────────────────────────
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
