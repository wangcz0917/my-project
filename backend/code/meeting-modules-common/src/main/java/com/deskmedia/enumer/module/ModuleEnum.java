package com.deskmedia.enumer.module;

/**
 * 系统模块枚举 枚举名即为模块编号
 *
 * @author chenjc
 * @date 2024-09-13 10:31
 */
public enum ModuleEnum{

    Meeting( "会议模块", "会议模块", 1, ModuleCatagroyEnum.system_manage),
    User( "人员模块", "人员模块", 1, ModuleCatagroyEnum.system_manage),
    Log( "日志模块", "日志模块", 1, ModuleCatagroyEnum.system_manage),
    System( "系统模块", "系统模块", 1, ModuleCatagroyEnum.system_manage),
    SystemError( "后台异常模块", "后台异常模块", 1, ModuleCatagroyEnum.system_manage),
    //Equipment( "设备控制", "设备控制", 1, ModuleCatagroyEnum.system_manage),
    TaskTopic( "任务议题管理", "任务议题管理", 1, ModuleCatagroyEnum.system_manage),
    Infomation( "信息发布模块", "信息发布模块", 1, ModuleCatagroyEnum.system_manage),
    //Statist( "统计模块", "统计模块", 1, ModuleCatagroyEnum.system_manage),
    //Monitoring( "平板模块", "平板模块", 1, ModuleCatagroyEnum.system_manage),
    MeetingForMe( "我的会议", "我的会议", 1, ModuleCatagroyEnum.system_manage),
    emcee_control( "主持人控制", "主持人控制", 1, ModuleCatagroyEnum.front_manage),
    Client( "客户端", "客户端", 1, ModuleCatagroyEnum.front_manage),
    Client_home( "客户端主页面", "客户端主页面", 1, ModuleCatagroyEnum.front_manage),
    Client_taskbar( "客户端任务栏", "客户端任务栏", 1, ModuleCatagroyEnum.front_manage),

    ;

    String moduleName;
    String remark;
    Integer status;

    ModuleCatagroyEnum category;

    ModuleEnum(String moduleName, String remark, Integer status, ModuleCatagroyEnum category) {
        this.moduleName = moduleName;
        this.remark = remark;
        this.status = status;
        this.category = category;
    }

    public String getModuleName() {
        return moduleName;
    }

    public String getRemark() {
        return remark;
    }

    public Integer getStatus() {
        return status;
    }

    public ModuleCatagroyEnum getCategory() {
        return category;
    }


}
