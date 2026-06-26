package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserMeetingStatisticsDayRequest extends BaseRequest{

    @RequestField(describe = "用户id")
    private String userId;

    @RequestField(describe = "开始时间")
    private String startDate;
    @RequestField(describe = "结束时间")
    private String endDate;
}
