package com.realestate.integration.onoffice;

import com.realestate.v1.domain.Property;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Client for the onOffice REST API (https://apidoc.onoffice.de).
 *
 * <p>Currently <strong>stubbed</strong>: if no API key is configured the call is
 * skipped silently (PropertyService will leave the property as DRAFT). Once the
 * agent provides real credentials, replace the body of {@link #createEstate(Property)}
 * with a proper HMAC-signed RestClient call.
 */
@Component
public class OnOfficeClient {

    private final String apiKey;
    private final String apiSecret;
    private final String baseUrl;

    public OnOfficeClient(
            @Value("${onoffice.api.key:}") String apiKey,
            @Value("${onoffice.api.secret:}") String apiSecret,
            @Value("${onoffice.base-url}") String baseUrl) {
        this.apiKey = apiKey;
        this.apiSecret = apiSecret;
        this.baseUrl = baseUrl;
    }

    /**
     * Creates a new estate record in onOffice.
     *
     * @return the onOffice estate ID
     * @throws OnOfficeException if the API call fails or credentials are not configured
     */
    public String createEstate(Property property) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new OnOfficeException("onOffice API key not configured — skipping sync (STUB)");
        }

        // TODO: implement real HMAC-signed request once credentials are available.
        // Example request body structure (onOffice API v2):
        //
        // {
        //   "token": "<HMAC-SHA256 of timestamp+apiKey+actionId>",
        //   "request": {
        //     "actionid": "urn:onoffice-de-ns:smart:2.5:smartml:action:create",
        //     "resourceid": "",
        //     "resourcetype": "estate",
        //     "parameters": {
        //       "data": {
        //         "Adresse": "<address>",
        //         "wohnflaeche": <sizeSqm>,
        //         ...
        //       }
        //     }
        //   }
        // }
        throw new OnOfficeException("onOffice real integration not yet implemented");
    }
}

