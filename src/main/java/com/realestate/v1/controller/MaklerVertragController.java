package com.realestate.v1.controller;

import com.realestate.v1.dto.MaklerVertragDto;
import com.realestate.v1.service.MaklerVertragService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/vertraege")
public class MaklerVertragController {

    private final MaklerVertragService service;

    public MaklerVertragController(MaklerVertragService service) {
        this.service = service;
    }

    /** Send a Maklervertrag to the seller for e-signature via Skribble. */
    @PostMapping("/send")
    public ResponseEntity<MaklerVertragDto> send(@RequestBody MaklerVertragDto dto) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.sendVertrag(dto));
    }

    @GetMapping
    public List<MaklerVertragDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/by-property/{propertyId}")
    public List<MaklerVertragDto> getByProperty(@PathVariable Long propertyId) {
        return service.getByProperty(propertyId);
    }
}
