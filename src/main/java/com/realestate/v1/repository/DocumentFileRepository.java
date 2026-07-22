package com.realestate.v1.repository;

import com.realestate.v1.domain.DocumentFile;
import com.realestate.v1.dto.DocumentFileDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface DocumentFileRepository extends JpaRepository<DocumentFile, Long> {
    Optional<DocumentFile> findByIdAndFolderId(Long id, Long folderId);
    void deleteByFolderId(Long folderId);

    // Avoid loading the data field to prevent OutOfMemory issues
    @Query("SELECT new com.realestate.v1.dto.DocumentFileDto(f.id, f.fileName, f.contentType, f.sizeBytes, f.uploadedAt) "
            + "FROM DocumentFile f WHERE f.folderId = :folderId")
    List<DocumentFileDto> findMetadataByFolderId(@Param("folderId") Long folderId);
}
