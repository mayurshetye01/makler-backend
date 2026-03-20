package com.realestate.integration.skribble;

import com.realestate.document.Document;
import com.realestate.document.DocumentRepository;
import com.realestate.document.SignatureStatus;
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
 * Receives webhook callbacks from Skribble when a document is signed or declined.
 *
 * Handles both:
 *  - Kaufabsichtserklärung (Document entity)
 *  - Maklervertrag (MaklerVertrag entity)
 *
 * For local MVP testing, expose via ngrok:
 *   ngrok http 8080
 * Then configure: https://<ngrok-id>.ngrok.io/api/webhooks/skribble in Skribble dashboard.
 *
 * Expected Skribble JSON payload:
 * {
 *   "event": "document_signed" | "document_declined",
 *   "sign_request_id": "..."
 * }
 */
@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final DocumentRepository documentRepository;
    private final MaklerVertragRepository vertragRepository;

    public WebhookController(DocumentRepository documentRepository,
                              MaklerVertragRepository vertragRepository) {
        this.documentRepository = documentRepository;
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

        boolean handled = tryUpdateDocument(event, skribbleDocumentId)
                       || tryUpdateVertrag(event, skribbleDocumentId);

        if (!handled) {
            log.warn("No document or Maklervertrag found for skribbleDocumentId={}", skribbleDocumentId);
        }

        // Always return 200 so Skribble does not keep retrying
        return ResponseEntity.ok().build();
    }

    // ── helpers ───────────────────────────────────────────────────────────

    private boolean tryUpdateDocument(String event, String skribbleDocumentId) {
        Optional<Document> docOpt = documentRepository.findBySkribbleDocumentId(skribbleDocumentId);
        if (docOpt.isEmpty()) return false;

        Document doc = docOpt.get();
        SignatureStatus newStatus = mapToSignatureStatus(event);
        if (newStatus != null) {
            doc.setStatus(newStatus);
            documentRepository.save(doc);
            log.info("Kaufabsichtserklärung id={} status → {} (skribbleId={})",
                    doc.getId(), newStatus, skribbleDocumentId);
        }
        return true;
    }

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

    private SignatureStatus mapToSignatureStatus(String event) {
        return switch (event) {
            case "document_signed"   -> SignatureStatus.SIGNED;
            case "document_declined" -> SignatureStatus.DECLINED;
            default -> { log.info("Unhandled Skribble event '{}' for Document", event); yield null; }
        };
    }

    private VertragStatus mapToVertragStatus(String event) {
        return switch (event) {
            case "document_signed"   -> VertragStatus.SIGNED;
            case "document_declined" -> VertragStatus.DECLINED;
            default -> { log.info("Unhandled Skribble event '{}' for MaklerVertrag", event); yield null; }
        };
    }
}
