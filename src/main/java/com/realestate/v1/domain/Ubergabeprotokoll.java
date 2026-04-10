package com.realestate.v1.domain;

import com.realestate.v1.enums.DocumentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Übergabeprotokoll (handover protocol) entity.
 * Contains handover details, utilities, and signatory information.
 */
@Entity
@Table(name = "ubergabeprotokolle")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ubergabeprotokoll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @Column(columnDefinition = "BYTEA")
    private byte[] pdfData;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status;

    @CreationTimestamp
    private Instant createdAt;

    /** Recipient email address for sending the PDF */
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
    @Column(precision = 12, scale = 2)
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
}
