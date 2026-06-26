package com.deskmedia.business.other.service.impl;


import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.enumer.MeetingRemindEvent;

/**
 * 阿里云语音提醒服务
 * @author chenjiacheng
 * @since 2020/7/6 14:12
 */
public interface AliyunCallService {


	/**
	 * 发送会议语言提醒
	 * 由于会议相关消息大都相似，在此提供统一的会议消息，以事件类型区分，在内部提供具体实现
	 * @author chenjiacheng
	 * @since 2020/7/7 10:51
	 * @param meeting
	 * @param remindEvent 提醒事件
	 * @return void
	 */
	public void sendMeetingCallMessage(Meeting meeting, MeetingRemindEvent remindEvent);


}
