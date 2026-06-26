package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class DatumPagesRequest extends BaseRequest{

    /**
     * 会议资料id
     */
    @RequestField(describe = "会议资料id")
    private String meetingDatumId;


    /**
     * 用户id
     */
    @RequestField(describe = "用户id")
    private String userId;
}
