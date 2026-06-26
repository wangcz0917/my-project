package com.deskmedia.dto;

import com.alibaba.fastjson.annotation.JSONField;
import com.deskmedia.business.meeting.entity.ExtendFieldProperty;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * 会议及其详细信息
 * @return
 * @author chenjc
 * @date 2023/10/24 14:22
 */
@Data
@Accessors(chain = true)
@ToString
public class MeetingContainDetailDTO {


    /**
     * 外部系统key
     */
    private String pkid;

    /**
     * 外部系统key
     */
    private String externalKey;

    /**
     * 会议室编号
     */
    private String roomNo;

    /**
     * 会议名称
     */
    private String meetingName;

    /**
     * 会议安排
     */
    private String meetingSchedule;

    /**
     * 开会时间
     */
    private Date openTime;

    /**
     * 闭会时间
     */
    private Date closeTime;

    /**
     * 实际开始时间
     */
    private Date realOpenTime;

    /**
     * 实际闭会时间
     */
    private Date realCloseTime;

    /**
     * 会议介绍
     */
    private String introduction;


    /**
     * 会议状态：未开始=0,进行中=1,已结束=2,已取消=3,禁用=4,未启用=8
     */
    @JSONField(name = "mStatus")
    private Integer status;


    /**
     * 会议类型：普通会议=1,模板会议=2
     */
    @JSONField(name = "mType")
    private Integer type;

    /**
     * 排序
     */
    private Integer sort;


    /**
     * 参会密码
     */
    private String meetingPassword;

    /**
     * 会议密级
     */
    private Integer encryptLevel;

    /**
     * 提醒类型(多选)：1=短信,2=邮件,4=电话,8=微信
     */
    private Integer remindType;


    /**
     * 定时开关   0:关闭，1：开启
     */
    private Integer autoControl;

    /**
     * 发起人
     */
    private String originator;


    /**
     * 参会人员，手动输入的人员数据
     */
    private String participants;



    /**
     * 大屏欢迎词，用于预开始会议大屏显示的内容
     */
    private String bigScreenWelcome;


    /**
     * 是否启用议题类型
     */
    private Boolean isTopicType;


    /**
     * 是否对资料进行加密存储
     */
    private Integer encodeFileType;



    /**
     * 结束时删除离线文件   0:保留，1：删除，-1：功能关闭
     */
    private Integer isMeetingDatumDelete;


    /**
     * 电子围栏监控   0:开启，1：关闭，-1：功能关闭
     */
    private Integer blueToothSwitch;




    /**
     * 鸿蒙设置
     */
    private String hemSettingFlag;


    /**
     * 投屏码
     */
    private String projectionScreenCode;

    /**
     * 会议选择的设备id，多个设备以逗号分隔
     */
    private String publicNodeIds;

    /**
     * 拓展信息
     */
    private List<ExtendFieldProperty.ExtendPropertyInfo> extendPropertyInfos;

}
