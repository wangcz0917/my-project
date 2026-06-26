package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_extend_field_value")
public class ExtendFieldValue extends BaseEntity {

    /**
     * 拓展字段属性id
     */
    @TableField("property_id")
    private String propertyId;

    /**
     * 拓展业务表主键id，由拓展字段分组类型决定具体业务表，如：会议id、议题id
     */
    @TableField("business_id")
    private String businessId;


    /**
     * 值
     */
    @TableField("value")
    private String value;




}
