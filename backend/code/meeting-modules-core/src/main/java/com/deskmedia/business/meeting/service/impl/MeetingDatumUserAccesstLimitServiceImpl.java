package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.MeetingDatumUserAccessLimit;
import com.deskmedia.business.meeting.mapper.MeetingDatumUserAccesstLimitMapper;
import com.deskmedia.business.meeting.service.MeetingDatumUserAccesstLimitService;
import com.deskmedia.enumer.DatumAccessLimitEnum;
import com.deskmedia.enumer.DatumAllowOpt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
//import tk.mybatis.mapper.weekend.Weekend;
//import tk.mybatis.mapper.weekend.WeekendCriteria;

import java.util.*;


@Service
public class MeetingDatumUserAccesstLimitServiceImpl extends BaseServiceImpl<MeetingDatumUserAccesstLimitMapper, MeetingDatumUserAccessLimit> implements MeetingDatumUserAccesstLimitService {


    @Autowired
    private MeetingDatumUserAccesstLimitMapper meetingDatumUserAccesstLimitMapper;



    @Override
    public void deleteByMeetingDatumIds(Set<String> meetingDatumIds) {
        if(CollUtil.isNotEmpty(meetingDatumIds)){
            return;
        }
//        Weekend<MeetingDatumUserAccessLimit> weekend = Weekend.of(MeetingDatumUserAccessLimit.class);
//        WeekendCriteria<MeetingDatumUserAccessLimit, Object> weekendCriteria = weekend.weekendCriteria();
//        weekendCriteria.andIn(MeetingDatumUserAccessLimit::getMeetingDatumId, meetingDatumIds);
//        super.deleteByExample(weekend);
        super.remove(new LambdaQueryWrapperX<MeetingDatumUserAccessLimit>()
                .in(MeetingDatumUserAccessLimit::getMeetingDatumId, meetingDatumIds));
    }

    @Override
    public List<String> findDatumUserAccesstLimitByDatumId(String datumId) {
        return meetingDatumUserAccesstLimitMapper.findDatumUserAccesstLimitByDatumId(datumId);
    }

    @Override
    public Map<String, MeetingDatumUserAccessLimit> findDatumUserAccesstLimitMapByDatumIdList(List<String> meetingDatumIds, String userId) {
        if(CollUtil.isEmpty(meetingDatumIds)){
            return new HashMap<>();
        }
        return meetingDatumUserAccesstLimitMapper.findDatumUserAccesstLimitMapByDatumIdList(meetingDatumIds, userId);
    }

    @Override
    public void saveMeetingDatumUserAccessLimit(MeetingDatum meetingDatum, Map<DatumAllowOpt, Set<String>> datumAllowOptSetMap) {

        super.removePhysicalByFieldValues(MeetingDatumUserAccessLimit.Fields.meetingDatumId, Collections.singleton(meetingDatum.getPkid()));

        Integer accessLimit = meetingDatum.getAccessLimit();
        if(DatumAccessLimitEnum.SPECIFY_USER.getValue().equals(accessLimit)){

            //计算每个用户对资料的访问权限
            Map<String, Integer> userAllowOptMap = new HashMap<>();
            datumAllowOptSetMap.forEach((datumAllowOpt, userIds) -> {
                userIds.forEach(userId -> {
                    userAllowOptMap.put(userId, Optional.ofNullable(userAllowOptMap.get(userId)).orElse(0) + datumAllowOpt.getValue());
                });
            });

            List<MeetingDatumUserAccessLimit> meetingDatumUserAccessLimits = new ArrayList<>();
            userAllowOptMap.forEach((userId, datumAllowValue) -> {
                MeetingDatumUserAccessLimit meetingDatumUserAccessLimit = new MeetingDatumUserAccessLimit();
                meetingDatumUserAccessLimit.setMeetingDatumId(meetingDatum.getPkid());
                meetingDatumUserAccessLimit.setUserId(userId);
                meetingDatumUserAccessLimit.setAllowOperate(datumAllowValue);
                meetingDatumUserAccessLimits.add(meetingDatumUserAccessLimit);
            });
            super.saveBatch(meetingDatumUserAccessLimits);
        }
    }
}
