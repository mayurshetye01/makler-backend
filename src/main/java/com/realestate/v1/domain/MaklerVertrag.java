package com.realestate.v1.domain;

import com.realestate.v1.enums.VertragStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

/**
 * Maklervertrag (brokerage contract) entity.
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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    // ── Auftraggeber (seller / client) ────────────────────────────────────
    /** Vor/Zuname bzw. Firma des/der Auftraggeber/s */
    @Column(columnDefinition = "TEXT")
    private String vor;

    /** Straße, Hausnummer */
    private String strasse;

    /** Postleitzahl */
    private String postleitzahl;

    /** Ort */
    private String ort;

    /** Legitimationsdokument, Behörde, Ausweis Nr. */
    private String legitimationsdokument;

    /** Geburtsdatum / -ort */
    private String geburtsdatum;

    /** Staatsangehörigkeit */
    private String staatsangehorigkeit;

    // ── Property details in contract ──────────────────────────────────────
    /** Objektart */
    private String objektart;

    /** Grundbuch, Band, Blatt/Flur Nr. */
    private String grandbuch;

    /** Postleitzahl, Straße, Hausnummer (object address as single field) */
    private String hausnummer;

    // ── Commercial terms ──────────────────────────────────────────────────
    /** Angestrebter Verkaufspreis */
    private String angestrebter;

    /** Vertragslaufzeit bis */
    private String vertragslaufzeit;

    // ── Additional clauses ────────────────────────────────────────────────
    /** Zusätzliche Vereinbarungen (handschriftlich) */
    @Column(columnDefinition = "TEXT")
    private String zusatzliche;

    /** Anmerkungen (handschriftlich) */
    @Column(columnDefinition = "TEXT")
    private String anmerkungen;

    // ── Signature metadata ────────────────────────────────────────────────
    /** Ort, Datum (first signature block) */
    private String ortdatum;

    /** Email Adresse des Verkäufers */
    private String email;

    // ── Consumer information (§ 312 BGB) ─────────────────────────────────
    /** Bestellt am */
    private String bestelltam;

    /** Name des Verbrauchers */
    private String namedesverbrauchers;

    /** Anschrift des Verbrauchers */
    @Column(columnDefinition = "TEXT")
    private String anschriftdesverbrauchers;

    // ── Agent registration info ───────────────────────────────────────────
    /** Eintragung im Handelsregister */
    private String eintragung;

    /** Berufshaftpflichtversicherung */
    private String berufshaftpflichtversicherung;

    // ── Workflow ──────────────────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private VertragStatus status = VertragStatus.DRAFT;

    @Lob
    @Column(name = "pdf_data")
    private byte[] pdfData;

    @CreationTimestamp
    private Instant createdAt;
}
