package com.deskmedia.business.room.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomMeeting;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * @author yhb
 * @date 2019/5/6
 */
public interface RoomMeetingService extends BaseService<RoomMeeting> {


    /**
     * 建立会议与会议室关联
     * @param meetingId
     * @param mainRoomNo
     * @param branchRoomNos
     * @return void
     * @author chenjc
     * @date 2024/5/15 15:39
     */
    void saveRoomMeeting(String meetingId, String mainRoomNo, Set<String> branchRoomNos);

    /**
     * 根据会议id删除多会议室的中间表
     * @param meetingIdStringArray
     * @return void
     * @author YangAoDi
     * @date 2019/6/14 15:09
     */
    void  removeRoomMeetingByMeetingID(String meetingIdStringArray);

    /**
     * 根据开始会议之前会id与之后会议id查询会议中的会议室编号，用于刷新客户端
     * @param laterMeetingId
     * @param beforeMeetingId
     * @return java.util.List<java.lang.String>
     * @author YangAoDi
     * @date 2019/6/26 10:24
     */
    List<String> getRoomNosByBeforeAndLaterMeetingId(@Param("laterMeetingId") String laterMeetingId, @Param("beforeMeetingId") String beforeMeetingId);

    /**
     * 根据会议id查询会议室编号列表
     * @param meetingId
     * @return java.util.List<java.lang.String>
     * @author yezhendong
     * @date 2019/7/30
     */
    List<String> getRoomNosByMeetingId(String meetingId);

    /**
     * 根据会议室编号查询当前会议
     * @param roomNo
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @author yezhendong
     * @date 2019/9/6
     */
    Meeting getMeetingsByRoomNo(String roomNo);

    /**
     * 获取会议所在会议室
     * @param meetingIds
     * @return java.util.List<com.deskmedia.business.room.entity.RoomMeeting>
     * @author chenjc
     * @date 2024/4/25 16:58
     */
    List<RoomMeeting> findRoomMeetingListByMeetingIds(List<String> meetingIds);

    List<RoomMeeting> findRoomMeetingListByRoomNos(List<String> roomNos);


    List<Boardroom> findBoardroomByMeetingId(String meetingId);

    /**
     * 获取会议主会议室信息
     * @param meetingId
     * @return com.deskmedia.business.room.entity.Boardroom
     * @author chenjc
     * @date 2024/5/13 16:09
     */
    Boardroom findPrimaryBoardroomByMeetingId(String meetingId);

}
