package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class VoteUpdateRequest extends BaseRequest{

    @RequestField(describe = "议题id")
    private String topicId;
    @RequestField(describe = "投票id")
    private String voteId;

    /**
     * 投票状态
     * @see com.deskmedia.enumer.VoteStatus
     */
    @RequestField(describe = "投票状态")
    private Integer status;
}
