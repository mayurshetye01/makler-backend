package com.realestate.v1.service;

import com.realestate.v1.domain.DocumentFile;
import com.realestate.v1.domain.DocumentFolder;
import com.realestate.v1.domain.Property;
import com.realestate.v1.dto.DocumentFileDto;
import com.realestate.v1.dto.PublicShareDto;
import com.realestate.v1.repository.DocumentFileRepository;
import com.realestate.v1.repository.DocumentFolderRepository;
import com.realestate.v1.repository.PropertyRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PublicShareService {

    private final DocumentFolderRepository folderRepository;
    private final DocumentFileRepository fileRepository;
    private final PropertyRepository propertyRepository;

    public PublicShareDto getShare(String token) {
        DocumentFolder folder = requireActiveFolder(token);

        String displayName = folder.getLabel();
        if (folder.getPropertyId() != null) {
            Property property = propertyRepository.findById(folder.getPropertyId()).orElse(null);
            if (property != null) {
                displayName = property.getAdresseobjekt();
            }
        }

        return PublicShareDto.builder()
                .displayName(displayName)
                .files(fileRepository.findByFolderId(folder.getId()).stream().map(f -> DocumentFileDto.builder()
                        .id(f.getId())
                        .fileName(f.getFileName())
                        .contentType(f.getContentType())
                        .sizeBytes(f.getSizeBytes())
                        .uploadedAt(f.getUploadedAt())
                        .build()).toList())
                .build();
    }

    public DocumentFile getFile(String token, Long fileId) {
        DocumentFolder folder = requireActiveFolder(token);
        return fileRepository.findByIdAndFolderId(fileId, folder.getId())
                .orElseThrow(() -> new EntityNotFoundException("Dokument nicht gefunden"));
    }

    private DocumentFolder requireActiveFolder(String token) {
        DocumentFolder folder = folderRepository.findByToken(token)
                .orElseThrow(() -> new EntityNotFoundException("Link ungültig"));
        if (!folder.isActive()) {
            throw new EntityNotFoundException("Link ungültig");
        }
        return folder;
    }
}
