-- V1__create_properties.sql
-- Mirrors com.realestate.v1.domain.Property

CREATE TABLE properties (
    id                   BIGSERIAL PRIMARY KEY,

    -- Agent / appointment
    termin               VARCHAR(400),
    immobilienberater    VARCHAR(400),
    herkunft             VARCHAR(400),

    -- Owner contact
    name1                VARCHAR(400),
    strasse              VARCHAR(400),
    hausnummer           VARCHAR(50),
    plz                  VARCHAR(20),
    ort                  VARCHAR(400),
    land                 VARCHAR(400),
    adresseobjekt        VARCHAR(400) GENERATED ALWAYS AS (
                             TRIM(COALESCE(strasse,'') || ' ' || COALESCE(hausnummer,'') || ', ' || COALESCE(plz,'') || ' ' || COALESCE(ort,''))
                         ) STORED,
    telefon1             VARCHAR(400),
    email                VARCHAR(400),
    anzahl_eigentuemer   INTEGER,
    verwaltung           VARCHAR(400),
    wurdedieimmobilie    VARCHAR(400),
    gewerbliche_nutzung  INTEGER,

    -- Pricing
    preisvorstellung     NUMERIC(12, 2),
    stellplatz           NUMERIC(12, 2),
    einbaukuche          NUMERIC(12, 2),
    hausgeld             NUMERIC(12, 2),

    -- Object type & basic facts
    objektart            VARCHAR(400),
    objekttyp            VARCHAR(400),
    baujahr              INTEGER,
    gesamtflache         DOUBLE PRECISION,
    anzahizimmer         DOUBLE PRECISION,
    nutzflache           DOUBLE PRECISION,
    teilbar_ab           DOUBLE PRECISION,
    denkmalschutz        VARCHAR(400),
    nutzungsart          VARCHAR(400),
    bezugmoglichab       VARCHAR(400),

    -- Construction
    bauweise             VARCHAR(400),
    aussenfassade        VARCHAR(400),
    warmedammung         VARCHAR(400),
    baustil              VARCHAR(400),
    unterkellert         VARCHAR(10),

    -- Condition
    zustand              VARCHAR(400),
    elektrikausbaujahr   INTEGER,

    -- Unit details
    balkonanzahl         INTEGER,
    fischalter           VARCHAR(400),
    etage                INTEGER,
    etagenzahigesamt     INTEGER,
    anzahiwohneinheiten  INTEGER,
    personenuafzug       VARCHAR(400),
    garage               VARCHAR(400),
    gemeinschaftliche    VARCHAR(400),
    erbbaurecht          VARCHAR(400),

    -- Heating & energy
    heizung              VARCHAR(400),
    warmwasserversorgung VARCHAR(400),
    energieausweis              VARCHAR(400),
    energieausweis_gueltig_bis  VARCHAR(400),
    baujahr_energieausweis      INTEGER,
    wesentlicher_energietraeger VARCHAR(400),
    energieeffizienzklasse      VARCHAR(10),

    -- Interior
    badmitfenster        VARCHAR(400),
    anzahlbadezimmer     INTEGER,
    wc                   VARCHAR(400),
    aussenstellplatz     VARCHAR(400),
    boden                VARCHAR(400),
    fenster              TEXT,
    innenturen           VARCHAR(400),
    kuchemitfenster      VARCHAR(400),
    wintergarten         INTEGER,
    warmwasser_enthalten INTEGER,

    -- Accessibility
    betreuteswohnen      VARCHAR(400),
    rollstuhlgerecht     VARCHAR(400),
    kabelanschluss       VARCHAR(400),
    glasfaser            VARCHAR(400),

    -- Location
    lage                 VARCHAR(400),
    infrastruktur        TEXT,
    verkehr              VARCHAR(400),
    autobahnauffahrt     INTEGER,
    haltestelle          INTEGER,
    absprachemitihnen    TEXT,

    -- Workflow
    status               VARCHAR(50)  NOT NULL DEFAULT 'DRAFT',
    on_office_id         VARCHAR(400),

    created_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
