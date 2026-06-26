package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class SearchComprehensiveRequest extends BaseRequest{

    /**
     * 搜索内容
     */
    @RequestField(describe = "搜索内容")
    private String search;

    /**
     * 搜索某个会议内的数据
     */
    @RequestField(describe = "会议id")
    private String meetingId;
}
