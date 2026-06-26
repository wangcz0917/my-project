package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class MergeParagraphRequest extends BaseRequest{

    @RequestField(describe = "前一段id")
    private String preParagraphId;
    @RequestField(describe = "后一段id")
    private String lastParagraphId;


}
