package com.realestate.integration.onoffice;

import com.realestate.v1.domain.Property;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
            @Value("${onoffice.base-url}") String baseUrl,
            RestClient.Builder restClientBuilder) {
        this.apiKey     = apiKey;
        this.apiSecret  = apiSecret;
        this.baseUrl    = baseUrl;
        // Use the Spring Boot auto-configured builder so that the shared
        // ObjectMapper (with write-dates-as-timestamps=false, JavaTimeModule, etc.)
        // is applied — RestClient.create() would produce a bare, unconfigured client.
        this.restClient = restClientBuilder.build();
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

        Map<String, Object> action = new LinkedHashMap<>();
        action.put("actionid",    ACTION_CREATE);
        action.put("resourceid",  "");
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

    private Map<String, Object> buildEstateData(Property property) {
        Map<String, Object> data = new LinkedHashMap<>();

        // ── Object type & usage ────────────────────────────────────────────
        putIfNotNull(data, "objektart",                  property.getObjektart());
        putIfNotNull(data, "nutzungsart",                property.getNutzungsart());
        putIfNotNull(data, "gewerbliche_nutzung",        property.getGewerblicheNutzung());
        putIfNotNull(data, "denkmalgeschuetzt",          property.getDenkmalgeschuetzt());
        putIfNotNull(data, "immobilienherkunft",         property.getImmobilienherkunft());
        putIfNotNull(data, "verfuegbar_ab",              property.getVerfuegbarAb());

        // ── Address ────────────────────────────────────────────────────────
        putIfNotNull(data, "land",                       property.getLand());
        putIfNotNull(data, "strasse",                    property.getStrasse());
        putIfNotNull(data, "hausnummer",                 property.getHausnummer());
        putIfNotNull(data, "plz",                        property.getPlz());
        putIfNotNull(data, "ort",                        property.getOrt());
        putIfNotNull(data, "lage",                       property.getLage());

        // ── Areas & dimensions ─────────────────────────────────────────────
        putIfNotNull(data, "gesamtflaeche",              property.getGesamtflaeche());
        putIfNotNull(data, "wohnflaeche",                property.getWohnflaeche());
        putIfNotNull(data, "nutzflaeche",                property.getNutzflaeche());
        putIfNotNull(data, "anzahl_zimmer",              property.getAnzahlZimmer());
        putIfNotNull(data, "anzahl_schlafzimmer",        property.getAnzahlSchlafzimmer());
        putIfNotNull(data, "anzahl_badezimmer",          property.getAnzahlBadezimmer());
        putIfNotNull(data, "anzahl_sep_wc",              property.getAnzahlSepWc());
        putIfNotNull(data, "anzahl_balkone",             property.getAnzahlBalkone());
        putIfNotNull(data, "anzahl_terrassen",           property.getAnzahlTerrassen());
        putIfNotNull(data, "anzahl_wohneinheiten",       property.getAnzahlWohneinheiten());
        putIfNotNull(data, "teilbar_ab",                 property.getTeilbarAb());
        putIfNotNull(data, "etage",                      property.getEtage());
        putIfNotNull(data, "etagen_zahl",                property.getEtagenZahl());

        // ── Building & condition ────────────────────────────────────────────
        putIfNotNull(data, "baujahr",                    property.getBaujahr());
        putIfNotNull(data, "zustand",                    property.getZustand());
        putIfNotNull(data, "unterkellert",               property.getUnterkellert());
        putIfNotNull(data, "boden",                      property.getBoden());
        putIfNotNull(data, "wintergarten",               property.getWintergarten());

        // ── Unit features ──────────────────────────────────────────────────
        putIfNotNull(data, "fahrstuhl",                  toListOrNull(property.getFahrstuhl()));
        putIfNotNull(data, "kabel_sat_tv",               property.getKabelSatTv());
        // balkon/terrasse derived from count — if count is known, set presence flag accordingly
        if (property.getAnzahlBalkone() != null) {
            data.put("balkon", property.getAnzahlBalkone() > 0);
        }
        if (property.getAnzahlTerrassen() != null) {
            data.put("terrasse", property.getAnzahlTerrassen() > 0);
        }
        putIfNotNull(data, "sauna",                      property.getSauna());
        putIfNotNull(data, "kamin",                      property.getKamin());

        // ── Pricing ────────────────────────────────────────────────────────
        putIfNotNull(data, "kaufpreis",                  property.getKaufpreis());
        putIfNotNull(data, "hausgeld",                   property.getHausgeld());

        // ── Heating & energy ───────────────────────────────────────────────
        putIfNotNull(data, "heizungsart",                toListOrNull(property.getHeizungsart()));
        putIfNotNull(data, "endenergiebedarf",           property.getEndenergiebedarf());
        putIfNotNull(data, "energieausweistyp",          property.getEnergieausweistyp());
        putIfNotNull(data, "energieausweis_gueltig_bis", property.getEnergieausweisGueltigBis());
        putIfNotNull(data, "energieausweisBaujahr",      property.getEnergieausweisBaujahr());
        putIfNotNull(data, "energietraeger",             property.getEnergietraeger());
        putIfNotNull(data, "energyClass",                property.getEnergyClass());
        putIfNotNull(data, "warmwasserEnthalten",        property.getWarmwasserEnthalten());


        // Pending status: estate is created but set to Inactive
        data.put("status", "2");    //                 "1": "Aktiv", "0": "Archiviert", "2": "Inaktiv"
        data.put("status2", "status2obj_inaktiv");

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

    public void getFieldConfigurations() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new OnOfficeException("onOffice API key not configured");
        }

        long timestamp = Instant.now().getEpochSecond();
        String hmac = computeHmac(timestamp, RESOURCE_FIELDS, ACTION_GET);

        Map<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("modules", List.of(RESOURCE_ESTATE));
        parameters.put("labels", true);
        parameters.put("language", "DEU");
        parameters.put("showFieldMeasureFormat", true);

        Map<String, Object> action = new LinkedHashMap<>();
        action.put("actionid",    ACTION_GET);
        action.put("resourceid",   "");
        action.put("resourcetype", RESOURCE_FIELDS);
        action.put("timestamp",   timestamp);
        action.put("hmac",        hmac);
        action.put("hmac_version", "2");
        action.put("parameters",  parameters);

        Map<String, Object> requestBody = Map.of(
                "token",   apiKey,
                "request", Map.of("actions", List.of(action))
        );

        ResponseEntity<String> response = restClient.post()
                .uri(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .toEntity(String.class);

        System.out.println(response.getBody());
    }

    private Object toListOrNull(String value) {
            return value != null ? List.of(value) : null;
    }
}
