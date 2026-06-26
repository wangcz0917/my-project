package com.deskmedia.api.meeting.vo;

import com.deskmedia.base.PageParam;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.Set;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class AppointBoardroomPageReqVO extends PageParam {

    @Valid
    private MeetingVO meeting;


    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class MeetingVO {

        /**
         * 会议开始时间
         */
        @NotNull(message = "会议开始时间不能为空")
        private Date openTime;

        /**
         * 会议结束时间
         */
        @NotNull(message = "会议结束时间不能为空")
        private Date closeTime;

        /**
         * 会议状态
         */
        @NotNull(message = "会议状态不能为空")
        private Set<Integer> meetingStatuses;
    }

}
