package com.deskmedia.business.shout.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.user.entity.User;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Date;

@Data
@FieldNameConstants
@TableName("tbl_shout_sever")
public class ShoutSever extends BaseEntity {

    /**
     * 会议id
     */
    @TableField("meeting_id")
    private String meetingId;

    /**
     * 用户id
     */
    @TableField("user_id")
    private String userId;

    /**
     * 会议室终端id
     */
    private String nodeId;

    /**
     * 呼叫定义id
     */
    @TableField("define_id")
    private String defineId;

    /**
     * 呼叫时间
     */
    @TableField("cell_time")
    private Date cellTime;

    /**
     * 状态：0=未处理，1=已处理
     */
    @TableField("status")
    private Integer status;

    /**
     * 呼叫内容
     */
    @TableField("memo")
    private String memo;


    /***
     * 呼叫类型
     */
    @TableField(exist = false)
    private Integer type;

    @TableField(exist = false)
    private User user;

}
