package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Created with IntelliJ IDEA.
 * Description: 会议打包状态
 * @Author:chenjiacheng
 * @Date:2018/12/11 14:09
 * @return
 */
public enum MeetingPackageStatusEnum implements BaseEnum<String, Integer> {

    unpackage(0, "未打包"),
    packaging(1, "打包中"),
    packaged(2, "已打包"),

    ;

    Integer value;
    String name;

    MeetingPackageStatusEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public MeetingPackageStatusEnum setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public MeetingPackageStatusEnum setName(String name) {
        this.name = name;
        return this;
    }

    public static List<Map<String, Object>> queryAll() {

        List<Map<String, Object>> list = new ArrayList<>();

        for (MeetingPackageStatusEnum t : MeetingPackageStatusEnum.values()) {
            Map<String, Object> tempMap = new HashMap<String, Object>();
            tempMap.put("name", t.getName());
            tempMap.put("value",t.getValue());
            list.add(tempMap);
        }
        return list;
    }


}
