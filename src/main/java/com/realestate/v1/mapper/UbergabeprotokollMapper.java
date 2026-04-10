package com.realestate.v1.mapper;

import com.realestate.v1.domain.Ubergabeprotokoll;
import com.realestate.v1.dto.UbergabeprotokollDto;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UbergabeprotokollMapper {

    private final ModelMapper mm;

    /** Map a UbergabeprotokollDto (inbound) to a new entity. Property is set by the service. */
    public Ubergabeprotokoll toEntity(UbergabeprotokollDto dto) {
        return mm.map(dto, Ubergabeprotokoll.class);
    }

    /**
     * Map a Ubergabeprotokoll entity to a UbergabeprotokollDto (outbound).
     * Manually sets the derived fields propertyId and propertyAddress.
     */
    public UbergabeprotokollDto toDto(Ubergabeprotokoll entity) {
        UbergabeprotokollDto dto = mm.map(entity, UbergabeprotokollDto.class);
        if (entity.getProperty() != null) {
            dto.setPropertyId(entity.getProperty().getId());
            dto.setPropertyAddress(entity.getProperty().getAdresseobjekt());
        }
        return dto;
    }
}
