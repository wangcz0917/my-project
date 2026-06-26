package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.WhiteboardRecord;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class WhiteBoardCommentSaveResponse extends BaseResponse{
    private String id;
    private String filePath;

    public static WhiteBoardCommentSaveResponse entityTo(WhiteboardRecord whiteboardRecord){

        WhiteBoardCommentSaveResponse response = new WhiteBoardCommentSaveResponse();
        response.setId(whiteboardRecord.getPkid());
        response.setFilePath(whiteboardRecord.getFilePath());
        return response;

    }
}
