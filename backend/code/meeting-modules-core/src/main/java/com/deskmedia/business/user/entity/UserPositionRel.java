package com.deskmedia.business.user.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_user_position_rel")
public class UserPositionRel extends BaseEntity {

    /**
     * 用户
     */
    @TableField("user_id")
    private String userId;

    /**
     * 职位
     */
    @JSONField(name = "pstId")
    @TableField("position_id")
    private String positionId;





}
