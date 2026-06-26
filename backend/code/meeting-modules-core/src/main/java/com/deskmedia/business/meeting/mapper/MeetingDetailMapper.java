package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.MeetingDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface MeetingDetailMapper extends BaseMapper<MeetingDetail> {

    MeetingDetail findByMeetingId(@Param("meetingId") String meetingId);

    List<MeetingDetail> findListByMeetingIds(@Param("meetingIds") List<String> meetingIds);

}
