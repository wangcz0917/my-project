package com.deskmedia.dto;

import lombok.Data;

import java.util.List;

/**
 * @author dengjunpeng
 * @date 2022/2/22
 */
@Data
public class TaskTopicDTO {

    private String topicGuid;

    private String taskTopicId;

    private String originatorUserId;

    private String topicName;

    private String topicContent;

    private Integer meetingType;

    private List<String> deptId;

    private String reporterId;

    private List<String> seatsUserIds;

    private List<String> deptGuIds;

    private String reporterGuId;

    private List<String> seatsUserGuIds;

    private List<String> rmTopicDatumIds;

    private Integer status;

    private List<MeetingDatumDTO> datumList;

    private String meetingTemplateId;

    private List<String> approvalUserIds;
}
