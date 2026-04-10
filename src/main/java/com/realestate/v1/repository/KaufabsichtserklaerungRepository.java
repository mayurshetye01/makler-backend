package com.realestate.v1.repository;

import com.realestate.v1.domain.Kaufabsichtserklaerung;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KaufabsichtserklaerungRepository extends JpaRepository<Kaufabsichtserklaerung, Long> {
    List<Kaufabsichtserklaerung> findByPropertyId(Long propertyId);
}

