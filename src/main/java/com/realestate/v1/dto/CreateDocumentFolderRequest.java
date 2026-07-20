package com.realestate.v1.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateDocumentFolderRequest {
    /** Optional — omit if the property doesn't exist yet. */
    private Long propertyId;
    /** Optional freeform label, used when propertyId is omitted. */
    private String label;
}
