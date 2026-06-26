package com.deskmedia.business.navigation.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_navigation_setting")
public class NavigationSetting extends BaseEntity {

    /**
     * 向导ID
     */
    @JSONField(name = "navID")
    @TableField("navigation_id")
    private String navigationId;

    /**
     * 项ID
     */
    @TableField("navigation_item_id")
    private Integer navigationItemId;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /***
     * 是否选中
     */
    @TableField(exist = false)
    private Boolean check;


    /**
     * 向导项名称
     */
    @TableField(exist = false)
    private String navigationItemName;


}
