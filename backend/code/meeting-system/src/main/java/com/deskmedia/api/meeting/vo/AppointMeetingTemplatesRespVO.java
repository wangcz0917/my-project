package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointMeetingTemplatesRespVO {

    /**
     * 模板id
     */
    private String pkid;

    /**
     * 模板名称
     */
    private String name;

    /**
     * 关联会议id
     */
    private String relMeetingId;

    /**
     * 图标
     */
    private String iconPath;

    /**
     * 使用的会议向导id
     */
    private String meetingNavigationId;

    private List<NavigationSettingRespVO> navigationSettings;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class NavigationSettingRespVO {
        private String navigationItemName;
    }
}
