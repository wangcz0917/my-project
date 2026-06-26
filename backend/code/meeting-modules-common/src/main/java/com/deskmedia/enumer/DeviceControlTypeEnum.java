package com.deskmedia.enumer;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设备控制类型
 *
 * @author huangqiang
 */
@Getter
@AllArgsConstructor
public enum DeviceControlTypeEnum {

    /**
     *网转串口
     */
    SERIAL_PORT(1, "网转串口"),
    /**
     * ZigBee网关
     */
    ZIGBEE(2, "ZigBee网关"),
    /**
     * 中控
     */
    CONTROL(3, "中控");


    private int value;
    private String name;

    public static List<Map<String, Object>> queryAll() {
        List<Map<String, Object>> list = new ArrayList<>();

        for (DeviceControlTypeEnum t : DeviceControlTypeEnum.values()) {
            Map<String, Object> tempMap = new HashMap<String, Object>();
            tempMap.put("name", t.getName());
            tempMap.put("value",t.getValue());
            list.add(tempMap);
        }
        return list;
    }

}
