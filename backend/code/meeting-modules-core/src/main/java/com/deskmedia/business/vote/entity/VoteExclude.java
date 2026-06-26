package com.deskmedia.business.vote.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;


@Data
@FieldNameConstants
@TableName("tbl_vote_exclude")
public class VoteExclude extends BaseEntity {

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

}
