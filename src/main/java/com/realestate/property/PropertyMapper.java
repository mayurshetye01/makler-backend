package com.realestate.property;

import org.mapstruct.*;

/**
 * MapStruct mapper for Property ↔ DTOs.
 *
 * Uses componentModel = "spring" so the generated implementation is a Spring bean
 * and can be injected via @Autowired / constructor injection.
 */
@Mapper(componentModel = "spring")
public interface PropertyMapper {

    /** Map a PropertyRequest onto a new Property entity. Status is set by the service. */
    @Mapping(target = "id",         ignore = true)
    @Mapping(target = "status",     ignore = true)
    @Mapping(target = "onOfficeId", ignore = true)
    @Mapping(target = "createdAt",  ignore = true)
    @Mapping(target = "updatedAt",  ignore = true)
    Property toEntity(PropertyRequest request);

    /**
     * Apply a PropertyRequest onto an existing Property entity (for updates).
     * All mapped fields are overwritten; id, status, onOfficeId, timestamps are left alone.
     */
    @Mapping(target = "id",         ignore = true)
    @Mapping(target = "status",     ignore = true)
    @Mapping(target = "onOfficeId", ignore = true)
    @Mapping(target = "createdAt",  ignore = true)
    @Mapping(target = "updatedAt",  ignore = true)
    void updateEntity(PropertyRequest request, @MappingTarget Property property);

    /** Map a Property entity to a PropertyResponse DTO. */
    PropertyResponse toResponse(Property property);
}

