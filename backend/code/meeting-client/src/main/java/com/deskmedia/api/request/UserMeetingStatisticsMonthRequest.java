package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserMeetingStatisticsMonthRequest extends BaseRequest{

    @RequestField(describe = "用户id")
    private String userId;
    @RequestField(describe = "年份")
    private String year;
}
