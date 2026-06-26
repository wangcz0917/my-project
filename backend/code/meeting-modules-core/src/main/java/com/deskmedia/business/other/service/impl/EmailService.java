package com.deskmedia.business.other.service.impl;

import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.enumer.MeetingRemindEvent;

import java.io.File;
import java.util.Map;

public interface EmailService {


	/**
	 * 发送会议邮件
	 * 由于会议相关邮件大都相似，在此提供统一的会议邮件，以事件类型区分，在内部提供具体实现
	 * @author chenjiacheng
	 * @since 2020/7/7 10:51
	 * @param meeting
	 * @param remindEvent 提醒事件
	 * @return void
	 */
	public void sendMeetingEmailMessage(Meeting meeting, MeetingRemindEvent remindEvent);


	/**
	 * 发送绑定邮箱验证码
	 * @author chenjiacheng
	 * @since 2020/7/10 13:38
	 */
	public void sendBindEmailCode(String email, String verifyCode);


	/**
	 * 发送文件到人员邮箱中
	 *
	 * @param subject         邮件标题
	 * @param contentTestHtml 邮件内容
	 * @param receiverArray   接收者集合
	 * @param fileMap         发送的文件集合
	 * @return boolean
	 * @author yangaodi
	 * @date 2022/4/18 13:42:45
	 */
	public boolean sendFileToUserMail(String subject, String contentTestHtml, String[] receiverArray, Map<String, File> fileMap);

}
