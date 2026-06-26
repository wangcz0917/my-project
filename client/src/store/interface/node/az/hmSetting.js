/**
 * 应用管控权限
 * 独占就是应用锁定
 * TODO 系统配置,只能更改配置，不能执行业务逻辑，业务逻辑请写到 hmControl 工具类中
 */

let _dmClient, _dmApi, _dmStore, _dmTool

var hmSettingUtil = {
    /** 默认基础设置（选择厂商时设置） */
    _setting: {},
    /** 鸿蒙基础设置（选择厂商时设置） */
    baseSetting_HARMONYOS: {
        /** 音量 */
        "setVolume": -1,
        /** Home键 */
        "setHomeButtonDisabled": true,
        /** 开启/禁用WLAN */
        "setWifiDisabled": true,
        /** 语言助手按键 */
        "setVoiceAssistantButtonDisabled": true,
        /** 启用快捷开关中使用悬浮导航（悬浮球 */
        "setFloatTaskDisabled": true,
        /** 应用常驻(保活) */
        "addPersistentApp": false,
        /** 关机键进入关机界面 */
        "setPowerDisabled": true,
        /** 独占 */
        "setTaskLock": false,
        /** USB调试模式、数据传输 */
        "setUSBDataDisabled": true,
        /** 网络定位 */
        "setNetworkLocationDisabled": true,
        /** 手机录音 */
        "setMicrophoneDisabled": true,
        /** 返回键 */
        "setBackButtonDisabled": true,
        /** 顶部状态栏 */
        "setStatusBarDisabled": true,
        /** 任务键 */
        "setTaskButtonDisabled": true,
        /** 音量键 */
        "setVolumeAdjustDisabled": true,
        /** 闹钟 */
        "setAlarmDisabled": true,
        /** 蓝牙 */
        "setDiscoverableDisabled": true,
        /** GPS */
        "setGPSDisabled": true,
        /** 顶部控制中心 */
        "setStatusBarExpandPanelDisabled": true,
        /** 导航栏 */
        "setNavigationBarDisabled": true,
        /** 开启/关闭护眼模式 */
        "turnOnEyeComfort": false,
        /** 应用发送通知 */
        "setSendNotificationDisabled": true,
        /** 拨打电话 */
        "setVoiceOutgoingDisabled": true,
        /** 是否有安全要求设置 */
        "isOpen": false,
        /** 电源键休眠 */
        "setSleepByPowerButtonDisabled": true,
        /** 截屏 */
        "setScreenCaptureDisabled": true,
        /** 安全模式 */
        "setSafeModeDisabled": true,
        /** 禁用/启用 NFC */
        "setNFCDisabled": true,
        /** 文件分享 */
        "setFileShareDisabled": true,
        /** 飞行模式 */
        "setAirplaneModeDisabled": true,
        /** 多窗口功能 */
        "setMultiWindowDisabled": true,
        /** 只支持无锁屏密码时，禁用/启用滑动锁屏 */
        "setKeyguardDisabled": true,
        /** 唤醒、熄屏，MDM列表中客户端不调用方法，用于完善基础数据 */
        "screenManager": true
    },
    /** 荣耀基础设置-和鸿蒙设置相同（选择厂商时设置） */
    baseSetting_HONOR: {
        /** 音量 */
        "setVolume": -1,
        /** Home键 */
        "setHomeButtonDisabled": true,
        /** 开启/禁用WLAN */
        "setWifiDisabled": true,
        /** 语言助手按键 */
        "setVoiceAssistantButtonDisabled": true,
        /** 启用快捷开关中使用悬浮导航（悬浮球 */
        "setFloatTaskDisabled": true,
        /** 应用常驻(保活) */
        "addPersistentApp": false,
        /** 关机键进入关机界面 */
        "setPowerDisabled": true,
        /** 独占 */
        "setTaskLock": false,
        /** USB调试模式、数据传输 */
        "setUSBDataDisabled": true,
        /** 网络定位 */
        "setNetworkLocationDisabled": true,
        /** 手机录音 */
        "setMicrophoneDisabled": true,
        /** 返回键 */
        "setBackButtonDisabled": true,
        /** 顶部状态栏 */
        "setStatusBarDisabled": true,
        /** 任务键 */
        "setTaskButtonDisabled": true,
        /** 音量键 */
        "setVolumeAdjustDisabled": true,
        /** 闹钟 */
        "setAlarmDisabled": true,
        /** 蓝牙 */
        "setDiscoverableDisabled": true,
        /** GPS */
        "setGPSDisabled": true,
        /** 顶部控制中心 */
        "setStatusBarExpandPanelDisabled": true,
        /** 导航栏 */
        "setNavigationBarDisabled": true,
        /** 开启/关闭护眼模式 */
        "turnOnEyeComfort": false,
        /** 应用发送通知 */
        "setSendNotificationDisabled": true,
        /** 拨打电话 */
        "setVoiceOutgoingDisabled": true,
        /** 有安全要求的会议设置 */
        "isOpen": false,
        /** 电源键休眠 */
        "setSleepByPowerButtonDisabled": true,
        /** 截屏 */
        "setScreenCaptureDisabled": true,
        /** 安全模式 */
        "setSafeModeDisabled": true,
        /** 禁用/启用 NFC */
        "setNFCDisabled": true,
        /** 文件分享 */
        "setFileShareDisabled": true,
        /** 飞行模式 */
        "setAirplaneModeDisabled": true,
        /** 多窗口功能 */
        "setMultiWindowDisabled": true,
        /** 只支持无锁屏密码时，禁用/启用滑动锁屏 */
        "setKeyguardDisabled": true,
        /** 唤醒、熄屏，MDM列表中客户端不调用方法，用于完善基础数据 */
        "screenManager": true
    },
    baseSetting_LENOVO: {
        /** 音量 */
        "setVolume": -1,
        /** 开启/禁用WLAN */
        "setWifiDisabled": true,
        /** 禁用/启用 USB 调试模式 */
        "setUSBDataDisabled": true,
        /** 顶部状态栏 */
        "setStatusBarDisabled": true,
        /** 音量键 */
        "setVolumeAdjustDisabled": true,
        /** 应用发送通知 */
        "setSendNotificationDisabled": true,
        /** 拨打电话 */
        "setVoiceOutgoingDisabled": true,
        /** 有安全要求的会议设置 */
        "isOpen": false,
        /** 截屏 */
        "setScreenCaptureDisabled": true,
        /** 安全模式 */
        "setSafeModeDisabled": true,
        /** 飞行模式 */
        "setAirplaneModeDisabled": true,
        /** 多窗口功能 */
        "setMultiWindowDisabled": true,
        /** 只支持无锁屏密码时，禁用/启用滑动锁屏 */
        "setKeyguardDisabled": true,
        /** 开启/关闭霸屏 */
        "fullScreenForever": false,
        /** 禁用/启用电源按键 */
        "enablePowerKey": true,
        /** 设置闹钟音量 0 - 15 */
        "setAlarmVolumeValue": -1,
        /** 唤醒、熄屏，MDM列表中客户端不调用方法，用于完善基础数据 */
        "screenManager": true
    },
    /** 会议继承设置 */
    _meetingConfig: {},
    /** 主持人发起的控制 */
    _adminConfig: {},
    // 定时关闭提示定时器
    closeAppTiem: null,
    setSetting: function (value) {
        if (value) {
            if (typeof value != "object") {
                value = JSON.parse(value)
            }
        } else {
            value = {}
        }
        /** wifi功能不能禁止 */
        value.setWifiDisabled = true;
        /** GPS要搜索WiFi，也不能禁止 */
        value.setGPSDisabled = true;
        /** 设置应用黑名单(与客户端约定的应用可以使用) */
        value.addDisallowedRunningApp = true;
        /** 禁用音量键，音量设为0 */
        if (!value.setVolumeAdjustDisabled) {
            value.setVolume = 0
        } else {
            value.setVolume = -1
        }
        this._setting = value;
    },
    setMeetingConfig: function (value, sType) {
        if (value) {
            if (typeof value != "object") {
                value = JSON.parse(value)
            }
        } else {
            value = {}
        }
        /** wifi功能不能禁止 */
        value.setWifiDisabled = true;
        /** GPS要搜索WiFi，也不能禁止 */
        value.setGPSDisabled = true;
        /** 设置应用黑名单(与客户端约定的服务功能不禁用) */
        value.addDisallowedRunningApp = true;
        /** 禁用音量键，音量设为0 */
        if (!value.setVolumeAdjustDisabled) {
            value.setVolume = 0
        } else {
            if (sType == 1) {
                value.setVolume = 30
            } else {
                value.setVolume = -1
            }
        }
        this._meetingConfig = value;
    },
    /** 初始化主持人设置 */
    initAdminConfig: function () {
        this._adminConfig = {};
    },
    /** 主持人的设置，机动设置，_meetingConfig同步修改 (PS:不要把多余字段放入，所有放入的字段都会生效) */
    setAdminConfig: function (singleValue) {
        if (singleValue) {
            if (typeof singleValue != "object") {
                singleValue = JSON.parse(singleValue)
            }
        } else {
            singleValue = {}
        }
        /** 如果存在音量键控制 */
        if (singleValue.hasOwnProperty('setVolumeAdjustDisabled')) {
            /** 禁用音量键，音量设为0 */
            if (!singleValue.setVolumeAdjustDisabled) {
                singleValue.setVolume = 0
            } else {
                singleValue.setVolume = 30
            }
        }
        /** 拷贝部分对象属性给另一个对象，设置主持人设置 */
        this._adminConfig = $.extend(true, this._adminConfig, singleValue);
        /** 拷贝部分对象属性给另一个对象，设置会议设置 */
        this._meetingConfig = $.extend(true, this._meetingConfig, singleValue);
    },
    /** 将主持人控制的设置赋值 */
    putAdminConfig: function (be) {
        if (be) {
            if (typeof be != "object") {
                be = JSON.parse(be)
            }
        } else {
            be = {}
        }
        /** 拷贝部分对象属性给另一个对象 */
        be = $.extend(true, be, this._adminConfig);
        return be;
    },
    /** 密级会议初始化全局setting ObJ */
    getEncryptMeetingInit: function () {
        var obj = JSON.parse(JSON.stringify(this._setting));
        /** 拷贝部分对象属性给另一个对象 */
        obj = $.extend(true, obj, this._meetingConfig);
        /** 打开独占(应用锁定) */
        obj.setTaskLock = true;
        /** 打开应用常驻(保活) */
        obj.addPersistentApp = true;
        /** 打开霸屏（防止退出app） */
        obj.fullScreenForever = true;
        /**
         * 批量禁止属性：HOME键、任务键、多窗口、返回键、截屏
         * 导航栏、关机键进入关机界面、悬浮球、电源键休眠、USB
         * 顶部状态栏、顶部控制中心、语言助手按键、设置应用黑名单(与客户端约定的服务功能禁用)、电源键
         */
        var falseControl = ["setHomeButtonDisabled", "setTaskButtonDisabled", "setMultiWindowDisabled", "setBackButtonDisabled", "setScreenCaptureDisabled",
            "setNavigationBarDisabled", "setPowerDisabled", "setFloatTaskDisabled", "setSleepByPowerButtonDisabled", "setUSBDataDisabled",
            "setStatusBarDisabled", "setStatusBarExpandPanelDisabled", "setVoiceAssistantButtonDisabled", "addDisallowedRunningApp", "enablePowerKey"];
        for (var i = 0; i < falseControl.length; i++) {
            obj[falseControl[i]] = false;
        }
        /**
         * 申请取消掌控按钮是否显示
         * this.taskLableApplyIsShow(obj.setTaskLock)
         */
        return obj;
    },
    /** 普通会议初始化全局setting ObJ */
    getNormalMeetingInit: function () {
        var obj = JSON.parse(JSON.stringify(this._setting));
        /** 拷贝部分对象属性给另一个对象 */
        obj = $.extend(true, obj, this._meetingConfig);
        /**
         * 申请取消掌控按钮是否显示
         * this.taskLableApplyIsShow(obj.setTaskLock)
         */
        return obj;
    },
    /** 全局setting恢复初始化 */
    settingInit: function () {
        var obj = JSON.parse(JSON.stringify(this._setting));
        /** 拷贝部分对象属性给另一个对象 */
        obj = $.extend(true, obj, this._meetingConfig);
        /** 所有功能不禁止 */
        for (var key in obj) {
            obj[key] = true;
        }
        /** 关闭护眼 */
        obj.turnOnEyeComfort = false;
        /** 关闭独占 */
        obj.setTaskLock = false;
        /** 关闭应用常驻(保活) */
        obj.addPersistentApp = false;
        /** 关闭霸屏（退出app） */
        obj.fullScreenForever = false;
        /** 音量不控制 */
        obj.setVolume = -1;
        /** 闹钟音量不控制 */
        obj.setAlarmVolumeValue = -1;
        /**
         * 申请取消掌控按钮是否显示
         * this.taskLableApplyIsShow(obj.setTaskLock)
         */
        return obj;
    },
    /** 设置独占方法 1:取消管控；2：应用管控 */
    taskUnLock: function (type) {
        var obj = {}
        /** 根据会议密级获取原始数据 */
        if (valiMeetingEncryptLevel()) {
            obj = this.getEncryptMeetingInit();
        } else {
            obj = this.getNormalMeetingInit();
        }
        /** 需要解除的限制 */
        var newObj = {};
        if (type == 1) {
            /** 关闭独占功能 */
            newObj.setTaskLock = false
            /** 关闭应用常驻(保活) */
            newObj.addPersistentApp = false
            /** home键开启 */
            newObj.setHomeButtonDisabled = true
            /** 任务键开启 */
            newObj.setTaskButtonDisabled = true
            /** 返回键开启 */
            newObj.setBackButtonDisabled = true
            /** 导航栏开启 */
            newObj.setNavigationBarDisabled = true
            /** 关闭霸屏 */
            newObj.fullScreenForever = false;
        } else if (type == 2) {
            /** 关闭独占功能 */
            newObj.setTaskLock = true
            /** 关闭应用常驻(保活) */
            newObj.addPersistentApp = true
            /** home键开启 */
            newObj.setHomeButtonDisabled = false
            /** 任务键开启 */
            newObj.setTaskButtonDisabled = false
            /** 返回键开启 */
            newObj.setBackButtonDisabled = false
            /** 导航栏开启 */
            newObj.setNavigationBarDisabled = false
            /** 开启霸屏 */
            newObj.fullScreenForever = true;
        }
        /** 拷贝部分对象属性给另一个对象 */
        obj = $.extend(true, obj, newObj);
        /** 设置主持人同意的参数 */
        hmSettingUtil.setAdminConfig(newObj);
        /**
         * 申请取消掌控按钮是否显示
         * this.taskLableApplyIsShow(obj.setTaskLock)
         */
        return obj;
    },
    /** 申请取消掌控按钮是否显示 */
    taskLableApplyIsShow: function (isShow) {
        /** 是否可以使用功能 */
        moduleContrastTableUtil.isUsed("MDM", $(".adminTaskUnLock"));
    }
}
/** 会议室配置 */
var hmRoomSettingUtil = {
    // Wifi白名单
    hemWhiteOrBlackList: [],
    // 电子围栏列表
    hemAddBluetoothDevicesToTrustList: [],
    // 电子围栏版本
    bluetoothDeviceType: "",
    /** 实际设置的鸿蒙设置 */
    hmRoomSetting: {},
    /** 客户端apk中，蓝牙检测的列表是否清除 */
    apkBluetoothListIsClear: true,
    // 蓝牙检测定时器
    bluetoothInitlinked: null,
    /** 清空会议室设置的WiFi与蓝牙等功能 */
    clearRoomSetting: function () {
        /** 清除WIFI白名单 */
        this.closeWifiList();
        /** 蓝牙停止扫描 */
        this.closeBluetoothScan();
    },
    /** 清除WIFI白名单 */
    closeWifiList: function () {
        if (dm.isInClient) {
            /** 清除WIFI白名单 */
            _dmClient.set.hemRemoveSsidFromTrustList();
        }
    },
    /** 蓝牙停止扫描 */
    closeBluetoothScan: function () {
        if (dm.isInClient) {
            console.log("蓝牙停止扫描")
            /** 蓝牙停止扫描 */
            hmControl.bluetoothStatus = false;
            /** 关闭蓝牙客户端会清除蓝牙列表 */
            this.apkBluetoothListIsClear = true;
            /** 关闭蓝牙补丁 */
            this.closeBluetoothPatch();
            _dmClient.set.bluetoothStopScan();
        }
    },
    /** 蓝牙暂停扫描-与重新开始相对 */
    pauseBluetoothScan: function () {
        if (dm.isInClient) {
            console.log("蓝牙暂停扫描")
            /** 蓝牙停止扫描 */
            hmControl.bluetoothStatus = false;
            /** 关闭蓝牙补丁 */
            this.closeBluetoothPatch();
            _dmClient.set.bluetoothPauseScan();
        }
    },
    /** 重新开始蓝牙扫描-与暂停相对 */
    continueBluetoothScan: function () {
        if (dm.isInClient) {
            /** 蓝牙再次扫描 */
            _dmClient.set.bluetoothContinueScan();
            /** 初始化设置蓝牙后要打的补丁 */
            this.initBluetoothPatch()
        }
    },
    /** 设置会议室鸿蒙设置 hemAddSsidToTrustList:Wifi白名单；hemAddBluetoothDevicesToTrustList:蓝牙监测名单  isCloseRoomSetting：是否重置相关配置*/  
    loadRoomSetting: function (isCloseRoomSetting) {
        /** 能否进入会议的判断 */
        var validateInto = true;
        /** 重新设置前需要先停止 */
        this.clearRoomSetting();

        /** 离线时不监控，会议室设置不生效 */
        if (dm.isOnline) {
            // closeBox();
            // 电子围栏配置
            this.hmRoomSetting = {};
            hmRoomSettingUtil.hemWhiteOrBlackList = [];
            hmRoomSettingUtil.hemAddBluetoothDevicesToTrustList = [];
            // 重置wifi白名单和电子围栏
            if (isCloseRoomSetting) {
                dm.isOpenWifiWhitelist = false;
                this.hmRoomSetting.hemAddSsidToTrustList = [];
                this.hmRoomSetting.hemAddBluetoothDevicesToTrustList = [];
                this.setHmList(this.hmRoomSetting);
                return;
            }
            _dmApi.config.rooms.map((item) => {
                if (_dmStore.meeting.nowmeeting.roomNos.indexOf(item.roomNo) != -1) {
                    if (item.config && item.config.WIFI_WHITE_LIST) {
                        item.config.WIFI_WHITE_LIST.map((item) => {
                            hmRoomSettingUtil.hemWhiteOrBlackList.push(item);
                        })
                    }
                    if (item.config && item.config.ELECTRONIC_FENCE_LIST) {
                        item.config.ELECTRONIC_FENCE_LIST.map((item) => {
                            hmRoomSettingUtil.hemAddBluetoothDevicesToTrustList.push(item);
                        })
                    }

                    if (item.config && item.config.ELECTRONIC_FENCE_VERSION) {
                        hmRoomSettingUtil.bluetoothDeviceType = item.config.ELECTRONIC_FENCE_VERSION;
                    }
                }
            })

            /** 是否涉密 */
            // var isEncrypt = valiMeetingEncryptLevel();
            /** 设置的鸿蒙会议室属性 */
            if (hmRoomSettingUtil.hemWhiteOrBlackList.length > 0 || hmRoomSettingUtil.hemAddBluetoothDevicesToTrustList.length > 0) {
                /** Wifi白名单 */
                var whitelist = hmRoomSettingUtil.hemWhiteOrBlackList;
                /** 蓝牙检测名单 */
                var bluelist = hmRoomSettingUtil.hemAddBluetoothDevicesToTrustList;
                // if (_dmApi.config.system.MEETING_LEVEL_CONFIG && _dmApi.config.system.MEETING_LEVEL_CONFIG.levelConfigOptinosList.length > 0) {
                //     _dmApi.config.system.MEETING_LEVEL_CONFIG.levelConfigOptinosList.map((item)=>{
                //         // 会议等级配置中是否开启高等级配置，开启后设置Wifi白名单
                //         if (item.optionValue == _dmStore.meeting.nowmeeting.encryptLevel && item.secret) {
                //         }
                //     })
                // }
                if (whitelist && whitelist.length > 0) {
                    this.hmRoomSetting.hemAddSsidToTrustList = whitelist;
                    dm.isOpenWifiWhitelist = true;
                    _dmTool.tip.show("已开启WIFI白名单");
                }
                // 1：非密， 2：一般， 3：普通商密， 4：重要商密， 5：核心商密      // 商密以上设置Wifi白名单
                // if (_dmStore.meeting.nowmeeting.encryptLevel >= _dmApi.config.enums.encryptLevelEnum.Important) {
                //     this.hmRoomSetting.hemAddSsidToTrustList = whitelist;
                // }
                if (_dmStore.meeting.nowmeeting.config.ENABLE_ELECTRONIC_FENCE == 1) {
                    this.hmRoomSetting.hemAddBluetoothDevicesToTrustList = bluelist;
                    this.hmRoomSetting.bluetoothDeviceType = this.bluetoothRoomType(hmRoomSettingUtil.bluetoothDeviceType, hmRoomSettingUtil.hemAddBluetoothDevicesToTrustList)
                }
                console.log("鸿蒙会议室设置涉密会议：", this.hmRoomSetting);
                /** 设置鸿蒙列表 */
                this.setHmList(this.hmRoomSetting);
            } else {

            }
        }
        return validateInto;
    },
    roomWifiListUnSetAlert: function () {
        /** 安卓客户端震动 */
        if (dm.isInClient && isAndroid()) {
            /** 震动提醒 */
            vibratorWarning("", 5000)
        }
        openHwBox(i18next.t("会议室未设置WIFI白名单，5秒后结束会议"), 5)
        /** 小于10秒websocket重连机制不一定可以检测到，必须要久一点，因为确认断线之后会删除本地文件 */
        timeMachine.machineSetTimeout("wifiUnSet", function () {
            /** 退出apk */
            hmControl.outApp();
        }, 5000);
        /** 提高弹框重要级别 */
        var port = 1
        openBox(i18next.t("提示"), i18next.t("请设置会议室WIFI白名单！"), "<li class='wifiNotLoad' id=\"closeBoxLi2\">" + i18next.t("退出应用") + "</li>", port, false);
        $("#closeBoxLi2").unbind().bind(eventObj, function () {
            /** 退出apk */
            hmControl.outApp();
            closeBox(port);
        });
    },
    /** 设置鸿蒙列表 */
    setHmList: function (list) {
        /** 当前处于请设置会议室WIFI白名单状态，且未进入会议 */
        // if ($(".wifiNotLoad").length > 0 && (!uiPageUrl || uiPageUrl.length == 0)) {
        //     /** 必须要刷新,不然无法进入会议 */
        //     systemLogic.reload();
        //     return;
        // }
        if (dm.isInClient) {
            /** 客户端会设置蓝牙列表 */
            this.apkBluetoothListIsClear = false;
            /** 会议室设置名单 */
            _dmClient.set.hemWhiteOrBlackList(list);
            /** 初始化设置蓝牙后要打的补丁 */
            this.initBluetoothPatch();
        }
    },
    /** 初始化设置蓝牙后要打的补丁 */
    initBluetoothPatch: function () {
        var that = this
        hmRoomSettingUtil.bluetoothInitlinked = null;             // 蓝牙检测定时器

        /** 10秒后还未检测到有蓝牙，则手动从有蓝牙到无蓝牙，使其震动 */
        hmRoomSettingUtil.bluetoothInitlinked = setTimeout(() => {
            if (!hmControl.bluetoothStatus && that.bluetoothMacValidate()) {
                hmControl.bluetoothStatus = true;
                dmAppGet.bluetoothSignChanged(false);
            }
        }, 10000);
    },
    /** 关闭蓝牙补丁 */
    closeBluetoothPatch: function () {
        if (hmRoomSettingUtil.bluetoothInitlinked) {
            clearTimeout(hmRoomSettingUtil.bluetoothInitlinked);
        }
    },
    /** 获取设置的会议室WiFi列表 */
    getWifiSettingList: function () {
        /** 鸿蒙会议室设置 */
        var wblist = dmInfo.meetingInfo.boardroomConfig.hemWhiteOrBlackList;
        /** 设置的鸿蒙会议室属性 */
        if (wblist) {
            /** Wifi白名单必须要有 */
            var whitelist = wblist.value.hemAddSsidToTrustList;
            if (whitelist && whitelist.length > 0) {
                return { "hemAddSsidToTrustList": whitelist };
            }
        }
    },
    /** 设置平板桌面壁纸 */
    loadRoomBackgroundSetting: function (wallpaperUrl) {
        if (dm.isOnline) {
            /** 获取鸿蒙配置 */
            if (wallpaperUrl && dm.isInClient) {
                setTimeout(function () {
                    /** 现转为客户端直接下载再设置 */
                    var localpath = wallpaperUrl
                    _dmClient.set.setSysWallpaper(localpath);
                }, 100)
            }
        }
    },
    /** 设置平板锁屏壁纸 */
    loadRoomLockBackgroundSetting: function (screensaverUrl) {
        if (dm.isOnline) {
            /** 获取鸿蒙配置 */
            if (screensaverUrl && dm.isInClient) {
                setTimeout(function () {
                    /** 现转为客户端直接下载再设置 */
                    var localpath = screensaverUrl
                    _dmClient.set.setLockWallpaper(localpath);
                }, 100)
            }
        }
    },

    // 设置壁纸、屏保、定时开关机配置
    setPadControl(_wsData, __data) {
        var that = this;
        __data.forEach(item => {
            if (item) {
                switch (item.configNo) {
                    // 鸿蒙定时开机
                    case "DEVICE_HARMONY_PAD_TIMING_POWERON":
                        that.loadRoomScheduledPowerSetting(_dmApi.config.tenantSystem.DEVICE_HARMONY_PAD_TIMING_POWERON, 1, 'hm')
                        break;

                    // 荣耀定时开机
                    case "DEVICE_HONOR_PAD_TIMING_POWERON":
                        that.loadRoomScheduledPowerSetting(_dmApi.config.tenantSystem.DEVICE_HONOR_PAD_TIMING_POWERON, 1, 'ry')
                        break;

                    // 联想定时开机
                    case "DEVICE_LENOVO_PAD_TIMING_POWERON":
                        that.loadRoomScheduledPowerSetting(_dmApi.config.tenantSystem.DEVICE_LENOVO_PAD_TIMING_POWERON, 1, 'lx')
                        break;

                    // 联想定时关机
                    case "DEVICE_LENOVO_PAD_TIMING_POWEROFF":
                        that.loadRoomScheduledPowerSetting(_dmApi.config.tenantSystem.DEVICE_LENOVO_PAD_TIMING_POWEROFF, 2, 'lx')
                        break;

                    default:
                        break;
                }
            }
        });
        // 设置壁纸、屏保、定时开关机配置
        if (!_wsData) {
            // 后台不是立即应用
            that.loadRoomBackgroundSetting(_dmApi.config.tenantSystem.DEVICE_PAD_WALLPAPER_IMAGE)
            that.loadRoomLockBackgroundSetting(_dmApi.config.tenantSystem.DEVICE_PAD_SCREENSAVERS_IMAGE)
            return
        }

        // 后台立即应用
        console.log(_wsData.data.type, _wsData.data.tenantSystem, "_wsData.data.type");
        // 0:定时关机 1:定时开机 2：壁纸  3：屏保
        switch (_wsData.data.type) {
            case 0:
                that.loadRoomScheduledPowerSetting(_dmApi.config.tenantSystem.DEVICE_LENOVO_PAD_TIMING_POWEROFF, 2, 'lx')
                break;

            case 1:
                switch (_wsData.data.tenantSystem) {
                    case "hm":
                        that.loadRoomScheduledPowerSetting(_dmApi.config.tenantSystem.DEVICE_HARMONY_PAD_TIMING_POWERON, 1, 'hm')
                        break;

                    case "ry":
                        that.loadRoomScheduledPowerSetting(_dmApi.config.tenantSystem.DEVICE_HONOR_PAD_TIMING_POWERON, 1, 'ry')
                        break;

                    case "lx":
                        that.loadRoomScheduledPowerSetting(_dmApi.config.tenantSystem.DEVICE_LENOVO_PAD_TIMING_POWERON, 1, 'lx')
                        break;
                    default:
                        break;
                }
                break;

            case 2:
                that.loadRoomBackgroundSetting(_dmApi.config.tenantSystem.DEVICE_PAD_WALLPAPER_IMAGE)
                break;

            case 3:
                that.loadRoomLockBackgroundSetting(_dmApi.config.tenantSystem.DEVICE_PAD_SCREENSAVERS_IMAGE)
                break;

            default:
                break;
        }
    },
    /** 设置定时开关机任务 type:1开机，2关机  systemtype:系统类型 */
    loadRoomScheduledPowerSetting: function (data, type, systemtype) {
        /** 在线客户端 */
        if (dm.isOnline && dm.isInClient) {
            /** 命令数据存在 */
            if (data) {
                var offSwitch = data.SetScheduledPowerOff ? data.SetScheduledPowerOff : false;
                var closeTime = data.closeTime;
                var openDate = data.openDate;
                var openTime = data.openTime;
                /** 定时开机任务 */
                console.log("定时任务：开机/关机：" + offSwitch);
                console.log("openTime：" + openTime + "；closeTime：" + closeTime);
                console.log(openDate + ' ' + openTime);
                /** 设置定时开机 */
                if (type == 1) {
                    /** 定时开机开关 */
                    if (offSwitch) {
                        /** 设置定时开机 */
                        if (openTime) {
                            if (systemtype == 'hm' || systemtype == 'ry') {
                                _dmClient.set.hemSetScheduledPowerOn(new Date(openDate + ' ' + openTime).getTime());
                            } else if (systemtype == 'lx') {
                                _dmClient.set.hemLenovoSetBootShutDownTime(openTime, type, true);
                            }
                        } else {
                            // tagBoxOpen("开机时间未设置！");
                        }
                    } else {
                        /** 清除定时开机 */
                        if (systemtype == 'hm' || systemtype == 'ry') {
                            _dmClient.set.hemCancelScheduledPowerOn();
                        } else {
                            _dmClient.set.hemLenovoSetBootShutDownTime("", type, false);
                        }
                    }
                }
                /** 设置定时关机 */
                if (type == 2) {
                    /** 定时开关机开关 */
                    if (!offSwitch) {
                        /** 设置定时关机 */
                        if (closeTime) {
                            if (systemtype == 'lx') {
                                _dmClient.set.hemLenovoSetBootShutDownTime(closeTime, type, true);
                            }
                        } else {
                            // tagBoxOpen("关机时间未设置！");
                        }
                    } else {
                        if (systemtype == 'lx') {
                            _dmClient.set.hemLenovoSetBootShutDownTime("", type, false);
                        }
                    }
                }
            }
        }
    },
    /** 验证WiFi */
    wifiNameAndMacValidate: function (name, mac) {
        var back = false;
        if (valiMeetingEncryptLevel()) {
            var wblist = dmInfo.meetingInfo.boardroomConfig.hemWhiteOrBlackList;
            if (wblist) {
                /** Wifi白名单 */
                var whitelist = wblist.value.hemAddSsidToTrustList;
                if (whitelist && whitelist.length > 0) {
                    for (var i = 0; i < whitelist.length; i++) {
                        var wifisetting = whitelist[i]
                        /** wifi名称相同 */
                        if (name && wifisetting.wifiName && wifisetting.wifiName == name) {
                            /** 是否需要验证mac */
                            if (mac && wifisetting.wifiMac) {
                                /** 需要验证mac的前提下，mac存在 */
                                if (wifisetting.wifiMac.split(",").indexOf(mac) > -1) {
                                    back = true;
                                }
                            } else {
                                back = true;
                            }
                        }
                    }
                }
            }
        }
        return back
    },
    /** 验证蓝牙（蓝牙设置是否为空） */
    bluetoothMacValidate: function (mac) {
        var back = false;
        var wblist = hmRoomSettingUtil.hemAddBluetoothDevicesToTrustList;
        var that = this
        // 开启了电子围栏功能，但是在会议室未设置电子围栏地址
        if (_dmStore.meeting.nowmeeting.config?.ENABLE_ELECTRONIC_FENCE == 1) {
            if (!wblist || wblist.length == 0) {
                var dialogBoxClose = _dmApi.config.system.BLUETOOTH_DIALOG == 1 ? true : false

                if (hmSettingUtil.closeAppTiem) {
                    clearInterval(hmSettingUtil.closeAppTiem)
                }
                if (dialogBoxClose) {
                    var time = 10;
                    //震动提醒
                    dmAppSet.vibratorWarning("", 9000)
                    _dmTool.alertBox.show({
                        id: "fence",
                        type: "warning",
                        txt: "<span>" + i18next.t("监测到电子围栏已开启，但未设置电子围栏地址") + time + i18next.t("秒后将强制结束会议") + "</span>"
                    });

                    hmSettingUtil.closeAppTiem = setInterval(() => {
                        time--
                        if (time <= 0) {
                            time = 0;
                        }
                        _dmTool.alertBox.show({
                            id: "fence",
                            type: "warning",
                            txt: "<span>" + i18next.t("监测到电子围栏已开启，但未设置电子围栏地址") + time + i18next.t("秒后将强制结束会议") + "</span>"
                        });
                    }, 1000);
                }

                if (hmRoomSettingUtil.bluetoothInitlinked) {
                    clearTimeout(hmRoomSettingUtil.bluetoothInitlinked);
                }

                //存在非法的电子围栏
                hmRoomSettingUtil.bluetoothInitlinked = setTimeout(() => {
                    //结束会议(对客户端来说)
                    hmControl.stopMeeting(i18next.t("退出apk"));
                    //退出应用
                    dmAppSet.closeApp()
                }, 9000)
                return
            }
        }

        /** 是否开启了蓝牙监测功能,且客户端还在检测蓝牙功能未关闭 */
        if (_dmStore.meeting.nowmeeting.config?.ENABLE_ELECTRONIC_FENCE == 1 && !that.apkBluetoothListIsClear) {
            if (wblist) {
                /** 蓝牙检测名单 */
                var bluelist = wblist;
                if (bluelist && bluelist.length > 0) {
                    /** 默认返回true */
                    back = true;
                    /** 如果需要返回mac对应的名称 */
                    if (mac) {
                        for (var i = 0; i < bluelist.length; i++) {
                            if (bluelist[i].bluetoothMac == mac) {
                                back = bluelist[i].bluetoothName;
                                break;
                            }
                        }
                    }
                }
            }
        }
        return back
    },
    /** 会议室电子围栏版本类型 */
    bluetoothRoomType: function (type, list) {
        var wblist = list;
        if (wblist.length > 0) {
            var version = type;
            /** 根据版本号判断有哪些功能 */
            if (version) {
                var vs = version.split(".")
                if (vs[0] < 2) {
                    return 0
                } else if (vs[0] < 3) {
                    return 1;
                } else {
                    return 0;
                }
            } else {
                return 0
            }
        } else {
            return 0
        }
    },
    /** 计算电子围栏电量 */
    calcbluetoothBattery: function (type, current) {
        /** 理论电量范围 */
        var maxb = 0
        var minb = 0
        if (type == 1) {
            maxb = 4200
            minb = 3400
        } else {
            /** 不计算的类型 */
            return 0;
        }
        if (current && current > 0) {
            if (current > maxb) {
                return 100;
            } else if (current < minb) {
                return 0;
            } else {
                var now = parseInt(current) - 3400
                return parseInt((now * 100) / (maxb - minb))
            }
        } else {
            return 0;
        }
    }
}
/** 综合控制方法 */
var hmControl = {
    /** 加载平板运行系统（鸿蒙、荣耀、联想等） */
    runSystemName: null,
    /** 获取离线数据时，需要删除的离线会议 */
    meetingIdList: [],
    /** 蓝牙检测状态 */
    bluetoothStatus: false,
    /** 蓝牙笔检测状态 */
    bluetoothPenStatus: false,
    /** 初始化设备厂商 */
    initDeviceManufacturer: function (factory) {
        factory = factory.toUpperCase();
        var that = this;
        /** 华为对应鸿蒙系统 */
        if (factory == "HUAWEI") factory = "HARMONYOS";
        /** （HARMONYOS，HONOR,LENOVO） */
        if (dmEnum.runningSystemVersion[factory]) {
            console.log("平板运行系统：" + dmEnum.runningSystemVersionName[factory])
            that.runSystemName = factory
            /** 根据厂商选择基础设置 */
            hmSettingUtil._setting = hmSettingUtil["baseSetting_" + that.runSystemName]
        } else {
            console.log("该厂商未在检测列表中")
        }
    },
    /** 是否是鸿蒙系统 */
    isHARMONYOS: function () {
        return dmEnum.runningSystemVersionName[this.runSystemName] == '鸿蒙';
    },
    /** 是否是荣耀系统 */
    isHONOR: function () {
        return dmEnum.runningSystemVersionName[this.runSystemName] == '荣耀';
    },
    /** 是否是联想系统 */
    isLENOVO: function () {
        return dmEnum.runningSystemVersionName[this.runSystemName] == '联想';
    },
    /** 询问对应系统的功能是否可以使用 */
    boardroomSystemAllow: function () {
        var that = this;
        var roomSet = dmInfo.meetingInfo.boardroom
        var runSystemSwitch = false;
        /** 运行系统是否可以使用(判断当前系统值是否是数据库所设) */
        if (roomSet.runningPadVersions && roomSet.runningPadVersions.length > 0 && roomSet.runningPadVersions.indexOf(dmEnum.runningSystemVersion[that.runSystemName]) > -1) {
            runSystemSwitch = true
        }
        return runSystemSwitch
    },
    /** 查询会议室中设置的系统对应的所有MDM功能 */
    boardroomMDMAllow: function () {
        var that = this;
        var roomSet = dmInfo.meetingInfo.boardroom
        var backobj = {};
        /** 运行系统是否设置 */
        if (roomSet.runningPadVersions && roomSet.runningPadVersions.length > 0) {
            /** 总共所包含的系统 */
            Object.getOwnPropertyNames(dmEnum.runningSystemVersion).forEach(function (key) {
                if (roomSet.runningPadVersions.indexOf(dmEnum.runningSystemVersion[key]) > -1) {
                    backobj = Object.assign(backobj, hmSettingUtil["baseSetting_" + key])
                }
            })
            return backobj;
        }
        return {};
    },
    /** 查询MDM功能是哪个系统的 */
    findMDMAllow: function (mdm) {
        var that = this;
        var roomSet = dmInfo.meetingInfo.boardroom
        var backStr = "";
        /** 运行系统是否设置 */
        if (roomSet.runningPadVersions && roomSet.runningPadVersions.length > 0) {
            /** 总共所包含的系统 */
            Object.getOwnPropertyNames(dmEnum.runningSystemVersion).forEach(function (key) {
                if (roomSet.runningPadVersions.indexOf(dmEnum.runningSystemVersion[key]) > -1) {
                    if (hmSettingUtil["baseSetting_" + key].hasOwnProperty(mdm)) {
                        backStr += ("【" + dmEnum.runningSystemVersionName[key] + "】");
                    }
                }
            })
            return backStr;
        }
        return "";
    },
    /** 解除所有限制 */
    allFree: function () {
        try {
            console.log("清空hm设置")
            /** 清空系统设置 */
            hemSettingFlag(JSON.stringify(hmSettingUtil.settingInit()));
            /** 清空会议室设置的WiFi与蓝牙等功能 */
            hmRoomSettingUtil.clearRoomSetting();
        } catch (e) {
            console.log("解除所有限制catch")
        }
    },
    /** 退出apk */
    outApp: function () {
        try {
            /** 结束会议(对客户端来说) */
            this.stopMeeting(i18next.t("退出apk"));
        } catch (e) {
            console.log("结束会议catch")
        }
        try {
            // 重置会议MDM管控方案
            _dmClient.set.hemSettingReset();
            /** 退出应用 */
            if (isIOS()) {
                exitApp()
            }
            if (isAndroid()) {
                closeApp()
            }
        } catch (e) {
            console.log("退出应用catch")
        }
    },
    /** 结束会议(鸿蒙客户端方法),处理结束会议、断网、退出apk */
    stopMeeting: function (meetingStatus, unFree) {
        try {
            console.log("执行结束会议命令：" + meetingStatus)
            /** 解除所有限制判断 */
            if (!unFree) {
                /** 解除所有限制 */
                this.allFree();
            }
            var isdelete = false;
            /** 是否涉密 */
            var shemi = valiMeetingEncryptLevel(dmInfo.meetingInfo.encryptLevel)
            /** 是否结束会议删除 */
            var enddelete = dmInfo.meetingInfo.isMeetingDatumDelete == 1
            /** 结束会议两种情况都要删除文件 */
            if (meetingStatus == i18next.t("结束会议")) {
                if (enddelete || shemi) {
                    isdelete = true;
                }
            }
            /** 断网或者退出apk只有涉密会议删除文件 */
            if (meetingStatus == i18next.t("断网") || meetingStatus == i18next.t("退出apk")) {
                if (shemi) {
                    isdelete = true;
                }
            }
            /** 涉密会议判断,普通会议设置了删除设置的也删除 */
            if (isdelete && dmInfo.meetingInfo.id != 0) {
                /** 需要放入当前会议Id，确保在线模式时删除文件 */
                var meetingIdList = []
                meetingIdList.push(dmInfo.meetingInfo.id)
                /** 涉密会议删除资料(重要！！！需要反复测试！！！) */
                deleteDatumFiles(meetingIdList)
            }
        } catch (e) {
            console.log("结束会议命令catch")
        }
    },
    /** 取消独占方法 */
    taskLockFree: function () {
        try {
            /** 取消独占 */
            hemSettingFlag(JSON.stringify(hmSettingUtil.taskUnLock(1)));
        } catch (e) {
            console.log("取消管控catch")
        }
    },
    /** 设置独占方法 */
    taskAPKFree: function (isCan) {
        try {
            if (isCan) {
                /** 允许 */
                hemSettingFlag(JSON.stringify(hmSettingUtil.taskUnLock(1)));
            } else {
                /** 禁止 */
                hemSettingFlag(JSON.stringify(hmSettingUtil.taskUnLock(2)));
            }
        } catch (e) {
            console.log("应用置于后台方catch")
        }
    },
    /** 设置主持人命令 */
    adminCode: function (singleValue, excuteFn) {
        try {
            hmSettingUtil.setAdminConfig(singleValue)
            excuteFn();
            /** 通知客户端更新数据到后台 */
            getDeviceInfo();
        } catch (e) {
            console.log("设置主持人命令catch")
        }
    },
    /** 获取当前鸿蒙设置，PS：使用此方法前，请确认该系统是否有该MDM属性 */
    getHmSetting: function () {
        var obj = {}
        /** 根据会议密级获取原始数据 */
        if (valiMeetingEncryptLevel()) {
            obj = hmSettingUtil.getEncryptMeetingInit();
        } else {
            obj = hmSettingUtil.getNormalMeetingInit();
        }
        return obj;
    }
}
/** 密级控制的方法 */
var encrypControl = {
    /** 判断条件，会议文件是否需要可以离线 */
    meetingIsDeleteFile: function (status, encryptLevel, isMeetingDatumDelete) {
        /** 不在进行中的涉密会议（进行中的涉密会议离线也要删除），与已结束的需要删除的普通会议，进入时删除离线文件 */
        if ((valiMeetingEncryptLevel(encryptLevel) && (status != dmEnum.meetingStatus.progress || dm.isOnline)) || (isMeetingDatumDelete == 1 && status == dmEnum.meetingStatus.ended)) {
            return false;
        }
        return true;
    },
    /**
     * 删除不允许保留的文件（多用于删除历史文件）
     * @param meetinglist 会议信息，必传：id,encryptLevel,status,isMeetingDatumDelete
     */
    meetingListFileDelete: function (meetinglist, isContentInfo) {
        if (meetinglist && meetinglist.length > 0) {
            /** 获取离线数据时，记录需要删除的离线会议 */
            hmControl.meetingIdList = []
            /** 循环，确保所有符合条件的会议文件都要删除 */
            $.each(meetinglist, function (index, offlineDataInfo) {
                var ofm = isContentInfo ? offlineDataInfo : offlineDataInfo.meetingInfo
                if (ofm) {
                    /** 不能文件离线的会议删除文件 */
                    if (!encrypControl.meetingIsDeleteFile(ofm.status, ofm.encryptLevel, ofm.isMeetingDatumDelete)) {
                        hmControl.meetingIdList.push(ofm.id);
                    }
                }
            });
            console.log("删除meetingIdList:", hmControl.meetingIdList)
            /** 每次进入都要清除一次（处理未正常清除的会议） */
            if (dm.isInClient && hmControl.meetingIdList.length > 0) {
                /** 涉密会议删除资料(重要！！！需要反复测试！！！) */
                deleteDatumFiles(hmControl.meetingIdList)
            }
        }
    }
}
/** 功能对照 */
var moduleContrastTableUtil = {
    /** 功能对照表 */
    table: {},
    /** 功能对照表初始化 */
    init: function () {
        var that = this
        var hem = dmEnum.runningSystemVersion.HARMONYOS;
        var hon = dmEnum.runningSystemVersion.HONOR;
        var len = dmEnum.runningSystemVersion.LENOVO;
        /** 模块对照 */
        that.table = {
            /** MDM管控 */
            MDM: [hem, hon, len],
            /** 设置平板时间 */
            setSysTime: [hem, hon, len],
            /** 设置平板定时开机时间 */
            setTime: [hem, hon, len],
            /** wifi白名单 */
            wifiList: [hem, hon, len],
            /** 重启 */
            rebootDevice: [hem, hon, len],
            /** 关机 */
            shutdown: [hem, hon, len],
            /** 熄屏唤醒 */
            screenManager: [hem, hon, len]
        }
    },
    /** 查询主持人是否可以使用MDM指定功能 */
    adminMDMIsUsed: function (query, data) {
        var that = this
        var obj = hmControl.boardroomMDMAllow();
        if (!obj.hasOwnProperty(data.record)) {
            console.log(data.record + "：无权使用")
            if (query) {
                query.css("display", "none");
            }
        } else {
            console.log(data.record + "：可以使用")
            if (query) {
                query.css("display", "block");
            }
        }
    },
    /** 查询功能是否可以使用 */
    isUsed: function (funcName, query, data) {
        var that = this
        console.log("查询模块：" + funcName + "；查询字段：", data)
        /** 会议室设置的运行系统是否包含本机 */
        var runSystemSwitch = hmControl.boardroomSystemAllow();
        /** 功能是否打开,是否在功能列表中 */
        if (runSystemSwitch && that.table[funcName] && isORDERSYS()) {
            if (funcName == "MDM" && data) {
                var obj = hmSettingUtil["baseSetting_" + hmControl.runSystemName]
                if (!obj || !obj.hasOwnProperty(data.record)) {
                    console.log(funcName + "：无权使用")
                    if (query) {
                        query.css("display", "none");
                    }
                    return false;
                }
            }
            /** 判断当前系统值是否可以使用该功能 */
            if (that.table[funcName].indexOf(dmEnum.runningSystemVersion[hmControl.runSystemName]) > -1) {
                console.log(funcName + "：可以使用")
                if (query) {
                    query.css("display", "block");
                }
                return true;
            }
        }
        console.log(funcName + "：无权使用")
        if (query) {
            query.css("display", "none");
        }
        return false;
    }
}
/** 是否鸿蒙 */
function isHarmonyOS() { return hmControl.isHARMONYOS() }
/** 是否荣耀 */
function isHonor() { return hmControl.isHONOR() }
/** 是否联想 */
function isLenovo() { return hmControl.isLENOVO() }
/** 是否指定三系统 */
function isORDERSYS() { return (hmControl.isHARMONYOS() || hmControl.isHONOR() || hmControl.isLENOVO()) }

/**
 * 平板管控 
 */
window.dmPadControl = {
    hmRoomSettingUtil: hmRoomSettingUtil,
    hmControl: hmControl
}
$(function () {
    dm.pageInit().then((objectArg) => {
        _dmClient = objectArg.dmClient;
        _dmApi = objectArg.dmApi;
        _dmStore = objectArg.dmStore;
        _dmTool = objectArg.dmTool;
    });
})