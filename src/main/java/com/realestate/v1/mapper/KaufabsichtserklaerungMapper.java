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

    /** Map a KaufabsichtserklaerungDto (inbound) to a new entity. */
    public Kaufabsichtserklaerung toEntity(KaufabsichtserklaerungDto dto) {
        return mm.map(dto, Kaufabsichtserklaerung.class);
    }

    /** Map a Kaufabsichtserklaerung entity to a KaufabsichtserklaerungDto (outbound). */
    public KaufabsichtserklaerungDto toDto(Kaufabsichtserklaerung entity) {
        return mm.map(entity, KaufabsichtserklaerungDto.class);
    }
}
