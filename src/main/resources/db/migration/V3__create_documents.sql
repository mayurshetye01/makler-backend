-- V3__create_documents.sql
-- Mirrors com.realestate.document.Document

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
    reservierung_von        VARCHAR(50),
    reservierung_bis        VARCHAR(50),

    -- Local PDF path
    local_pdf_path          VARCHAR(1000),

    -- Status: SENT or FAILED
    status                  VARCHAR(50)  NOT NULL DEFAULT 'SENT',

    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_documents_property_id ON documents(property_id);
