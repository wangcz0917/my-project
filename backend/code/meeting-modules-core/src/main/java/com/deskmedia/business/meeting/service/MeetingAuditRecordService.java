//package com.deskmedia.business.meeting.service;
//
//import com.alibaba.fastjson.JSONObject;
//import com.deskmedia.base.BaseService;
//import com.deskmedia.business.meeting.entity.Meeting;
//import com.deskmedia.business.meeting.entity.MeetingAuditRecord;
//import com.deskmedia.business.room.entity.RoomMeeting;
//import com.deskmedia.business.user.entity.User;
//
//import org.springframework.lang.NonNull;
//
//import java.util.List;
//import java.util.Map;
//
//public interface MeetingAuditRecordService extends BaseService<MeetingAuditRecord>{
//
//
//	/**
//	 * 获取指定用户的会议审批记录
//	 * @author chenjiacheng
//	 * @since 2020/6/2 17:30
//	 * @param pageNo
//	 * @param pageSize
//	 * @param roomNo
//	 * @param userId
//	 * @param optionalConditions
//	 * @return com.github.pagehelper.IPage<com.alibaba.fastjson.JSONObject>
//	 */
//	IPage<JSONObject> findMeetingAuditRecordByUserId(Integer pageNo, Integer pageSize, String roomNo, String userId, Map<String, Object> optionalConditions);
//
//
//	/**
//	 * 根据会议id删除审核记录
//	 * @author chenjiacheng
//	 * @since 2020/6/3 11:07
//	 * @param meetingIds
//	 * @return void
//	 */
//	void deleteMeetingAuditRecordByMeetingIds(List<String> meetingIds);
//
//	/**
//	 * 根据审核id删除审核记录
//	 * @author chenjiacheng
//	 * @since 2020/6/3 11:07
//	 * @param auditIds
//	 * @return void
//	 */
//	void deleteMeetingAuditRecordByAuditIds(List<String> auditIds);
//
//	/**
//	 * 根据会议id修改审核状态
//	 * @author chenjiacheng
//	 * @since 2020/6/3 11:07
//	 * @param meetingIds
//	 * @param auditRecordStatus {@link com.deskmedia.enumer.MeetingAuditStatus}
//	 * @return void
//	 */
//	void updateMeetingAuditRecordStatusByMeetingIds(List<String> meetingIds, Integer auditRecordStatus);
//
//	/**
//	 * 更新审核状态
//	 * @author chenjiacheng
//	 * @since 2020/6/3 11:30
//	 * @param meetingAuditRecord
//	 * @param remind 是否发送提醒 为true时预约必须设置提醒类型才能发送
//	 * @return void
//	 */
//	void updateMeetingAuditStatus(MeetingAuditRecord meetingAuditRecord, String meetingAppointId, String currentUserId , @NonNull Boolean remind);
//
//	/**
//	 * 获取指定会议的审核记录
//	 * 按审核级别排升序
//	 * @author chenjiacheng
//	 * @since 2020/6/23 11:02
//	 * @param meetingId
//	 * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingAuditRecord>
//	 */
//	List<MeetingAuditRecord> findMeetingAuditRecord(String meetingId);
//
//	/**
//	 * 1.根据预约信息创建下一级审核信息
//	 * @author chenjiacheng
//	 * @since 2020/6/11 10:06
//	 * @param meetingAppoint
//	 * @param nextAuditLevel 下一审核级别
//	 * @return 为true表示成功创建了下一级审核信息，为false表示没有下级审批了
//	 */
//	//boolean createNextAuditRecord(MeetingAppoint meetingAppoint, Integer nextAuditLevel);
//
//	/**
//	 * 获取会议的审核详细信息
//	 * @author chenjiacheng
//	 * @since 2020/7/3 13:33
//	 * @param meetingId
//	 * @return com.deskmedia.core.meeting.entity.Meeting
//	 */
//	Meeting findMeetingAuditDetail(String meetingId, Boolean isPower, String userId);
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
//	List<User> findAuditUsers(String meetingId, Integer auditStatus);
//
//
//	/**
//	 * 获取指定会议的审核记录
//	 * 按审核级别排升序
//	 * @author chenjiacheng
//	 * @since 2020/6/23 11:02
//	 * @param meetingId
//	 * @param optionalConditions 一些非必填的参数
//	 * @return java.util.List<com.deskmedia.core.meeting.entity.MeetingAuditRecord>
//	 */
//	List<MeetingAuditRecord> findMeetingAuditRecord(String meetingId, Map<String, Object> optionalConditions);
//
//	boolean updateMeetingAudit(MeetingAuditRecord meetingAuditRecord);
//	//查询审核数量（有效的会议）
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
//	/**
//	 * 获取当前会议的审核记录
//	 * @param meetingId
//	 * @return
//	 */
//	MeetingAuditRecord findMeetingAuditRecordByMeetingId(String meetingId);
//}
