package com.deskmedia.enumer.mdmcontrol;

/**
 * mdm控制项枚举
 * @author chenjc
 * @date 2024/4/30 16:25
 */
public enum MdmControlItemEnum {

    //setWifiDisabled("WIFI功能", "设置允许使用WLAN功能", MdmControlItemValueTypeEnum.bool, true, true, 1),
    //setNFCDisabled("NFC功能", "设置允许使用NFC功能", MdmControlItemValueTypeEnum.bool, true, false,2),
    //setTaskLock("开启应用独占", "打开时，禁止开启其他应用，关闭则允许", MdmControlItemValueTypeEnum.bool, false, false,4),
    turnOnEyeComfort("开启护眼模式", "设置打开/关闭护眼模式（统一实现打开和关闭护眼模式）", MdmControlItemValueTypeEnum.bool, true, false,3),
    setDiscoverableDisabled("允许使用蓝牙功能", "设置允许使用平板被蓝牙搜索功能发现", MdmControlItemValueTypeEnum.bool, true, false,5),
    //setNetworkLocationDisabled("网络定位", "设置允许使用网络定位功能", MdmControlItemValueTypeEnum.bool, true, true, 6),
    setAirplaneModeDisabled("允许使用飞行模式", "设置允许使用飞行模式", MdmControlItemValueTypeEnum.bool, true, false, 7),
    setScreenCaptureDisabled("允许使用截屏功能", "设置允许使用截屏功能", MdmControlItemValueTypeEnum.bool, true, false, 8),
    setNavigationBarDisabled("允许使用导航栏功能", "设置允许使用导航栏（禁止后，可防止使用人员调用导航栏）", MdmControlItemValueTypeEnum.bool, true, false, 9),
    setTaskButtonDisabled("允许使用任务键", "设置允许使用使用任务键", MdmControlItemValueTypeEnum.bool, true, false, 10),
    setHomeButtonDisabled("允许使用home键", "设置允许使用使用Home键", MdmControlItemValueTypeEnum.bool, true, false, 11),
    setBackButtonDisabled("允许使用back键", "设置允许使用使用返回键", MdmControlItemValueTypeEnum.bool, true, false, 12),
    setMicrophoneDisabled("允许使用手机麦克风", "设置允许使用使用录音功能", MdmControlItemValueTypeEnum.bool, true, false, 13),
    setSendNotificationDisabled("允许应用发送通知", "设置允许使用应用发送通知功能", MdmControlItemValueTypeEnum.bool, true, false, 14),
    setPowerDisabled("允许长按关机键进入关机界面", "设置允许通过电源键进入关机界面", MdmControlItemValueTypeEnum.bool, true, false, 15),
    setAlarmDisabled("允许使用闹钟功能", "设置允许使用闹钟功能", MdmControlItemValueTypeEnum.bool, true, false, 16),
    setMultiWindowDisabled("允许使用多窗口功能", "设置允许使用系统多窗口功能", MdmControlItemValueTypeEnum.bool, true, false, 16),
    setSafeModeDisabled("允许使用安全模式", "设置允许使用安全模式", MdmControlItemValueTypeEnum.bool, true, true, 17),
    setFloatTaskDisabled("允许使用悬浮球功能", "设置允许使用快捷开关中悬浮导航（悬浮球）功能", MdmControlItemValueTypeEnum.bool, true, false, 18),
    setFileShareDisabled("允许使用文件分享功能", "设置允许使用文件分享功能", MdmControlItemValueTypeEnum.bool, true, false, 19),
    setSleepByPowerButtonDisabled("允许使用电源键休眠功能", "设置允许亮屏状态下按电源键休眠", MdmControlItemValueTypeEnum.bool, true, false, 20),
    setGPSDisabled("允许使用GPS功能", "设置允许使用GPS功能", MdmControlItemValueTypeEnum.bool, true, false, 21),
    setVoiceOutgoingDisabled("允许使用拨打电话功能", "设置允许使用拨打电话功能", MdmControlItemValueTypeEnum.bool, true, false, 22),
    setUSBDataDisabled("允许使用USB数据功能", "设置允许使用USB数据功能（禁止后，可防止平板被恶意破解）", MdmControlItemValueTypeEnum.bool, true, false, 23),
    setStatusBarDisabled("允许使用状态栏", "设置允许使用顶部下拉状态栏（禁止后，可防止在后台运行应用程序收到信息时弹出通知栏）", MdmControlItemValueTypeEnum.bool, true, false, 24),
    setStatusBarExpandPanelDisabled("允许使用顶部控制中心", "设置允许使用顶部控制中心（禁止后，可防止使用人员调用下拉控制中心）", MdmControlItemValueTypeEnum.bool, true, false, 25),
    addPersistentApp("开启应用常驻", "设置开启/关闭无纸化APP常运行（打开时，无法结束应用）", MdmControlItemValueTypeEnum.bool, false, false, 26),
    setVolumeAdjustDisabled("允许使用音量键", "设置允许使用音量键调整音量", MdmControlItemValueTypeEnum.bool, true, false, 27),
    setKeyguardDisabled("允许使用滑动解锁功能", "设置允许通过滑动方式进入系统（仅在无锁屏密码时可以使用）", MdmControlItemValueTypeEnum.bool, true, false, 28),
    setVolume("设置媒体音量", "设置媒体音量(范围：0 - 100)，默认值：-1（不设置音量） ", MdmControlItemValueTypeEnum.number, -1, false, 29),
    fullScreenForever("开启霸屏功能", "设置应用霸屏（联想专用）", MdmControlItemValueTypeEnum.bool, false, false, 30),
    enablePowerKey("允许使用电源按键功能", "设置允许使用电源按键，包括电源短按，长按（联想专用）", MdmControlItemValueTypeEnum.bool, true, false, 31),
    setAlarmVolumeValue("设置闹钟音量", "设置闹钟音量(范围：0 - 100)，默认值：-1（不设置音量） ", MdmControlItemValueTypeEnum.number, -1, false, 32),

    ;

    private final String name;
    private final String describe;
    private final MdmControlItemValueTypeEnum valueType;
    private final Object defaultValue;
    private final Integer sort;
    private final Boolean isDisable;

    public String getName() {
        return name;
    }

    public String getDescribe() {
        return describe;
    }

    public MdmControlItemValueTypeEnum getValueType() {
        return valueType;
    }

    public Object getDefaultValue() {
        return defaultValue;
    }

    public Integer getSort() {
        return sort;
    }

    public Boolean getIsDisable() {
        return isDisable;
    }

    MdmControlItemEnum(String name, String describe, MdmControlItemValueTypeEnum valueType, Object defaultValue, Boolean isDisable, Integer sort) {
        this.name = name;
        this.describe = describe;
        this.valueType = valueType;
        this.defaultValue = defaultValue;
        this.isDisable = isDisable;
        this.sort = sort;
    }


}
