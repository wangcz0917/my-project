package com.deskmedia.business.meeting.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.user.entity.Permission;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.listener.event.DatabaseAfterTransactionEvent;
import lombok.Data;
import lombok.experimental.FieldNameConstants;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@FieldNameConstants
@TableName("tbl_topic_user")
public class TopicUser extends BaseEntity implements DatabaseAfterTransactionEvent.Mark {

    /**
     * 外部系统key
     */
    @TableField("external_key")
    private String externalKey;

    /**
     * 会议
     */
    @TableField("meeting_id")
    private String meetingId;

    /**
     * 议题
     */
    @TableField("topic_id")
    private String topicId;

    /**
     * 会议人员
     */
    @TableField("user_id")
    private String userId;

    /**
     * 参会人员类型：来源角色PKID
     */
    @TableField("participants_type")
    private String participantsType;

    /**
     * 终端id
     */
    @TableField("node_id")
    private String nodeId;


    /**
     * 人员场景布局位置
     */
    @TableField("user_layout_point")
    private String userLayoutPoint;

    /**
     * 人员前屏
     */
    @TableField("the_front_screen")
    private Long theFrontScreen;

    /**
     * 人员后屏
     */
    @TableField("after_the_screen")
    private Long afterTheScreen;

    /**
     * 人员签到
     */
    @TableField("user_sign_status")
    private Integer userSignStatus;

    /**
     * 签到时间
     */
    @TableField("user_sign_time")
    private Date userSignTime;



    @TableField(exist = false)
    private User user;

    @TableField(exist = false)
    private Role role;

    @TableField(exist = false)
    private Node node;


    /**
     * 参会终端id
     */
    @TableField(exist = false)
    private String nodeRelID;

    /***
     * 是否是主持人
     */
    @TableField(exist = false)
    private Boolean isAdmin;

    /***
     * 参会人员权限集合
     */
    @TableField(exist = false)
    private List<Permission> permissionList;

    /**
     * 人员手写签到图片地址
     */
    @TableField(exist = false)
    private String signImgPath;
    /**
     * 人员总排序
     */
    @TableField(exist = false)
    private Long userTotalSort;

    /**
     * 部门信息
     */
    @TableField(exist = false)
    private List<Map<String,Object>> departmentList;

    /**
     * 职位信息
     */
    @TableField(exist = false)
    private List<Map<String,Object>> positionList;

    @TableField(exist = false)
    private String userName;





}
