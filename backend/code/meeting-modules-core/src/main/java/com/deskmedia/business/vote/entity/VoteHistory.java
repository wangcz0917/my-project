package com.deskmedia.business.vote.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;

@Data
@FieldNameConstants
@TableName("tbl_vote_history")
public class VoteHistory extends BaseEntity {

    /**
     * 投票
     */
    @TableField("vote_id")
    private String voteId;

    /**
     * 投票项
     */
    @TableField("vote_item_id")
    private String voteItemId;

    /**
     * 投票人员
     */
    @TableField("vote_user_id")
    private String voteUserId;

    /**
     * 投票前端-终端id
     */
    @JSONField(name = "nodeId")
    @TableField("node_id")
    private String nodeId;


    /**
     * 人员投票项目分数
     */
    @TableField("score")
    private BigDecimal score;


    /***
     * 投票人昵称
     */
    @TableField(exist = false)
    private String voteNickname;

}
