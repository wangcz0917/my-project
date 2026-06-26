package com.deskmedia.dto;

import com.deskmedia.enumer.NotificationMethod;
import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * 客户端会议保存信息
 * @author chenjiacheng
 * @since 2020/6/18 14:50
 */
@Data
public class MeetingSaveDto {

	/***
	 * 会议id
	 */
	private String meetingId;

	/***
	 * 会议PKID
	 */
	private String roomId;
	/***
	 * 会议名称
	 */
	private String meetingName;
	/***
	 * 主会议室编号
	 */
	private String mainRoomNo;
	/***
	 * 开始时间
	 */
	private String startDate;
	/***
	 * 结束时间
	 */
	private String endData;

	/***
	 *  发起人id
	 */
	private String originatorId;

	/***
	 * 会议预约提醒类型
	 */
	private Integer remindType;

	/***
	 * 通知方式
	 * @see NotificationMethod
	 */
	private Set<Integer> remindTypes;

	/***
	 * 参会人id集合
	 */
	private Set<String> attendUserIds;


	/***
	 * 参会部门id集合
	 * 将该部门下的所有人员参加到该会议
	 */
	private Set<String> attendDepartmentIds;

	/***
	 * 会议介绍
	 */
	private String introduction;

	/**
	 * 大屏欢迎词，用于预开始会议大屏显示的内容
	 */
	private String bigScreenWelcome;

	/**
	 * 参会人员，手动输入的人员数据
	 */
	private String participants;

	/***
	 *  参会人数
	 */
	private Integer joinUserNum;

	/**
	 * 会议安排
	 */
	private String meetingSchedule;

	private Integer isSecrecy;

	/**
	 * 是否是重新发起会议
	 */
	private Boolean isReissue;

	/**
	 * 钉钉日程id
	 */
	private String dingScheduleId;


	/**
	 * 议题列表
	 */
	private List<TopicSaveDTO> topicList;




}
