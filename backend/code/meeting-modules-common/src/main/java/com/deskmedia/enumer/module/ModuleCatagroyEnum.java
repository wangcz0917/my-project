package com.deskmedia.enumer.module;

/**
 * 模块类别枚举
 * @author chenjc
 * @date 2024-09-13 10:41
 */
public enum ModuleCatagroyEnum {

    system_manage(1),
    front_manage(2);

    ;
    public int value;
    ModuleCatagroyEnum(int value) {
        this.value = value;
    }
}
