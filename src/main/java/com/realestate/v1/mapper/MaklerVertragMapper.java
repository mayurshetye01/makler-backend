package com.realestate.v1.mapper;

import com.realestate.v1.domain.MaklerVertrag;
import com.realestate.v1.dto.MaklerVertragDto;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MaklerVertragMapper {

    private final ModelMapper mm;

    /** Map a MaklerVertragDto (inbound) to a new entity. */
    public MaklerVertrag toEntity(MaklerVertragDto dto) {
        return mm.map(dto, MaklerVertrag.class);
    }

    /** Map a MaklerVertrag entity to a MaklerVertragDto (outbound). */
    public MaklerVertragDto toDto(MaklerVertrag vertrag) {
        return mm.map(vertrag, MaklerVertragDto.class);
    }
}
