package com.deskmedia.business.meeting.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.Datum;
import com.deskmedia.business.meeting.entity.Meeting;

import java.util.List;

public interface DatumService extends BaseService<Datum> {


    /**
     *功能描述 添加附件信息
     * @author wbb
     * @date 2019/12/12
     * @param meeting 会议对象
     * @param topicId  议题对象
    zi     * @return void
     */
    void addMeetingDatum(Meeting meeting,String topicId, List<Datum> datumList);

    /**
     * 文件发送邮件给对应的人员
     *
     * @param uploadRoot
     * @param datumIdList
     * @param userIdList
     * @return void
     * @author yangaodi
     * @date 2022/4/18 11:19:59
     */
    boolean fileSendMailGiveUser(String uploadRoot, List<String> datumIdList, List<String> userIdList);

    List<Datum> findDatumByIds(List<String> datumIds);
}
