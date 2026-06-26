package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class DatumCatalogueListRequest extends BaseRequest{

    /**
     * 会议id
     */
    @RequestField(describe = "会议id")
    private String meetingId;

    /**
     * 议题id列表
     */
    @RequestField(describe = "议题id")
    private List<String> topicIds;

    /**
     * 目录上级id
     */
    @RequestField(describe = "目录上级id")
    private String catalogueParentId;

}
