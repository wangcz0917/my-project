package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
public class VoteCommentListRequest extends BaseRequest{


    @RequestField(describe = "投票id")
    private List<String> voteIds;

    @RequestField(describe = "用户id")
    private List<String> userIds;
}
