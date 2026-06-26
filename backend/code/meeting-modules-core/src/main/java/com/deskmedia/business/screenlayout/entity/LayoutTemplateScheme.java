package com.deskmedia.business.screenlayout.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.List;

@Data
@FieldNameConstants
@TableName("tbl_layout_template_scheme")
public class LayoutTemplateScheme extends BaseEntity {

    /**
     * 布局模板
     */
    @JSONField(name = "tempId")
    @TableField("template_id")
    private String templateId;


    /**
     * 方案名称
     */
    @JSONField(name = "fName")
    @TableField("name")
    private String name;

    /**
     * 方案元素类型：默认=0,名称=1,单位=2,职位=4
     */
    @JSONField(name = "fEleType")
    @TableField("element_type")
    private Integer elementType;


    /**
     * 元素个数
     */
    @JSONField(name = "eleNum")
    @TableField("element_num")
    private Integer elementNum;

    /**
     * 默认方案
     */
    @TableField("is_default")
    private Integer isDefault;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;


    /**
     * 布局模板方案明细
     */
    @TableField(exist = false)
    private List<LayoutTemplateDetail> layoutTemplateDetails;


}
