package com.realestate.v1.service;

import com.realestate.v1.domain.DocumentFile;
import com.realestate.v1.domain.DocumentFolder;
import com.realestate.v1.domain.Property;
import com.realestate.v1.dto.CreateDocumentFolderRequest;
import com.realestate.v1.dto.DocumentFileDto;
import com.realestate.v1.dto.DocumentFolderDto;
import com.realestate.v1.dto.UpdateDocumentFolderRequest;
import com.realestate.v1.repository.DocumentFileRepository;
import com.realestate.v1.repository.DocumentFolderRepository;
import com.realestate.v1.repository.PropertyRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class DocumentFolderService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final DocumentFolderRepository folderRepository;
    private final DocumentFileRepository fileRepository;
    private final PropertyRepository propertyRepository;

    public DocumentFolderDto create(CreateDocumentFolderRequest request) {
        if (request.getPropertyId() != null) {
            requireProperty(request.getPropertyId());
        }

        DocumentFolder folder = DocumentFolder.builder()
                .propertyId(request.getPropertyId())
                .label(request.getLabel())
                .token(generateToken())
                .active(true)
                .build();

        folder = folderRepository.save(folder);
        return toDto(folder, List.of());
    }

    @Transactional(readOnly = true)
    public List<DocumentFolderDto> getAll(Long propertyId) {
        List<DocumentFolder> folders = propertyId != null
                ? folderRepository.findByPropertyId(propertyId)
                : folderRepository.findAll();
        return folders.stream().map(f -> toDto(f, fileRepository.findMetadataByFolderId(f.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public DocumentFolderDto get(Long id) {
        DocumentFolder folder = requireFolder(id);
        return toDto(folder, fileRepository.findMetadataByFolderId(id));
    }

    public DocumentFolderDto update(Long id, UpdateDocumentFolderRequest request) {
        DocumentFolder folder = requireFolder(id);
        if (request.getPropertyId() != null) {
            requireProperty(request.getPropertyId());
            folder.setPropertyId(request.getPropertyId());
        }
        if (request.getLabel() != null) {
            folder.setLabel(request.getLabel());
        }
        folder = folderRepository.save(folder);
        return toDto(folder, fileRepository.findMetadataByFolderId(id));
    }

    public DocumentFileDto uploadFile(Long folderId, MultipartFile file) throws IOException {
        requireFolder(folderId);

        DocumentFile entity = DocumentFile.builder()
                .folderId(folderId)
                .fileName(file.getOriginalFilename())
                .contentType(file.getContentType())
                .sizeBytes(file.getSize())
                .data(file.getBytes())
                .build();
        entity = fileRepository.save(entity);
        return toDto(entity);
    }

    public void deleteFile(Long folderId, Long fileId) {
        DocumentFile file = fileRepository.findByIdAndFolderId(fileId, folderId)
                .orElseThrow(() -> new EntityNotFoundException("Dokument nicht gefunden: " + fileId));
        fileRepository.delete(file);
    }

    public void delete(Long id) {
        requireFolder(id);
        fileRepository.deleteByFolderId(id);
        folderRepository.deleteById(id);
    }

    public DocumentFolderDto revoke(Long id) {
        DocumentFolder folder = requireFolder(id);
        folder.setActive(false);
        folder = folderRepository.save(folder);
        return toDto(folder, fileRepository.findMetadataByFolderId(id));
    }

    public DocumentFolderDto regenerate(Long id) {
        DocumentFolder folder = requireFolder(id);
        folder.setToken(generateToken());
        folder.setActive(true);
        folder = folderRepository.save(folder);
        return toDto(folder, fileRepository.findMetadataByFolderId(id));
    }

    private DocumentFolder requireFolder(Long id) {
        return folderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Dokumentenordner nicht gefunden: " + id));
    }

    private void requireProperty(Long propertyId) {
        if (!propertyRepository.existsById(propertyId)) {
            throw new EntityNotFoundException("Objekt nicht gefunden: " + propertyId);
        }
    }

    private String generateToken() {
        byte[] bytes = new byte[24];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private DocumentFolderDto toDto(DocumentFolder folder, List<DocumentFileDto> files) {
        String displayName = folder.getLabel();
        if (folder.getPropertyId() != null) {
            Property property = propertyRepository.findById(folder.getPropertyId()).orElse(null);
            if (property != null) {
                displayName = property.getAdresseobjekt();
            }
        }
        return DocumentFolderDto.builder()
                .id(folder.getId())
                .propertyId(folder.getPropertyId())
                .displayName(displayName)
                .label(folder.getLabel())
                .token(folder.getToken())
                .active(folder.isActive())
                .createdAt(folder.getCreatedAt())
                .files(files)
                .build();
    }

    private DocumentFileDto toDto(DocumentFile file) {
        return DocumentFileDto.builder()
                .id(file.getId())
                .fileName(file.getFileName())
                .contentType(file.getContentType())
                .sizeBytes(file.getSizeBytes())
                .uploadedAt(file.getUploadedAt())
                .build();
    }
}
