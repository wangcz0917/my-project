package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class NoticeDetailRequest extends BaseRequest{
    @RequestField(describe = "通知id")
    private String noticeId;
}
