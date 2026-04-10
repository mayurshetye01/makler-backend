package com.realestate.v1.dto;

import com.realestate.v1.enums.DocumentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO for Übergabeprotokoll (handover protocol) document.
 * Used for both request and response.
 * Server-only fields (id, propertyAddress, status, createdAt) are null on inbound requests.
 */
@Data
public class UbergabeprotokollDto {

    // ── Server-assigned (null on request) ────────────────────────────────
    private Long id;
    private String propertyAddress;
    private DocumentStatus status;
    private Instant createdAt;

    // ── Required on request ───────────────────────────────────────────────
    private Long propertyId;

    /** Recipient email for PDF delivery */
    private String recipientEmail;

    // ── Basic Information ──────────────────────────────────────────────────
    private String immobilienAdresse;
    private String datumOrtstermin;

    // ── Participants ──────────────────────────────────────────────────────
    private String uebergeberName;
    private String verkaeuferName;
    private String kaeuferName;
    private String vertreterName;
    private String zeugen;

    // ── Condition & Issues ────────────────────────────────────────────────
    private String beanstandungText;

    // ── Keys ───────────────────────────────────────────────────────────────
    private String schlusselVerbleibtBei;
    private Boolean schlusselKeineWeiteren;
    private Boolean schlusselKaufpreisBezahlt;
    private Boolean schlusselKaufpreisNichtBezahlt;
    private Boolean schlusselVerbliebVereinbart;

    // ── Condition Checkboxes ───────────────────────────────────────────────
    private Boolean zustandVertraglichOk;
    private Boolean zustandBeanstandung;

    // ── Ownership ──────────────────────────────────────────────────────────
    private Boolean imNamensDesEigentuemers;
    private Boolean anDenKaeufer;
    private Boolean inVertretung;

    // ── Financial ─────────────────────────────────────────────────────────
    private BigDecimal vorausverguteteKostenBetrag;
    private String ibanVerkaeufer;

    // ── Utility Meters ────────────────────────────────────────────────────
    private String gasZahlernummer;
    private String gasZahlerstand;

    private String wasserZahlernummer;
    private String wasserZahlerstand;

    private String stromZahlernummer;
    private String stromZahlerstand;

    private String vierterZahlerZahlernummer;
    private String vierterZahlerZahlerstand;

    // ── Signature ──────────────────────────────────────────────────────────
    private String datumUnterschrift;

    // ── Signatures (base64 PNG, inbound only) ─────────────────────────────
    private String uebergeberSignatureBase64;
    private String uebernehmERSignatureBase64;
}
