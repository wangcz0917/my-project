package com.deskmedia.api.request;

import com.alibaba.fastjson.annotation.JSONField;
import com.deskmedia.annotation.RequestField;
import com.deskmedia.enumer.NotificationMethod;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class MeetingSaveMeetingRequest extends BaseRequest{

    /**
     * 会议id 修改时使用
     */
    @RequestField(describe = "会议id")
    private String meetingId;
    @RequestField(describe = "会议室编号")
    private String roomNo;
    @RequestField(describe = "会议名称")
    private String meetingName;
    @RequestField(describe = "开始时间")
    private String startDate;
    @RequestField(describe = "结束时间")
    private String endData;


    /**
     * 会议提醒方式
     * @see NotificationMethod
     */
    @RequestField(describe = "会议提醒方式")
    private Set<Integer> remindTypes;

    /**
     * 会议简介
     */
    @RequestField(describe = "会议简介")
    private String introduction;

    /**
     * 参会人员id集合
     */
    @RequestField(describe = "参会人员id集合")
    private Set<String> attendUserIds;

    /**
     * 参会部门id集合
     */
    @RequestField(describe = "参会部门id集合")
    private Set<String> attendDepartmentIds;

    /**
     * 议题列表
     */
    @RequestField(describe = "议题列表")
    private List<Topic> topicList;


    /**
     * 议题参数结构
     */
    @Data
    public static class Topic{

        @RequestField(describe = "议题id")
        private String id;
        @RequestField(describe = "议题名称")
        private String title;

        /**
         * 删除标记
         */
        @RequestField(describe = "删除标记")
        private Boolean deleted;

    }

}
