package com.deskmedia.dto;

import com.deskmedia.base.PageParam;
import com.deskmedia.business.meeting.entity.Meeting;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class BoardroomDTO extends PageParam {

    private MeetingDTO meetingDTO;

}
