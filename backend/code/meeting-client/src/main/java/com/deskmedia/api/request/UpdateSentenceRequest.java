package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class UpdateSentenceRequest extends BaseRequest{
    public class SentenceInfo{
        @RequestField(describe = "id")
        private String id;
        @RequestField(describe = "标识")
        private String mark;
        @RequestField(describe = "内容")
        private String text;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getMark() {
            return mark;
        }

        public void setMark(String mark) {
            this.mark = mark;
        }
    }


    @RequestField(describe = "用户id")
    private String userId;
    @RequestField(describe = "段落id")
    private String paragraphId;
    @RequestField(describe = "句子列表")
    private List<SentenceInfo> updateSentences;
}
