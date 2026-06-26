package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointBoardRoomPageRespVO {

    private String pkid;

    private String roomNo;

    private String roomName;

    /**
     * 是否开启审核
     */
    private Boolean canAudit;

    private List<MeetingRespVO> meetingList;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MeetingRespVO {

        private String pkid;

        private String meetingName;

        private Integer status;

        private Date openTime;

        private Date closeTime;

    }

}
