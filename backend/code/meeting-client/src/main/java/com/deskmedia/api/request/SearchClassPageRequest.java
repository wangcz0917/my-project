package com.deskmedia.api.request;

import com.alibaba.fastjson.annotation.JSONField;
import com.deskmedia.annotation.RequestField;
import com.deskmedia.dto.EsPageIndex;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

@Data
public class SearchClassPageRequest extends BaseRequest{

    /**
     * 搜索类型
     */
    @RequestField(describe = "搜索类型")
    private Integer type;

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

    /**
     * 每页条数
     */
    @RequestField(describe = "每页条数")
    private Integer pageSize;

    /**
     * 分页开始数据
     */
    @JSONField(name = "pageIndex")
    @RequestField(describe = "分页开始数据")
    private EsPageIndex pageIndex;

}
