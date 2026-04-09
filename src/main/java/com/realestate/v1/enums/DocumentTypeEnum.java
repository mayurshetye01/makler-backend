package com.realestate.v1.enums;

public enum DocumentTypeEnum {
    KAUFABSICHTSERKLAERUNG("Kaufabsichtserklärung"),
    UEBERGABEPROTOKOLL("Übergabeprotokoll");

    private final String displayName;

    DocumentTypeEnum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

