package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class NoticeListRequest extends BaseRequest{


    @RequestField(describe = "用户id")
    private String userId;

    /**
     * 会议id 如果为空则获取所有会议下的通知
     */
    @RequestField(describe = "会议id")
    private String meetingId;

    /**
     * 议题id 如果为空则获取所有议题下的通知
     */
    @RequestField(describe = "议题id")
    private String topicId;


    /**
     * 通知类型
     * @see com.deskmedia.enumer.NoticeType
     */
    @RequestField(describe = "通知类型")
    private List<Integer> noticeTypes;

    @RequestField(describe = "当前页")
    private Integer pageNo;
    @RequestField(describe = "每页大小")
    private Integer pageSize;

    /**
     * 是否是微信请求，是则需要不设置查询通知类型的限制数据
     */
    @RequestField(describe = "是否是微信请求")
    private Boolean isWeChat;

}
