package com.realestate.vertrag;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/vertraege")
public class MaklerVertragController {

    private final MaklerVertragService service;

    public MaklerVertragController(MaklerVertragService service) {
        this.service = service;
    }

    /** Send a Maklervertrag to the seller for e-signature via Skribble. */
    @PostMapping("/send")
    public ResponseEntity<MaklerVertragResponse> send(@Valid @RequestBody MaklerVertragRequest request)
            throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.sendVertrag(request));
    }

    @GetMapping
    public List<MaklerVertragResponse> getAll() {
        return service.getAll();
    }

    @GetMapping("/by-property/{propertyId}")
    public List<MaklerVertragResponse> getByProperty(@PathVariable Long propertyId) {
        return service.getByProperty(propertyId);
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

