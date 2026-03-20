package com.realestate.vertrag;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Input DTO — field names match the Maklervertrag HTML form name= attributes.
 */
public record MaklerVertragRequest(

        @NotNull(message = "Immobilien-ID ist erforderlich")
        Long propertyId,

        // ── Auftraggeber ──────────────────────────────────────────────────
        @NotBlank(message = "Vor/Zuname des Auftraggebers ist erforderlich")
        String vor,

        String strasse,
        String postleitzahl,
        String ort,
        String legitimationsdokument,
        String geburtsdatum,
        String staatsangehorigkeit,

        // ── Object ────────────────────────────────────────────────────────
        String objektart,
        String grandbuch,
        String hausnummer,

        // ── Commercial ────────────────────────────────────────────────────
        String angestrebter,
        String vertragslaufzeit,

        // ── Additional ────────────────────────────────────────────────────
        String zusatzliche,
        String anmerkungen,

        // ── Signature metadata ────────────────────────────────────────────
        String ortdatum,

        @NotBlank(message = "E-Mail-Adresse ist erforderlich")
        @Email(message = "Ungültige E-Mail-Adresse")
        String email,

        // ── Consumer info ─────────────────────────────────────────────────
        String bestelltam,
        String namedesverbrauchers,
        String anschriftdesverbrauchers,

        // ── Agent registration ────────────────────────────────────────────
        String eintragung,
        String berufshaftpflichtversicherung
) {}

