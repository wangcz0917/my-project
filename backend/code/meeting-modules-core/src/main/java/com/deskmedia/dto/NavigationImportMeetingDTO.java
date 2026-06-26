package com.deskmedia.dto;

import lombok.Data;

import java.util.List;

@Data
public class NavigationImportMeetingDTO {



    /**
     * 会议名称
     */
    private String meetingName;


    /**
     * 开始时间
     */
    private Long openDateTime;

    /**
     * 结束时间
     */
    private Long closeDateTime;

    /**
     * 会议模板id
     */
    private String meetingTemplateId;

    /**
     * 主会议室编号
     */
    private String mainRoomNo;

    /**
     * 分会议室编号列表
     */
    private List<String> branchRoomNos;


    /**
     * 会议发起人id
     */
    private String meetingOriginatorId;

    /**
     * 会议级别
     */
    private Integer meetingEncryptLevel;

}
