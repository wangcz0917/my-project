//package com.deskmedia.business.meeting.mapper;
//
//import com.deskmedia.base.BaseMapper;
//import com.deskmedia.business.meeting.entity.Meeting;
//import com.deskmedia.business.meeting.entity.MeetingAuditRecord;
//import com.deskmedia.business.room.entity.RoomMeeting;
//import com.deskmedia.business.user.entity.User;
//import org.apache.ibatis.annotations.Param;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//import java.util.Map;
//
//@Mapper
//public interface MeetingAuditRecordMapper extends BaseMapper<MeetingAuditRecord>{
//
//
//	/**
//	 * 获取指定用户的会议审批记录
//	 * @author chenjiacheng
//	 * @since 2020/6/2 17:53
//	 * @param roomNo
//	 * @param userId
//	 * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingAuditRecord>
//	 */
//	List<MeetingAuditRecord> findMeetingAuditRecordByUserId(@Param("roomNo") String roomNo, @Param("userId") String userId, @Param("optionalConditions") Map<String, Object> optionalConditions);
//
//
//	/**
//	 * 根据会议id删除审核记录
//	 * @author chenjiacheng
//	 * @since 2020/6/3 11:07
//	 * @param meetingIds
//	 * @return void
//	 */
//	void deleteMeetingAuditRecordByMeetingIds(@Param("meetingIds") List<String> meetingIds);
//
//
//	/**
//	 * 根据审核id删除审核记录
//	 * @author chenjiacheng
//	 * @since 2020/6/3 11:07
//	 * @param auditIds
//	 * @return void
//	 */
//	void deleteMeetingAuditRecordByAuditIds(@Param("auditIds") List<String> auditIds);
//
//	/**
//	 * 根据会议id获取审核记录
//	 * 结果按主键升序排列
//	 * @author chenjiacheng
//	 * @since 2020/6/11 10:30
//	 * @param meetingId
//	 * @param optionalConditions
//	 * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingAuditRecord>
//	 */
//	List<MeetingAuditRecord> findMeetingAuditRecordByMeetingId(@Param("meetingId") String meetingId, @Param("optionalConditions") Map<String, Object> optionalConditions);
//
//	/**
//	 * 删除同级别的其他审批记录
//	 * @author chenjiacheng
//	 * @since 2020/6/11 11:50
//	 * @param meetingId
//	 * @param level
//	 * @param currentAuditRecordId
//	 * @return void
//	 */
//	void deleteSameLevelOtherAuditRecord(@Param("meetingId") String meetingId, @Param("level") Integer level, @Param("currentAuditRecordId") String currentAuditRecordId);
//
//	/**
//	 * 根据会议id修改审核状态
//	 * @author chenjiacheng
//	 * @since 2020/6/3 11:07
//	 * @param meetingIds
//	 * @param auditRecordStatus {@link com.deskmedia.enumer.MeetingAuditStatus}
//	 * @return void
//	 */
//	void updateMeetingAuditRecordStatusByMeetingIds(@Param("meetingIds") List<String> meetingIds, @Param("auditRecordStatus") Integer auditRecordStatus);
//
//
//	/**
//	 * 获取指定会议的审核记录
//	 * @author chenjiacheng
//	 * @since 2020/6/23 11:02
//	 * @param meetingId
//	 * @param optionalConditions
//	 * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingAuditRecord>
//	 */
//	List<MeetingAuditRecord> findMeetingAuditRecord(@Param("meetingId") String meetingId, @Param("optionalConditions") Map<String, Object> optionalConditions);
//
//	/**
//	 * 获取会议的审核详细信息
//	 * @author chenjiacheng
//	 * @since 2020/7/3 13:33
//	 * @param meetingId
//	 * @return com.deskmedia.core.meeting.entity.Meeting
//	 */
//	Meeting findMeetingAuditDetail(String meetingId);
//
//
//	/**
//	 * 获取会议的审核的用户列表
//	 * 按审核级别排升序
//	 * @author chenjiacheng
//	 * @since 2020/7/6 15:10
//	 * @param meetingId
//	 * @param auditStatus 为NULL表示全部状态 {@link com.deskmedia.enumer.MeetingAuditStatus}
//	 * @return java.util.List<com.deskmedia.core.user.entity.User>
//	 */
//	List<User> findAuditUsers(@Param("meetingId") String meetingId, @Param("auditStatus") Integer auditStatus);
//
//    void deleteOtherAuditRecord(@Param("meetingId") String meetingId, @Param("pkid") String pkid);
//
//	Integer queryCountEffective(MeetingAuditRecord meetingAuditRecord);
//
//	/**
//	 * 根据审批记录查询对应的会议室信息集合
//	 *
//	 * @param meetingAuditRecord
//	 * @return java.util.List<com.deskmedia.core.room.entity.RoomMeeting>
//	 * @author yangaodi
//	 * @date 2021/7/12
//	 */
//	List<RoomMeeting> findMeetingRoomListByAuditRecord(MeetingAuditRecord meetingAuditRecord);
//
//	MeetingAuditRecord findAuditRecordByMeetingId(@Param("meetingId")String meetingId);
//}
