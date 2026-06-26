package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.CommentImage;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class DatumSaveImageCommentResponse extends BaseResponse{
    private String imageCommentId;
    private String name;
    private String filePath;

    public static DatumSaveImageCommentResponse entityTo(CommentImage commentImage) {

        DatumSaveImageCommentResponse response = new DatumSaveImageCommentResponse();
        response.setImageCommentId(commentImage.getPkid());
        response.setName(commentImage.getName());
        response.setFilePath(commentImage.getFilePath());
        return response;

    }
}
