package com.deskmedia.api.response;

import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class DatumClientSaveCommentResponse extends BaseResponse{

    /**
     * 会议资料id
     */
    private String meetingDatumId;

}
