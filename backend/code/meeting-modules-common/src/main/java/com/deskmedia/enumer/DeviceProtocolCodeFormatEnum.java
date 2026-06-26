package com.deskmedia.enumer;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 设备协议发送命令编码格式
 *
 * @author huangqiang
 */
@Getter
@AllArgsConstructor
public enum DeviceProtocolCodeFormatEnum {

    /**
     * 默认编码格式
     */
    DEFAULT(0, "DEFAULT"),
    /**
     * 16进制
     */
    HEX(1, "HEX"),
    /**
     * UTF-8
     */
    UTF8(2, "UTF8"),
    /**
     * GB2312
     */
    GB2312(3, "GB2312"),
    /**
     * GBK
     */
    GBK(4, "GBK"),
    /**
     * ASCII
     */
    ASCII(5, "ASCII");


    private int value;
    private String name;


    public static List<Map<String, Object>> queryAll() {
        List<Map<String, Object>> list = new ArrayList<>();

        for (DeviceProtocolCodeFormatEnum t : DeviceProtocolCodeFormatEnum.values()) {
            Map<String, Object> tempMap = new HashMap<String, Object>();
            tempMap.put("name", t.getName());
            tempMap.put("value",t.getValue());
            list.add(tempMap);
        }
        return list;
    }


}
