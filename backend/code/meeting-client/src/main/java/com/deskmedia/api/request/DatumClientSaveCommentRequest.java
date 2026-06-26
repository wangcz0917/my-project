package com.deskmedia.api.request;


import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import com.deskmedia.base.BaseRequest;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class DatumClientSaveCommentRequest extends BaseRequest {

    /**
     * 用户id
     */
    @RequestField(describe = "用户id")
    private String userId;

    /**
     * 会议资料id
     */
    @RequestField(describe = "会议资料id")
    private String meetingDatumId;


    /**
     * 新文件
     * @author chenjc
     * @date 2024/4/19 10:57
     */
    private MultipartFile file;

}
