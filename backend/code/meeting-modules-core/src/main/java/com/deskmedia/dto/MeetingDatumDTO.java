package com.deskmedia.dto;

import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * @author dengjunpeng
 * @date 2022/2/25
 */
@Data
public class MeetingDatumDTO {

    private Set<String> meetingDatumIds;

    private String datumGuid;

    private String filePath;

    private String datumTitle;

    private String fileType;

    private String datumMemo;

    private List<String> limitedUser;

    private String topicId;

    private Set<String> topicIds;

    private String catalogueId;

    private Set<String> catalogueIds;

    private String meetingId;

    private String creator;



}
