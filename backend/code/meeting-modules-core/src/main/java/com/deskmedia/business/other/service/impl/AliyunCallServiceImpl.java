package com.deskmedia.business.other.service.impl;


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
import com.deskmedia.enumer.MeetingRemindEvent;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.exception.AliyunCallException;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.MessageFormat;
import java.util.Map;
import java.util.Optional;

/**
 * 阿里云语音提醒
 *
 * @author chenjiacheng
 * @since 2020/7/6 14:12
 */
@Component
public class AliyunCallServiceImpl implements AliyunCallService {

	private static final Logger log = LoggerFactory.getLogger(AliyunCallServiceImpl.class);

	/**
	 * 常量
	 */
	private static final String OK = "OK";
	private static final String CODE = "Code";

	/***
	 * 主叫号码，原值"02180270872"，因调整为公共号池号码外呼故设置为null
	 */
	private static final String CALLED_SHOW_NUMBER = null;


	@Autowired
	private ParamConfigSystemService paramConfigSystemService;


	@Override
	public void sendMeetingCallMessage(Meeting meeting, MeetingRemindEvent remindEvent) {

		switch (remindEvent){

			case MEETING_START:{
				this.sendMeetingStartCall(meeting);
				break;
			}
			case MEETING_CANCEL:{
				this.sendMeetingCancelCall(meeting);
				break;
			}
			case MEETING_CHANGE:{
				this.sendMeetingChangeCall(meeting);
				break;
			}
			default:{
				log.warn(MessageFormat.format("阿里语音提醒 未知的会议提醒事件，meetingId={0}，事件名称：{1}", meeting.getPkid(), remindEvent.getName()));
			}
		}
	}

	/**
	 * 会议开始电话提醒
	 *
	 * @param meeting
	 * @return
	 */
	private void sendMeetingStartCall(Meeting meeting) throws AliyunCallException {

		meeting.getNoticeReceiveUsers().forEach(user -> {

			if (user != null && StringUtils.isNotEmpty(user.getPhone())) {

				Map<String, Object> params = Maps.newHashMap();
				params.put("name", user.getNickname());
				params.put("meetingname", meeting.getMeetingName().length() > 20 ? meeting.getMeetingName().substring(0, 19) : meeting.getMeetingName());
				singleCallByTts(user.getPhone(), CALLED_SHOW_NUMBER, AliCallTemplateCode.MEETING_START_CODE, params);
			}

		});

	}

	/**
	 * 会议取消电话提醒
	 *
	 * @param meeting
	 * @return
	 */
	private void sendMeetingCancelCall(Meeting meeting) throws AliyunCallException {

		meeting.getNoticeReceiveUsers().forEach(user -> {

			if (user != null && StringUtils.isNotEmpty(user.getPhone())) {

				Map<String, Object> params = Maps.newHashMap();
				params.put("name", user.getNickname());
				params.put("meetingname", meeting.getMeetingName().length() > 20 ? meeting.getMeetingName().substring(0, 19) : meeting.getMeetingName());
				singleCallByTts(user.getPhone(), CALLED_SHOW_NUMBER, AliCallTemplateCode.MEETING_CANCEL_CODE, params);
			}

		});
	}

	/**
	 * 会议变更电话提醒
	 *
	 * @param meeting
	 * @return
	 */
	private void sendMeetingChangeCall(Meeting meeting) throws AliyunCallException {


		//待审核的用户
		meeting.getNoticeReceiveUsers().forEach(user -> {

			if (StringUtils.isNotEmpty(user.getPhone())) {

				Map<String, Object> params = Maps.newHashMap();
				params.put("name", user.getNickname());
				params.put("meetingname", meeting.getMeetingName().length() > 20 ? meeting.getMeetingName().substring(0, 19) : meeting.getMeetingName());
				singleCallByTts(user.getPhone(), CALLED_SHOW_NUMBER, AliCallTemplateCode.MEETING_CHANGE_CODE, params);
			}

		});

	}




	/**
	 * 发起语音通知 文本转语音
	 *
	 * @param calledNumber     被叫号码
	 * @param calledShowNumber 被叫显号
	 * @param ttsCode          文本转语音（TTS）模板ID
	 * @param ttsParam         文本转语音（TTS）模板变量转换关系
	 * @return
	 */
	private void singleCallByTts(String calledNumber, String calledShowNumber, String ttsCode, Map<String, Object> ttsParam) throws AliyunCallException {

		SystemParamConfig.AliYunCallConfig aliYunCallConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ALI_YUN_CALL_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.AliYunCallConfig.class)).orElse(SystemParamConfig.AliYunCallConfig.defaultConfig);
		String accessKeyId = aliYunCallConfig.getAliyunCallAccessKeyId();
		String accessSecret = aliYunCallConfig.getAliyunCallAccessSecret();


		DefaultProfile profile = DefaultProfile.getProfile("default", accessKeyId, accessSecret);
		IAcsClient client = new DefaultAcsClient(profile);

		CommonRequest request = new CommonRequest();
		request.setMethod(MethodType.POST);
		request.setDomain("dyvmsapi.aliyuncs.com");
		request.setVersion("2017-05-25");
		request.setAction("SingleCallByTts");
		request.putQueryParameter("CalledShowNumber", calledShowNumber);
		request.putQueryParameter("CalledNumber", calledNumber);
		request.putQueryParameter("TtsCode", ttsCode);
		request.putQueryParameter("TtsParam", JSON.toJSONString(ttsParam));
		CommonResponse response = null;
		try {
			response = client.getCommonResponse(request);
			log.info("阿里云语音发送返回信息：{}", response.getData());
			JSONObject result = JSON.parseObject(response.getData());
			if (!OK.equals(result.getString(CODE))) {
				throw new AliyunCallException(result.getString("Message"));
			}
		} catch (AliyunCallException e) {
			throw e;
		} catch (Exception e) {
			throw new AliyunCallException("阿里云语音发送异常");
		}
	}


	/**
	 * 阿里短信模板常量
	 *
	 * @author: chenjiacheng
	 * @date: 2019/4/19 17:43
	 */
	public static class AliCallTemplateCode {

		/**
		 * 会议开始提醒模板CODE
		 * <p>
		 * 模版内容:
		 * ${name}您好，会议名为${meetingname}即将开始，请准时参加。
		 */
		public static final String MEETING_START_CODE = "TTS_196644046";

		/**
		 * 会议变更提醒模板CODE
		 * <p>
		 * 模版内容:
		 * ${name}您好，会议名为${meetingname}的会议信息发生变更，请准时参加。
		 */
		public static final String MEETING_CHANGE_CODE = "TTS_196654052";

		/**
		 * 会议取消提醒模板CODE
		 * <p>
		 * 模版内容:
		 * ${name}您好，会议名为${meetingname}已取消,给您带来的不便敬请谅解。
		 */
		public static final String MEETING_CANCEL_CODE = "TTS_196658990";
	}


}
