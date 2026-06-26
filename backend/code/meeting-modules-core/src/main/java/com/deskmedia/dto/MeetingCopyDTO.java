package com.deskmedia.dto;


import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.enumer.MeetingStatus;
import com.deskmedia.enumer.config.MeetingParamConfig;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 会议复制信息
 *
 * @author chenjiacheng
 * @since 2020/6/9 14:32
 */
@Data
public class MeetingCopyDTO {

    private String mainRoomNo;
    private List<String> branchRoomNos;
    private String meetingName;
    private Date openTime;
    private Date closeTime;
    private String introduction;

    /**
     * 参会人员，手动输入的人员数据
     */
    private String participants;

    /***
     * 会议所属模板
     */
    private String templateMeetingId;


    /***
     * 会议创建人
     */
    private String creator;


    /***
     * 会议发起人
     */
    private String originator;

    /**
     * 会议密级
     */
    private Integer encryptLevel;

    /***
     * 需要复制的额外信息-参会人员
     */
    private Boolean checkUser;
    /***
     * 需要复制的额外信息-会议议题
     */
    private Boolean checkTopic;
    /***
     * 需要复制的额外信息-议题资料
     */
    private Boolean checkDatum;
    /***
     * 需要复制的额外信息-会议投票
     */
    private Boolean checkVote;
    /***
     * 需要复制的额外信息-MDM配置
     */
    private Boolean checkMdmConfig;

    /**
     * 会议安排
     */
    private String meetingSchedule;
    /**
     * 会议提醒类型
     */
    private Integer remindType;

    /**
     * 接入id
     */
    private String externalKey;


    /**
     * 参会密码
     */
    private String meetingPassword;

    /**
     * 会议详细信息
     */
    private MeetingDetailDTO meetingDetail;

    /**
     * 会议配置信息，在会议后时使用指定的配置值
     */
    private Map<MeetingParamConfig, Object> meetingParamConfigMap;

    /**
     * 在创建会议时绑定会议室，必须保证会议时相关参数存在
     * @see #mainRoomNo
     * @see #branchRoomNos
     */
    private Boolean autoBindRoom;

    /**
     * 指定会议状态，默认 {@link MeetingStatus#enabled}
     */
    private MeetingStatus meetingStatus;

    /**
     * 将JSON数据转换为会议复制信息
     *
     * @param params
     * @return com.deskmedia.dto.MeetingCopyDto
     * @author chenjiacheng
     * @since 2020/6/9 14:40
     */
    public static MeetingCopyDTO converToMeetingCopy(JSONObject params) {

        String mainRoomNo = params.getString("mainRoomNo");
        List<String> branchRoomNos = Optional.ofNullable(params.getJSONArray("branchRoomNos")).orElseGet(JSONArray::new).toJavaList(String.class);

        String templateMeetingId = params.getString("templateMeetingId");
        String meetingName = params.getString("meetingName");
        Date openTime = params.getDate("openTime");
        Date closeTime = params.getDate("closeTime");
        //会议密级
        Integer encryptLevel = params.getInteger("encryptLevel");
        //会议简介
        String introduction = params.getString("introduction");
        //会议安排
        String meetingSchedule = params.getString("meetingSchedule");
        // 大屏欢迎词，用于预开始会议大屏显示的内容
        String bigScreenWelcome = params.getString("bigScreenWelcome");
        // 参会人员，手动输入的人员数据
        String participants = params.getString("participants");
        //接入id
        String guid = params.getString("guid");
        //基础设备id
        String publicNodeIds = params.getString("publicNodeIds");
        //参会密码
        String meetingPassword = params.getString("meetingPassword");
        //投屏码
        String projectionScreenCode = params.getString("projectionScreenCode");


        boolean checkUser = Optional.ofNullable(params.getBoolean("checkUser")).orElse(Boolean.TRUE);
        boolean checkTopic = Optional.ofNullable(params.getBoolean("checkTopic")).orElse(Boolean.TRUE);
        boolean checkData = Optional.ofNullable(params.getBoolean("checkData")).orElse(Boolean.TRUE);
        boolean checkVote = Optional.ofNullable(params.getBoolean("checkVote")).orElse(Boolean.TRUE);
        // 会议预约-会议提醒类型
        Integer remindType = Optional.ofNullable(params.getJSONArray("remindTypes")).orElseGet(JSONArray::new).toJavaList(Integer.class).stream().mapToInt(Integer::intValue).sum();

        MeetingCopyDTO meetingCopyDto = new MeetingCopyDTO();
        meetingCopyDto.setMainRoomNo(mainRoomNo);
        meetingCopyDto.setBranchRoomNos(branchRoomNos);
        meetingCopyDto.setMeetingName(meetingName);
        // 会议安排
        meetingCopyDto.setMeetingSchedule(meetingSchedule);
        meetingCopyDto.setOpenTime(openTime);
        meetingCopyDto.setCloseTime(closeTime);
        meetingCopyDto.setIntroduction(introduction);

        // 设置参会人员，手动输入的人员数据
        meetingCopyDto.setParticipants(participants);

        meetingCopyDto.setTemplateMeetingId(templateMeetingId);
        meetingCopyDto.setEncryptLevel(encryptLevel);

        meetingCopyDto.setCheckUser(checkUser);
        meetingCopyDto.setCheckTopic(checkTopic);
        meetingCopyDto.setCheckDatum(checkData);
        meetingCopyDto.setCheckVote(checkVote);

        // 添加会议提醒类型
        meetingCopyDto.setRemindType(remindType);
        meetingCopyDto.setExternalKey(guid);
        meetingCopyDto.setMeetingPassword(meetingPassword);
        // 设置会议详细信息
        MeetingDetailDTO meetingDetail = new MeetingDetailDTO();
        // 设置大屏欢迎词，用于预开始会议大屏显示的内容
        meetingDetail.setBigScreenWelcome(bigScreenWelcome);
        meetingDetail.setProjectionScreenCode(projectionScreenCode);
        meetingDetail.setPublicNodeIds(publicNodeIds);
        meetingCopyDto.setMeetingDetail(meetingDetail);
        return meetingCopyDto;

    }

}
