package com.realestate.integration.skribble;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Client for the Skribble e-signature API (https://api.skribble.com/v1).
 *
 * <p>Uses HTTP Basic authentication with the configured username and API key.
 * AES (Advanced Electronic Signature) quality is used — sufficient for a
 * Kaufabsichtserklärung under eIDAS / German law.
 *
 * <p>If no Skribble credentials are configured, calls are stubbed so the MVP
 * can be demonstrated without a live Skribble account.
 */
@Component
public class SkribbleClient {

    private static final Logger log = LoggerFactory.getLogger(SkribbleClient.class);

    private final String username;
    private final String apiKey;
    private final RestClient restClient;
    private final boolean configured;

    public SkribbleClient(
            @Value("${skribble.api.username:}") String username,
            @Value("${skribble.api.key:}") String apiKey,
            @Value("${skribble.base-url}") String baseUrl) {
        this.username = username;
        this.apiKey = apiKey;
        this.configured = !username.isBlank() && !apiKey.isBlank();

        String credentials = Base64.getEncoder()
                .encodeToString((username + ":" + apiKey).getBytes());

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Basic " + credentials)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /**
     * Creates a Skribble sign request for a single signer.
     *
     * @param title          title shown to the signer in the Skribble UI
     * @param documentBase64 base-64 encoded PDF bytes
     * @param signerEmail    e-mail address of the buyer / signer
     * @return the Skribble sign-request ID (used later for webhook correlation)
     * @throws SkribbleException if the API call fails
     */
    public String createSignatureRequest(String title, String documentBase64, String signerEmail) {
        if (!configured) {
            String stubId = "STUB-" + System.currentTimeMillis();
            log.warn("Skribble credentials not configured — returning stub ID: {}", stubId);
            return stubId;
        }

        // Skribble POST /sign-requests
        // Docs: https://api.skribble.com/v1/docs
        Map<String, Object> body = Map.of(
                "title", title,
                "content", documentBase64,
                "content_type", "pdf",
                "quality", "AES",
                "signatories", List.of(
                        Map.of(
                                "email_address", signerEmail,
                                "notify", true
                        )
                )
        );

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> response = restClient.post()
                    .uri("/sign-requests")
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            if (response == null || !response.containsKey("id")) {
                throw new SkribbleException("Skribble returned an unexpected response (missing 'id')");
            }

            String skribbleId = response.get("id").toString();
            log.info("Skribble sign request created: id={}, signer={}", skribbleId, signerEmail);
            return skribbleId;

        } catch (SkribbleException e) {
            throw e;
        } catch (Exception e) {
            throw new SkribbleException("Failed to create Skribble sign request: " + e.getMessage(), e);
        }
    }
}

