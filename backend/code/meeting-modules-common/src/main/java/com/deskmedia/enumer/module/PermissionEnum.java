package com.deskmedia.enumer.module;

/**
 * 系统模块权限枚举 定义每个模块中权限，命名风格：模块标识_权限名，每个权限标识在整个权限表中不唯一，但在其模块内唯一
 * @author chenjc
 * @date 2024-09-13 10:31
 */
public enum PermissionEnum{


    Meeting_M_Conference_Coordinator("M_Conference_Coordinator", "会务人员", "会务人员", ModuleEnum.Meeting),
    Meeting_M_Meeting_Add("M_Meeting_Add", "新增会议", "新增会议", ModuleEnum.Meeting),
    Meeting_M_Meeting_Topic("M_Meeting_Topic", "议题列表", "议题列表", ModuleEnum.Meeting),
    Meeting_M_Meeting_Datum("M_Meeting_Datum", "资料列表", "资料列表", ModuleEnum.Meeting),
    Meeting_M_Meeting_List("M_Meeting_List", "会议列表", "会议列表", ModuleEnum.Meeting),
    Meeting_M_Meeting_Complete("M_Meeting_Complete", "完善会议", "完善会议", ModuleEnum.Meeting),
    Meeting_M_ShoutServList("M_ShoutServList", "呼叫列表", "呼叫列表", ModuleEnum.Meeting),
    Meeting_M_Notic("M_Notic", "通知列表", "通知列表", ModuleEnum.Meeting),
    Meeting_M_Vote("M_Vote", "投票列表", "投票列表", ModuleEnum.Meeting),
    Meeting_M_MeetingCenter("M_MeetingCenter", "会议中控", "会议中控", ModuleEnum.Meeting),
    User_M_User("M_User", "人员列表", "人员列表", ModuleEnum.User),
    User_M_Department("M_Department", "部门管理", "部门管理", ModuleEnum.User),
    User_M_Position("M_Position", "职位管理", "职位管理", ModuleEnum.User),
    Log_M_LogCenter("M_LogCenter", "日志列表", "日志列表", ModuleEnum.Log),
    System_M_Sys_Admin("M_Sys_Admin", "管理员管理", "管理员管理", ModuleEnum.System),
    TaskTopic_M_Issue("M_Issue", "任务议题列表", "任务议题列表", ModuleEnum.TaskTopic),
    System_M_FileFormat("M_FileFormat", "文件格式管理", "文件格式管理", ModuleEnum.System),
    System_M_MeetingRoom("M_MeetingRoom", "会议室管理", "会议室管理", ModuleEnum.System),
    System_M_ShoutServTypeM("M_ShoutServTypeM", "呼叫类型管理", "呼叫类型管理", ModuleEnum.System),


    System_M_NodeLayout("M_NodeLayout", "终端布局管理", "终端布局管理", ModuleEnum.System),
    System_M_LayoutTemplate("M_LayoutTemplate", "前后屏模板管理", "前后屏模板管理", ModuleEnum.System),
    System_M_MeetingNav("M_MeetingNav", "会议向导配置管理", "会议向导配置管理", ModuleEnum.System),
    System_M_MeetingTemplate("M_MeetingTemplate", "会议类型", "会议类型", ModuleEnum.System),
    System_M_ParamDeploy("M_ParamDeploy", "参数配置管理", "参数配置管理", ModuleEnum.System),
    System_M_WebSocket("M_WebSocket", "WEBSOCKET配置", "WEBSOCKET配置", ModuleEnum.System),
    System_M_TCP("M_TCP", "TCP配置", "TCP配置", ModuleEnum.System),
    System_M_SerialPortsMan("M_SerialPortsMan", "串口配置", "串口配置", ModuleEnum.System),


    emcee_control_P_AdminMenu_Use("P_AdminMenu_Use", "主持控制", "主持控制", ModuleEnum.emcee_control),
    Client_HYXX("HYXX", "会议信息", "会议信息", ModuleEnum.Client),
    Client_QDXX("QDXX", "签到信息", "签到信息", ModuleEnum.Client),
    Client_CHRY("CHRY", "参会人员", "参会人员", ModuleEnum.Client),
    Client_HYJY("HYJY", "会议纪要", "会议纪要", ModuleEnum.Client),
    Client_HYQD("HYQD", "会议签到", "会议签到", ModuleEnum.Client),
    Client_HYYT("HYYT", "会议议题", "会议议题", ModuleEnum.Client),
    Client_JHGN("JHGN", "交互功能", "交互功能", ModuleEnum.Client),
    Client_TZGG("TZGG", "通知公告", "通知公告", ModuleEnum.Client),
    Client_HJFW("HJFW", "呼叫服务", "呼叫服务", ModuleEnum.Client),
    Client_JLTS("JLTS", "交流提示", "交流提示", ModuleEnum.Client),
    Client_HYTP("HYTP", "会议投票", "会议投票", ModuleEnum.Client),
    Client_SYGJ("SYGJ", "实用工具", "实用工具", ModuleEnum.Client),
    Client_JSQ1("JSQ1", "计算器", "计算器", ModuleEnum.Client),
    Client_USB("USB", "U盘", "U盘", ModuleEnum.Client),
    Client_GBCX("GBCX", "关闭程序", "关闭程序", ModuleEnum.Client),
    Client_GDGN("GDGN", "更多功能", "更多功能", ModuleEnum.Client),
    emcee_control_QHHY("QHHY", "切换会议", "切换会议", ModuleEnum.emcee_control),
    emcee_control_CQXT("CQXT", "重启系统", "重启系统", ModuleEnum.emcee_control),
    emcee_control_QHYT("QHYT", "切换议题", "切换议题", ModuleEnum.emcee_control),
    emcee_control_XHKZ("XHKZ", "信号控制", "信号控制", ModuleEnum.emcee_control),
    emcee_control_TYGJ("TYGJ", "统一关机", "统一关机", ModuleEnum.emcee_control),
    emcee_control_YJDW("YJDW", "一键定位", "一键定位", ModuleEnum.emcee_control),
    emcee_control_XH("XH", "休会", "休会", ModuleEnum.emcee_control),
    Client_HYYC("HYYC", "会议议程", "会议议程", ModuleEnum.Client),
    Meeting_M_Common_User("M_Common_User", "普通人员", "普通人员", ModuleEnum.Meeting),
    Client_taskbar_HYQD("HYQD", "会议签到", "会议签到", ModuleEnum.Client_taskbar),
    Client_taskbar_HJFW("HJFW", "呼叫服务", "呼叫服务", ModuleEnum.Client_taskbar),
    Client_taskbar_JLTS("JLTS", "交流提示", "交流提示", ModuleEnum.Client_taskbar),
    Client_taskbar_LMT("LMT", "流媒体", "流媒体", ModuleEnum.Client_taskbar),
    Client_taskbar_DZBB("DZBB", "电子白板", "电子白板", ModuleEnum.Client_taskbar),
    Client_taskbar_USB("USB", "U盘上传", "U盘上传", ModuleEnum.Client_taskbar),
    Client_taskbar_JSQ("JSQ", "计算器", "计算器", ModuleEnum.Client_taskbar),
    Client_taskbar_CQXT("CQXT", "重启系统", "重启系统", ModuleEnum.Client_taskbar),
    Client_taskbar_XH("XH", "休会", "休会", ModuleEnum.Client_taskbar),
    Client_taskbar_SFRZ("SFRZ", "身份认证", "身份认证", ModuleEnum.Client_taskbar),
    Client_taskbar_CHRY("CHRY", "参会人员", "参会人员", ModuleEnum.Client_taskbar),
    Client_taskbar_HYYC("HYYC", "会议议程", "会议议程", ModuleEnum.Client_taskbar),
    Client_taskbar_YTWJ("YTWJ", "议题文件", "议题文件", ModuleEnum.Client_taskbar),
    Client_taskbar_HYTP("HYTP", "会议投票", "会议投票", ModuleEnum.Client_taskbar),
    Client_home_HYXX("HYXX", "会议信息", "会议信息", ModuleEnum.Client_home),
    Client_home_QDXX("QDXX", "签到信息", "签到信息", ModuleEnum.Client_home),
    Client_home_CHRY("CHRY", "参会人员", "参会人员", ModuleEnum.Client_home),
    Client_home_HYJY("HYJY", "会议纪要", "会议纪要", ModuleEnum.Client_home),
    Client_home_HYQD("HYQD", "会议签到", "会议签到", ModuleEnum.Client_home),
    Client_home_HYYT("HYYT", "会议议题", "会议议题", ModuleEnum.Client_home),
    Client_home_JHGN("JHGN", "交互功能", "交互功能", ModuleEnum.Client_home),
    Client_home_TZGG("TZGG", "通知公告", "通知公告", ModuleEnum.Client_home),
    Client_home_HJFW("HJFW", "呼叫服务", "呼叫服务", ModuleEnum.Client_home),
    Client_home_JLTS("JLTS", "交流提示", "交流提示", ModuleEnum.Client_home),
    Client_home_HYTP("HYTP", "会议投票", "会议投票", ModuleEnum.Client_home),
    Client_home_SYGJ("SYGJ", "实用工具", "实用工具", ModuleEnum.Client_home),
    Client_home_JSQ1("JSQ1", "计算器", "计算器", ModuleEnum.Client_home),
    Client_home_USB("USB", "U盘", "U盘", ModuleEnum.Client_home),
    Client_home_GBCX("GBCX", "关闭程序", "关闭程序", ModuleEnum.Client_home),
    Client_home_GDGN("GDGN", "更多功能", "更多功能", ModuleEnum.Client_home),
    Client_home_HYYC("HYYC", "会议议程", "会议议程", ModuleEnum.Client_home),
    Client_M_Client_Briefing("M_Client_Briefing", "简报功能", "简报功能", ModuleEnum.Client),
    Client_M_Client_Secretary("M_Client_Secretary", "会议纪要录入", "会议纪要录入", ModuleEnum.Client),
    Client_M_Client_Standing("M_Client_Standing", "委员控制", "委员控制", ModuleEnum.Client),
    //Equipment_equManage("equManage", "设备管理", "设备管理", ModuleEnum.Equipment),
    //Equipment_equAgreement("equAgreement", "设备协议", "设备协议", ModuleEnum.Equipment),
    //Equipment_operating("operating", "设备操作", "设备操作", ModuleEnum.Equipment),
    //Equipment_monitor("monitor", "设备监控", "设备监控", ModuleEnum.Equipment),
    //System_M_Sys_hotWords("M_Sys_hotWords", "热词管理", "热词管理", ModuleEnum.System),
    Meeting_M_Conference_Secretary("M_Conference_Secretary", "会议秘书", "会议秘书", ModuleEnum.Meeting),
    //Statist_meetstatist("meetstatist", "会议数据统计", "会议数据统计", ModuleEnum.Statist),
    //Statist_meetuserstatist("meetuserstatist", "会议人员数据统计", "会议人员数据统计", ModuleEnum.Statist),
    //Monitoring_monitoring("monitoring", "平板监控", "平板监控", ModuleEnum.Monitoring),
    //Monitoring_M_Borrowing_Coordinator("M_Borrowing_Coordinator", "借阅管理人员", "借阅管理人员", ModuleEnum.Monitoring),
    //Monitoring_M_Terminal("M_Terminal", "领用列表", "领用列表", ModuleEnum.Monitoring),
    //Monitoring_M_Binding("M_Binding", "绑定管理", "绑定管理", ModuleEnum.Monitoring),
    Meeting_M_DEPT_ADMIN("M_DEPT_ADMIN", "部门管理员", "部门管理员", ModuleEnum.Meeting),
    MeetingForMe_M_My_Meeting_Start("M_My_Meeting_Start", "待参加会议", "待参加会议", ModuleEnum.MeetingForMe),
    MeetingForMe_M_My_Meeting_End("M_My_Meeting_End", "历史会议", "历史会议", ModuleEnum.MeetingForMe),
    System_FONT_MANAGE("FONT_MANAGE", "字体管理", "字体管理", ModuleEnum.System),
    System_MDM_MANAGE("MDM_MANAGE", "MDM管理", "MDM管理", ModuleEnum.System),
    System_NODE_MANAGE("NODE_MANAGE", "终端管理", "终端管理", ModuleEnum.System),
    System_WORKFLOW_APPROVAL_MANAGE("WORKFLOW_APPROVAL_MANAGE", "流程审批模板管理", "流程审批模板管理", ModuleEnum.System),
    Infomation_INFOMATION_LIST("INFOMATION_LIST", "信息发布列表", "信息发布列表", ModuleEnum.Infomation),
    System_BASE_DEVICE_LIST("BASE_DEVICE_LIST", "基础设施管理", "基础设施管理", ModuleEnum.System),
    System_FLOOR_MANAGE("FLOOR_MANAGE", "楼层管理", "楼层管理", ModuleEnum.System),
    emcee_control_HOST("HOST", "主持控制", "主持控制", ModuleEnum.emcee_control),


    ;
    String permissionIdentify;
    String permissionName;
    String permissionRemark;
    ModuleEnum moduleEnum;

    PermissionEnum(String permissionIdentify, String permissionName, String permissionRemark, ModuleEnum moduleEnum) {
        this.permissionIdentify = permissionIdentify;
        this.permissionName = permissionName;
        this.permissionRemark = permissionRemark;
        this.moduleEnum = moduleEnum;
    }


    public String getPermissionIdentify() {
        return permissionIdentify;
    }

    public String getPermissionName() {
        return permissionName;
    }

    public String getPermissionRemark() {
        return permissionRemark;
    }

    public ModuleEnum getModuleEnum() {
        return moduleEnum;
    }
}
