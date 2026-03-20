-- V2__create_makler_vertraege.sql
-- Mirrors com.realestate.vertrag.MaklerVertrag

CREATE TABLE makler_vertraege (
    id                           BIGSERIAL PRIMARY KEY,

    property_id                  BIGINT NOT NULL
        REFERENCES properties(id) ON DELETE RESTRICT,

    -- Auftraggeber
    vor                          TEXT,
    strasse                      VARCHAR(400),
    postleitzahl                 VARCHAR(400),
    ort                          VARCHAR(400),
    legitimationsdokument        VARCHAR(400),
    geburtsdatum                 VARCHAR(400),
    staatsangehorigkeit          VARCHAR(400),

    -- Object details in contract
    objektart                    VARCHAR(400),
    grandbuch                    VARCHAR(400),
    hausnummer                   VARCHAR(400),

    -- Commercial terms
    angestrebter                 VARCHAR(400),
    vertragslaufzeit             VARCHAR(400),

    -- Additional clauses
    zusatzliche                  TEXT,
    anmerkungen                  TEXT,

    -- Signature metadata
    ortdatum                     VARCHAR(400),
    email                        VARCHAR(400),

    -- Consumer information (§ 312 BGB)
    bestelltam                   VARCHAR(400),
    namedesverbrauchers          VARCHAR(400),
    anschriftdesverbrauchers     TEXT,

    -- Agent registration
    eintragung                   VARCHAR(400),
    berufshaftpflichtversicherung VARCHAR(400),

    -- Skribble / workflow
    skribble_document_id         VARCHAR(400),
    status                       VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    local_pdf_path               VARCHAR(1000),

    created_at                   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_makler_vertraege_property_id ON makler_vertraege(property_id);

