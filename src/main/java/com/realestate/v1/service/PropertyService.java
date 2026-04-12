package com.realestate.v1.service;

import com.realestate.integration.onoffice.OnOfficeClient;
import com.realestate.integration.onoffice.OnOfficeException;
import com.realestate.v1.enums.PropertyStatus;
import com.realestate.v1.domain.Property;
import com.realestate.v1.dto.PropertyDto;
import com.realestate.v1.mapper.PropertyMapper;
import com.realestate.v1.repository.PropertyRepository;
import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PropertyService {

    private static final Logger log = LoggerFactory.getLogger(PropertyService.class);

    private final PropertyRepository propertyRepository;
    private final PropertyMapper propertyMapper;
    private final OnOfficeClient onOfficeClient;

    public PropertyService(PropertyRepository propertyRepository,
                           PropertyMapper propertyMapper,
                           OnOfficeClient onOfficeClient) {
        this.propertyRepository = propertyRepository;
        this.propertyMapper     = propertyMapper;
        this.onOfficeClient     = onOfficeClient;
    }

    public PropertyDto createProperty(PropertyDto dto) {
        Property property = propertyMapper.toEntity(dto);
        property.setStatus(PropertyStatus.DRAFT);
        property = propertyRepository.save(property);
        log.info("Property saved locally with id={}", property.getId());
        return propertyMapper.toDto(property);
    }

    @Transactional(readOnly = true)
    public List<PropertyDto> getAllProperties() {
        return propertyRepository.findAll().stream()
                .map(propertyMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public PropertyDto getProperty(Long id) {
        return propertyMapper.toDto(findById(id));
    }

    public PropertyDto updateProperty(Long id, PropertyDto dto) {
        Property property = findById(id);
        propertyMapper.updateEntity(dto, property);
        property = propertyRepository.save(property);
        log.info("Property id={} updated", property.getId());
        return propertyMapper.toDto(property);
    }

    public PropertyDto syncToOnOffice(Long id) {
        Property property = findById(id);
        // TODO: Uncomment after testing
        /*if(!PropertyStatus.DRAFT.equals(property.getStatus())) {
            throw new OnOfficeException("Only properties with status DRAFT can be synced. Current status: " + property.getStatus());
        }*/
        return propertyMapper.toDto(attemptOnOfficeSync(property));
    }

    public void deleteProperty(Long id) {
        Property property = findById(id);
        propertyRepository.delete(property);
        log.info("Property id={} deleted", id);
    }

    // ── helpers ───────────────────────────────────────────────────────────

    private Property findById(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Immobilie nicht gefunden: " + id));
    }

    private Property attemptOnOfficeSync(Property property) {
        try {
            String onOfficeId = onOfficeClient.createEstate(property);
            property.setOnOfficeId(onOfficeId);
            property.setStatus(PropertyStatus.SYNCED_TO_ONOFFICE);
            property = propertyRepository.save(property);
            log.info("Property id={} synced to onOffice, onOfficeId={}", property.getId(), onOfficeId);
        } catch (OnOfficeException e) {
            log.warn("onOffice sync failed for property id={}: {}. Stays DRAFT.", property.getId(), e.getMessage());
        }
        return property;
    }
}
