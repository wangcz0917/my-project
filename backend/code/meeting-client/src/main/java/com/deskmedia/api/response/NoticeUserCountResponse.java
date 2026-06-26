package com.deskmedia.api.response;

import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class NoticeUserCountResponse extends BaseResponse{

    private Integer unreadCount;
}
