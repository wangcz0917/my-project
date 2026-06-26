package com.deskmedia.enumer;

public enum PdfSlicingTypeEnum {
    ICEPDF(1,"icepdf"),
    ASPOSE(2, "aspose");

    Integer type;
    String name;

    PdfSlicingTypeEnum(Integer type, String name) {
        this.type = type;
        this.name = name;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
