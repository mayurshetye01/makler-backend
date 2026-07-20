package com.realestate.v1.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicShareDto {
    private String displayName;
    private List<DocumentFileDto> files;
}
