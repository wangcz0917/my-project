package com.deskmedia.enumer.mdmcontrol;


/**
 * mdm控制项值类型
 * @author chenjc
 * @date 2024/5/6 10:42
 */
public enum MdmControlItemValueTypeEnum {
    bool("布尔值", 1), number("数值", 2)

    ;

    private final String name;
    private final Integer value;

    public String getName() {
        return name;
    }

    public Integer getValue() {
        return value;
    }

    MdmControlItemValueTypeEnum(String name, Integer value) {
        this.name = name;
        this.value = value;
    }
}
