package com.deskmedia.business.vote.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

/**
 * 投票评议
 * @author chenjc
 * @date 2024-12-18 11:33
 */
@Data
@FieldNameConstants
@TableName("tbl_vote_comment")
public class VoteComment extends BaseEntity {

    /**
     * 投票id
     */
    @TableField("vote_id")
    private String voteId;

    /**
     * 用户id
     */
    @TableField("user_id")
    private String userId;

    /**
     * 评议内容
     */
    @TableField("content")
    private String content;

    /**
     * 评议用户
     */
    @TableField(exist = false)
    private String commentUserName;

}
