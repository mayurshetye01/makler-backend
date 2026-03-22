package com.realestate.v1.controller;

import com.realestate.v1.dto.DocumentDto;
import com.realestate.v1.service.DocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    /** Fill the PDF and send it to the buyer's email. */
    @PostMapping("/send")
    public ResponseEntity<DocumentDto> send(@RequestBody DocumentDto dto) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(documentService.sendDocument(dto));
    }

    /** List all sent documents. */
    @GetMapping
    public List<DocumentDto> getAll() {
        return documentService.getAllDocuments();
    }
}
