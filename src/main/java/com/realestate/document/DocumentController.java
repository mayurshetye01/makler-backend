package com.realestate.document;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    /** Fill the PDF and send it to the buyer's email. */
    @PostMapping("/send")
    public ResponseEntity<DocumentResponse> send(@Valid @RequestBody DocumentRequest request) throws IOException {
        DocumentResponse response = documentService.sendDocument(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** List all sent documents. */
    @GetMapping
    public List<DocumentResponse> getAll() {
        return documentService.getAllDocuments();
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<String> handleNotFound(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<String> handleIo(IOException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("PDF-Fehler: " + ex.getMessage());
    }
}
