/**
 * 大屏授权、进入、会议确认业务 
 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 存储数据 */
const state = {
    // 是否进入系统
    judgeSeat: false
}

/** 业务 接口调用、方法跳转页面等 */
const logic = {

    /** 初次进行登录流程 */
    init: function (e) {

        // 没有授权到会议室时调转到显示提示页
        if (_dmApi.node.roomNos.length == 0) {
            dm.showModule("WHY");
            return
        }

        /** 获取当前终端所有的正在进行中的会议 */
        logic.getMeetingListInfoFunCcco();
    },

    /** 
     * 获取当前终端终端所有的正在进行中的会议 
     * e 是否前往会议选择页
    */
    getMeetingListInfoFunCcco: function () {

        //获取终端关联会议室正在进行的会议
        _dmApi.node.getProgressMeetings().then(() => {

            /** 当前没有可以参加的会议 */
            if (_dmApi.meetings.length == 0) {
                _dmTool.tip.show("当前无进行中的会议！");
            }
            logic.getMeetDataCon(_dmApi.meetings)
        });
    },

    /** 获取会议数据后处理 */
    getMeetDataCon: function (data) {
        /** 当前主题的logo */
        dm.configData.logo = "";
        dm.configData.bg = "";
        if (_dmApi.config.tenantSystem.TENANT_LOGO_CONFIG) {
            dm.configData.logo = dmRootPath.rootPath + _dmApi.config.tenantSystem.TENANT_LOGO_CONFIG;
        }
        if (_dmApi.config.tenantSystem.APP_LAUNCH_BACKGROUND_IMG) {
            dm.configData.bg = dmRootPath.rootPath + _dmApi.config.tenantSystem.APP_LAUNCH_BACKGROUND_IMG;
        }
        /** 主题更新 */
        dm.themeFun();

        /** 会议列表赋值 */
        _dmStore.meeting.meetingList = data;

        /** 当前有会议进行中 */
        if (data.length >= 1) {
            /** 根据会议获取会议中的人员*/
            logic.detailFunCcco(data[0]);
        } else {
            /** 无会议，显示提示页 */
            dm.showModule("WHY");
        }
    },

    /** 确认会议 获取会议详情 */
    detailFunCcco(_meeting_obj) {
        /** 确认操作的会议 */
        _meeting_obj.getDetail().then(() => {

            // 会议是否为有安全要求的会议
            dm.isEncrypt = _meeting_obj.config.DATUM_ENCRYPT_CONFIG?.enable;
            if (dm.isEncrypt) {


                // 加解密方案 全局解密/随开随解、关闭时删除 1 使用时解密，2 下载时解密
                dm.sysEncrypt = _meeting_obj.config.DATUM_ENCRYPT_CONFIG?.decryptScheme == 2;

                // 会议的安全要求参数
                let encryptConfig = {
                    headSize: _meeting_obj.config.DATUM_ENCRYPT_CONFIG.headSize,
                    bodySize: _meeting_obj.config.DATUM_ENCRYPT_CONFIG.bodySize,
                    allEncryptSize: _meeting_obj.config.DATUM_ENCRYPT_CONFIG.allEncryptSize
                }
                // 设置会议的编解码参数
                _dmClient.set.setDecryptConfig(encryptConfig);
            }

            // 客户端文件下载本地路径
            if (_dmTool.equipmentType.sysType == 'gc' || _dmTool.equipmentType.sysType == 'winqt') {
                _dmClient.set.getOfflinePath();
            }
            else {
                _dmClient.set.getOfflinePath(function (_data) {
                    dm.clientPathData = {
                        path: _data.path || _data,
                        tempPath: _data.tempPath || _data
                    }
                    dm.clientPath = dm.isEncrypt ? dm.clientPathData.tempPath : dm.clientPathData.path;
                    console.log("客户端地址：", dm.clientPath)
                })
            }

            /** 获取会议对应会议室相关参数 */
            _meeting_obj.getRoomForNode().then((_room_obj) => {
                if (_room_obj) {
                    dm.meetRoomDeploy = _room_obj.config;
                }
            });

            /** 根据会议获取会议中的人员 */
            /** 当前正在进行中的会议 */
            _dmStore.meeting.nowmeeting = _meeting_obj;

            console.log("确认会议后，第二次websocket连接")
            _dmWebsocket.webkitLoad(null);

            /** 确认主题相关参数 */
            {
                /** 赋予当前主题 */
                dm.sysTheme = _dmStore.meeting.nowmeeting.config.THEME_ELEVATOR || "artblue";
                switch (dm.sysTheme) {
                    case "b":
                        dm.sysTheme = "artblue";
                        break;

                    case "r":
                        dm.sysTheme = "red";
                        break;

                    default:
                        break;
                }
                if (!["artblue", "red", "black"].includes(dm.sysTheme)) {
                    dm.sysTheme = "artblue";
                }
                /** 根据后台设置的的主题判断是否获取自定义的内容 */
                dm.sysThemeCustom = _dmStore.meeting.nowmeeting.sysThemeCustom || false;
                /** 主题更新 */
                dm.themeFun();

                // 通知客户端更新主题
                _dmClient.set.setTheme(dm.sysTheme)
            }

            _dmTool.loadTip.hide();

            dm.showModule("HYBT");

            /** 与客户端进行交互初始化 */
            _dmStore.login.clientInit();

            // 会议是否加密
            if (dm.isEncrypt) {
                // 向客户端发送解密方案
                var _sysEncrypt = dm.sysEncrypt ? _dmStore.decrypt.EncryptEnum.Global : _dmStore.decrypt.EncryptEnum.Temp;
                _dmClient.set.setDecryptStatus(_sysEncrypt);
            }

            // 取当前进行中的会议，如果为会议最小单位，取第一个议题
            // _dmStore.meeting.nowmeeting.getProgressTopic().then((_topic_data) => {
            //     _dmStore.topic.nowTopic = _topic_data;
            // })

            // 修改进入系统状态
            state.judgeSeat = true;

            setTimeout(function () {
                /** 进入时询问协同状态（是否有人在协同） */
                _dmStore.share.send.enquireShareStatus();
            }, 1000);

        });
    },

    /** 与客户端进行开始的交互 初始化客户端 以及获取文件时客户端下载 客户端的webscoket连接 */
    clientInit() {
        console.log("初始化客户端")

        /** 客户端初始化 */
        _dmClient.set.initSystem();
        /** 客户端数据文件初始化标识 */
        _dmClient.set.initMeeting(_dmStore.meeting.nowmeeting.id);

        /** websocket连接 */
        _dmWebsocket.webkitLoad(null);

        /** 获取会议议题 人员数据 以及投票内容等数据 */
        logic.getoffLineDataCcco();

        /** 传递websocket注册信息 */
        var jsonStr = {
            meetingId: _dmStore.meeting.nowmeeting.id,
            roomNo: _dmStore.meeting.nowmeeting.roomNos,
            topicUserId: _dmApi.user.id,
            nodeId: _dmApi.node.id,
            websocketUrl: _dmApi.config.system.websocket,
            clientType: _dmApi.node.nodeType,
        };
        _dmClient.set.setWebsocket(jsonStr);

    },

    /** 获取会议议题 议题人员的数据 */
    getoffLineDataCcco() {
        // 清除原来下载
        _dmStore.downfile.clear();

        var getTopicsDownFile = function () {
            return _dmStore.meeting.nowmeeting.getTopics().then(() => {

                return _dmStore.meeting.nowmeeting.datumListCount().then((_count) => {
                    // 重置下载失败文件id
                    _dmStore.downfile.failIds = [];
                    _dmStore.downfile.downloadRecord = new Map();
                    // 更新要下载的总数
                    _dmStore.downfile.fileSum = _count;

                    return Promise.all(_dmStore.meeting.nowmeeting.topics.map(async (__topic) => {

                        /** 判断当前是会议模式还是议题模式 议题模式获取对应的状态 */
                        if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "topic") {
                            let topicStatus = _dmStore.topic.getTopicStatusTag(__topic.status);
                            __topic.topicType = topicStatus.statusT;
                        }

                        // 遍历文件
                        await __topic.getDatums().then(() => {
                            /** 离线文件信息 */
                            var offlineFileDataArray = [];
                            __topic.datums.forEach(__datum_obj => {

                                // 标记文件标识
                                __datum_obj.fuid = __datum_obj.id + "_ ";

                                // jpg或png且大小大于20，路径换成dzi
                                // if (((__datum_obj.ext == "jpg" || __datum_obj.ext == "png") && __datum_obj.size > 20)) {
                                //     var fileUrl = __datum_obj.realPath.split(__datum_obj.ext.toLowerCase())
                                //     __datum_obj.realPath = fileUrl.join("dzi")
                                // }

                                // 组装要下载的文件
                                let offlineFile = _dmStore.file.downloadSingFile(__topic.id, __datum_obj);
                                if (offlineFile) {
                                    offlineFileDataArray.push(offlineFile);
                                }
                            });
                            // 下载文件
                            if (offlineFileDataArray.length > 0) {
                                console.log(__topic.title)
                                _dmStore.downfile.clientDownloadFile(offlineFileDataArray);
                            }
                        })
                    }));
                })
            }).catch(function (_error) {
                return _error;
            });
        }
        // 取议题、文件
        getTopicsDownFile().then(() => {

            // 更新要下载的文件总数
            _dmStore.downfile.updateFileNum();

            /** 获取会议室下所有会议并且赋予内容 */
            _dmStore.meeting.meetingAllFunCcco()

            /** 获取投票数据并且赋予内容 */
            _dmStore.vote.voteAllFunCcco()

            /** 获取当前会议人员 */
            _dmStore.user.getMeetUserSCcco()
        })

    },

    // 用户退出APP、或退出会议，取消互动状态，取消同屏等功能的发起
    cancelUserAction() {

        // 清空所有状态
        _dmStore.share.clearShareType();

        /** 关闭客户端相关功能 */
        _dmClient.set.closeAll();
        _dmClient.set.closeOsk();

    },

    // 停止文件下载，初始化会议相关
    initMeetingFun: function () {
        // 重置已下载的状态
        if (_dmStore.meeting.nowmeeting.topics) {
            _dmStore.meeting.nowmeeting.topics.forEach(_topic_data => {
                _topic_data.datums.forEach(__datum_obj => {
                    __datum_obj.downloadStatus = 'noload';
                })
            })
        }

        _dmClient.set.closeAll();

        // 停止下载文件
        _dmStore.downfile.stopDownloadFile();

        // 删除下载的文件
        if (_dmStore.meeting.nowmeeting && _dmStore.meeting.nowmeeting.id) {
            _dmClient.set.deleteDirectory("/" + _dmStore.meeting.nowmeeting.id + "/");
        }
    },

    // 退出主页面，相关初始化
    exitMainPageSetup: function () {

        // 会议是否涉及加密
        if (dm.isEncrypt) {
            // 向客户端发送解密临时文件清除方法
            _dmClient.set.setDecryptStatus(_dmStore.decrypt.Clear);
        }

        // 退出交互及客户端操作
        logic.cancelUserAction();
        // 退出时关闭所有文件
        if (_dmStore.file && _dmStore.file.closeFile) {
            _dmStore.file.closeFile([])
        }

        // 隐藏其他文件
        if (_dmStore.file.hideAllFile) {
            _dmStore.file.hideAllFile();
        }
        // 关闭原文件
        _dmClient.set.wiCloseAllFiles();
    },
};

/** 通信 websocket */
const socket = {
    listen: function () {
        /** 开始会议 */
        _dmWebsocket.on("meetingStart", function (_wsData) {
            /** 获取当前终端所有的正在进行中的会议 */
            logic.getMeetingListInfoFunCcco();
        });
        /** 结束会议 */
        _dmWebsocket.on("meetingStop", function (_wsData) {
            logic.getMeetingListInfoFunCcco();
            logic.initMeetingFun();
            // 初始化客户端相关
            logic.exitMainPageSetup();
        });

        /* 会议刷新 */
        _dmWebsocket.on("meetingReload", function (_wsData) {
            logic.getMeetingListInfoFunCcco();
        });
    },
    send: {
    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        socket.listen();
    });
});

export default Object.assign(state, logic, socket);