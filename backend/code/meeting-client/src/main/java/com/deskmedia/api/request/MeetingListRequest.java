package com.deskmedia.api.request;

import com.deskmedia.annotation.RequestField;
import com.deskmedia.base.BaseRequest;
import lombok.Data;

import java.util.List;

@Data
public class MeetingListRequest extends BaseRequest{

    /**
     * 参会用户id
     */
    @RequestField(describe = "参会用户id")
    private String attendUserId;

    /**
     * 会议室编号列表
     */
    @RequestField(describe = "会议室编号列表")
    private List<String> roomNos;

    /**
     * 会议状态列表
     */
    @RequestField(describe = "会议状态列表")
    private List<Integer> meetingStatuses;

    /**
     * 会议开始日期 格式 yyyy-MM-dd
     */
    @RequestField(describe = "会议开始日期")
    private String openDate;

    /**
     * 会议结束日期 格式 yyyy-MM-dd
     */
    @RequestField(describe = "会议结束日期")
    private String closeDate;

    /**
     * 会议开始时间 格式 yyyy-MM-dd HH:mm:ss
     */
    @RequestField(describe = "会议开始时间")
    private String openTime;

    /**
     * 会议结束时间 格式 yyyy-MM-dd HH:mm:ss
     */
    @RequestField(describe = "会议结束时间")
    private String closeTime;

    @RequestField(describe = "当前页")
    private Integer pageNo;
    @RequestField(describe = "每页条数")
    private Integer pageSize;

    @RequestField(describe = "搜索条件")
    private String search;

    @RequestField(describe = "创建人id")
    private String creatorId;

    @RequestField(describe = "发起人id")
    private String originatorId;

    /**
     * 会议有关用户id，包括参会用户、创建人、发起人
     */
    @RequestField(describe = "会议有关用户id")
    private String meetingRelatedUserId;

}
