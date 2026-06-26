package com.deskmedia.api.response;

import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class UserMeetingStatisticsDayResponse extends BaseResponse{

    private String day;
    private Integer count;
}
