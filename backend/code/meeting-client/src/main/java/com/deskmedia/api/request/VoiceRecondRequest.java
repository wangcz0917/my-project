package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class VoiceRecondRequest extends BaseRequest{

    /**
     * 会议id
     */
    @RequestField(describe = "会议id")
    private String meetingId;

    /**
     * 议题id列表
     */
    @RequestField(describe = "选项状态")
    private List<Integer> opinionStatus;

    /**
     * 目录上级id
     */
    @RequestField(describe = "议题id列表")
    private List<String> topicIds;

    @RequestField(describe = "用户id")
    private List<String> userIds;

    @RequestField(describe = "当前页")
    private int pageNo;
    @RequestField(describe = "每页条数")
    private int pageSize;

}
