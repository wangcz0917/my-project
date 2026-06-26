package com.deskmedia.enumer.mdmcontrol;

/**
 * mdm控制集合类型
 * @author chenjc
 * @date 2024/4/30 16:25
 */
public enum MdmControlCollectTypeEnum {
    system("系统", 1), meeting("会议", 2)

    ;

    private final String name;
    private final Integer value;

    public String getName() {
        return name;
    }

    public Integer getValue() {
        return value;
    }

    MdmControlCollectTypeEnum(String name, Integer value) {
        this.name = name;
        this.value = value;
    }
}
