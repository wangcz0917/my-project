package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;
import com.deskmedia.enumer.config.BoardroomParamConfig;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.config.TenantParamConfig;

/**+
 * 业务参数配置表-关联业务类型
 * @see com.deskmedia.business.param.entity.ParamConfigBusiness#businessType
 */
public enum ParamConfigBusinessType implements BaseEnum<String, Integer> {

    tenant(1,"租户", TenantParamConfig.class),
    boardroom(2,"会议室", BoardroomParamConfig.class),
    meeting(3,"会议", MeetingParamConfig.class),
    node(4,"终端", null);

    Integer value;
    String name;

    Class<? extends BaseEnum> configEnumClass;

    ParamConfigBusinessType(Integer value, String name, Class<? extends BaseEnum> configEnumClass) {
        this.value = value;
        this.name = name;
        this.configEnumClass = configEnumClass;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public ParamConfigBusinessType setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public ParamConfigBusinessType setName(String name) {
        this.name = name;
        return this;
    }


    public Class<? extends BaseEnum> getConfigEnumClass() {
        return configEnumClass;
    }
}
