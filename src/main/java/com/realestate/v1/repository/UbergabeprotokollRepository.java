package com.realestate.v1.repository;

import com.realestate.v1.domain.Ubergabeprotokoll;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UbergabeprotokollRepository extends JpaRepository<Ubergabeprotokoll, Long> {
    List<Ubergabeprotokoll> findByPropertyId(Long propertyId);
}

