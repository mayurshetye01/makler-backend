package com.realestate.v1.repository;

import com.realestate.v1.domain.Document;
import org.springframework.data.jpa.repository.JpaRepository;


public interface DocumentRepository extends JpaRepository<Document, Long> {
}

