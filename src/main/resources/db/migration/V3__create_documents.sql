-- V3__create_documents.sql
-- Mirrors com.realestate.v1.domain.Document

CREATE TABLE documents (
    id                      BIGSERIAL PRIMARY KEY,

    property_id             BIGINT NOT NULL
        REFERENCES properties(id) ON DELETE RESTRICT,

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
    reservierung_bis        DATE,


    -- Generated PDF bytes (stored in DB, no filesystem)
    pdf_data                BYTEA,

    -- Document type (KAUFABSICHTSERKLAERUNG, UEBERGABEPROTOKOLL)
    document_type           VARCHAR(50) NOT NULL DEFAULT 'KAUFABSICHTSERKLAERUNG',

    -- Status: SENT_MAKLER_SIGNED | SENT_FULLY_SIGNED | EMAIL_FAILED (always set explicitly by service)
    status                  VARCHAR(50)  NOT NULL,

    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_documents_property_id ON documents(property_id);
