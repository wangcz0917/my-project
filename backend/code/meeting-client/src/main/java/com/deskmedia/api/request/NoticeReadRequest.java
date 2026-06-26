package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class NoticeReadRequest extends BaseRequest{

    @RequestField(describe = "用户id")
    private String userId;
    @RequestField(describe = "通知id")
    private List<String> noticeIds;
}
