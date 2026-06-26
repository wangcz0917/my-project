package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class ShoutRecordRequest extends BaseRequest{

    @RequestField(describe = "会议id")
    private String meetingId;
    @RequestField(describe = "用户id")
    private String userId;

    /**
     * 枚举值【呼叫状态】，指定呼叫记录的处理状态。如果不传入该参数则表示获取全部状态的呼叫记录
     * @see com.deskmedia.enumer.ShoutStatus
     */
    @RequestField(describe = "呼叫状态")
    private Integer status;
}
