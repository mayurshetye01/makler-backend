package com.realestate.v1.mapper;

import com.realestate.v1.domain.MaklerVertrag;
import com.realestate.v1.dto.MaklerVertragDto;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class MaklerVertragMapper {

    private final ModelMapper mm;

    public MaklerVertragMapper(ModelMapper mm) {
        this.mm = mm;
    }

    /** Map a MaklerVertragDto (inbound) to a new entity. Property is set by the service. */
    public MaklerVertrag toEntity(MaklerVertragDto dto) {
        return mm.map(dto, MaklerVertrag.class);
    }

    /**
     * Map a MaklerVertrag entity to a MaklerVertragDto (outbound).
     * Manually sets the derived fields propertyId and propertyAddress.
     */
    public MaklerVertragDto toDto(MaklerVertrag vertrag) {
        MaklerVertragDto dto = mm.map(vertrag, MaklerVertragDto.class);
        if (vertrag.getProperty() != null) {
            dto.setPropertyId(vertrag.getProperty().getId());
            dto.setPropertyAddress(vertrag.getProperty().getAdresseobjekt());
        }
        return dto;
    }
}
