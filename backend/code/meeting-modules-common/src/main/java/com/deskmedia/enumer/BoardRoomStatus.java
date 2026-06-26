package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Created with IntelliJ IDEA.
 * Description: 会议室状态
 * @Author:chenjiacheng
 * @Date:2018/12/11 14:09
 * @return
 */
public enum BoardRoomStatus implements BaseEnum<String, Integer> {

    notEnabled(0, "未启用"),
    enabled(1, "启用"),
    useing(2, "使用中"),
    disable(3, "禁用");


    Integer value;
    String name;

    BoardRoomStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public BoardRoomStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public BoardRoomStatus setName(String name) {
        this.name = name;
        return this;
    }

    public static List<Map<String, Object>> queryAll() {

        List<Map<String, Object>> list = new ArrayList<>();

        for (BoardRoomStatus t : BoardRoomStatus.values()) {
            Map<String, Object> tempMap = new HashMap<String, Object>();
            tempMap.put("name", t.getName());
            tempMap.put("value",t.getValue());
            list.add(tempMap);
        }
        return list;
    }


}
