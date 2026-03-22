package com.realestate.v1.mapper;

import com.realestate.v1.dto.DocumentDto;
import com.realestate.v1.domain.Document;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class DocumentMapper {

    private final ModelMapper mm;

    public DocumentMapper(ModelMapper mm) {
        this.mm = mm;
    }

    /** Map a DocumentDto (inbound) to a new entity. Property is set by the service. */
    public Document toEntity(DocumentDto dto) {
        return mm.map(dto, Document.class);
    }

    /**
     * Map a Document entity to a DocumentDto (outbound).
     * Manually sets the derived fields propertyId and propertyAddress.
     */
    public DocumentDto toDto(Document document) {
        DocumentDto dto = mm.map(document, DocumentDto.class);
        if (document.getProperty() != null) {
            dto.setPropertyId(document.getProperty().getId());
            dto.setPropertyAddress(document.getProperty().getAdresseobjekt());
        }
        return dto;
    }
}
