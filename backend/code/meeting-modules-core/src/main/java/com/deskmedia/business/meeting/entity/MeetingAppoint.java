//package com.deskmedia.business.meeting.entity;
//
//import com.alibaba.fastjson.annotation.JSONField;
//import com.deskmedia.base.BaseEntity;
//import com.fasterxml.jackson.annotation.JsonFormat;
//import io.swagger.annotations.ApiModelProperty;
//import lombok.Data;
//import lombok.experimental.Accessors;
//import org.springframework.format.annotation.DateTimeFormat;
//
//import javax.persistence.Column;
//import javax.persistence.Table;
//import javax.persistence.Transient;
//import java.util.Collections;
//import java.util.Date;
//import java.util.List;
//
//@Data

import lombok.experimental.FieldNameConstants;

//@TableName(name = "tbl_meeting_appoint")
//@Accessors(chain = true)
//public class MeetingAppoint extends BaseEntity {
//
//	/**
//	 * 会议ID
//	 */
//	@TableField(name = "meeting_id")
//	private String meetingId;
//
//	/**
//	 * 预约状态：1=审批中,2=已通过,3=未通过,4=已取消
//	 */
//	@TableField(name = "status")
//	private Integer status;
//
//	/**
//	 * 会议室
//	 */
//	@TableField(name = "boardroom_id")
//	@ApiModelProperty(value = "会议室id")
//	private String boardroomId;
//
//	/**
//	 * 预约开会时间
//	 */
//	@ApiModelProperty(value = "预约开会时间")
//	@JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
//	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
//	@TableField(name = "open_time")
//	private Date openTime;
//
//	/**
//	 * 预约闭会时间
//	 */
//	@TableField(name = "close_time")
//	@ApiModelProperty(value = "预约闭会时间")
//	@JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
//	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
//	private Date closeTime;
//
//	/**
//	 * 预约人
//	 */
//	@TableField(name = "initiator_user_id")
//	@JSONField(name = "initiator")
//	private String initiatorUserId;
//
//	/**
//	 * 预约人名称
//	 */
//	@TableField(name = "initiator_name")
//	@ApiModelProperty(value = "预约人")
//	private String initiatorName;
//
//	/**
//	 * 0审核中 1审核通过 2审核拒绝
//	 */
//	@TableField(name = "audit_status")
//	@ApiModelProperty(value = "审核状态 0 审核中  1 审核通过 2 审核拒绝")
//	private Integer auditStatus;
//
//	/**
//	 * 审核时间
//	 */
//	@TableField(name = "audit_time")
//	@ApiModelProperty(value = "审核时间")
//	private Date auditTime;
//
//	/**
//	 * 审核信息
//	 */
//	@TableField(name = "audit_remark")
//	@ApiModelProperty(value = "审核信息")
//	private String auditRemark;
//
//	/**
//	 * 审核人id
//	 */
//	@TableField(name = "audit_user_id")
//	private String auditUserId;
//
//	/**
//	 * 扩展
//	 */
//	@TableField(name = "ext1")
//	private String ext1;
//
//	/**
//	 * 扩展
//	 */
//	@TableField(name = "ext2")
//	private String ext2;
//
//
//	/***
//	 * 审核列表
//	 */
//	@Transient
//	private List<MeetingAuditRecord> meetingAuditRecords;
//
//
//	/**
//	 * 会议表
//	 */
//	@ApiModelProperty(value = "会议表")
//	@Transient
//	private Meeting meeting;
//
//	/**
//	 * 会议列表
//	 */
//	@ApiModelProperty(value = "会议列表")
//	@Transient
//	private List<Meeting> meetingList= Collections.emptyList();
//
//	/**
//	 * 是否审核
//	 */
//	@Transient
//	private Integer isAudit=0;
//
//	/**
//	 * 是否取消
//	 */
//	@Transient
//	private Integer isCancel=0;
//
//	public MeetingAppoint() {
//
//	}
//
//	public MeetingAppoint(String meetingId) {
//		this.meetingId = meetingId;
//	}
//
//	public MeetingAppoint(Integer status, String creator) {
//		Date currentDate = new Date();
//		this.createTime = currentDate;
//		this.updateTime = currentDate;
//		this.status = status;
//		this.creator = creator;
//	}
//
//
//}
