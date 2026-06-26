package com.deskmedia.api.response;


import com.deskmedia.business.meeting.entity.WhiteboardRecord;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class WhiteBoardCommentListResponse extends BaseResponse{

    private String id;
    private String filePath;

    public static WhiteBoardCommentListResponse entityTo(WhiteboardRecord whiteboardRecord){

        WhiteBoardCommentListResponse response = new WhiteBoardCommentListResponse();
        response.setId(whiteboardRecord.getPkid());
        response.setFilePath(whiteboardRecord.getFilePath());
        return response;

    }
}
