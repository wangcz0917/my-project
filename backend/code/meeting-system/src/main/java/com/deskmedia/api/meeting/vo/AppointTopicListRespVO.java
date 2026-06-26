package com.deskmedia.api.meeting.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AppointTopicListRespVO {

    /**
     * 议题id
     */
    private String pkid;

    /**
     * 议题名称
     */
    private String title;

    /**
     * 任务议题id
     */
    private String taskTopicId;

    /**
     * 创建人名称
     */
    private String creatorName;

}
