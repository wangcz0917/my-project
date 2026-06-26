package com.deskmedia.api.meeting.vo;

import lombok.Data;

import java.util.List;

/**
 * 会议出席情况统计-年
 * @author chenjc
 * @date 2025-01-22 15:44
 */
@Data
public class MeetingStatisticsAttendanceYearVO {
    private Integer year;
    private Integer month;
    private Integer meetingCount;
    private Long signInCount;
    private Long absentCount;
    private Long askOffCount;
}
