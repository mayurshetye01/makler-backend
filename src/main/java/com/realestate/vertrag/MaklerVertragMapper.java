package com.realestate.vertrag;

import com.realestate.property.Property;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface MaklerVertragMapper {

    /**
     * Map a MaklerVertragRequest + resolved Property to a new MaklerVertrag entity.
     * The property association is set explicitly by the service after this call.
     */
    @Mapping(target = "id",          ignore = true)
    @Mapping(target = "property",    ignore = true)
    @Mapping(target = "status",      ignore = true)
    @Mapping(target = "localPdfPath",ignore = true)
    @Mapping(target = "createdAt",   ignore = true)
    MaklerVertrag toEntity(MaklerVertragRequest request);

    /**
     * Map a MaklerVertrag entity to a MaklerVertragResponse DTO.
     * Flattens the nested property association into propertyId and propertyAddress.
     */
    @Mapping(target = "propertyId",      source = "property.id")
    @Mapping(target = "propertyAddress", source = "property.adresseobjekt")
    MaklerVertragResponse toResponse(MaklerVertrag vertrag);
}

