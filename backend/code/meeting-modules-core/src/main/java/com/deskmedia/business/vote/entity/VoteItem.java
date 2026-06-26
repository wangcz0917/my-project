package com.deskmedia.business.vote.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;


@Data
@FieldNameConstants
@TableName("tbl_vote_item")
public class VoteItem extends BaseEntity implements Comparable<VoteItem>{

    /**
     * 投票
     */
    @TableField("vote_id")
    private String voteId;

    /**
     * 项名称
     */
    @TableField("item_name")
    private String itemName;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;

    /**
     * 默认项
     */
    @TableField("is_default")
    private Boolean isDefault;

    @TableField(exist = false)
    private Boolean isDelete = false;

    /**
     * 累计得票数
     */
    @TableField(exist = false)
    private Integer voteCount;

    /**
     * 分数
     */
    @TableField(exist = false)
    private BigDecimal score;

    /***
     * 总分数
     */
    @TableField(exist = false)
    private BigDecimal grossScore;

    @TableField(exist = false)
    private List<VoteHistory> voteHistories;

    @Override
    public int compareTo(VoteItem o) {
        return Optional.ofNullable(this.sort).orElse(0).compareTo(Optional.ofNullable(o.getSort()).orElse(0));
    }
}
