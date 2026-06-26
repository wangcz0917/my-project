package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.meeting.entity.MeetingDetail;
import com.deskmedia.business.meeting.mapper.MeetingDetailMapper;
import com.deskmedia.business.meeting.service.MeetingDetailService;
import com.deskmedia.exception.OtherException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MeetingDetailServiceImpl extends BaseServiceImpl<MeetingDetailMapper, MeetingDetail> implements MeetingDetailService {

    @Autowired
    private MeetingDetailMapper meetingDetailMapper;

    @Override
    public MeetingDetail findByMeetingId(String meetingId) {
        if(!BaseEntity.validPrimaryKey(meetingId)){
            return null;
        }
        return meetingDetailMapper.findByMeetingId(meetingId);
    }

    @Override
    public List<MeetingDetail> findListByMeetingIds(List<String> meetingIds) {
        if(CollUtil.isEmpty(meetingIds)){
            return new ArrayList<>();
        }
        return meetingDetailMapper.findListByMeetingIds(meetingIds);
    }

    @Override
    public void saveMeetingDetail(String meetingId, MeetingDetail meetingDetail) {


        if(!BaseEntity.validPrimaryKey(meetingId)){
            throw new OtherException("会议id不能为空");
        }

        //在此处统一设置会议id防止会议id更新丢失
        meetingDetail.setMeetingId(meetingId);

        //修改
        if(BaseEntity.validPrimaryKey(meetingDetail.getPkid())){
            super.updateById(meetingDetail);
        }
        //添加
        else{
            super.save(meetingDetail);
        }
    }

    @Override
    public void deleteAll(List<String> meetingDetailIds) {
        super.removeByIds(meetingDetailIds);
    }
}
