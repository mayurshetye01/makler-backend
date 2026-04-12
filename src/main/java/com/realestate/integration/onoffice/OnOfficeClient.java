package com.realestate.integration.onoffice;

import com.realestate.v1.domain.Property;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

/**
 * Client for the onOffice REST API (https://apidoc.onoffice.de).
 */
@Component
public class OnOfficeClient {

    private static final String ACTION_CREATE = "urn:onoffice-de-ns:smart:2.5:smartml:action:create";
    private static final String ACTION_GET    = "urn:onoffice-de-ns:smart:2.5:smartml:action:get";
    private static final String ACTION_MODIFY    = "urn:onoffice-de-ns:smart:2.5:smartml:action:modify";
    private static final String RESOURCE_ESTATE = "estate";
    private static final String RESOURCE_FIELDS = "fields";

    private final String apiKey;
    private final String apiSecret;
    private final String baseUrl;
    private final RestClient restClient;

    public OnOfficeClient(
            @Value("${onoffice.api.key:}") String apiKey,
            @Value("${onoffice.api.secret:}") String apiSecret,
            @Value("${onoffice.base-url}") String baseUrl) {
        this.apiKey     = apiKey;
        this.apiSecret  = apiSecret;
        this.baseUrl    = baseUrl;
        this.restClient = RestClient.create();
    }

    /**
     * Creates a new estate record in onOffice with Pending (unpublished) status.
     *
     * @return the onOffice estate ID
     * @throws OnOfficeException if the API call fails or credentials are not configured
     */
    public String createEstate(Property property) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new OnOfficeException("onOffice API key not configured");
        }

        long timestamp = Instant.now().getEpochSecond();
        String hmac = computeHmac(timestamp, RESOURCE_ESTATE, ACTION_CREATE);

        Map<String, Object> data = buildEstateData(property);

        // TODO : Remove this temporary change. It is only for convenience while testing
        Map<String, Object> action = new LinkedHashMap<>();
        action.put("actionid",    ACTION_MODIFY);
        action.put("resourceid",  "247");
        action.put("resourcetype", RESOURCE_ESTATE);
        action.put("identifier",  "");
        action.put("timestamp",   timestamp);
        action.put("hmac",        hmac);
        action.put("hmac_version", "2");
        action.put("parameters",  Map.of("data", data));

        Map<String, Object> requestBody = Map.of(
                "token",   apiKey,
                "request", Map.of("actions", List.of(action))
        );

        Map<String, Object> response = restClient.post()
                .uri(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return extractEstateId(response);
    }

    /**
     * Fetches field metadata (permitted values, labels, dependencies) from the
     * onOffice Fields API for the given estate field names.
     *
     * @param fieldNames list of onOffice estate field names (e.g. "objektart", "objekttyp")
     * @return raw response map containing field metadata with permittedvalues and dependencies
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getFieldsMeta(List<String> fieldNames) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new OnOfficeException("onOffice API key not configured");
        }

        long timestamp = Instant.now().getEpochSecond();
        String hmac = computeHmac(timestamp, RESOURCE_FIELDS, ACTION_GET);

        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("labels", true);
        parameters.put("language", "DEU");
        parameters.put("modules", List.of("estate"));
        if(fieldNames != null &&  !fieldNames.isEmpty())
            parameters.put("fieldList", fieldNames);
        parameters.put("showfielddependencies", false);

        Map<String, Object> action = new LinkedHashMap<>();
        action.put("actionid",     ACTION_GET);
        action.put("resourceid",   "");
        action.put("resourcetype", RESOURCE_FIELDS);
        action.put("identifier",   "");
        action.put("timestamp",    timestamp);
        action.put("hmac",         hmac);
        action.put("hmac_version", "2");
        action.put("parameters",   parameters);

        Map<String, Object> requestBody = Map.of(
                "token",   apiKey,
                "request", Map.of("actions", List.of(action))
        );

        Map<String, Object> response = restClient.post()
                .uri(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return extractFieldsData(response);
    }


    /**
     * Extracts the fields data from an onOffice fields API response.
     * Returns a map of fieldName → { type, permittedvalues, label, dependencies, ... }
     */
    @SuppressWarnings("unchecked")
    private Map<String, Object> extractFieldsData(Map<String, Object> response) {
        try {
            Map<String, Object> responseMap = (Map<String, Object>) response.get("response");
            List<Map<String, Object>> results = (List<Map<String, Object>>) responseMap.get("results");
            Map<String, Object> result = results.get(0);

            Map<String, Object> status = (Map<String, Object>) result.get("status");
            int errorCode = ((Number) status.get("errorcode")).intValue();
            if (errorCode != 0) {
                throw new OnOfficeException("onOffice Fields API error " + errorCode + ": " + status.get("message"));
            }

            Map<String, Object> data = (Map<String, Object>) result.get("data");
            List<Map<String, Object>> records = (List<Map<String, Object>>) data.get("records");

            // Merge all records' elements into a single map
            Map<String, Object> allFields = new LinkedHashMap<>();
            for (Map<String, Object> record : records) {
                Map<String, Object> elements = (Map<String, Object>) record.get("elements");
                if (elements != null) {
                    allFields.putAll(elements);
                }
            }
            return allFields;
        } catch (OnOfficeException e) {
            throw e;
        } catch (Exception e) {
            throw new OnOfficeException("Failed to parse onOffice fields response", e);
        }
    }

    private Map<String, Object> buildEstateData(Property property) {
        Map<String, Object> data = new LinkedHashMap<>();

        // ── Object type & usage ────────────────────────────────────────────
        putIfNotNull(data, "objektart",                  property.getObjektart());
        putIfNotNull(data, "nutzungsart",                property.getNutzungsart());

        // ── Address ────────────────────────────────────────────────────────
        putIfNotNull(data, "land",                       property.getLand());
        putIfNotNull(data, "strasse",                    property.getStrasse());
        putIfNotNull(data, "hausnummer",                 property.getHausnummer());
        putIfNotNull(data, "plz",                        property.getPlz());
        putIfNotNull(data, "ort",                        property.getOrt());
        putIfNotNull(data, "lage",                       property.getLage());

        // ── Areas & rooms ──────────────────────────────────────────────────
        putIfNotNull(data, "gesamtflaeche",              property.getGesamtflache());
        putIfNotNull(data, "nutzflaeche",                property.getNutzflache());
        putIfNotNull(data, "anzahl_zimmer",              property.getAnzahizimmer());
        putIfNotNull(data, "anzahl_badezimmer",          property.getAnzahlbadezimmer());
        putIfNotNull(data, "anzahl_balkone",             property.getBalkonanzahl());
        putIfNotNull(data, "anzahl_wohneinheiten",       property.getAnzahiwohneinheiten());
        putIfNotNull(data, "teilbar_ab",                 property.getTeilbarAb());

        // ── Building ───────────────────────────────────────────────────────
        putIfNotNull(data, "baujahr",                    property.getBaujahr());
        putIfNotNull(data, "etage",                      property.getEtage());
        putIfNotNull(data, "etagen_zahl",                property.getEtagenzahigesamt());
        putIfNotNull(data, "zustand",                    property.getZustand());
        putIfNotNull(data, "unterkellert",               property.getUnterkellert());
        putIfNotNull(data, "boden",                      property.getBoden());
        putIfNotNull(data, "denkmalgeschuetzt",          property.getDenkmalschutz());
        putIfNotNull(data, "wintergarten",               property.getWintergarten());

        // ── Pricing ────────────────────────────────────────────────────────
        putIfNotNull(data, "kaufpreis",                  property.getPreisvorstellung());
        putIfNotNull(data, "hausgeld",                   property.getHausgeld());

        // ── Energy ─────────────────────────────────────────────────────────
        putIfNotNull(data, "energieausweistyp",          property.getEnergieausweis());
        putIfNotNull(data, "energieausweis_gueltig_bis", property.getEnergieausweisGueltigBis());
        putIfNotNull(data, "energieausweisBaujahr",      property.getBaujahrEnergieausweis());
        putIfNotNull(data, "energietraeger",             property.getWesentlicherEnergietraeger());
        putIfNotNull(data, "energyClass",                property.getEnergieeffizienzklasse());
        putIfNotNull(data, "warmwasserEnthalten",        property.getWarmwasserEnthalten());

        // ── Usage ──────────────────────────────────────────────────────────
        putIfNotNull(data, "gewerbliche_nutzung",        property.getGewerblicheNutzung());

        // Pending status: estate is created but not yet published/active
        data.put("status", 2);   // Inactive status

        return data;
    }

    private void putIfNotNull(Map<String, Object> map, String key, Object value) {
        if (value != null) {
            map.put(key, value);
        }
    }

    /** HMAC-SHA256 of (timestamp + token + resourcetype + actionid), keyed with apiSecret, Base64-encoded. */
    private String computeHmac(long timestamp, String resourceType, String actionId) {
        try {
            String message = timestamp + apiKey + resourceType + actionId;
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(apiSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getEncoder().encodeToString(mac.doFinal(message.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new OnOfficeException("Failed to compute HMAC", e);
        }
    }

    /** Navigates response.results[0].data.records[0].id and validates errorcode == 0. */
    @SuppressWarnings("unchecked")
    private String extractEstateId(Map<String, Object> response) {
        try {
            Map<String, Object> responseMap = (Map<String, Object>) response.get("response");
            List<Map<String, Object>> results = (List<Map<String, Object>>) responseMap.get("results");
            Map<String, Object> result = results.get(0);

            Map<String, Object> status = (Map<String, Object>) result.get("status");
            int errorCode = ((Number) status.get("errorcode")).intValue();
            if (errorCode != 0) {
                throw new OnOfficeException("onOffice API error " + errorCode + ": " + status.get("message"));
            }

            Map<String, Object> data = (Map<String, Object>) result.get("data");
            List<Map<String, Object>> records = (List<Map<String, Object>>) data.get("records");
            Object id = records.get(0).get("id");
            return String.valueOf(id);
        } catch (OnOfficeException e) {
            throw e;
        } catch (Exception e) {
            throw new OnOfficeException("Failed to parse onOffice response", e);
        }
    }
}
