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
        VertragStatus status,
        Instant createdAt
) {}
