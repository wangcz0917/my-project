package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.Date;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointMeetingsReqVO {

    /**
     * 会议开始时间
     */
    @NotNull(message = "会议开始时间不能为空")
    private LocalDate openTime;

    /**
     * 会议结束时间
     */
    private LocalDate closeTime;

    /**
     * 会议状态
     */
    @NotNull(message = "会议状态不能为空")
    private Set<Integer> meetingStatuses;

    /**
     * 会议室编号集合
     */
    @NotNull(message = "会议室编号不能为空")
    private Set<String> roomNos;

}
