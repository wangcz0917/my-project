package com.deskmedia.base;

/**
 * job处理类常量
 * @author: zhangs
 * @date: 2019/4/29 16:29
 */
public class JobHandlerConstant {

    /** 会议状态处理 */
    public static final String MEETING_STATUS_HANDLER="meetingStatusHandler";

    /** 通知状态处理 */
    public static final String NOTICE_STATUS_HANDLER="noticeStatusHandler";

    /** 会议结束通知 */
    public static final String NOTICE_END_HANDLER="noticeEndHandler";

    /** 会议信息未审核处理*/
    public static final String MEETING_NOT_APPROVED_HANDLER = "meetingNotApproveHandler";

    /** 周期会议添加处理*/
    public static final String MEETING_CYCLE_HANDLER = "meetingCycleHandler";

    /** 广告推送*/
    public static final String AD_PUSH_HANDLER = "adPushHandler";

    /** 设备关机*/
    public static final String NODE_SHUTDOWN_HANDLER = "nodeShutdownHandler";

    /** 设备开机*/
    public static final String NODE_START_HANDLER = "nodeStartHandler";

    /** 设备操作*/
    public static final String NODE_OPERATION_HANDLER="nodeOperationHandler";

    /** 可立控场景处理 */
    public static final String SITUATION_STATUS_HANDLER="situationStatusHandler";
}
