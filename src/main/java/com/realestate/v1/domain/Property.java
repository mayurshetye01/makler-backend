package com.realestate.v1.domain;

import com.realestate.v1.enums.PropertyStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Represents a real-estate property captured via the Objekterfassung form.
 * Fields whose names match an onOffice API key (camelCase of its snake_case key)
 * are synced to onOffice on publish. Internal-only fields are never sent.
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

    // ── Internal / agent fields (not synced to onOffice) ─────────────────
    private String termin;
    private String immobilienberater;
    private String verwaltung;
    private Boolean bereitsVermarktet;
    private String fototerminAbsprache;

    // ── Owner contact (not synced to onOffice — stored as a separate Contact) ─
    private String eigentuemer;
    private String telefon;
    private String email;
    private Integer anzahlEigentuemer;

    // ── Address (onOffice-mapped) ──────────────────────────────────────────
    private String strasse;
    private String hausnummer;
    private String plz;
    private String ort;
    private String land;

    @Column(nullable = false, insertable = false, updatable = false)
    private String adresseobjekt;

    // ── Object classification (onOffice-mapped) ───────────────────────────
    private String objektart;
    private String objekttyp;
    private String nutzungsart;
    private Boolean gewerblicheNutzung;
    private Boolean denkmalgeschuetzt;
    private String immobilienherkunft;
    private String verfuegbarAb;

    // ── Pricing (onOffice-mapped) ──────────────────────────────────────────
    @Column(precision = 12, scale = 2)
    private BigDecimal kaufpreis;

    @Column(precision = 12, scale = 2)
    private BigDecimal hausgeld;

    // ── Pricing add-ons (internal) ────────────────────────────────────────
    @Column(precision = 12, scale = 2)
    private BigDecimal preisInklStellplatz;

    @Column(precision = 12, scale = 2)
    private BigDecimal preisInklEinbaukueche;

    // ── Areas & dimensions (onOffice-mapped) ──────────────────────────────
    private Double gesamtflaeche;
    private Double wohnflaeche;
    private Double nutzflaeche;
    private Double anzahlZimmer;
    private Integer anzahlSchlafzimmer;
    private Integer anzahlBadezimmer;
    private Integer anzahlSepWc;
    private Integer anzahlBalkone;
    private Integer anzahlTerrassen;
    private Integer anzahlWohneinheiten;
    private Double teilbarAb;
    private Integer etage;
    private Integer etagenZahl;

    // ── Building & condition (onOffice-mapped) ────────────────────────────
    private Integer baujahr;
    private String bauweise;
    private String baustil;
    private String zustand;
    private String aussenfassade;
    private String waermedaemmung;
    private String unterkellert;
    private Integer elektrikausbaujahr;

    // ── Unit features (onOffice-mapped) ───────────────────────────────────
    private Boolean balkon;
    private Boolean terrasse;
    private Boolean sauna;
    private Boolean kamin;
    private Boolean wintergarten;
    private Boolean warmwasserEnthalten;
    private Boolean kabelSatTv;
    private String fahrstuhl;
    private String garage;
    private String gemeinschaftlicheNutzung;
    private Boolean erbbaurecht;
    private String fiSchalter;

    // ── Interior (onOffice-mapped) ────────────────────────────────────────
    private String boden;

    @Column(columnDefinition = "TEXT")
    private String fenster;

    private Boolean badmitfenster;
    private Boolean kuchemitfenster;
    private String wc;
    private String aussenstellplatz;
    private String innenturen;
    private String warmwasserversorgung;

    // ── Accessibility (onOffice-mapped) ───────────────────────────────────
    private Boolean rollstuhlgerecht;
    private Boolean betreuteswohnen;
    private Boolean kabelanschluss;
    private Boolean glasfaser;

    // ── Heating & energy (onOffice-mapped) ────────────────────────────────
    private String heizungsart;
    private Double endenergiebedarf;
    private String energieausweistyp;
    private LocalDate energieausweisGueltigBis;
    private Integer energieausweisBaujahr;
    private String energietraeger;
    private String energyClass;

    // ── Location (onOffice-mapped) ────────────────────────────────────────
    private String lage;

    @Column(columnDefinition = "TEXT")
    private String infrastruktur;

    private String verkehr;
    private Integer autobahnauffahrt;
    private Integer haltestelle;

    // ── Workflow ──────────────────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PropertyStatus status = PropertyStatus.DRAFT;

    private String onOfficeId;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}
