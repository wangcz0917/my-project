package com.deskmedia.base;

public class DingCallbackConstant {

    public static final String CALLBACK_RESPONSE_SUCCESS = "success";

    /**
     * 会议室创建
     */
    public static final String ROOM_CREATE = "create";

    /**
     * 会议室更新
     */
    public static final String ROOM_UPDATE = "update";

    /**
     * 会议室更新
     */
    public static final String ROOM_DELETE = "del";

    /**
     * 会议室审批预定
     */
    public static final String ROOM_MEETING_INIT = "init";

    /**
     * 会议室预定成功
     */
    public static final String ROOM_MEETING_SUCCESS = "bookSuccess";

    /**
     * 会议室预定审批中。
     */
    public static final String ROOM_MEETING_APPROVALING = "approvaling";

    /**
     * 会议室预定取消
     */
    public static final String ROOM_MEETING_CANCEL = "bookCancel";


    /**
     *会议室创建、更新、删除等
     */
    public static final String MEETINGROOM_ROOM_INFO="meetingroom_room_info";

    /**
     *会议室预定等事件，预定成功、取消等。
     */
    public static final String MEETINGROOM_BOOK="meetingroom_book";


    /**
     *会议成员改变
     */
    public static final String ROOM_MEETING_MEMBERS_CHANGES="bookMemberChange";

    /**
     * 审批任务回调
     */
    public static final String BPMS_TASK_CHANGE = "bpms_task_change";

    /**
     * 审批实例回调
     */
    public static final String BPMS_INSTANCE_CHANGE = "bpms_instance_change";

    /**
     * 用户变更	通讯录用户增加
     */
    public static final String USER_ADD_ORG = "user_add_org";

    /**
     * 用户变更	通讯录用户更改
     */
    public static final String USER_MODIFY_ORG = "user_modify_org";

    /**
     * 用户变更	通讯录用户离职
     */
    public static final String USER_LEAVE_ORG = "user_leave_org";

    /**
     * 用户变更	加入企业后用户激活
     */
    public static final String USER_ACTIVE_ORG = "user_active_org";


    /**
     * 用户变更	通讯录用户被设为管理员
     */
    public static final String ORG_ADMIN_ADD = "org_admin_add";

    /**
     * 用户变更	通讯录用户被取消设置管理员
     */
    public static final String ORG_ADMIN_REMOVE = "org_admin_remove";

    /**
     * 部门变更	通讯录企业部门创建
     */
    public static final String ORG_DEPT_CREATE = "org_dept_create";

    /**
     * 部门变更	通讯录企业部门修改
     */
    public static final String ORG_DEPT_MODIFY = "org_dept_modify";

    /**
     * 部门变更	通讯录企业部门删除
     */
    public static final String ORG_DEPT_REMOVE = "org_dept_remove";

    /**
     * 企业信息变更	企业被解散
     */
    public static final String ORG_REMOVE = "org_remove";

    /**
     * 企业信息变更	企业信息发生变更
     */
    public static final String ORG_CHANGE = "org_change";

    /**
     * 角色变更	员工角色信息发生变更
     */
    public static final String LABEL_USER_CHANGE = "label_user_change";

    /**
     * 角色变更	增加角色或者角色组
     */
    public static final String LABEL_CONF_ADD = "label_conf_add";

    /**
     * 角色变更	删除角色或者角色组
     */
    public static final String LABEL_CONF_DEL = "label_conf_del";

    /**
     * 角色变更	修改角色或者角色组
     */
    public static final String LABEL_CONF_MODIFY = "label_conf_modify";

    /**
     * 日程变更
     */
    public static final String CALENDAR_EVENT_CHANGE = "calendar_event_change";



}
