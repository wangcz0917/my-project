package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class VoteResultRequest extends BaseRequest{
    @RequestField(describe = "投票id")
    private String voteId;

    /**
     * 指定用户的投票结果
     */
    @RequestField(describe = "用户id")
    private String voteUserId;
}
