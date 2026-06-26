package com.deskmedia.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @param
 * @description: 安卓调用接口传参数
 * @author: huangqiang
 * @date: 2019/9/21 11:26
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class AndroidParamDTO {

    private String deviceId;

    private String actionId;
}
