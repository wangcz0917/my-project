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
public enum PortEnum {

    RS232_1("00", "RS232_1"),
    RS232_2("01", "RS232_2"),
    RS232_3("02", "RS232_3"),
    RS232_4("03", "RS232_4"),
    RS232_5("04", "RS232_5"),
    RS232_6("05", "RS232_6"),
    RS232_7("06", "RS232_7"),
    RS232_8("07", "RS232_8"),
    RS485_1("08", "RS485_1"),
    RS485_2("09", "RS485_2"),
    RS485_3("0A", "RS485_3"),
    RS485_4("0B", "RS485_4"),
    RS485_5("0C", "RS485_5"),
    RS485_6("0D", "RS485_6"),
    RS485_7("0E", "RS485_7"),
    RS485_8("0F", "RS485_8");


    private String value;
    private String name;

    public static List<Map<String, Object>> queryAll() {
        List<Map<String, Object>> list = new ArrayList<>();

        for (PortEnum t : PortEnum.values()) {
            Map<String, Object> tempMap = new HashMap<String, Object>();
            tempMap.put("name", t.getName());
            tempMap.put("value",t.getValue());
            list.add(tempMap);
        }
        return list;
    }

}
