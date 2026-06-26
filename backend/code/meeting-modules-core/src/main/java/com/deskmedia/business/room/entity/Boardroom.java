package com.deskmedia.business.room.entity;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.deskmedia.base.BaseTenantEntity;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.UserType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.experimental.FieldNameConstants;

import java.util.*;

@Data
@FieldNameConstants
@Accessors(chain = true)
@TableName("tbl_boardroom")
public class Boardroom extends BaseTenantEntity {

    /**
     * 默认会议室最大人数
     */
    public static final int MAX_USER_NUM = 10;


    /**
     * 允许访问所有会议室的用户类型
     */
    public static List<Integer> allowAllRoomUserTypes = Arrays.asList(UserType.superManager.getValue(), UserType.systemManager.getValue(), UserType.work.getValue(), UserType.clerk.getValue(), UserType.XTGLY.getValue());

    /**
     * 会议室终端布局默认背景图地址
     */
    public static final String DEFAULT_NODE_LAYOUT_BACKGROUND_PATH = FilePathEnum.node_layout_background.getValue().concat("/default.png");

    /**
     * 默认租户的默认会议室ID固定
     */
    public static final String DEFAULT_TENANT_DEFAULT_ROOM_ID = "00000000000000000000000000000001";

    /**
     * 外部系统key
     */
    @TableField("external_key")
    private String externalKey;
    
    
    /**
     * 会议室编号
     */
    @TableField("room_no")
    private String roomNo;

    /**
     * 会议室名称
     */
    @TableField("room_name")
    private String roomName;


    /**
     * 排序
     */
    @TableField("sort")
    private Integer sort;


    /**
     * 项目布局图
     */
    @TableField("layout_chart")
    private String layoutChart;

    /**
     * 最大人数
     */
    @TableField("max_user_num")
    @ApiModelProperty(value = "最大人数")
    private Integer maxUserNum;

    /**
     * 所属位置id
     */
    @TableField("area_id")
    @ApiModelProperty(value = "所属位置id")
    private String areaId;

    /**
     * 详细地址
     */
    @TableField("detailed_address")
    @ApiModelProperty(value = "详细地址")
    private String detailedAddress;


    /**
     * 开启审核
     */
    @TableField("can_audit")
    @ApiModelProperty(value = " 开启审核 1是 0否")
    private Boolean canAudit;

    /**
     * 布局背景
     */
    @TableField("layout_background_path")
    private String layoutBackgroundPath;



    /**
     * 普通=1,无纸化=2,智能 = 4
     */
    @TableField("type")
    private Integer type;


    /**
     * 位置地址
     */
    @TableField("address")
    private String address;


    /**
     * 状态：未启用=0,启用=1,使用中=2,禁用=3
     */
    @JSONField(name = "rStatus")
    @TableField("status")
    private Integer status;

    /**
     * 升降配置
     */
    @TableField("ext1")
    private String ext1;

    /**
     * 远程信号配置
     */
    @TableField("ext2")
    private String ext2;

    /**
     * 扩展3
     */
    @TableField("ext3")
    private String ext3;



    @ApiModelProperty(value = "平板运行系统版本数组")
    @TableField(exist = false)
    private List<Integer> runningPadVersions;
    /**
     * 会议列表
     */
    @ApiModelProperty(value = " 会议列表")
    @TableField(exist = false)
    private List<Meeting> meetings;


    /**
     * 智能设备列表
     */
    @ApiModelProperty(value = " 智能设备列表")
    @TableField(exist = false)
    private List<Node> roomNodeList;
    /**
     * 会议模板信息
     */
    @ApiModelProperty(value = "会议模板信息")
    @TableField(exist = false)
    private JSONObject meetingTemplateJson;


    /**
     * 会议室审核人
     */
    @ApiModelProperty(value = " 会议室审核人")
    @TableField(exist = false)
    private String userIds;

    /**
     * 会议室管理员
     */
    @ApiModelProperty(value = " 会议室管理员")
    @TableField(exist = false)
    private String managementIds;

    /**
     * 会议室呼叫服务
     */
    @ApiModelProperty(value = " 会议室呼叫服务")
    @TableField(exist = false)
    private List<Map<String,Object>> roomShoutServe;

    /**
     * 呼叫时间
     */
    @ApiModelProperty(value = "呼叫时间")
    @TableField(exist = false)
    private String shoutTime = "";



    /**
     * 会议室下审核人id集合
     */
    @TableField(exist = false)
    private List<String> auditUserIds = new ArrayList<>();

    /**
     * 对应的设备数量
     */
    @TableField(exist = false)
    private HashMap<String, Object> deviceCount = new HashMap<>(16);

    /**
     * 会议室是否配置了桌牌配置
     */
    @TableField(exist = false)
    private Boolean hasTableConfig;

    /**
     * 当前会议室是否设置的是全铝款升降命令
     */
    @TableField(exist = false)
    private Boolean hasAluminum;


    /**
     * 区域所有ID
     */
    @ApiModelProperty(value = "区域所有ID")
    @TableField(exist = false)
    private List<String> areaIds;

    /**
     * 所属位置名称
     */
    @ApiModelProperty(value = "所属位置名称")
    @TableField(exist = false)
    private String areaName;


    @TableField(exist = false)
    private Integer mStatus;


    @TableField(exist = false)
    private Meeting meeting;


    @TableField(exist = false)
    private List<Meeting> meetingList;

    /**
     * 会议室名称(临时变量方便前端查询)
     */
    @ApiModelProperty(value = "会议室名称(临时变量方便前端查询)")
    @TableField(exist = false)
    private String title;

    /**
     * 设备列表
     */
    @TableField(exist = false)
    private String publicNodeIds;


    /**
     * 会议室关联服务DTO
     * @author chenjc
     * @date 2024/4/17 14:59
     */
    @Data
    public static class RelServerDTO{
        private String roomId;
        private Set<String> tableApIds;
        private Set<String> serialPortIds;
        private Set<String> tcpIds;
        private Set<String> webSocKetIds;
    }



}
