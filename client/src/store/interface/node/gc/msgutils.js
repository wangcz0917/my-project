let ws, EO, _dmTool, _dmClient;

var QWebChannel = require("./qwebchannel.js").default;
var dmDataQueue = require("./queueup.js").default;

import { jsonrepair } from 'jsonrepair';

// 数据
var state = {

    // 当前环境是否以应用通信方式运行
    bIsEO: true,

    // 是否使用QT客户端方法通信
    isQt: false,
    // 是否使用web socket通信
    isWeb: false,

    //存放回调方法
    callBackArr: [],

    // 流媒体是否显示
    mediaShowStatus: false,
    // 流媒体是否打开
    mediaOpenStatus: true,

    // 视频操作频繁
    videoClickTimeOut: null,
    // 打开文件 
    fileOpenTimeout: null,
}

//仅测试使用
// var fileDate = '{"data":[{"Depth":0,"FileExt":"","FileName":"/run/media/mm/老毛桃U盘","FilePath":"/run/media/mm/老毛桃U盘/","FileType":3,"PKID":1000,"ParentID":0},{"Depth":1,"FileExt":"","FileName":"LMT","FilePath":"/run/media/mm/老毛桃U盘/LMT","FileType":1,"PKID":1001,"ParentID":1000},{"Depth":1,"FileExt":"","FileName":"PE","FilePath":"/run/media/mm/老毛桃U盘/PE","FileType":1,"PKID":1002,"ParentID":1000},{"Depth":1,"FileExt":"","FileName":"stand_alone","FilePath":"/run/media/mm/老毛桃U盘/stand_alone","FileType":1,"PKID":1003,"ParentID":1000},{"Depth":1,"FileExt":"","FileName":"System Volume Information","FilePath":"/run/media/mm/老毛桃U盘/System Volume Information","FileType":1,"PKID":1004,"ParentID":1000},{"Depth":1,"FileExt":"","FileName":"原厂触摸","FilePath":"/run/media/mm/老毛桃U盘/原厂触摸","FileType":1,"PKID":1005,"ParentID":1000},{"Depth":1,"FileExt":"","FileName":"图标版菜单","FilePath":"/run/media/mm/老毛桃U盘/图标版菜单","FileType":1,"PKID":1006,"ParentID":1000},{"Depth":1,"FileExt":"","FileName":"龙芯触摸、","FilePath":"/run/media/mm/老毛桃U盘/龙芯触摸、","FileType":1,"PKID":1007,"ParentID":1000},{"Depth":1,"FileExt":"txt","FileName":"安装前必读.txt","FilePath":"/run/media/mm/老毛桃U盘/安装前必读.txt","FileType":2,"PKID":1008,"ParentID":1000},{"Depth":1,"FileExt":"txt","FileName":"请先退出所有杀毒软件再运行硬盘安装器.txt","FilePath":"/run/media/mm/老毛桃U盘/请先退出所有杀毒软件再运行硬盘安装器.txt","FileType":2,"PKID":1009,"ParentID":1000}],"msg":"usbData"}'
// var ver = '{"msg":"versionNumber","data":"GC_v4.0.1_20190711"}';
// var faceMessageSuccess = '{"msg":"faceRecognitionMessage","data":{"code":0,"data":{"deviceType":1,"faceFeature":"","similarValue":88,"userID":444,"userName":"关羽"},"msg":"对比成功"}}'
// var faceMessageSuccess2 = '{"msg":"faceRecognitionMessage","data":{"code":0,"data":{"deviceType":1,"faceFeature":"","similarValue":88,"userID":445,"userName":"孙策"},"msg":"对比成功"}}'
// var faceMessageError = '{"msg":"faceRecognitionMessage","data":{"code":1,"data":"","msg":"未匹配到人脸数据"}}';
// var SyncFileMsg = '{"msg":"getSyncFileMessage","data":"123"}'
// var videoMsg = '{"msg":"video","data":"123"}'

// 调用方式，统一化处理
var goClientFun = function (...param) {
    var funObj = param[0];
    var newParam = param.slice(1);

    if (state.bIsEO)
        EO.extInvoke(funObj, [...newParam]);
    else
        window.external[funObj](...newParam);
}
// 格式化json 国产化 JSON中不可转义问题
var formatJson = function (_data) {
    return _data.replace(/\\\\\\/g, '\\');
}

var fixDrawDataQuotes = function(jsonString) {
  return jsonString.replace(/"drawData":"(\{.*?\})"/g, (match, p1) => {
    return `"drawData":"${p1.replace(/"/g, '\\"')}"`;
  });
}

// 检测与客户端的通信方式
var msgProtocol = {
    // 初始化
    init: function () {
        if (typeof qt != 'undefined') {
            new QWebChannel(qt.webChannelTransport, function (channel) {

                EO = channel.objects.EO;

                // 设置当前使用模式
                state.isQt = true;
                dm.isInClient = true;

                console.log("找到客户端对象，建立客户端通讯");
            });
        }
        else {
            console.log("未找到QT对象！");

            // 设置当前使用模式
            state.isQt = false;
            state.isWeb = false;

            this.newWebSocket();
        }
    },
    // 客户端与网页的通信交互
    newWebSocket: function () {
        var that = this;
        // 打开一个 web socket Fifteen用10001端口固定
        ws = new WebSocket("ws://localhost:10001");

        ws.onopen = function () {
            // Web Socket 已连接上，使用 send() 方法发送数据
            //ws.send("send");
            console.log("ws open", ws.readyState)
            // 设置当前使用模式
            state.isWeb = true;
            dm.isInClient = true;

            if (ws) {
                EO = {
                    /**
                     * 发送命令
                     * @param {*} command 命令
                     * @param {*} params 参数
                     * @param {*} where 触发时机
                     */
                    extInvoke: function (command, params, where) {
                        //---------------客户端打印日志-------------

                        var array2string = "";
                        if (params && params.length != 0) {
                            $.each(params, function (index, item) {
                                array2string += item + ",";
                            })
                            array2string = array2string.slice(0, array2string.length - 1)
                        } else {
                            array2string = "";
                        }
                        if (!where) {
                            where = "未设置";
                        }

                        var logContent = "><><><><><><><HTML2QT===>command=[" + command + "];params=[" + array2string + "];time=" + (new Date().getTime() + _dmTool.timeStatus.sysTime) + ";where=[" + where + "]";

                        var logJson = {
                            command: "qSetJsLog",
                            params: logContent
                        }

                        ws.send(JSON.stringify(logJson))

                        //---------------客户端打印日志-------------
                        if (ws.readyState == ws.CLOSED) {
                            console.log("ws extInvoke已被关闭", ws.readyState)
                        } else if (ws.readyState == ws.OPEN) {

                            var json = {
                                command: command,
                                params: array2string
                            }
                            ws.send(JSON.stringify(json))
                        } else {
                            console.log("ws extInvoke其他状态", ws.readyState)
                        }

                    },
                    /**
                     * 客户端打印日志
                     * @param {*} command 命令
                     * @param {*} params 参数
                     */
                    qtLog: function (command, params) {

                        var array2string = "";
                        if (params && params.length != 0) {
                            $.each(params, function (index, item) {
                                array2string += item + ",";
                            })
                            array2string = array2string.slice(0, array2string.length - 1)
                        } else {
                            array2string = "";
                        }
                        var logContent = "===================HTML2QT===>command=[" + command + "];params=[" + array2string + "];time=" + (new Date().getTime() + systemTime);

                        var logJson = {
                            command: "qSetJsLog",
                            params: logContent
                        }

                        ws.send(JSON.stringify(logJson))
                    }
                }
            }
        };

        ws.onmessage = function (evt) {
            var received_msg = evt.data;
            console.log("ws 收到消息：", received_msg)
            // 收到客户端通知回调
            that.recvMessage(received_msg);
        };

        // 关闭 websocket
        ws.onclose = function (event) {
            console.log("ws close", event)
        };

        ws.onerror = function (evt) {
            console.error("WebSocket error observed:", evt);
            // try {
            //     if(that._status != _status_comm.CLOSE){
            //         _errerTreat(evt);
            //     }
            //
            // } catch (e) { }
        }
    },

    //接收qt发送的消息
    recvMessage: function (msg) {
        try {
            var msgObj = JSON.parse(msg);
        } catch (e) {
            console.log("ERROR:网页解析qt发来的数据", e);
        }
        console.log("接收到QT发送来的消息：", msgObj);

        var responseMsg = msgObj.msg;
        var responseData = msgObj.data;
        try {
            responseData = JSON.parse(msgObj.data);
        }
        catch (e) {
            try {
                responseData = msgObj.data.slice(2, -2);
                responseData = JSON.parse(responseData);
            }
            catch (e) {
                responseData = msgObj.data;
            }
        }


        // 执行收到的方法
        if (dmAppGet[responseMsg]) {
            dmAppGet[responseMsg](responseData);
        }
        else {
            console.log("interface方法不存在：", responseMsg);
        }
    },

};
msgProtocol.init();


/** 客户端相关 */
var msgutilsFun = {
    // 客户端调用
    get: {
        /** 设置在线状态  参数：是否在线 */
        jsGetNetworkState: function (isTrue) {
            console.log("检测网络状态为:" + isTrue);
            _dmClient.get.onlineStatus(isTrue);
        },

        // 客户端返回配置参数及mac
        jsGetConfParams: function (_config) {
            try {
                _config = JSON.parse(_config);
            } catch (e) {
                _config = _config;
            }

            _dmClient.get.initWeb({
                devMac: _config.devMac,
                serverIp: _config.server,
                offline: _config.offline,
            });
        },

    },
    // 调用客户端
    set: {
        // 获取是否使用web浏览器
        getIsWeb: function () {
            return state.isWeb;
        },
        //最小化应用程序
        appMin: function () {
            goClientFun('qMinApp');
        },

        /** 最大化程序 */
        appMax: function () {
            goClientFun("appmax");
        },

        //关机指令
        shutDown: function () {
            goClientFun('qShutdownDev');
        },

        // 刷新前屏图片
        refreshFront: function () {
            goClientFun('qSetFrontScreen');
        },

        //开启软键盘
        oskOpen: function () {
            goClientFun('qOpenKeyboard');
        },

        //关闭软键盘
        oskClose: function () {
            // goClientFun('qCloseKeyboard');
        },

        /**
        * 获取当前国产设备的mac地址
        * @param {Array} str 要下载的文件集合
        */
        getClientConst: function () {
            goClientFun('qGetConfParams');
        },

        // 显示系统信息
        getOSInfo: function () {
            goClientFun('qGetOSInfo');
        },

        // 用于页面权限会议室与会议信息正常后初始化网页
        initSystem: function (_config) {
            goClientFun('qSystemReady', JSON.stringify(_config));
        },

        //网页界面加载完成
        sysLoaded: function () {
            goClientFun('qPageReady');
        },

        /** 通知客户端当前的主题 */
        setTheme: function (_themeConfig) {
            console.log("setTheme 待验证！！！", JSON.stringify(_themeConfig))
            goClientFun('qSetTheme', JSON.stringify(_themeConfig));
        },

        // 关闭应用程序
        appClose: function (where) {
            try {
                if (state.bIsEO)
                    EO.extInvoke('qCloseApp', [], where);
                else
                    window.external.qCloseApp();
            }
            catch (e) { }
        },

        //通知客户端所有用户播放器准备就绪
        allVideoReady: function () {
            goClientFun('qAllPlayerReady');
        },

        /** 询问客户端判断当前网络状态 */
        checkNetWork: function (callback) {
            goClientFun('qGetNetworkState');
        },

        //获取Usb_key
        getKey: function () {
            goClientFun('qGetKeyVaule');
        },

        // 使用默认浏览器访问某个地址
        openUrlByBrowser: function (data) {
            console.log(data, "datadatadata");
            goClientFun("openUrlByBrowser", data);
        },

        // 设置客户端语言,0中文、1英文
        setLanguage: function (_lang) {
            goClientFun("setLanguage", _lang);
        },
    }
}

// 数据存取
const dataSave = {
    get: {
        // 从客户端获取存储的数据--回调
        jsGetJsData: function (args) {
            var dataKey = "";
            var dataValue = {};
            // 是否为双参数
            if (arguments.length > 1) {
                dataKey = arguments[0];
                dataValue = arguments[1];
            }
            else {
                // 是否为json
                try {
                    dataKey = arguments[0].key;
                    dataValue = formatJson(arguments[0].value);
                } catch (e) {
                    // 异常设空
                    dataKey = arguments[0].key;
                    dataValue = {};
                }
            }

            try {
                dataValue = JSON.parse(dataValue);
            }
            catch (e) {
                try {
                    // dataValue = dataValue.slice(1, -1);
                    // dataValue = JSON.parse(dataValue);
                    // dataValue = fixDrawDataQuotes(dataValue);

                    // 国产设备中 离线的文件批注数据  和 会议纪要数据 经过客户端存储转换后 会有正常解析失败的问题 isWebBrowse
                    if(dm.isDemo && _dmTool.equipmentType.sysType == 'gc'){
                        if(dataKey.split("_")[0]=='/datum/pages'){
                            dataValue = fixDrawDataQuotes(dataValue);
                            dataValue = JSON.parse(dataValue);
                        }else{
                            dataValue = jsonrepair(dataValue);
                            dataValue = JSON.parse(dataValue);
                        }
                       
                    }
                    
                    // const fixedString = jsonrepair(rawString);
                    // const data = JSON.parse(fixedString);
                }
                catch (e) {
                    dataValue = dataValue;
                }
            }

            console.log("从客户端获取存储的数据：", dataKey, dataValue)
            dmDataQueue.set(dataKey, dataValue);
        },

        // 获取离线文件存放路径--回调 {path:'/xx/xx',tempPath:'/xx/xx'}
        jsGetOfflinePath: function (_data) {
            var _obj = [];
            try {
                _obj = JSON.parse(_data)
            } catch (e) {
                _obj = _data
            };
            dm.clientPathData = {
                path: _obj.path || _data,
                tempPath: _obj.tempPath || _obj.path || _data
            }
            dm.clientPath = dm.isEncrypt ? dm.clientPathData.tempPath : dm.clientPathData.path;
            console.log("客户端地址：", dm.clientPathData)
        }
    },
    set: {
        /** 更新授权码 */
        setAuthCode: function (_authCode) {
            goClientFun('qGetAuthCode', _authCode);
        },

        /** 从客户端获取存储的数据 */
        getData: function (key, callback) {

            // 加入队列
            dmDataQueue.get(key).then((result) => {
                if (callback) {
                    var _result;
                    try {
                        _result = JSON.parse(JSON.parse(result))
                    }
                    catch (e) {
                        try {
                            _result = JSON.parse(result)
                        }
                        catch (e) {
                            try {
                                _result = result.slice(2, -2);
                                _result = JSON.parse(_result);
                            }
                            catch (e) {
                                _result = result;
                            }
                        }
                    }
                    callback(_result);
                }
            }).catch((err) => {
                if (callback) {
                    callback({});
                }
            });

            goClientFun('qGetJsData', key);

        },

        /** 存储数据到客户端 */
        setData: function (key, value, callback) {
            if (state.isWeb) {
                goClientFun('qSetJsData', JSON.stringify({
                    key: key,
                    value: value
                }));
            }
            else {
                goClientFun('qSetJsData', key, JSON.stringify(value));
            }

            if (callback) {
                callback();
            }
        },

        // 删除数据存储
        clearOfflineData: function () {
            goClientFun('qDeleteJsData');
        },

    }
}

// 文件相关
const file = {
    get: {
        /** 确认会议后文件下载的进度信息条 设置文件下载进度  参数：下载信息、false */
        jsProgressBar: function (_data) {
            var _obj = [];
            try {
                _obj = JSON.parse(_data)
            } catch (e) {
                _obj = _data
            };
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
            console.log("下载结束")
            // _dmClient.get.wiOverDownLoad();
        },

        /** 开始下载 */
        wiBeginDownLoad: function (str) {
            console.log("开始下载");
        },

        // 文件打开成功 message
        jsOpenFileSuccess: function () {
            // 关闭遮罩
            closeLoadDiv();
            // dmMethod.fileIsOpen = true
            // _dmTool.tip.show("文件打开成功");
        },

        // 文件打开失败 message
        jsOpenFileFailed: function () {
            console.log("文件打开失败");
            // 关闭遮罩
            closeLoadDiv();
            // 提示
            _dmTool.tip.show("文件打开失败");
        },

        // 原文件关闭 message
        jsCloseFile: function () {
            // 关闭遮罩
            closeLoadDiv();
            // dmMethod.fileIsOpen = false
            // // 判断当前打开的文件是否需要切图，如果需要则关闭文件
            // for (var i = 0; i < dmData.topicFile.length; i++) {
            //     for (var j = 0; j < dmData.topicFile[i].fileList.length; j++) {
            //         if (dmData.topicFile[i].fileList[j].meetingDatumId == dmMethod.datumSeeID) {
            //             if (dmData.topicFile[i].fileList[j].cropStatus == 7) {
            //                 dmFileUi.closeBottomFunc();
            //             }
            //         }
            //     }
            // }
            // // dmFileUi.closeBottomFunc();
        },

        // 源文件上传失败
        jsUploadFileFailed: function (msg) {
            // 提示
            _dmTool.tip.show(msg);
        },

    },
    set: {
        /**
         * 下载文件到客户端
         * @param {Array} str 要下载的文件集合
         */
        downloadOfflineFile: function (str) {
            goClientFun('qDownloadOfflineFile', JSON.stringify(str));
        },

        /**
         * 下载文件到客户端  提前下载单个文件
         * @param {Array} fileId 要下载的文件id
         */
        priorityDownloadOfflineFile: function (fileId) {
            goClientFun('priorityDownloadOfflineFile', fileId);
        },


        /**
         * 删除文件
         * @param {string} str 目录地址
         */
        deleteDirectory: function (str) {
            goClientFun('qDeleteFilePath', str);
        },

        /**停止下载 */
        stopDownLoadOfflineFile: function () {
            goClientFun('qStopFileDownload');
        },

        // 获取离线文件存放路径  反回值：路径   string
        getOfflinePath: function (callback) {
            goClientFun('qGetOfflinePath');

            if (callback) {
                callback()
            }
        },

        //关闭所有文档
        wiCloseAllFiles: function (where) {
            // dmMethod.fileMsg.fileMsgClear();
            // dmMethod.htmlType = true;
            try {
                if (state.bIsEO)
                    EO.extInvoke('qCloseAllFiles', [], where);
                else
                    window.external.qCloseAllFiles();
            } catch (ex) { }
        },

        // 打开文件 
        openFile: function (strFileId, hasPassword, strFileExt, strVgaStuats, strBigScreenStatus, fileIsEncode) {
            // console.log( strFileId, hasPassword, strFileExt, strVgaStuats, strBigScreenStatus, fileIsEncode)
            if (!state.isWeb && !state.isQt) {
                _dmTool.tip.show("非法开启");
                throw "非法开启"
            }

            loadDiv(i18next.t("正在打开文件"));

            if (state.fileOpenTimeout) {
                clearTimeout(state.fileOpenTimeout)
                state.fileOpenTimeout = null;
            }
            state.fileOpenTimeout = setTimeout(function () {
                var fileConfig = {
                    fileId: strFileId,
                    hasPassword: hasPassword,
                    fileIsEncode: fileIsEncode
                };
                console.log("正在打开文件", JSON.stringify(fileConfig));
                goClientFun('qOpenFile', JSON.stringify(fileConfig));
                // 关闭当前文件
                // dmFileUi.closeBottomFunc();

            }, 600)

            // // loadDiv('文件打开中,请稍等...',5);
            // //
            // // setTimeout(function () {
            // //     try {
            // //         datumSeeID = strFileId;
            // //         datumExt = strFileExt;
            // //         strVgaStuats = vgaStatusType;
            // //         strBigScreenStatus = bigScreenStatusType;
            // //
            // //         if(modeVC==1&&synUserId==objNowUser.topicUserId){
            // //             var pptArr=['ppt','pptx','dps'];
            // //             if(pptArr.indexOf(strFileExt)>-1){
            // //                 var paramsObj={"strLastScene":strLastScene,"strFileId":strFileId,"strFileExt":strFileExt,"strVgaStuats":strVgaStuats,"strBigScreenStatus":strBigScreenStatus,"fileIsEncode":fileIsEncode};
            // //                 //发送所有此会议室下所有类型终端
            // //                 _commSocket.sendTo_Room_Meeting_Nodes_Users_Type("wiOpenPPT",JSON.stringify(paramsObj),DM.getUrlParam("RoomNo"),null,null,null,'Allow');
            // //                 // _commSocket.sendTo_Meeting_Users_Nodes("wiOpenPPT",JSON.stringify(paramsObj),dmData.nowMeeting.meetingId,objNowUser.allTopicUserIdExceptionMe.split(","),null,null);
            // //             }
            // //         }
            // //         loadDiv("文件打开中");
            // //         //日志记录参会人员打开资料 参照LogReadType.java枚举类型添加readType
            // //         ___CCCO___.GetBusData().recordReadData(true, {"meetingDatumId": strFileId, "userId": objNowUser.userId,"readType":1},function (that, signinData) {});
            // //
            // //         setTimeout(function(){
            // //
            // //         },1500)
            // //
            // //     }catch (e) {}
            // // }, 500);
        },

        //上传指定的文件,diskname(议题ID),topicid(上传的文件 PKIDS=>(改为文件路径),使用逗号隔开)
        winUploadFile: function (diskname, topicid, fileid, limmitType, userIdList) {
            // console.log("未验证")
            if (state.isWeb) {
                goClientFun('qUploadFile', {
                    diskname: diskname,
                    topicId: topicid,
                    fileId: fileid,
                    limmitType: limmitType,
                    userIdList: userIdList
                });
            }
            else {
                goClientFun('qUploadFile', diskname, topicid, fileid, limmitType, userIdList);
            }
        },

        //会议记录
        wiMeetingSummary: function (strVgaStuats, strBigScreenStatus) {
            // strVgaStuats = vgaStatusType;
            // strBigScreenStatus = dmMethod.bigScreenStatusType;
            // console.log("未验证")
            if (state.isWeb) {
                goClientFun('qOpenMinutes', {
                    strVgaStuats: strVgaStuats,
                    strBigScreenStatus: strBigScreenStatus
                });
            }
            else {
                goClientFun('qOpenMinutes', strVgaStuats, strBigScreenStatus);
            }
        },

        //初始化所有文件列表  ==>调用接口，重新下载
        // wiInitAllFiles: function () {
        //     goClientFun('qUpdateAllFiles');
        // },
        // 通知客户端更新个别文件
        // topicId 议题编号
        // meetingDatumId 文件id
        // filePath 文件路径
        // fileTitle 文件标题
        // encodeFileType 是否加密
        // isOverride 是否覆盖
        // wiInitSingleFile: function (topicId, meetingDatumId, filePath, fileTitle, encodeFileType, isOverride) {
        //     goClientFun('qUpdateSingleFile', topicId, meetingDatumId, filePath, fileTitle, encodeFileType, isOverride);
        // },
    }
}

const fileEncrypt = {
    get: {
        /**
         * 文件解密状态更新，文件id、解密状态
         * @param {*} _obj {id:xx,status: 0:开始解密 1:解密完成 }
         */
        jsUpdateDecryptStatus: function (_data) {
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
            goClientFun('qSetDecryptStatus', _status);
            console.log("激活全局解密开始状态：", _status)
        },
        /**
         * 编解码参数设置
         * @param {*} _config 
         */
        setDecryptConfig: function (_config) {
            goClientFun('qSetDecryptConfig', JSON.stringify(_config));
            console.log("编解码参数设置：", _config)
        },

        /**
         * 通知文件解密
         * @param {Array} fids
         */
        getFileDecrypt: function (fids) {
            goClientFun('qGetFileDecrypt', JSON.stringify(fids));
            console.log("通知文件解密：", fids)
        },

        /**
         * 关闭网页查看文件时，删除对应的解密文件 只在会议未激活全局解密状态下会调用
         * @param {*} _path /meetingid/topicid/fileid
         */
        deleteDecryptFile: function (_path) {
            goClientFun('qDeleteDecryptFile', _path);
            console.log("删除对应的解密文件：", _path)
        }
    }
}

// 同屏、大屏、远程信息
const share = {
    get: {
        // ===========nginx-rtmp  start=========
        // 反馈推流状态
        jsGetPushState: function (result) {
            _dmClient.get.onPushStateChanged(result);
        },
        // 反馈播流状态
        jsGetPullState: function (result) {
            _dmClient.get.onPlayerStateChanged(result);
        },
        // ===========nginx-rtmp  end=========
        // 流媒体打开成功 message
        jsOpenStreamSuccess: function () {
            console.log("流媒体打开成功");
            // // 关闭遮罩
            // setTimeout(function () {
            //     $(".TimeDivCommon").hide().removeAttr("style", "");
            // }, 1);
            // // $(".TimeDiv ").hide().removeClass("grayBg");
            // 提示
            _dmTool.tip.show("流媒体打开成功");
        },

        // 流媒体打开失败 message
        jsOpenStreamFailed: function () {
            console.log("流媒体打开失败");
            // // 关闭遮罩
            // setTimeout(function () {
            //     $(".TimeDivCommon").hide().removeAttr("style", "");
            // }, 1);
            // // $(".TimeDiv ").hide().removeClass("grayBg");
            // 提示
            _dmTool.tip.show("流媒体打开失败");
        },

        //客户端顶部按钮隐藏 message
        osd_hide: function () {
            console.log("客户端顶部按钮隐藏");
            // $("#btn8835").hide();
        },

        //客户端顶部按钮显示 message
        osd_show: function () {
            console.log("客户端顶部按钮显示");
            // $("#btn8835").show();
        },

        //客户端返回本地按钮点击 message
        jsBackLocal: function () {
            dmMethod.htmlType = true;
            _dmClient.get.backLocal();
            console.log("****客户端返回本地按钮点击")
            state.mediaOpenStatus = false;
            state.mediaShowStatus = true;
        },

    },
    set: {

        // 打开远程信号
        signalOpen: function (_url) {
            goClientFun('qOpenRemoteSignal', _url);
        },

        // 关闭远程信号
        signalClose: function () {
            goClientFun('qCloseRemoteSignal');
        },


        // //流媒体返回同屏,参数为分享者的流媒体别名
        // wiReStartCamViewer: function (shareUserLiveName) {
        //     console.log("避免两个流媒体窗口，打开前先关掉一个")
        //     dmAppSet.wiStopCamViewer();
        //     state.mediaShowStatus = true;
        //     state.mediaOpenStatus = true;

        //     goClientFun('qReopenStream', shareUserLiveName);
        // },

        // ===========nginx-rtmp  start=========
        //打开流媒体,开始推流
        startRtmpPublish: function (url, sys) {
            if (state.isWeb) {
                goClientFun('qOpenPushStream', JSON.stringify({
                    url: url,
                    sys: sys
                }));
            }
            else {
                goClientFun('qOpenPushStream', url, JSON.stringify(sys));
            }
        },

        //关闭流媒体,结束推流
        stopRtmpPublish: function () {
            goClientFun('qClosePushStream');
        },

        // 客户端收到指令，播放流媒体 开始播放
        startRtmpPlay: function (url, name) {
            // 避免两个流媒体窗口，打开前先关掉一个
            dmAppSet.stopRtmpPlay();
            state.mediaOpenStatus = true;
            var fs = dm.usedSize;
            if (state.isWeb) {
                goClientFun('qOpenPullStream', JSON.stringify({
                    url: url,
                    name: name,
                    width: parseInt((name.length * 0.8 + 4) * fs),
                    fontSize: fs
                }));
            }
            else {
                goClientFun('qOpenPullStream', url, name, parseInt((name.length * 0.8 + 4) * fs), fs);
            }
        },

        //关闭接收到的推流内容
        stopRtmpPlay: function () {
            goClientFun('qClosePullStream');
        },

        //显示流媒体 显示接收到的推流画面 在播放时隐藏时显示
        showRtmpViewer: function () {
            console.log("gc 播流 显示")
            state.mediaShowStatus = true;
            goClientFun('qShowStream');
        },

        //隐藏流媒体 隐藏接收到的推流画面 在播放时隐藏不显示
        hideRtmpViewer: function () {
            console.log("gc 播流 隐藏")
            state.mediaShowStatus = false;
            goClientFun('qHideStream');
        },

        // 获取推流状态
        checkRtmpPublishState: function () {
            goClientFun('qGetPushState');
        },

        // 获取播流状态
        checkRtmpPlayerState: function () {
            goClientFun('qGetPullState');
        },
        // ===========nginx-rtmp  end=========
        // 打开外置浏览器，国产化下srs播放失败后，另起的第三方浏览器
        openOutsideBrowser: function (_url) {
            goClientFun('qOpenPullStreamInBrowser', _url);
        },
        // 关闭外置浏览器，国产化下srs播放失败后，另起的第三方浏览器
        closeOutsideBrowser: function () {
            goClientFun('qClosePullStreamInBrowser');
        },
    }
}

// 视频
const videoFun = {
    get: {
        // // message
        // video: function (_value) {
        //     //客户端视频操作；
        //     // fileMsg.fileIsBeShare=true;
        //     // fileMsg.fileType="video";
        //     //
        //     // // _commSocket.sendTo_Room_Meeting_Nodes_Users_Type("video",_value,DM.getUrlParam("RoomNo"),null,null,null,'Allow');
        //     // _commSocket.sendTo_Meeting_Users_Nodes("video",_value,dmData.nowMeeting.meetingId,objNowUser.allTopicUserIdExceptionMe.split(","),null,null);


        //     if (dmMethod.isShare) {
        //         dmMethod.fileMsg.fileIsBeShare = true;
        //         dmMethod.fileMsg.fileType = "video"
        //         _commSocket.sendTo_Meeting_Users_Nodes("video", _value, dmData.nowMeeting.meetingId, dmData.nowUser.allTopicUserIdExceptionMe.split(","), null, null);
        //     }

        //     if (dmMethod.bigScreenStatus == 1 && dmMethod.bigScreenSignal == 1) {
        //         _commSocket.sendTo_Meeting_Nodes_Users_VisitorUser_Client("bigScreenVideo", _value, dmData.nowMeeting.meetingId, null, null, null, [dmData.clientType.ELEVATOR_BIG_SCREEN]);
        //         // _commSocket.sendTo_Room_Meeting_Nodes_Users_Type("bigScreenVideo",_value,DM.getUrlParam("RoomNo"),null,null,null,'Allow');
        //     }
        // },

        // // message
        // fileOver: function (_value) {
        //     //文件播放结束
        //     // if(byShareJudge&&modeVC==1){
        //     //     backVgaScreen(0)
        //     // }
        //     // 1代表是分享时被动打开的视频播放，0代表主动点击播放按钮

        //     //{fileID:0,fileType:"video"}

        //     if (_value.fileType == "video") {
        //         dmMethod.videoComplate = false;


        //         var meetingDatumId = _value.fileID;
        //         // 日志记录参会人员打开视频
        //         /*                ___CCCO___.GetBusData().recordCLoseData(true, {"userId": objNowUser.userId,"readType":5,"fileId":meetingDatumId},function (that, signinData) {});*/

        //         if (dmMethod.fileMsg.fileOpenType == 0) {
        //             // fileMsg.fileOpenType=1;
        //             dmMethod.htmlType = true;
        //             // if(!byShareJudge){
        //             dmMethod.fileMsg.fileMsgClear();
        //             // }
        //             // if(dmMethod.bigScreenStatusType==1&&dmMethod.bigScreenSignal==1){
        //             if (dmMethod.bigScreenStatus == 1 && dmMethod.bigScreenSignal == 1) {
        //                 _commSocket.sendTo_Room_Meeting_Nodes_Users_Type("bigScreenVideo", "close", room, null, null, null, 'Allow');
        //             }
        //         } else if (dmMethod.fileMsg.fileOpenType == 1) {
        //             if (!dmMethod.htmlType) {
        //                 var shareUserLiveName = $("#allUserInfo #user" + synUserId).attr("livename");
        //                 $(".TimeDiv ").addClass("grayBg").show();
        //                 setTimeout(function () {
        //                     wiReStartCamViewer(shareUserLiveName);
        //                 }, 500)
        //             }
        //             dmMethod.htmlType = false;
        //             dmMethod.fileMsg.fileMsgClear();
        //         }

        //         mediaStreamOnlineMonitor.clearVideoReadyStatus()
        //         //byShareUser.inItMessage();
        //     }
        // },

        //表示播放器准备完毕 message
        jsPlayerReady: function () {
            // console.log("表示播放器准备完毕")
            // dmMethod.videoComplate = true;
            // // if(dmMethod.bigScreenStatusType==1 && dmMethod.bigScreenSignal==1){
            // if (dmMethod.bigScreenStatus == 1 && dmMethod.bigScreenSignal == 1) {
            //     if (!dmMethod.bigScreenVideo) {
            //         return false;
            //         //等待大屏返回
            //     }
            // }

            // var data = { 'type': dmData.clientType.ELEVATOR };
            // // 如果不是同屏者
            // if (!dmMethod.isShare) {
            //     _commSocket.sendTo_Meeting_Users_Nodes("videoReady", JSON.stringify(data), dmData.nowMeeting.meetingId, [dmMethod.synUserId], null, dmData.nowUser.topicUserId);
            // }
        },

        // 关闭视频调用 message
        jsCLoseVideo: function () {
            // console.log("关闭视频调用")
            // if (dmMethod.isShare) {
            //     if (state.videoClickTimeOut == null) {
            //         state.videoClickTimeOut = setTimeout(function () {
            //             clearTimeout(state.videoClickTimeOut)
            //             state.videoClickTimeOut = null;
            //         }, 3000)
            //     } else {
            //         //_dmTool.tip.show("您的操作太频繁,请稍后重试！")
            //         //throw "您的操作太频繁,请稍后重试！"
            //     }
            // }
            // // 客户端关闭了视频
            // closeFileSendToEveryOneWhileMediaSharing();
            // // 正在发起流媒体同屏
            // if (dmMethod.isShare && dmMethod.modeVC == 1) {
            //     mediaStreamOnlineMonitor.clearVideoReadyStatus();

            //     dmMethod.fileMsg.fileMsgClear();
            //     // 通知大家关闭视频，然后播放流媒体
            //     _commSocket.sendTo_Meeting_Nodes_Users_VisitorUser_Client("closeVideoAndShowMedia", null, dmData.nowMeeting.meetingId, null, null, null, [dmData.clientType.ELEVATOR, dmData.clientType.ELEVATOR_BIG_SCREEN]);
            //     // }else if(dmMethod.bigScreenStatusType == 1 && dmMethod.modeVC == 1){
            // } else if (dmMethod.bigScreenStatus == 1 && dmMethod.modeVC == 1) {
            //     _commSocket.sendTo_Meeting_Nodes_Users_VisitorUser_Client("closeVideoAndShowMedia", null, dmData.nowMeeting.meetingId, null, null, null, [dmData.clientType.ELEVATOR_BIG_SCREEN]);
            // }
            // // 关闭底部任务栏任务
            // dmUi.removeMainBottomFileDiv(dmMethod.datumSeeID);
            // // 当前打开文件ID归零
            // dmMethod.datumSeeID = 0
        },

        // qt主动调用 message
        jsSetPlayerInfo: function (_value) {
            // console.log("qt主动调用", _value)
            // // 获取当前视频的播放进度，状态和音量
            // if (dmMethod.modeVC == 1) {
            //     if (dmMethod.isShare) {
            //         // 通知大家设置播放进度===>qt主动调用
            //         _commSocket.sendTo_Meeting_Nodes_Users_VisitorUser_Client("setMovieProcessData", _value, dmData.nowMeeting.meetingId, dmData.nowUser.allTopicUserIdExceptionMe.split(","), null, null, [dmData.clientType.ELEVATOR]);
            //     } else {
            //         // 没有同屏
            //     }
            //     // 如果上大屏了
            //     if (dmMethod.bigScreenSignal == 1 && dmMethod.bigScreenStatus == 1) {
            //         // 统一进度
            //         _commSocket.sendTo_Meeting_Nodes_Users_VisitorUser_Client("setMovieProcessData", _value, dmData.nowMeeting.meetingId, null, null, null, [dmData.clientType.ELEVATOR_BIG_SCREEN]);
            //     }
            // }
        },

        // qt被动调用 message
        jsGetPalyerInfo: function (_value) {
            // console.log("qt被动调用", _value)

            // if (dmMethod.modeVC == 1) {
            //     if (dmMethod.isShare) {
            //         console.log("同屏者收到进度，发给请求者", _value, dmMethod.sharerVideoId)
            //         var jsonTemp = {
            //             sharerVideoId: dmMethod.sharerVideoId,
            //             responseData: _value,
            //             status: "video"
            //         }
            //         _commSocket.sendTo_Meeting_Users_Nodes("sendSyncFileMessage", JSON.stringify(jsonTemp), dmData.nowMeeting.meetingId, dmMethod.askSyncFileMessageUserIds, null, null);
            //         dmMethod.askSyncFileMessageUserIds = [];
            //         dmMethod.getSyncMsgType = false;
            //     } else {
            //         // 没有同屏
            //     }
            // }
        }
    },
    set: {
        //开启视频 ，第2个参数1代表是分享时被动打开的视频播放，0代表主动点击播放按钮
        // meetingDatumId,ext,openType,bigScreenStatusType,
        wiOpenMovie2: function (meetingDatumId, openType) {
            // if (dmMethod.isShare) {
            //     if (state.videoClickTimeOut == null) {
            //         state.videoClickTimeOut = setTimeout(function () {
            //             clearTimeout(state.videoClickTimeOut)
            //             state.videoClickTimeOut = null;
            //         }, 3000)
            //     } else {
            //         _dmTool.tip.show("您的操作太频繁,请稍后重试！")
            //         throw "您的操作太频繁,请稍后重试！"
            //     }
            // }

            // // 打开文件告知其他人
            // openFileSendToEveryOneWhileMediaSharing(meetingDatumId, 2)
            // // 暂存当前播放的id
            // dmMethod.sharerVideoId = meetingDatumId;
            //     dmMethod.htmlType = false;

            //     //此变量用来通知客户端播放的视频是否需要暂停等待js回调播放
            //     //用于解决流媒体同屏时播放视频时不同升降机打开播放器时间不同的问题
            //     //0代表不需要暂停等待,1代表需要等待
            //     var movieNeedAwait = 0;

            //     if (dmMethod.modeVC == 1) {
            //         //判断是同屏发起人
            //         //判断是被动打开视频
            //         if (FunctionButton.videoShareWaitStatus) {
            //             if (openType == 1 || dmMethod.isShare) {
            //                 movieNeedAwait = 1;
            //             }
            //         }

            //         if (dmMethod.isShare) {
            //             dmMethod.allvideoReadyStatus = false;
            //             dmMethod.fileMsg.fileIsBeShare = true;
            //             dmMethod.fileMsg.fileType = "video"

            //             var paramsObj = { "meetingDatumId": meetingDatumId };
            //             _commSocket.sendTo_Meeting_Users_Nodes("wiOpenMovie2", JSON.stringify(paramsObj), dmData.nowMeeting.meetingId, dmData.nowUser.allTopicUserIdExceptionMe.split(","), null, null);

            //         }
            //         //判断是大屏发起人
            //         if (dmMethod.bigScreenStatus == 1 && dmMethod.bigScreenSignal == 1) {
            //             dmMethod.allvideoReadyStatus = false;
            //             dmMethod.fileMsg.fileIsBeShare = true;
            //             dmMethod.fileMsg.fileType = "video";
            //             movieNeedAwait = 1;
            //             var paramsObj = { "str1": meetingDatumId, "str3": openType };
            //             _commSocket.sendTo_Meeting_Nodes_Users_VisitorUser_Client("bigScreenOpenMovie", JSON.stringify(paramsObj), dmData.nowMeeting.meetingId, null, null, null, [dmData.clientType.ELEVATOR_BIG_SCREEN]);

            //         }
            //     }
            //     dmMethod.fileMsg.fileType = 'video';
            //     dmMethod.fileMsg.fileOpenType = openType;
            //     // loadDiv('文件打开中,请稍等...',5);

            //     //日志记录参会人员播放视频 参照LogReadType.java枚举类型添加readType
            //     ___CCCO___.GetBusData().recordReadData(true, { "meetingDatumId": meetingDatumId, "userId": dmData.nowUser.userId, "readType": 3 }, function (that, signinData) { });

            //     // 如果是等待播放
            //     if (movieNeedAwait == 1 && dmMethod.isShare) {
            //         // 当前被同屏人数和视频准备就绪人数一致 并且没有上大屏
            //         if (mediaStreamOnlineMonitor.isReadyToPlay() && dmMethod.bigScreenStatus == 0) {
            //             console.log("等待播放下，只有我一台设备：movieNeedAwait = 0")
            //             movieNeedAwait = 0;
            //         }
            //     } else {

            //     }


            var fileConfig = {
                fileId: meetingDatumId,
                // movieNeedAwait: movieNeedAwait,
                openType: openType,
                // donotStopStream: dmMethod.donotStopStream
            };
            // console.log("正在打开文件", JSON.stringify(fileConfig));
            goClientFun('qOpenVideo', JSON.stringify(fileConfig));

        },

        // 关闭视频
        wiCloseMovie2: function () {
            // // 重置当前播放的视频id
            // dmMethod.sharerVideoId = 0;
            // // 视频信息清空
            // dmMethod.fileMsg.fileMsgClear();
            goClientFun('qCloseVideo');
        },

        // 获取当前视频播放的状态、播放进度、音量、
        wiGetMoiveProcessData: function () {
            goClientFun('qGetPlayerInfo');
        },

        // 设置当前的视频暂停状态、播放进度、音量、
        wiSetMoiveProcessData: function (_control) {
            goClientFun('qSetPlayerInfo', _control);
        }
    }
}

// 四分屏视频等自研控件
const movieFun = {
    get: {
    },
    set: {
        // 打开视频分屏播放器（自研）
        openMovie: function (_nowPath, _pathList) {
            goClientFun('qOpenMovie', _nowPath, JSON.stringify(_pathList));
        },
        // 关闭视频分屏播放器（自研）
        closeMovie: function () {
            goClientFun('qCloseMovie');
        }
    }
}

// 身份验证
const userCheck = {
    get: {
        // PIN码认证结果 message
        jsCheckKeyPin: function (_value) {
            // console.log("PIN码认证结果", _value)
            var keyVal = _value;
            var nextNum = 0;
            nextNum++;
            if (keyVal == "ok") {
                _dmTool.tip.show("PIN码认证成功！");
                // // websocket 建立链接
                // webkitLoad();
                // // ukey认证通过
                // console.log("执行龙脉PIN码认证结果verifyPinCode---次数", nextNum);

                // // 进入系统验证 在国产设备中 这个方法和上面的 dm.closeBox(); 会有异步执行的效果 很奇怪 所以加上了倒计时
                // // setTimeout(function(){
                // dmUi.entryVerification()
                // // },500)

            } else {
                _dmTool.tip.show("PIN码认证错误！");
            }

            // // 记录PIN码认证日志
            // var param = {
            //     "userName": dmData.nowUser.nickName,
            //     "userEncryptLevel": dmMethod.encryptLevel[dmData.nowUser.encryptLevel - 1],
            //     "meetingName": dmData.nowMeeting.meetingName,
            //     "meetingEncryptLevel": dmMethod.meetingEncryptLevel[dmData.nowMeeting.encryptLevel - 1],
            //     "describe": "PIN码",
            //     "keyVal": keyVal
            // }
            // ___CCCO___.GetBusData().setNumOrPasswordLog(param, function () { })
        },

        // 检测到Key拔出 message
        jsGetKeyOut: function () {
            // console.log("检测到Key拔出")
            // 拔出ukey后直接刷新客户端
            loadDiv(i18next.t("检测到USBKEY已拔出，请在60秒内重新插入！"))
            // dmMethod.serialTimeout = setTimeout(function () {
            //     dmLogic.refresh();
            // }, 60000);
        },

        // 表示key值进来了 message
        jsGetKeyIn: function (_value) {
            // console.log("表示key值进来了")

            var keyVal = _value;

            // dmMethod.serialNumberList = keyVal.split(",");
            // // 进行Key值认证
            // if (keyVal) {
            //     // clearTimeout(serialTimeout);
            //     // serialTimeout = null;
            //     // serialNumber = keyVal;
            //     ___CCCO___.GetBusData().validateKey({ "key": dmMethod.serialNumberList[0], "roomNo": dm.getUrlParam("RoomNo"), "mac": dm.getUrlParam("NodeMac") }, function (result) {
            //         if (result.code == 0) {

            //             // 验证成功
            //             closeLoadDiv();
            //             // 修改授权码
            //             // serialKeyStutus = 1;
            //             _dmTool.tip.show("验证成功！")

            //             if (dmMethod.serialTimeout) {
            //                 clearTimeout(dmMethod.serialTimeout)
            //                 dmMethod.serialTimeout = null;
            //             }
            //             if (dmMethod.judgeSeat) {

            //             } else {
            //                 // 验证成功直接进入
            //                 // $("#landBtn2").click()
            //             }
            //         } else {
            //             // 修改授权码
            //             // serialKeyStutus = 0;
            //             // 提示原因
            //             _dmTool.tip.show(result.msg)

            //             // 如果已进入系统
            //             if (dmMethod.judgeSeat) {
            //                 wiCloseAllFiles("uKey授权验证失败");
            //                 serialNumber = null;
            //                 $(".closeImg").hide();
            //                 if (_pageObj) {
            //                     $("#fileDivMenuDivBtn5").click();
            //                 }
            //                 // 验证成功

            //                 closeLoadDiv();
            //                 _dmTool.tip.show("检测到错误授权码，系统自动退出！")
            //                 refreshClose();
            //                 dmLogic.refresh();
            //             } else {
            //                 // 验证失败
            //                 loadDiv("授权验证失败,请插入usbkey", 30)
            //             }
            //         }
            //     })

            // }
        },

        // message
        fingerprintVerification: function (_value) {
            // console.log("指纹认证", _value)
            // // 是否已经进入系统
            // if (dmMethod.judgeSeat) {

            // } else {
            //     if (_value == "0") {
            //         _dmTool.tip.show("指纹认证通过。")
            //     } else {
            //         _dmTool.tip.show("指纹认证不匹配，请重试。")
            //     }
            // }
        },

        // usbkey插入，但是没有自动取值 message
        jsGetDiskIn: function () {
            // console.log("usbkey插入，但是没有自动取值")
            loadDiv(i18next.t("正在获取USBKEY……"));
        },

        // 读取Key值
        jsGetKeyValue: function (_value) {
            // console.log("读取Key值", _value)
            // dmMethod.serialNumberList = _value.split(",");

            // ___CCCO___.GetBusData().validateKey({ "key": dmMethod.serialNumberList[0], "roomNo": dm.getUrlParam("RoomNo"), "mac": dm.getUrlParam("NodeMac") }, function (result) {
            //     if (result.code == 0) {

            //         closeLoadDiv();
            //         _dmTool.tip.show("验证成功！")

            //     } else {

            //         closeLoadDiv();
            //         // 提示原因
            //         _dmTool.tip.show(result.msg)
            //         dm.openBox("key码验证失败,请重新刷新网页！", "<li onclick='javascript:location.reload();' class='i18n' data='SX'>刷新</li>", "DQWHYQSX");

            //         $(".boxDiv").css({ "height": "13rem", "top": "9%" })
            //     }
            // })
        }
    },
    set: {
        // PIN码认证
        UKeyCheck: function (params) {
            // console.log("UKeyCheck", params)
            sessionStorage.setItem("loginPwd", params);
            goClientFun('qCheckKeyPin', params);
            // var data = {"msg":"verifyPinCode","data":"ok"}
            // recvMessage(JSON.stringify(data))
        },
    }
}

// U盘相关
const usb = {
    get: {

        /**
         * 获取U盘数据
         * @param {json} _value 
         * Depth：层级 FileExt：文件后缀（文件夹为 ' ' ）FileName：文件名称 FilePath：文件路径（点击进入下一级是通过传 FilePath和Depth ,客户端方法 getUDiskByLevel( FilePath，Depth )），FileType：类型（2的文件，3是u盘，可能有多个u盘，1就是文件夹）
         * qGetDiskInfo（'/media/deskmedia/Kylin-Deskt,2'）('路径,层级')
         * 返回：{"data":[{"Depth":2,"FileExt":"","FileName":"dependPaperless","FilePath":"/media/deskmedia/Kylin-Deskt/dependPaperless","FileType":1}],"msg":"getUDiskByLevel"}
         * 文件夹为空时返回："{\"data\":[{\"CurtPath\":\"/media/deskmedia/U深度U盘/测试文件/空\",\"Depth\":4}],\"msg\":\"getUDiskByLevel\"}" }
         */
        jsGetDiskInfo: function (_value) {
            console.log("usb 获取U盘数据：", _value)
            // 原目录列表
            var orData = '';
            try {
                orData = JSON.parse(_value).data;
            } catch (e) {
                orData = _value.data;
            }
            // 解析后的目录列表
            var newData = [];
            // 目录
            var pUrl = '';
            // 盘符
            var diskName = '';
            if (orData.length > 0) {
                var nowLevel = orData[0].Depth;
                var pathArr = [];
                if (orData[0].FilePath) {
                    // 文件夹内有内容
                    pathArr = orData[0].FilePath.split("/");
                    for (var j = pathArr.length - nowLevel; j < pathArr.length - 1; j++) {
                        pUrl += pathArr[j];
                        if (j < pathArr.length - 2) {
                            pUrl += "/";
                        }
                    }
                    for (var j = 1; j < pathArr.length - nowLevel; j++) {
                        diskName += pathArr[j];
                        if (j < pathArr.length - nowLevel - 1) {
                            diskName += "/";
                        }
                    }
                }
                else if (orData[0].CurtPath) {
                    // 空文件夹
                    pathArr = orData[0].CurtPath.split("/");

                    for (var j = pathArr.length - nowLevel + 1; j < pathArr.length; j++) {
                        pUrl += pathArr[j];
                        if (j < pathArr.length - 1) {
                            pUrl += "/";
                        }
                    }
                    for (var j = 1; j < pathArr.length - nowLevel + 1; j++) {
                        diskName += pathArr[j];
                        if (j < pathArr.length - nowLevel) {
                            diskName += "/";
                        }
                    }
                }

                if (orData[0].FilePath) {
                    for (var i = 0; i < orData.length; i++) {
                        newData.push({
                            title: orData[i].FileName,
                            time: orData[i].FileTime,
                            size: orData[i].FileSize,
                            ext: orData[i].FileType != 2 ? "fold" : orData[i].FileExt,
                            // 原地址 客户端调用
                            orPath: orData[i].FilePath,
                            // 页面地址属性 用于各种路径判断等
                            path: pUrl != '' ? (pUrl + "/" + orData[i].FileName) : orData[i].FileName
                        })
                    }
                }
            }

            if (pUrl == '') {
                pUrl = "null";
            }
            _dmClient.get.openfilelist(diskName, pUrl, newData);
        },
        // 检测到U盘插入
        jsGetDiskIn: function () {
            _dmClient.get.insertUsb();
        },
        // 检测到U盘拔出
        jsGetDiskOut: function () {
            _dmClient.get.pullUsb();
        },
        // U盘上传文件进度
        jsGetDiskUploadProgress: function (data) {
            console.log("usb 进度 setUploadUsbFileUIParam 待验证！！！", data);
            _dmClient.get.setUploadUsbFileUIParam(data);
        },

    },
    set: {

        /**
         * 获取U盘数据列表,空值时,用于判断是否有U盘
         * @param {*} _const 国产化按层级获取，路径+层级
         */
        usbReadFileList: function (_const) {
            console.log("usb 获取数据", _const);
            goClientFun('qGetDiskInfo', _const);
        },

        /**
         * 上传U盘指定的文件
         * @param {*} topicId 议题ID
         * @param {*} filesPath 文件集合,id、path
         * @param {*} bool 是否使用多线程
         */
        usbUploadFiles: function (topicId, filesPath, bool) {
            console.log("usb 上传文件 qUploadFile 待验证！！！", topicId, filesPath, bool);
            if (state.isWeb) {
                goClientFun('qUploadFile', JSON.stringify({
                    topicId: topicId,
                    files: filesPath,
                    isMulti: bool
                }));
            }
            else {
                goClientFun('qUploadFile', topicId, JSON.stringify(filesPath), bool);
            }
        },

        // 获取支持的上传文件类型
        updateRules: function (exts) {
            console.log("usb 文件格式限制 qSetUploadRules 待验证！！！", exts);
            // goClientFun('qSetUploadRules', [exts]);
        }
    }
}

// 显示遮罩提示
var timeOutLoad;
function loadDiv(t, s) {

    var sec = "";
    if (s != "" && s != undefined) {
        sec = s * 1000;
    }

    if (t == "" || t == undefined) {
        t = i18next.t("加载中...")
    }

    _dmTool.loadTip.show(i18next.t(t));

    clearTimeout(timeOutLoad);
    if (sec != "") {
        timeOutLoad = setTimeout(function () {
            closeLoadDiv();
        }, sec);
    }

}

// 隐藏遮罩提示
function closeLoadDiv() {
    clearTimeout(timeOutLoad);
    _dmTool.loadTip.hide();
}

// 合并对象
function objAssign(_obj) {
    var _obj = _obj || [];
    _obj.forEach(item => {
        Object.assign(msgutilsFun.get, item.get);
        Object.assign(msgutilsFun.set, item.set);
    })
}
objAssign([dataSave, file, fileEncrypt, share, videoFun, movieFun, userCheck, usb]);

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmClient = objectArg.dmClient;
    });
})

window.dmAppGet = msgutilsFun.get;
window.dmAppSet = msgutilsFun.set;