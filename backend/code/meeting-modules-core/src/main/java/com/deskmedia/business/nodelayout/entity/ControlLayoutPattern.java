package com.deskmedia.business.nodelayout.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.List;

@Data
@FieldNameConstants
@TableName("tbl_control_layout_pattern")
public class ControlLayoutPattern extends BaseEntity {

    @TableField("name")
    @JSONField(name = "PName")
    private String name;

    @TableField("no")
    @JSONField(name = "pNo")
    private String no;

    @TableField("type")
    @JSONField(name = "pType")
    private Integer type;

    @TableField("init_style")
    private String initStyle;

    @TableField("is_default")
    private Integer isDefault;

    @TableField("sort")
    private Integer sort;

    /***
     * 布局方案值
     */
    @TableField(exist = false)
    private List<ControlSelectedElement> controlSelectedElements;

}
