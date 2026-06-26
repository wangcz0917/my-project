package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;


/**
 * 权限标识枚举
 * @author chenjc
 * @date 2024/4/11 17:44
 */
public enum PermissionIdentifyEnum implements BaseEnum<String, String> {

    M_HOST("M_HOST", "主持人控制"),
    M_MEETING_SERVICE("M_MEETING_SERVICE", "会务人员控制"),
    M_BORROWING_MANAGE("M_BORROWING_MANAGE", "借阅管理人员控制"),
    M_MEETING_SECRETARY("M_MEETING_SECRETARY", "会议秘书控制"),
    M_COMMON_USER("M_COMMON_USER", "普通人员控制"),
    M_BULLETIN_BRIEFING("M_BULLETIN_BRIEFING", "简报员功能控制"),
    M_DEPT_ADMIN("M_DEPT_ADMIN", "部门管理员"),
    ;

    String value;
    String name;

    PermissionIdentifyEnum(String value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public String getValue() {
        return value;
    }

    @Override
    public PermissionIdentifyEnum setValue(String value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public PermissionIdentifyEnum setName(String name) {
        this.name = name;
        return this;
    }
}
