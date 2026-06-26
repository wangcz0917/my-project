package com.deskmedia.wechat.message.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.entity.UserDetail;
import com.deskmedia.business.user.service.UserDetailService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.MeetingRemindEvent;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.deskmedia.wechat.enumer.AppletToTypeEnum;
import com.deskmedia.wechat.message.WechatTemplateMessageService;
import com.deskmedia.wechat.service.WechatMpCustomService;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateData;
import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author: chenjiacheng
 * @date: 2019/6/26 19:41
 */
@Slf4j
@Service
public class WechatTemplateMessageServiceImpl implements WechatTemplateMessageService {

	@Autowired
	private WechatMpCustomService wechatMpCustomService;
	@Autowired
	private BoardroomService boardroomService;
	@Autowired
	private UserService userService;
	@Autowired
	private UserDetailService userDetailService;
	@Autowired
	private ParamConfigBusinessService paramConfigBusinessService;

	@Override
	public void sendMeetingWechatMessage(Meeting meeting, MeetingRemindEvent remindEvent) {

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
			default:{
				log.warn(MessageFormat.format("微信消息提醒 未知的会议提醒事件，meetingId={0}，事件名称：{1}", meeting.getPkid(), remindEvent.getName()));
			}
		}

	}

	@Override
	public void sendOrderMeetingMsg(String boardroomId, String openId) {
		Boardroom boardroom = boardroomService.getById(boardroomId);

		TenantParamConfig.WechatPublicAccountsConfig wechatPublicAccountsConfig = Optional.ofNullable(paramConfigBusinessService.findValueOrEnumDefault(boardroom.getTenantId(), TenantParamConfig.WECOM_APPLICATION_CONFIG)).map(e -> JSONObject.parseObject(e, TenantParamConfig.WechatPublicAccountsConfig.class)).orElse(TenantParamConfig.WechatPublicAccountsConfig.defaultConfig);
		String publicAppId = wechatPublicAccountsConfig.getPublicAppId();
		TenantParamConfig.WechatPublicMessageConfig wechatPublicMessageConfig = Optional.ofNullable(paramConfigBusinessService.findValueOrEnumDefault(boardroom.getTenantId(), TenantParamConfig.WECHAT_PUBLIC_MESSAGE_CONFIG)).map(e -> JSONObject.parseObject(e, TenantParamConfig.WechatPublicMessageConfig.class)).orElse(TenantParamConfig.WechatPublicMessageConfig.defaultConfig);
		String wxOrderMeetingCode = wechatPublicMessageConfig.getWxOrderMeetingCode();


		if (boardroom != null) {

			UserDetail userDetail = userDetailService.getOne(new LambdaQueryWrapperX<UserDetail>()
					.eq(UserDetail::getWechatPublicOpenId, openId));
			User user = userService.getById(userDetail.getUserId());

			if (user != null) {
				List<WxMpTemplateData> list = new LinkedList<>();
				list.add(new WxMpTemplateData("first", "会议室预约"));
				list.add(new WxMpTemplateData("keyword1", user.getNickname()));
				list.add(new WxMpTemplateData("keyword2", boardroom.getRoomName()));
				list.add(new WxMpTemplateData("keyword3", "8:00~20:00"));
				list.add(new WxMpTemplateData("remark", "点击进入小程序预约会议室"));
				WxMpTemplateMessage.MiniProgram miniProgram = new WxMpTemplateMessage.MiniProgram();
				miniProgram.setAppid(publicAppId);
				miniProgram.setUsePath(false);
				miniProgram.setPagePath(String.format("%s?boardroomId=%s", "pages/reservation/reservation", boardroom.getPkid()));
				log.debug("跳转小程序url=>{}", miniProgram.getPagePath());
				WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder()
						.toUser(openId)
						.templateId(wxOrderMeetingCode)
						.data(list)
						.miniProgram(miniProgram)
						.build();
				try {
					wechatMpCustomService.getTemplateMsgService().sendTemplateMsg(templateMessage);
				} catch (WxErrorException e) {
					log.error("sendOrderMeetingMsg异常", e);
				}
			}

		}
	}



	@Override
	public void sendAttendMeetingMsg(Meeting meeting, List<String> openids) {

		TenantParamConfig.WechatPublicMessageConfig wechatPublicMessageConfig = Optional.ofNullable(paramConfigBusinessService.findValueOrEnumDefault(meeting.getTenantId(), TenantParamConfig.WECHAT_PUBLIC_MESSAGE_CONFIG)).map(e -> JSONObject.parseObject(e, TenantParamConfig.WechatPublicMessageConfig.class)).orElse(TenantParamConfig.WechatPublicMessageConfig.defaultConfig);
		String wxMeetingStartCode = wechatPublicMessageConfig.getWxMeetingStartCode();

		User creatorUser = Optional.ofNullable(userService.getById(meeting.getCreator())).orElseGet(User::new);
		String roomNames = boardroomService.findBoardroomsByMeetingId(meeting.getPkid()).stream().map(Boardroom::getRoomName).collect(Collectors.joining(","));

		List<WxMpTemplateData> list = new LinkedList<>();
		list.add(new WxMpTemplateData("first", "会议通知"));
		list.add(new WxMpTemplateData("keyword1", meeting.getMeetingName()));
		list.add(new WxMpTemplateData("keyword2", DateUtil.format(meeting.getOpenTime(), "yyyy-MM-dd HH:mm") + "~" + DateUtil.format(meeting.getCloseTime(), "HH:mm")));
		list.add(new WxMpTemplateData("keyword3", roomNames));
		list.add(new WxMpTemplateData("keyword4", creatorUser.getNickname()));
		list.add(new WxMpTemplateData("keyword5", "请准时参加会议！"));
		for (String openid : openids) {
			WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder()
					.toUser(openid)
					.templateId(wxMeetingStartCode)
					.data(list)
					.build();
			try {
				wechatMpCustomService.getTemplateMsgService().sendTemplateMsg(templateMessage);
			} catch (WxErrorException e) {
				log.error("sendAttendMeetingMsg异常", e);
			}
		}
	}

	private void sendMeetingStartMsg(Meeting meeting) {

		TenantParamConfig.WechatPublicMessageConfig wechatPublicMessageConfig = Optional.ofNullable(paramConfigBusinessService.findValueOrEnumDefault(meeting.getTenantId(), TenantParamConfig.WECHAT_PUBLIC_MESSAGE_CONFIG)).map(e -> JSONObject.parseObject(e, TenantParamConfig.WechatPublicMessageConfig.class)).orElse(TenantParamConfig.WechatPublicMessageConfig.defaultConfig);
		String wxMeetingStartCode = wechatPublicMessageConfig.getWxMeetingStartCode();


		User creatorUser = Optional.ofNullable(userService.getById(meeting.getCreator())).orElseGet(User::new);
		String roomNames = boardroomService.findBoardroomsByMeetingId(meeting.getPkid()).stream().map(Boardroom::getRoomName).collect(Collectors.joining(","));


		//用户微信openIds
		List<String> publicOpenIds = userDetailService.findListByUserIds(meeting.getNoticeReceiveUsers().stream().map(User::getPkid).collect(Collectors.toList())).stream().filter(userDetail -> StrUtil.isNotBlank(userDetail.getWechatPublicOpenId())).map(UserDetail::getWechatPublicOpenId).collect(Collectors.toList());

		List<WxMpTemplateData> list = new LinkedList<>();
		list.add(new WxMpTemplateData("first", "会议通知"));
		list.add(new WxMpTemplateData("keyword1", meeting.getMeetingName()));
		list.add(new WxMpTemplateData("keyword2", DateUtil.format(meeting.getOpenTime(), "yyyy-MM-dd HH:mm") + "~" + DateUtil.format(meeting.getCloseTime(), "HH:mm")));
		list.add(new WxMpTemplateData("keyword3", roomNames));
		list.add(new WxMpTemplateData("keyword4", creatorUser.getNickname()));
		list.add(new WxMpTemplateData("keyword5", "请准时参加会议！"));
		WxMpTemplateMessage.MiniProgram miniProgram = new WxMpTemplateMessage.MiniProgram();
		TenantParamConfig.WechatMiniAppConfig wechatMiniAppConfig = JSONObject.parseObject(paramConfigBusinessService.findValueOrEnumDefault(meeting.getTenantId(), TenantParamConfig.WECHAT_MINIAPP_CONFIG), TenantParamConfig.WechatMiniAppConfig.class);
		String miniAppId = wechatMiniAppConfig.getMiniAppId();

		miniProgram.setAppid(miniAppId);
		miniProgram.setUsePath(false);
		miniProgram.setPagePath(String.format("%s?type=%s&meetingId=%s", "pages/meet/meet", AppletToTypeEnum.MEETING_DETAIL.getCode(), meeting.getPkid()));
		log.debug("跳转小程序url=>{}", miniProgram.getPagePath());
		for (String openid : publicOpenIds) {
			WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder()
					.toUser(openid)
					.templateId(wxMeetingStartCode)
					.data(list)
					//.miniProgram(miniProgram)
					.build();
			try {
				wechatMpCustomService.getTemplateMsgService().sendTemplateMsg(templateMessage);
			} catch (WxErrorException e) {
				log.error("sendMeetingStartMsg异常", e);
			}
		}
	}

	private void sendMeetingCancelMsg(Meeting meeting) {
		TenantParamConfig.WechatPublicMessageConfig wechatPublicMessageConfig = Optional.ofNullable(paramConfigBusinessService.findValueOrEnumDefault(meeting.getTenantId(), TenantParamConfig.WECHAT_PUBLIC_MESSAGE_CONFIG)).map(e -> JSONObject.parseObject(e, TenantParamConfig.WechatPublicMessageConfig.class)).orElse(TenantParamConfig.WechatPublicMessageConfig.defaultConfig);
		String wxMeetingCancelCode = wechatPublicMessageConfig.getWxMeetingCancelCode();

		String roomNames = boardroomService.findBoardroomsByMeetingId(meeting.getPkid()).stream().map(Boardroom::getRoomName).collect(Collectors.joining(","));

		//用户微信openIds
		List<String> publicOpenIds = userDetailService.findListByUserIds(meeting.getNoticeReceiveUsers().stream().map(User::getPkid).collect(Collectors.toList())).stream().filter(userDetail -> StrUtil.isNotBlank(userDetail.getWechatPublicOpenId())).map(UserDetail::getWechatPublicOpenId).collect(Collectors.toList());

		List<WxMpTemplateData> list = new LinkedList<>();
		list.add(new WxMpTemplateData("first", "会议取消通知"));
		list.add(new WxMpTemplateData("keyword1", meeting.getMeetingName()));
		list.add(new WxMpTemplateData("keyword2", roomNames));
		list.add(new WxMpTemplateData("keyword3", DateUtil.format(meeting.getOpenTime(), "yyyy-MM-dd HH:mm") + "~" + DateUtil.format(meeting.getCloseTime(), "HH:mm")));
		list.add(new WxMpTemplateData("remark", "会议时间另行通知！"));
		for (String openid : publicOpenIds) {
			WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder()
					.toUser(openid)
					.templateId(wxMeetingCancelCode)
					.data(list)
					.build();
			try {
				wechatMpCustomService.getTemplateMsgService().sendTemplateMsg(templateMessage);
			} catch (WxErrorException e) {
				log.error("sendMeetingCancelMsg异常", e);
			}
		}
	}

	private void sendMeetingChangeMsg(Meeting meeting) {
		TenantParamConfig.WechatPublicMessageConfig wechatPublicMessageConfig = Optional.ofNullable(paramConfigBusinessService.findValueOrEnumDefault(meeting.getTenantId(), TenantParamConfig.WECHAT_PUBLIC_MESSAGE_CONFIG)).map(e -> JSONObject.parseObject(e, TenantParamConfig.WechatPublicMessageConfig.class)).orElse(TenantParamConfig.WechatPublicMessageConfig.defaultConfig);
		String wxMeetingChangeCode = wechatPublicMessageConfig.getWxMeetingChangeCode();

		String roomNames = boardroomService.findBoardroomsByMeetingId(meeting.getPkid()).stream().map(Boardroom::getRoomName).collect(Collectors.joining(","));

		//用户微信openIds
		List<String> publicOpenIds = userDetailService.findListByUserIds(meeting.getNoticeReceiveUsers().stream().map(User::getPkid).collect(Collectors.toList())).stream().filter(userDetail -> StrUtil.isNotBlank(userDetail.getWechatPublicOpenId())).map(UserDetail::getWechatPublicOpenId).collect(Collectors.toList());

		List<WxMpTemplateData> list = new LinkedList<>();
		list.add(new WxMpTemplateData("first", "会议变更通知"));
		list.add(new WxMpTemplateData("keyword1", meeting.getMeetingName()));
		list.add(new WxMpTemplateData("keyword2", DateUtil.format(meeting.getOpenTime(), "yyyy-MM-dd HH:mm") + "~" + DateUtil.format(meeting.getCloseTime(), "HH:mm")));
		list.add(new WxMpTemplateData("keyword3", roomNames));
		list.add(new WxMpTemplateData("remark", "请准时参加会议！"));
		WxMpTemplateMessage.MiniProgram miniProgram = new WxMpTemplateMessage.MiniProgram();
		TenantParamConfig.WechatMiniAppConfig wechatMiniAppConfig = JSONObject.parseObject(paramConfigBusinessService.findValueOrEnumDefault(meeting.getTenantId(), TenantParamConfig.WECHAT_MINIAPP_CONFIG), TenantParamConfig.WechatMiniAppConfig.class);
		String miniAppId = wechatMiniAppConfig.getMiniAppId();

		miniProgram.setAppid(miniAppId);
		miniProgram.setUsePath(false);
		miniProgram.setPagePath(String.format("%s?type=%s&meetingId=%s", "pages/meet/meet", AppletToTypeEnum.MEETING_DETAIL.getCode(), meeting.getPkid()));
		log.debug("跳转小程序url=>{}", miniProgram.getPagePath());
		for (String openid : publicOpenIds) {
			WxMpTemplateMessage templateMessage = WxMpTemplateMessage.builder()
					.toUser(openid)
					.templateId(wxMeetingChangeCode)
					.data(list)
					//.miniProgram(miniProgram)
					.build();
			try {
				wechatMpCustomService.getTemplateMsgService().sendTemplateMsg(templateMessage);
			} catch (WxErrorException e) {
				log.error("sendMeetingChangeMsg异常", e);
			}
		}
	}
}
