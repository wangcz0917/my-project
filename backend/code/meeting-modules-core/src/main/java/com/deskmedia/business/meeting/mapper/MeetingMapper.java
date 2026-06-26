package com.deskmedia.business.meeting.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.dto.MeetingDTO;
import com.deskmedia.enumer.MeetingStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Mapper
public interface MeetingMapper extends BaseMapper<Meeting> {


    /**
     * 根据条件获取会议列表
     *
     * @param params
     * @return java.util.List<com.deskmedia.business.meeting.entity.Meeting>
     * @author chenjc
     * @date 2024/5/14 10:36
     */
    IPage<Meeting> findMeetingListByParams(IPage<Meeting> page, @Param("params") Map<String, Object> params);

    /**
     * 根据条件获取会议列表
     *
     * @param meetingDTO
     * @return
     */
    List<Meeting> findMeetingListByMeetingDTO(@Param("meetingDTO") MeetingDTO meetingDTO);


    /**
     * Created with IntelliJ IDEA.
     * Description: 结束会议室中进行中的会议
     *
     * @param
     * @return
     * @Author:yangjh
     * @Date: 2018/9/28 13:35
     */
    void updateByStatus(@Param("roomNo") String roomNo, @Param("endedStatus") Integer endedStatus, @Param("progressStatus") Integer progressStatus);


    Integer findMeetingMaxSort(String roomNo);


    /**
     * 获取与当前时间最接近的会议
     *
     * @param roomNo
     * @param mStatus
     * @param mType
     * @param rStatus
     * @return
     */
    Meeting findMeetingByMinIntervalTime(@Param("roomNo") String roomNo, @Param("mStatus") List<Integer> mStatus, @Param("mType") Integer mType, @Param("rStatus") Integer rStatus);

    Meeting getMeetingById(@Param("id") String id);


    /**
     * 功能描述:根据会议id获取会议列表
     *
     * @Param: meetingIds
     * @Return:
     * @Author: zhouxiong
     * @Date: 2020/10/31
     */
    List<Meeting> findMeetingListByMeetingIds(@Param("meetingIds") List<String> meetingIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据条件查找会议
     *
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @Author:zhouxiong
     * @Date:2022年6月16日16:55:07
     */
    List<Meeting> findExternalMeeting(@Param("roomNo") String roomNo, @Param("externalKey") String externalKey, @Param("meetingName") String meetingName);

    /**
     * Created with IntelliJ IDEA.
     * Description: 当前人员查看的会议
     *
     * @return com.deskmedia.core.meeting.entity.Meeting
     * @Author:zhouxiong
     * @Date:2023年4月6日13:48:23
     */
    IPage<Meeting> findAttendMeetingListByParamsNew(IPage<Meeting> page, Map<String, Object> params);


    List<Meeting> findMeetingListByIds(@Param("meetingIds") List<String> meetingIds);

    List<Meeting> findMeetingListByRoomNosAndMeetingStatus(@Param("roomNos") List<String> roomNos, @Param("statuses") List<Integer> statuses);

    void updateMeetingStatusByIds(@Param("meetingIds") List<String> meetingIds, @Param("status") MeetingStatus status);

    /**
     * 获取钉钉日程会议
     *
     * @param dingScheduleId
     * @return
     */
    Meeting getScheduleMeeting(@Param("dingScheduleId") String dingScheduleId);

    List<Meeting> findProgressListByStatusAndNodeIds(@Param("meetingStatuses") List<Integer> meetingStatuses, @Param("nodeIds") List<String> nodeIds);

    /**
     * 获取会议室管理员管理的会议信息
     *
     * @param meetingIds
     * @param userId
     * @return
     */
    List<Meeting> getRoomManagerMeetingList(@Param("meetingIds") Set<String> meetingIds, @Param("userId") String userId);

    IPage<Meeting> findMyMeetingListPageByParams(IPage<Meeting> page, Map<String, Object> params);

    /**
     * 获取参加的会议
     * @param meetingIds
     * @param userId
     * @return java.util.List<com.deskmedia.business.meeting.entity.Meeting>
     * @author zhuzhengshuai
     * @date 2024/12/13
     */
    List<Meeting> getUserAttendMeetingList(@Param("meetingIds") Set<String> meetingIds, @Param("userId") String userId);
}
