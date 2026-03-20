-- V3__create_documents.sql
-- Mirrors com.realestate.document.Document

CREATE TABLE documents (
    id                   BIGSERIAL PRIMARY KEY,

    property_id          BIGINT NOT NULL
        REFERENCES properties(id) ON DELETE RESTRICT,

    buyer_name           VARCHAR(400) NOT NULL,
    buyer_email          VARCHAR(400) NOT NULL,
    local_pdf_path       VARCHAR(1000),
    skribble_document_id VARCHAR(400),
    status               VARCHAR(50)  NOT NULL DEFAULT 'PENDING',

    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_documents_property_id ON documents(property_id);

