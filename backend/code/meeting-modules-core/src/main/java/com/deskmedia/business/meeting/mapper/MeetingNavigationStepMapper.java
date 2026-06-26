package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.MeetingNavigationStep;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Mapper
public interface MeetingNavigationStepMapper extends BaseMapper<MeetingNavigationStep> {

    /**
     * 查询某个会议步骤
     * @param meetingId
     * @return
     */
     MeetingNavigationStep findMeetingNavPst(@Param("meetingId") String meetingId);

    /**
     * 查询某个会议步骤 用于会议/模板 完善
     * @param meetingId 会议编号
     * @return
     */
     MeetingNavigationStep findNavigationItemIdPstBymeetingId(@Param("meetingId") String meetingId);

    /**
     * Description: 批量删除会议步骤
     * @Author Lidx -> 2018/12/7 11:50
     */
    void delAll(Map<String,Object> param);

}
