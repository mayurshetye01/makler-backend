package com.realestate.v1.controller;

import com.realestate.v1.dto.MaklerVertragDto;
import com.realestate.v1.service.MaklerVertragService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/maklervertraege")
public class MaklerVertragController {

    private final MaklerVertragService service;

    public MaklerVertragController(MaklerVertragService service) {
        this.service = service;
    }

    /** Send a Maklervertrag to the seller for signature. */
    @PostMapping("/send")
    @ResponseStatus(HttpStatus.CREATED)
    public MaklerVertragDto send(@RequestBody MaklerVertragDto dto) throws IOException {
        return service.sendVertrag(dto);
    }

    @GetMapping
    public List<MaklerVertragDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/by-property/{propertyId}")
    public List<MaklerVertragDto> getByProperty(@PathVariable Long propertyId) {
        return service.getByProperty(propertyId);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> getPdf(@PathVariable Long id) {
        byte[] pdf = service.getPdfData(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"maklervertrag-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
