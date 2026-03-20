package com.realestate.vertrag;

import com.realestate.property.Property;
import jakarta.persistence.*;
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

    // ── Skribble / workflow ───────────────────────────────────────────────
    private String skribbleDocumentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VertragStatus status = VertragStatus.DRAFT;

    private String localPdfPath;

    @CreationTimestamp
    private Instant createdAt;

    // ── Getters & setters ─────────────────────────────────────────────────

    public Long getId() { return id; }

    public Property getProperty() { return property; }
    public void setProperty(Property property) { this.property = property; }

    public String getVor() { return vor; }
    public void setVor(String vor) { this.vor = vor; }

    public String getStrasse() { return strasse; }
    public void setStrasse(String strasse) { this.strasse = strasse; }

    public String getPostleitzahl() { return postleitzahl; }
    public void setPostleitzahl(String postleitzahl) { this.postleitzahl = postleitzahl; }

    public String getOrt() { return ort; }
    public void setOrt(String ort) { this.ort = ort; }

    public String getLegitimationsdokument() { return legitimationsdokument; }
    public void setLegitimationsdokument(String legitimationsdokument) { this.legitimationsdokument = legitimationsdokument; }

    public String getGeburtsdatum() { return geburtsdatum; }
    public void setGeburtsdatum(String geburtsdatum) { this.geburtsdatum = geburtsdatum; }

    public String getStaatsangehorigkeit() { return staatsangehorigkeit; }
    public void setStaatsangehorigkeit(String staatsangehorigkeit) { this.staatsangehorigkeit = staatsangehorigkeit; }

    public String getObjektart() { return objektart; }
    public void setObjektart(String objektart) { this.objektart = objektart; }

    public String getGrandbuch() { return grandbuch; }
    public void setGrandbuch(String grandbuch) { this.grandbuch = grandbuch; }

    public String getHausnummer() { return hausnummer; }
    public void setHausnummer(String hausnummer) { this.hausnummer = hausnummer; }

    public String getAngestrebter() { return angestrebter; }
    public void setAngestrebter(String angestrebter) { this.angestrebter = angestrebter; }

    public String getVertragslaufzeit() { return vertragslaufzeit; }
    public void setVertragslaufzeit(String vertragslaufzeit) { this.vertragslaufzeit = vertragslaufzeit; }

    public String getZusatzliche() { return zusatzliche; }
    public void setZusatzliche(String zusatzliche) { this.zusatzliche = zusatzliche; }

    public String getAnmerkungen() { return anmerkungen; }
    public void setAnmerkungen(String anmerkungen) { this.anmerkungen = anmerkungen; }

    public String getOrtdatum() { return ortdatum; }
    public void setOrtdatum(String ortdatum) { this.ortdatum = ortdatum; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getBestelltam() { return bestelltam; }
    public void setBestelltam(String bestelltam) { this.bestelltam = bestelltam; }

    public String getNamedesverbrauchers() { return namedesverbrauchers; }
    public void setNamedesverbrauchers(String namedesverbrauchers) { this.namedesverbrauchers = namedesverbrauchers; }

    public String getAnschriftdesverbrauchers() { return anschriftdesverbrauchers; }
    public void setAnschriftdesverbrauchers(String anschriftdesverbrauchers) { this.anschriftdesverbrauchers = anschriftdesverbrauchers; }

    public String getEintragung() { return eintragung; }
    public void setEintragung(String eintragung) { this.eintragung = eintragung; }

    public String getBerufshaftpflichtversicherung() { return berufshaftpflichtversicherung; }
    public void setBerufshaftpflichtversicherung(String berufshaftpflichtversicherung) { this.berufshaftpflichtversicherung = berufshaftpflichtversicherung; }

    public String getSkribbleDocumentId() { return skribbleDocumentId; }
    public void setSkribbleDocumentId(String skribbleDocumentId) { this.skribbleDocumentId = skribbleDocumentId; }

    public VertragStatus getStatus() { return status; }
    public void setStatus(VertragStatus status) { this.status = status; }

    public String getLocalPdfPath() { return localPdfPath; }
    public void setLocalPdfPath(String localPdfPath) { this.localPdfPath = localPdfPath; }

    public Instant getCreatedAt() { return createdAt; }
}

