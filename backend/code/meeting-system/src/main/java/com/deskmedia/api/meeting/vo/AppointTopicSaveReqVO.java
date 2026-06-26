package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointTopicSaveReqVO {

    private String pkid;

    @NotEmpty(message = "title不能为空")
    private String title;

    @NotEmpty(message = "meetingId不能为空")
    private String meetingId;

    private String content;

    private Boolean rowSeat;

    private String keySpeaker;

    private String columnPeople;

    private Integer status;

    private List<ExtendPropertyInfo> extendPropertyInfos;

    @Data
    @FieldNameConstants
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class ExtendPropertyInfo {
        private String propertyId;
        private String value;
    }
}
