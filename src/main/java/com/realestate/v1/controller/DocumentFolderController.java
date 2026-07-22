package com.realestate.v1.controller;

import com.realestate.v1.dto.CreateDocumentFolderRequest;
import com.realestate.v1.dto.DocumentFileDto;
import com.realestate.v1.dto.DocumentFolderDto;
import com.realestate.v1.dto.UpdateDocumentFolderRequest;
import com.realestate.v1.service.DocumentFolderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/document-folders")
public class DocumentFolderController {

    private final DocumentFolderService documentFolderService;

    public DocumentFolderController(DocumentFolderService documentFolderService) {
        this.documentFolderService = documentFolderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentFolderDto create(@RequestBody CreateDocumentFolderRequest request) {
        return documentFolderService.create(request);
    }

    @GetMapping
    public List<DocumentFolderDto> getAll(@RequestParam(required = false) Long propertyId) {
        return documentFolderService.getAll(propertyId);
    }

    @GetMapping("/{id}")
    public DocumentFolderDto get(@PathVariable Long id) {
        return documentFolderService.get(id);
    }

    @PatchMapping("/{id}")
    public DocumentFolderDto update(@PathVariable Long id, @RequestBody UpdateDocumentFolderRequest request) {
        return documentFolderService.update(id, request);
    }

    @PostMapping("/{id}/documents")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentFileDto uploadFile(@PathVariable Long id, @RequestParam MultipartFile file) throws IOException {
        return documentFolderService.uploadFile(id, file);
    }

    @DeleteMapping("/{id}/documents/{fileId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFile(@PathVariable Long id, @PathVariable Long fileId) {
        documentFolderService.deleteFile(id, fileId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        documentFolderService.delete(id);
    }

    @PostMapping("/{id}/revoke")
    public DocumentFolderDto revoke(@PathVariable Long id) {
        return documentFolderService.revoke(id);
    }

    @PostMapping("/{id}/regenerate")
    public DocumentFolderDto regenerate(@PathVariable Long id) {
        return documentFolderService.regenerate(id);
    }
}
