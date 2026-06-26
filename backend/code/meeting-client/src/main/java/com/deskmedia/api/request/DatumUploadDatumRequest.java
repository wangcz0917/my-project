package com.deskmedia.api.request;

import com.alibaba.fastjson.annotation.JSONField;
import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class DatumUploadDatumRequest extends BaseRequest{

    @RequestField(describe = "会议议题id")
    private String meetingTopicId;

    private MultipartFile file;
}
