package com.deskmedia.dto.message.messagequeue;

import lombok.Data;

import java.util.Date;


@Data
public class AsrKey {


	private int id ;

	/***
	 * 用户id
	 */
	private String userId;

	/***
	 * 会议id
	 */
	private String meetingId;

	/***
	 * 议题id
	 */
	private String topicId;

	/***
	 * 参会人员id
	 */
	private String topicUserId;

	/***
	 * 终端mac
	 */
	private String mac;

	/***
	 * 麦克编号
	 */
	private String mikeNo;

	/**
	 * 语音麦秆连接模式
	 */
	private String model;

	/**
	 * 用户名称
	 */
	private String userName;

	/**
	 * 用户职位
	 */
	private String userRank;


	private VoiceParagraph voiceParagraph;

	@Data
	public  class VoiceParagraph {
		private Date createTime;
		private Date fillTime;
		private Boolean finished;
		private String meetingId;
		private Integer opinionStatus;
		private Integer PKID;
		private String topicId;
		private String userId;
		private String voiceAbsolutePath;
		private String voicePath;
		private String voiceUrl;

		public Date getCreateTime() {
			return createTime;
		}

		public void setCreateTime(Date createTime) {
			this.createTime = createTime;
		}

		public Date getFillTime() {
			return fillTime;
		}

		public void setFillTime(Date fillTime) {
			this.fillTime = fillTime;
		}

		public Boolean getFinished() {
			return finished;
		}

		public void setFinished(Boolean finished) {
			this.finished = finished;
		}

		public String getMeetingId() {
			return meetingId;
		}

		public void setMeetingId(String meetingId) {
			this.meetingId = meetingId;
		}

		public Integer getOpinionStatus() {
			return opinionStatus;
		}

		public void setOpinionStatus(Integer opinionStatus) {
			this.opinionStatus = opinionStatus;
		}

		public String getTopicId() {
			return topicId;
		}

		public void setTopicId(String topicId) {
			this.topicId = topicId;
		}

		public String getUserId() {
			return userId;
		}

		public void setUserId(String userId) {
			this.userId = userId;
		}

		public String getVoiceAbsolutePath() {
			return voiceAbsolutePath;
		}

		public void setVoiceAbsolutePath(String voiceAbsolutePath) {
			this.voiceAbsolutePath = voiceAbsolutePath;
		}

		public String getVoicePath() {
			return voicePath;
		}

		public void setVoicePath(String voicePath) {
			this.voicePath = voicePath;
		}

		public String getVoiceUrl() {
			return voiceUrl;
		}

		public void setVoiceUrl(String voiceUrl) {
			this.voiceUrl = voiceUrl;
		}

		public Integer getPKID() {
			return PKID;
		}

		public void setPKID(Integer PKID) {
			this.PKID = PKID;
		}
	}
}
