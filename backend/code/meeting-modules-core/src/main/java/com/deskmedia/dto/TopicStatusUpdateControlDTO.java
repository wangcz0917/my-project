package com.deskmedia.dto;

import com.deskmedia.enumer.MeetingTopicStatus;
import lombok.Data;

/**
 * 议题状态更新时附加的控制信息
 * @author chenjc
 * @date 2024-10-21 10:19
 */
@Data
public class TopicStatusUpdateControlDTO {


    /**
     * 是否刷新桌牌
     *
     */
    private Boolean isRefreshTable;

    /**
     * 议题状态
     */
    private MeetingTopicStatus status;

    /**
     * 文件下载根路径
     */
    private String uploadUrl;
}
