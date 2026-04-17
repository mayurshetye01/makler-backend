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

    /** Map a UbergabeprotokollDto (inbound) to a new entity. */
    public Ubergabeprotokoll toEntity(UbergabeprotokollDto dto) {
        return mm.map(dto, Ubergabeprotokoll.class);
    }

    /** Map a Ubergabeprotokoll entity to a UbergabeprotokollDto (outbound). */
    public UbergabeprotokollDto toDto(Ubergabeprotokoll entity) {
        return mm.map(entity, UbergabeprotokollDto.class);
    }
}
