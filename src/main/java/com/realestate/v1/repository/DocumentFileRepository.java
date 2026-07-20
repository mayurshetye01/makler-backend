package com.realestate.v1.repository;

import com.realestate.v1.domain.DocumentFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentFileRepository extends JpaRepository<DocumentFile, Long> {
    List<DocumentFile> findByFolderId(Long folderId);
    Optional<DocumentFile> findByIdAndFolderId(Long id, Long folderId);
}
