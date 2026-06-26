package com.deskmedia.dto;

import com.deskmedia.enumer.MeetingStatus;
import lombok.Data;

/**
 * 会议状态更新时附加的控制信息
 * @author chenjc
 * @date 2024-10-21 10:19
 */
@Data
public class MeetingStatusUpdateControlDTO {


    /**
     * 是否刷新桌牌
     *
     */
    private Boolean isRefreshTable;
}
