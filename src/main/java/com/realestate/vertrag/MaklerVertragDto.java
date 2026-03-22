package com.realestate.vertrag;

import lombok.Data;

import java.time.Instant;

/**
 * Single DTO for MaklerVertrag — used for both request and response.
 * Server-only fields (id, propertyAddress, status, createdAt) are null on inbound requests.
 */
@Data
public class MaklerVertragDto {

    // ── Server-assigned (null on request) ────────────────────────────────
    private Long id;
    private String propertyAddress;
    private String status;
    private Instant createdAt;

    // ── Required on request ───────────────────────────────────────────────
    private Long propertyId;
    private String vor;
    private String email;

    // ── Auftraggeber ──────────────────────────────────────────────────────
    private String strasse;
    private String postleitzahl;
    private String ort;
    private String legitimationsdokument;
    private String geburtsdatum;
    private String staatsangehorigkeit;

    // ── Object details in contract ────────────────────────────────────────
    private String objektart;
    private String grandbuch;
    private String hausnummer;

    // ── Commercial terms ──────────────────────────────────────────────────
    private String angestrebter;
    private String vertragslaufzeit;

    // ── Additional clauses ────────────────────────────────────────────────
    private String zusatzliche;
    private String anmerkungen;

    // ── Signature metadata ────────────────────────────────────────────────
    private String ortdatum;

    // ── Consumer information ──────────────────────────────────────────────
    private String bestelltam;
    private String namedesverbrauchers;
    private String anschriftdesverbrauchers;

    // ── Agent registration ────────────────────────────────────────────────
    private String eintragung;
    private String berufshaftpflichtversicherung;
}

