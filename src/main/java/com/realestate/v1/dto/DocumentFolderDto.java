package com.realestate.v1.dto;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentFolderDto {
    private Long id;
    private Long propertyId;
    /** Property address if linked, otherwise the freeform label. */
    private String displayName;
    private String label;
    private String token;
    private boolean active;
    private Instant createdAt;
    private List<DocumentFileDto> files;
}
