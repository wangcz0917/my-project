package com.deskmedia.wechat.message;


import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.enumer.MeetingRemindEvent;

import java.util.List;

/**
 * @author: chenjiacheng
 * @date: 2019/6/26 19:41
 */
public interface WechatTemplateMessageService {

	/**
	 * 发送会议微信提醒
	 * 由于会议相关提醒大都相似，在此提供统一的会议提醒，以事件类型区分，在内部提供具体实现
	 * @author chenjiacheng
	 * @since 2020/7/7 10:51
	 * @param meeting
	 * @param remindEvent 提醒事件
	 * @return void
	 */
	public void sendMeetingWechatMessage(Meeting meeting, MeetingRemindEvent remindEvent);

	/**
	 * 扫码进入发送预约会议的消息模版
	 *
	 * @param boardroomId 会议室id
	 * @date: 2019/6/26 19:45
	 **/
	void sendOrderMeetingMsg(String boardroomId, String openId);

	/**
	 * @param meeting
	 * @param openIds
	 * @name:sendAttendMeetingMsg
	 * @description:参会确认
	 * @author:huangjh
	 * @date:2019/9/2 20:33
	 * @return:
	 */
	void sendAttendMeetingMsg(Meeting meeting, List<String> openIds);

}
