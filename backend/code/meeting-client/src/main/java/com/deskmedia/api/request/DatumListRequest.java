package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.Set;

@Data
public class DatumListRequest extends BaseRequest{

    /**
     * 会议id
     */
    @RequestField(describe = "会议id")
    private String meetingId;

    /**
     * 议题id列表，如果不传入该参数则会议中全部议题资料，反之则获取指定议题下的资料
     */
    @RequestField(describe = "议题id列表")
    private Set<String> topicIds;

    /**
     * 用户id，用于过滤数据过滤（用户资料访问权限控制、用户个人新文件）
     */
    @RequestField(describe = "用户id")
    private String userId;

    /**
     * 资料目录id，值为0表示直接挂在议题下的资料
     */
    @RequestField(describe = "资料目录id")
    private String catalogueId;

}
