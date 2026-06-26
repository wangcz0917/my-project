package com.deskmedia.enumer;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设备类型
 *
 * @author huangqiang
 */
@Getter
@AllArgsConstructor
public enum DeviceTypeEnum {

    SINGLE_DEVICE(1, "SINGLE_DEVICE"), //单个设备
    COMBINATION_DEVICE(2, "COMBINATION_DEVICE"), //组合设备
    MATRIX_DEVICE(3, "MATRIX_DEVICE"); //矩阵设备


    private int value;
    private String name;


    public static String getName(int value) {
        for (DeviceTypeEnum deviceTypeEnum : DeviceTypeEnum.values()) {
            if (deviceTypeEnum.value == value) {
                return deviceTypeEnum.name;
            }
        }
        return "";
    }

    public static List<Map<String, Object>> queryAll() {
        List<Map<String, Object>> list = new ArrayList<>();

        for (DeviceTypeEnum t : DeviceTypeEnum.values()) {
            Map<String, Object> tempMap = new HashMap<String, Object>();
            tempMap.put("name", t.getName());
            tempMap.put("value", t.getValue());
            list.add(tempMap);
        }
        return list;
    }

}
