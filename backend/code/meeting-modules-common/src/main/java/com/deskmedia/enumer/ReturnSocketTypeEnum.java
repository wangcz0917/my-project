package com.deskmedia.enumer;

/**
 * @author: zhangs
 * @date: 2019/5/6 11:48
 */
public enum ReturnSocketTypeEnum {
    /** 警示 */
    JS(1,"警示","nodeWarning"),
    SXGG(2,"刷新广告",""),
    XXTZ(3,"消息通知","nodeNotice"),
    QHLOGO(4,"切换logo",""),
    TZGG(5,"通知公告",""),
    ZMDTS(6,"走马灯提示",""),
    XXTZCH(7,"消息通知撤回","nodeNoticeWithdraw"),
    CARD_LOGIN(8,"刷卡登录","cardLogin"),
    FACE_LOGIN(9,"刷脸登录","faceLogin"),
    CARD_REGISTER_LOGIN(10,"个人绑定刷卡信息",""),
    FACE_REGISTER_LOGIN(11,"个人绑定人脸信息",""),
    QR_LOGIN_SUCCESS(12,"扫码登录成功","scanCodeSuccess"),
    QR_LOGIN_Fail(13,"扫码登录失败","scanCodeFail"),
    QR_LOGINING(14,"扫码登录中","scanCodeIng"),
    INSERT_MEETING(15,"新增会议","refreshData"),
    UPDATE_MEETING(16,"编辑会议","refreshData"),
    CANCEL_MEETING(17,"取消会议","refreshData"),
    FINISH_MEETING(18,"结束会议","refreshData"),
    DELETE_MEETING(118,"删除会议","refreshData"),
    URGE_MEETING(19,"催促会议","refreshData"),
    ADVANCED_MEETING(20,"提前会议","refreshData"),
    DELAY_MEETING(21,"延迟会议","refreshData"),
    FACE_ADMIN_LOGIN(22,"管理员人脸验证","lookFace"),
    CARD_ADMIN_LOGIN(23,"管理员刷卡验证",""),
    INFORM_SERVICE_EQUIPMENT(24,"通知会服设备","notiseHuiFu"),
    ANSWER_CONNECT(25,"会服接听电话","huifuPhone"),
    DISCONNECT(26,"会服挂断电话","canclPhone"),
    //文字,图片,音频,视频,整合到一起推送
    PUSH_MESSAGE(27,"推送消息通知","nodeNotice"),
    AUDIO(28,"声音消息通知",""),
    VIDEO(29,"视频消息通知",""),
    HJFW(30,"呼叫服务","callServer"),
    QUOTATIONS(31,"语录更换","quotations"),
    DEVICE(41,"设备操作",""),
    DEVICE_SHUTDOWN(42,"设备关机","nodeShutdown"),
    DEVICE_RESTART(43,"设备重启","nodeRestart"),
    DEVICE_STANDBY(44,"待机","nodeAwait"),
    DEVICE_WAKE(45,"唤醒","nodeStart"),
    DEVICE_DISCONNECT(46,"设备端断开连接","nodeDisconnect"),
    CONNECTION(47,"设备端连接","nodeConnect"),
    SXSB(48,"刷新设备","refresh"),
    DEVICESCREENSHOTS(51,"获取屏幕截admin/boardroom/update图操作","getScreenshot"),
    DEVICE_START_UP(52,"启动会管系统",""),
    WE_CHAT_QRCODE(61,"是否显示二维码","showQrCode"),
    TERMINAL_VALUE(62,"是否显示温度，湿度","showTemperature"),
    WEATHER(63,"是否显示天气","showWeather"),
    LOGIN_KIND(64,"登录方式","loginKind"),
    START_MEETING(65,"开始会议","meetingStart"),
    FLUSF_MEETING(71,"刷新会议","meetingReload"),//pad有，门牌没有，做区别刷新的任务
    REMIND_END(72,"通知会议即将结束","remindEnd")
    ;

    ReturnSocketTypeEnum(Integer code, String message, String dataMarking) {
        this.code = code;
        this.message = message;
        this.dataMarking=dataMarking;
    }

    private Integer code;
    private String message;
    private String dataMarking;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    /**
     *功能描述 根据code 获取 对应枚举
     * @author wbb
     * @date 2019/9/17
     * @param code
     * @return com.deskmedia.meeting.enums.result.ReturnSocketTypeEnum
     */
    public static ReturnSocketTypeEnum getEnumByCode(Integer code){
        for(ReturnSocketTypeEnum item:ReturnSocketTypeEnum.values()){
            if(code.equals(item.getCode())){
                return item;
            }
        }
        return  null;
    }

    public String getDataMarking() {
        return dataMarking;
    }

    public void setDataMarking(String dataMarking) {
        this.dataMarking = dataMarking;
    }
}
