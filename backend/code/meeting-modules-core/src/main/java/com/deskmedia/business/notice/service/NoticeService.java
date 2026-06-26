package com.deskmedia.business.notice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.notice.entity.Notice;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.workflow.entity.TblWorkflowApproval;
import com.deskmedia.enumer.MeetingRemindEvent;
import com.deskmedia.enumer.NoticeType;


import java.util.List;
import java.util.Map;
import java.util.Set;

public interface NoticeService extends BaseService<Notice> {

	List<Notice> findUserNoticeByMeetingIdandType(String meetingId,Integer type);
	/**
	 * Created with IntelliJ IDEA.
	 * Description: 根据参数获取通知
	 *
	 * @return com.deskmedia.core.meeting.entity.MeetingDatum
	 * @Author:guoxiognxiong
	 * @Date:2018/7/17 16:04
	 */
	IPage<Notice> findNoticePage(int pageNo, int pageSize, Map<String, Object> params);

	/**
	 * 删除通知
	 * @param noticeIds
	 * @author chenjc
	 * @date 2024/5/9 17:48
	 */
	void deleteByIds(Set<String> noticeIds);

	void saveNotice(String meetingId, String meetingTopicId, Integer sort, String title, Integer receiverType, User create, String content, List<String> userChecked);

	/**
	 * Created with IntelliJ IDEA.
	 * Description: 获取人员在当前会议下的通知集合
	 *
	 * @param
	 * @return
	 * @Author:yangjh
	 * @Date: 2018/9/28 20:08
	 */
	List<Notice> findUserNoticeByMeetingId(String userId, String meetingId, String topicId, Integer[] noticeTypes);

	/**
	 * 获取人员在当前会议下的通知集合
	 *
	 * @param userId
	 * @param meetingId
	 * @param topicId
	 * @param pageNo
	 * @param pageSize
	 * @param noticeTypes
	 * @return java.util.List<com.deskmedia.core.notice.entity.Notice>
	 * @author chenjiacheng
	 * @since 2020/6/11 9:14
	 */
	IPage<Notice> findUserNoticeByMeetingId(String userId, String meetingId, String topicId, Integer pageNo, Integer pageSize, Integer[] noticeTypes);

	Integer findNoticeMaxSort(String meetingId);

	Notice getLastMeetingNotice(Notice notice);

	void sendTeaRoomNotice(String meetingId, String meetingTopicId, String content, String[] userIds);


	/**
	 * 获取指定通知的详细信息
	 *
	 * @param noticeId
	 * @return com.deskmedia.core.notice.entity.Notice
	 * @author chenjiacheng
	 * @since 2020/6/29 17:24
	 */
	Notice findClientNoticeDetailByNoticeId(String noticeId);

	/**
	 * 分类读取通知
	 *
	 * @param userId
	 * @param noticeTypes
	 * @return void
	 * @author chenjiacheng
	 * @since 2020/7/3 15:21
	 */
	void updateNoticeClassifyRead(String userId, List<Integer> noticeTypes);


	/**
	 * 生成通知信息
	 * 包含通知信息，通知接收人，通知接收信息
	 * 如果生成的信息不符需求，调用者可修改返回的通知对象或直接修改该方法
	 * 该方法不持久化通知，仅根据参数生成通知的通用信息
	 *
	 * @param meeting
	 * @param currentUserId
	 * @param noticeType
	 * @return com.deskmedia.core.notice.entity.Notice
	 * @author chenjiacheng
	 * @since 2020/7/9 9:31
	 */
	Notice getGeneratorNoticeInfo(Meeting meeting, String currentUserId, NoticeType noticeType);


	/**
	 * 根据会议事件发送通知提醒
	 * @param meeting     会议信息
	 * @param remindEvent 提醒事件 {@link com.deskmedia.enumer.MeetingRemindEvent}
	 * @return void
	 * @author chenjiacheng
	 * @since 2020/7/6 11:40
	 */
	void sendMeetingRemind(Meeting meeting, MeetingRemindEvent remindEvent);


	/**
	 * 保存并通知信息
	 * @param meeting
	 * @param currentUserId
	 * @param noticeType
	 * @param meetingRemindEvent
	 * @return com.deskmedia.core.notice.entity.Notice
	 * @author chenjiacheng
	 * @since 2020/7/9 9:31
	 */
	Notice saveSendNoticeInfo(Meeting meeting, String currentUserId, NoticeType noticeType, MeetingRemindEvent meetingRemindEvent);

	/**
	 * 保存并通知信息（新版,主要功能是发送给参会人员）,快捷调用
	 * 发送通知方法newMeeting的mStatus要是最新的，根据mStatus发送消息（方法执行发送，是否需要在调用处自行判断）
	 * @param currentUserId 导致需要发送消息操作的人员
	 * @param newMeeting 会议
	 * @param turnSwitch 开关
	 */
	void sendMsgsFastAuto(String currentUserId,Meeting newMeeting,Boolean turnSwitch);

	/**
	 * 微信根据用户与分页参数数据查询通知集合数据
	 *
	 * @param user
	 * @param sysPage
	 * @param sysRows
	 * @return java.util.List<com.deskmedia.core.notice.entity.Notice>
	 * @author yangaodi
	 * @date 2021/12/30 10:16:52
	 */
	List<Notice> wxFindNoticeListByUserAndPageData(User user, Integer sysPage, Integer sysRows);

	Notice saveSendWorkflowNoticeInfo(Meeting meeting, String currentUserId, NoticeType noticeType, MeetingRemindEvent meetingRemindEvent, List<String> recipient, TblWorkflowApproval tblWorkflowApproval);
}