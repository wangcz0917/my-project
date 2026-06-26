package com.slicing.enums;

public enum SlicingSystemEnum {
    WINDOWS(0,"linux"),
    LINUX(1, "windows");
    Integer type;
    String name;

    SlicingSystemEnum(Integer type, String name) {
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
