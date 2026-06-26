package com.deskmedia.business.vote.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Date;
import java.util.List;

@Data
@FieldNameConstants
@TableName("tbl_vote")
public class Vote extends BaseEntity implements DatabaseAfterTransactionEvent.Mark{

    /**
     * 外部系统key
     */
    @TableField("external_key")
    private String externalKey;

    /**
     * 所属会议
     */
    @TableField("meeting_id")
    private String meetingId;

    /**
     * 总票数
     */
    @TableField("topic_id")
    private String topicId;


    /**
     * 投票标题
     */
    @JSONField(name = "vTitle")
    @TableField("title")
    private String title;

    /**
     * 投票状态：未开始=0,投票中=1,已完成=2,已取消=3
     */
    @JSONField(name = "vStatus")
    @TableField("status")
    private Integer status;

    /**
     * 投票类型：会议系统=1,博士系统=2
     */
    @JSONField(name = "vType")
    @TableField("type")
    private Integer type;

    /**
     * 投票项类型：默认项=1,自定义=2
     */
    @JSONField(name = "vItemType")
    @TableField("item_type")
    private Integer itemType;

    /**
     * 不计票=1,记弃权=2,记默认=3
     */
    @JSONField(name = "AMethod")
    @TableField("method")
    private Integer method;

    /**
     * 投票生效：首次生效=0,末次生效=1
     */
    @TableField("done_type")
    private Integer doneType;

    /**
     * 总票数
     */
    @TableField("total_num")
    private Integer totalNum;

    /**
     * 定时-秒
     */
    @TableField("timing")
    private Integer timing;

    /**
     * 开始时间
     */
    @TableField("open_time")
    private Date openTime;

    /**
     * 结束时间
     */
    @TableField("close_time")
    private Date closeTime;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;



    /**
     * 是否多选
     */
    @TableField("is_multiple")
    private Integer isMultiple;

    /**
     * 是否匿名投票
     */
    @TableField("is_anonymous")
    private Boolean isAnonymous;

    /**
     * 扩展1
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 扩展2
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 扩展3
     */
    @TableField("ext3")
    private String ext3;




    @TableField(exist = false)
    private Integer defaultItem;

    @TableField(exist = false)
    private String defaultItemName;

    @TableField(exist = false)
    private String creatorNickname;

    /**
     * 是否已经投过票了
     */
    @TableField(exist = false)
    private Boolean isHadVoted;


    @TableField(exist = false)
    private List<VoteItem> voteItems;

    /**
     * 不参与投票的人员ID
     */
    @TableField(exist = false)
    private List<String> excludeUserIds;

}
