package com.deskmedia.api.meeting.vo;

import lombok.Data;

import java.util.List;

/**
 *  用户出席情况统计
 * @author chenjc
 * @date 2025-01-22 15:44
 */
@Data
public class UserAttendanceStatisticsVO {
    private String nickname;
    private String company;
    private String userRank;
    private Long signInCount;
    private Long absentCount;
    private Long askOffCount;
    private Double attendanceRate;
}
