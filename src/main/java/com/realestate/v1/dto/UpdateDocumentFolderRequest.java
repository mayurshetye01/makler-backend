package com.realestate.v1.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDocumentFolderRequest {
    /** Set to link (or relink) the folder to a property. */
    private Long propertyId;
    private String label;
}
