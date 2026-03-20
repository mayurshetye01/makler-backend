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
    private final DocumentRepository documentRepository;

    public DocumentController(DocumentService documentService, DocumentRepository documentRepository) {
        this.documentService = documentService;
        this.documentRepository = documentRepository;
    }

    /** Send a Kaufabsichtserklärung to a buyer for e-signature via Skribble. */
    @PostMapping("/send")
    public ResponseEntity<DocumentResponse> send(@Valid @RequestBody DocumentRequest request) throws IOException {
        DocumentResponse response = documentService.sendDocument(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /** List all documents (useful for checking signature status). */
    @GetMapping
    public List<DocumentResponse> getAll() {
        return documentRepository.findAll()
                .stream()
                .map(DocumentResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentResponse> getOne(@PathVariable Long id) {
        return documentRepository.findById(id)
                .map(DocumentResponse::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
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

