package com.realestate.v1.dto;

import com.realestate.v1.enums.DocumentStatus;
import lombok.Data;

import java.time.Instant;

/**
 * DTO for Maklervertrag document.
 * Used for both request and response.
 * Server-only fields (id, propertyAddress, status, createdAt) are null on inbound requests.
 */
@Data
public class MaklerVertragDto {

    // ── Server-assigned (null on request) ────────────────────────────────
    private Long id;
    private String propertyAddress;
    private DocumentStatus status;
    private Instant createdAt;

    // ── Required on request ───────────────────────────────────────────────
    private Long propertyId;
    private String verkaeuferEmail;

    // ── Verkäufer (Auftraggeber) ──────────────────────────────────────────
    private String verkaeuferNameFirma;
    private String verkaeuferGeburtsdatum;
    private String verkaeuferStrasse;
    private String verkaeuferHausnummer;
    private String verkaeuferPlz;
    private String verkaeuferOrt;
    private String verkaeuferTelefon;

    // ── Legitimation ──────────────────────────────────────────────────────
    private Boolean legitdokPersonalausweis;
    private Boolean legitdokReisepass;
    private String verkaeuferAusweisnummer;

    // ── Objekt details in contract ────────────────────────────────────────
    private String objektArt;
    private String objektAdresse;
    private String objektGrundbuchFlurstuck;
    private String objektVerkaufspreis;

    // ── Vertrag ───────────────────────────────────────────────────────────
    private Boolean vertragsartAlleinauftrag;
    private String vertragBeginn;
    private String vertragEnde;
    private String provisionProzent;

    // ── Widerruf ──────────────────────────────────────────────────────────
    private Boolean widerrufBestaetigung;
    private Boolean widerrufSofortbeginn;

    // ── Sonstiges ─────────────────────────────────────────────────────────
    private String sonstigeVereinbarungen;
    private String ortDatum;

    // ── Signatures (base64 PNG, inbound only – not persisted) ─────────────
    private String maklerSignatureBase64;
    private String verkaeuferSignatureBase64;
}
