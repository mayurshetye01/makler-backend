package com.realestate.property;

import com.realestate.integration.onoffice.OnOfficeClient;
import com.realestate.integration.onoffice.OnOfficeException;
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

    /**
     * Saves the property to Postgres first (DB-first pattern).
     * Then attempts to sync to onOffice. If onOffice is unavailable the
     * property remains as DRAFT and can be retried via {@link #syncToOnOffice(Long)}.
     */
    public PropertyResponse createProperty(PropertyRequest request) {
        Property property = propertyMapper.toEntity(request);
        property = propertyRepository.save(property);
        log.info("Property saved locally with id={}, status=DRAFT", property.getId());

        property = attemptOnOfficeSync(property);
        return propertyMapper.toResponse(property);
    }

    @Transactional(readOnly = true)
    public List<PropertyResponse> getAllProperties() {
        return propertyRepository.findAll().stream()
                .map(propertyMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PropertyResponse getProperty(Long id) {
        return propertyMapper.toResponse(findById(id));
    }

    public PropertyResponse updateProperty(Long id, PropertyRequest request) {
        Property property = findById(id);
        propertyMapper.updateEntity(request, property);
        property = propertyRepository.save(property);
        log.info("Property id={} updated locally", property.getId());
        return propertyMapper.toResponse(property);
    }

    public PropertyResponse syncToOnOffice(Long id) {
        Property property = findById(id);
        property = attemptOnOfficeSync(property);
        return propertyMapper.toResponse(property);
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
            log.warn("onOffice sync failed for property id={}: {}. Property stays as DRAFT.", property.getId(), e.getMessage());
        }
        return property;
    }
}
