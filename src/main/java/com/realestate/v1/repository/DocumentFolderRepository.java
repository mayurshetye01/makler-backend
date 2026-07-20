package com.realestate.v1.repository;

import com.realestate.v1.domain.DocumentFolder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentFolderRepository extends JpaRepository<DocumentFolder, Long> {
    Optional<DocumentFolder> findByToken(String token);
    List<DocumentFolder> findByPropertyId(Long propertyId);
}
