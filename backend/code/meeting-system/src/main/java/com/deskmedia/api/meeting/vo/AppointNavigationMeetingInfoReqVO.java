package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointNavigationMeetingInfoReqVO {

    /**
     * 会议id
     */
    @NotEmpty(message = "meetingId不能为空")
    private String meetingId;

    /**
     * 是否复制会议
     */
    @NotNull(message = "isCopy不能为空")
    private Boolean isCopy;

}
