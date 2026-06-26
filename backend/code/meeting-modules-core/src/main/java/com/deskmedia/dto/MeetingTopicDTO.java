package com.deskmedia.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldNameConstants;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MeetingTopicDTO {

    private String pkid;

    private String title;

    private String meetingId;

    private String content;

    private String keySpeaker;

    private String columnPeople;

    private Integer status;

    private String creator;

    private Integer sort;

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
