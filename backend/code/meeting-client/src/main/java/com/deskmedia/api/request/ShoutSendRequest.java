package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class ShoutSendRequest extends BaseRequest{

    /**
     * 用户id
     */
    @RequestField(describe = "用户id")
    String userId;

    /**
     * 会议id
     */
    @RequestField(describe = "会议id")
    String meetingId;

    /**
     * 终端id
     */
    @RequestField(describe = "终端id")
    String nodeId;

    /**
     * 枚举值【呼叫类型】
     * @see com.deskmedia.enumer.ShoutType
     */
    @RequestField(describe = "呼叫类型")
    Integer type;

    /**
     * 需要发送的呼叫定义id
     */
    @RequestField(describe = "需要发送的呼叫定义id")
    String defineId;

    /**
     * 自定义文字呼叫内容
     */
    @RequestField(describe = "自定义文字呼叫内容")
    String content;

    /**
     * 手写图片base64
     */
    String handwrite;
}
