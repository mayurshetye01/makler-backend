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
    /** Vor/Zuname bzw. Firma des/der Auftraggeber/s */
    @Column(columnDefinition = "TEXT")
    private String verkaeuferNameFirma;

    /** Straße, Hausnummer */
    private String verkaeuferStrasse;

    private String verkaeuferHausnummer;

    /** Postleitzahl */
    private String verkaeuferPlz;

    /** Ort */
    private String verkaeuferOrt;

    /** Telefon */
    private String verkaeuferTelefon;

    /** Email Adresse des Verkäufers */
    private String verkaeuferEmail;

    /** Geburtsdatum / -ort */
    private String verkaeuferGeburtsdatum;

    // ── Legitimation ──────────────────────────────────────────────────────
    /** Personalausweis vorhanden? */
    private Boolean legitdokPersonalausweis;

    /** Reisepass vorhanden? */
    private Boolean legitdokReisepass;

    /** Ausweisnummer */
    private String verkaeuferAusweisnummer;

    // ── Objekt details in contract ────────────────────────────────────────
    /** Objektart */
    private String objektArt;

    /** Grundbuch, Band, Blatt/Flur Nr. */
    private String objektGrundbuchFlurstuck;

    /** Postleitzahl, Straße, Hausnummer (object address as single field) */
    private String objektAdresse;

    /** Angestrebter Verkaufspreis */
    private String objektVerkaufspreis;

    // ── Vertrag ───────────────────────────────────────────────────────────
    /** Alleinauftrag? */
    private Boolean vertragsartAlleinauftrag;

    /** Vertragsbeginn */
    private String vertragBeginn;

    /** Vertragsende */
    private String vertragEnde;

    /** Maklerprovision in Prozent */
    private String provisionProzent;

    // ── Widerruf ──────────────────────────────────────────────────────────
    /** Bestätigung des Widerrufs */
    private Boolean widerrufBestaetigung;

    /** Widerruf mit sofortiger Wirkung */
    private Boolean widerrufSofortbeginn;

    // ── Sonstiges ─────────────────────────────────────────────────────────
    /** Zusätzliche Vereinbarungen */
    @Column(columnDefinition = "TEXT")
    private String sonstigeVereinbarungen;

    /** Ort, Datum (first signature block) */
    private String ortDatum;
}
