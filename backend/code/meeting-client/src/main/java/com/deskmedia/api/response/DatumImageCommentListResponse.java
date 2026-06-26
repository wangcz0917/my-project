package com.deskmedia.api.response;

import com.deskmedia.business.meeting.entity.CommentImage;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class DatumImageCommentListResponse extends BaseResponse{

    private String imageCommentId;
    private String name;
    private String filePath;

    public static DatumImageCommentListResponse entityTo(CommentImage commentImage) {

        DatumImageCommentListResponse response = new DatumImageCommentListResponse();
        response.setImageCommentId(commentImage.getPkid());
        response.setName(commentImage.getName());
        response.setFilePath(commentImage.getFilePath());
        return response;

    }
}
