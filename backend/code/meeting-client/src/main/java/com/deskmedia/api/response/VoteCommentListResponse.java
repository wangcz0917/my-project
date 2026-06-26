package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.vote.entity.VoteComment;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.Date;
import java.util.Optional;
import java.util.Set;

@Data
public class VoteCommentListResponse extends BaseResponse{

    private String voteId;
    private String userId;
    private String content;
    private Long createTime;


    public static VoteCommentListResponse entityTo(VoteComment entity){
        VoteCommentListResponse response = new VoteCommentListResponse();
        response.setVoteId(entity.getVoteId());
        response.setUserId(entity.getUserId());
        response.setContent(entity.getContent());
        response.setCreateTime(Optional.ofNullable(entity.getCreateTime()).map(Date::getTime).orElse(null));
        return response;
    }

}
