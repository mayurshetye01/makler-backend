-- V5__create_document_folders.sql
-- Shareable document folders. A folder may optionally be linked to a property;
-- when unlinked, `label` is a freeform name the Makler picked (e.g. an address
-- typed by hand before Objekterfassung was done).
CREATE TABLE document_folders (
    id          BIGSERIAL PRIMARY KEY,
    property_id BIGINT NULL REFERENCES properties(id),
    label       TEXT NULL,
    token       VARCHAR(64) NOT NULL UNIQUE,
    active      BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_document_folders_token ON document_folders(token);
CREATE INDEX idx_document_folders_property_id ON document_folders(property_id);

CREATE TABLE document_files (
    id            BIGSERIAL PRIMARY KEY,
    folder_id     BIGINT NOT NULL REFERENCES document_folders(id),
    file_name     TEXT NOT NULL,
    content_type  VARCHAR(255) NOT NULL,
    size_bytes    BIGINT NOT NULL,
    data          BYTEA NOT NULL,
    uploaded_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_document_files_folder_id ON document_files(folder_id);
