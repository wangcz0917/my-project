package com.deskmedia.business.nodelayout.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_control_element")
public class ControlElement extends BaseEntity {


    /**
     * 项编号：固定值
     */
    @JSONField(name = "eNo")
    @TableField("no")
    private String no;


    /**
     * 项名称
     */
    @JSONField(name = "eName")
    @TableField("name")
    private String name;


    /**
     * 项类型：设备=1,人员=2
     */
    @JSONField(name = "EType")
    @TableField("element_type")
    private Integer elementType;

    /**
     * 来源类型：无=0,固定源=1,角色=2,布局模型=3
     */
    @TableField("source_type")
    private Integer sourceType;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 样式名称
     */
    @TableField("style_name")
    private String styleName;


}
