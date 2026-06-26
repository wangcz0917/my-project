package com.deskmedia.business.meeting.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.business.meeting.entity.MeetingDatumPage;
import com.deskmedia.dto.CommentCanvasDataDTO;

import java.util.List;
import java.util.Set;

public interface MeetingDatumPageService extends BaseService<MeetingDatumPage> {

    boolean getFileSaveConfig(String meetingDatumId);

    void deleteByMeetingDatumIds(Set<String> meetingDatumIds);

    /**
     *  通过文件id 按照页码排序查找所有切页
     * @param meetingDatumId
     * @return java.util.List<com.deskmedia.core.meeting.entity.DatumPage>
     * @author yhb
     * @date 2019/2/27 0027
     */
    List<MeetingDatumPage>  getDatumPageOrderByPageNumber(String meetingDatumId);

    /**
     * 通过会议资料id集合获取资料页
     * @Author chenjiacheng
     * @Date 2019/9/26 13:27
     * @param meetingDatumIds
     * @return java.util.List<com.deskmedia.core.meeting.entity.DatumPage>
     */





}
