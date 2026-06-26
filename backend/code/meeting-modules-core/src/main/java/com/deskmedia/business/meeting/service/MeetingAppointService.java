//package com.deskmedia.business.meeting.service;
//
//import com.alibaba.fastjson.JSONObject;
//import com.deskmedia.base.BaseService;
//import com.deskmedia.base.ResultBean;
//import com.deskmedia.business.meeting.entity.Meeting;
//import com.deskmedia.business.meeting.entity.MeetingAppoint;
//import com.deskmedia.business.user.entity.User;
//import com.deskmedia.dto.ClientMeetingSaveDto;
//import com.deskmedia.dto.MeetingCopyDto;
//import com.deskmedia.enumer.MeetingOperationWarEnum;
//import com.deskmedia.exception.OtherException;
//
//
//import java.util.Date;
//import java.util.List;
//import java.util.Map;
//import java.util.Set;
//
//public interface MeetingAppointService extends BaseService<MeetingAppoint>{
//
//
//	/**
//	 * 根据会议模板创建预约会议
//	 * @author chenjiacheng
//	 * @since 2020/6/2 11:21
//	 * @param meetingCopyDto 复制会议模板所需要的信息
//	 * @param meetingAppoint 会议预约信息
//	 * @param cutImgPath 切图路径
//	 * @param layoutTemplatePath 会议模板路径
//	 * @param attendUserIds 参会人员id集合
//	 * @return 会议预约及会议信息
//	 */
//	public MeetingAppoint createAppointMeeting(MeetingCopyDto meetingCopyDto, MeetingAppoint meetingAppoint, String cutImgPath, String layoutTemplatePath, Set<String> attendUserIds,Boolean isClient) throws OtherException;
//
//
//	/**
//	 * 重新发起预约会议信息
//	 * @author chenjiacheng
//	 * @since 2020/6/2 10:14
//	 */
//	public Meeting updateReissueMeeting(ClientMeetingSaveDto clientMeetingSaveDto, String currentUserId) throws OtherException;
//
//
//
//
//	/**
//	 * 获取指定用户的会议预约记录
//	 * @author chenjiacheng
//	 * @since 2020/6/2 17:30
//	 * @param pageNo
//	 * @param pageSize
//	 * @param roomNo
//	 * @param userId
//	 * @param optionalConditions
//	 * @return com.github.pagehelper.IPage<com.alibaba.fastjson.JSONObject>
//	 */
//	IPage<JSONObject> findMeetingAppointByUserId(Integer pageNo, Integer pageSize, String roomNo, String userId, Map<String, Object> optionalConditions);
//
//
//	/**
//	 * 根据预约id查询进行中的会议数量
//	 * @author chenjiacheng
//	 * @since 2020/6/3 10:26
//	 * @param appointIds 预约id
//	 * @param meetingProcessStatus 进行中的会议状态 {@link com.deskmedia.enumer.MeetingStatus#progress}
//	 * @return int
//	 */
//	Integer findProcessMeetingByAppointId(List<String> appointIds, Integer meetingProcessStatus);
//
//
//
//	/**
//	 * 根据预约信息删除预约
//	 * @author chenjiacheng
//	 * @since 2020/6/3 10:26
//	 * @param meetingAppoints 预约信息
//	 * @return int
//	 */
//	void deleteByAppointList(List<MeetingAppoint> meetingAppoints);
//
//
//	/**
//	 * 根据预约id取消预约
//	 * @author chenjiacheng
//	 * @since 2020/6/11 13:46
//	 * @param appointIds
//	 * @param currentUserId
//	 * @return void
//	 */
//	void updateCancelByAppointIds(List<String> appointIds, String currentUserId);
//
//	/**
//	 * 根据预约id获取预约信息
//	 * @author chenjiacheng
//	 * @since 2020/6/3 10:26
//	 * @param appointIds 预约id
//	 * @return int
//	 */
//	List<MeetingAppoint> findMeetingAppointByIds(List<String> appointIds);
//
//	/**
//	 * 根据会议id获取预约信息
//	 * @author chenjiacheng
//	 * @since 2020/6/3 10:26
//	 * @param meetingIds 预约id
//	 * @return int
//	 */
//	List<MeetingAppoint> findMeetingAppointByMeetingIds(List<String> meetingIds);
//
//
//
//	/**
//	 * 更新预约会议信息
//	 * @param meeting
//	 * @param isReissueAppoint 是否重新发起
//	 * @param isUpdateDatetime 是否修改了会议时间 如果修改了则发送会议变更提醒
//	 * @param currentUserId 当前用户
//	 * @author chenjiacheng
//	 * @since 2020/6/2 10:14
//	 */
//	public void updateAppointMeeting(Meeting meeting, Boolean isReissueAppoint, Boolean isUpdateDatetime, String currentUserId) throws OtherException;
//
//	/**
//	 * @params: meeting  会议类
//	 * @params operationWay 操作途径
//	 * @author: huangqiang
//	 * @date: 2019/4/17-11:13
//	 * @description 预约会议
//	 */
//	ResultBean addPointMeeting(Meeting meeting, MeetingOperationWarEnum operationWay);
//
//	/**
//	 * 拖动重新编辑预约会议
//	 * @param meeting 会议
//	 * @param operationWay 操作途径 （0代表后端,1会控,2代表门牌）
//	 * @author huangqiang
//	 */
//	ResultBean updateMeetingAndMeetingOrder(Meeting meeting,MeetingOperationWarEnum operationWay);
//
//	/**
//	 *
//	 * @param userId 用户编号
//	 * @param boardroomId 会议室编号
//	 * @param startTime 开始时间
//	 * @param endTime 结束时间
//	 * @param auditStatus 审核状态
//	 * @param search 根据名称搜索
//	 * @param sysPage 第几页
//	 * @param sysRows 每页条数
//	 * @author: huangqiang
//	 * @date: 2019/5/24-14:06
//	 * @description 个人中心->得到我预约的会议
//	 */
//	IPage<MeetingAppoint> getMyOrderMeetings(String userId,String boardroomId, Date startTime, Date endTime,Integer auditStatus, String search, Integer sysPage, Integer sysRows);
//
//	/**
//	 *  获取用户管理的会议室ids
//	 * @param currentUser 用户
//	 * @return  类型 预约还是管理 使用枚举
//	 */
//	public List<String> getCurrentUserBoardroomIds(User currentUser,Integer type);
//
//	/**
//	 * 微信查询所有自己参加过的会议id
//	 *
//	 * @param userId
//	 * @return java.util.List<java.lang.Integer>
//	 * @author yangaodi
//	 * @date 2021/12/30 13:33:48
//	 */
//	List<String> wxFindAllOneselfJoinMeetingIds(String userId);
//
//	/**
//	 * 微信查询发起人与创建人是自己的所有预约的会议id
//	 *
//	 * @param userId
//	 * @return java.util.List<java.lang.Integer>
//	 * @author yangaodi
//	 * @date 2021/12/30 13:33:48
//	 */
//	List<String> wxFindAllOneselfReserveMeetingIds(String userId);
//
//
//	/**
//	 * 审核会议
//	 * @param meetingOrderId
//	 * @param auditStatus
//	 * @param auditRemark
//	 * @return
//	 */
//	ResultBean updateAuditMeeting(User user,String meetingOrderId, Integer auditStatus, String auditRemark);
//
//	/**
//	 * 取消会议
//	 * @param meetingOrderId
//	 * @return
//	 */
//	ResultBean updateCancel(User user, String meetingOrderId);
//
//
//	/**
//	 * 获取审核的会务人员id集合数据
//	 *
//	 * @param
//	 * @return java.util.List<com.deskmedia.core.user.entity.User>
//	 * @author yangaodi
//	 * @date 2021/7/19
//	 */
//	List<String> getAuditConferenceUserIds();
//
//	/**
//	 * 根据会议id获取会议预约信息
//	 * @param meetingId
//	 * @return com.deskmedia.core.meeting.entity.MeetingAppoint
//	 * @author chenjc
//	 * @date 2023/10/24 10:44
//	 */
//	MeetingAppoint getMeetingAppointByMeetingId(String meetingId);
//}
//
