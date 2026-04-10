package com.realestate.v1.mapper;

import com.realestate.v1.domain.Kaufabsichtserklaerung;
import com.realestate.v1.dto.KaufabsichtserklaerungDto;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KaufabsichtserklaerungMapper {

    private final ModelMapper mm;

    /** Map a KaufabsichtserklaerungDto (inbound) to a new entity. Property is set by the service. */
    public Kaufabsichtserklaerung toEntity(KaufabsichtserklaerungDto dto) {
        return mm.map(dto, Kaufabsichtserklaerung.class);
    }

    /**
     * Map a Kaufabsichtserklaerung entity to a KaufabsichtserklaerungDto (outbound).
     * Manually sets the derived fields propertyId and propertyAddress.
     */
    public KaufabsichtserklaerungDto toDto(Kaufabsichtserklaerung entity) {
        KaufabsichtserklaerungDto dto = mm.map(entity, KaufabsichtserklaerungDto.class);
        if (entity.getProperty() != null) {
            dto.setPropertyId(entity.getProperty().getId());
            dto.setPropertyAddress(entity.getProperty().getAdresseobjekt());
        }
        return dto;
    }
}
