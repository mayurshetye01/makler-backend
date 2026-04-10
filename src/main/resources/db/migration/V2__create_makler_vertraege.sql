-- V2__create_makler_vertraege.sql
-- Standalone table for Maklervertrag (brokerage contract).
-- No shared documents base table; all common columns live here.

CREATE TABLE makler_vertraege (
    id                           BIGSERIAL PRIMARY KEY,

    property_id                  BIGINT
        REFERENCES properties(id) ON DELETE RESTRICT,

    pdf_data                     BYTEA,
    status                       VARCHAR(50) NOT NULL,
    created_at                   TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    -- Verkäufer (Auftraggeber)
    verkaeufer_name_firma        TEXT,
    verkaeufer_geburtsdatum      VARCHAR(400),
    verkaeufer_strasse           VARCHAR(400),
    verkaeufer_hausnummer        VARCHAR(50),
    verkaeufer_plz               VARCHAR(20),
    verkaeufer_ort               VARCHAR(400),
    verkaeufer_telefon           VARCHAR(50),
    verkaeufer_email             VARCHAR(400),

    -- Legitimation
    legitdok_personalausweis     BOOLEAN,
    legitdok_reisepass           BOOLEAN,
    verkaeufer_ausweisnummer     VARCHAR(100),

    -- Objekt details in contract
    objekt_art                   VARCHAR(400),
    objekt_adresse               VARCHAR(400),
    objekt_grundbuch_flurstuck   VARCHAR(400),
    objekt_verkaufspreis         VARCHAR(50),

    -- Vertrag
    vertragsart_alleinauftrag    BOOLEAN,
    vertrag_beginn               VARCHAR(400),
    vertrag_ende                 VARCHAR(400),
    provision_prozent            VARCHAR(50),

    -- Widerruf
    widerruf_bestaetigung        BOOLEAN,
    widerruf_sofortbeginn        BOOLEAN,

    -- Sonstiges
    sonstige_vereinbarungen      TEXT,
    ort_datum                    VARCHAR(400)
);

CREATE INDEX idx_makler_vertraege_property_id     ON makler_vertraege(property_id);
CREATE INDEX idx_makler_vertraege_verkaeufer_email ON makler_vertraege(verkaeufer_email);

