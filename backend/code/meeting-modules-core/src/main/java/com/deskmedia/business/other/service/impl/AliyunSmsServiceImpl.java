package com.deskmedia.business.other.service.impl;


import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.enumer.MeetingRemindEvent;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.exception.AliyunSmsException;
import com.deskmedia.exception.OtherException;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 阿里短信服务
 *
 * @author chenjiacheng
 * @since 2020/7/6 13:42
 */
@Component
public class AliyunSmsServiceImpl implements AliyunSmsService {

	private static final Logger log = LoggerFactory.getLogger(AliyunSmsServiceImpl.class);

	/**
	 * 常量
	 */
	private static final String OK = "OK";
	private static final String CODE = "Code";


	@Autowired
	private BoardroomService boardroomService;

	@Autowired
	private ParamConfigSystemService paramConfigSystemService;

	@Override
	public void sendMeetingSmsMessage(Meeting meeting, MeetingRemindEvent remindEvent) {

		switch (remindEvent){

			case MEETING_START:{
				this.sendMeetingStartMsg(meeting);
				break;
			}
			case MEETING_CANCEL:{
				this.sendMeetingCancelMsg(meeting);
				break;
			}
			case MEETING_CHANGE:{
				this.sendMeetingChangeMsg(meeting);
				break;
			}
			case MEETING_AUDIT:{
				this.sendMeetingAuditMsg(meeting);
				break;
			}
			case MEETING_AUDIT_PASS:{
				this.sendMeetingAuditOkMsg(meeting);
				break;
			}
			case MEETING_AUDIT_REFUSE:{
				this.sendMeetingAuditFailMsg(meeting);
				break;
			}
			default:{
				log.warn(MessageFormat.format("阿里短信提醒 未知的会议提醒事件，meetingId={0}，事件名称：{1}", meeting.getPkid(), remindEvent.getName()));
			}
		}

	}

	/**
	 * 发送绑定手机号验证码
	 * 模板内容：您好，您正在申请手机绑定，验证码为：${code}，5分钟内有效！
	 * @param phoneNumbers
	 * @param verifyCode
	 * @author: chenjiacheng
	 **/
	@Override
	public void sendBindPhoneMsg(String phoneNumbers, String verifyCode) throws AliyunSmsException, OtherException {
		SystemParamConfig.AliYunSmsConfig aliYunSmsConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ALI_YUN_SMS_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.AliYunSmsConfig.class)).orElse(SystemParamConfig.AliYunSmsConfig.defaultConfig);
		String name = aliYunSmsConfig.getAliYunSmsSignName();
		String modify = aliYunSmsConfig.getAliYunSmsModifyPhoneCode();

		if (StringUtils.isBlank(phoneNumbers)) {
			throw new OtherException("号码为空");
		}
		if (StringUtils.isBlank(verifyCode)) {
			throw new OtherException("验证码为空");
		}
		Map<String, Object> params = Maps.newHashMap();
		params.put("code", verifyCode);
		sendSms(phoneNumbers, name, modify, params);
	}

	/**
	 * 用户登录发送验证码
	 *
	 * @param phoneNumbers
	 * @param verifyCode
	 * @author: chenjiacheng
	 **/
	@Override
	public void sendUserLoginMsg(String phoneNumbers, String verifyCode) throws AliyunSmsException, OtherException {
		if (StringUtils.isBlank(phoneNumbers)) {
			throw new OtherException("号码为空");
		}
		if (StringUtils.isBlank(verifyCode)) {
			throw new OtherException("号码为空");
		}



		SystemParamConfig.AliYunSmsConfig aliYunSmsConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ALI_YUN_SMS_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.AliYunSmsConfig.class)).orElse(SystemParamConfig.AliYunSmsConfig.defaultConfig);
		String aliyunSmsSignName = aliYunSmsConfig.getAliYunSmsSignName();
		String aliyunSmsUserLoginCode = aliYunSmsConfig.getAliYunSmsUserLoginCode();


		Map<String, Object> params = Maps.newHashMap();
		params.put("code", verifyCode);

		sendSms(phoneNumbers, aliyunSmsSignName, aliyunSmsUserLoginCode, params);
	}


	/**
	 * @param meeting ${name}您好，时间：${time}，会议：${meetingname}，在${address}召开,请到小程序“席媒会议预约”中进行参会确认
	 * @return
	 */
	private void sendMeetingStartMsg(Meeting meeting) throws AliyunSmsException, OtherException {


		SystemParamConfig.AliYunSmsConfig aliYunSmsConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ALI_YUN_SMS_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.AliYunSmsConfig.class)).orElse(SystemParamConfig.AliYunSmsConfig.defaultConfig);
		String aliyunSmsSignName = aliYunSmsConfig.getAliYunSmsSignName();
		String aliyunSmsMeetingStartCode = aliYunSmsConfig.getAliYunSmsMeetingStartCode();
		String roomNos = boardroomService.findBoardroomsByMeetingId(meeting.getPkid()).stream().map(boardroom -> boardroom.getRoomName().concat("会议室")).collect(Collectors.joining(","));



		meeting.getNoticeReceiveUsers().forEach(user -> {

			if (user != null && StringUtils.isNotEmpty(user.getPhone())) {

				Map<String, Object> param = Maps.newHashMap();
				param.put("name", user.getUserName());
				param.put("meetingname", meeting.getMeetingName());
				param.put("time", DateFormatUtils.format(meeting.getOpenTime(), "yyyy-MM-dd HH:mm"));
				//截取20个字符
				param.put("address", roomNos.length() > 20 ? roomNos.substring(0, 19) : roomNos);
				sendSms(user.getPhone(), aliyunSmsSignName, aliyunSmsMeetingStartCode, param);
			}

		});
	}




	/**
	 * 会议取消短信通知
	 *
	 * @param meeting 会议对象
	 * @return void
	 * @author chenjiacheng
	 * @since 2020/7/6 14:11
	 */
	private void sendMeetingCancelMsg(Meeting meeting) throws AliyunSmsException {
		SystemParamConfig.AliYunSmsConfig aliYunSmsConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ALI_YUN_SMS_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.AliYunSmsConfig.class)).orElse(SystemParamConfig.AliYunSmsConfig.defaultConfig);
		String aliYunSmsSignName = aliYunSmsConfig.getAliYunSmsSignName();
		String aliYunSmsMeetingCancelCode = aliYunSmsConfig.getAliYunSmsMeetingCancelCode();

		meeting.getNoticeReceiveUsers().forEach(user -> {

			if (user != null && StringUtils.isNotEmpty(user.getPhone())) {

				Map<String, Object> params = Maps.newHashMap();
				params.put("name", user.getUserName());
				params.put("meetingname", meeting.getMeetingName().length() > 20 ? "“"+meeting.getMeetingName().substring(0, 19)+"”" : "“"+meeting.getMeetingName()+"”");
				sendSms(user.getPhone(), aliYunSmsSignName, aliYunSmsMeetingCancelCode, params);
			}

		});

	}


	/**
	 * 会议审核提醒短信通知
	 *
	 * @param meeting 会议对象
	 * @author: chenjiacheng
	 * @date: 2019/8/9 14:14
	 **/
	private void sendMeetingAuditMsg(Meeting meeting) throws AliyunSmsException {
		SystemParamConfig.AliYunSmsConfig aliYunSmsConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ALI_YUN_SMS_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.AliYunSmsConfig.class)).orElse(SystemParamConfig.AliYunSmsConfig.defaultConfig);
		String aliYunSmsSignName = aliYunSmsConfig.getAliYunSmsSignName();
		String aliYunSmsMeetingAuditCode = aliYunSmsConfig.getAliYunSmsMeetingAuditCode();

		for (User user : meeting.getNoticeReceiveUsers()) {

			if (StringUtils.isNotEmpty(user.getPhone())) {

				Map<String, Object> params = Maps.newHashMap();
				params.put("name", user.getUserName());
				params.put("meetingname", meeting.getMeetingName().length() > 20 ?  "“"+meeting.getMeetingName().substring(0, 19)+"”" :  "“"+meeting.getMeetingName()+"”");
				sendSms(user.getPhone(), aliYunSmsSignName, aliYunSmsMeetingAuditCode, params);
			}
		}

	}


	/**
	 * 会议审核通过短信通知
	 *
	 * @param meeting
	 * @author chenjiacheng
	 * @since 2020/7/6 13:35
	 */
	private void sendMeetingAuditOkMsg(Meeting meeting) throws AliyunSmsException {


		Set<User> noticeReceiveUsers = meeting.getNoticeReceiveUsers();

		for (User noticeReceiveUser : noticeReceiveUsers) {

			if (StringUtils.isNotBlank(noticeReceiveUser.getPhone())) {
//				因加了线程事务问题导致这边查不到记录 修改为传值
				//MeetingAuditRecord meetingAuditRecord = meeting.getMeetingAuditRecords().get(0);
				//String auditRemark = meetingAuditRecord!=null?meetingAuditRecord.getRemark():"无";

				Map<String, Object> params = Maps.newHashMap();
//				if (StringUtils.isNotBlank(auditRemark)) {
//					params.put("remark", auditRemark.length() > 20 ? auditRemark.substring(0, 19) : auditRemark);
//				} else {
//					params.put("remark", "无");
//				}

				params.put("name", noticeReceiveUser.getNickname());
				params.put("meetingname", meeting.getMeetingName().length() > 20 ? "“"+meeting.getMeetingName().substring(0, 19)+"”" : "“"+meeting.getMeetingName()+"”");

				SystemParamConfig.AliYunSmsConfig aliYunSmsConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ALI_YUN_SMS_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.AliYunSmsConfig.class)).orElse(SystemParamConfig.AliYunSmsConfig.defaultConfig);
				String aliYunSmsSignName = aliYunSmsConfig.getAliYunSmsSignName();
				String aliYunSmsMeetingAuditOkCode = aliYunSmsConfig.getAliYunSmsMeetingAuditOkCode();


				sendSms(noticeReceiveUser.getPhone(), aliYunSmsSignName, aliYunSmsMeetingAuditOkCode, params);
			}

		}


	}


	/**
	 * 会议审核不通过短信通知
	 * @param meeting
	 * @author chenjiacheng
	 * @since 2020/7/6 13:35
	 */
	private void sendMeetingAuditFailMsg(Meeting meeting) throws AliyunSmsException {


		Set<User> noticeReceiveUsers = meeting.getNoticeReceiveUsers();

		for (User noticeReceiveUser : noticeReceiveUsers) {

			if (StringUtils.isNotBlank(noticeReceiveUser.getPhone())) {

				//				因加了线程事务问题导致这边查不到记录 修改为传值
				//MeetingAuditRecord meetingAuditRecord = meeting.getMeetingAuditRecords().get(0);
				//String auditRemark = meetingAuditRecord!=null?meetingAuditRecord.getRemark():"无";

				Map<String, Object> params = Maps.newHashMap();
//				if (StringUtils.isNotBlank(auditRemark)) {
//					params.put("remark", auditRemark.length() > 20 ? auditRemark.substring(0, 19) : auditRemark);
//				} else {
//					params.put("remark", "无");
//				}

				params.put("name", noticeReceiveUser.getNickname());
				params.put("meetingname", meeting.getMeetingName().length() > 20 ? "“"+meeting.getMeetingName().substring(0, 19)+"”" : "“"+meeting.getMeetingName()+"”");


				SystemParamConfig.AliYunSmsConfig aliYunSmsConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ALI_YUN_SMS_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.AliYunSmsConfig.class)).orElse(SystemParamConfig.AliYunSmsConfig.defaultConfig);
				String aliYunSmsSignName = aliYunSmsConfig.getAliYunSmsSignName();
				String aliYunSmsMeetingAuditFailCode = aliYunSmsConfig.getAliYunSmsMeetingAuditFailCode();


				sendSms(noticeReceiveUser.getPhone(), aliYunSmsSignName, aliYunSmsMeetingAuditFailCode, params);
			}
		}


	}


	/**
	 * 会议变更短信通知
	 * @param meeting
	 * @author chenjiacheng
	 * @since 2020/7/6 13:39
	 */
	private void sendMeetingChangeMsg(Meeting meeting) throws AliyunSmsException {

		SystemParamConfig.AliYunSmsConfig aliYunSmsConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ALI_YUN_SMS_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.AliYunSmsConfig.class)).orElse(SystemParamConfig.AliYunSmsConfig.defaultConfig);
		String aliYunSmsSignName = aliYunSmsConfig.getAliYunSmsSignName();
		String aliYunSmsMeetingChangeCode = aliYunSmsConfig.getAliYunSmsMeetingChangeCode();


		//会议所在会议室
		String roomNames = boardroomService.findBoardroomsByMeetingId(meeting.getPkid()).stream().map(boardroom -> boardroom.getRoomName().concat("会议室")).collect(Collectors.joining(","));

		meeting.getNoticeReceiveUsers().forEach(user -> {

			if (StringUtils.isNotEmpty(user.getPhone())) {

				Map<String, Object> params = Maps.newHashMap();
				params.put("name", user.getUserName());
				params.put("meetingname", meeting.getMeetingName().length() > 20 ? "“"+meeting.getMeetingName().substring(0, 19)+"”" : "“"+meeting.getMeetingName()+"”");
				params.put("time", DateUtil.format(meeting.getOpenTime(), "yyyy-MM-dd HH:mm"));
				params.put("address", roomNames.length() > 20 ? roomNames.substring(0, 19) : roomNames);
				sendSms(user.getPhone(), aliYunSmsSignName, aliYunSmsMeetingChangeCode, params);
			}

		});

	}


	/**
	 * 短信批量发送
	 * <p>
	 * 注：该方法是私有的，如果需要发送短信则要定义一个公开的方法在其内部调用这个方法
	 *
	 * @param phoneNumberList  接收短信的手机号码 数组
	 * @param signNameList     短信签名 数组
	 * @param templateCode     短信模板
	 * @param templateParamMap 短信模板变量对应的实际值
	 * @return
	 */
	private void sendBatchSms(List<String> phoneNumberList, List<String> signNameList, String templateCode, Map<String, Object> templateParamMap) throws AliyunSmsException {

		SystemParamConfig.AliYunSmsConfig aliYunSmsConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ALI_YUN_SMS_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.AliYunSmsConfig.class)).orElse(SystemParamConfig.AliYunSmsConfig.defaultConfig);
		String aliYunSmsAccessKeyId = aliYunSmsConfig.getAliYunSmsAccessKeyId();
		String aliYunSmsAccessSecret = aliYunSmsConfig.getAliYunSmsAccessSecret();

		DefaultProfile profile = DefaultProfile.getProfile("default", aliYunSmsAccessKeyId, aliYunSmsAccessSecret);
		IAcsClient client = new DefaultAcsClient(profile);
		CommonRequest request = new CommonRequest();
		request.setMethod(MethodType.POST);
		request.setDomain("dysmsapi.aliyuncs.com");
		request.setVersion("2017-05-25");
		request.setAction("SendBatchSms");

		request.putQueryParameter("PhoneNumberJson", JSON.toJSONString(phoneNumberList));
		request.putQueryParameter("SignNameJson", JSON.toJSONString(signNameList));
		request.putQueryParameter("TemplateCode", templateCode);
		request.putQueryParameter("TemplateParamJson", JSON.toJSONString(templateParamMap));

		try {
			CommonResponse response = client.getCommonResponse(request);
			log.info("阿里云短信发送返回信息：{}", response.getData());
			JSONObject result = JSON.parseObject(response.getData());
			if (!OK.equals(result.getString(CODE))) {
				throw new AliyunSmsException(result.getString("Message"));
			}
		} catch (AliyunSmsException e) {
			throw e;
		} catch (Exception e) {
			throw new AliyunSmsException("阿里云短信发送异常");
		}
	}


	/**
	 * 短信发送
	 * <p>
	 * 注：该方法是私有的，如果需要发送短信则要定义一个公开的方法在其内部调用这个方法
	 *
	 * @param phoneNumbers     接收短信的手机号码
	 * @param signName         短信签名
	 * @param templateCode     短信模板
	 * @param templateParamMap 短信模板变量对应的实际值
	 * @return
	 * @author chenjiacheng
	 */
	private void sendSms(String phoneNumbers, String signName, String templateCode, Map<String, Object> templateParamMap) throws AliyunSmsException {

		SystemParamConfig.AliYunSmsConfig aliYunSmsConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ALI_YUN_SMS_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.AliYunSmsConfig.class)).orElse(SystemParamConfig.AliYunSmsConfig.defaultConfig);
		String aliYunSmsAccessKeyId = aliYunSmsConfig.getAliYunSmsAccessKeyId();
		String aliYunSmsAccessSecret = aliYunSmsConfig.getAliYunSmsAccessSecret();

		DefaultProfile profile = DefaultProfile.getProfile("default", aliYunSmsAccessKeyId, aliYunSmsAccessSecret);
		IAcsClient client = new DefaultAcsClient(profile);
		CommonRequest request = new CommonRequest();
		request.setMethod(MethodType.POST);
		request.setDomain("dysmsapi.aliyuncs.com");
		request.setVersion("2017-05-25");
		request.setAction("SendSms");
		request.putQueryParameter("PhoneNumbers", phoneNumbers);
		request.putQueryParameter("TemplateCode", templateCode);
		request.putQueryParameter("TemplateParam", JSON.toJSONString(templateParamMap));
		request.putQueryParameter("SignName", signName);
		try {
			CommonResponse response = client.getCommonResponse(request);
			log.info("阿里云短信发送返回信息：{}", response.getData());
			JSONObject result = JSON.parseObject(response.getData());
			if (!OK.equals(result.getString(CODE))) {
				throw new AliyunSmsException(result.getString("Message"));
			}
		} catch (AliyunSmsException e) {
			throw e;
		} catch (Exception e) {
			throw new AliyunSmsException("阿里云短信发送异常", e);
		}
	}

}
