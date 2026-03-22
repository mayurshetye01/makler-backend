package com.realestate.property;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

/**
 * Input DTO — field names match the Objekterfassung HTML form name= attributes exactly.
 */
public record PropertyRequest(

        // ── Agent / appointment ───────────────────────────────────────────
        String termin,
        String immobilienberater,
        String herkunft,

        // ── Owner contact ─────────────────────────────────────────────────
        String name1,

        @NotBlank(message = "Adresse Objekt darf nicht leer sein")
        String adresseobjekt,

        String telefon1,
        String email,
        Integer anzahlEigentuemer,
        String verwaltung,
        String wurdedieimmobilie,
        String liegtbereits,

        // ── Pricing ───────────────────────────────────────────────────────────
        BigDecimal preisvorstellung,
        BigDecimal stellplatz,
        BigDecimal einbaukuche,

        // ── Object details ────────────────────────────────────────────────
        String objektart,
        Integer baujahr,
        Double wohnflache,
        Double anzahizimmer,
        Double nutzflache,
        String denkmalschutz,
        String nutzungsart,
        Double grundstuckgrosse,
        String bezugmoglichab,

        // ── Construction ──────────────────────────────────────────────────
        String bauweise,
        String aussenfassade,
        String warmedammung,
        String baustil,
        String keller,

        // ── Condition ─────────────────────────────────────────────────────
        String zustand,
        Integer elektrikausbaujahr,

        // ── Unit details ──────────────────────────────────────────────────
        Integer balkonanzahl,
        String fischalter,
        Integer etage,
        Integer etagenzahigesamt,
        Integer anzahiwohneinheiten,
        String wohneinheiten,
        String personenuafzug,
        String garage,
        String gemeinschaftliche,
        String erbbaurecht,

        // ── Heating & energy ─────────────────────────────────────────────
        String heizung,
        String befeuereng,
        String warmwasserversorgung,

        // ── Interior ──────────────────────────────────────────────────────
        String badmitfenster,
        Integer anzahlbadezimmer,
        String wc,
        String aussenstellplatz,
        String boden,
        String fenster,
        String innenturen,
        String kuchemitfenster,

        // ── Accessibility ─────────────────────────────────────────────────
        String betreuteswohnen,
        String seniorengerechtes,
        String rollstuhlgerecht,
        String kabelanschluss,
        String teilung,

        // ── Location ──────────────────────────────────────────────────────
        String lage,
        String infrastruktur,
        String verkehr,
        Integer autobahnauffahrt,
        Integer haltestelle,
        String absprachemitihnen
) {}
