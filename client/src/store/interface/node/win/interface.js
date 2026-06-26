/** window客户端相关方法 */
let _dmTool, _dmStore, _dmClient;

var sp = null;
$(function () {
    try {
        sp = eoapi.extInvoke;
        dm.isInClient = true;
    } catch (e) {
        dm.isInClient = false;
    }
})

// 调用方式，统一化处理
var goClientFun = function (...param) {
    return new Promise((res, rej) => {
        var funObj = param[0];
        var newParam = param.slice(1);

        var _backTemp = null;
        try {
            _backTemp = eoapi.extInvoke(funObj, [...newParam]);
            console.log("fun", funObj, _backTemp);
            res(_backTemp);
        }
        catch (e) {
            res();
        }
    })
}

/** 客户端相关 */
var winInterFace = {
    /** 客户端调用 */
    get: {
        /** 设置在线状态  是否在线 */
        updateNetworkStatus: function (isTrue) {
            _dmClient.get.onlineStatus(isTrue);
        },

        /** 客户端显示消息 参数：消息内容 */
        clientShowFun: function (txt) {
            _dmTool.tip.show(txt);
        },

        /** 返回本机ip  参数：ip */
        setMyip: function (_ip) {
            // console.log("app-SetMyip", _ip);
        },
    },
    /** 调用客户端 */
    set: {
        // 获取客户端配置文件参数
        getClientConst: function () {
            goClientFun("getClientConst").then((_config) => {
                try {
                    _config = JSON.parse(_config);
                } catch (e) { }

                _dmClient.get.initWeb({
                    serverIp: _config?.WebApiUrl,
                    offline: dm.getUrlParam("offline")?true:false
                });
            });
        },
        /** 获取IP 通过setMyip返回 */
        getMyIp: function () {
            goClientFun("getMyIp").then((_ip) => {
                console.log("当前系统本机IP：", _ip)
            });
        },

        /** 更新授权码 */
        setAuthCode: function (_authCode) {
            goClientFun("updateAuthCode", _authCode)
        },

        // /** 告知客户端webscoket连接 */
        // webSocketSetInfo: function (params) {
        //     goClientFun("webSocketSetInfo",JSON.stringify(params));
        // },

        // /** 通知客户端websocket重连 */
        // wiWebsocketConnetAgain: function () {
        //     goClientFun("wiWebsocketConnetAgain");
        // },

        /** 通知客户端当前的主题 */
        setTheme: function (_themeConfig) {
            goClientFun("setTheme", JSON.stringify(_themeConfig));
        },

        /** 初始化客户端 */
        initSystem: function (bool) {
            goClientFun("initSystem", bool);
        },

        /** 进入系统首页 */
        initPage: function () {
            goClientFun("intoSysland");
        },

        // 时间设置 时间戳ms 较时
        setTime: function (_ms) {
            goClientFun("gainSystemTime", _ms);
        },

        /** 询问客户端判断当前网络状态 */
        checkNetWork: function (callback) {
            goClientFun("networkGetState").then(function (result) {
                if (callback) {
                    callback(result);
                }
            })
        },

        // 刷新前屏图片
        refreshFront: function () {
            goClientFun("sendImageToFront");
        },

        /** 关闭所有客户相关的窗口 */
        closeAll: function () {
            goClientFun("closeAll");
        },

        /** 打开OSK软键盘 */
        oskOpen: function () {
            goClientFun("oskOpen");
        },

        /** 关闭OSK软键盘 */
        oskClose: function () {
            goClientFun("oskClose");
        },

        /** 客户端 短提示框（中间浮动3秒） 提示内容*/
        showMessage: function (_txt) {
            goClientFun("showMessage", _txt);
        },

        /** 显示器开关 bool*/
        monitorSwitch: function (isOpen) {
            goClientFun("monitorSwitch", isOpen);
        },

        /** 用谷歌打开指定网址 */
        openOfficeWebsiteinChrome: function (url) {
            goClientFun("openOfficeWebsiteinChrome", url);
        },

        /** 用ie打开指定网址 */
        openOfficeWebsite: function (url) {
            goClientFun("openOfficeWebsite", url);
        },

        /** 打开系统计算器 */
        openCalculator: function () {
            goClientFun("openCalculator");
        },

        /** 关闭程序 */
        appClose: function () {
            goClientFun("appClose");
        },

        /** 最小化程序 */
        appMin: function () {
            goClientFun("appMin");
        },

        /** 最小大化程序 */
        appMax: function () {
            goClientFun("appmax");
        },

        // 关机
        shutDown: function () {
            goClientFun("shutDown");
        },
        // 设置客户端语言,0中文、1英文
        setLanguage: function (_lang) {
            goClientFun("setLanguage", _lang);
        }
    }
}

// 数据存取
const dataSave = {
    get: {
    },
    set: {
        /** 从客户端获取存储的数据 */
        getData: function (key, callback) {
            try {
                goClientFun("readLocalData", key).then(function (result) {
                    if (result) {
                        try {
                            result = JSON.parse(result);
                        } catch (e) { }
                    }
                    if (callback) {
                        callback(result);
                    }
                });
            } catch (e) {
                _dmTool.tip.show("没有缓存数据！");
            }
        },
        /** 存储数据到客户端 */
        setData: function (key, value, callback) {
            value = JSON.stringify(value);
            goClientFun("saveData", key, value).then(function () {
                if (callback) {
                    callback();
                }
            });
        },

        // 删除数据存储
        clearOfflineData: function () {
            goClientFun("clearOfflineData");
        }
    }
};
// 文件相关
const file = {
    get: {
        /** 确认会议后文件下载的进度信息条 设置文件下载进度  参数：下载信息、false */
        progressbar: function (_data) {
            var _obj = JSON.parse(_data);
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
        /** 下载结束 */
        wiOverDownLoad: function () {
            _dmClient.get.wiOverDownLoad();
        },

        /** 文件下载完成显示 显示进入系统按钮 */
        showLogin: function () {
            _dmClient.get.showLogin();
        },
        /** 开始下载 */
        wiBeginDownLoad: function () {
        },

        /** 客户端文件打开状态  参数：文件id、打开是否成功、失败消息 */
        wiFileOpenType: function (fId, fType, msg) {
            _dmClient.get.wiFileOpenType(fId, fType, msg);
        },

        /** 客户端关闭文件   参数：文件id */
        wicloseFile: function (fid) {
            _dmClient.get.wicloseFile(fid);
        },

        /** 设置网页文件文件本地信息,将文件路径转成客户端本地路径   参数：文件资源信息、false */
        setLocalFilePath: function (data) {
            // _dmClient.get.setLocalFilePath(data);
        },

        /** 文件保存   参数：文件id */
        fileSaving: function (id) {
            _dmClient.get.fileSaving(id);
        },

        /** 返回网页   参数：true/false */
        fileBackHTML: function (data) {
            // console.log("fileBackHTML 待验证！！！", data)
        },
    },
    set: {
        /**
         * 下载文件到客户端
         * @param {Array} str 要下载的文件集合
         */
        downloadOfflineFile: function (str) {
            goClientFun("downloadOfflineFile", JSON.stringify(str));
        },

        /**
         * 下载文件到客户端  提前下载单个文件
         * @param {Array} fileId 要下载的文件id
         */
        priorityDownloadOfflineFile: function (fileId) {
            goClientFun("priorityDownloadOfflineFile", fileId);
        },
        
        /**
         * 删除文件
         * @param {string} str 目录地址
         */
        deleteDirectory: function (str) {
            goClientFun("deleteDirectory", str);
        },
        /**停止下载 */
        stopDownLoadOfflineFile: function () {
            goClientFun("stopDownloading");
        },
        /** 客户端打开原文件 */
        openFile: function (strFileId) {
            var encryption = { isEF: false, autoDecrypt: false, decKey: "" }; //data.length > 0 ? data[0].encryption : { isEF: false, autoDecrypt: false, decKey: "" };
            goClientFun("openFile", strFileId, JSON.stringify(encryption));
        },
        // 获取离线文件存放路径  反回值：路径   string
        getOfflinePath: function (callback) {
            goClientFun("getOfflinePath").then(function (result) {
                if (result) {
                    if (callback) {
                        callback(result)
                    }
                }
            });
        },

        // 原文件最小化 文件id
        minFile: function (fid) {
            goClientFun("minFile", fid);
        },

        // 关闭原文件 有文件id关文件id，没有文件id关所有的
        wiCloseAllFiles: function (ids) {
            goClientFun("closeFile",ids);
        },
    }
};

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
            goClientFun('setDecryptConfig', JSON.stringify(_config));
            console.log("编解码参数设置：", _config)
        },

        /**
         * 通知文件解密
         * @param {Array} fids
         */
        getFileDecrypt: function (fids) {
            goClientFun('getFileDecrypt', JSON.stringify(fids));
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
};
// 同屏、大屏、远程信息
const share = {
    get: {
        // ========nginx-rtmp  start==========
        // 推流状态通知	推流状态，0未推或关闭，1服务连接成功，2服务连接失败，3数据发送成功，4数据发送失败
        onPushStateChanged: function (result) {
            _dmClient.get.onPushStateChanged(result);
        },
        // 播流状态通知	播流状态，0未连接，1正在连接，2连接成功，3连接失败，4数据接收失败，5编码不支持
        onPlayerStateChanged: function (result) {
            _dmClient.get.onPlayerStateChanged(result);
        },
        // ========nginx-rtmp  end==========

        // /** 客户端打开流媒体信号 */
        // clientServerSignal: function () {
        //     console.log("clientServerSignal 待验证！！！")
        //     _dmClient.get.clientServerSignal();
        // },

        /** 流媒体信号播放后调用 打开流媒体信号 */
        openLiveCam: function () {
            // console.log("openLiveCam 待验证！！！")
        },

        // /** 全部返回 返回本地 */
        // allBackLocal: function () {
        //     console.log("allBackLocal 待验证！！！")
        // },

        // /** 退出大屏 */
        // outBigScreen: function () {
        //     console.log("outBigScreen 待验证！！！")
        // },

    },
    set: {
        // ========nginx-rtmp  start==========
        // 开始推流
        startRtmpPublish: function (url) {
            goClientFun("startRtmpPublish", url);
        },
        // 停止推流
        stopRtmpPublish: function () {
            goClientFun("stopRtmpPublish");
        },
        // 开始播放流
        startRtmpPlay: function (url, name) {
            goClientFun("startRtmpPlay", url, name);
        },
        // 关闭播放
        stopRtmpPlay: function () {
            goClientFun("stopRtmpPlay");
        },
        // 检查推流状态
        checkRtmpPublishState: function (callback, callback2) {
            goClientFun("checkRtmpPublishState").then((result) => {
                console.log("checkRtmpPublishState", result)
            });
        },
        // 检查播放状态
        checkRtmpPlayerState: function (callback, callback2) {
            goClientFun("checkRtmpPlayerState").then((result) => {
                console.log("checkRtmpPlayerState", result)
            });
        },
        // ========nginx-rtmp  end==========
        /** 查看远程信号 */
        signalOpen: function (_url) {
            dmAppSet.startRtmpPlay(_url,"");
        },
        /** 关闭远程信号 */
        signalClose: function () {
            dmAppSet.stopRtmpPlay();
        },
        // /** 远程服务器信号 */
        // switchSignalServer: function (isOpen) {
        //     console.log("switchSignalServer 待验证！！！")
        //     goClientFun("switchSignalServer",isOpen);
        // },

        // /** 关闭流媒体 */
        // camviewerClose: function () {
        //     console.log("camviewerClose 待验证！！！")
        //     goClientFun("camviewerClose");
        // },

        // /** 返回本地 */
        // backToLocal: function () {
        //     console.log("backToLocal 待验证！！！")
        //     goClientFun("backToLocal");
        // },

        // /** 返回上一个信号 */
        // backToScreen: function () {
        //     console.log("backToScreen 待验证！！！")
        //     goClientFun("backToScreen");
        // },

        /** 发送控制切换版命令 */
        sendVgaSwitchCmdByHex: function (cmd) {
            // console.log("sendVgaSwitchCmdByHex 待验证！！！")
            goClientFun("sendVgaSwitchCmdByHex", cmd);
        },
    }
};
// 身份验证
const userCheck = {
    get: {
        /** 登录验证结果返回  参数：1-刷卡 2-人脸 3-指纹、true/false */
        validationResult: function (type, bool, data) {
            // console.log("validationResult  待验证！！！")
            _dmClient.get.validationResult(type, bool, data)
        },
        /** 指纹权限设置结果   参数：true/false */
        fingerSetRoleResult: function (data) {
            // console.log("fingerSetRoleResult 待验证！！！", data)
        },
    },
    set: {
        /** 是否打开人脸识别 true 打开 false 关闭 */
        faceRecognitionSwitch: function (bool) {
            // console.log("faceRecognitionSwitch 待验证！！！")
            goClientFun("faceRecognitionSwitch", bool);
        },

        /** 是否打开指纹识别 true 打开 false 关闭 */
        fingerGROWSwitch: function (bool) {
            // console.log("fingerGROWSwitch 待验证！！！")
            goClientFun("fingerGROWSwitch", bool);
        },

        /** 是否打开刷卡识别 true 打开 false 关闭 */
        nfcCardSwitch: function (bool) {
            // console.log("nfcCardSwitch 待验证！！！")
            goClientFun("nfcCardSwitch", bool);
        },
    }
};
// U盘相关
const usb = {
    get: {
        /**
         * 更改usb文件列表 改变文件列表 usb
         * @param {文件目录信息} data 
         * @param {*} boo 
         */
        changeFileList: function (data, boo) {
            // console.log("changeFileList 待验证！！！", data, boo)
        },

        /** 打开文件列表 USB 插入后提示*/
        wijudgeOpenFileList: function () {
            // USB 插入后提示
            // console.log("wijudgeOpenFileList")
        },

        /** 隐藏usb文件对话框 */
        usbFileBoxHide: function () {
            // console.log("usbFileBoxHide")
        },

        /** U盘扫描完成 */
        usbScanComplete: function () {
            // console.log("USB扫描完成");
            // _dmClient.get.usbScanComplete();
        },

        /** 添加usb按钮,插入 添加usb按钮 */
        insertUsb: function () {
            _dmClient.get.insertUsb();
        },

        /** 拔出usb设备 */
        pullUsb: function () {
            _dmClient.get.pullUsb();
        },

        /** 读取usb文件列表的时候回调    参数：usb目录信息 */
        openfilelist: function (num, orData) {
            var pathArr = '';
            if (orData.length > 0) {
                pathArr = orData[0].FilePath.split("\\")
            }

            var newData = [];
            for (var i = 0; i < orData.length; i++) {
                var time = orData[i].LastTime.split("+")[0].split("T").join(" ")
                newData.push({
                    title: orData[i].FileName,
                    time: time,
                    size: orData[i].Size,
                    ext: orData[i].FileType == 1 ? "fold" : orData[i].FileExt,
                    // 原地址 客户端调用
                    orPath: (orData[i].FilePath).replace(/\\/g, "/"),
                    // 页面地址属性 用于各种路径判断等
                    path: (orData[i].FilePath).replace(/\\/g, "/").replace(pathArr[0] + '/', "")
                })
            }

            _dmClient.get.openfilelist(pathArr[0], "null", newData);
        },

        /** USB扫描等待 刷新时 */
        usbScanWait: function () {
            // console.log("USB扫描等待");
        },

        /** usb文件上传进度   参数：progress、文件进度 */
        setUploadUsbFileUIParam: function (data) {
            console.log("setUploadUsbFileUIParam 待验证！！！", data);
            _dmClient.get.setUploadUsbFileUIParam(data);
        },
    },
    set: {
        /** 主动向客户端获取USB文件目录列表 */
        usbReadFileList: function () {
            goClientFun("usbReadFileList");
        },

        /** 刷新USB 列表 */
        usbRefreshDisk: function () {
            goClientFun("usbRefreshDisk");
        },

        /**
         * U盘文件上传
         * @param {*} topicid 议题ID
         * @param {*} filesPath 文件集合,id、path
         * @param {*} bool 是否使用多线程
         */
        usbUploadFiles: function (topicid, filesPath, bool) {
            console.log("usbUploadFiles 待验证！！！", topicid, filesPath, bool);
            goClientFun("usbUploadFiles", topicid, JSON.stringify(filesPath), bool);
        },
    }
};

// 合并对象
function objAssign(_obj) {
    var _obj = _obj || [];
    _obj.forEach(item => {
        Object.assign(winInterFace.get, item.get);
        Object.assign(winInterFace.set, item.set);
    })
}
objAssign([dataSave, file, fileEncrypt, share, userCheck, usb]);

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
    });
})

window.dmAppGet = winInterFace.get;
window.dmAppSet = winInterFace.set;