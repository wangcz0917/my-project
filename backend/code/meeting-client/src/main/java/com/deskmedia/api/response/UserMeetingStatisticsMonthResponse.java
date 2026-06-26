package com.deskmedia.api.response;

import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class UserMeetingStatisticsMonthResponse extends BaseResponse{

    private String month;
    private Integer count;
}
