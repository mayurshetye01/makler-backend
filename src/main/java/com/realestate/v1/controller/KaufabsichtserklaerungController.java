package com.realestate.v1.controller;

import com.realestate.v1.dto.KaufabsichtserklaerungDto;
import com.realestate.v1.service.KaufabsichtserklaerungService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/kaufabsichtserklaerungen")
public class KaufabsichtserklaerungController {

    private final KaufabsichtserklaerungService service;

    public KaufabsichtserklaerungController(KaufabsichtserklaerungService service) {
        this.service = service;
    }

    @PostMapping("/send")
    @ResponseStatus(HttpStatus.CREATED)
    public KaufabsichtserklaerungDto send(@RequestBody KaufabsichtserklaerungDto dto) throws IOException {
        return service.send(dto);
    }

    @GetMapping
    public List<KaufabsichtserklaerungDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/by-property/{propertyId}")
    public List<KaufabsichtserklaerungDto> getByProperty(@PathVariable Long propertyId) {
        return service.getByProperty(propertyId);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> getPdf(@PathVariable Long id) {
        byte[] pdf = service.getPdfData(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"kaufabsichtserklaerung-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}

