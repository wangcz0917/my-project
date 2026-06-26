package com.deskmedia.business.user.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Date;

@Data
@FieldNameConstants
@TableName("tbl_user_opt_log")
public class UserOperateLog extends BaseEntity {

    /**
     * 用户id
     */
    @TableField("user_id")
    private String userId;

    /**
     * 操作时间
     */
    @TableField("actioin_time")
    private Date actioinTime;

    /**
     * 行为日志
     */
    @TableField("action_log")
    private String actionLog;

}
