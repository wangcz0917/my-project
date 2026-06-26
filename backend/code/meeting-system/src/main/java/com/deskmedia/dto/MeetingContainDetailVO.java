package com.deskmedia.dto;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingDetail;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.Set;

/**
 * 会议及其详细信息
 * @return
 * @author chenjc
 * @date 2023/10/24 14:22
 */
@Data
@Accessors(chain = true)
@ToString
public class MeetingContainDetailVO {


    /**会议基础信息部分*/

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
    private Set<String> roomNos;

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
     * 会议密级 无密级=0
     */
    private Integer secretLevel;

    /**
     * 是否保密
     */
    private Integer isSecrecy;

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
     * 发起人姓名
     */
    private String originatorName;

    /**
     * 参会人员，手动输入的人员数据
     */
    private String participants;



    /**会议详细信息部分*/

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
     * 离线文件是否加密 0:否, 1:是
     */
    private Integer isFileEncry;


    /**
     * 结束时删除离线文件   0:保留，1：删除，-1：功能关闭
     */
    private Integer isMeetingDatumDelete;


    /**
     * 电子围栏监控   0:开启，1：关闭，-1：功能关闭
     */
    private Integer blueToothSwitch;


    /**
     * 文件控制的开关（0开启1关闭）：如是否可以设置资料禁止下载等
     */
    private Integer fileControlOpen;


    /**
     * 鸿蒙设置
     */
    private String hemSettingFlag;

    /**
     * 会议 荣耀系统设置
     */
    private String honSettingFlag;

    /**
     * 会议 联想系统设置
     */
    private String lenSettingFlag;

    /**
     * 投屏码
     */
    private String projectionScreenCode;



    /**
     * 会议选择的设备id，多个设备以逗号分隔
     */
    private String publicNodeIds;





    /**
     * 将会议及其详细信息转换为返回给前端的VO对象
     * @param meeting
     * @param meetingDetail
     * @return com.deskmedia.dto.MeetingContainDetailVO
     * @author chenjc
     * @date 2023/10/24 15:20
     */
    public static MeetingContainDetailVO generate(Meeting meeting, MeetingDetail meetingDetail){

        MeetingContainDetailVO detailVO = new MeetingContainDetailVO();
        detailVO.setPkid(meeting.getPkid());
        detailVO.setExternalKey(meeting.getExternalKey());
        detailVO.setMeetingName(meeting.getMeetingName());
        detailVO.setMeetingSchedule(meeting.getMeetingSchedule());
        detailVO.setOpenTime(meeting.getOpenTime());
        detailVO.setCloseTime(meeting.getCloseTime());
        detailVO.setRealOpenTime(meeting.getRealOpenTime());
        detailVO.setRealCloseTime(meeting.getRealCloseTime());
        detailVO.setIntroduction(meeting.getIntroduction());
        detailVO.setStatus(meeting.getStatus());
        detailVO.setType(meeting.getType());
        detailVO.setSort(meeting.getSort());
        detailVO.setMeetingPassword(meeting.getMeetingPassword());
        detailVO.setEncryptLevel(meeting.getEncryptLevel());
        detailVO.setRemindType(meeting.getRemindType());
        detailVO.setOriginator(meeting.getOriginator());
        detailVO.setParticipants(meeting.getParticipants());
        detailVO.setBigScreenWelcome(meetingDetail.getBigScreenWelcome());
        detailVO.setProjectionScreenCode(meetingDetail.getProjectionScreenCode());
        detailVO.setPublicNodeIds(meetingDetail.getPublicNodeIds());

        if(StrUtil.isNotBlank(meetingDetail.getHemSettingFlag())){
            JSONObject JB = JSONObject.parseObject(meetingDetail.getHemSettingFlag());
            detailVO.setHemSettingFlag(JB.getString(ConstKit.HEM_SETTING_FLAG));
            detailVO.setHonSettingFlag(JB.getString(ConstKit.HON_SETTING_FLAG));
            detailVO.setLenSettingFlag(JB.getString(ConstKit.LEN_SETTING_FLAG));
        }


        return detailVO;

    }


}
