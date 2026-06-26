package com.deskmedia.business.user.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_permission")
public class Permission extends BaseEntity {


    /**
     * 外部系统key
     */
    @TableField("external_key")
    private String externalKey;

    /**
     * 权限名称
     */
    @JSONField(name = "mName")
    @TableField("name")
    private String name;

    /**
     * 模块编号
     */
    @TableField("module_id")
    private String moduleId;

    /**
     * 标识
     */
    @JSONField(name = "mIdentity")
    @TableField("`identity`")
    private String identity;

    /**
     * 描述
     */
    @JSONField(name = "mRemark")
    @TableField("remark")
    private String remark;

    /**
     * 扩展
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 扩展
     */
    @TableField("ext2")
    private String ext2;

    @TableField(exist = false)
    private Module module;

}
