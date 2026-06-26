package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

/**
 * Created on 2020/10/20.
 *
 * @author 叶振东
 */
public enum  XxmActionEnum implements BaseEnum<String, Integer> {

    LEFT("上升", 1),
    DOWN("下降", 2),
    BIGSCREEN("上大屏", 3),
    DOWN_BIGSCREEN("下大屏", 4),
    SCREEN("同屏", 5),
    DOWN_SCREEN("取消同屏", 6),
    SHARE("发起协同", 7),
    CANCEL_SHARE("结束协同", 8);

    String name;
    Integer value;

    XxmActionEnum(String name, Integer value) {
        this.name = name;
        this.value = value;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public XxmActionEnum setName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public XxmActionEnum setValue(Integer value) {
        this.value = value;
        return this;
    }
}
