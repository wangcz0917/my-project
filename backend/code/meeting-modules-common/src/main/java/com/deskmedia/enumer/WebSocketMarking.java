package com.deskmedia.enumer;


/**
 * websocket 命令头
 *
 * 初始版本：websocket命令整理v1.5pad补充、升降机补充.xlsx
 * 最新版本：websocket命令整理v1.5pad补充、升降机补充.xlsx
 * @author chenjiacheng
 * @since 2020/7/11 9:35
 */
public enum WebSocketMarking {

	//终端部分
	nodeApply("nodeApply", "终端申请接入"),
	nodeAuth("nodeAuth", "终端授权"),
	nodeCancelAuth("nodeCancelAuth", "终端取消授权"),
	nodeUpBigScreenApply("nodeUpBigScreenApply", "上大屏-申请"),
	nodeUpBigScreenCheck("nodeUpBigScreenCheck", "上大屏-审核"),
	nodeUpBigScreen("nodeUpBigScreen", "上大屏"),
	nodeDownBigScreen("nodeDownBigScreen", "下大屏"),
	nodeSameScreenApply("nodeSameScreenApply", "同屏-申请"),
	nodeSameScreenCheck("nodeSameScreenCheck", "同屏-审核"),
	nodeSameScreen("nodeSameScreen", "同屏"),
	nodeCloseSameScreen("nodeCloseSameScreen", "取消同屏"),
	nodeShutdown("nodeShutdown", "关机"),

	//会议部分
	meetingStart("meetingStart", "会议开始"),
	meetingStop("meetingStop", "会议结束"),
	meetingReload("meetingReload", "初始化（刷新）"),
	meetingAudit("meetingAudit", "会议审核"),

	//用户部分
	userSeat("userSeat", "人员入座"),
	userLeave("userLeave", "人员离座"),
	userSystemLeave("userSystemLeave", "人员离座—管理系统"),
	userRoleChange("userRoleChange", "人员参会角色变更"),
	userSignIn("userSignIn", "人员签到"),
	userRefreshUserSelect("userRefreshUserSelect", "通知重新选人"),
	userScanLogin("userScanLogin", "用户扫码登录"),

	//议题部分
	topicStart("topicStart", "议题开始"),
	topicReload("topicReload", "议题更新"),

	//资料部分
	datumReload("datumReload", "资料更新"),
	datumSlicingCallback("datumSlicingCallback", "切图完成（回调）"),
	datumSynCanvasNewDatum("datumSynCanvasNewDatum", "获取新资料数据"),
	datumDownloadDatum("datumDownloadDatum", "通知下载会议资料"),
	datumOpenVideo("datumOpenVideo", "pad打开视频"),
	datumShareStatus("datumShareStatus", "询问加入分享"),
	shareComment("shareComment", "文件批注"),

	//呼叫部门
	shoutReload("shoutReload", "呼叫发起"),
	shoutDeal("shoutDeal", "呼叫处理"),
	shoutCancel("shoutCancel", "呼叫取消"),

	//通知部分
	noticeSend("noticeSend", "发送通知"),
	//userSignIn("userSignIn", "签到后通知"),
	noticeSendWait("noticeSendWait", "发送通知"),

	//投票部分
	voteReload("voteReload", "投票更新"),
	voteStart("voteStart", "投票发起"),
	voteEnd("voteEnd", "投票完成（公布）"),
	voteCancel("voteCancel", "投票取消"),

	//交流提示
	messageSend("messageSend", "发送消息"),

	//主持控制
	switchModule("switchModule", "模块切换"),
	AKeyControl("AKeyControl", "模块切换"),
	adjournOrder("adjournOrder", "休会"),
	cancelAdjournOrder("cancelAdjournOrder", "取消休会"),



	;
	public String value, name;

	WebSocketMarking(String value, String name) {
		this.value = value;
		this.name = name;
	}


}
