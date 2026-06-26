package com.deskmedia.enumer.module;

import com.deskmedia.enumer.RoleType;

import java.util.ArrayList;
import java.util.List;

import static com.deskmedia.enumer.module.MenuEnum.*;

/**
 * 基础角色枚举，定义系统基础角色和项目中定制的角色，并定义这些角色的基础权限
 * 例如参会端：主持人、参会人员
 * 例如管理后台：会务人员、普通人员
 * 三员权限固定不在此处配置
 * @author chenjc
 * @date 2024-09-13 10:31
 */
public enum DefaultRolePermissionEnum {

    client_emcee("00000000000000000000000000000001","主持人", "chairperson", RoleType.customer, false),
    client_participant("00000000000000000000000000000002","参会人员", "participants", RoleType.customer, true),
    meeting_service("00000000000000000000000000000003","会务人员", "meeting_admin", RoleType.common, false),
    general_user("00000000000000000000000000000004","普通人员", "common", RoleType.common, true),
    sq_admin("00000000000000000000000000000005","授权管理员", "SQ", RoleType.system, false),
    sj_admin("00000000000000000000000000000006","审计管理员", "SJ", RoleType.system, false),
    xt_admin("00000000000000000000000000000007","系统管理员", "XT", RoleType.system, false),
    super_admin("00000000000000000000000000000008","超级管理员", "SUPER", RoleType.system, false),

    ;

    //初始化每个默认角色的权限
    static {
        //客户端
        initClientEmceePermission();
        initClientParticipantPermission();
        //管理后台
        initMeetingServicePermission();
        initGeneralUserPermission();

        //三元
        initXtAdminPermission();
        initSjAdminPermission();
        initSqAdminPermission();

        //超管
        initSuperAdminPermission();
    }

    String id;
    String name;

    Boolean isDefault = false;

    RoleType roleType;

    String code;

    List<MenuEnum> menuEnumList = new ArrayList<>();

    DefaultRolePermissionEnum(String id, String name, String code, RoleType roleType, Boolean isDefault) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.roleType = roleType;
        this.isDefault = isDefault;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public RoleType getRoleType() {
        return roleType;
    }

    public Boolean getDefault() {
        return isDefault;
    }

    public List<MenuEnum> getMenuEnumList() {
        return menuEnumList;
    }

    /**
     * 主持人基础权限
     *
     * @author chenjc
     * @date 2024-09-13 15:46
     */
    public static void initClientEmceePermission() {

        client_emcee.menuEnumList.add(HOMES);
        client_emcee.menuEnumList.add(HOME_CHRY);
        client_emcee.menuEnumList.add(HOME_HYYC);
        client_emcee.menuEnumList.add(HOME_YTWJ);
        client_emcee.menuEnumList.add(HOME_HYTP);
        client_emcee.menuEnumList.add(EMCEE_CONTROL);
        client_emcee.menuEnumList.add(EMCEE_CONTROL_QHYT);
        client_emcee.menuEnumList.add(EMCEE_CONTROL_SQ);
        client_emcee.menuEnumList.add(EMCEE_CONTROL_HOST);
        client_emcee.menuEnumList.add(EMCEE_CONTROL_XHKZ);
        client_emcee.menuEnumList.add(EMCEE_CONTROL_QHHY);
        client_emcee.menuEnumList.add(TASKBAR);
        client_emcee.menuEnumList.add(TASKBAR_USB);
        client_emcee.menuEnumList.add(TASKBAR_SQ);
        client_emcee.menuEnumList.add(TASKBAR_HJFW);
        client_emcee.menuEnumList.add(TASKBAR_JLTS);
        client_emcee.menuEnumList.add(SEARCH);
        client_emcee.menuEnumList.add(SEARCH_VOTE);
        client_emcee.menuEnumList.add(SEARCH_MEETING);
        client_emcee.menuEnumList.add(SEARCH_USER);
        client_emcee.menuEnumList.add(SEARCH_TASK);
        client_emcee.menuEnumList.add(SEARCH_MEFILE);
        client_emcee.menuEnumList.add(PERSONAL);
        client_emcee.menuEnumList.add(PERSONAL_INFO);
        client_emcee.menuEnumList.add(PERSONAL_MEETING);
        client_emcee.menuEnumList.add(PERSONAL_TASK);
        client_emcee.menuEnumList.add(PERSONAL_APPROVE);
        client_emcee.menuEnumList.add(PERSONAL_APPROVE_MEETING);
        client_emcee.menuEnumList.add(PERSONAL_APPROVE_TASK);
        client_emcee.menuEnumList.add(PERSONAL_APPROVE_TOPIC);
        client_emcee.menuEnumList.add(PERSONAL_SYSCONFIG);
        client_emcee.menuEnumList.add(MENU);
        client_emcee.menuEnumList.add(MENU_CHRY);
        client_emcee.menuEnumList.add(MENU_HYYC);
        client_emcee.menuEnumList.add(MENU_FOLD);
        client_emcee.menuEnumList.add(MENU_HYTP);
        client_emcee.menuEnumList.add(MENU_HYQD);
        client_emcee.menuEnumList.add(MENU_YTRW);
        client_emcee.menuEnumList.add(MENU_HJFW);
        client_emcee.menuEnumList.add(MENU_JLTS);
        client_emcee.menuEnumList.add(MENU_DZBB);
        client_emcee.menuEnumList.add(MENU_USB);
        client_emcee.menuEnumList.add(MENU_JSQ);
        client_emcee.menuEnumList.add(MENU_HYJY);
        client_emcee.menuEnumList.add(MENU_WZLL);
        client_emcee.menuEnumList.add(MENU_GBCX);
    }

    /**
     * 参会人员基础权限
     *
     * @author chenjc
     * @date 2024-09-13 15:46
     */
    public static void initClientParticipantPermission() {
        client_participant.menuEnumList.add(HOMES);
        client_participant.menuEnumList.add(HOME_CHRY);
        client_participant.menuEnumList.add(HOME_HYYC);
        client_participant.menuEnumList.add(HOME_YTWJ);
        client_participant.menuEnumList.add(HOME_HYTP);
        client_participant.menuEnumList.add(TASKBAR);
        client_participant.menuEnumList.add(TASKBAR_USB);
        client_participant.menuEnumList.add(TASKBAR_SQ);
        client_participant.menuEnumList.add(TASKBAR_HJFW);
        client_participant.menuEnumList.add(TASKBAR_JLTS);
        client_participant.menuEnumList.add(SEARCH);
        client_participant.menuEnumList.add(SEARCH_VOTE);
        client_participant.menuEnumList.add(SEARCH_MEETING);
        client_participant.menuEnumList.add(SEARCH_USER);
        client_participant.menuEnumList.add(SEARCH_TASK);
        client_participant.menuEnumList.add(SEARCH_MEFILE);
        client_participant.menuEnumList.add(PERSONAL);
        client_participant.menuEnumList.add(PERSONAL_INFO);
        client_participant.menuEnumList.add(PERSONAL_MEETING);
        client_participant.menuEnumList.add(PERSONAL_TASK);
        client_participant.menuEnumList.add(PERSONAL_APPROVE);
        client_participant.menuEnumList.add(PERSONAL_APPROVE_MEETING);
        client_participant.menuEnumList.add(PERSONAL_APPROVE_TASK);
        client_participant.menuEnumList.add(PERSONAL_APPROVE_TOPIC);
        client_participant.menuEnumList.add(PERSONAL_SYSCONFIG);
        client_participant.menuEnumList.add(MENU);
        client_participant.menuEnumList.add(MENU_CHRY);
        client_participant.menuEnumList.add(MENU_HYYC);
        client_participant.menuEnumList.add(MENU_FOLD);
        client_participant.menuEnumList.add(MENU_HYTP);
        client_participant.menuEnumList.add(MENU_HYQD);
        client_participant.menuEnumList.add(MENU_YTRW);
        client_participant.menuEnumList.add(MENU_HJFW);
        client_participant.menuEnumList.add(MENU_JLTS);
        client_participant.menuEnumList.add(MENU_DZBB);
        client_participant.menuEnumList.add(MENU_USB);
        client_participant.menuEnumList.add(MENU_JSQ);
        client_participant.menuEnumList.add(MENU_HYJY);
        client_participant.menuEnumList.add(MENU_WZLL);
        client_participant.menuEnumList.add(MENU_GBCX);
    }


    /**
     * 会务人员基础权限
     *
     * @author chenjc
     * @date 2024-09-13 15:46
     */
    public static void initMeetingServicePermission() {
        meeting_service.menuEnumList.add(HOME);
        meeting_service.menuEnumList.add(MEETING_MANAGE);
        meeting_service.menuEnumList.add(MEETING_APPOINTMENT);
        meeting_service.menuEnumList.add(MEETING_LIST);
        meeting_service.menuEnumList.add(TOPIC_LIST);
        meeting_service.menuEnumList.add(FILES_LIST);
        meeting_service.menuEnumList.add(MEETING_CONTROL);
        meeting_service.menuEnumList.add(VOTE_MANAGE);
        meeting_service.menuEnumList.add(CALL_LIST);
        meeting_service.menuEnumList.add(NOTICE_LIST);
        meeting_service.menuEnumList.add(PERFECT_MEETING);
        meeting_service.menuEnumList.add(MEETING_DATA_STATISTICS);
        meeting_service.menuEnumList.add(MEETING_USER_STATISTICS);
        meeting_service.menuEnumList.add(TOPIC_MANAGE);
        meeting_service.menuEnumList.add(NOTICE_PUBLISH);
        meeting_service.menuEnumList.add(DEVICE_STATUS);

        /*meeting_service.menuEnumList.add(USER_MANAGE);
        meeting_service.menuEnumList.add(USER_LIST);
        meeting_service.menuEnumList.add(DEPARTMENT_MANAGE);
        meeting_service.menuEnumList.add(RANK_MANAGE);*/

        meeting_service.menuEnumList.add(SYSTEM_MANAGE);
        meeting_service.menuEnumList.add(TERMINAL_MANAGE);
        meeting_service.menuEnumList.add(FLOOR_MANAGE);
        meeting_service.menuEnumList.add(ROOM_MANAGE);
        meeting_service.menuEnumList.add(MEETING_TYPE);
        meeting_service.menuEnumList.add(SCREEN_MANAGE);
        meeting_service.menuEnumList.add(FLOW_MANAGE);
        meeting_service.menuEnumList.add(NAVIGATION_MANAGE);
        meeting_service.menuEnumList.add(CALL_TYPE_MANAGE);
        meeting_service.menuEnumList.add(DEVICE_TYPE_MANAGE);
        meeting_service.menuEnumList.add(HOT_WORD_MANAGE);
        meeting_service.menuEnumList.add(FONT_MANAGE);
        meeting_service.menuEnumList.add(USER_PERMISSIONS);
        meeting_service.menuEnumList.add(USER_PERMISSIONS_HW);

    }


    /**
     * 普通人员基础权限
     *
     * @author chenjc
     * @date 2024-09-13 15:46
     */
    public static void initGeneralUserPermission() {
        general_user.menuEnumList.add(HOME);
        general_user.menuEnumList.add(MEETING_MANAGE);
        general_user.menuEnumList.add(MEETING_APPOINTMENT);
        general_user.menuEnumList.add(MEETING_LIST);
        general_user.menuEnumList.add(VOTE_MANAGE);
        general_user.menuEnumList.add(TOPIC_LIST);
        general_user.menuEnumList.add(FILES_LIST);
        general_user.menuEnumList.add(MEETING_CONTROL);
        general_user.menuEnumList.add(PERFECT_MEETING);
        general_user.menuEnumList.add(USER_PERMISSIONS);
        general_user.menuEnumList.add(USER_PERMISSIONS_COMMON);
    }

    /**
      * 超级管理员的基础权限
      *
      * @author zhuzhengshuai
      * @date 2024/12/10
      */
    private static void initSuperAdminPermission() {
        super_admin.menuEnumList.add(HOME);
        super_admin.menuEnumList.add(MEETING_MANAGE);
        super_admin.menuEnumList.add(MEETING_APPOINTMENT);
        super_admin.menuEnumList.add(MEETING_LIST);
        super_admin.menuEnumList.add(TOPIC_LIST);
        super_admin.menuEnumList.add(FILES_LIST);
        super_admin.menuEnumList.add(MEETING_CONTROL);
        super_admin.menuEnumList.add(VOTE_MANAGE);
        super_admin.menuEnumList.add(CALL_LIST);
        super_admin.menuEnumList.add(NOTICE_LIST);
        super_admin.menuEnumList.add(PERFECT_MEETING);
        super_admin.menuEnumList.add(MEETING_DATA_STATISTICS);
        super_admin.menuEnumList.add(MEETING_USER_STATISTICS);
        super_admin.menuEnumList.add(TOPIC_MANAGE);
        super_admin.menuEnumList.add(NOTICE_PUBLISH);
        super_admin.menuEnumList.add(DEVICE_STATUS);
        super_admin.menuEnumList.add(USER_MANAGE);
        super_admin.menuEnumList.add(USER_LIST);
        super_admin.menuEnumList.add(DEPARTMENT_MANAGE);
        super_admin.menuEnumList.add(RANK_MANAGE);
        super_admin.menuEnumList.add(LOG_MANAGE);
        super_admin.menuEnumList.add(SYSTEM_MANAGE);
        super_admin.menuEnumList.add(MANAGER_MANAGE);
        super_admin.menuEnumList.add(TERMINAL_MANAGE);
        super_admin.menuEnumList.add(FLOOR_MANAGE);
        super_admin.menuEnumList.add(ROOM_MANAGE);
        super_admin.menuEnumList.add(MEETING_TYPE);
        super_admin.menuEnumList.add(FILE_FORMAT_MANAGE);
        super_admin.menuEnumList.add(ROLE_MANAGE);
        super_admin.menuEnumList.add(SCREEN_MANAGE);
        super_admin.menuEnumList.add(FLOW_MANAGE);
        super_admin.menuEnumList.add(NAVIGATION_MANAGE);
        super_admin.menuEnumList.add(CALL_TYPE_MANAGE);
        super_admin.menuEnumList.add(DEVICE_TYPE_MANAGE);
        super_admin.menuEnumList.add(HOT_WORD_MANAGE);
        super_admin.menuEnumList.add(FONT_MANAGE);
        super_admin.menuEnumList.add(TENANT_MANAGE);
        super_admin.menuEnumList.add(CONFIG_MANAGE);
        super_admin.menuEnumList.add(EXTEND_MANAGE);
        super_admin.menuEnumList.add(MDM_MANAGE);
        super_admin.menuEnumList.add(CONFIG_MANAGE_BASE);
        super_admin.menuEnumList.add(CONFIG_MANAGE_WIFI_BASE_STATION);
        super_admin.menuEnumList.add(CONFIG_MANAGE_CLIENT);
        super_admin.menuEnumList.add(CONFIG_MANAGE_WEBSOCKET);
        super_admin.menuEnumList.add(CONFIG_MANAGE_TCP);
        super_admin.menuEnumList.add(CONFIG_MANAGE_COM);
        super_admin.menuEnumList.add(CONFIG_MANAGE_SECURITY);
        super_admin.menuEnumList.add(MINUTES_MANAGE);

    }

    /**
     *  授权管理员的基础权限
     *
     * @author zhuzhengshuai
     * @date 2024/12/10
     */
    private static void initSqAdminPermission() {
        sq_admin.menuEnumList.add(HOME);

        sq_admin.menuEnumList.add(USER_MANAGE);
        sq_admin.menuEnumList.add(USER_LIST);
        sq_admin.menuEnumList.add(DEPARTMENT_MANAGE);
        sq_admin.menuEnumList.add(RANK_MANAGE);

        sq_admin.menuEnumList.add(LOG_MANAGE);

        sq_admin.menuEnumList.add(SYSTEM_MANAGE);
        sq_admin.menuEnumList.add(MANAGER_MANAGE);
        sq_admin.menuEnumList.add(CONFIG_MANAGE);
        sq_admin.menuEnumList.add(CONFIG_MANAGE_SECURITY);

        //用户选择器
        xt_admin.menuEnumList.add(MEETING_APPOINTMENT);
    }

    /**
     * 审计管理员的基础权限
     *
     * @author zhuzhengshuai
     * @date 2024/12/10
     */
    private static void initSjAdminPermission() {
        sj_admin.menuEnumList.add(HOME);
        sj_admin.menuEnumList.add(LOG_MANAGE);
    }

    /**
     * 系统管理员的基础权限
     *
     * @author zhuzhengshuai
     * @date 2024/12/10
     */
    private static void initXtAdminPermission() {
        xt_admin.menuEnumList.add(HOME);

        xt_admin.menuEnumList.add(USER_MANAGE);
        xt_admin.menuEnumList.add(USER_LIST);
        xt_admin.menuEnumList.add(DEPARTMENT_MANAGE);
        xt_admin.menuEnumList.add(RANK_MANAGE);

        xt_admin.menuEnumList.add(SYSTEM_MANAGE);
        xt_admin.menuEnumList.add(MANAGER_MANAGE);
        xt_admin.menuEnumList.add(CONFIG_MANAGE);
        xt_admin.menuEnumList.add(CONFIG_MANAGE_SECURITY);

        //用户选择器
        xt_admin.menuEnumList.add(MEETING_APPOINTMENT);

    }

}
