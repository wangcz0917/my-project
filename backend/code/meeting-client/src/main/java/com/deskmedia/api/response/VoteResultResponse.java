package com.deskmedia.api.response;

import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.List;

@Data
public class VoteResultResponse extends BaseResponse{

    private String topicId;
    private String voteId;
    private String itemId;
    private List<String> userIds;
    private List<Integer> itemScores;


}
