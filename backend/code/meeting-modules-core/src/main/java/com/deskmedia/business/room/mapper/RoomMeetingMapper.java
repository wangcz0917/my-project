package com.deskmedia.business.room.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.room.entity.RoomMeeting;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author yhb
 * @date 2019/5/6
 */
@Mapper
public interface RoomMeetingMapper extends BaseMapper<RoomMeeting> {

    /**
     * 根据会议id删除多会议室的中间表
     * @param meetingIdStringArray
     * @return void
     * @author YangAoDi
     * @date 2019/6/14 15:10
     */
    void  removeRoomMeetingByMeetingID(@Param("meetingIdStringArray") String meetingIdStringArray);

    /**
     * 根据开始会议之前会id与之后会议id查询会议中的会议室编号，用于刷新客户端
     * @param laterMeetingId
     * @param beforeMeetingId
     * @return java.util.List<java.lang.String>
     * @author YangAoDi
     * @date 2019/6/26 10:24
     */
    List<String> getRoomNosByBeforeAndLaterMeetingId(@Param("laterMeetingId") String laterMeetingId,@Param("beforeMeetingId") String beforeMeetingId);

    /**
     * 根据会议id查询会议室编号列表
     * @param meetingId
     * @return java.util.List<java.lang.String>
     * @author yezhendong
     * @date 2019/7/30
     */
    List<String> getRoomNosByMeetingId(@Param("meetingId") String meetingId);

    /**
     * 根据会议室编号查询当前会议
     * @param roomNo
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @author yezhendong
     * @date 2019/9/6
     */
    Meeting getMeetingsByRoomNo(String roomNo);

    List<RoomMeeting> findRoomMeetingListByMeetingIds(@Param("meetingIds") List<String> meetingIds);

    List<RoomMeeting> findRoomMeetingListByRoomNos(@Param("roomNos") List<String> roomNos);
}
