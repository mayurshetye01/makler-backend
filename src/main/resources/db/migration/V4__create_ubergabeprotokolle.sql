-- V4__create_ubergabeprotokolle.sql
-- Standalone table for Übergabeprotokoll (handover protocol).
CREATE TABLE ubergabeprotokolle (
    id BIGSERIAL PRIMARY KEY,
    property_id BIGINT NOT NULL REFERENCES properties(id) ON DELETE RESTRICT,
    pdf_data BYTEA,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    recipient_email VARCHAR(400),
    immobilien_adresse VARCHAR(400),
    datum_ortstermin VARCHAR(400),
    uebergeber_name VARCHAR(400),
    verkaeufer_name VARCHAR(400),
    kaeufer_name VARCHAR(400),
    vertreter_name VARCHAR(400),
    zeugen VARCHAR(400),
    beanstandung_text TEXT,
    schlussel_verbleibt_bei VARCHAR(400),
    schlussel_keine_weiteren BOOLEAN,
    schlussel_kaufpreis_bezahlt BOOLEAN,
    schlussel_kaufpreis_nicht_bezahlt BOOLEAN,
    schlussel_verbleib_vereinbart BOOLEAN,
    zustand_vertraglich_ok BOOLEAN,
    zustand_beanstandung BOOLEAN,
    im_namen_des_eigentuemers BOOLEAN,
    an_den_kaeufer BOOLEAN,
    in_vertretung BOOLEAN,
    vorausvergutete_kosten_betrag NUMERIC(12, 2),
    iban_verkaeufer VARCHAR(50),
    gas_zahlernummer VARCHAR(50),
    gas_zahlerstand VARCHAR(50),
    wasser_zahlernummer VARCHAR(50),
    wasser_zahlerstand VARCHAR(50),
    strom_zahlernummer VARCHAR(50),
    strom_zahlerstand VARCHAR(50),
    vierter_zahler_zahlernummer VARCHAR(50),
    vierter_zahler_zahlerstand VARCHAR(50),
    datum_unterschrift VARCHAR(400)
);
CREATE INDEX idx_ubergabeprotokolle_property_id ON ubergabeprotokolle(property_id);
CREATE INDEX idx_ubergabeprotokolle_uebergeber_name ON ubergabeprotokolle(uebergeber_name);

