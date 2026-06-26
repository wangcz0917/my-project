package com.deskmedia.business.user.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.util.List;

@Data
@Accessors(chain = true)
@FieldNameConstants
@TableName("tbl_module")
public class Module extends BaseEntity {


    /**
     * 外部系统key
     */
    @JSONField(name = "guid")
    @TableField("external_key")
    private String externalKey;

    /**
     * 模块编号
     */
    @JSONField(name = "mNo")
    @TableField("no")
    private String no;

    /**
     * 模块名称
     */
    @JSONField(name = "mName")
    @TableField("name")
    private String name;


    /**
     * 说明
     */
    @JSONField(name = "mRemark")
    @TableField("remark")
    private String remark;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 状态：禁用=0,启用=1
     */
    @JSONField(name = "mStatus")
    @TableField("status")
    private Integer status;

    /**
     * 模块分类：后台系统=1,升降机前端=2
     */
    @JSONField(name = "mCategroy")
    @TableField("categroy")
    private Integer categroy;


    /**
     * 模块选择权限，限制最多选择几个
     */
    @TableField("options_limit")
    private Integer optionsLimit;


    /**
     * 扩展1
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 扩展2
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 扩展3
     */
    @TableField("ext3")
    private String ext3;

    @TableField(exist = false)
    private List<Permission> permissions;


}
