package com.deskmedia.business.user.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.List;

@Data
@FieldNameConstants
@TableName("tbl_menu")
public class Menu extends BaseEntity {

    /**
     * 顶级菜单id
     */
    public static final String MENU_TOP_ID = "00000000000000000000000000000000";

    /**
     * 外部系统key
     */
    @JSONField(name = "guid")
    @TableField("external_key")
    private String externalKey;

    /**
     * 菜单分类：后台系统=1,升降机前端=2
     */
    @JSONField(name = "mCategory")
    @TableField("category")
    private Integer category;

    /**
     * 菜单名称
     */
    @JSONField(name = "mName")
    @TableField("name")
    private String name;

    /**
     * 权限标识，由目录:模块:功能组成,即sys:room:create
     */
    @JSONField(name = "permission")
    @TableField("permission")
    private String permission;

    /**
     * 菜单图标
     */
    @JSONField(name = "icon")
    @TableField("icon")
    private String icon;

    /**
     * 菜单状态：开启=1，关闭=0
     */
    @JSONField(name = "mStatus")
    @TableField("status")
    private Boolean status;


    /**
     * 菜单类型：目录=1,菜单=2,按钮=3
     */
    @JSONField(name = "mType")
    @TableField("type")
    private Integer type;

    /**
     * 父级菜单
     */
    @TableField("parent_id")
    private String parentId;

    /**
     * 路由地址
     */
    @TableField("path")
    private String path;

    /**
     * 组件路径（路由文件地址）
     */
    @TableField("component")
    private String component;

    /**
     * 组件定义的名称
     */
    @TableField("component_name")
    private String componentName;

    /**
     * 是否可见，显示=1，隐藏=0，选择隐藏时，路由将不会出现在侧边栏，但仍然可以访问
     */
    @TableField("visible")
    private Boolean visible;

    /**
     * 是否总是显示，显示=1，隐藏=0，选择隐藏时，当该菜单只有一个子菜单时，不展示自己，直接展示子菜单
     */
    @TableField("always_show")
    private Boolean alwaysShow;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    @TableField(exist = false)
    private List<Menu> childrenMenus;

    @TableField(exist = false)
    private String parentCode;

    /**
     * 菜单编号
     */
    @TableField(exist = false)
    private String code;

}
