package com.realestate.v1.mapper;

import com.realestate.v1.domain.Property;
import com.realestate.v1.dto.PropertyDto;
import com.realestate.v1.enums.PropertyStatus;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class PropertyMapper {

    private final ModelMapper mm;

    public PropertyMapper(ModelMapper mm) {
        this.mm = mm;
    }

    /** Map a PropertyDto (inbound) onto a new Property entity. */
    public Property toEntity(PropertyDto dto) {
        return mm.map(dto, Property.class);
    }

    /**
     * Apply a PropertyDto onto an existing Property entity (for updates).
     * Server-assigned fields (id, status, onOfficeId, createdAt, updatedAt)
     * are preserved from the loaded entity — the client must not overwrite them.
     */
    public void updateEntity(PropertyDto dto, Property property) {
        Long savedId             = property.getId();
        PropertyStatus savedStatus   = property.getStatus();
        String savedOnOfficeId   = property.getOnOfficeId();
        Instant savedCreatedAt   = property.getCreatedAt();
        Instant savedUpdatedAt   = property.getUpdatedAt();

        mm.map(dto, property);

        property.setId(savedId);
        property.setStatus(savedStatus);
        property.setOnOfficeId(savedOnOfficeId);
        property.setCreatedAt(savedCreatedAt);
        property.setUpdatedAt(savedUpdatedAt);
    }

    /** Map a Property entity to a PropertyDto (outbound). */
    public PropertyDto toDto(Property property) {
        return mm.map(property, PropertyDto.class);
    }
}
