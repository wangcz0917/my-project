package com.deskmedia.enumer.module;

public enum MenuEnum {

    HOME("系统首页", "home", 1, MenuTypeEnum.CATALOG.getValue(), "home", "/home", "@/views/wzhindex/home.vue", "", null),
    MEETING_MANAGE("会议管理", "meeting", 1, MenuTypeEnum.CATALOG.getValue(), "clipboard", "/wzhmeeting", "", "", null),
    USER_PERMISSIONS("人员权限管理", "M_Personnel", 1, MenuTypeEnum.CATALOG.getValue(), "home", "M_Personnel", "@/test", "M_Personnel", null),
    USER_PERMISSIONS_HW("会务人员", "M_Conference_Coordinator", 1, MenuTypeEnum.CATALOG.getValue(), "home", "M_Conference_Coordinator", "@/test", "M_Conference_Coordinator", MenuEnum.USER_PERMISSIONS),
    USER_PERMISSIONS_DEP("部门管理员", "M_DEPT_ADMIN", 1, MenuTypeEnum.CATALOG.getValue(), "home", "M_DEPT_ADMIN", "@/test", "M_DEPT_ADMIN", MenuEnum.USER_PERMISSIONS),
    USER_PERMISSIONS_COMMON("普通人员", "M_Common_User", 1, MenuTypeEnum.CATALOG.getValue(), "home", "M_Common_User", "@/test", "M_Common_User", MenuEnum.USER_PERMISSIONS),
    USER_PERMISSIONS_BORROWING("借阅管理人员", "M_Borrowing_Coordinator", 1, MenuTypeEnum.CATALOG.getValue(), "home", "M_Borrowing_Coordinator", "@/test", "M_Borrowing_Coordinator", MenuEnum.USER_PERMISSIONS),
    USER_PERMISSIONS_SECRETARY("会议秘书", "M_Conference_Secretary", 1, MenuTypeEnum.CATALOG.getValue(), "home", "M_Conference_Secretary", "@/test", "M_Conference_Secretary", MenuEnum.USER_PERMISSIONS),
    MEETING_APPOINTMENT("会议预约", "meeting:appointment:list", 1, MenuTypeEnum.MENU.getValue(), "flag", "wizard-index", "@/views/wzhappoint/meetingDataPage.vue", "wizard-index", MenuEnum.MEETING_MANAGE),
    MEETING_LIST("会议列表", "meeting:list:list", 1, MenuTypeEnum.MENU.getValue(), "navicon-round", "meeting-list", "@/views/wzhmeeting/meeting/meetinglist.vue", "meeting-list", MenuEnum.MEETING_MANAGE),
    TOPIC_LIST("议题列表", "meeting:topic:list", 1, MenuTypeEnum.MENU.getValue(), "clipboard", "topic-list", "@/views/wzhmeeting/topic/topiclist.vue", "topic-list", MenuEnum.MEETING_MANAGE),
    FILES_LIST("资料列表", "meeting:files:list", 1, MenuTypeEnum.MENU.getValue(), "document", "files-list", "@/views/wzhmeeting/files/fileslist.vue", "files-list", MenuEnum.MEETING_MANAGE),
    MEETING_CONTROL("会议中控", "meeting:control:list", 1, MenuTypeEnum.MENU.getValue(), "android-desktop", "control-page", "@/views/wzhcontrol/controlpage.vue", "control-page", MenuEnum.MEETING_MANAGE),
    VOTE_MANAGE("投票管理", "meeting:vote:list", 1, MenuTypeEnum.MENU.getValue(), "stats-bars", "vote-list", "@/views/wzhvote/votelist.vue", "vote-list", MenuEnum.MEETING_MANAGE),
    CALL_LIST("呼叫列表", "meeting:call:list", 1, MenuTypeEnum.MENU.getValue(), "ios-telephone", "services-list", "@/views/wzhservices/list.vue", "services-list", MenuEnum.MEETING_MANAGE),
    NOTICE_LIST("通知列表", "meeting:notice:list", 1, MenuTypeEnum.MENU.getValue(), "chatbox-working", "notice-list", "@/views/wzhnotice/noticelist.vue", "notice-list", MenuEnum.MEETING_MANAGE),
    PERFECT_MEETING("完善会议", "meeting:perfect:list", 1, MenuTypeEnum.MENU.getValue(), "edit", "perfect-meeting-list", "@/views/wzhmeeting/perfect/perfectlist.vue", "perfect-meeting-list", MenuEnum.MEETING_MANAGE),
    MEETING_DATA_STATISTICS("会议数据统计", "meeting:meeting_statistics:list", 1, MenuTypeEnum.MENU.getValue(), "navicon", "statist-meet", "@/views/wzhstatist/meetstatist/meetingstatist.vue", "statist-meet", MenuEnum.MEETING_MANAGE),
    MEETING_USER_STATISTICS("会议人员统计", "meeting:user_statistics:list", 1, MenuTypeEnum.MENU.getValue(), "android-contacts", "statist-user", "@/views/wzhstatist/userstatist/meetuserstatist.vue", "statist-user", MenuEnum.MEETING_MANAGE),
    TOPIC_MANAGE("议题管理", "topic:manage:list", 1, MenuTypeEnum.MENU.getValue(), "radio-waves", "/issue", "@/views/issue/myissue.vue", "my-issue", null),
    NOTICE_PUBLISH("信息发布", "notice:publish:list", 1, MenuTypeEnum.MENU.getValue(), "map", "release-list", "@/views/wzhrelease/releaseList.vue", "release-list", null),
    DEVICE_STATUS("设备状态", "device:status:list", 1, MenuTypeEnum.MENU.getValue(), "android-apps", "monitoring", "@/views/wzhequipment/monitoring/index.vue", "monitoring", null),
    USER_MANAGE("人员管理", "user", 1, MenuTypeEnum.CATALOG.getValue(), "person-stalker", "/wzhuser", "", "", null),
    USER_LIST("人员列表", "user:user:list", 1, MenuTypeEnum.MENU.getValue(), "ios-people", "user-list", "@/views/wzhuser/userlist.vue", "user-list", MenuEnum.USER_MANAGE),
    DEPARTMENT_MANAGE("部门管理", "user:department:list", 1, MenuTypeEnum.MENU.getValue(), "ios-pricetags", "user-company", "@/views/wzhuser/usercompany.vue", "user-company", MenuEnum.USER_MANAGE),
    RANK_MANAGE("职位管理", "user:rank:list", 1, MenuTypeEnum.MENU.getValue(), "ios-bookmarks", "user-rank", "@/views/wzhuser/userrank.vue", "user-rank", MenuEnum.USER_MANAGE),
    LOG_MANAGE("日志管理", "log:manage:list", 1, MenuTypeEnum.MENU.getValue(), "ios-paper", "log-list", "@/views/wzhlog/loglist.vue", "log-list", null),
    SYSTEM_MANAGE("系统管理", "system", 1, MenuTypeEnum.CATALOG.getValue(), "gear-b", "/wzhsystem", "", "", null),
    MANAGER_MANAGE("管理员管理", "sys:manager:list", 1, MenuTypeEnum.MENU.getValue(), "android-contacts", "system-admin", "@/views/wzhsystem/admin/admin.vue", "system-admin", MenuEnum.SYSTEM_MANAGE),
    TERMINAL_MANAGE("终端管理", "sys:terminal:list", 1, MenuTypeEnum.MENU.getValue(), "clipboard", "node-manage", "@/views/wzhsystem/nodeManage/nodeList.vue", "node-manage", MenuEnum.SYSTEM_MANAGE),
    FLOOR_MANAGE("楼层管理", "sys:floor:list", 1, MenuTypeEnum.MENU.getValue(), "cube", "system-floor-manage", "@/views/wzhsystem/floorManage/index.vue", "system-floor-manage", MenuEnum.SYSTEM_MANAGE),
    ROOM_MANAGE("会议室管理", "sys:room:list", 1, MenuTypeEnum.MENU.getValue(), "social-instagram", "system-room", "@/views/wzhsystem/room/room.vue", "system-room", MenuEnum.SYSTEM_MANAGE),
    MEETING_TYPE("会议类型", "sys:meeting_type:list", 1, MenuTypeEnum.MENU.getValue(), "toggle-filled", "meeting-template", "@/views/wzhsystem/meetingtemplate/meetingtemplatelist.vue", "meeting-template", MenuEnum.SYSTEM_MANAGE),
    FILE_FORMAT_MANAGE("文件格式管理", "sys:file_format:list", 1, MenuTypeEnum.MENU.getValue(), "filing", "system-format", "@/views/wzhsystem/format/format.vue", "system-format", MenuEnum.SYSTEM_MANAGE),
    ROLE_MANAGE("角色权限管理", "sys:role:list", 1, MenuTypeEnum.MENU.getValue(), "female", "system-power", "@/views/wzhsystem/power.vue", "system-power", MenuEnum.SYSTEM_MANAGE),
    SCREEN_MANAGE("前后屏模板管理", "sys:screen:list", 1, MenuTypeEnum.MENU.getValue(), "android-expand", "system-sreen", "@/views/wzhsystem/sreen/sreen.vue", "system-sreen", MenuEnum.SYSTEM_MANAGE),
    FLOW_MANAGE("流程审批模板管理", "sys:flow:list", 1, MenuTypeEnum.MENU.getValue(), "arrow-graph-up-right", "system-flowPath", "@/views/wzhsystem/flowPath/flowPathTemplate.vue", "system-flowPath", MenuEnum.SYSTEM_MANAGE),
    NAVIGATION_MANAGE("会议向导配置管理", "sys:navigation:list", 1, MenuTypeEnum.MENU.getValue(), "ios-paperplane", "system-wizard", "@/views/wzhsystem/wizard.vue", "system-wizard", MenuEnum.SYSTEM_MANAGE),
    CALL_TYPE_MANAGE("呼叫类型管理", "sys:call_type:list", 1, MenuTypeEnum.MENU.getValue(), "settings", "services-type", "@/views/wzhservices/type.vue", "services-type", MenuEnum.SYSTEM_MANAGE),
    DEVICE_TYPE_MANAGE("设备管理", "sys:device:list", 1, MenuTypeEnum.MENU.getValue(), "ios-briefcase", "system-equipment", "@/views/wzhsystem/equipment/index.vue", "system-equipment", MenuEnum.SYSTEM_MANAGE),
    HOT_WORD_MANAGE("热词管理", "sys:hot_word:list", 1, MenuTypeEnum.MENU.getValue(), "fireball", "system-hotWords", "@/views/wzhsystem/hotWords/hotWords.vue", "system-hotWords", MenuEnum.SYSTEM_MANAGE),
    FONT_MANAGE("字体管理", "sys:font:list", 1, MenuTypeEnum.MENU.getValue(), "social-tumblr-outline", "system-typeface", "@/views/wzhsystem/typeface/typefaceList.vue", "system-typeface", MenuEnum.SYSTEM_MANAGE),
    TENANT_MANAGE("租户管理", "sys:tenant:list", 1, MenuTypeEnum.MENU.getValue(), "ios-location-outline", "tenant-list", "@/views/tenant/tenantList.vue", "tenant-list", MenuEnum.SYSTEM_MANAGE),
    CONFIG_MANAGE("参数配置管理", "sys:config:list", 1, MenuTypeEnum.MENU.getValue(), "ios-settings-strong", "system-deploy", "@/views/wzhsystem/paraconfig.vue", "system-deploy", MenuEnum.SYSTEM_MANAGE),
    CONFIG_MANAGE_WEBSOCKET("WEBSOCKET配置", "M_WebSocket", 1, MenuTypeEnum.MENU.getValue(), "home", "M_WebSocket", "@/test", "M_WebSocket", MenuEnum.CONFIG_MANAGE),
    CONFIG_MANAGE_BASE("基础配置", "CONFIG_MANAGE_BASE", 1, MenuTypeEnum.MENU.getValue(), "home", "CONFIG_MANAGE_BASE", "@/test", "CONFIG_MANAGE_BASE", MenuEnum.CONFIG_MANAGE),
    CONFIG_MANAGE_WIFI_BASE_STATION("WiFi墨水屏基站配置", "CONFIG_MANAGE_WIFI_BASE_STATION", 1, MenuTypeEnum.MENU.getValue(), "home", "M_WebSocket", "@/test", "CONFIG_MANAGE_WIFI_BASE_STATION", MenuEnum.CONFIG_MANAGE),
    CONFIG_MANAGE_CLIENT("客户端配置", "CONFIG_MANAGE_CLIENT", 1, MenuTypeEnum.MENU.getValue(), "home", "CONFIG_MANAGE_CLIENT", "@/test", "CONFIG_MANAGE_CLIENT", MenuEnum.CONFIG_MANAGE),
    CONFIG_MANAGE_SECURITY("安全策略配置", "M_Security", 1, MenuTypeEnum.MENU.getValue(), "home", "M_Security", "@/test", "M_Security", MenuEnum.CONFIG_MANAGE),
    CONFIG_MANAGE_TCP("TCP配置", "M_TCP", 1, MenuTypeEnum.MENU.getValue(), "home", "M_WebSocket", "@/test", "M_WebSocket", MenuEnum.CONFIG_MANAGE),
    CONFIG_MANAGE_COM("串口配置", "M_SerialPortsMan", 1, MenuTypeEnum.MENU.getValue(), "home", "M_SerialPortsMan", "@/test", "M_SerialPortsMan", MenuEnum.CONFIG_MANAGE),
    EXTEND_MANAGE("拓展信息管理", "sys:extend:list", 1, MenuTypeEnum.MENU.getValue(), "ios-paper", "system-topic", "@/views/wzhsystem/topictype.vue", "system-topic", MenuEnum.SYSTEM_MANAGE),
    MDM_MANAGE("MDM管控", "sys:mdm:list", 1, MenuTypeEnum.MENU.getValue(), "locked", "system-mdm-management", "@/views/wzhsystem/mdmManagement/mdmManagement.vue", "system-mdm-management", MenuEnum.SYSTEM_MANAGE),

    VOICEPRINT_MANAGE("声纹管理", "sys:voice:list", 1, MenuTypeEnum.CATALOG.getValue(), "home", "system-voice", "@/test", "", MenuEnum.SYSTEM_MANAGE),
    MINUTES_MANAGE("会议纪要模板管理", "sys:minutes:list", 1, MenuTypeEnum.CATALOG.getValue(), "home", "system-minutes", "@/test", "", MenuEnum.SYSTEM_MANAGE),
    //升降器菜单
    HOMES("首页", "HOMES", 2, MenuTypeEnum.CATALOG.getValue(), "home", "HOMES", "@/test", "HOMES", null),
    HOME_CHRY("切换议题", "HOME-CHRY", 2, MenuTypeEnum.BUTTON.getValue(), "home", "CHRY", "@/test", "CHRY", MenuEnum.HOMES),
    HOME_HYYC("会议议程", "HOME-HYYC", 2, MenuTypeEnum.BUTTON.getValue(), "home", "HYYC", "@/test", "HYYC", MenuEnum.HOMES),
    HOME_YTWJ("议题文件", "HOME-YTWJ", 2, MenuTypeEnum.BUTTON.getValue(), "home", "YTWJ", "@/test", "YTWJ", MenuEnum.HOMES),
    HOME_HYTP("会议投票", "HOME-HYTP", 2, MenuTypeEnum.BUTTON.getValue(), "home", "HYTP", "@/test", "HYTP", MenuEnum.HOMES),
    EMCEE_CONTROL("主持人控制", "P_AdminMenu_Use", 2, MenuTypeEnum.CATALOG.getValue(), "home", "HOST", "@/test", "HOST", null),
    EMCEE_CONTROL_QHYT("切换议题", "HOST-QHYT", 2, MenuTypeEnum.BUTTON.getValue(), "home", "QHYT", "@/test", "QHYT", MenuEnum.EMCEE_CONTROL),
    EMCEE_CONTROL_SQ("交互申请", "HOST-SQ", 2, MenuTypeEnum.BUTTON.getValue(), "home", "SQ", "@/test", "SQ", MenuEnum.EMCEE_CONTROL),
    EMCEE_CONTROL_HOST("主持控制", "HOST-ZCKZ", 2, MenuTypeEnum.BUTTON.getValue(), "home", "ZCKZ", "@/test", "ZCKZ", MenuEnum.EMCEE_CONTROL),
    EMCEE_CONTROL_XHKZ("设备管控", "HOST-XHKZ", 2, MenuTypeEnum.BUTTON.getValue(), "home", "XHKZ", "@/test", "XHKZ", MenuEnum.EMCEE_CONTROL),
    EMCEE_CONTROL_QHHY("切换会议", "HOST-QHHY", 2, MenuTypeEnum.BUTTON.getValue(), "home", "QHHY", "@/test", "QHHY", MenuEnum.EMCEE_CONTROL),
    TASKBAR("任务栏", "TASKBAR", 2, MenuTypeEnum.CATALOG.getValue(), "home", "TASKBAR", "@/test", "TASKBAR", null),
    TASKBAR_USB("USB上传", "TASKBAR-USB", 2, MenuTypeEnum.BUTTON.getValue(), "home", "USB", "@/test", "USB", MenuEnum.TASKBAR),
    TASKBAR_SQ("交互申请", "TASKBAR-SQ", 2, MenuTypeEnum.BUTTON.getValue(), "home", "SQ", "@/test", "SQ", MenuEnum.TASKBAR),
    TASKBAR_HJFW("呼叫服务", "TASKBAR-HJFW", 2, MenuTypeEnum.BUTTON.getValue(), "home", "HJFW", "@/test", "HJFW", MenuEnum.TASKBAR),
    TASKBAR_JLTS("交流提示", "TASKBAR-JLTS", 2, MenuTypeEnum.BUTTON.getValue(), "home", "JLTS", "@/test", "JLTS", MenuEnum.TASKBAR),
    SEARCH("搜索框", "SEARCH", 2, MenuTypeEnum.CATALOG.getValue(), "home", "SEARCH", "@/test", "SEARCH", null),
    SEARCH_VOTE("会议投票", "SEARCH-VOTE", 2, MenuTypeEnum.BUTTON.getValue(), "home", "SEARCH-VOTE", "@/test", "SEARCH-VOTE", MenuEnum.SEARCH),
    SEARCH_MEETING("会议文件", "SEARCH-MEETING", 2, MenuTypeEnum.BUTTON.getValue(), "home", "SEARCH-MEETING", "@/test", "SEARCH-MEETING", MenuEnum.SEARCH),
    SEARCH_USER("通讯录", "SEARCH-USER", 2, MenuTypeEnum.BUTTON.getValue(), "home", "SEARCH-USER", "@/test", "SEARCH-USER", MenuEnum.SEARCH),
    SEARCH_TASK("我的任务", "SEARCH-TASK", 2, MenuTypeEnum.BUTTON.getValue(), "home", "SEARCH-TASK", "@/test", "SEARCH-TASK", MenuEnum.SEARCH),
    SEARCH_MEFILE("批注记录", "SEARCH-MEFILE", 2, MenuTypeEnum.BUTTON.getValue(), "home", "SEARCH-MEFILE", "@/test", "SEARCH-MEFILE", MenuEnum.SEARCH),
    PERSONAL("个人中心", "PERSONAL", 2, MenuTypeEnum.CATALOG.getValue(), "home", "PERSONAL", "@/test", "PERSONAL", null),
    PERSONAL_INFO("个人信息", "PERSONAL-INFO", 2, MenuTypeEnum.BUTTON.getValue(), "home", "PERSONAL-INFO", "@/test", "PERSONAL-INFO", MenuEnum.PERSONAL),
    PERSONAL_MEETING("我的会议", "PERSONAL-MEETING", 2, MenuTypeEnum.BUTTON.getValue(), "home", "PERSONAL-MEETING", "@/test", "PERSONAL-INFO", MenuEnum.PERSONAL),
    PERSONAL_TASK("我的任务", "PERSONAL-TASK", 2, MenuTypeEnum.BUTTON.getValue(), "home", "PERSONAL-TASK", "@/test", "PERSONAL-TASK", MenuEnum.PERSONAL),
    PERSONAL_APPROVE("我的审批", "PERSONAL-APPROVE", 2, MenuTypeEnum.CATALOG.getValue(), "home", "PERSONAL-APPROVE", "@/test", "PERSONAL-APPROVE", MenuEnum.PERSONAL),
    PERSONAL_APPROVE_MEETING("会议列表", "PERSONAL-APPROVE-MEETING", 2, MenuTypeEnum.BUTTON.getValue(), "home", "PERSONAL-APPROVE-MEETING", "@/test", "PERSONAL-APPROVE-MEETING", MenuEnum.PERSONAL_APPROVE),
    PERSONAL_APPROVE_TASK("任务列表", "PERSONAL-APPROVE-TASK", 2, MenuTypeEnum.BUTTON.getValue(), "home", "PERSONAL-APPROVE-TASK", "@/test", "PERSONAL-APPROVE-TASK", MenuEnum.PERSONAL_APPROVE),
    PERSONAL_APPROVE_TOPIC("议题列表", "PERSONAL-APPROVE-TOPIC", 2, MenuTypeEnum.BUTTON.getValue(), "home", "PERSONAL-APPROVE-TOPIC", "@/test", "PERSONAL-APPROVE-TOPIC", MenuEnum.PERSONAL_APPROVE),
    PERSONAL_SYSCONFIG("系统设置", "PERSONAL-SYSCONFIG", 2, MenuTypeEnum.CATALOG.getValue(), "home", "PERSONAL-SYSCONFIG", "@/test", "PERSONAL-SYSCONFIG", MenuEnum.PERSONAL),
    MENU("菜单页", "MENU", 2, MenuTypeEnum.CATALOG.getValue(), "home", "MENU", "@/test", "MENU", null),
    MENU_CHRY("参会人员", "MENU-CHRY", 2, MenuTypeEnum.BUTTON.getValue(), "home", "CHRY", "@/test", "CHRY", MenuEnum.MENU),
    MENU_HYYC("会议议程", "MENU-HYYC", 2, MenuTypeEnum.BUTTON.getValue(), "home", "HYYC", "@/test", "HYYC", MenuEnum.MENU),
    MENU_FOLD("议题文件", "MENU-FOLD", 2, MenuTypeEnum.BUTTON.getValue(), "home", "FOLD", "@/test", "FOLD", MenuEnum.MENU),
    MENU_HYTP("会议投票", "MENU-HYTP", 2, MenuTypeEnum.BUTTON.getValue(), "home", "HYTP", "@/test", "HYTP", MenuEnum.MENU),
    MENU_HYQD("会议签到", "MENU-HYQD", 2, MenuTypeEnum.BUTTON.getValue(), "home", "HYQD", "@/test", "HYQD", MenuEnum.MENU),
    MENU_YTRW("议题任务", "MENU-YTRW", 2, MenuTypeEnum.BUTTON.getValue(), "home", "YTRW", "@/test", "YTRW", MenuEnum.MENU),
    MENU_HJFW("呼叫服务", "MENU-HJFW", 2, MenuTypeEnum.BUTTON.getValue(), "home", "HJFW", "@/test", "HJFW", MenuEnum.MENU),
    MENU_JLTS("交流提示", "MENU-JLTS", 2, MenuTypeEnum.BUTTON.getValue(), "home", "JLTS", "@/test", "JLTS", MenuEnum.MENU),
    MENU_DZBB("电子白板", "MENU-DZBB", 2, MenuTypeEnum.BUTTON.getValue(), "home", "DZBB", "@/test", "DZBB", MenuEnum.MENU),
    MENU_USB("U盘上传", "MENU-USB", 2, MenuTypeEnum.BUTTON.getValue(), "home", "USB", "@/test", "USB", MenuEnum.MENU),
    MENU_JSQ("计算器", "MENU-JSQ", 2, MenuTypeEnum.BUTTON.getValue(), "home", "JSQ", "@/test", "JSQ", MenuEnum.MENU),
    MENU_HYJY("会议纪要", "MENU-HYJY", 2, MenuTypeEnum.BUTTON.getValue(), "home", "HYJY", "@/test", "HYJY", MenuEnum.MENU),
    MENU_WZLL("网站浏览", "MENU-WZLL", 2, MenuTypeEnum.BUTTON.getValue(), "home", "WZLL", "@/test", "WZLL", MenuEnum.MENU),
    MENU_GBCX("关闭程序", "MENU-GBCX", 2, MenuTypeEnum.BUTTON.getValue(), "home", "GBCX", "@/test", "GBCX", MenuEnum.MENU),
    //所有客户端接口日志都临时记录到到模块下
    CLIENT("客户端模块", "CLIENT", 2, MenuTypeEnum.CATALOG.getValue(), "client", "client", "@/test", "client", null),
    ;

    String menuName;
    String permission;
    Integer category;
    Integer type;
    String icon;
    String path;
    String component;
    String componentName;
    MenuEnum parentMenu;

    MenuEnum(String menuName, String permission, Integer category, Integer type, String icon, String path, String component, String componentName, MenuEnum parentMenu) {
        this.menuName = menuName;
        this.permission = permission;
        this.category = category;
        this.type = type;
        this.icon = icon;
        this.path = path;
        this.component = component;
        this.componentName = componentName;
        this.parentMenu = parentMenu;
    }

    public String getMenuName() {
        return menuName;
    }

    public String getPermission() {
        return permission;
    }

    public Integer getCategory() {
        return category;
    }

    public Integer getType() {
        return type;
    }

    public String getIcon() {
        return icon;
    }

    public String getPath() {
        return path;
    }

    public String getComponent() {
        return component;
    }

    public String getComponentName() {
        return componentName;
    }

    public MenuEnum getParentMenu() {
        return parentMenu;
    }
}
