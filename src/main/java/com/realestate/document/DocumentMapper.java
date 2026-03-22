package com.realestate.document;

import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface DocumentMapper {

    /**
     * Map a DocumentRequest to a new Document entity.
     * The property association, localPdfPath, and status are set by the service.
     */
    @Mapping(target = "id",           ignore = true)
    @Mapping(target = "property",     ignore = true)
    @Mapping(target = "localPdfPath", ignore = true)
    @Mapping(target = "status",       ignore = true)
    @Mapping(target = "createdAt",    ignore = true)
    Document toEntity(DocumentRequest request);

    /**
     * Map a Document entity to a DocumentResponse DTO.
     * Flattens the nested property association into propertyId and propertyAddress.
     */
    @Mapping(target = "propertyId",      source = "property.id")
    @Mapping(target = "propertyAddress", source = "property.adresseobjekt")
    DocumentResponse toResponse(Document document);
}

