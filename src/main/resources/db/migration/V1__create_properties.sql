-- V1__create_properties.sql
-- Mirrors com.realestate.v1.domain.Property

CREATE TABLE properties (
    id                        BIGSERIAL PRIMARY KEY,

    -- Internal / agent fields
    termin                    VARCHAR(400),
    immobilienberater         VARCHAR(400),
    verwaltung                VARCHAR(400),
    bereits_vermarktet        BOOLEAN,
    fototermin_absprache      TEXT,

    -- Owner contact
    eigentuemer               VARCHAR(400),
    telefon                   VARCHAR(400),
    email                     VARCHAR(400),
    anzahl_eigentuemer        INTEGER,

    -- Address
    strasse                   VARCHAR(400),
    hausnummer                VARCHAR(50),
    plz                       VARCHAR(20),
    ort                       VARCHAR(400),
    land                      VARCHAR(400),
    adresseobjekt             VARCHAR(400) GENERATED ALWAYS AS (
                                  TRIM(COALESCE(strasse,'') || ' ' || COALESCE(hausnummer,'') || ', ' || COALESCE(plz,'') || ' ' || COALESCE(ort,''))
                              ) STORED,

    -- Object classification
    objektart                 VARCHAR(400),
    objekttyp                 VARCHAR(400),
    nutzungsart               VARCHAR(400),
    gewerbliche_nutzung       BOOLEAN,
    denkmalgeschuetzt         BOOLEAN,
    immobilienherkunft        VARCHAR(400),
    verfuegbar_ab             VARCHAR(400),

    -- Pricing (onOffice-mapped)
    kaufpreis                 NUMERIC(12, 2),
    hausgeld                  NUMERIC(12, 2),

    -- Pricing add-ons (internal)
    preis_inkl_stellplatz     NUMERIC(12, 2),
    preis_inkl_einbaukueche   NUMERIC(12, 2),

    -- Areas & dimensions
    gesamtflaeche             DOUBLE PRECISION,
    wohnflaeche               DOUBLE PRECISION,
    nutzflaeche               DOUBLE PRECISION,
    anzahl_zimmer             DOUBLE PRECISION,
    anzahl_schlafzimmer       INTEGER,
    anzahl_badezimmer         INTEGER,
    anzahl_sep_wc             INTEGER,
    anzahl_balkone            INTEGER,
    anzahl_terrassen          INTEGER,
    anzahl_wohneinheiten      INTEGER,
    teilbar_ab                DOUBLE PRECISION,
    etage                     INTEGER,
    etagen_zahl               INTEGER,

    -- Building & condition
    baujahr                   INTEGER,
    bauweise                  VARCHAR(400),
    baustil                   VARCHAR(400),
    zustand                   VARCHAR(400),
    aussenfassade             VARCHAR(400),
    waermedaemmung            VARCHAR(400),
    unterkellert              VARCHAR(10),
    elektrikausbaujahr        INTEGER,

    -- Unit features
    balkon                    BOOLEAN,
    terrasse                  BOOLEAN,
    sauna                     BOOLEAN,
    kamin                     BOOLEAN,
    wintergarten              BOOLEAN,
    warmwasser_enthalten      BOOLEAN,
    kabel_sat_tv              BOOLEAN,
    fahrstuhl                 VARCHAR(400),
    garage                    VARCHAR(400),
    gemeinschaftliche_nutzung VARCHAR(400),
    erbbaurecht               BOOLEAN,
    fi_schalter               VARCHAR(400),

    -- Interior
    boden                     VARCHAR(400),
    fenster                   TEXT,
    badmitfenster             BOOLEAN,
    kuchemitfenster           BOOLEAN,
    wc                        VARCHAR(400),
    aussenstellplatz          VARCHAR(400),
    innenturen                VARCHAR(400),
    warmwasserversorgung      VARCHAR(400),

    -- Accessibility
    rollstuhlgerecht          BOOLEAN,
    betreuteswohnen           BOOLEAN,
    kabelanschluss            BOOLEAN,
    glasfaser                 BOOLEAN,

    -- Heating & energy
    heizungsart               VARCHAR(400),
    endenergiebedarf          DOUBLE PRECISION,
    energieausweistyp         VARCHAR(400),
    energieausweis_gueltig_bis DATE,
    energieausweis_baujahr    INTEGER,
    energietraeger            VARCHAR(400),
    energy_class              VARCHAR(10),

    -- Location
    lage                      VARCHAR(400),
    infrastruktur             TEXT,
    verkehr                   VARCHAR(400),
    autobahnauffahrt          INTEGER,
    haltestelle               INTEGER,

    -- Workflow
    status                    VARCHAR(50)  NOT NULL DEFAULT 'DRAFT',
    on_office_id              VARCHAR(400),

    created_at                TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at                TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
