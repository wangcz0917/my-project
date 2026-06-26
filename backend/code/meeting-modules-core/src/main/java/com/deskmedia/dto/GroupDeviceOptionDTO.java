package com.deskmedia.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @param
 * @description: 添加组合设备选项
 * @author: huangqiang
 * @date: 2019/9/21 11:26
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class GroupDeviceOptionDTO {

    private Long id;

    private String  title;

    private Long controlDeviceId;

    private List<DeviceCommandDTO> deviceCommandDTOList;
}
