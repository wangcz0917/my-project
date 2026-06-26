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
public enum MatrixPortEnum {

    IN_PORT1(1, "输入1口"),
    IN_PORT2(2, "输入2口"),
    IN_PORT3(3, "输入3口"),
    IN_PORT4(4, "输入4口"),
    OUT_PORT1(-1, "输出1口"),
    OUT_PORT2(-2, "输出2口"),
    OUT_PORT3(-3, "输出3口"),
    OUT_PORT4(-4, "输出4口");


    private int value;
    private String name;


    public static List<Map<String, Object>> queryAll() {
        List<Map<String, Object>> list = new ArrayList<>();

        for (MatrixPortEnum t : MatrixPortEnum.values()) {
            Map<String, Object> tempMap = new HashMap<String, Object>();
            tempMap.put("name", t.getName());
            tempMap.put("value",t.getValue());
            list.add(tempMap);
        }
        return list;
    }

}
