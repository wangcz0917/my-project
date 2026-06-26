package com.deskmedia.business.other.service.impl;


import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.enumer.MeetingRemindEvent;
import com.deskmedia.exception.AliyunSmsException;
import com.deskmedia.exception.OtherException;

/**
 * 阿里短信服务
 *
 * @author chenjiacheng
 * @since 2020/7/6 13:42
 */
public interface AliyunSmsService {


	/**
	 * 发送会议消息
	 * 由于会议相关消息大都相似，在此提供统一的会议消息，以事件类型区分，在内部提供具体实现
	 * @author chenjiacheng
	 * @since 2020/7/7 10:51
	 * @param meeting
	 * @param remindEvent 提醒事件
	 * @return void
	 */
	public void sendMeetingSmsMessage(Meeting meeting, MeetingRemindEvent remindEvent);


	/**
	 * 发送修改手机号验证码
	 * 模板内容：您好，您正在申请手机绑定，验证码为：${code}，5分钟内有效！
	 *
	 * @param phoneNumbers
	 * @param verifyCode
	 * @return
	 * @author: chenjiacheng
	 * @date: 2019/5/22 14:53
	 **/
	public void sendBindPhoneMsg(String phoneNumbers, String verifyCode) throws AliyunSmsException, OtherException;

	/**
	 * 用户登录发送验证码
	 *
	 * @param phoneNumbers
	 * @param verifyCode
	 * @author: chenjiacheng
	 * @date: 2019/5/22 19:38
	 **/
	public void sendUserLoginMsg(String phoneNumbers, String verifyCode) throws AliyunSmsException, OtherException;

}
