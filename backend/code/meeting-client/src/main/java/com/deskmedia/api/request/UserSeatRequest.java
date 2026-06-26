package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class UserSeatRequest extends BaseRequest{

    /**
     * 需要入座的用户id
     */
    @RequestField(describe = "用户id")
    String userId;

    /**
     * 终端id
     */
    @RequestField(describe = "终端id")
    String nodeId;

    /**
     * 会议id
     */
    @RequestField(describe = "会议id")
    String meetingId;

    /**
     * 判断是否来宾人员入座，如果是来宾则会创建一个来宾用户，且用户id可不传入
     */
    @RequestField(describe = "是否来宾人员")
    Boolean isGuest;
}
