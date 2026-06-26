package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.enumer.MeetingStatus;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class MeetingUserMeetingRequest extends BaseRequest{

    /**
     * 默认搜素的会议状态
     */
    public static List<Integer> DEFAULT_FILTER_MEETING_STATUSES = new ArrayList<>();


    static {

        DEFAULT_FILTER_MEETING_STATUSES.add(MeetingStatus.notStarted.getValue());
        DEFAULT_FILTER_MEETING_STATUSES.add(MeetingStatus.progress.getValue());
        DEFAULT_FILTER_MEETING_STATUSES.add(MeetingStatus.ended.getValue());
        DEFAULT_FILTER_MEETING_STATUSES.add(MeetingStatus.canceled.getValue());
        DEFAULT_FILTER_MEETING_STATUSES.add(MeetingStatus.SHZ.getValue());
        DEFAULT_FILTER_MEETING_STATUSES.add(MeetingStatus.SHJJ.getValue());
        DEFAULT_FILTER_MEETING_STATUSES.add(MeetingStatus.prepare.getValue());

    }

    @RequestField(describe = "用户id")
    private String userId;

    @RequestField(describe = "开始时间")
    private String openDate;
    @RequestField(describe = "结束时间")
    private String closeDate;

    /**
     * 搜索关键字
     */
    @RequestField(describe = "搜索关键字")
    private String search;

    /**
     * 会议状态列表
     */
    @RequestField(describe = "会议状态列表")
    private List<Integer> statuses;
}
