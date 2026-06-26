package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointMeetingDatumListReqVO {

    @NotEmpty(message = "topicId不能为空")
    private String topicId;

    private String catalogueId;

    private String datumTitle;

}
