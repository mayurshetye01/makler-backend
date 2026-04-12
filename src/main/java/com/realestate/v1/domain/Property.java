package com.realestate.v1.domain;

import com.realestate.v1.enums.PropertyStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Mirrors the fields from the Objekterfassung WordPress form at
 * https://traumimmobilien-projekt.de/objekterfassung/
 *
 * Field names intentionally match the HTML form's name= attributes so that
 * the mapping to onOffice and to the PDF template is unambiguous.
 */
@Entity
@Table(name = "properties")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ── Internal / agent fields ───────────────────────────────────────────
    /** Termin (appointment date string, free text) */
    private String termin;

    /** Immobilienberater — the agent's name */
    private String immobilienberater;

    /** Herkunft / Tippgeber — lead source */
    private String herkunft;

    // ── Owner contact ─────────────────────────────────────────────────────
    /** Name des Eigentümers / Kontaktperson */
    private String name1;

    /** Straße des Objekts */
    private String strasse;

    /** Hausnummer */
    private String hausnummer;

    /** Postleitzahl */
    private String plz;

    /** Ort */
    private String ort;

    /** Adresse des Objekts — generated column (read-only) */
    @Column(nullable = false, insertable = false, updatable = false)
    private String adresseobjekt;

    /** Telefon Privat */
    private String telefon1;

    /** E-Mail des Eigentümers */
    private String email;

    /** Anzahl Eigentümer */
    private Integer anzahlEigentuemer;

    /** Land */
    private String land;

    /** Verwaltung */
    private String verwaltung;

    /** Wurde die Immobilie bereits auf dem Markt angeboten? */
    private String wurdedieimmobilie;

    /** Gewerbliche Nutzung (1 = ja, 0 = nein) */
    private Integer gewerblicheNutzung;

    // ── Pricing ───────────────────────────────────────────────────────────
    /** Preisvorstellung des Eigentümers */
    @Column(precision = 12, scale = 2)
    private BigDecimal preisvorstellung;

    /** Preis inkl. Stellplatz */
    @Column(precision = 12, scale = 2)
    private BigDecimal stellplatz;

    /** Preis inkl. Einbauküche */
    @Column(precision = 12, scale = 2)
    private BigDecimal einbaukuche;

    /** Hausgeld / monthly property fee */
    @Column(precision = 12, scale = 2)
    private BigDecimal hausgeld;

    // ── Object type & basic facts ─────────────────────────────────────────
    /** Objektart (e.g. Wohnung, Haus, Grundstück) */
    private String objektart;

    /** Objekttyp (sub-type, e.g. ladenlokal, kaufhaus) */
    private String objekttyp;

    /** Baujahr */
    private Integer baujahr;

    /** Gesamtfläche m² */
    private Double gesamtflache;

    /** Anzahl Zimmer */
    private Double anzahizimmer;

    /** Nutzfläche m² */
    private Double nutzflache;

    /** Teilbar ab m² */
    private Double teilbarAb;

    /** Denkmalschutz (ja/nein/free text) */
    private String denkmalschutz;

    /** Nutzungsart */
    private String nutzungsart;

    /** Bezug möglich ab */
    private String bezugmoglichab;

    // ── Construction ──────────────────────────────────────────────────────
    private String bauweise;
    private String aussenfassade;
    private String warmedammung;
    private String baustil;
    private String unterkellert;

    // ── Condition ─────────────────────────────────────────────────────────
    private String zustand;

    /** Elektrik aus Baujahr */
    private Integer elektrikausbaujahr;

    // ── Unit details ──────────────────────────────────────────────────────
    /** Balkon Anzahl */
    private Integer balkonanzahl;

    /** FI-Schalter */
    private String fischalter;

    /** Etage der Einheit */
    private Integer etage;

    /** Etagenzahl gesamt */
    private Integer etagenzahigesamt;

    /** Anzahl Wohneinheiten gesamt */
    private Integer anzahiwohneinheiten;


    /** Personenaufzug */
    private String personenuafzug;

    /** Garage */
    private String garage;

    /** Gemeinschaftliche Nutzung */
    private String gemeinschaftliche;

    /** Erbbaurecht */
    private String erbbaurecht;

    // ── Heating & energy ─────────────────────────────────────────────────
    private String heizung;
    private String warmwasserversorgung;
    private String energieausweis;
    private String energieausweisGueltigBis;
    private Integer baujahrEnergieausweis;
    private String wesentlicherEnergietraeger;
    private String energieeffizienzklasse;

    // ── Interior ──────────────────────────────────────────────────────────
    private String badmitfenster;
    private Integer anzahlbadezimmer;
    private String wc;
    private String aussenstellplatz;
    private String boden;

    @Column(columnDefinition = "TEXT")
    private String fenster;

    private String innenturen;
    private String kuchemitfenster;
    private Integer wintergarten;
    private Integer warmwasserEnthalten;

    // ── Accessibility ─────────────────────────────────────────────────────
    private String betreuteswohnen;
    private String rollstuhlgerecht;
    private String kabelanschluss;
    private String glasfaser;

    // ── Location ──────────────────────────────────────────────────────────
    private String lage;

    @Column(columnDefinition = "TEXT")
    private String infrastruktur;

    private String verkehr;

    /** Fahrminuten bis zur nächsten Autobahnauffahrt */
    private Integer autobahnauffahrt;

    /** Fußminuten bis zum nächsten ÖPNV-Haltestelle */
    private Integer haltestelle;

    /** Absprache mit Ihnen / dem Mieter für Fotos */
    @Column(columnDefinition = "TEXT")
    private String absprachemitihnen;

    // ── Workflow ──────────────────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PropertyStatus status = PropertyStatus.DRAFT;

    /** External ID assigned by onOffice after a successful sync */
    private String onOfficeId;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
