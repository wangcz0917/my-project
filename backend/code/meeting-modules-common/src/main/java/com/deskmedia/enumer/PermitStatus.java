package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

import java.util.Arrays;

/**
 * 终端是否授权状态枚举
 *
 * @return
 * @author yangaodi
 * @date 2021/7/21
 */
public enum PermitStatus implements BaseEnum<String, Integer> {

    /**
     * 未授权
     */
    unauthorized(0, "未授权"),

    /**
     * 已授权
     */
    mandate(1, "已授权"),

    /**
     * 已授权
     */
    disable(4, "禁止");

    Integer value;
    String name;

    PermitStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public PermitStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public PermitStatus setName(String name) {
        this.name = name;
        return this;
    }

    public static String getStatusStr(Integer key) {
        String str = "";

        switch (key) {
            case 0:
                str = PermitStatus.unauthorized.getName();
                break;
            case 1:
                str = PermitStatus.mandate.getName();
                break;
            default:
                break;
        }
        return str;
    }

    public static PermitStatus getEnumByKey(Integer key) {
        return Arrays.stream(PermitStatus.values()).filter((e) -> e.value.equals(key)).findFirst().orElse(null);
    }
}
