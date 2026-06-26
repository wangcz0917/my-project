package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class GetSentenceInfoRequest extends BaseRequest{
    @RequestField(describe = "句子id")
    private String sentenceId;
    @RequestField(describe = "段落id")
    private String paragraphId;
    @RequestField(describe = "句子标识")
    private String sentenceMark;

    public String getSentenceId() {
        return sentenceId;
    }

    public void setSentenceId(String sentenceId) {
        this.sentenceId = sentenceId;
    }

    public String getParagraphId() {
        return paragraphId;
    }

    public void setParagraphId(String paragraphId) {
        this.paragraphId = paragraphId;
    }

    public String getSentenceMark() {
        return sentenceMark;
    }

    public void setSentenceMark(String sentenceMark) {
        this.sentenceMark = sentenceMark;
    }
}
