package com.realestate.integration.skribble;

import com.realestate.vertrag.MaklerVertrag;
import com.realestate.vertrag.MaklerVertragRepository;
import com.realestate.vertrag.VertragStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

/**
 * Receives webhook callbacks from Skribble when a Maklervertrag is signed or declined.
 *
 * Note: Kaufabsichtserklärung (Document) does NOT use Skribble — it is filled locally
 * and sent directly via email. Only MaklerVertrag uses Skribble for digital signature.
 */
@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final MaklerVertragRepository vertragRepository;

    public WebhookController(MaklerVertragRepository vertragRepository) {
        this.vertragRepository = vertragRepository;
    }

    @PostMapping("/skribble")
    public ResponseEntity<Void> handleSkribbleEvent(@RequestBody Map<String, Object> payload) {
        log.info("Skribble webhook received: {}", payload);

        String event = (String) payload.get("event");
        String skribbleDocumentId = (String) payload.get("sign_request_id");

        if (event == null || skribbleDocumentId == null) {
            log.warn("Skribble webhook missing 'event' or 'sign_request_id' — ignoring");
            return ResponseEntity.badRequest().build();
        }

        boolean handled = tryUpdateVertrag(event, skribbleDocumentId);

        if (!handled) {
            log.warn("No Maklervertrag found for skribbleDocumentId={}", skribbleDocumentId);
        }

        // Always return 200 so Skribble does not keep retrying
        return ResponseEntity.ok().build();
    }

    // ── helpers ───────────────────────────────────────────────────────────

    private boolean tryUpdateVertrag(String event, String skribbleDocumentId) {
        Optional<MaklerVertrag> vertragOpt = vertragRepository.findBySkribbleDocumentId(skribbleDocumentId);
        if (vertragOpt.isEmpty()) return false;

        MaklerVertrag vertrag = vertragOpt.get();
        VertragStatus newStatus = mapToVertragStatus(event);
        if (newStatus != null) {
            vertrag.setStatus(newStatus);
            vertragRepository.save(vertrag);
            log.info("Maklervertrag id={} status → {} (skribbleId={})",
                    vertrag.getId(), newStatus, skribbleDocumentId);
        }
        return true;
    }

    private VertragStatus mapToVertragStatus(String event) {
        return switch (event) {
            case "document_signed"   -> VertragStatus.SIGNED;
            case "document_declined" -> VertragStatus.DECLINED;
            default -> { log.info("Unhandled Skribble event '{}' for MaklerVertrag", event); yield null; }
        };
    }
}
