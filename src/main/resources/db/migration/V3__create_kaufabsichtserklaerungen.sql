-- V3__create_kaufabsichtserklaerungen.sql
-- Standalone table for Kaufabsichtserklärung (purchase intent declaration).

CREATE TABLE kaufabsichtserklaerungen (
    id                      BIGSERIAL PRIMARY KEY,

    property_id             BIGINT NOT NULL
        REFERENCES properties(id) ON DELETE RESTRICT,

    pdf_data                BYTEA,
    status                  VARCHAR(50) NOT NULL,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    -- Buyer contact
    buyer_name              VARCHAR(400) NOT NULL,
    buyer_email             VARCHAR(400) NOT NULL,

    -- Buyer address
    buyer_strasse           VARCHAR(400),
    buyer_hausnummer        VARCHAR(50),
    buyer_plz               VARCHAR(20),
    buyer_ort               VARCHAR(400),

    -- Pricing & reservation
    kaufpreis               NUMERIC(12, 2),
    reservierungsgebuehr    NUMERIC(12, 2),
    gebuehr_in_worten       VARCHAR(400),
    zahlungsart             VARCHAR(50),
    reservierung_von        DATE,
    reservierung_bis        DATE
);

CREATE INDEX idx_kaufabsichtserklaerungen_property_id  ON kaufabsichtserklaerungen(property_id);
CREATE INDEX idx_kaufabsichtserklaerungen_buyer_email  ON kaufabsichtserklaerungen(buyer_email);

