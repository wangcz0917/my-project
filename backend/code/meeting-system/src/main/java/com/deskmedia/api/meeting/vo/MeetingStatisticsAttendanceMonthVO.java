package com.deskmedia.api.meeting.vo;

import lombok.Data;

import java.util.List;

/**
 * 会议出席情况统计-月
 * @author chenjc
 * @date 2025-01-22 15:44
 */
@Data
public class MeetingStatisticsAttendanceMonthVO {
    private String meetingName;
    private String meetingOpenDate;
    private String meetingCloseDate;
    private List<String> signInUserList;
    private List<String> absentUserList;
    private List<String> askOffUserList;
}
