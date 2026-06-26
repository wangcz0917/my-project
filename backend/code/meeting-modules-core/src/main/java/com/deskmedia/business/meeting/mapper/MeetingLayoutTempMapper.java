package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.MeetingLayoutTemp;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface MeetingLayoutTempMapper extends BaseMapper<MeetingLayoutTemp> {

    public List<MeetingLayoutTemp> findMeetingLayoutTempByMeetingId(String meetingId);

    /**
     * Description: 会议前后屏布局
     * @Author Lidx -> 2018/12/7 13:11
     */
    void delAll(Map<String,Object> param);

    void delByTempid(String tempId);
}
