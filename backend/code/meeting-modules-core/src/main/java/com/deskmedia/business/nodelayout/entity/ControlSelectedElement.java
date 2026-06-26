package com.deskmedia.business.nodelayout.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_control_selected_element")
public class ControlSelectedElement extends BaseEntity {

    @TableField("layout_pattern_id")
    @JSONField(name = "pgmId")
    private String layoutPatternId;

    @TableField("element_id")
    @JSONField(name = "eleId")
    private String elementId;

    @TableField("element_style_name")
    @JSONField(name = "eleValue")
    private String elementStyleName;


    @TableField(exist = false)
    private ControlElement controlElement;


}
