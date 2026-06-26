package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * 人员密级等级枚举
 *
 * @author yangaodi
 * @return
 * @date 2021/12/21 18:22:16
 */
public enum UserEncryptLevelEnum implements BaseEnum<String, Integer> {
    /**
     * 密级的等级为非密
     */
    NonConfidential(5, "非密"),
    /**
     * 密级的等级为内部
     */
    General(4, "一般"),
    /**
     * 密级的等级为秘密
     */
    Important(3, "重要"),
    /**
     * 密级的等级为机密
     */
    Confidential(2, "核心"),
    /**
     * 密级的等级为绝密
     */
    TopSecret(1, "绝密"),
    ;

    Integer value;
    String name;

    UserEncryptLevelEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public UserEncryptLevelEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public UserEncryptLevelEnum setName(String name) {
        this.name = name;
        return this;
    }

    /**
     * 根据枚举值获取枚举对应的名称
     *
     * @param value
     * @return
     */
    public static String getNameByCode(Integer value) {
        for (UserEncryptLevelEnum e : values()) {
            if (e.getValue().equals(value)) {
                return e.getName();
            }
        }
        return UserEncryptLevelEnum.NonConfidential.getName();
    }

    /**
     * 根据枚举名称获取枚举对应的值
     *
     * @param name
     * @return
     */
    public static Integer getValueByCode(String name) {
        for (UserEncryptLevelEnum e : values()) {
            if (e.getName().equals(name)) {
                return e.getValue();
            }
        }
        return UserEncryptLevelEnum.NonConfidential.getValue();
    }

    /**
     * 验证是否符合枚举中的name值
     */
    public static boolean verificationConformName(String name) {
        // 循环枚举中的名称
        for (UserEncryptLevelEnum encryptLevelEnum : values()) {
            // 判断是否符合枚举中的名称
            if (encryptLevelEnum.getName().equals(name)) {
                // 是则返回true
                return Boolean.TRUE;
            }
        }
        // 返回数据
        return Boolean.FALSE;
    }
}
