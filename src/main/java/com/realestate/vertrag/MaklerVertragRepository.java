package com.realestate.vertrag;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MaklerVertragRepository extends JpaRepository<MaklerVertrag, Long> {
    List<MaklerVertrag> findByPropertyId(Long propertyId);
    Optional<MaklerVertrag> findBySkribbleDocumentId(String skribbleDocumentId);
}

