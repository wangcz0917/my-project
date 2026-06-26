package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.business.voice.entity.VoiceSentence;
import com.deskmedia.base.BaseRequest;
import lombok.Data;
import java.util.List;

@Data
public class UpdateScentenceForParagraphRequest extends BaseRequest{

    /**
     * 用户名
     */
    @RequestField(describe = "用户名")
    private String userName;
    /**
     * 用户id
     */
    @RequestField(describe = "用户id")
    private String userId;

    private List<VoiceSentence> sentences;

    /**
     * 段落id
     */
    @RequestField(describe = "段落id")
    private String paragraphId;



}
