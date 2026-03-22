package com.realestate.v1.repository;

import com.realestate.v1.domain.MaklerVertrag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaklerVertragRepository extends JpaRepository<MaklerVertrag, Long> {
    List<MaklerVertrag> findByPropertyId(Long propertyId);
}

