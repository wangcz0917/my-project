package com.deskmedia.business.navigation.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseTenantEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.List;

@Data
@FieldNameConstants
@TableName("tbl_navigation")
public class Navigation extends BaseTenantEntity {

    /**
     * 导航名称
     */
    @JSONField(name = "navName")
    @TableField("navigation_name")
    private String navigationName;

    /**
     * 是否是默认导航
     */
    @TableField("is_default")
    private Boolean isDefault;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 图片路径
     */
    @TableField("img_url")
    private String imgUrl;


    @TableField(exist = false)
    private List<NavigationSetting> navigationSettings;


}
