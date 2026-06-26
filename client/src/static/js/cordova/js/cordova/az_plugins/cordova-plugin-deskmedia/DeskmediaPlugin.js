cordova.define("cordova-plugin-deskmedia.DeskmediaPlugin",
    function (require, exports, module) {
        var exec = require("cordova/exec");
        module.exports = {
            /**
             * 播放音频
             * @param {path音频路径} url 
             */
            startAudio: function (url) {
                exec(null, null, "DeskmediaPlugin", "startAudio", [url]);
            },
            /**
             * 刷新迪文屏
             * @param {图片下载链接} url 
             */
            reFreshDWIN: function (url) {
                exec(null, null, "DeskmediaPlugin", "reFreshDWIN", [url]);
            },
            /**
             * 跳转到扫码界面进行扫码
             */
            scanQrCode: function () {
                exec(null, null, "DeskmediaPlugin", "scanQrCode", []);
            },
            /**
             * 设置离线文件的保存时间
             * @param {保存时间} time 
             */
            setOfflineCacheDataDay: function (time) {
                exec(null, null, "DeskmediaPlugin", "setOfflineCacheDataDay", [time]);
            },
            /**
             * 重加载页面
             */
            reloadPage: function () {
                exec(null, null, "DeskmediaPlugin", "reloadPage", []);
            },
            /**
             * 显示参数配置页面dialog
             */
            parameterConfigure: function () {
                exec(null, null, "DeskmediaPlugin", "parameterConfigure", []);
            },
            /**
             * 删除其他下载的文件
             * @param {文件路径} path
             * @param {文件名} title 
             */
            clearDownLoadFile: function (path, title) {
                exec(null, null, "DeskmediaPlugin", "clearDownLoadFile", [path, title]);
            },
            /**
             * 获取当前屏幕状态
             * @param {回调} successCallback 屏幕状态
             */
            screenManagerState: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "screenManagerState", []);
            },
            /**
             * 使用默认浏览器访问某个地址
             * @param {url路径} url
             */
            openUrlByBrowser: function (url) {
                exec(null, null, "DeskmediaPlugin", "openUrlByBrowser", [url]);
            },
            /**
             * 获取视频进度
             * @param {回调} successCallback 视频进度
             */
            getVideoProgress: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getVideoProgress", []);
            },
            /**
             * 下载ZIP包
             * @param {文件数据} json
             */
            downloadZipFile: function (json) {
                exec(null, null, "DeskmediaPlugin", "downloadZipFile", [json]);
            },
            /**
             * 获取离线文件存放路径
             * @param {回调} successCallback 离线文件路径
             */
            getOfflinePath: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getOfflinePath", []);
            },
            /**
             * 离线文件夹是否存在
             * @param {文件夹路径} dir
             * @param {回调} successCallback 是否存在
             */
            folderIsExit: function (dir, successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "folderIsExit", [dir]);
            },
            /**
             * 设置保活
             * @param {是否设置} boo
             */
            hemAddPersistentApp: function (boo) {
                exec(null, null, "DeskmediaPlugin", "hemAddPersistentApp", [boo]);
            },
            /**
             * 设置霸屏
             * @param {是否设置} boo
             */
            hemSetFullScreenForever: function (boo) {
                exec(null, null, "DeskmediaPlugin", "hemSetFullScreenForever", [boo]);
            },
            /**
             * 设置WIFI名单
             * @param {列表数据} list
             */
            hemWifiWhiteOrBlackList: function (list) {
                exec(null, null, "DeskmediaPlugin", "hemSetFullScreenForever", [list]);
            },
            /**
             * 获取WIFI强度
             * @param {回调} successCallback WIFI信号强度
             */
            getWifiRssi: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getWifiRssi", []);
            },
            /**
             * 设置联想开关机时间
             * @param {时间} time
             * @param {类型} type
             * @param {是否打开} boo
             */
            hemLenovoSetBootShutDownTime: function (time, type, boo) {
                exec(null, null, "DeskmediaPlugin", "hemLenovoSetBootShutDownTime", [time, type, boo]);
            },
            /**
             * 获取设备厂商
             * @param {回调} successCallback 设备厂商
             */
            getDeviceManufacturer: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getDeviceManufacturer", []);
            },
            /**
             * 获取本机的IP和Mac
             * @param {回调} successCallback ip及mac信息
             */
            getIPAndMac: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getIPAndMac", []);
            },

            /** 打开系统设置 */
            intentToSet: function (content) {
                exec(null, null, "DeskmediaPlugin", "intentToSet", [content]);
            },
            /**
             * 播放流媒体
             * @param {url链接} url 
             */
            startLive: function (url) {
                exec(null, null, "DeskmediaPlugin", "startLive", [url]);
            },
            /**停止流媒体 */
            stopLive: function () {
                exec(null, null, "DeskmediaPlugin", "stopLive", []);
            },
            /**
             * 屏幕旋转
             * @param {方向} string 
             */
            doRotation: function (string) {
                exec(null, null, "DeskmediaPlugin", "doRotation", [string]);
            },
            /**禁止屏幕旋转 */
            disableRotation: function () {
                exec(null, null, "DeskmediaPlugin", "disableRotation", []);
            },
            /**允许屏幕旋转 */
            enableRotation: function () {
                exec(null, null, "DeskmediaPlugin", "enableRotation", []);
            },
            /**
             * 获取无线网络IP
             * @param {*} successCallback 无线网络IP
             * @param {*} failureCallback 
             */
            getWifiIp: function (successCallback, failureCallback) {
                exec(successCallback, failureCallback, "DeskmediaPlugin", "getWifiIp");
            },
            /**显示加载视图 */
            doLoading: function () {
                exec(null, null, "DeskmediaPlugin", "doLoading", []);
            },
            /**
             * 获取服务host 地址
             * @param {服务地址host} successCallback 
             */
            getServerHost: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getServerHost", []);
            },
            getServerPath: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getServerPath", []);
            },
            /**
             * 获取会议室编号
             * @param {*} successCallback 会议室编号
             */
            getRoomNo: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getRoomNo", []);
            },
            /**
             * 保存服务参数
             * @param {服务host} host 
             * @param {服务路径index.html} path 
             * @param {会议室编号} number 
             */
            saveServerUrl: function (host, path, number) {
                exec(null, null, "DeskmediaPlugin", "saveServerUrl", [host, path, number]);
            },
            intentToFileBrowser: function () {
                exec(null, null, "DeskmediaPlugin", "intentToFileBrowser", []);
            },
            /**
             * 获取程序版本号
             * @param {*} successCallback 版本号
             */
            getAppVersionName: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getAppVersionName", []);
            },
            /**退出app,返回桌面 */
            exitApp: function () {
                exec(null, null, "DeskmediaPlugin", "exitApp", []);
            },
            //            downloadOfflineFile:function(successCallback5,failureCallback5,json){
            //                //var json=JSON.parse(json);
            //                var list=json.data;
            //                var cacheDataDay=json.cacheDataDay;
            //
            //                exec(null,null,"DeskmediaPlugin","SetOfflineCacheDataDay",[JSON.stringify(cacheDataDay)]);
            //
            //                for(var i=0;i<list.length;i++){
            //                    console.log(JSON.stringify(list[i]));
            //                    exec(successCallback5,failureCallback5,"DeskmediaPlugin","downloadOfflineFile",[JSON.stringify(list[i])]);
            //                }
            //
            //
            //            },

            /**更新主题配置 */
            setTheme: function (_theme) {
                exec(null, null, "DeskmediaPlugin", "setTheme", [_theme])
            },

            /**通知客户端语音识别ws地址,并开启语音识别 */
            startSpeechRecognition: function (_voiceUrl) {
                exec(null, null, "DeskmediaPlugin", "startSpeechRecognition", [_voiceUrl])
            },
            
            /**
             * 下载离线会议文件
             * @param {文件数据} json 
             * @param {*} successCallback 
             */
            downloadOfflineFile: function (json, successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "downloadOfflineFile", [JSON.stringify(json)]);
            },

            /**
             * 提前下载单个文件
             * @param {文件id} fileId 
             * @param {*} successCallback 
             */
            priorityDownloadOfflineFile: function (fileId, successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "priorityDownloadOfflineFile", [fileId]);
            },
            
            /**暂停下载 */
            pauseDownloadOfflineFile: function () {
                exec(null, null, "DeskmediaPlugin", "pauseDownloadOfflineFile", [])
            },
            /**继续下载 */
            continueDownloadOfflineFile: function () {
                exec(null, null, "DeskmediaPlugin", "continueDownloadOfflineFile", [])
            },
            /**停止下载 */
            stopDownLoadOfflineFile: function () {
                exec(null, null, "DeskmediaPlugin", "stopDownLoadOfflineFile", [])
            },
            /**
             * 网络检测
             * @param {*} successCallback testConnect服务是否通
             */
            wifiIsConnect: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "wifiIsConnect", []);
            },
            /**
             * 获取离线数据（key-value键值对）
             * @param {*} key 
             * @param {*} successCallback 数据value
             */
            getSpValue: function (key, successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getSpValue", [key]);
            },
            /**
             * 保存离线数据（key-value键值对）
             * @param {*} key 
             * @param {*} value 
             * @param {*} successCallback 数据key值
             */
            setSpValue: function (key, value, successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "setSpValue", [key, value]);
            },
            /**清除所有离线文件和数据 */
            clearAllOfflineDataAndFile: function () {
                exec(null, null, "DeskmediaPlugin", "clearAllOfflineDataAndFile", [])
            },
            /**
             * 获取单个文件下载进度
             * @param {*} successCallback 下载进度
             * @param {文件id} id 
             */
            getFileDownloadProgress: function (id, successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getFileDownloadProgress", [id]);
            },
            // 使用第三方应用打开文件
            openFileByThirdParty: function (id) {
                exec(null, null, "DeskmediaPlugin", "openFileByThirdParty", [id]);
            },
            /**
             * 删除文件夹
             * @param {文件夹路径} path 
             */
            clearFileByPath: function (path) {
                exec(null, null, "DeskmediaPlugin", "clearFileByPath", [path]);
            },
            /**
             * 保存登录信息（key-value键值对）
             * @param {*} value 
             */
            saveLoginInfo: function (value) {
                exec(null, null, "DeskmediaPlugin", "saveLoginInfo", ["loginInfo", value]);
            },
            /**
             * 获取登录信息
             * @param {*} successCallback 数据value
             */
            getLoginInfo: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getLoginInfo", ["loginInfo"])
            },
            /**清除登录信息 */
            clearLoginInfo: function () {
                exec(null, null, "DeskmediaPlugin", "clearLoginInfo", []);
            },
            /**
             * 保存授权码
             * @param {*} value 
             * @param {*} successCallback 
             */
            saveAuthCode: function (value, successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "saveAuthCode", ["authCode", value]);
            },
            /**
             * 获取授权码
             * @param {*} successCallback 数据value
             */
            getAuthCode: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getAuthCode", ["authCode"]);
            },
            /**清除授权码 */
            clearAuthCode: function () {
                exec(null, null, "DeskmediaPlugin", "clearAuthCode", []);
            },
            /**清除离线文件 */
            clearOfflineFile: function () {
                exec(null, null, "DeskmediaPlugin", "clearOfflineFile", []);
            },
            /**清除离线数据（删除spValue保存的数据库数据） */
            clearOfflineData: function () {
                exec(null, null, "DeskmediaPlugin", "clearOfflineData", []);
            },
            /**
             * 下载其它单个文件
             * @param {下载路径} url 
             * @param {下载存储目录} dir 
             */
            downLoadFile: function (url, dir) {
                exec(null, null, "DeskmediaPlugin", "downLoadFile", [url, dir]);
            },
            /**
             * 文件是否存在
             * @param {文件路径} path 
             * @param {*} successCallback 文件是否存在
             */
            fileIsExit: function (path, successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "fileIsExit", [path])
            },
            /**
             * 改变文件下载的进度条
             * @param {文件ID} fileid 
             * @param {下载进度} progress 
             */
            changeFileDownloadProgress: function (fileid, progress) {
                exec(null, null, "DeskmediaPlugin", "changeFileDownloadProgress", [fileid, progress]);
            },
            /**
             * 更新文件页
             * @param {文件ID} fileid 
             * @param {页面ID} pageids 
             */
            updatePageFile: function (fileid, pageids) {
                exec(null, null, "DeskmediaPlugin", "updatePageFile", [fileid, pageids]);
            },
            /**
             * 获取离线文件的总下载进度
             * @param {*} successCallback 下载进度
             */
            getDownloadTotalProcess: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getDownloadTotalProcess", []);
            },
            /**
             * 设置离线文件的总下载进度
             * @param {下载进度} progress 
             */
            setDownloadTotalProgress: function (progress) {
                exec(null, null, "DeskmediaPlugin", "setDownloadTotalProgress", [progress]);
            },
            /**
             * 添加日志信息
             * @param {日志信息} log 
             */
            addLogMessage: function (log) {
                exec(null, null, "DeskmediaPlugin", "addLogMessage", [log]);
            },
            /**
             * 获取文件夹下的文件
             * @param {文件夹路径} path 
             * @param {*} successCallback 文件列表数据
             */
            getFilesUnderFolder: function (path, successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "getFilesUnderFolder", [path]);
            },
            /**
             * 播放视频
             * @param {文件路径} url 
             * @param {文件名} title 
             * @param {*} isShare 
             */
            playVideo: function (url, title, isShare) {
                exec(null, null, "DeskmediaPlugin", "playVideo", [url, title, isShare]);
            },
            //停止播放视频
            stopPlayVideo: function () {
                exec(null, null, "DeskmediaPlugin", "stopPlayVideo", []);
            },
            isVideoPlaying: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "isVideoPlaying", []);
            },
            /**
             * 改变视频播放进度
             * @param {视频进度} progress 
             */
            changeVideoProgress: function (progress) {
                exec(null, null, "DeskmediaPlugin", "changeVideoProgress", [progress]);
            },
            /**暂停视频播放 */
            videoPause: function () {
                exec(null, null, "DeskmediaPlugin", "videoPause", []);
            },
            // 继续视频播放
            videoContinue: function () {
                exec(null, null, "DeskmediaPlugin", "videoContinue", []);
            },
            /**
             * 隐藏/显示视频控制器
             * @param {是否进行隐藏} isHide 
             */
            videoHideControl: function (isHide) {
                exec(null, null, "DeskmediaPlugin", "videoHideControl", [isHide]);
            },
            //屏幕管理-熄屏 设备熄屏
            screenManagerClose: function () {
                exec(null, null, "DeskmediaPlugin", "screenManagerClose", []);
            },
            //屏幕管理-唤醒 设备亮屏
            screenManagerOpen: function () {
                exec(null, null, "DeskmediaPlugin", "screenManagerOpen", []);
            },
            //----------------------------------同屏功能开始----------------------------------
            /**
             * 开始推流
             * @param {推流url路径} url 
             */
            startRtmpPublish: function (url) {
                exec(null, null, "DeskmediaPlugin", "startRtmpPublish", [url]);
            },
            //停止推流
            stopRtmpPublish: function () {
                exec(null, null, "DeskmediaPlugin", "stopRtmpPublish", []);
            },
            /**
             * 开始播放流
             * @param {播流url路径} url 
             * @param {发起者人名} name
             */
            startRtmpPlay: function (url, name) {
                exec(null, null, "DeskmediaPlugin", "startRtmpPlay", [url, name]);
            },
            //关闭播放
            stopRtmpPlay: function () {
                exec(null, null, "DeskmediaPlugin", "stopRtmpPlay", []);
            },
            /**
             * 询问播放状态 检查推流状态
             * @param {*} successCallback 推流状态
             * @param {*} failureCallback 
             */
            checkRtmpPublishState: function (successCallback, failureCallback) {
                //exec(null,null,"DeskmediaPlugin","checkRtmpPublishState",[]);
                exec(successCallback, failureCallback, "DeskmediaPlugin", "checkRtmpPublishState");
            },
            /**
             * 检查播放状态
             * @param {回调} successCallback 播流状态
             */
            checkRtmpPlayerState: function (successCallback) {
                exec(successCallback, null, "DeskmediaPlugin", "checkRtmpPlayerState", []);
            },
            //----------------------------------同屏功能结束----------------------------------
            //----------------------------------MDM功能开始----------------------------------
            // 重置MDM管控，恢复默认
            hemSettingReset: function () {
                exec(null, null, "DeskmediaPlugin", "hemSettingReset", []);
            },
            /**
             * 设置系统MDM属性 初始化鸿蒙设置,权限json
             * @param {MDM数据} setting 
             * @param {是否重置其他配置} isClear 
             */
            hemSettingFlag: function (setting, isClear) {
                exec(null, null, "DeskmediaPlugin", "hemSettingFlag", [setting, isClear]);
            },
            //设置WIFI及蓝牙白名单 初始化鸿蒙设置，设置list
            hemWhiteOrBlackList: function (setting) {
                exec(null, null, "DeskmediaPlugin", "hemWhiteOrBlackList", [setting]);
            },

            /**
             * 设置系统时间
             * @param {long类型的时间戳} systime 
             */
            hemSetSysTime: function (systime) {
                exec(null, null, "DeskmediaPlugin", "hemSetSysTime", [systime]);
            },
            //关机
            hemShutdownDevice: function () {
                exec(null, null, "DeskmediaPlugin", "hemShutdownDevice", []);
            },
            //重启
            hemRebootDevice: function () {
                exec(null, null, "DeskmediaPlugin", "hemRebootDevice", []);
            },
            /**
             * 定时开机
             * @param {开机时间戳} timestamp 
             */
            hemSetScheduledPowerOn: function (timestamp) {
                exec(null, null, "DeskmediaPlugin", "hemSetScheduledPowerOn", [timestamp]);
            },
            //取消定时开机
            hemCancelScheduledPowerOn: function () {
                exec(null, null, "DeskmediaPlugin", "hemCancelScheduledPowerOn", []);
            },
            //清除WIFI白名单
            hemRemoveSsidFromTrustList: function () {
                exec(null, null, "DeskmediaPlugin", "hemRemoveSsidFromTrustList", []);
            },
            /**
             * 震动提醒time：毫秒
             * @param {提醒内容} val 
             * @param {震动时长} time 
             */
            vibratorWarning: function (val, time) {
                exec(null, null, "DeskmediaPlugin", "vibratorWarning", [val, time]);
            },
            //中止震动提醒
            cancelVibratorWarning: function () {
                exec(null, null, "DeskmediaPlugin", "cancelVibratorWarning", []);
            },
            /** 关闭app，杀死应用 */
            closeApp: function () {
                exec(null, null, "DeskmediaPlugin", "closeApp", []);
            },
            //开启/关闭护眼模式（true：打开）
            turnOnEyeComfort: function (boo) {
                exec(null, null, "DeskmediaPlugin", "turnOnEyeComfort", [boo]);
            },
            //关机键进入关机界面（true：允许）
            setPowerDisabled: function (boo) {
                exec(null, null, "DeskmediaPlugin", "setPowerDisabled", [boo]);
            },
            /**
             * 设置系统壁纸
             * @param {壁纸图片路径} path 
             */
            setSysWallpaper: function (path) {
                exec(null, null, "DeskmediaPlugin", "setSysWallpaper", [path]);
            },
            /**
             * 设置锁屏壁纸
             * @param {锁屏图片路径} path 
             */
            setLockWallpaper: function (path) {
                exec(null, null, "DeskmediaPlugin", "setLockWallpaper", [path]);
            },
            //蓝牙停止扫描
            bluetoothStopScan: function () {
                exec(null, null, "DeskmediaPlugin", "bluetoothStopScan", []);
            },
            /**
             * 获取文件解密数组数据 文件解密
             * @param {文件路径} path 
             * @param {*} successCallback 解密数据
             * @param {*} failureCallback 
             */
            aesDecryptFile: function (path, successCallback, failureCallback) {
                exec(successCallback, failureCallback, "DeskmediaPlugin", "aesDecryptFile", [path])
            },
            //获取设备信息，主动上报一次 获取设备相关信息，客户端会直接上传后台，无返回值
            getDeviceInfo: function () {
                exec(null, null, "DeskmediaPlugin", "getDeviceInfo", []);
            },
            //蓝牙暂停扫描
            bluetoothPauseScan: function () {
                exec(null, null, "DeskmediaPlugin", "bluetoothPauseScan", []);
            },
            //蓝牙继续按早一次配置扫描
            bluetoothContinueScan: function () {
                exec(null, null, "DeskmediaPlugin", "bluetoothContinueScan", []);
            },
            /**
             * 开始网络监听 开始上传网络状态
             * @param {参数为int型，ms（上传频率）} ms 
             */
            startMonitorNetwork: function (ms) {
                exec(null, null, "DeskmediaPlugin", "startMonitorNetwork", [ms]);
            },
            /**
             * 设置音量
             * @param {音量(-1到100)} volume 
             */
            setVolume: function (volume) {
                exec(null, null, "DeskmediaPlugin", "setVolume", [volume]);
            },
            //设置音量键是否可用(true:允许)
            hemSetVolumeAdjustDisabled: function (isused) {
                exec(null, null, "DeskmediaPlugin", "hemSetVolumeAdjustDisabled", [isused]);
            },
            //设置应用锁定 设置独占(true:锁定)
            setTaskLock: function (isused) {
                exec(null, null, "DeskmediaPlugin", "setTaskLock", [isused]);
            },
            //设置home键与任务键(true:允许)
            setHomeAndTaskButtonDisabled: function (homeBoolean, taskBoolean) {
                exec(null, null, "DeskmediaPlugin", "setHomeAndTaskButtonDisabled", [homeBoolean, taskBoolean]);
            },
            /**
             * 获取电子围栏信息
             * @param {*} successCallback 电子围栏电量信息
             * @param {*} failureCallback 
             */
            getBluetoothMonitorInfo: function (successCallback, failureCallback) {
                exec(successCallback, failureCallback, "DeskmediaPlugin", "getBluetoothMonitorInfo", []);
            },
            /**
             * 开始登录授权设备扫描（按键蓝牙设备）
             * @param {蓝牙地址} mac 
             */
            bluetoothScanWithAddress: function (mac) {
                exec(null, null, "DeskmediaPlugin", "bluetoothScanWithAddress", [mac]);
            },
            //开始离线登录usb授权 开始登录授权设备扫描（USB：Type-C设备）
            startCheckUsbDeviceId: function () {
                exec(null, null, "DeskmediaPlugin", "startCheckUsbDeviceId", []);
            },
            //结束离线登录usb授权 结束登录授权设备扫描（USB：Type-C设备）
            stopCheckUsbDeviceId: function () {
                exec(null, null, "DeskmediaPlugin", "stopCheckUsbDeviceId", []);
            },
            //----------------------------------MDM功能结束----------------------------------
            //----------------------------------文件加解密开始----------------------------------
            //激活全局解密开始状态
            setDecryptStatus: function (_status) {
                exec(null, null, "DeskmediaPlugin", "setDecryptStatus", [_status]);
            },
            //编解码参数设置
            setDecryptConfig: function (_config) {
                exec(null, null, "DeskmediaPlugin", "setDecryptConfig", [_config]);
            },
            //通知文件解密 fids是个数组[1,2,3]
            getFileDecrypt: function (fids) {
                exec(null, null, "DeskmediaPlugin", "getFileDecrypt", fids);
            },

            /**
             * 关闭网页查看文件时，删除对应的解密文件 只在会议未激活全局解密状态下会调用
             * @param {*} _path /meetingid/topicid/fileid
             */
            deleteDecryptFile: function (_path) {
                exec(null, null, "DeskmediaPlugin", "deleteDecryptFile", [_path]);
            }
            //----------------------------------文件加解密结束----------------------------------
        }
    });