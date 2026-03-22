package com.realestate.property;

import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Single DTO for Property — used for both request (inbound) and response (outbound).
 * Server-only fields (id, status, onOfficeId, createdAt, updatedAt) are null on inbound requests.
 */
@Data
public class PropertyDto {

    // ── Server-assigned (null on request) ────────────────────────────────
    private Long id;
    private String status;
    private String onOfficeId;
    private Instant createdAt;
    private Instant updatedAt;

    // ── Agent / appointment ───────────────────────────────────────────────
    private String termin;
    private String immobilienberater;
    private String herkunft;

    // ── Owner contact ─────────────────────────────────────────────────────
    private String name1;
    private String adresseobjekt;
    private String telefon1;
    private String email;
    private Integer anzahlEigentuemer;
    private String verwaltung;
    private String wurdedieimmobilie;
    private String liegtbereits;

    // ── Pricing ───────────────────────────────────────────────────────────
    private BigDecimal preisvorstellung;
    private BigDecimal stellplatz;
    private BigDecimal einbaukuche;

    // ── Object type & basic facts ─────────────────────────────────────────
    private String objektart;
    private Integer baujahr;
    private Double wohnflache;
    private Double anzahizimmer;
    private Double nutzflache;
    private String denkmalschutz;
    private String nutzungsart;
    private Double grundstuckgrosse;
    private String bezugmoglichab;

    // ── Construction ──────────────────────────────────────────────────────
    private String bauweise;
    private String aussenfassade;
    private String warmedammung;
    private String baustil;
    private String keller;

    // ── Condition ─────────────────────────────────────────────────────────
    private String zustand;
    private Integer elektrikausbaujahr;

    // ── Unit details ──────────────────────────────────────────────────────
    private Integer balkonanzahl;
    private String fischalter;
    private Integer etage;
    private Integer etagenzahigesamt;
    private Integer anzahiwohneinheiten;
    private String wohneinheiten;
    private String personenuafzug;
    private String garage;
    private String gemeinschaftliche;
    private String erbbaurecht;

    // ── Heating & energy ─────────────────────────────────────────────────
    private String heizung;
    private String befeuereng;
    private String warmwasserversorgung;

    // ── Interior ──────────────────────────────────────────────────────────
    private String badmitfenster;
    private Integer anzahlbadezimmer;
    private String wc;
    private String aussenstellplatz;
    private String boden;
    private String fenster;
    private String innenturen;
    private String kuchemitfenster;

    // ── Accessibility ─────────────────────────────────────────────────────
    private String betreuteswohnen;
    private String seniorengerechtes;
    private String rollstuhlgerecht;
    private String kabelanschluss;
    private String teilung;

    // ── Location ──────────────────────────────────────────────────────────
    private String lage;
    private String infrastruktur;
    private String verkehr;
    private Integer autobahnauffahrt;
    private Integer haltestelle;
    private String absprachemitihnen;
}

