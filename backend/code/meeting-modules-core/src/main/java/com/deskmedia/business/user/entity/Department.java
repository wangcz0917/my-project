package com.deskmedia.business.user.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.annotation.Note;
import com.deskmedia.base.BaseTenantEntity;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.util.List;

@Data
@FieldNameConstants
@TableName("tbl_department")
public class Department extends BaseTenantEntity {

    /**
     * 顶级部门id
     */
    public static final String DEPARTMENT_TOP_ID = "00000000000000000000000000000000";

    /**
     * 默认部门排序号
     */
    public static final int DEFAULT_DEPARTMENT_SORT = 9999;



    /**
     * 外部系统key
     */
    @JSONField(name = "guid")
    @TableField("external_key")
    private String externalKey;

    /**
     * 外部系统父级部门ID
     */
    @TableField("parent_external_key")
    private String parentExternalKey;

    /**
     * 父级部门
     */
    @JSONField(name = "parentDpt")
    @TableField("parent_id")
    private String parentId;

    /**
     * 部门主管用户id
     */
    @TableField("director_id")
    private String directorId;

    /**
     * 部门名称
     */
    @JSONField(name = "dptName")
    @TableField("name")
    @Note("部门名称")
    private String name;


    /**
     * 结构路径：//部门ID//部门ID/部门ID//部门ID/部门ID/部门ID/
     */
    @TableField("path")
    private String path;

    /**
     * 结构深度
     */
    @TableField("depth")
    private Integer depth;

    /**
     * 部门描述
     */
    @JSONField(name = "dptDescription")
    @TableField("description")
    private String description;


    /**
     * 钉钉部门id
     */
    @JSONField(name = "dingDeptId")
    @TableField("ding_id")
    private Long dingId;


    /**
     * 钉钉父级部门id
     */
    @JSONField(name = "dingParentId")
    @TableField("ding_parent_id")
    private Long dingParentId;


    /**
     * 钉钉主管
     */
    @JSONField(name = "dingDirector")
    @TableField("ding_director_id")
    private String dingDirectorId;


    /**
     * 排序
     */
    @TableField("sort")
    @Note("排序")
    private Integer sort;

    /**
     * 部门状态
     * @see com.deskmedia.enumer.DepartmentStatus
     */
    @TableField("status")
    private Integer status;

    /**
     * 授权内容
     */
    @TableField("authorized_Content")
    private String authorizedContent;

    /**
     * 授权意见
     */
    @TableField("authorized_remark")
    private String authorizedRemark;


    /***
     * 部门主管用户信息
     */
    @TableField(exist = false)
    private User directorUser;


    /**
     * 最新从钉钉同步来的部门
     */
    @TableField(exist = false)
    private Boolean newSyncFormDing;


    /**
     * 部门下的用户列表
     */
    @TableField(exist = false)
    private List<User> userList;

    /**
     * 下级部门列表
     */
    @TableField(exist = false)
    private List<Department> children;

    @Data
    @Accessors(chain = true)
    public static class AuthorizedContent{
        public String name;
        public Integer sort;
        public String directorId;
        public Boolean isCreate;
    }

}
