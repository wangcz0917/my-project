package com.deskmedia.business.other.service.impl;


import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.mapper.BoardroomMapper;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.MeetingAuditStatus;
import com.deskmedia.enumer.MeetingRemindEvent;
import com.deskmedia.enumer.SendEmailType;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.utils.EnumInfoUtils;
import com.deskmedia.utils.TemplateUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import javax.mail.internet.MimeMessage;
import java.io.File;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 邮件服务
 *
 * @author chenjiacheng
 * @since 2020/7/6 14:54
 */
@Service
public class EmailServiceImpl implements EmailService {


	private static final Logger log = LoggerFactory.getLogger(EmailServiceImpl.class);


	@Autowired
	private BoardroomMapper boardroomMapper;
	@Autowired
	private UserService userService;

	@Autowired
	private ParamConfigSystemService paramConfigSystemService;

	@Override
	public void sendMeetingEmailMessage(Meeting meeting, MeetingRemindEvent remindEvent) {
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
				this.sendMeetingPassMsg(meeting);
				break;
			}
			case MEETING_AUDIT_REFUSE:{
				this.sendMeetingFailMsg(meeting);
				break;
			}
			default:{
				log.warn(MessageFormat.format("阿里短信提醒 未知的会议提醒事件，meetingId={0}，事件名称：{1}", meeting.getPkid(), remindEvent.getName()));
			}
		}
	}

	@Override
	public void sendBindEmailCode(String email, String verifyCode) {

		Map<String, Object> params = new HashMap<>();
		params.put("sendEmailType", SendEmailType.bindEmail.getValue());
		params.put("operationName", "绑定邮箱");
		params.put("verifyCode", verifyCode);
		String htmlContent = this.generateHtmlEmailInfo(params);

		this.sendHtmlMail(email, "绑定邮箱", htmlContent);
	}


	private void sendMeetingStartMsg(Meeting meeting) {

		if (meeting != null) {

			String roomNos = boardroomMapper.findBoardroomsByMeetingId(meeting.getPkid()).stream().map(boardroom -> boardroom.getRoomName().concat("会议室")).collect(Collectors.joining(","));


			//提醒每位参会人员
			meeting.getNoticeReceiveUsers().forEach(user -> {

				if(StringUtils.isNotEmpty(user.getEmail())){

					Map<String, Object> params = new HashMap<>();
					params.put("content", String.format(MessageTemplate.MEETING_START_TEMPLATE, meeting.getMeetingName(), DateFormatUtils.format(meeting.getOpenTime(), "yyyy-MM-dd HH:mm") + "~" + DateFormatUtils.format(meeting.getCloseTime(), "HH:mm"), roomNos, null));
					params.put("sendEmailType", SendEmailType.meetingNotice.getValue());
					String htmlContent = this.generateHtmlEmailInfo(params);


					this.sendHtmlMail(user.getEmail(), "会议通知", htmlContent);
				}

			});
		}
	}

	private void sendMeetingAuditMsg(Meeting meeting) {

		User creatorUser = userService.getById(meeting.getCreator());

		Set<User> waitAuditUsers = meeting.getNoticeReceiveUsers();

		if (!waitAuditUsers.isEmpty()) {

			Map<String, Object> params = new HashMap<>();
			params.put("content", String.format(MessageTemplate.MEETING_AUDIT_TEMPLATE, creatorUser.getNickname(), meeting.getMeetingName()));
			params.put("sendEmailType", SendEmailType.meetingNotice.getValue());
			String htmlContent = this.generateHtmlEmailInfo(params);
			waitAuditUsers.stream().filter(user -> StringUtils.isNotEmpty(user.getEmail())).forEach(user -> this.sendHtmlMail(user.getEmail(), "会议待审核", htmlContent));
		}
	}

	private void sendMeetingCancelMsg(Meeting meeting) {

		if (meeting != null) {


			//提醒每位参会人员
			meeting.getNoticeReceiveUsers().forEach(user -> {

				if(StringUtils.isNotEmpty(user.getEmail())){

					Map<String, Object> params = new HashMap<>();
					params.put("content", String.format(MessageTemplate.MEETING_CANCEL_TEMPLATE, meeting.getMeetingName()));
					params.put("sendEmailType", SendEmailType.meetingNotice.getValue());
					String htmlContent = this.generateHtmlEmailInfo(params);
					this.sendHtmlMail(user.getEmail(), "会议取消", htmlContent);
				}

			});

		}
	}

	private void sendMeetingChangeMsg(Meeting meeting) {

		Set<User> waitAuditUsers = meeting.getNoticeReceiveUsers();

		if (!waitAuditUsers.isEmpty()) {

			String roomNos = boardroomMapper.findBoardroomsByMeetingId(meeting.getPkid()).stream().map(boardroom -> boardroom.getRoomName().concat("会议室")).collect(Collectors.joining(","));

			waitAuditUsers.stream().filter(user -> StringUtils.isNotEmpty(user.getEmail())).forEach(item -> {

				Map<String, Object> params = new HashMap<>();
				params.put("content", String.format(MessageTemplate.MEETING_CHANGE_TEMPLATE, meeting.getMeetingName(), DateFormatUtils.format(meeting.getOpenTime(), "yyyy-MM-dd HH:mm") + "~" + DateFormatUtils.format(meeting.getCloseTime(), "HH:mm"), roomNos));
				params.put("sendEmailType", SendEmailType.meetingNotice.getValue());
				String htmlContent = this.generateHtmlEmailInfo(params);
				this.sendHtmlMail(item.getEmail(), "会议变更", htmlContent);
			});
		}
	}

	private void sendMeetingPassMsg(Meeting meeting) {

		Set<User> noticeReceiveUsers = meeting.getNoticeReceiveUsers();

		//最后一条审核通过记录
		Map<String, Object> optionalConditions = new HashMap<>();
		optionalConditions.put("status", MeetingAuditStatus.pass.getValue());
		//MeetingAuditRecord meetingAuditRecord = CollectionUtils.lastElement(meetingAuditRecordService.findMeetingAuditRecord(meeting.getPkid(), optionalConditions));

//		if(meetingAuditRecord == null){
//			log.warn(MessageFormat.format("会议审核通过短信通知失败，未获取到审核通过记录， meetingId={}", meeting.getPkid()));
//			return;
//		}

		//String auditRemark = meetingAuditRecord.getRemark();

		for (User noticeReceiveUser : noticeReceiveUsers) {

			if(StringUtils.isNotEmpty(noticeReceiveUser.getEmail())){

				Map<String, Object> params = new HashMap<>();
				params.put("content", String.format(MessageTemplate.MEETING_PASS_TEMPLATE, meeting.getMeetingName(), null));
				params.put("sendEmailType", SendEmailType.meetingNotice.getValue());
				String htmlContent = this.generateHtmlEmailInfo(params);

				this.sendHtmlMail(noticeReceiveUser.getEmail(), "会议审核通过", htmlContent);

			}
		}
	}

	private void sendMeetingFailMsg(Meeting meeting) {

		Set<User> noticeReceiveUsers = meeting.getNoticeReceiveUsers();


		//最后一条审核通过记录
		Map<String, Object> optionalConditions = new HashMap<>();
		optionalConditions.put("status", MeetingAuditStatus.notPass.getValue());
		//MeetingAuditRecord meetingAuditRecord = CollectionUtils.lastElement(meetingAuditRecordService.findMeetingAuditRecord(meeting.getPkid(), optionalConditions));

//		if(meetingAuditRecord == null){
//			log.warn(MessageFormat.format("会议审核通过短信通知失败，未获取到审核通过记录， meetingId={}", meeting.getPkid()));
//			return;
//		}

		//String auditRemark = meetingAuditRecord.getRemark();

		for (User noticeReceiveUser : noticeReceiveUsers) {

			if(StringUtils.isNotEmpty(noticeReceiveUser.getEmail())){


				Map<String, Object> params = new HashMap<>();
				params.put("content", String.format(MessageTemplate.MEETING_FAIL_TEMPLATE, meeting.getMeetingName(), null));
				params.put("sendEmailType", SendEmailType.meetingNotice.getValue());
				String htmlContent = this.generateHtmlEmailInfo(params);

				this.sendHtmlMail(noticeReceiveUser.getEmail(), "会议审核拒绝", htmlContent);

			}
		}
	}


	/**
	 * 生成html邮件内容
	 * @author chenjiacheng
	 * @since 2020/7/11 16:56
	 * @param params
	 * @return java.lang.String
	 */
	private String generateHtmlEmailInfo(Map<String, Object> params){

		params.put("sendEmailTypeEnumMap", EnumInfoUtils.getEnumValueMap(SendEmailType.class));
		return TemplateUtils.renderingTemplate(ConstKit.EMAIL_SEND_TEMPLATE, params);
	}


	/**
	 * 发送html格式邮件
	 *
	 * @param user    邮箱
	 * @param subject 主题
	 * @param htmlContent 内容
	 * @return
	 **/
	private void sendHtmlMail(String user, String subject, String htmlContent) {

		JavaMailSenderImpl jms = new JavaMailSenderImpl();
		MimeMessage message = jms.createMimeMessage();


		try {


			SystemParamConfig.EmailMessageConfig emailMessageConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.EMAIL_MESSAGE_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.EmailMessageConfig.class)).orElse(SystemParamConfig.EmailMessageConfig.defaultConfig);
			String userName = emailMessageConfig.getUserName();
			String serverHost = emailMessageConfig.getServerHost();
			String password = emailMessageConfig.getPassword();
			String protocol = emailMessageConfig.getProtocol();
			String port = emailMessageConfig.getPort();

			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
			helper.setFrom("席媒无纸化<" + userName + ">");
			helper.setTo(user);
			helper.setSubject(subject);
			helper.setText(htmlContent, true);

			//动态注入邮箱配置
			jms.setHost(serverHost);
			jms.setProtocol(protocol);
			jms.setUsername(userName);
			jms.setPassword(password);
			jms.setPort(Integer.parseInt(port));
			Properties props = new Properties();
			props.put("mail.smtp.ssl.enable", true);
			jms.setJavaMailProperties(props);
			//执行发送邮箱方法
			jms.send(message);
		} catch (Exception e) {
			log.error("html格式邮件发送失败,请查看邮箱配置", e);
		}
	}

	/**
	 * 发送文件到人员邮箱中
	 *
	 * @param subject         邮件标题
	 * @param contentTestHtml 邮件内容
	 * @param receiverArray   接收者集合
	 * @param fileMap         发送的文件集合
	 * @return
	 */
	@Override
	public boolean sendFileToUserMail(String subject, String contentTestHtml, String[] receiverArray, Map<String, File> fileMap) {
		// 创建发送人与发送类型对象
		JavaMailSenderImpl javaMailSender = new JavaMailSenderImpl();
		// 创建Mime消息对象
		MimeMessage mimeMessage = javaMailSender.createMimeMessage();
		try {

			SystemParamConfig.EmailMessageConfig emailMessageConfig = Optional.ofNullable(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.EMAIL_MESSAGE_CONFIG)).map(e -> JSONObject.parseObject(e, SystemParamConfig.EmailMessageConfig.class)).orElse(SystemParamConfig.EmailMessageConfig.defaultConfig);
			String userName = emailMessageConfig.getUserName();
			String serverHost = emailMessageConfig.getServerHost();
			String password = emailMessageConfig.getPassword();
			String protocol = emailMessageConfig.getProtocol();
			String port = emailMessageConfig.getPort();

			// 服务器发送人的邮箱账号
			String username = userName;
			// 设置账号
			javaMailSender.setUsername(username);
			// 服务器发送人的邮箱密码（或授权码）
			javaMailSender.setPassword(password);
			// 发送邮箱服务器的协议地址
			javaMailSender.setHost(serverHost);
			// 发送邮箱服务器的端口
			javaMailSender.setPort(Integer.parseInt(port));
			// 设置发送邮件协议
			javaMailSender.setProtocol(protocol);
			// 创建属性对象
			Properties props = new Properties();
			// 设置邮件传输协议开启
			props.put("mail.smtp.ssl.enable", true);
			// 设置Java邮件属性
			javaMailSender.setJavaMailProperties(props);
			// 连接邮件服务器的参数配置附件名称过长乱码解决，关键词false
			System.setProperty("mail.mime.splitlongparameters", "false");
			// 邮件发送助手
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");
			// 邮件标题
			helper.setSubject(subject);
			// 邮件内容 是否使用HTML格式：true：使用 false：不使用
			helper.setText(contentTestHtml, false);
			// 接收者
			helper.setTo(receiverArray);
			// 发送者
			helper.setFrom(javaMailSender.getUsername());
			// 发送多个附件
			for (Map.Entry<String, File> map : fileMap.entrySet()) {
				// 上传附件：文件名、文件路径
				helper.addAttachment(map.getKey(), map.getValue());
			}
			// 发送
			javaMailSender.send(mimeMessage);
			// 返回发送成功
			return Boolean.TRUE;
		} catch (Exception e) {
			log.error("邮件发送失败，请查看邮箱配置", e);
			// 返回发送失败
			return Boolean.FALSE;
		}
	}

	/***
	 * 消息模板
	 */
	public static class MessageTemplate {

		/**
		 * 会议开始消息模板
		 * ${name}会议${meetingname}将在${address}，${time}召开，请准时参加。
		 **/
		public static final String MEETING_START_TEMPLATE = "会议 “%s” 将在 “%s” ， “%s” 召开，请准时参加。";


		/**
		 * 会议开始消息模板
		 * ${name}会议${meetingname}将在${address}，${time}召开，请准时参加。
		 **/
		public static final String MEETING_START_DINGDING_PUSH_TEMPLATE = "会议通知  \n" +
				"---\n " +
				"会议名称: **%s**  \n\n" +
				"会议室名称: **%s**  \n\n" +
					"会议地点: **%s**  \n\n" +
				"发起人: **%s**  \n\n" +
				"开始时间: **%s**  \n\n" +
				"结束时间: **%s**  \n\n";

		/**
		 * 会议开始消息模板
		 * ${name}会议${meetingname}将在${address}，${time}召开，请准时参加。
		 **/
		public static final String MEETING_CANCEL_DINGDING_PUSH_TEMPLATE = "会议取消通知  \n" +
				"---\n " +
				"会议 “%s” 已取消，给您带来的不便敬请谅解。";

		/**
		 * 会议审核通知
		 * 您好，{0}发起的会议“{1}“，请尽快审核
		 **/
		public static final String MEETING_AUDIT_DINGDING_PUSH_TEMPLATE = "会议审核通知  \n" +
				"---\n " +
				"您好，{0}发起的会议“{1}“，请尽快审核。";

		/**
		 * 会议取消消息模板
		 * ${name}会议${meetingname}已取消,给您带来的不便敬请谅解。
		 **/
		public static final String MEETING_CANCEL_TEMPLATE = "会议 “%s” 已取消，给您带来的不便敬请谅解。";

		/**
		 * 会议变更消息模板
		 * ${name}会议${meetingname}发生变更，变更后会议时间为${time}，在${address}召开，请准时参加。
		 **/
		public static final String MEETING_CHANGE_TEMPLATE = "会议 “%s” 发生变更，变更后会议时间为 “%s” ，在 “%s” 召开，请准时参加。";

		/**
		 * 会议审核消息模板
		 * "张三" 发起的会议 "huiyi1"，请尽快审批。
		 **/
		public static final String MEETING_AUDIT_TEMPLATE = "%s发起的会议 “%s”，请尽快审核。";

		/**
		 * 会议审核通过消息模板
		 * 您发起的会议 "111" 审核通过。
		 **/
		public static final String MEETING_PASS_TEMPLATE = "您发起的会议 “%s” 审核通过，审核备注：%s";

		/**
		 * 会议审核通过消息模板
		 * 您发起的会议 "111" 审核通过。
		 **/
		public static final String MEETING_PASS_DINGDING_PUSH_TEMPLATE = "会议审核通过  \n" +
				"---\n " +
				"您发起的会议 “%s” 审核通过，审核备注：%s";

		/**
		 * 会议审核拒绝消息模板
		 * 会议 "5.29ceshi" 已取消，特此通知。
		 **/
		public static final String MEETING_FAIL_TEMPLATE = "您发起的会议 “%s” 审核拒绝，审核备注：%s";

		/**
		 * 会议审核拒绝消息模板
		 **/
		public static final String MEETING_FAIL_DINGDING_PUSH_TEMPLATE = "会议审核拒绝  \n" +
				"---\n " +
				"您发起的会议 “%s” 审核拒绝，审核备注：%s ";

		/**
		 * 修改手机号模板CODE
		 * 您好，您正在申请手机绑定，验证码为：${code}，5分钟内有效！
		 **/
		public static final String MODIFY_EMAIL_TEMPLATE="您好，您正在申请邮箱绑定，验证码为：%s，5分钟内有效！";

	}

}

