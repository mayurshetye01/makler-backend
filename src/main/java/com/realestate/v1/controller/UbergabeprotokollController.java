package com.realestate.v1.controller;

import com.realestate.v1.dto.UbergabeprotokollDto;
import com.realestate.v1.service.UbergabeprotokollService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/ubergabeprotokolle")
public class UbergabeprotokollController {

    private final UbergabeprotokollService service;

    public UbergabeprotokollController(UbergabeprotokollService service) {
        this.service = service;
    }

    @PostMapping("/send")
    @ResponseStatus(HttpStatus.CREATED)
    public UbergabeprotokollDto send(@RequestBody UbergabeprotokollDto dto) throws IOException {
        return service.send(dto);
    }

    @GetMapping
    public List<UbergabeprotokollDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/by-property/{propertyId}")
    public List<UbergabeprotokollDto> getByProperty(@PathVariable Long propertyId) {
        return service.getByProperty(propertyId);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> getPdf(@PathVariable Long id) {
        byte[] pdf = service.getPdfData(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"ubergabeprotokoll-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}

