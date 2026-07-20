package com.realestate.v1.controller;

import com.realestate.v1.domain.DocumentFile;
import com.realestate.v1.dto.PublicShareDto;
import com.realestate.v1.service.PublicShareService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/public/share")
public class PublicShareController {

    private static final String NOINDEX = "noindex";

    private final PublicShareService service;

    public PublicShareController(PublicShareService service) {
        this.service = service;
    }

    @GetMapping("/{token}")
    public ResponseEntity<PublicShareDto> getShare(@PathVariable String token) {
        return ResponseEntity.ok()
                .header("X-Robots-Tag", NOINDEX)
                .body(service.getShare(token));
    }

    @GetMapping("/{token}/documents/{fileId}")
    public ResponseEntity<byte[]> getFile(@PathVariable String token, @PathVariable Long fileId) {
        DocumentFile file = service.getFile(token, fileId);
        MediaType contentType = file.getContentType() != null
                ? MediaType.parseMediaType(file.getContentType())
                : MediaType.APPLICATION_OCTET_STREAM;
        return ResponseEntity.ok()
                .header("X-Robots-Tag", NOINDEX)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFileName() + "\"")
                .contentType(contentType)
                .body(file.getData());
    }
}
