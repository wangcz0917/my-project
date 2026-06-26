package com.deskmedia.business.meeting.entity;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_extend_field_group")
public class ExtendFieldGroup extends BaseEntity {

    /**
     * 顶级议题类型id
     */
    public static final String TOPIC_TYPE_TOP_ID = "0";

    /**
     * 类型名称
     */
    @JSONField(name = "tName")
    @TableField("name")
    private String name;


    /**
     * 使用类型
     *
     */
    @TableField("use_type")
    private Integer useType;


    /**
     * 是否默认
     */
    @TableField("is_default")
    private Boolean isDefault;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    public static JSONObject entityToJson(ExtendFieldGroup extendFieldGroup){

        JSONObject extendGroupJson = new JSONObject();
        extendGroupJson.put("id", extendFieldGroup.getPkid());
        extendGroupJson.put("name", extendFieldGroup.getName());
        extendGroupJson.put("isDefault", extendFieldGroup.getIsDefault());
        extendGroupJson.put("sort", extendFieldGroup.getSort());
        extendGroupJson.put("useType", extendFieldGroup.getUseType());
        return extendGroupJson;
    }


}
