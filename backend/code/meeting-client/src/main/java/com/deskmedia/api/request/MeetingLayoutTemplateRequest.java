package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class MeetingLayoutTemplateRequest extends BaseRequest{

    @RequestField(describe = "会议id")
    private String meetingId;

    /**
     * 模板类型
     * @see com.deskmedia.enumer.LayoutTemplateTypeEnum
     */
    @RequestField(describe = "模板类型")
    private Integer layoutTemplateType;
}
