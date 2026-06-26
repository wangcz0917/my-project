var dmDataQueue = require("./queueup.js").default;

// 引入安卓方法库
// document.write('<script type="text/javascript" src="static/js/cordova/android_cordova.js"></script>');
// document.write('<script type="text/javascript" src="static/js/cordova/android_cordova_plugins.js"></script>');

var _dmTool, _dmClient, _dmApi;

// 调用方式，统一化处理
var goClientFun = function (...param) {
    var funObj = param[0];
    var newParam = param.slice(1);

    if (window.DeskmediaPlugin && window.DeskmediaPlugin[funObj]) {
        window.DeskmediaPlugin[funObj](...newParam);
    }
    else {
        console.log(funObj + " 方法未定义！");
    }
}

// 初始化
var appPad = {
    // 初始化
    initialize: function () {
        this.bindEvents();
    },
    // 绑定事件 监听系统应用准备状态
    bindEvents: function () {
        // console.log("检测是否在系统应用中", new Date().getTime());
        document.addEventListener('deviceready', this.onDeviceReady, false);
    },
    // 应用准备完成后
    onDeviceReady: function () {
        console.log("检测到应用系统准备完毕", new Date().getTime());

        // 重置应用所处环境
        dm.isInClient = true;

        // 获取服务器访问地址
        dmAppSet.getServerHost(function (_serverHost) {
            // 加载网页
            _dmClient.get.initWeb({ serverIp: _serverHost });
        });

    },
    // Update DOM on a Received Event
    receivedEvent: function (id) {
    }
};

var dmPad = {

    // 记录最后一次旋转后的方向
    orientationValue: 1,

    /** 客户端调用 */
    get: {
        // Wifi（白名单）不正确警报 web端关闭应用
        outApp: function () {
            //退出应用
            dmAppSet.closeApp()
        },
        // 打开web端loading弹窗，解密长时间
        loadAppDiv: function () {
            console.log("待验证 loadAppDiv");
        },
        // 关闭web端loading弹窗，解密长时间
        closeLoadDiv: function () {
            console.log("待验证 closeLoadDiv");
        },
        // wifi链接状态
        wifiIsConnect: function (_status) {
            console.log("wifiIsConnect", _status);
            _dmClient.get.onlineStatus(_status);
        },

        // 通知给pad客户端ws地址之后，客户端调web方法，通知开启语音识别
        setOpenVoice: function (_status) {
            _dmClient.get.setOpenVoice(_status);
        }
    },

    /** 调用客户端 */
    set: {
        // 获取配置的服务host 地址
        getServerHost: function (callback) {
            goClientFun("getServerHost", callback);
        },
        // 获取本机的IP和Mac,mac不准确
        getIPAndMac: function (callback) {
            goClientFun("getIPAndMac", function (ip_mac) {
                console.log("getIPAndMac", ip_mac)
            });
        },
        /** 主动询问网络状态 */
        checkNetWork: function (callback) {
            goClientFun("wifiIsConnect", callback);
        },
        // 启用旋转 平板被禁用旋转时，无效
        enableRotation: function () {
            goClientFun("enableRotation");
        },
        // 禁用旋转
        disableRotation: function () {
            goClientFun("disableRotation");
        },
        // 旋转至默认横屏，指定模式
        doDefaultRotation: function () {
            dmPad.set.doRotation(1);
        },
        // 旋转到指定角度 1~4
        // 1 横屏
        // 2 竖屏
        // 3 横屏反向
        // 4 竖屏反向
        doRotation: function (type) {
            if (type != undefined) {
                // 记录最后一次旋转角度
                dmPad.orientationValue = type;
            }
            goClientFun("doRotation", dmPad.orientationValue);
        },
        // 重加载
        reloadPage: function () {
            goClientFun("reloadPage");
        },
        // 屏幕管理-熄屏
        screenManagerClose: function () {
            goClientFun("screenManagerClose");
        },
        // 屏幕管理-唤醒
        screenManagerOpen: function () {
            goClientFun("screenManagerOpen");
        },
        // 获取当前屏幕状态（是否亮屏）
        screenManagerState: function () {
            goClientFun("screenManagerState", function (_result) {
                console.log("screenManagerState", _result)
            });
        },
        // 打开操作系统设置
        intentToSet: function () {
            goClientFun("intentToSet");
        },
        // 获取程序版本号
        getAppVersionName: function () {
            goClientFun("getAppVersionName", function (_result) {
                console.log("getAppVersionName", _result)
            });
        },
        // 获取无线网络IP
        getWifiIp: function () {
            goClientFun("getWifiIp", function (_ip) {
                console.log("wifi ip", _ip)
            });
        },
        // 显示应用加载gif视图
        doLoading: function () {
            goClientFun("doLoading");
        },

        // 退出app,返回桌面
        exitApp: function () {
            goClientFun("exitApp");
        },
        // 显示最开始的应用配置界面
        parameterConfigure: function () {
            goClientFun("parameterConfigure");
        },
        // 使用默认浏览器访问某个地址
        openUrlByBrowser: function (url) {
            goClientFun("openUrlByBrowser", url);
        },

        /** 通知客户端当前的主题 */
        setTheme: function (_themeConfig) {
            goClientFun("setTheme", _themeConfig);
        },

        // 通知客户端语音识别ws地址,并开启语音识别
        startSpeechRecognition: function (_voiceUrl) {
            goClientFun("startSpeechRecognition", _voiceUrl);
        },
    }
}

// 数据存取
const dataSave = {
    get: {},
    set: {
        // 保存授权信息
        setAuthCode: function (_authCode, callback) {
            goClientFun("saveAuthCode", _authCode, callback);
        },

        // 获取授权信息
        getAuthCode: function (callback) {
            goClientFun("getAuthCode", callback);
        },

        // 清除授权信息
        clearAuthCode: function () {
            goClientFun("clearAuthCode");
        },

        // 获取离线数据 回调、键
        getData: function (value, callback) {
            goClientFun("getSpValue", value, callback);
        },

        // 保存离线数据 键、值
        setData: function (key, value, callback) {
            goClientFun("setSpValue", key, value, callback);
        },
        // 清除离线数据
        clearOfflineData: function () {
            goClientFun("clearOfflineData");
        },
    }
}

// 文件相关
const file = {
    get: {
        /**
         * 下载错误回调
         * @param {*} progress  错误信息
         */
        downloadFileMessage: function (info) {
            console.log("待验证 !!!");
            console.log("下载错误回调:" + JSON.stringify(info));
        },

        /**
         * 通知离线文件下载总进度
         * @param {*} _obj 进度集合
         */
        offlineDownloadTotalProcess: function (_obj) {

            var progress = {
                // 文件ID
                id: _obj.id,
                // 单文件进度
                downloaded: _obj.downloaded,
                // 单文件状态
                status: _obj.status
            };
            _dmClient.get.progressbar(progress);
        },
        /**
         * 通知解压文件进度 
         * @param {*} fid 
         * @param {解压文件进度} process 
         */
        unZipFileProgress: function (fid, process) {
            return
            // 已包含offlineDownloadTotalProcess中

            // var progress = {
            //     // 文件ID
            //     id: fid,
            //     // 单文件进度
            //     downloaded: process,
            //     // 单文件状态，解压进度
            //     status: 7
            // };
            // _dmClient.get.progressbar(progress);
        },
        /**
         * 下载zip包文件进度通知
         * @param {文件进度} downloadProgress 
         */
        downloadZipFileProgress: function (downloadProgress) {
            console.log("待验证 !!!");
            console.log("下载zip包进度通知", downloadProgress)
        },
        /**
         * 下载zip包文件失败通知
         * @param {失败原因} info 
         */
        downloadZipFileError: function (info) {
            console.log("待验证 !!!");
            console.log("下载zip包失败原因", info)
        },
    },
    set: {
        // 下载文件
        downloadOfflineFile: function (string) {
            goClientFun("downloadOfflineFile", string, dmAppGet.offlineDownloadTotalProcess);
        },

        // 提前下载单个文件
        priorityDownloadOfflineFile: function (fileId) {
            goClientFun("priorityDownloadOfflineFile", fileId, dmAppGet.priorityDownloadOfflineFile);
        },

        // 删除指定路径文件
        deleteDirectory: function (path) {
            goClientFun("clearFileByPath", path);
        },

        // 获取离线文件存放路径
        getOfflinePath: function (callback) {
            goClientFun("getOfflinePath", callback);
        },

        // 获取单个文件下载进度
        getFileDownloadProgress: function (id, callback) {
            goClientFun("getFileDownloadProgress", id, callback);
        },
        // 暂停下载离线文件
        pauseDownloadOfflineFile: function () {
            goClientFun("pauseDownloadOfflineFile");
        },
        // 继续下载离线文件
        continueDownloadOfflineFile: function () {
            goClientFun("continueDownloadOfflineFile");
        },
        // 停止下载离线文件
        stopDownLoadOfflineFile: function () {
            goClientFun("stopDownLoadOfflineFile");
        },

        // // 下载文件 地址、存储路径
        // downloadFile: function (url, dir) {
        //     console.log("待验证 !!!");
        //     goClientFun("downloadFile", url, dir);
        // },

        // 清除所有离线数据和文件
        clearAllOfflineDataAndFile: function () {
            goClientFun("clearAllOfflineDataAndFile");
        },
        // 清除离线文件
        clearOfflineFile: function () {
            goClientFun("clearOfflineFile");
        },
        // 离线文件夹是否存在 /会议id/../
        folderIsExit: function (path) {
            goClientFun("folderIsExit", path, function (boo) {
                console.log("fold", boo)
            })
        },

        // // 改变文件下载进度
        // changeFileDownloadProgress: function (fileid, progress) {
        //     console.log("待验证 !!!");
        //     goClientFun("changeFileDownloadProgress", fileid, progress);
        // },

        // // 更新页文件
        // updatePageFile: function (fileid, pageids) {
        //     console.log("待验证 !!!");
        //     goClientFun("updatePageFile", fileid, pageids);
        // },

        // 获取文件夹下级编号 /会议id/../
        getFilesUnderFolder: function (path, successFunc) {
            goClientFun("getFilesUnderFolder", path, successFunc);
        },
        // 保存日志
        addLogMessage: function (message) {
            goClientFun("addLogMessage", message);
        },

        // 获取总文件下载进度
        getDownloadTotalProcess: function (callback) {
            goClientFun("getDownloadTotalProcess", callback);
        },
        //设置文件总下载进度
        setDownloadTotalProgress: function (progress) {
            goClientFun("setDownloadTotalProgress", progress);
        },
        /**
         * 使用第三方应用打开源文件
         * @param {*} fid 
         */
        openFile: function (fid) {
            goClientFun("openFileByThirdParty", fid);
        }
    }
}

// 文件加解密
const fileEncrypt = {
    get: {
        /**
         * 文件解密状态更新，文件id、解密状态
         * @param {*} _obj {id:xx,status: 0:开始解密 1:解密完成 }
         */
        updateDecryptStatus: function (_data) {
            var _obj = [];
            try {
                _obj = JSON.parse(_data)
            } catch (e) {
                _obj = _data
            };
            var _fileStatus = {
                // 文件ID
                id: _obj.id,
                // 单文件状态
                status: _obj.status
            };
            _dmClient.get.updateDecryptStatus(_fileStatus);
        }
    },
    set: {
        /**
         * 激活全局解密开始状态
         * @param {boolean} _status 枚举：0清除 1全局解密 2打开前解密
         */
        setDecryptStatus: function (_status) {
            goClientFun("setDecryptStatus", _status);
            console.log("激活全局解密开始状态：", _status)
        },
        /**
         * 编解码参数设置
         * @param {*} _config 
         */
        setDecryptConfig: function (_config) {
            goClientFun('setDecryptConfig', _config);
            console.log("编解码参数设置：", _config)
        },

        /**
         * 通知文件解密
         * @param {Array} fids
         */
        getFileDecrypt: function (fids) {
            goClientFun('getFileDecrypt', fids);
            console.log("通知文件解密：", fids)
        },

        /**
         * 关闭网页查看文件时，删除对应的解密文件 只在会议未激活全局解密状态下会调用
         * @param {*} _path /meetingid/topicid/fileid
         */
        deleteDecryptFile: function (_path) {
            goClientFun('deleteDecryptFile', _path);
            console.log("删除对应的解密文件：", _path)
        }
    }
}

// 视频操作
const video = {
    // 当前视频是否为第一次加载
    firstPlay: false,
    get: {
        // 准备完成
        onVideoPlayerPrepared: function () {
            // console.log("视频准备完成——————");
            video.firstPlay = true;
        },
        // 视频播放完成
        onVideoPlayerComplete: function () {
            // console.log("视频播放完成——————");
        },
        /*安卓视频开始 回调*/
        onVideoPlayerStart: function (time) {
            if (video.firstPlay) {
                video.firstPlay = false;
                console.log("teateatawt1", time)
                _dmClient.get.readyVideoPlay();
            }
            // console.log("视频开始回调成功——————" + time);
            _dmClient.get.playVideo(time / 1000);
        },
        /*安卓视频暂停 回调*/
        onVideoPlayerPause: function (time) {
            // console.log("视频暂停回调成功——————" + time);
            _dmClient.get.pauseVideo(time / 1000);
        },

        /*加载开始*/
        onVideoPlayerLoadingStart: function (time) {
            // console.log("加载开始 视频暂停回调成功——————" + time);
        },

        /*加载结束*/
        onVideoPlayerLoadingEnd: function (time) {
            // console.log("加载结束 视频开始回调成功——————" + time);
        },

        /**
         * 安卓拖动视频播放器 回调
         * @param {*} time 进度ms
         * @param {*} isPlay 是否播放
         */
        onVideoPlayerDrag: function (time, isPlay) {
            // console.log("视频回调成功" + time + "," + isPlay);
            _dmClient.get.dragVideo(time / 1000, isPlay);
        },
        /*安卓关闭客户端视频播放器 视频播放关闭通知 回调*/
        onVideoPlayerClose: function () {
            // console.log("视频关闭回调成功——————");
            _dmClient.get.closeVideo();
        },
    },
    set: {
        // 打开视频
        playVideo: function (url, title, isShare) {
            // console.log("播放视频 title" + title + ",url:" + url + ",isShare:" + isShare);
            goClientFun("playVideo", url, title, isShare);
        },

        // 关闭视频
        stopPlayVideo: function () {
            goClientFun("stopPlayVideo");
        },

        // 暂停视频
        videoPause: function () {
            // console.log("video videoPause")
            goClientFun("videoPause");
        },

        // 播放视频
        videoContinue: function () {
            // console.log("video videoContinue")
            goClientFun("videoContinue");
        },

        // 取视频播放状态
        getVideoPlayStatus: function (_callback) {
            goClientFun("isVideoPlaying", function (_isPlay) {
                // console.log("video isVideoPlaying", _isPlay)
                if (_callback) {
                    var _isPlay = (_isPlay == "true") ? true : false;
                    _callback(_isPlay);
                }
            });
        },

        // 调整视频ms
        changeVideoProgress: function (progress) {
            console.log("video changeProgress", progress)
            goClientFun("changeVideoProgress", parseInt(progress * 1000));
        },

        // 获取视频进度ms
        getVideoProgress: function (_callback) {
            goClientFun("getVideoProgress", function (_progress) {
                if (_callback) {
                    _callback(_progress / 1000);
                }
            });
        },

        // 视频工具隐藏 是否隐藏
        videoHideControl: function (isHide) {
            goClientFun("videoHideControl", isHide);
        },
    }
}

// 同屏、大屏、远程信息
const share = {
    get: {
        // 停止外部信息查看通知
        onLiveClose: function () {
            _dmClient.get.signalClosed();
        },

        // ========nginx-rtmp  start==========
        /**
         * 同屏推流状态变化
         * @param {*} state 推流状态
         */
        onPushStateChanged: function (state) {
            _dmClient.get.onPushStateChanged(state);
        },

        /**
         * 同屏播放状态变化 播流状态通知
         * @param {*} state 播流状态
         */
        onPlayerStateChanged: function (state) {
            _dmClient.get.onPlayerStateChanged(state);
        },

        // 同屏播放关闭 播流窗口关闭通知
        onPlayerWindowClosed: function () {
            _dmClient.get.onPlayerWindowClosed();
        },

        // 点击推流弹框的允许按钮后的回调
        rtmpPublishReady: function (e) {
            dmDataQueue.set("publishReady");
        }
        // ========nginx-rtmp  end==========
    },
    set: {

        // ========nginx-rtmp  start==========
        // 开始推流
        startRtmpPublish: function (url) {
            goClientFun("startRtmpPublish", url);
        },

        // 关闭推流
        stopRtmpPublish: function () {
            goClientFun("stopRtmpPublish");
        },

        // 开始播放
        startRtmpPlay: function (url, name) {
            goClientFun("startRtmpPlay", url, name);
        },

        // 关闭播放
        stopRtmpPlay: function () {
            goClientFun("stopRtmpPlay");
        },

        // 检查推流状态
        checkRtmpPublishState: function (successCallback, failureCallback) {
            goClientFun("checkRtmpPublishState", successCallback, failureCallback);
        },

        // 检查播流状态
        checkRtmpPlayerState: function (successCallback, failureCallback) {
            goClientFun("checkRtmpPlayerState", successCallback, failureCallback);
        },
        // ========nginx-rtmp  end==========

        // 播放流媒体
        signalOpen: function (_url) {
            // goClientFun("startLive", _url);
            goClientFun("startRtmpPlay", _url, "远程信号");
        },

        // 停止流媒体
        signalClose: function () {
            goClientFun("stopRtmpPlay");
        },

        // 等待系统权限的确认
        checkPublishReady: function () {
            return dmDataQueue.get("publishReady");
        },
    }
}

// 身份验证
const userCheck = {
    get: {
        /**
         * 扫码返回结果
         * @param {*} result 
         */
        onScanQrCodeResult: function (result) {
            console.log("扫码结果:", result)
        }
    },
    set: {
        // 保存登录信息
        saveLoginInfo: function (value) {
            goClientFun("saveLoginInfo", value);
        },
        // 获取登录信息
        getLoginInfo: function (callback) {
            goClientFun("getLoginInfo", callback);
        },
        // 清除登录信息
        clearLoginInfo: function () {
            goClientFun("clearLoginInfo");
        },
        // 跳转到扫码界面进行扫码，调用摄像头
        scanQrCode: function () {
            goClientFun("scanQrCode");
        }
    }
}

// MDM管控
const mdmControl = {
    get: {
        /**
         * 当设备信号发生强弱变化时通知
         * @param {netlevel(2G/3G/4G/4.5G/5G)} netlevel 
         * @param {wifilevel(0/1/2/3)} wifilevel 
         */
        onPhoneStateChanged: function (netlevel, wifilevel) {
            // console.log("WIFI强度变化：", netlevel, wifilevel)
        },
        /**
         * 网络是否连接 ssid:wifi名称；用于自动切换时报错重连
         * @param {网络是否断开}
         * @param {ssid} ssid 
         * @param {mac地址} macAddress 
         */
        connectivityChange: function (boolean, ssid, macAddress) {
            _dmClient.get.connectivityChange(boolean, ssid, macAddress);
        },
        /**
         * 通知屏幕状态改变
         * @param {是否锁屏} isopen 屏幕状态
         */
        screenStateChange: function (isopen) {
            console.log("屏幕状态发生变化：", (isopen == true || isopen == "true") ? "亮屏" : "锁屏")
        },
        /**
         * 当电量变化通知
         * @param {电量} currentBattery 
         * @param {是否正在充电} isCharging 
         */
        onBatteryLevelChange: function (currentBattery, isCharging) {
            _dmClient.get.onBatteryLevelChange(currentBattery, isCharging);
        },
        /**
         * 电子围栏信号变化 蓝牙信号发生变化时客户端回调方法(判断条件由客户端做限制，所以收到蓝牙检测不到时，就是离开了蓝牙监测范围) 
         * @param {信号状态} boolean 
         */
        bluetoothSignChanged: function (boolean) {
            _dmClient.get.bluetoothSignChanged(boolean);
        },

        /**
         * 蓝牙笔连接状态通知
         * @param {蓝牙笔连接状态} boolean 
         */
        bluetoothPenConnect: function (boolean) {
            _dmClient.get.changePenStatus(boolean);
        },
        /**
         * web端进行本地警告 电子围栏警告 1:电子围栏mac存在问题
         * @param {警告类型} code 
         */
        webNativeWarning: function (code) {
            _dmClient.get.webNativeWarning(code);
        },

        /**
         * 离线设备授权登录 检测到外部设备
         * @param type：设备类型，mini蓝牙设备为1,type-c设备为2
         * @param id：标识符（设备为2时）
         */
        offlineDeviceLoginAuthSuccess: function (type, id) {
            console.log("待验证 !!!");
            //普通与涉密会议都监控蓝牙（蓝牙设置不为空）
            // if (dm.isInClient) {
            //     if (type == 1 || (type == 2 && cacheData.userData && id == cacheData.userData.macCheckUsb)) {
            //         _dmTool.tip.show("检测成功，正在登录...");
            //         closeHwBox();
            //         timeMachine.machineClearTimeout("startScanUserEquAllow")
            //         //关闭蓝牙检测
            //         dmPadControl.hmRoomSettingUtil.closeBluetoothScan()
            //         //关闭USB检测
            //         dmAppSet.stopCheckUsbDeviceId()
            //         userLogic.userLoginDataInit();
            //     }
            // }
        },
        // 回到app主页面通知 应用切换活跃
        onActivityResume: function () {
            _dmClient.get.onActivityResume();
        },

        // app主界面退出通知 应用后台挂起
        onActivityPause: function () {
            _dmClient.get.onActivityPause();
        },
        /** 暂时只有mdm支持的情况下app销毁通知 */
        appCloseBack: function () {
            console.log("app销毁通知");
            _dmClient.get.closeApp();
        },
        /**
         * 华为笔双击通知
         * @param {当前模式} type 
         * @param {状态} status 
         */
        onHuaWeiPenDoubleClickListener: function (type, status) {
            console.log("待验证 !!!");
            console.log("笔双击" + type + "," + status);
        }
    },
    set: {
        // 重置MDM管控设置
        hemSettingReset: function () {
            goClientFun("hemSettingReset");
        },
        // 初始化鸿蒙设置,权限json
        hemSettingFlag: function (setting, isClear) {
            goClientFun("hemSettingFlag", setting, isClear);
            //     //通知客户端更新数据到后台
            //    dmAppSet.getDeviceInfo();
        },

        // 初始化鸿蒙设置，设置list
        hemWhiteOrBlackList: function (setting) {
            goClientFun("hemWhiteOrBlackList", setting);
        },

        // 设置系统时间，long类型的时间戳
        hemSetSysTime: function (systime) {
            goClientFun("hemSetSysTime", systime);
        },

        // 关机
        hemShutdownDevice: function () {
            goClientFun("hemShutdownDevice");
        },

        // 重启
        hemRebootDevice: function () {
            goClientFun("hemRebootDevice");
        },

        // 定时开机
        hemSetScheduledPowerOn: function (timestamp) {
            goClientFun("hemSetScheduledPowerOn", timestamp);
        },

        // 取消定时开机
        hemCancelScheduledPowerOn: function () {
            goClientFun("hemCancelScheduledPowerOn");
        },

        // 联想定时开关机
        hemLenovoSetBootShutDownTime: function () {
            goClientFun("hemLenovoSetBootShutDownTime");
        },

        // 清除WIFI白名单
        hemRemoveSsidFromTrustList: function () {
            goClientFun("hemRemoveSsidFromTrustList");
        },

        // 震动提醒 提醒内容，时长ms
        vibratorWarning: function (val, time) {
            goClientFun("vibratorWarning", val, time);
        },

        // 中止震动提醒
        cancelVibratorWarning: function () {
            goClientFun("cancelVibratorWarning");
        },

        // 退出应用
        closeApp: function () {
            // 退出应用时重置mdm方法
            goClientFun("hemSettingReset");
            // 不加延时器，重置mdm方法会失败
            setTimeout(function () {
                goClientFun("closeApp");
            }, 500);
        },

        // 开启/关闭护眼模式(true:打开)
        turnOnEyeComfort: function (boo) {
            goClientFun("turnOnEyeComfort", boo);
        },

        // 关机键进入关机界面(true:允许)
        setPowerDisabled: function (boo) {
            console.log("待验证 !!!");
            goClientFun("setPowerDisabled", boo);
        },

        // 设置系统壁纸
        setSysWallpaper: function (path) {
            goClientFun("setSysWallpaper", path);
        },

        // 设置锁屏壁纸
        setLockWallpaper: function (path) {
            goClientFun("setLockWallpaper", path);
        },

        // 蓝牙停止扫描
        bluetoothStopScan: function () {
            goClientFun("bluetoothStopScan");
        },

        // 获取文件解密数组数据
        aesDecryptFile: function (path, successCallback, failureCallback) {
            console.log("待验证 !!!");
            goClientFun("aesDecryptFile", path, successCallback, failureCallback);
        },

        // 设备相关信息，客户端会直接上传后台，无返回值
        getDeviceInfo: function () {
            console.log("待验证 !!!");
            goClientFun("getDeviceInfo");
        },

        // 暂停蓝牙扫描
        bluetoothPauseScan: function () {
            goClientFun("bluetoothPauseScan");
        },

        // 继续蓝牙扫描
        bluetoothContinueScan: function () {
            goClientFun("bluetoothContinueScan");
        },

        // 获取WIFI强度
        getWifiRssi: function () {
            goClientFun("getWifiRssi", function (_result) {
                console.log("wifi强度", _result)
            });
        },

        // 开始上传网络状态，参数为int型，ms（上传频率）
        startMonitorNetwork: function (ms) {
            console.log("待验证 !!!");
            goClientFun("startMonitorNetwork", ms);
        },

        // 设置设备音量(-1到100)
        setVolume: function (volume) {
            goClientFun("setVolume", volume);
        },

        // 设置音量键是否可用(true:允许)
        hemSetVolumeAdjustDisabled: function (isused) {
            goClientFun("hemSetVolumeAdjustDisabled", isused);
        },

        // 设置应用锁定(true:锁定)，设置开启，不可操作其他应用，需要重新进才会有效
        setTaskLock: function (isused) {
            goClientFun("setTaskLock", isused);
        },

        // 设置home键与任务键(true:允许)
        setHomeAndTaskButtonDisabled: function (homeBoolean, taskBoolean) {
            goClientFun("setHomeAndTaskButtonDisabled", homeBoolean, taskBoolean);
            //     //通知客户端更新数据到后台
            //    dmAppSet.getDeviceInfo();
        },

        // 获取电子围栏信息[{macAddress:DF:01:C2:79:5D,deviceBattery:1000}]
        getBluetoothMonitorInfo: function (successCallback, failureCallback) {
            console.log("待验证 !!!");
            goClientFun("getBluetoothMonitorInfo", successCallback, failureCallback);
        },

        // 开始登录授权设备扫描（按键蓝牙设备）
        bluetoothScanWithAddress: function (mac) {
            console.log("待验证 !!!");
            goClientFun("bluetoothScanWithAddress", mac);
        },

        // 开始登录授权设备扫描（USB：Type-C设备）
        startCheckUsbDeviceId: function () {
            console.log("待验证 !!!");
            goClientFun("startCheckUsbDeviceId");
        },

        // 结束登录授权设备扫描（USB：Type-C设备）
        stopCheckUsbDeviceId: function () {
            console.log("待验证 !!!");
            goClientFun("stopCheckUsbDeviceId");
        },

        // 获取设备厂商
        getDeviceManufacturer: function () {
            goClientFun("getDeviceManufacturer", function (_company) {
                console.log("品牌", _company)
            });
        },

        // 设置联想霸屏
        hemSetFullScreenForever: function (isused) {
            console.log("待验证 !!!");
            goClientFun("hemSetFullScreenForever", isused);
        },

        // 设置保活
        hemAddPersistentApp: function (isused) {
            goClientFun("hemAddPersistentApp", isused);
        },
    }
}

// 合并对象
function objAssign(_obj) {
    var _obj = _obj || [];
    _obj.forEach(item => {
        Object.assign(dmPad.get, item.get);
        Object.assign(dmPad.set, item.set);
    })
}
objAssign([dataSave, file, fileEncrypt, video, share, userCheck, mdmControl]);

$(function () {
    dm.pageInit().then((objectArg) => {
        // 初始化-离线状态下，初始化过快导致模块加载未完成问题
        setTimeout(function () {
            appPad.initialize();
        }, 1000);

        _dmTool = objectArg.dmTool;
        _dmClient = objectArg.dmClient;
        _dmApi = objectArg.dmApi;
    });
});

window.dmAppGet = dmPad.get;
window.dmAppSet = dmPad.set;