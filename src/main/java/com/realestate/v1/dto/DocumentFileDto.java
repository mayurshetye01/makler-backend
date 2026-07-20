package com.realestate.v1.dto;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentFileDto {
    private Long id;
    private String fileName;
    private String contentType;
    private long sizeBytes;
    private Instant uploadedAt;
}
