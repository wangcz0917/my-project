package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointMeetingDatumDelReqVO {

    @NotEmpty(message = "meetingDatumIds不能为空")
    private Set<String> meetingDatumIds;

}
