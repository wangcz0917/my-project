package com.deskmedia.business.meeting.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.MeetingDetail;

import java.util.List;

public interface MeetingDetailService extends BaseService<MeetingDetail> {

    MeetingDetail findByMeetingId(String meetingId);

    List<MeetingDetail> findListByMeetingIds(List<String> meetingIds);

    /**
     * 保存会议详细信息 根据主键是否为空进行添加或修改
     * @param meetingId 会议id不能为空
     * @param meetingDetail
     * @return void
     * @author chenjc
     * @date 2023/10/18 19:50
     */
    void saveMeetingDetail(String meetingId, MeetingDetail meetingDetail);

    /**
     * 删除会议详情
     * @param meetingDetailIds
     * @return void
     * @author chenjc
     * @date 2023/11/1 11:19
     */
    void deleteAll(List<String> meetingDetailIds);
}
