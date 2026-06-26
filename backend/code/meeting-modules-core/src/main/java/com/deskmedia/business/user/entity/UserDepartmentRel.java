package com.deskmedia.business.user.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_user_department_rel")
public class UserDepartmentRel extends BaseEntity {


    /**
     * 用户
     */
    @TableField("user_id")
    private String userId;

    /**
     * 部门id
     */
    @JSONField(name = "dptId")
    @TableField("department_id")
    private String departmentId;

    /**
     * 钉钉用户id-临时字段同步人员时使用
     */
    @TableField(exist = false)
    private String dingUserId;


    public UserDepartmentRel() {
    }

    public UserDepartmentRel(String userId, String departmentId) {
        this.userId = userId;
        this.departmentId = departmentId;
    }
}
