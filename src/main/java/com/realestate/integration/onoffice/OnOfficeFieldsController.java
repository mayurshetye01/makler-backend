package com.realestate.integration.onoffice;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Diagnostic endpoint to inspect onOffice field metadata (permitted values,
 * dependencies). Call GET /api/v1/debug/onoffice-fields to see the exact keys
 * your onOffice account accepts for every singleselect estate field.
 *
 * Use this output to keep the hardcoded frontend dropdown values in sync.
 */
@RestController
@RequestMapping("/api/v1/debug/onoffice-fields")
public class OnOfficeFieldsController {

    /** All singleselect fields currently sent in OnOfficeClient.buildEstateData(). */
    private static final List<String> SINGLESELECT_FIELDS = List.of();
    /*private static final List<String> SINGLESELECT_FIELDS = List.of(
            "objektart",
            "objekttyp",
            "nutzungsart",
            "land",
            "unterkellert",
            "energieausweis",
            "wesentlicheEnergietraeger",
            "energieeffizienzklasse"
    );*/

    private final OnOfficeClient onOfficeClient;

    public OnOfficeFieldsController(OnOfficeClient onOfficeClient) {
        this.onOfficeClient = onOfficeClient;
    }

    /**
     * Returns the raw onOffice field metadata for all singleselect estate fields.
     * Each field entry contains:
     *   - permittedvalues: { "key": "Label", ... }  — the only keys onOffice will accept
     *   - dependencies (if any): maps each value to its parent field value
     */
    @GetMapping
    public Map<String, Object> getFields() {
        return onOfficeClient.getFieldsMeta(SINGLESELECT_FIELDS);
    }
}

