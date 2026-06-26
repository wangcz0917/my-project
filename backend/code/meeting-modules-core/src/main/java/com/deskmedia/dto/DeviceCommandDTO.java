package com.deskmedia.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @param
 * @description:
 * @author: huangqiang
 * @date: 2019/9/26 15:09
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class DeviceCommandDTO {
    /**
     * 命令id
     */
    private String id ;
    /**
     * 名称
     */
    private String title;

    /**
     * 名称
     */
    private String actionId;
}
