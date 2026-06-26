package com.deskmedia.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author chen.x.m
 * @date 2019/9/18-20:10
 */
@Data
public class ParaConfigItemValueVo {
    /**
     * pno
     */
    @ApiModelProperty(value="pno")
    private String paraNo;

    /**
     * 类型 -> 值
     * [{“name”:"",“value”:""},{“name”:"",“value”:""}]
     */
    @ApiModelProperty(value="类型 -> 值")
    private String paraSource;

    /**
     * 值
     */
    @ApiModelProperty(value="值")
    private String itemValue;
}
