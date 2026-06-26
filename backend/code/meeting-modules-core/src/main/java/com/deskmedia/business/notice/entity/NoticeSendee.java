package com.deskmedia.business.notice.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.user.entity.User;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_notice_sendee")
public class NoticeSendee extends BaseEntity {

    /**
     * 通知
     */
    @TableField("notice_id")
    private String noticeId;

    /**
     * 接收者：接收者（用户ID）
     */
    @TableField("receiver_id")
    private String receiverId;

    /**
     * 是否已读
     */
    @TableField("is_read")
    private Boolean isRead;


    @TableField(exist = false)
    private User user;

}
