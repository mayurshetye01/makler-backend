package com.realestate.property;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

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

    /** Apply a PropertyDto onto an existing Property entity (for updates). */
    public void updateEntity(PropertyDto dto, Property property) {
        mm.map(dto, property);
    }

    /** Map a Property entity to a PropertyDto (outbound). */
    public PropertyDto toDto(Property property) {
        return mm.map(property, PropertyDto.class);
    }
}
