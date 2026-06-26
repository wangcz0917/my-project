package com.deskmedia.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingDTO {

    private Set<String> meetingIds;

    private Set<String> roomNos;

    private String meetingName;

    /**
     * 会议开始时间
     */
    private LocalDate openTime;

    /**
     * 会议结束时间
     */
    private LocalDate closeTime;

    /**
     * 会议状态
     */
    private Set<Integer> meetingStatuses;

    /**
     * 会议类型
     */
    private Integer type;

    /**
     * 会议参会人员
     */
    private String meetingAttendUserId;

    private String meetingOwnUserId;
}
