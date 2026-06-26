// 终端大屏客户端方法互调主入口
import equipmentType from "../../../assets/js/dmplug/systype.js"
var dmDataQueue = require("./gc/queueup.js").default;

/**
 * 加载客户端方法-----start-----
 * 安卓|鸿蒙
 */
if (equipmentType.sysType == 'az') {
    /** 安卓依赖包 */
    require("./az/android_index.js");
    /** 鸿蒙系统相关业务 */
    require("./az/hmSetting.js");
}
// qt开发的window版本
else if (equipmentType.sysType == 'winqt') {
    require("./winqt/msgutils.js");
}
/** harmony */
else if (equipmentType.sysType == 'harmony') {
    require("./harmony/harmony.js");
    /** 鸿蒙系统相关业务 */
    require("./az/hmSetting.js");
}
/** window */
else if (equipmentType.sysType == 'win') {
    require("./win/interface.js");
}
/** ios */
else if (equipmentType.sysType == 'ios') {
    require("./ios/pad.js");
}
/** 国产化 */
else if (equipmentType.sysType == 'gc') {
    require("./gc/msgutils.js");
}
/** 加载客户端方法-----end----- */

let _dmApi, _dmTool, _dmStore;

// 节流方法
let refreshThrottle;

let startRtmpPlayTime;
/** 客户端相关 */
const dmClient = {
    /** 来自客户端的调用 */
    get: {
        // 初始化页面后，加载页面
        initWeb(_config) {
            if (_config && _config.offline) {
                // 判断当前使用离线和在线
                dm.offline = _config.offline;
                dm.isOnline = false;
            }

            if (_config && _config.devMac) {
                console.log("初始化页面后，加载页面", _config);
                // 单机版本固定使用mac地址用于后续离线请求产生
                if (dm.isDemo) {
                    dm.mac = 'Empty'
                } else {
                    dm.mac = _config.devMac;
                }
            }
            if (_config && _config.serverIp) {
                if (_config.serverIp.endsWith("/")) {
                    // 使用 slice 去除最后一个字符（斜杠）
                    dmRootPath.rootPath = _config.serverIp.slice(0, -1);
                } else {
                    dmRootPath.rootPath = _config.serverIp;
                }
            }

            /** 请求后台进行数据的授权 */
            dm.getDataConnect(true);
        },
        // 关闭、刷新、退出网页app
        closeApp: function () {
            _dmStore.login.cancelUserAction();
        },

        // 通知给pad客户端ws地址之后，客户端调web方法，通知开启语音识别
        setOpenVoice: function (_status) {
            dm.getModule("HYJL").then((moduleObj) => {
                if (!moduleObj) return;
                moduleObj.openVoiceCallback(_status);
            })
        },
    },
    /** 网页调用客户端方法 */
    set: {
        // 获取是否使用web浏览器
        getIsWeb: function () {
            if (dmAppSet && dmAppSet.getIsWeb) {
                return dmAppSet.getIsWeb();
            } else {
                return false
            }
        },
        // 获取客户端配置文件参数
        getClientConst: function () {
            if (dmAppSet && dmAppSet.getClientConst) {
                dmAppSet.getClientConst();
            } else {
                console.log("dmAppSet.getClientConst is not defined");
            }
        },
        // 网页加载完成
        sysLoaded: function () {
            if (dmAppSet && dmAppSet.sysLoaded) {
                dmAppSet.sysLoaded();
            } else {
                console.log("dmAppSet.sysLoaded is not defined");
            }
        },
        /** 初始化 */
        initSystem: function () {
            if (dmAppSet && dmAppSet.initSystem) {
                dmAppSet.initSystem({
                    // 是否自动清除文件、缓存数据
                    autoClear: false
                });
            } else {
                console.log("dmAppSet.initSystem is not defined");
            }
        },
        /**
         * 初始化会议标识，用于数据文件分类 给客户端标识(当前会议id)
         * @param {*} _id 
         */
        initMeeting: function (_id) {
            if (dmAppSet && dmAppSet.initMeeting) {
                dmAppSet.initMeeting(_id);
            } else {
                console.log("dmAppSet.initMeeting is not defined");
            }
        },
        /** 进入首页 */
        initPage: function () {
            if (dmAppSet && dmAppSet.initPage) {
                dmAppSet.initPage();
            }
            else {
                console.log("dmAppSet.initPage is not defined");
            }
        },
        // 设置时间 时间缀ms
        setTime: function (_time) {
            if (dmAppSet && dmAppSet.setTime) {
                dmAppSet.setTime(_time);
            }
            else {
                console.log("dmAppSet.setTime is not defined");
            }
        },
        /** 告知客户端更改了auth_code，同步更新 */
        setAuthCode: function (authCode) {
            if (dmAppSet && dmAppSet.setAuthCode) {
                dmAppSet.setAuthCode(authCode)
            }
            else {
                console.log("dmAppSet.updateAuthCode is not defined");
            }
        },
        /** 更新客户端websocket信息 */
        setWebsocket: function (_json) {
            if (dmAppSet && dmAppSet.webSocketSetInfo) {
                dmAppSet.webSocketSetInfo(_json);
            }
            else {
                console.log("dmAppSet.webSocketSetInfo is not defined");
            }
        },

        // 刷新前屏图片
        refreshFront: function () {
            if (dmAppSet && dmAppSet.refreshFront) {
                if (!refreshThrottle) {
                    refreshThrottle = new _dmTool.Debounce(10000);
                }
                // 调用多次时延迟执行
                refreshThrottle.run(() => {
                    console.log("刷新前屏图片...");
                    dmAppSet.refreshFront();
                })
            }
            else {
                console.log("dmAppSet.refreshFront is not defined");
            }
        },

        /** 关闭所有 */
        closeAll: function () {
            if (dmAppSet && dmAppSet.closeAll) {
                dmAppSet.closeAll();
            }
            else {
                // console.log("dmAppSet.closeAll is not defined");
            }
        },
        /** 客户端最小化 */
        minApp: function () {
            if (dmAppSet && dmAppSet.appMin) {
                dmAppSet.appMin();
            }
            else {
                console.log("dmAppSet.appMin is not defined");
            }
        },
        /** 客户端最大化 */
        maxApp: function () {
            if (dmAppSet && dmAppSet.appMax) {
                dmAppSet.appMax();
            }
            else {
                console.log("dmAppSet.appMax is not defined");
            }
        },
        /** 打开软键盘 */
        openOsk: function () {
            if (dmAppSet && dmAppSet.oskOpen) {
                dmAppSet.oskOpen();
            }
            else {
                // console.log("dmAppSet.oskOpen is not defined");
            }
        },
        /** 关闭软键盘 */
        closeOsk: function () {
            if (dmAppSet && dmAppSet.oskClose) {
                dmAppSet.oskClose();
            }
            else {
                // console.log("dmAppSet.oskClose is not defined");
            }
        },

        /** 切换主题 {theme:主题枚举值（0：artblue,1：red,2:black）,initImg:url(启动加载图),hideImg:url(window文件遮罩图)}*/
        setTheme: function (_theme) {
            if (dmAppSet && dmAppSet.setTheme) {
                var theme = {
                    artblue: {
                        value: 0,
                        color: "#145897"
                    },
                    red: {
                        value: 1,
                        color: "#FCF4F4"
                    },
                    black: {
                        value: 2,
                        color: "#262534"
                    }
                };
                dmAppSet.setTheme({
                    theme: theme[_theme].value,
                    // 启动加载图
                    initImg: dm.configData.bg,
                    // window文件遮罩图
                    maskImg: dm.configData.bg,
                    // 主题色
                    color: theme[_theme].color
                })
            }
            else {
                console.log("dmAppSet.setTheme is not defined");
            }
        },

        // 通知客户端语音识别ws地址,并开启语音识别
        startSpeechRecognition: function (_voiceUrl) {
            if (dmAppSet && dmAppSet.startSpeechRecognition) {
                dmAppSet.startSpeechRecognition(_voiceUrl);
            }
            else {
                // console.log("dmAppSet.startSpeechRecognition is not defined");
            }
        },

        // 网站浏览
        openUrlByBrowser: function (url) {
            if (dmAppSet && dmAppSet.openUrlByBrowser) {
                dmAppSet.openUrlByBrowser(url);
            }
            else {
                // console.log("dmAppSet.oskClose is not defined");
            }
        },
        // 谷歌网站浏览
        openOfficeWebsiteinChrome: function (url) {
            if (dmAppSet && dmAppSet.openOfficeWebsiteinChrome) {
                dmAppSet.openOfficeWebsiteinChrome(url);
            }
            else {
                // console.log("dmAppSet.oskClose is not defined");
            }
        },

        //ie歌网站浏览
        openOfficeWebsite: function (url) {
            if (dmAppSet && dmAppSet.openOfficeWebsite) {
                dmAppSet.openOfficeWebsite(url);
            }
            else {
                // console.log("dmAppSet.oskClose is not defined");
            }
        },

        // 关机命令
        shutDown: function () {
            if (dmAppSet && dmAppSet.shutDown) {
                dmAppSet.shutDown();
            }
            else {
                // console.log("dmAppSet.oskClose is not defined");
            }
        },

        // 关闭应用
        appClose: function () {
            if (dmAppSet && dmAppSet.appClose) {
                dmAppSet.appClose();
            }
            else {
                // console.log("dmAppSet.appClose is not defined");
            }
        },
        // 设置客户端语言,0中文、1英文
        setLanguage: function (_lang) {
            if (dmAppSet && dmAppSet.setLanguage) {
                dmAppSet.setLanguage(_lang);
            }
            else {
                // console.log("dmAppSet.appClose is not defined");
            }
        },

        // 启用旋转(平板)
        enableRotation: function () {
            if (dmAppSet && dmAppSet.enableRotation) {
                dmAppSet.enableRotation();
            }
            else {
                // console.log("dmAppSet.enableRotation is not defined");
            }
        },
        // 恢复默认旋转角度模式(平板)
        doDefaultRotation: function () {
            if (dmAppSet && dmAppSet.doDefaultRotation) {
                dmAppSet.doDefaultRotation();
            }
            else {
                // console.log("dmAppSet.doDefaultRotation is not defined");
            }
        },
        // 禁用旋转(平板)
        disableRotation: function () {
            if (dmAppSet && dmAppSet.disableRotation) {
                dmAppSet.disableRotation();
            }
            else {
                // console.log("dmAppSet.disableRotation is not defined");
            }
        }
    },
}

// 网络状态
const online = {
    /** 来自客户端的调用 */
    get: {
        // 网络状态变化
        onlineStatus: function (_isOnline) {
            if (_isOnline.toString().toLowerCase() == "true" || _isOnline.toString().toLowerCase() == "1") {
                dm.lanStatus(true);
            }
            else {
                dm.lanStatus(false);
            }
        }
    },
    /** 网页调用客户端方法 */
    set: {
        /** 主动询问网络状态 */
        checkNetWork(callback) {
            if (dmAppSet && dmAppSet.checkNetWork) {
                dmAppSet.checkNetWork(function (res) {
                    if (callback) {
                        callback(res)
                    }
                })
            }
            else {
                console.log("dmAppSet.checkNetWork is not defined");
            }
        },
    }
}

// 数据存取
const dataSave = {
    get: {
    },
    set: {
        /** 取之前客户端保存数据 获取本地数据   参数：数据文件路径 */
        getData: function (key, callback) {
            if (dmAppSet && dmAppSet.getData) {
                dmAppSet.getData(key, function (result) {
                    // console.log("get", key, result)
                    try {
                        result = JSON.parse(result);
                    }
                    catch (e) {
                    }
                    if (callback) {
                        callback(result);
                    }
                })
            }
            else {
                if (callback) {
                    callback({});
                }
                console.log("dmAppSet.readLocalData is not defined");
            }
        },
        /** 把服务器的数据储存到客户端 存本地数据    参数:数据文件路径  参数二：存储的数据*/
        setData: function (key, data, callback) {
            if (dmAppSet && dmAppSet.setData) {
                // console.log("set",key,data)
                dmAppSet.setData(key, data, function () {
                    if (callback) {
                        callback();
                    }
                });
            }
            else {
                console.log("dmAppSet.setData is not defined");
            }
        },
        // 删除数据存储
        clearOfflineData: function () {
            if (dmAppSet && dmAppSet.clearOfflineData) {
                dmAppSet.clearOfflineData();
            }
            else {
                console.log("dmAppSet.clearOfflineData is not defined");
            }
        }
    }
}

// 文件相关
const file = {
    get: {
        /**
         * 文件下载进度 json字符串
         * @param {object} _obj {id: 文件ID,downloaded:单文件进度,status: 单文件状态}
         */
        progressbar(_obj) {
            _dmStore.downfile.progress(_obj);
        },
        /** 客户端=提示加载完成 防止控制台报错 */
        wiOverDownLoad() {
            // _dmTool.progressBar.hide();
            // _dmTool.tip.show("文件下载完成");
        },
        /** 客户端=获取给予的数据内容，已下载完成的文件 */
        setLocalFilePath(files) {
            // JSON.parse(files)
        },

        /** 客户端=提示加载完整 */
        showLogin() {
            _dmStore.login.dragShow = true
            /** 显示拖拽进入按钮 */
            dm.getModule("JRXT").then((moduleObj) => {
                if (!moduleObj) return;
                if (dm.sysThemeCustom) {
                    moduleObj.showCustomBtn();
                } else {
                    moduleObj.bindHandFun();
                }
            })
        },
        /** 客户端=关闭文件 */
        wicloseFile(fid, nextFid) {
        },

        /** 删除文件 */
        deleteFiles(fileIds) {

        },

        /** 客户端返回文件打开状态 */
        wiFileOpenType: function (fId, fType, msg) {
            if (!fType) {
                if (msg) {
                    _dmTool.tip.show(msg);
                } else {
                    _dmTool.tipInfo.show("warning", i18next.t("文件已损坏,打开失败"));
                }

            } else {
            }
            _dmTool.loadTip.hide();
        },
        // 原文件保存
        fileSaving(id) {
            _dmStore.file.savingUpdateFile(id);
        },
    },
    set: {
        /**
         * 下载文件
         * @param {要下载的数据} data
         */
        downOfflineFile(data) {
            if (dmAppSet && dmAppSet.downloadOfflineFile) {
                dmAppSet.downloadOfflineFile(data);
            }
            else {
                console.log("dmAppSet.downloadOfflineFile is not defined");
            }
        },
        /**
         * 提前下载单个文件
         * @param {要下载的文件id} fileId
         */
        priorityDownloadOfflineFile(fileId) {
            if (dmAppSet && dmAppSet.priorityDownloadOfflineFile) {
                dmAppSet.priorityDownloadOfflineFile(fileId);
            }
            else {
                console.log("dmAppSet.priorityDownloadOfflineFile is not defined");
            }
        },


        /** 
         * 删除目录 
         * @param {目录地址} _dir 
         */
        deleteDirectory: function (_dir) {
            if (dmAppSet && dmAppSet.deleteDirectory) {
                dmAppSet.deleteDirectory(_dir);
            }
            else {
                console.log("dmAppSet.deleteDirectory is not defined");
            }
        },
        // 获取离线文件存放路径
        getOfflinePath: function (callback) {
            if (dmAppSet && dmAppSet.getOfflinePath) {
                dmAppSet.getOfflinePath(callback);
            }
            else {
                console.log("dmAppSet.getOfflinePath is not defined");
            }
        },

        /**停止下载文件 */
        stopDownloadFile() {
            // 重置下载文件id
            _dmStore.downfile.downloadRecord = new Map();
            // 重置下载失败文件id
            _dmStore.downfile.failIds = [];
            if (dmAppSet && dmAppSet.stopDownLoadOfflineFile) {
                dmAppSet.stopDownLoadOfflineFile();
            }
            else {
                console.log("dmAppSet.stopDownLoadOfflineFile is not defined");
            }
        },
        /**
         * 打开原文件
         * @param {文件id} _fileId 
         */
        openFile: function (_fileId) {
            if (dmAppSet && dmAppSet.openFile) {
                dmAppSet && dmAppSet.openFile(_fileId);
            }
            else {
                console.log("dmAppSet.openFile is not defined");
            }
        },
        // 打开视频
        wiOpenMovie: function (_fileId, _isBoo) {
            if (dmAppSet && dmAppSet.wiOpenMovie2) {
                dmAppSet && dmAppSet.wiOpenMovie2(_fileId, _isBoo);
            }
            else {
                console.log("dmAppSet.wiOpenMovie2 is not defined");
            }
        },

        // 关闭原文件
        wiCloseAllFiles: function (ids) {
            if (dmAppSet && dmAppSet.wiCloseAllFiles) {
                dmAppSet && dmAppSet.wiCloseAllFiles(ids);
            }
            else {
                console.log("dmAppSet.wiCloseAllFiles is not defined");
            }
        },
    }
}

// 文件加解密
const fileEncrypt = {
    get: {
        /**
         * 文件解密状态更新，文件id、解密状态
         * @param {*} _obj {id:xx,status: 0:开始解密 1:解密完成 }
         */
        updateDecryptStatus: function (_obj) {
            _dmStore.file.searchFile(_obj.id, function (_fItem) {
                _fItem.isDecryptStatus = parseInt(_obj.status ?? -1);
                // 更新DOM
                _dmStore.decrypt.fileDecryptStatus(_fItem);

                // 解密完成时,回调队列
                if (parseInt(_obj.status) == 1) {
                    dmDataQueue.set("fileDecryptStatus" + _obj.id, _obj);
                }
            })
            console.log("文件解密状态更新", _obj);
        }
    },
    set: {
        /**
         * 激活全局解密开始状态
         * @param {boolean} _status 枚举：0清除 1全局解密 2打开前解密
         */
        setDecryptStatus: function (_status) {
            if (dmAppSet && dmAppSet.setDecryptStatus) {
                dmAppSet.setDecryptStatus(_status);
            }
            else {
                console.log("dmAppSet.setDecryptStatus is not defined");
            }
        },
        /**
         * 编解码参数设置
         * @param {*} _config {headSize:xx, bodySize:xx}
         */
        setDecryptConfig: function (_config) {
            if (dmAppSet && dmAppSet.setDecryptConfig) {
                dmAppSet.setDecryptConfig(_config);
            }
            else {
                console.log("dmAppSet.setDecryptConfig is not defined");
            }
        },

        /**
         * 通知文件解密，打开文件时触发，在判断文件未解密时，会触发
         * @param {Array} fids
         * @param {Function} callback
         */
        getFileDecrypt: function (fids, callback) {
            if (dmAppSet && dmAppSet.getFileDecrypt) {

                let _fid = fids[0];
                // 加入队列
                dmDataQueue.get("fileDecryptStatus" + _fid).then((_result) => {
                    if (callback) {
                        callback(_result);
                    }
                }).catch((err) => {
                    if (callback) {
                        callback({});
                    }
                });

                dmAppSet.getFileDecrypt(fids);
            }
            else {
                console.log("dmAppSet.getFileDecrypt is not defined");
            }
        },

        /**
         * 关闭网页查看文件时，删除对应的解密文件 只在会议未激活全局解密状态下会调用
         * @param {*} _path /meetingid/topicid/fileid
         */
        deleteDecryptFile: function (_path) {
            if (dmAppSet && dmAppSet.deleteDecryptFile) {
                dmAppSet.deleteDecryptFile(_path);
            }
            else {
                console.log("dmAppSet.deleteDecryptFile is not defined");
            }
        }

    }
}

// 同屏、大屏、远程信息
const share = {
    get: {
        // 返回本地 国产化
        backLocal: function () {
            if (_dmStore.share.signal.status) {
                _dmStore.share.signal.status = false;
            }
        },
        // 停止外部信号查看通知 安卓
        signalClosed: function () {
            if (_dmStore.share.signal.status) {
                _dmStore.share.signal.status = false;
            }
        },
        // ========nginx-rtmp  start==========
        // 推流状态通知 
        onPushStateChanged: function (result) {
            console.log("interface 推流 状态", result)
        },
        // 播流状态通知
        onPlayerStateChanged: function (result) {
            console.log("interface 播流 状态", result)
            // 播流失败，重置状态
            if (result != 1 && result != 2) {
                if (_dmStore.share.signal.status) {
                    _dmStore.share.signal.status = false;
                }
                console.log("播放关闭！");
            }
        },
        // 播流窗口关闭通知
        onPlayerWindowClosed: function () {
            console.log("interface 播流 状态 关闭")
        },
        // ========nginx-rtmp  end==========
    },
    set: {
        // ========nginx-rtmp  start==========
        // 开始推流 
        startRtmpPublish: function (_url, _sys) {
            if (dmAppSet && dmAppSet.startRtmpPublish) {
                console.log("interface 推流", _url, _sys)
                dmAppSet && dmAppSet.startRtmpPublish(_url, _sys);
            }
            else {
                console.log("dmAppSet.startRtmpPublish is not defined");
            }
        },
        // 停止推流 
        stopRtmpPublish: function () {
            if (dmAppSet && dmAppSet.stopRtmpPublish) {
                console.log("interface 推流 停止")
                dmAppSet && dmAppSet.stopRtmpPublish();
            }
            else {
                console.log("dmAppSet.stopRtmpPublish is not defined");
            }
        },
        // 开始播放流
        startRtmpPlay: function (_url, _name) {

            if (!startRtmpPlayTime) {
                startRtmpPlayTime = new _dmTool.Debounce(1000);
            }
            // 调用多次时延迟执行
            startRtmpPlayTime.run(() => {
                if (dmAppSet && dmAppSet.startRtmpPlay) {
                    console.log("interface 播流", _url, _name)
                    dmAppSet && dmAppSet.startRtmpPlay(_url, _name + i18next.t("正在同屏"));
                }
                else {
                    console.log("dmAppSet.startRtmpPlay is not defined");
                }
            })

        },
        // 关闭播放 
        stopRtmpPlay: function () {
            if (dmAppSet && dmAppSet.stopRtmpPlay) {
                console.log("interface 播流 关闭")
                dmAppSet && dmAppSet.stopRtmpPlay();
            }
            else {
                console.log("dmAppSet.stopRtmpPlay is not defined");
            }
        },
        // 检查推流状态
        checkRtmpPublishState: function () {
            if (dmAppSet && dmAppSet.checkRtmpPublishState) {
                console.log("interface 推流 检测")
                dmAppSet && dmAppSet.checkRtmpPublishState(
                    function (e) { },
                    function (e) { }
                );
            }
            else {
                console.log("dmAppSet.checkRtmpPublishState is not defined");
            }
        },
        // 检查播放状态 
        checkRtmpPlayerState: function () {
            if (dmAppSet && dmAppSet.checkRtmpPlayerState) {
                console.log("interface 播流 检测")
                dmAppSet && dmAppSet.checkRtmpPlayerState(
                    function (e) { },
                    function (e) { }
                );
            }
            else {
                console.log("dmAppSet.checkRtmpPlayerState is not defined");
            }
        },
        // ========nginx-rtmp  end==========

        /** 切换板控制命令 */
        setHex: function (str1) {
            if (dmAppSet && dmAppSet.sendVgaSwitchCmdByHex) {
                dmAppSet.sendVgaSwitchCmdByHex(str1);
            }
            else {
                console.log("dmAppSet.sendVgaSwitchCmdByHex is not defined");
            }
        },

        /** 查看远程信号 */
        signalOpen: function (_url) {
            console.log("signalOpen", _url)
            if (dmAppSet && dmAppSet.signalOpen) {
                dmAppSet.signalOpen(_url)
            }
            else {
                console.log("dmAppSet.signalOpen is not defined");
            }
        },

        /** 关闭远程信号 */
        signalClose: function () {
            console.log("signalClose")
            if (dmAppSet && dmAppSet.signalClose) {
                dmAppSet.signalClose()
            }
            else {
                console.log("dmAppSet.signalClose is not defined");
            }
        },
        // 打开外置浏览器，国产化下srs播放失败后，另起的第三方浏览器
        openOutsideBrowser: function (_url) {
            if (dmAppSet && dmAppSet.openOutsideBrowser) {
                dmAppSet.openOutsideBrowser(_url);
            }
            else {
                console.log("dmAppSet.openOutsideBrowser is not defined");
            }
        },
        // 关闭外置浏览器，国产化下srs播放失败后，另起的第三方浏览器
        closeOutsideBrowser: function () {
            if (dmAppSet && dmAppSet.closeOutsideBrowser) {
                dmAppSet.closeOutsideBrowser()
            }
            else {
                console.log("dmAppSet.closeOutsideBrowser is not defined");
            }
        },

        // 等待系统权限的确认，是否开启推流授权或成功开始推流
        checkPublishReady: function () {
            if (dmAppSet && dmAppSet.checkPublishReady) {
                return dmAppSet.checkPublishReady();
            }
            else {
                return Promise.resolve();
            }
        },
        test: async function () {
            setTimeout(function () {
                dmDataQueue.set("aaa", "1")
                setTimeout(function () {
                    dmDataQueue.set("aaa", "2")
                    setTimeout(function () {
                        dmDataQueue.set("aaa", "3")
                    }, 1000)
                }, 1000)
            }, 1000)
            const a = await dmDataQueue.get("aaa")
            console.log(a)
            const b = await dmDataQueue.get("aaa")
            console.log(b)
        }
    }
}

// 视频
const video = {
    get: {
        // 准备完成，回调
        readyVideoPlay: function () {
            if (_dmStore.share.get.same.status) {
                _dmStore.video.setShareFun().getTime();
            }
        },
        // 关闭
        closeVideo: function () {
            if (_dmStore.share.set.same.status) {
                _dmStore.video.setShareFun().close();
            }
        },
        // 播放
        playVideo: function (time) {
            if (_dmStore.share.set.same.status) {
                _dmStore.video.setShareFun().play(time);
            }
        },
        // 暂停
        pauseVideo: function (time) {
            if (_dmStore.share.set.same.status) {
                _dmStore.video.setShareFun().pause(time);
            }
        },
        // 拖拽进度
        dragVideo: function (_time, _isPlay) {
            if (_dmStore.share.set.same.status) {
                if (_isPlay) {
                    _dmStore.video.setShareFun().play(_time);
                }
                else {
                    _dmStore.video.setShareFun().pause(_time);
                }
            }
        }
    },
    set: {
        // 打开
        openVideo: function (_url, _title) {
            if (dmAppSet && dmAppSet.playVideo) {
                dmAppSet.playVideo(_url, _title, false);
            }
            else {
                console.log("dmAppSet.playVideo is not defined");
            }
        },
        // 关闭
        closeVideo: function () {
            if (dmAppSet && dmAppSet.stopPlayVideo) {
                dmAppSet.stopPlayVideo();
            }
            else {
                console.log("dmAppSet.stopPlayVideo is not defined");
            }
        },
        // 播放
        playVideo: function () {
            if (dmAppSet && dmAppSet.videoContinue) {
                dmAppSet.videoContinue();
            }
            else {
                console.log("dmAppSet.videoContinue is not defined");
            }
        },
        // 暂停
        pauseVideo: function () {
            if (dmAppSet && dmAppSet.videoPause) {
                dmAppSet.videoPause();
            }
            else {
                console.log("dmAppSet.videoPause is not defined");
            }
        },
        // 判断当前视频是否为播放状态，否为暂停
        getVideoPlayStatus: function () {
            return new Promise((res, rej) => {
                if (dmAppSet && dmAppSet.getVideoPlayStatus) {
                    dmAppSet.getVideoPlayStatus(function (_isPlay) {
                        console.log("当前状态：", _isPlay);
                        res(_isPlay);
                    });
                }
                else {
                    res(false);
                    console.log("dmAppSet.getVideoPlayStatus is not defined");
                }
            })
        },
        // 获取当前进度
        getVideoTime: function () {
            return new Promise((res, rej) => {
                if (dmAppSet && dmAppSet.getVideoProgress) {
                    dmAppSet.getVideoProgress(function (_ms) {
                        console.log("当前进度：", _ms);
                        res(_ms);
                    });
                }
                else {
                    res(0);
                    console.log("dmAppSet.getVideoProgress is not defined");
                }
            })
        },
        // 设置当前进度
        setVideoTime: function (_ms) {
            if (dmAppSet && dmAppSet.changeVideoProgress) {
                dmAppSet.changeVideoProgress(_ms);
            }
            else {
                console.log("dmAppSet.changeVideoProgress is not defined");
            }
        },
        // 视频工具 是否隐藏
        hideVideoControl: function (_boo) {
            if (dmAppSet && dmAppSet.videoHideControl) {
                dmAppSet.videoHideControl(_boo);
            }
            else {
                console.log("dmAppSet.videoHideControl is not defined");
            }
        }
    }
}

// 四分屏视频等自研控件
const movie = {
    get: {
    },
    set: {
        /**
         * 打开视频分屏播放器（自研）
         * @param {string} _nowPath "/会议id/议题id/文件id/"
         * @param {Array} _pathList ["/会议id/议题id/文件id/","/会议id/议题id/文件id/"]
         */
        openMovie: function (_nowPath, _pathList) {
            if (dmAppSet && dmAppSet.openMovie) {
                dmAppSet.openMovie(_nowPath, _pathList);
            }
            else {
                console.log("dmAppSet.openMovie is not defined");
            }
        },
        // 关闭视频分屏播放器（自研）
        closeMovie: function () {
            if (dmAppSet && dmAppSet.closeMovie) {
                dmAppSet.closeMovie();
            }
            else {
                console.log("dmAppSet.closeMovie is not defined");
            }
        }
    }
}



// 身份验证
const userCheck = {
    get: {

        /** 客户端=关闭认证窗口      type 认证的类型   bool成功还是失败  data 认证成功的人员信息 */
        validationResult: function (type, bool, data) {
            var title = ""
            if (!bool) {
                if (type == 1) {
                    title = "刷卡认证失败";
                } else if (type == 2) {
                    title = "人脸认证失败";
                } else {
                    title = "指纹认证失败";
                }
            }
            else {
                /** 1刷卡  2人脸 3指纹 */
                if (type == 1) {
                    title = "刷卡认证成功";
                    dmClient.set.showCheckCard(false);
                } else if (type == 2) {
                    title = "人脸认证成功";
                    dmClient.set.showCheckFace(false);
                } else {
                    title = "指纹认证成功";
                    dmClient.set.showCheckFinger(false)
                }
                // 进入系统
                _dmStore.login.userIntoHome();
            }
            _dmTool.tip.show(title);
        },
    },
    set: {
        /** 显示刷卡认证 */
        showCheckCard: function (str1) {
            if (dmAppSet && dmAppSet.nfcCardSwitch) {
                dmAppSet.nfcCardSwitch(str1)
            }
            else {
                console.log("dmAppSet.nfcCardSwitch is not defined");
            }
        },
        /** 显示人脸认证 */
        showCheckFace: function (str1) {
            if (dmAppSet && dmAppSet.faceRecognitionSwitch) {
                dmAppSet.faceRecognitionSwitch(str1)
            }
            else {
                console.log("dmAppSet.faceRecognitionSwitch is not defined");
            }
        },
        /** 显示指纹认证 */
        showCheckFinger: function (str1) {
            if (dmAppSet && dmAppSet.fingerGROWSwitch) {
                dmAppSet.fingerGROWSwitch(str1)
            }
            else {
                console.log("dmAppSet.fingerGROWSwitch is not defined");
            }
        },
    }
}

// U盘相关
const usb = {
    get: {
        /** U盘扫描完成 */
        usbScanComplete: function () {
        },

        /** 客户端=调用usb插入时触发的事件 */
        insertUsb: function () {
            dm.getModule("USB").then((moduleObj) => {
                if (!moduleObj) return;
                // 状态更新
                moduleObj.hasUsb = true;
                if (_dmStore.login.judgeSeat) {
                    _dmTool.tip.show('U盘已插入');
                    /** 触发获取数据 */
                    dmClient.set.getUsbData("null,1");
                    _dmTool.taskbar.iconStatusFun("USB", true);
                }
            })
        },

        /** 客户端=调用usb拔出时触发的事件 */
        pullUsb: function () {
            dm.getModule("USB").then((moduleObj) => {
                if (!moduleObj) return;
                moduleObj.hasUsb = false;

                if (_dmStore.login.judgeSeat) {
                    moduleObj.hide();
                    _dmTool.taskbar.iconStatusFun("USB", false);
                }

                dm.getModule("XZYT").then((_moduleObj) => {
                    if (!_moduleObj) return;
                    _moduleObj.hide();
                })
            })
        },

        /** 客户端=获取U盘的数据并且传参 */
        openfilelist: function (disk, url, list) {
            dm.getModule("USB").then((moduleObj) => {
                if (!moduleObj) return;

                if (disk) {
                    // 状态更新
                    moduleObj.hasUsb = true;
                    if (_dmStore.login.judgeSeat) {
                        _dmTool.taskbar.iconStatusFun("USB", true);

                        moduleObj.usbDataDb = list;
                        moduleObj.updateUsbView(disk, url, list);
                    }
                }
            })

        },

        /** 获取客户端下载好的文件 数据 */
        setUploadUsbFileUIParam(obj) {
            dm.getModule("WJSC").then((moduleObj) => {
                if (!moduleObj) return;

                var getValueData = {};
                try {
                    getValueData = JSON.parse(obj);
                }
                catch (e) {
                    getValueData = obj;
                }

                var uploadProgress = {
                    id: getValueData.id,
                    progress: getValueData.progress,
                    status: getValueData.status
                }

                moduleObj.updataProgress(uploadProgress);
            })
        },
    },
    set: {
        /** 上传议题文件 */
        setUploadFile: function (tid, file) {
            if (dmAppSet && dmAppSet.usbUploadFiles) {
                // tid:议题Id file:[{id:'',path:''}] 是否使用多线程
                dmAppSet.usbUploadFiles(tid, file, true)
            }
            else {
                console.log("dmAppSet.usbUploadFiles is not defined");
            }
        },

        /**
         * 获取usb数据
         * @param {*} _const 国产化按层级获取，路径+层级
         */
        getUsbData: function (_const) {
            if (dmAppSet && dmAppSet.usbReadFileList) {
                dmAppSet.usbReadFileList(_const)
            }
            else {
                console.log("dmAppSet.usbReadFileList is not defined");
            }
        },
    }
}
// 管控相关、壁纸、白名单、电子围栏等
const mdm = {
    // 显示关闭倒计时定时器
    closeAppTiem: null,
    // 重连蓝牙定时器
    reconnectTime: null,
    // 电量限制 提醒
    battery_low: 20,

    get: {
        /**
         * 网络是否连接 ssid:wifi名称；用于自动切换时报错重连
         * @param {网络是否断开}
         * @param {ssid} ssid 
         * @param {mac地址} macAddress 
         */
        connectivityChange: function (boolean, ssid, macAddress) {
            console.log("WIFI信号：" + boolean, ssid, macAddress);
            if (!boolean) {
                online.get.onlineStatus(boolean);
            }

            // //验证会议室配置的WiFi名称与mac
            // if (dmPadControl.hmRoomSettingUtil.wifiNameAndMacValidate(ssid, macAddress)) {
            //     // 有安全要求的会议专门处理网络连接后的逻辑，普通会议在websocket中处理
            //     // 可能出现WiFi连上，但网络无法使用（譬如GPS功能有故障）
            //     if (valiMeetingEncryptLevel() && boolean && dmInfo.needRelinkRefresh) {
            //         setTimeout(function () {
            //             dmInfo.needRelinkRefresh = false
            //             systemLogic.reload();
            //         }, 1500)
            //     }
            // }
        },
        /**
         * 当电量变化通知
         * @param {电量} currentBattery 
         * @param {是否正在充电} isCharging 
         */
        onBatteryLevelChange: function (currentBattery, isCharging) {
            var _isCharging = isCharging === "true";
            // 未充电
            if (!_isCharging) {
                // 电量底于提示值后，提示电量警告
                if (mdm.battery_low > currentBattery) {
                    _dmTool.alertBox.show({
                        type: "warning",
                        txt: i18next.t("电量过低，请及时充电！"),
                        isClose: true
                    });
                }
            }
        },
        /**
         * 电子围栏信号变化 蓝牙信号发生变化时客户端回调方法(判断条件由客户端做限制，所以收到蓝牙检测不到时，就是离开了蓝牙监测范围) 
         * @param {信号状态} boolean 
         */
        bluetoothSignChanged: function (boolean) {
            console.log(boolean, "电子围栏信号发生变化");
            var needvalidata = window.dmPadControl.hmRoomSettingUtil.bluetoothMacValidate();
            // 监控蓝牙（蓝牙设置不为空）
            if (dm.isInClient && needvalidata) {
                if (mdm.closeAppTiem) {
                    clearInterval(mdm.closeAppTiem)
                }
                //状态由true转false
                if (!boolean && window.dmPadControl.hmControl.bluetoothStatus) {
                    var dialogBoxClose = _dmApi.config.system.BLUETOOTH_DIALOG == 1 ? true : false
                    // 是否开启电子围栏检测弹框提醒
                    if (dialogBoxClose) {
                        //震动提醒
                        dmAppSet.vibratorWarning("", 13000)
                        var time = 10
                        _dmTool.alertBox.show({
                            id: "fence",
                            type: "warning",
                            txt: "<span>" + i18next.t("监测到平板已脱离电子围栏，继续脱离") + time + i18next.t("秒后将强制结束会议") + "</span>"
                        });
                        mdm.closeAppTiem = setInterval(() => {
                            time--
                            if (time <= 0) {
                                time = 0;
                            }
                            _dmTool.alertBox.show({
                                id: "fence",
                                type: "warning",
                                txt: "<span>" + i18next.t("监测到平板已脱离电子围栏，继续脱离") + time + i18next.t("秒后将强制结束会议") + "</span>"
                            });
                        }, 1000);
                    }

                    if (window.dmPadControl.hmRoomSettingUtil.bluetoothInitlinked) {
                        clearTimeout(window.dmPadControl.hmRoomSettingUtil.bluetoothInitlinked);
                    }
                    //小于10秒websocket重连机制不一定可以检测到，必须要久一点，因为确认断线之后会删除本地文件
                    window.dmPadControl.hmRoomSettingUtil.bluetoothInitlinked = setTimeout(() => {
                        //结束会议(对客户端来说)
                        window.dmPadControl.hmControl.stopMeeting(i18next.t("退出apk"));
                        //退出应用
                        dmAppSet.closeApp()
                    }, 11000);
                }
            }
            //true只有客户端能触发
            if (boolean) {
                //关闭震动
                dmAppSet.cancelVibratorWarning()
                _dmTool.alertBox.hide({ id: "fence" });
                //如果在执行退出前已重新连上，那就不用退出
                if (window.dmPadControl.hmRoomSettingUtil.bluetoothInitlinked) {
                    clearTimeout(window.dmPadControl.hmRoomSettingUtil.bluetoothInitlinked);
                }
                // 清除app主页面时的定时器
                if (mdm.reconnectTime) {
                    clearInterval(mdm.reconnectTime);
                    _dmTool.alertBox.hide({ id: "fence" });
                }
            }
            //修改蓝牙检测状态
            window.dmPadControl.hmControl.bluetoothStatus = boolean;
        },
        /**
         * web端进行本地警告 电子围栏警告 1:电子围栏mac存在问题
         * @param {警告类型} code 
         */
        webNativeWarning: function (code) {
            console.log("进行本地警告");
            if (code == 1) {
                // 监控蓝牙（蓝牙设置不为空）
                if (dm.isInClient && window.dmPadControl.hmRoomSettingUtil.bluetoothMacValidate()) {
                    if (mdm.closeAppTiem) {
                        clearInterval(mdm.closeAppTiem)
                    }
                    var dialogBoxClose = _dmApi.config.system.BLUETOOTH_DIALOG == 1 ? true : false

                    if (dialogBoxClose) {
                        var time = 10;
                        //震动提醒
                        dmAppSet.vibratorWarning("", 9000)
                        _dmTool.alertBox.show({
                            id: "fence",
                            type: "warning",
                            txt: "<span>" + i18next.t("监测到平板已脱离电子围栏，继续脱离") + time + i18next.t("秒后将强制结束会议") + "</span>"
                        });

                        mdm.closeAppTiem = setInterval(() => {
                            time--
                            if (time <= 0) {
                                time = 0;
                            }
                            _dmTool.alertBox.show({
                                id: "fence",
                                type: "warning",
                                txt: "<span>" + i18next.t("监测到平板已脱离电子围栏，继续脱离") + time + i18next.t("秒后将强制结束会议") + "</span>"
                            });
                        }, 1000);
                    }

                    if (window.dmPadControl.hmRoomSettingUtil.bluetoothInitlinked) {
                        clearTimeout(window.dmPadControl.hmRoomSettingUtil.bluetoothInitlinked);
                    }

                    //存在非法的电子围栏
                    window.dmPadControl.hmRoomSettingUtil.bluetoothInitlinked = setTimeout(() => {
                        //结束会议(对客户端来说)
                        window.dmPadControl.hmControl.stopMeeting(i18next.t("退出apk"));
                        //退出应用
                        dmAppSet.closeApp()
                    }, 9000)
                }
            }
        },

        // 回到app主页面通知 应用切换活跃
        onActivityResume: function () {
            console.log("应用切到前台");
            //应用切到前台时，home键与任务键重新设置
            // var obj = dmPadControl.hmControl.getHmSetting();
            // if (!obj.setHomeButtonDisabled || !obj.setTaskButtonDisabled) {
            //     console.log("设置home与任务键");
            //     dmAppSet.setHomeAndTaskButtonDisabled(obj.setHomeButtonDisabled, obj.setTaskButtonDisabled);
            // }
            if (dm.isInClient && window.dmPadControl.hmRoomSettingUtil.bluetoothMacValidate()) {
                // _dmTool.alertBox.show({
                //     id: "fence",
                //     type: "warning",
                //     txt: i18next.t("正在重连，检测电子围栏！"),
                //     isClose: true
                // });
                var activityi = 0;
                if (mdm.reconnectTime) {
                    clearInterval(mdm.reconnectTime);
                }
                mdm.reconnectTime = setInterval(() => {
                    activityi++;
                    //蓝牙重连
                    if (activityi == 5) {
                        //重新开始蓝牙扫描
                        window.dmPadControl.hmRoomSettingUtil.continueBluetoothScan();
                    }
                    //网络重连
                    // if (activityi == 6) {
                    //     //连接websocket
                    //     webkitLoad();
                    // }
                    if (activityi < 6) {
                        // $("#activityResume").append(".")
                    } else if (activityi < 7) {
                        // $("#activityResume").append("<br/>检测网络连接.")
                    } else if (activityi < 12) {
                        // $("#activityResume").append(".")
                    } else {
                        if (mdm.reconnectTime) {
                            clearInterval(mdm.reconnectTime);
                            _dmTool.alertBox.hide({ id: "fence" });
                        }
                        // timeMachine.machineClearInterval("activityResume")
                    }
                }, 1000)
            }
        },
        // app主界面退出通知 应用后台挂起
        onActivityPause: function () {
            console.log("应用后台挂起");
            //挂起时，设置允许home键与任务键
            // var obj = dmPadControl.hmControl.getHmSetting();
            // if (!obj.setHomeButtonDisabled || !obj.setTaskButtonDisabled) {
            //     console.log("设置home与任务键");
            //     dmAppSet.setHomeAndTaskButtonDisabled(true, true);
            // }
            if (window.dmPadControl.hmRoomSettingUtil.bluetoothMacValidate()) {
                window.dmPadControl.hmRoomSettingUtil.pauseBluetoothScan();
            }
        },
        // 切换触控笔状态
        changePenStatus: function (_status) {
            // console.log("蓝牙笔状态发生改变：", boolean)
            // if (_status) {
            //     // _dmTool.tip.show("蓝牙笔连接");
            //     dm.changePenStatus(true);
            //     //修改蓝牙检测状态
            //     window.dmPadControl.hmControl.bluetoothPenStatus = boolean;
            // }
            // else if (dm.hasPen) {
            //     _dmTool.tip.show("蓝牙笔连接断开");
            //     dm.changePenStatus(false);
            //     //修改蓝牙检测状态
            //     window.dmPadControl.hmControl.bluetoothPenStatus = boolean;
            // }
            window.dmPadControl.hmControl.bluetoothPenStatus = _status;
            // 只处理断开事件，连接检测通过批注自动检测
            if (!_status) {
                if (window.dmPadControl.hmControl.bluetoothPenStatus != _status) {
                    _dmTool.tip.show("蓝牙连接断开");
                }
                dm.changePenStatus(false);
                //修改蓝牙检测状态
            }
        },
    },
    set: {
        // 重置MDM管控
        hemSettingReset: function () {
            if (dmAppSet && dmAppSet.hemSettingReset) {
                dmAppSet.hemSettingReset();
            }
            else {
                console.log("dmAppSet.hemSettingReset is not defined");
            }
        },
        /**
         * 设置MDM管控
         * @param {*} _config 配置数组
         * @param {*} _isClear 是否重置其他配置项
         */
        hemSettingFlag: function (_config, _isClear) {
            if (dmAppSet && dmAppSet.hemSettingFlag) {
                var _config = JSON.stringify(_config);
                dmAppSet.hemSettingFlag(_config, _isClear);
            }
            else {
                console.log("dmAppSet.hemSettingFlag is not defined");
            }
        },
        // 设置WIFI及蓝牙白名单
        hemWhiteOrBlackList: function (_config) {
            if (dmAppSet && dmAppSet.hemWhiteOrBlackList) {
                var _config = JSON.stringify(_config);
                dmAppSet.hemWhiteOrBlackList(_config);
            }
            else {
                console.log("dmAppSet.hemWhiteOrBlackList is not defined");
            }
        },
        // 停止电子围栏蓝牙扫描
        bluetoothStopScan: function () {
            if (dmAppSet && dmAppSet.bluetoothStopScan) {
                dmAppSet.bluetoothStopScan();
            }
            else {
                console.log("dmAppSet.bluetoothStopScan is not defined");
            }
        },
        // 电子围栏蓝牙继续按早一次配置扫描
        bluetoothContinueScan: function () {
            if (dmAppSet && dmAppSet.bluetoothContinueScan) {
                dmAppSet.bluetoothContinueScan();
            }
            else {
                console.log("dmAppSet.bluetoothContinueScan is not defined");
            }
        },
        // 暂停电子围栏蓝牙扫描
        bluetoothPauseScan: function () {
            if (dmAppSet && dmAppSet.bluetoothPauseScan) {
                dmAppSet.bluetoothPauseScan();
            }
            else {
                console.log("dmAppSet.bluetoothPauseScan is not defined");
            }
        },
        // 获取电子围栏状态
        getBluetoothMonitorInfo: function () {
            if (dmAppSet && dmAppSet.getBluetoothMonitorInfo) {
                dmAppSet.getBluetoothMonitorInfo();
            }
            else {
                console.log("dmAppSet.getBluetoothMonitorInfo is not defined");
            }
        },
        // 设置系统壁纸
        setSysWallpaper: function (path) {
            if (dmAppSet && dmAppSet.setSysWallpaper) {
                dmAppSet.setSysWallpaper(path);
            }
            else {
                console.log("dmAppSet.setSysWallpaper is not defined");
            }
        },
        // 设置锁屏壁纸
        setLockWallpaper: function (path) {
            if (dmAppSet && dmAppSet.setLockWallpaper) {
                dmAppSet.setLockWallpaper(path);
            }
            else {
                console.log("dmAppSet.setLockWallpaper is not defined");
            }
        },
        // 设置荣耀、鸿蒙开机时间
        hemSetScheduledPowerOn: function (timestamp) {
            if (dmAppSet && dmAppSet.hemSetScheduledPowerOn) {
                dmAppSet.hemSetScheduledPowerOn(timestamp);
            }
            else {
                console.log("dmAppSet.hemSetScheduledPowerOn is not defined");
            }
        },

        // 取消荣耀、鸿蒙开机时间
        hemCancelScheduledPowerOn: function (timestamp) {
            if (dmAppSet && dmAppSet.hemCancelScheduledPowerOn) {
                dmAppSet.hemCancelScheduledPowerOn(timestamp);
            }
            else {
                console.log("dmAppSet.hemCancelScheduledPowerOn is not defined");
            }
        },

        // 设置联想开关机时间
        hemLenovoSetBootShutDownTime: function (time, type, boo) {
            if (dmAppSet && dmAppSet.hemLenovoSetBootShutDownTime) {
                dmAppSet.hemLenovoSetBootShutDownTime(time, type, boo);
            }
            else {
                console.log("dmAppSet.hemLenovoSetBootShutDownTime is not defined");
            }
        },

        // 清除WIFI白名单
        hemRemoveSsidFromTrustList: function () {
            if (dmAppSet && dmAppSet.hemRemoveSsidFromTrustList) {
                dmAppSet.hemRemoveSsidFromTrustList();
            }
            else {
                console.log("dmAppSet.hemRemoveSsidFromTrustList is not defined");
            }
        },
    }
}

// 合并对象
function objAssign(_obj) {
    var _obj = _obj || [];
    _obj.forEach(item => {
        Object.assign(dmClient.get, item.get);
        Object.assign(dmClient.set, item.set);
    })
}
objAssign([online, dataSave, file, fileEncrypt, share, video, movie, userCheck, usb, mdm]);

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
    });
})
export default dmClient;