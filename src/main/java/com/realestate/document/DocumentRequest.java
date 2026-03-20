package com.realestate.document;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DocumentRequest(

        @NotNull(message = "Immobilien-ID ist erforderlich")
        Long propertyId,

        @NotBlank(message = "Käufername darf nicht leer sein")
        String buyerName,

        @NotBlank(message = "Käufer-E-Mail darf nicht leer sein")
        @Email(message = "Ungültige E-Mail-Adresse")
        String buyerEmail
) {}

