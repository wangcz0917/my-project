package com.deskmedia.business.meeting.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Optional;

@Data
@FieldNameConstants
@TableName("tbl_extend_field_property")
public class ExtendFieldProperty extends BaseEntity implements Comparable<ExtendFieldProperty>{


    /**
     * 拓展字段组id
     */
    @TableField("group_id")
    private String groupId;

    /**
     * 字段名称
     */
    @TableField("name")
    private String name;


    /**
     * 字段编号
     */
    @TableField("code")
    private String code;


    /**
     * 字段类型：字符串=1,整形=2,浮点型=3,时间类型=4,时间域=5,文本域=6布尔型=7
     */
    @TableField("type")
    private Integer type;


    /**
     * 数据源
     */
    @TableField("source_data")
    private String sourceData;

    /**
     * 跨行数
     */
    @TableField("across_line_num")
    private Integer acrossLineNum;

    /**
     * 跨列数
     */
    @TableField("across_column_num")
    private Integer acrossColumnNum;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    @TableField(exist = false)
    private String businessId;

    @TableField(exist = false)
    private ExtendFieldValue extendFieldValue;



    public static JSONObject entityToJson(ExtendFieldProperty extendFieldProperty){

        JSONObject extendFieldPropertyJson = new JSONObject();
        extendFieldPropertyJson.put("id", extendFieldProperty.getPkid());
        extendFieldPropertyJson.put("name", extendFieldProperty.getName());
        extendFieldPropertyJson.put("code", extendFieldProperty.getCode());
        extendFieldPropertyJson.put("type", extendFieldProperty.getType());
        extendFieldPropertyJson.put("dataSourceData", extendFieldProperty.getSourceData());
        extendFieldPropertyJson.put("sort", extendFieldProperty.getSort());
        return extendFieldPropertyJson;
    }


    @Data
    @FieldNameConstants
    public static class ExtendPropertyInfo {
        private String propertyId;
        private String value;
    }


    @Override
    public int compareTo(ExtendFieldProperty property) {
        Integer thisSort = Optional.ofNullable(this.sort).orElse(0);
        Integer currentSort = Optional.ofNullable(property.sort).orElse(0);
        return thisSort.compareTo(currentSort);
    }

}
