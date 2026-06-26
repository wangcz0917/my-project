package com.deskmedia.dto;


import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * @author 叶振东
 * @date 2019/9/2
 */
@Data
@Accessors(chain = true)
public class EnumInfoDTO {

    /***
     * 枚举名称
     */
    private String name;

    /***
     * 枚举Map
     */
    private Map<String, Object> enums;
}
