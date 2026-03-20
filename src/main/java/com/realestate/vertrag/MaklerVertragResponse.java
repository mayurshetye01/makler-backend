package com.realestate.vertrag;

import java.time.Instant;

public record MaklerVertragResponse(
        Long id,
        Long propertyId,
        String propertyAddress,
        String vor,
        String strasse,
        String postleitzahl,
        String ort,
        String legitimationsdokument,
        String geburtsdatum,
        String staatsangehorigkeit,
        String objektart,
        String grandbuch,
        String hausnummer,
        String angestrebter,
        String vertragslaufzeit,
        String zusatzliche,
        String anmerkungen,
        String ortdatum,
        String email,
        String bestelltam,
        String namedesverbrauchers,
        String anschriftdesverbrauchers,
        String eintragung,
        String berufshaftpflichtversicherung,
        String skribbleDocumentId,
        VertragStatus status,
        Instant createdAt
) {
    public static MaklerVertragResponse from(MaklerVertrag v) {
        return new MaklerVertragResponse(
                v.getId(),
                v.getProperty().getId(),
                v.getProperty().getAdresseobjekt(),
                v.getVor(),
                v.getStrasse(),
                v.getPostleitzahl(),
                v.getOrt(),
                v.getLegitimationsdokument(),
                v.getGeburtsdatum(),
                v.getStaatsangehorigkeit(),
                v.getObjektart(),
                v.getGrandbuch(),
                v.getHausnummer(),
                v.getAngestrebter(),
                v.getVertragslaufzeit(),
                v.getZusatzliche(),
                v.getAnmerkungen(),
                v.getOrtdatum(),
                v.getEmail(),
                v.getBestelltam(),
                v.getNamedesverbrauchers(),
                v.getAnschriftdesverbrauchers(),
                v.getEintragung(),
                v.getBerufshaftpflichtversicherung(),
                v.getSkribbleDocumentId(),
                v.getStatus(),
                v.getCreatedAt()
        );
    }
}

