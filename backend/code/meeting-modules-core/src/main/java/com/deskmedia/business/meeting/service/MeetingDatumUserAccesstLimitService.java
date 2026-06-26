package com.deskmedia.business.meeting.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.business.meeting.entity.MeetingDatumUserAccessLimit;
import com.deskmedia.enumer.DatumAllowOpt;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface MeetingDatumUserAccesstLimitService extends BaseService<MeetingDatumUserAccessLimit> {


    void deleteByMeetingDatumIds(Set<String> meetingDatumIds);

    /**
     * 功能描述: 查询该资料获取访问权限人员
     * @param:
     * @return:
     * @auther:
     * @date:
     */
    List<String> findDatumUserAccesstLimitByDatumId(String datumId);


    /**
     * 获取用户对指定资料的访问权限
     * @param meetingDatumIds
     * @param userId
     * @return java.util.List<com.deskmedia.business.meeting.entity.MeetingDatumUserAccesstLimit>
     * @author chenjc
     * @date 2023/12/26 14:25
     */
    Map<String, MeetingDatumUserAccessLimit> findDatumUserAccesstLimitMapByDatumIdList(List<String> meetingDatumIds, String userId);


    void saveMeetingDatumUserAccessLimit(MeetingDatum meetingDatum, Map<DatumAllowOpt, Set<String>> datumAllowOptSetMap);
}
