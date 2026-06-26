package com.deskmedia.business.meeting.entity;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.annotation.Note;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.TopicSaveDTO;
import com.deskmedia.enumer.MeetingTopicStatus;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@FieldNameConstants
@TableName("tbl_meeting_topic")
public class MeetingTopic extends BaseEntity implements DatabaseAfterTransactionEvent.Mark{

    /**
     * 外部系统key
     */
    @JSONField(name = "topicGuid")
    @TableField("external_key")
    private String externalKey;

    /**
     * 会议
     */
    @TableField("meeting_id")
    private String meetingId;


    /**
     * 议题标题
     */
    @TableField("title")
    @Note("议题标题")
    private String title;

    /**
     * 议题内容
     */
    @TableField("content")
    @Note("议题内容")
    private String content;


    /**
     * 议题产生类型：管理员创建=1,自动创建=2
     */
    @TableField("create_type")
    private Integer createType;

    /**
     * 议题状态：正常=1,进行中=2,已删除=4
     */
    @TableField("status")
    private Integer status;


    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;


    /**
     * 是否已排座：手动排座=1
     */
    @TableField("row_seat")
    private Boolean rowSeat;


    /**
     * // 关联的任务议题Id
     */
    @TableField("task_topic_id")
    private String taskTopicId;

    /**
     * 主讲人，手动输入人员数据
     */
    @TableField("key_speaker")
    @Note("主讲人")
    private String keySpeaker;

    /**
     * 列席人员，手动输入人员数据
     */
    @TableField("column_people")
    @Note("列席人员")
    private String columnPeople;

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
    private User createUser;

    @TableField(exist = false)
    private JSONArray typearray;

    @TableField(exist = false)
    private Integer datumNum;

    @TableField(exist = false)
    private List<MeetingDatum> meetingDatums = new ArrayList<>();

    @TableField(exist = false)
    private List<TopicUser> topicUsers = new ArrayList<>();

    /**
     * 议题下参加议题人员的名称集合字符串
     */
    @TableField(exist = false)
    private String userNameStr;
    /**
     * 切换议题时之前的议题id
     */
    @TableField(exist = false)
    private String oldTopicId;


    @TableField(exist = false)
    private List<String> assignmentId;

    @TableField(exist = false)
    private String creatorName;

    @TableField(exist = false)
    private String initiateUserName;

    public static MeetingTopic convertMeetingTopic(String meetingId, TopicSaveDTO topicSaveDTO){

        MeetingTopic meetingTopic = new MeetingTopic();
        meetingTopic.setPkid(topicSaveDTO.getId());
        meetingTopic.setTitle(topicSaveDTO.getTitle());
        meetingTopic.setMeetingId(meetingId);
        meetingTopic.setStatus(MeetingTopicStatus.normal.getValue());
        meetingTopic.setCreateType(ConstKit.DEFAULT_TYPE_ONE);
        meetingTopic.setSort(1);
        meetingTopic.setRowSeat(false);
        meetingTopic.setCreateTime(new Date());

        return meetingTopic;
    }

}
