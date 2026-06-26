package com.deskmedia.api.request;


import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class WhiteBoardCommentListRequest extends BaseRequest{

    @RequestField(describe = "会议id")
    private String meetingId;
    @RequestField(describe = "用户id")
    private String userId;

    /**
     * 电子白板记录id
     */
    @RequestField(describe = "电子白板记录id")
    private String whiteBoardRecordId;
}
