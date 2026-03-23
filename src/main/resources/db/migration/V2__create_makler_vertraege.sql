-- V2__create_makler_vertraege.sql
-- Mirrors com.realestate.v1.domain.MaklerVertrag

CREATE TABLE makler_vertraege (
    id                           BIGSERIAL PRIMARY KEY,

    property_id                  BIGINT
        REFERENCES properties(id) ON DELETE SET NULL,

    -- Verkäufer (Auftraggeber)
    verkaeufer_name_firma        TEXT,
    verkaeufer_geburtsdatum      VARCHAR(400),
    verkaeufer_strasse           VARCHAR(400),
    verkaeufer_hausnummer        VARCHAR(100),
    verkaeufer_plz               VARCHAR(20),
    verkaeufer_ort               VARCHAR(400),
    verkaeufer_telefon           VARCHAR(100),
    verkaeufer_email             VARCHAR(400),

    -- Legitimation
    legitdok_personalausweis     BOOLEAN,
    legitdok_reisepass           BOOLEAN,
    verkaeufer_ausweisnummer     VARCHAR(400),

    -- Objekt details in contract
    objekt_art                   VARCHAR(400),
    objekt_adresse               VARCHAR(400),
    objekt_grundbuch_flurstuck   VARCHAR(400),
    objekt_verkaufspreis         VARCHAR(400),

    -- Vertrag
    vertragsart_alleinauftrag    BOOLEAN,
    vertrag_beginn               VARCHAR(400),
    vertrag_ende                 VARCHAR(400),

    -- Widerruf
    widerruf_bestaetigung        BOOLEAN,
    widerruf_sofortbeginn        BOOLEAN,

    -- Sonstiges
    sonstige_vereinbarungen      TEXT,
    ort_datum                    VARCHAR(400),

    -- Workflow: status always set explicitly by service
    status                       VARCHAR(50) NOT NULL,
    pdf_data                     BYTEA,

    created_at                   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_makler_vertraege_property_id ON makler_vertraege(property_id);
