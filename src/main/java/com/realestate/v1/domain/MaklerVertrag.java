package com.realestate.v1.domain;

import com.realestate.v1.enums.DocumentStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/**
 * Maklervertrag (brokerage contract) entity.
 * Extends Document with seller contact and contract details.
 *
 * Field names mirror the HTML form at:
 * https://traumimmobilien-projekt.de/traumimmiobilien-maklervertrag/
 *
 * The contract is linked to the Property it covers.
 * After creation it is sent to the seller (Auftraggeber) for e-signature via Skribble.
 */
@Entity
@Table(name = "makler_vertraege")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MaklerVertrag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id")
    private Property property;

    @Column(columnDefinition = "BYTEA")
    private byte[] pdfData;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentStatus status;

    @CreationTimestamp
    private Instant createdAt;

    // ── Verkäufer (Auftraggeber) ──────────────────────────────────────────
    @Column(columnDefinition = "TEXT")
    private String verkaeuferNameFirma;
    private String verkaeuferStrasse;
    private String verkaeuferHausnummer;
    private String verkaeuferPlz;
    private String verkaeuferOrt;
    private String verkaeuferTelefon;
    private String verkaeuferEmail;
    private String verkaeuferGeburtsdatum;

    // ── Legitimation ──────────────────────────────────────────────────────
    private Boolean legitdokPersonalausweis;
    private Boolean legitdokReisepass;
    private String verkaeuferAusweisnummer;

    // ── Objekt details in contract ────────────────────────────────────────
    private String objektArt;
    private String objektGrundbuchFlurstuck;

    /** Postleitzahl, Straße, Hausnummer (object address as single field) */
    private String objektAdresse;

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
    @Column(columnDefinition = "TEXT")
    private String sonstigeVereinbarungen;

    private String ortDatum;
}
