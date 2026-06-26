/**
 * 终端授权、登录、会议及用户确认业务
 * 是否在权限认证登录，通过后台参数决定
 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 存储数据 */
const state = {
    /** 登录页当前位置，账号登录login||用户选择user||会议选择meeting||预开始ready||对号入座into||无会议页面loadReady */
    loginView: "",
    /** 是否进入系统 */
    judgeSeat: false,
    /** 是否显示拖拽条  已登录人员返回切换 */
    dragShow: false,

    /** 用户记录当前登录页，处理顶人命令冲突 */
    loginPage: {
        login: { name: "账号登录", value: 'ZHDL' },
        user: { name: "选择用户", value: 'XZRY' },
        meeting: { name: "选择会议", value: 'XZHY' },
        ready: { name: "欢迎页", value: 'HYY' },
        noMeeting: { name: "无会议页面", value: 'WHY' },
        into: { name: "进入系统页面", value: 'JRXT' },
    },

    // 上一次入座的会议id、用户id，用于判断断电、重启时，是否需要清除文件
    historyInfo: {
        meetingId: "",
        userId: ""
    }
}

/** 业务 接口调用、方法跳转页面等 */
const logic = {

    /** 初次进行登录流程 */
    init: function (e) {

        // 检查终端是否绑定了用户
        _dmApi.node.checkUser().then((_bind_user) => {
            try {
                _bind_user = JSON.parse(_bind_user);
            } catch (error) {

            }
            // 判断用户绑定 是入座还是账号等方式登录，账号等方式登录的认为终端是私有的，走单独的个人用户模式
            if (_bind_user && _bind_user.loginType && _bind_user.loginType != _dmApi.config.enums.loginType.seating) {
                // 用户对象重新绑定人员信息
                _dmApi.node.bindLoginUser(_bind_user);

                /** 获取当前用户的所有会议 */
                _dmStore.meeting.meetingAllFunCcco(function () {

                    /** 当前没有可以参加的会议 */
                    if (_dmApi.meetings.length == 0) {
                        _dmTool.tip.show("您没有参加过任何会议！");
                    }
                    _dmStore.login.getMeetDataCon(_dmApi.meetings, true);
                }, { pageNo: 1, pageSize: 12 });
            }
            else {

                // 没有授权到会议室时调转到显示提示页
                if (_dmApi.node.roomNos.length == 0) {
                    dm.showModule("WHY");
                    return
                }

                // 断电重启时，需要判断断电前的会议、用户和本次查看会议和用户是否有变化，不同时，需要删除历史下载的文件                
                var historyInfoFun = function () {
                    return new Promise((res, rej) => {
                        if (dm.isInClient) {
                            _dmClient.set.getData("nowmeetingId", function (result) {
                                if (result && result.meetingId) {
                                    state.historyInfo.meetingId = result.meetingId;
                                    if (_bind_user && _bind_user.id) {
                                        state.historyInfo.userId = _bind_user.id;
                                    }
                                }
                                res();
                            })
                        }
                        else {
                            res();
                        }
                    })
                }
                historyInfoFun().then(() => {
                    console.log("上一次用户:" + state.historyInfo.userId + ",查看的会议:" + state.historyInfo.meetingId)
                    /** 获取当前终端所有的正在进行中的会议 */
                    logic.getMeetingListInfoFunCcco(e);
                })
            }

            if (_bind_user && _bind_user.id && dm.isOnline) {
                // 之前登录之后 无此人员退出到登录页面
                _dmApi.user.getUserInfo(false, _bind_user.id).then((res) => {
                    if (res.code == 1) {
                        logic.userExitYesFun(true);
                        _dmTool.tip.show(res.data.msg);
                    }
                })
            }
        });
    },

    /** 
     * 获取当前终端终端所有的正在进行中的会议 
     * e 是否前往会议选择页
    */
    getMeetingListInfoFunCcco: function (e) {
        //获取终端关联会议室正在进行的会议
        _dmApi.node.getProgressMeetings().then(() => {

            /** 当前没有可以参加的会议 */
            if (_dmApi.meetings.length == 0) {
                _dmTool.tip.show("当前无进行中的会议！");
            }
            logic.getMeetDataCon(_dmApi.meetings, e)
        });
    },

    /** 获取会议数据后处理,e是否前往会议选择页 */
    getMeetDataCon: function (data, e) {
        dm.configData.logo = "";
        dm.configData.bg = "";
        /** 当前主题的logo */
        if (_dmApi.config.tenantSystem.TENANT_LOGO_CONFIG) {
            dm.configData.logo = dmRootPath.rootPath + _dmApi.config.tenantSystem.TENANT_LOGO_CONFIG;
        }
        if (_dmApi.config.tenantSystem.APP_LAUNCH_BACKGROUND_IMG) {
            dm.configData.bg = dmRootPath.rootPath + _dmApi.config.tenantSystem.APP_LAUNCH_BACKGROUND_IMG;
        }
        /** 主题更新 */
        dm.themeFun();

        console.log("有" + data.length + "个会议可操作！");

        /** 会议列表赋值 */
        _dmStore.meeting.meetingList = data;

        // 参加的进行中会议个数
        var progressList = [];
        _dmStore.meeting.meetingList.map((item) => {
            if (item.status == dm.sysEnum.meetingStatus.progress) {
                progressList.push(item);
            }
        })

        /** 只有一个进行中的会议 */
        if (progressList.length == 1 && _dmApi.user.loginType == _dmApi.config.enums.loginType.seating) {
            /** 根据会议获取会议中的人员*/
            logic.detailFunCcco(progressList[0]);
            return
        }

        // 通过返回、登录等方式，前往会议选择页面
        if (e && data.length != 0) {

            if (dm.isInClient) {
                /** 取客户端的数据 */
                _dmClient.set.getData("nowmeetingId", function (result) {
                    if (result && result.meetingId) {
                        console.log("获取到用户之前访问会议id，" + result.meetingId);
                        var _meeting_obj_temp = null;
                        for (var i = 0; i < _dmStore.meeting.meetingList.length; i++) {
                            if (_dmStore.meeting.meetingList[i].id == result.meetingId) {
                                _meeting_obj_temp = _dmStore.meeting.meetingList[i];
                            }
                        }
                        if (_meeting_obj_temp) {
                            /** 根据会议获取会议中的人员*/
                            logic.detailFunCcco(_meeting_obj_temp);
                        }
                        else {
                            // 存储的会议id未在会议列表集合中
                            dm.showModule("XZHY");
                        }
                    }
                    else {
                        // 未获取到之前存储的会议id
                        /** 主动前往会议选择页 */
                        dm.showModule("XZHY");
                    }
                });
            }
            else {
                /** 主动前往会议选择页 */
                dm.showModule("XZHY");
            }
        }
        else {
            /** 当前只有一个会议 */
            if (data.length == 1) {
                /** 根据会议获取会议中的人员*/
                logic.detailFunCcco(data[0]);
            } else if (data.length == 0) {
                /** 无会议，显示提示页 */
                dm.showModule("WHY");
            } else {
                dm.showModule("XZHY");
            }
        }
    },

    /** 确认会议 获取会议详情 */
    detailFunCcco(_meeting_obj) {
        /** 确认操作的会议 */
        _meeting_obj.getDetail().then((res) => {

            // 会议是否有安全要求会议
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


            // 判断当前会议是否开启密级和当前会议是否有密级
            dm.showSecretView(res.data.encryptLevel);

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

            /** 获取终端信息详情 */
            _dmApi.node.detail();

            /** 获取会议对应会议室相关参数 */
            // _meeting_obj.getRoomForNode().then((_room_obj) => {
            //     if (_room_obj) {
            //         dm.meetRoomDeploy = _room_obj.config;
            //     }
            // });
            _dmStore.share.bigscreenIds = [];
            // 取会议室下终端信息
            _meeting_obj.roomNos.forEach((roomItem, index) => {
                _dmApi.config.getRoomNodes(roomItem).then(nodeList => {

                    // 取会议室下的终端列表
                    _dmApi.config.rooms.map(item => {
                        if (item.roomNo == roomItem) {
                            item.nodes = nodeList;
                        }
                    })
                    // 取会议室下所有大屏端
                    for (var i = 0; i < nodeList.length; i++) {
                        if (nodeList[i].nodeType == dm.sysEnum.nodeType.bigScreen) {
                            _dmStore.share.bigscreenIds.push({
                                id: nodeList[i].id,
                                mac: nodeList[i].mac,
                                // 大屏名
                                nodeNo: nodeList[i].nodeNo,
                                // 所在会议室名称
                                roomName: _meeting_obj.roomNames[index]
                            });
                        }
                    }
                })
            });

            /** 根据会议获取会议中的人员 */
            /** 当前正在进行中的会议 */
            _dmStore.meeting.nowmeeting = _meeting_obj;

            // 遍历会议室下的外部信号 
            _dmStore.share.signalList = [];
            if (_dmStore.meeting.nowmeeting.roomNos.length > 0) {
                for (var i = 0; i < _dmStore.meeting.nowmeeting.roomNos.length; i++) {
                    for (var j = 0; j < _dmApi.config.rooms.length; j++) {
                        if (_dmStore.meeting.nowmeeting.roomNos[i] == _dmApi.config.rooms[j].roomNo) {
                            if (_dmApi.config.rooms[j].config.REMOTE_SIGNAL) {
                                _dmStore.share.signalList.push({
                                    roomName: _dmApi.config.rooms[j].name,
                                    remote: _dmApi.config.rooms[j].config.REMOTE_SIGNAL,
                                })
                            }
                        }
                    }
                }
            }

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

            // 非入座方式，即账号登录
            if (_dmApi.user.loginType && _dmApi.user.loginType != dm.sysEnum.loginType.seating) {
                logic.userSeatFun(_dmApi.user.id, _meeting_obj);
            }
            else {
                // 获取会议中该终端入座的用户
                _meeting_obj.getUserForNode().then((_seat_user) => {
                    if (_seat_user) {
                        //表示当前用户是通过入座方式参加会议
                        _seat_user.loginType = dm.sysEnum.loginType.seating;

                        logic.userSeatYesFun(_meeting_obj);
                    }
                    else {
                        /** 设备没有在当前会议中入座人员 */

                        /** 获取当前会议中的所有人员 */
                        _dmStore.user.getMeetUserSCcco(function () {
                            /** 初始化,前往选择人员页面 */
                            dm.showModule("XZRY");
                        });
                    }
                });
            }

            // 设备电子围栏以及wifi白名单
            if (window.dmPadControl) {
                window.dmPadControl.hmRoomSettingUtil.loadRoomSetting()
            }
        });
    },

    // 人员入座接口提交
    userSeatFun: function (_userId, _meeting_obj) {
        _dmApi.node.seatUser(false, _userId, _meeting_obj.id).then((res) => {
            if (res.code == 0) {
                logic.userSeatYesFun(_meeting_obj);
            }
            else {
                _dmTool.tip.show(res.msg);
            }
        });
    },
    // 人员入座绑定
    userSeatYesFun: function (_meeting_obj, callBack) {
        // 非入座模式下，当前查看会议和历史查看的会议不是同一个会议不是同一个人时，删除会议文件（主要是处理非正常退出，如会议进行中，直接断电等情况）
        if (_dmApi.user.loginType && _dmApi.user.loginType == dm.sysEnum.loginType.seating && (state.historyInfo.meetingId != _dmStore.meeting.nowmeeting.id || state.historyInfo.userId != _dmApi.user.id)) {

            console.log("清除历史文件数据，" + (state.historyInfo.meetingId != _dmStore.meeting.nowmeeting.id ? "会议不同" : "用户不同"))

            state.historyInfo.meetingId = "";
            state.historyInfo.userId = "";
            
            _dmClient.set.closeAll();
            // 停止下载文件
            _dmStore.downfile.stopDownloadFile();
            // 删除所有已下载的文件
            _dmClient.set.deleteDirectory("/");
        }

        // 绑定
        _dmApi.node.bindUser(_dmApi.user);

        // 确认进入会议后，存储当前查看的会议id，用户离线查看时，重新进入时，判断会议是否自动进入
        if (dm.isInClient) {
            /** 把服务器的数据储存到客户端 */
            _dmClient.set.setData("nowmeetingId", { meetingId: _dmStore.meeting.nowmeeting.id }, function () {
                console.log("确认存储当前会议id");
                if (callBack) {
                    callBack();
                }
            });
        }
        

        /** 与客户端进行交互初始化 */
        _dmStore.login.clientInit()


        // 设备管控
        logic.mdmSet();

        // 是否开启电子围栏
        if (_dmStore.meeting.nowmeeting.config.ENABLE_ELECTRONIC_FENCE > 0) {
            // WIFI_WHITE_LIST(null, "WiFi白名单", String.class),
            // ELECTRONIC_FENCE_LIST(null, "电子围栏配置", String.class),
            // ELECTRONIC_FENCE_VERSION(null, "电子围栏版本配置", String.class),
            // _dmTool.tip.show("电子围栏限制已开启，暂未实现");
        }
        else {
            // 停止电子围栏扫描
            _dmClient.set.bluetoothStopScan();
        }

        // 刷新前屏图片
        _dmClient.set.refreshFront();

        _dmTool.loadTip.hide();

        // 如果有U盘插入，提前获取数据
        dm.getModule("USB").then((moduleObj) => {
            if (!moduleObj) return;
            if (moduleObj.hasUsb || _dmTool.equipmentType.sysType == "gc") {
                /** 触发获取数据 */
                _dmClient.set.getUsbData("null,1");
            }
        })

        logic.setUserMenu(_meeting_obj);

        setTimeout(() => {
            // 进行记录日志
            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.other,
                "logLevel": _dmApi.config.enums.logLevelType?.info,
                "logTitle": "登录",
                "logMemo": _dmApi.user.nickname + "进入" + _dmStore.meeting.nowmeeting.meetingName + "会议登录",
                "sourceModule": "MENU-CHRY",
            })
        }, 2000);

        if (_dmApi.user.id) {
            var sendData = {};
            sendData.userIds = [];
            sendData.userIds.push(_dmApi.user.id);
            sendData.meetingId = _dmStore.meeting.nowmeeting.id;
            sendData.nodeId = _dmApi.node.id;
            sendData.isReplace = true;

            socket.send.sendUserLeave(encodeURI(JSON.stringify(sendData)), sendData.meetingId, sendData.userIds);
        }
    },


    isEmptyObject(obj) {
        return Object.getOwnPropertyNames(obj).length === 0;
    },

    // 用户进入主页面
    userIntoHome: function () {

        /** 进入系统 */
        _dmStore.login.judgeSeat = true;
        _dmTool.progressBar.status = false;
        _dmTool.progressBar.hide();
        // 进入系统进行记录日志
        _dmApi.user.setUploadLog({
            "logEvent": _dmApi.config.enums.logEventType?.other,
            "logLevel": _dmApi.config.enums.logLevelType?.info,
            "logTitle": "进入系统",
            "logMemo": _dmApi.user.nickname + "进入" + _dmStore.meeting.nowmeeting.meetingName + "会议",
            "sourceModule": "MENU-CHRY",
        })

        dm.lanStatusView();
        // 是否有单机配置
        if (dm.isDemo) {
            _dmStore.demo.getConfig().then((_isFinish) => {
                if (!_isFinish || logic.isEmptyObject(_isFinish)) {
                    // 没有被设置过，初始化
                    _dmStore.demo.init();
                }
            })
        }

        // 会议是否加密
        if (dm.isEncrypt) {
            // 向客户端发送解密方案
            var _sysEncrypt = dm.sysEncrypt ? _dmStore.decrypt.EncryptEnum.Global : _dmStore.decrypt.EncryptEnum.Temp;
            _dmClient.set.setDecryptStatus(_sysEncrypt);
        }

        {
            // 是否有大屏，是否显示上大屏按钮
            if (_dmStore.share.bigscreenIds.length > 0) {
                _dmTool.topMenu.hasBigscreen = true;
            }
            else {
                _dmTool.topMenu.hasBigscreen = false;
            }
            // 是否有外部信号，是否显示外部信号按钮
            if (_dmStore.share.signalList.length > 0) {
                _dmTool.topMenu.hasVideo = true;
            }
            else {
                _dmTool.topMenu.hasVideo = false;
            }
            _dmTool.topMenu.setBtnRemoveLogic();
        }

        setTimeout(function () {
            /** 进入时询问协同状态（是否有人在同屏、协同、上大屏等，并告知自己的状态） */
            // 参会端进入系统后发送询问命令，告知其他终端当前终端信息，回收同屏、协同、上大屏的信息
            _dmStore.share.send.enquireShareStatus();

            if (dm.isOnline) {
                // 检测是否有需要保存的批注数据
                _dmStore.tempStorage.tipBox();
            }
        }, 1000)

        dm.showModule("ZCD");
        // 无电子白板批注数据时请求并下载
        if (_dmApi.user.whiteBoardImgList && _dmApi.user.whiteBoardImgList.length == 0) {
            _dmStore.file.setUserImgDownload(true, false, false);
        }
        // 无大图批注数据时请求并下载
        if (_dmApi.user.bigImgList && _dmApi.user.bigImgList.length == 0) {
            _dmStore.file.setUserImgDownload(false, true, false);
        }
    },

    /** 用户注销离座 二次确认提示框 */
    userExitFun: function (e) {

        

        _dmTool.alertBox.show({
            type: "warning",
            txt: i18next.t("确认进行退出操作？"),
            btn: [{
                t: "取消"
            },
            {
                t: "确认",
                style: "warning",
                fun: function () {
                    logic.userExitYesFun(e);
                }
            }],
            isClose: true
        });
    },
    // 切换角色，隐藏文件弹框等  isSwitchRole: 是否切换角色退出到登录页面
    changeRoleHideFile(isSwitchRole) {
        if (!isSwitchRole) {
            _dmStore.login.judgeSeat = false;
            dm.clearPageUrl();
        }
        // 退出时关闭所有文件
        if (_dmStore.file && _dmStore.file.closeFile) {
            _dmStore.file.closeFile([])
        }

        // 关闭原文件
        _dmClient.set.wiCloseAllFiles();

        // 隐藏其他文件
        if (_dmStore.file.hideAllFile) {
            _dmStore.file.hideAllFile();
        }
        // 隐藏文件下载进度条
        _dmTool.progressBar.hide();

        // 关闭用户弹框类模块
        logic.closeUserModuleBox();

        if (isSwitchRole) {
            // 更改人员角色，不重新进行入座
            logic.setIsChangeRole(isSwitchRole, _dmStore.user);
            return
        }

        _dmApi.node.seatUser(false, _dmApi.user.id, _dmStore.meeting.nowmeeting.id).then((res) => {
            if (res.code == 0) {
                logic.setIsChangeRole(isSwitchRole, _dmStore.user);
            }
            else {
                _dmTool.tip.show(res.msg);
            }
        });
    },

    // 设置用户是否更改角色
    setIsChangeRole(isSwitchRole) {
        logic.setUserMenu(_dmStore.meeting.nowmeeting, function () {
            if (isSwitchRole && _dmStore.user.beforeIsHost == _dmStore.user.isHost) {
                return
            }

            dm.showModule("JRXT");
            _dmTool.tipInfo.show("info", i18next.t("用户角色更换"));

            dm.getModule("JRXT").then((moduleObj) => {
                if (!moduleObj) return;
                moduleObj.bindHandFun();
                _dmTool.progressBar.isHideIntoBar = false;
            })
        });
    },
    // 用户菜单权限
    setUserMenu(_meeting_obj, callBack) {

        _dmStore.user.hosterIds = [];
        // 取当前进行中的会议，如果为会议最小单位，取第一个议题
        _dmStore.meeting.nowmeeting.getProgressTopic().then((_topic_data) => {
            _dmStore.topic.nowTopic = _topic_data;

            // 取会议主持人id集合
            _topic_data.getHosterIds().then((hosterIds) => {
                _dmStore.user.hosterIds = hosterIds;
            })
        })

        {
            // 议题模式下设置之前是否是主持人
            _dmStore.user.beforeIsHost = JSON.parse(JSON.stringify(_dmStore.user.isHost));
            // 获取当前用户的参会权限
            _dmStore.user.isHost = false;

            _dmApi.config.getUserPermiss(_dmApi.user.participateRole.id).then((__permiss_data) => {
                var menus = __permiss_data
                _dmApi.user.participateRole.menus = menus.menus

                _dmApi.user.participateRole.permiss = menus.permissions;

                console.log(menus, 1111)

                if (_dmApi.user.participateRole.permiss.indexOf("P_AdminMenu_Use") > -1) {
                    _dmStore.user.isHost = true;
                }

                menus.menus.map((item, index) => {
                    var menuCon = []
                    var addMenu = []
                    if (item.permission == "HOMES") {           // 主菜单
                        menuCon = dm.homeMenu
                    } else if (item.permission == "MENU") {      // 菜单页
                        menuCon = dm.subMenu
                    } else if (item.permission == "P_AdminMenu_Use") {      // 主持人额外显示菜单
                        menuCon = dm.hostMenu
                    } else if (item.permission == "TASKBAR") {   // 任务栏
                        menuCon = dm.taskbarMenu
                    }

                    item.children.map((items, indexs) => {
                        if (menuCon.indexOf(items.path) > -1) {
                            addMenu.push(items.path)
                        }
                    })

                    if (item.permission == "HOMES") {           // 主菜单
                        dm.homeMenu = addMenu
                    } else if (item.permission == "MENU") {      // 菜单页
                        dm.subMenu = addMenu
                    } else if (item.permission == "P_AdminMenu_Use") {      // 主持人额外显示菜单
                        dm.hostMenu = addMenu
                    } else if (item.permission == "TASKBAR") {   // 任务栏
                        dm.taskbarMenu = addMenu
                    }

                })

                // 菜单权限
                {
                    dm.subMenu.forEach(function (item, index) {
                        // 非升降器，且不是windows系统，隐藏USB图标
                        if (_dmApi.node.nodeType != dm.sysEnum.nodeType.elevator && _dmTool.equipmentType.sysType != "win") {
                            if (item == "USB") {
                                dm.subMenu.splice(index, 1);
                            }
                        }
                        // 在线web访问，隐藏图标USB、网站浏览、关闭应用
                        if (dm.isWebBrowse  && !dm.isDemo) {
                            if (item == "USB" || item == "WZLL" || item == "GBCX") {
                                dm.subMenu.splice(index, 1);
                            }
                        }

                        // 非升降器,隐藏关闭图标 非openHarmony
                        if (_dmApi.node.nodeType != dm.sysEnum.nodeType.elevator && _dmTool.equipmentType.sysTypeItem != "openHarmony") {
                            if (item == "GBCX") {
                                dm.subMenu.splice(index, 1);
                            }
                        }
                    })

                    // 移除特定权限图标
                    dm.taskbarMenu.forEach(function (item, index) {
                        // 如果是主持人，显示审批图标
                        if (!_dmStore.user.isHost) {
                            if (item == "SQ") {
                                dm.taskbarMenu.splice(index, 1);
                            }
                        }
                        // 非升降器，且不是windows系统，隐藏USB图标
                        if (_dmApi.node.nodeType != dm.sysEnum.nodeType.elevator && _dmTool.equipmentType.sysType != "win") {
                            if (item == "USB") {
                                dm.taskbarMenu.splice(index, 1);
                            }
                        }
                        // 在线web访问，隐藏图标USB
                        if (dm.isWebBrowse  && !dm.isDemo) {
                            if (item == "USB") {
                                dm.taskbarMenu.splice(index, 1);
                            }
                        }
                    })

                    /** 切换议题 */
                    if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "meeting") {
                        dm.hostMenu.forEach(function (item, index) {
                            if (item == "QHYT") {
                                dm.hostMenu.splice(index, 1);
                            }
                        })
                    }
                    let isShowXHKZ = true;
                    _dmApi.config.rooms.map((item) => {
                        item.nodes.forEach((list) => {
                            if (list.nodeType == dm.sysEnum.nodeType.pad) {
                                isShowXHKZ = false;
                            }
                        })
                    })
                    // 当前会议室有pad时显示设备管控页面
                    dm.hostMenu.forEach(function (item, index) {
                        if (item == "XHKZ" && isShowXHKZ) {
                            dm.hostMenu.splice(index, 1);
                        }
                    })
                }

                if (callBack) {
                    callBack()
                }
            })
        }

        if (!callBack) {
            dm.showModule("JRXT");
        }
    },

    // 退出主页面，相关初始化
    exitMainPageSetup: function () {
        _dmStore.login.judgeSeat = false;
        dm.clearPageUrl();

        // 会议是否涉及加密
        if (dm.isEncrypt) {
            // 向客户端发送解密临时文件清除方法
            _dmClient.set.setDecryptStatus(_dmStore.decrypt.EncryptEnum.Clear);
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

        // 隐藏文件下载进度条
        _dmTool.progressBar.hide();

        // 关闭原文件
        _dmClient.set.wiCloseAllFiles();

        // 关闭用户弹框类模块
        logic.closeUserModuleBox();

        // 初始化议题文件页面
        dm.hideModule("YTWJ", true);
    },

    // 停止文件下载，初始化会议相关
    initMeetingFun: function (isDelFile) {
        // 删除用户存储的信息
        if (_dmApi.user.loginType != _dmApi.config.enums.loginType.account) {
            _dmClient.set.clearOfflineData();
        }
        // 删除当前查看会议的id存储数据
        logic.clearMeetingData();

        // 清除临时存储的文件批注数据
        _dmStore.tempStorage.removeOfflineFileData();

        // 重置已下载的状态
        if (_dmStore.meeting.nowmeeting.topics) {
            _dmStore.meeting.nowmeeting.topics.forEach(_topic_data => {
                _topic_data.datums.forEach(__datum_obj => {
                    __datum_obj.downloadStatus = 'noload';
                })
            })
        }

        // 停止电子围栏扫描
        // _dmClient.set.bluetoothStopScan();

        // 隐藏文件下载进度条
        _dmTool.progressBar.hide();
        _dmClient.set.closeAll();
        // 停止下载文件
        _dmStore.downfile.stopDownloadFile();
        // 删除下载的文件
        if (_dmStore.meeting.nowmeeting && _dmStore.meeting.nowmeeting.id && (isDelFile || _dmApi.user.loginType == _dmApi.config.enums.loginType.seating)) {
            _dmClient.set.deleteDirectory("/" + _dmStore.meeting.nowmeeting.id + "/");
        }
    },

    /**
     * 用户注销离座执行
     * @param {*} e 是->直接注销到登录页 或 否->选择人员 
     * @param {*} isSetLeave 退出登录时是否调用离座
     */
    userExitYesFun: function (e, isSetLeave = true) {

        // 开启单机模式下
        if ((_dmStore.demo && _dmStore.demo.isFinish) || !dm.isOnline) {
            _dmTool.tip.show("处于离线模式，不可用！");
            return;
        }

        // 清空接口请求队列
        dm.destroyAjax();
        // 执行退出
        var exitFun = function () {

            // 退出主页面，相关初始化
            logic.exitMainPageSetup();

            console.log("退出登录 websocket重连");
            _dmWebsocket.webkitLoad(null);

            if (isSetLeave) {
                /** 发送更新命令 */
                socket.send.userSeatOrLeave();
            }

            // 初始化会议相关
            logic.initMeetingFun(true);

            // 为了上面删除信息后，重新获取授权等信息
            dm.firstInit = false;

            _dmTool.tipInfo.show("success", i18next.t("退出登录！"));

            // 刷新前屏图片
            _dmClient.set.refreshFront();

            if (_dmApi.user.loginType != _dmApi.config.enums.loginType.seating || e) {
                _dmApi.user.loginType = "seating";
                /** 前往登录页 */
                dm.showModule("ZHDL");
            }
            dm.getDataConnect(false, function () {
                /** 是否为用户登录或是否主动跳转至登录页 */
                if (_dmApi.user.loginType != _dmApi.config.enums.loginType.seating || e) {
                    _dmApi.user.loginType = "seating";
                }
                else {
                    // 是否联网
                    if (dm.isOnline) {
                        if (_dmStore.meeting.nowmeeting && _dmStore.meeting.nowmeeting.id) {
                            /** 获取当前会议中的所有人员 */
                            _dmStore.user.getMeetUserSCcco(function () {
                                // 跳转至选择人员
                                dm.showModule("XZRY");
                            });
                        }
                        else {
                            /** 前往登录页 */
                            dm.showModule("ZHDL");
                        }
                    }
                    else {
                        /** 前往登录页 */
                        dm.showModule("ZHDL");
                    }
                }
                // 进行记录日志
                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.login,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "退出登录",
                    "logMemo": _dmApi.user.nickname + "退出系统登录",
                    "sourceModule": "MENU-CHRY",
                })

                // 清空人员绑定数据
                _dmApi.node.unBindUser();
                // 删除用户存储的信息
                _dmClient.set.clearOfflineData();
            });
        }

        // 是否联网 并且人绑定了设备、确认了会议
        if (dm.isOnline && _dmApi.user.id && _dmStore.meeting.nowmeeting && _dmStore.meeting.nowmeeting.id && isSetLeave) {
            /** 人员离座 */
            _dmApi.node.unSeatUser(_dmApi.user.id, _dmStore.meeting.nowmeeting.id).then((res) => {
                if (res.code == 0) {
                    // 进行记录日志
                    _dmApi.user.setUploadLog({
                        "logEvent": _dmApi.config.enums.logEventType?.other,
                        "logLevel": _dmApi.config.enums.logLevelType?.info,
                        "logTitle": "离座",
                        "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中离座",
                        "sourceModule": "MENU-CHRY",
                    })
                    exitFun();
                }
            })
        }
        else {
            exitFun();
        }
    },
    // 删除当前查看会议的id存储数据
    clearMeetingData: function () {
        /** 把服务器的数据储存到客户端 */
        _dmClient.set.setData("nowmeetingId", { meetingId: 0 }, function () {
            console.log("清除存储的会议id");
        });
    },


    // 关闭用户弹框类模块
    closeUserModuleBox() {

        // 隐藏所有弹框类的模块
        for (var i = 0; i < dm.module.length; i++) {
            var _item = dm.module[i]
            if (_item.info.isFloat) {
                try {
                    _item.hide();
                } catch (e) {
                    console.log("模块隐藏异常项：", _item.info.title)
                }
            }
        }
        // 隐藏所有组件类的模块
        var toolHideList = [
            _dmTool.approveDetail,
            _dmTool.approveDetailProcess,
            _dmTool.approveDetailTopic,
            _dmTool.approveDetailVote,
            _dmTool.calc,
            _dmTool.clock,
            _dmTool.keyBoard,
            _dmTool.news,
            _dmTool.taskDetail,
            _dmTool.taskEdit,
            _dmTool.taskHistory,
            _dmTool.alertBox
        ]
        toolHideList.forEach((_item, index) => {
            try {
                _item.hide();
            } catch (e) {
                console.log("组件隐藏异常项：", _item)
            }
        });
    },

    // 用户退出APP、或退出会议，取消互动状态，取消同屏等功能的发起
    cancelUserAction() {

        // 清空所有状态
        _dmStore.share.clearShareType();

        /** 关闭客户端相关功能 */
        _dmClient.set.closeAll();
        _dmClient.set.closeOsk();

        // 重置会议MDM管控方案
        _dmClient.set.hemSettingReset();
        console.log("重置MDM管控");

    },

    /** 与客户端进行开始的交互 初始化客户端 以及获取文件时客户端下载 客户端的webscoket连接 */
    clientInit() {
        console.log("初始化客户端")
        /** 客户端初始化 */
        _dmClient.set.initSystem();
        /** 客户端数据文件初始化标识 */
        _dmClient.set.initMeeting(_dmStore.meeting.nowmeeting.id);

        /** websocket连接 */
        console.log("选择人员后第三次websocket连接")
        _dmWebsocket.webkitLoad(null);

        /** 发送更新命令 */
        socket.send.userSeatOrLeave();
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

    // 设置MDM管控
    mdmSet() {
        return new Promise((res, rej) => {
            // 取MDM管控设置
            _dmStore.meeting.nowmeeting.getMdmGroup().then((_data) => {
                if (_data && _data.data && _data.data.length > 0) {
                    var mdmList = _data.data || [];
                    var mdmGroup = mdmList.filter((item) => {
                        if (item.isActive) {
                            return item;
                        }
                    })
                    // 重排序，触发顺序
                    if (mdmGroup.length > 1) {
                        mdmGroup.sort((a, b) => a.updateTime - b.updateTime);
                    }
                    // 存在会议关联，并开启的管控方案
                    if (mdmGroup.length > 0) {
                        var nowMdmConfig = {};
                        for (var i = 0; i < mdmGroup.length; i++) {
                            for (var j = 0; j < mdmGroup[i].controlItemList.length; j++) {
                                var _c_item = mdmGroup[i].controlItemList[j];
                                var _value = _c_item.itemValue;
                                try {
                                    _value = JSON.parse(_c_item.itemValue);
                                } catch (e) { }
                                nowMdmConfig[_c_item.itemNo] = _value;
                            };
                        }

                        // 设置会议MDM管控
                        _dmClient.set.hemSettingFlag(nowMdmConfig, true);
                        _dmTool.tip.show("开启设备管控");
                        console.log("设置MDM管控", nowMdmConfig);

                        res(nowMdmConfig);
                    }
                    else {
                        // 重置会议MDM管控方案
                        _dmClient.set.hemSettingReset();
                        console.log("重置MDM管控");

                        res(false);
                    }
                }
                else {
                    // 重置会议MDM管控方案
                    _dmClient.set.hemSettingReset();
                    console.log("重置MDM管控");

                    res(false);
                }
            })
        })
    },

    /** 获取会议议题 议题人员的数据 */
    getoffLineDataCcco(isReset, callBack) {
        if (!isReset) {
            // 清除原来下载
            _dmStore.downfile.clear();
        }

        var getTopicsDownFile = function () {
            return _dmStore.meeting.nowmeeting.getTopics().then(() => {

                return _dmStore.meeting.nowmeeting.datumListCount().then((_count) => {
                    if (!isReset) {
                        // 重置下载失败文件id
                        _dmStore.downfile.failIds = [];
                        _dmStore.downfile.downloadRecord = new Map();
                    }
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

                                // 标记文件的用户标识
                                __datum_obj.fuid = __datum_obj.id + "_" + _dmApi.user.id;

                                // 是否解密状态 -1:默认 0:开始解密 1:解密完成
                                // __datum_obj.isDecryptStatus = -1;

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

            // 无议题文件需要下载时，直接显示
            if (!_dmStore.downfile.downloadFileIds.length) {
                dm.getModule("JRXT").then((moduleObj) => {
                    if (!moduleObj) return;
                    moduleObj.bindHandFun();
                })
            }
            // 更新要下载的文件总数
            _dmStore.downfile.updateFileNum();

            if (_dmApi.user.loginType != _dmApi.config.enums.loginType.seating) {
                /** 获取会议室下所有会议并且赋予内容 */
                _dmStore.meeting.meetingAllFunCcco()
            }

            /** 获取投票数据并且赋予内容 */
            _dmStore.vote.voteAllFunCcco()

            /** 获取当前会议人员 */
            _dmStore.user.getMeetUserSCcco()

            /** 获取当前会议入座人员中的信息 以及设备参数 */
            logic.joinUserDetailsInfoFunCcco()

            if (callBack) {
                callBack();
            }
        })

        // /** 获取会议会议议题并且赋予内容 */
        // _dmStore.topic.topicAllFunCccco(function () {

        //     // 获取文件并且通知客户端下载
        //     _dmStore.file.topicDatumOfflineCcco(function () {
        //         if (_dmApi.user.loginType != _dmApi.config.enums.loginType.seating) {
        //             /** 获取会议室下所有会议并且赋予内容 */
        //             _dmStore.meeting.meetingAllFunCcco()
        //         }

        //         /** 获取投票数据并且赋予内容 */
        //         _dmStore.vote.voteAllFunCcco()

        //         /** 获取当前会议人员 */
        //         _dmStore.user.getMeetUserSCcco()

        //         /** 获取当前会议入座人员中的信息 以及设备参数 */
        //         logic.joinUserDetailsInfoFunCcco()
        //     });

        // });

    },
    /** 获取当前会议入座人员中的信息 以及设备参数 */
    joinUserDetailsInfoFunCcco() {
        return;

        _dmApi.joinUserDetailsInfoFun(function (res) {
            if (res.code == 0) {
                _dmStore.user.meetingUser = res.data
            }
        })
    },

    /** 判断人员是否改变位置 */
    getWhetherTheMobileFunCcco(topicStatus, topicId, meetingId) {
        if (topicStatus == _dmApi.config.enums.topicStatus.progress) {
            // 判断是否在当前会议
            if (meetingId != _dmStore.meeting.nowmeeting.id) {
                _dmTool.tipInfo.show("info", i18next.t("您参加的会议议题正在进行中"));
                return
            }
        }

        if (_dmStore.meeting.nowmeeting.topics) {
            // 是否在当前议题中
            let currentFlag = false;
            // 是否操作的当前议题
            let isCurrentTopic = false;
            // 查询当前议题中是否有当前人员
            _dmStore.meeting.nowmeeting.getTopics().then(() => {
                _dmTool.tip.show("议题状态更改");
                _dmStore.meeting.nowmeeting.topics.map((item) => {
                    let topicStatus = _dmStore.topic.getTopicStatusTag(item.status);
                    item.topicType = topicStatus.statusT;
                    if (item.id == topicId) {
                        isCurrentTopic = true;
                        item.getUsers().then((res) => {
                            res.map((item) => {
                                if (item.id == _dmApi.user.id && item.nodeId == _dmApi.user.nodeId) {
                                    currentFlag = true;
                                    _dmApi.user.participateRole.id = item.participateRole.id;
                                    // 切换角色
                                    logic.setUserMenu(_dmStore.meeting.nowmeeting, function () {
                                        if (_dmStore.user.beforeIsHost != _dmStore.user.isHost) {
                                            logic.changeRoleHideFile();
                                        }

                                    });
                                }
                            })

                            // 在议题中刷新数据
                            if (currentFlag) {
                                if (dm.uiPageUrl.length != 0) {
                                    if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTWJ") {
                                        dm.showModule("YTWJ");
                                    }
                                }
                                return
                            }
                            // 操作的是当前议题，并且当前人员不在此议题中进行刷新页面
                            if (!currentFlag) {
                                dm.refresh();
                            }
                        })
                    }
                })
                // 不在此议题中进行刷新页面
                if (!isCurrentTopic && (topicStatus == _dmApi.config.enums.topicStatus.progress || topicStatus == _dmApi.config.enums.topicStatus.over)) {
                    dm.refresh();
                }
            });
        }





    },

    /** 根据枚举获取验证方法 */
    judgeVerify: function (data) {
        var verifyData = []
        for (var i = 0; i < data.length; i++) {
            switch (data[i]) {
                case dm.sysEnum.MeetingAuthentication.card.value: {
                    verifyData.push({
                        s: "card",
                        t: i18next.t("刷卡识别")
                    })
                    break;
                }
                case dm.sysEnum.MeetingAuthentication.face.value: {
                    verifyData.push({
                        s: "face",
                        t: i18next.t("人脸识别")
                    })
                    break;
                }
                case dm.sysEnum.MeetingAuthentication.fingerprint.value: {
                    verifyData.push({
                        s: "hand",
                        t: i18next.t("指纹识别")
                    })
                    break;
                }
            }
        }
        return verifyData
    },

    /** 切换到进行中的会议 */
    checkMeetingProgressFun(meetingId) {
        if (_dmStore.meeting.nowmeeting.id == meetingId) {
            _dmTool.tip.show("已是当前会议");
            return
        }
        _dmApi.meetings.map((item) => {
            if (item.id == meetingId) {
                // 重新进入当前会议
                _dmStore.login.getMeetDataCon([item]);
            }
        })
    },

};

/** 通信 websocket */
const socket = {
    listen: function () {
        /** 人员入座 */
        _dmWebsocket.on("userSeat", function (_wsData) {
            socket.send.userSeatOrLeave();
            if (!_dmStore.meeting.nowmeeting.id || _wsData.data.meetingId == _dmStore.meeting.nowmeeting.id) {

                if (_dmApi.user.loginType == _dmApi.config.enums.loginType.account) {
                    _wsData.data.nodeData.map((item)=>{
                        // 自身是登入人员，有人顶替时让顶替的人进行离座
                        if (item.userID != _dmApi.user.id && item.nodeID == _dmApi.node.id) {
                            _dmApi.node.unSeatUser(item.userID, _dmStore.meeting.nowmeeting.id).then((res) => {
                                
                            })
                        }
                        // 自身是登入人员，有人顶替时让自身进行离座另一台设备，然后再入座当前设备
                        if (item.userID == _dmApi.user.id && item.nodeID != _dmApi.node.id) {
                            _dmApi.node.unSeatUser(_dmApi.user.id, _dmStore.meeting.nowmeeting.id, item.nodeID).then((res) => {
                                if (res.code == 0) {
                                    _dmApi.node.seatUser(false, _dmApi.user.id, _dmStore.meeting.nowmeeting.id).then((res) => {
                                        if (res.code == 0) {
                                            logic.setUserMenu(_dmStore.meeting.nowmeeting, function () {});
                                        }
                                        else {
                                            _dmTool.tip.show(res.msg);
                                        }
                                    });
                                }
                            })
                        }
                    })

                    return
                }

                if (_wsData.data.meetingId == _dmStore.meeting.nowmeeting.id && !_dmApi.user.id) {
                    // 获取会议中该终端入座的用户
                    _dmStore.meeting.nowmeeting.getUserForNode(false).then((_seat_user) => {
                        if (_seat_user) {
                            //表示当前用户是通过入座方式参加会议
                            _seat_user.loginType = dm.sysEnum.loginType.seating;
                            // 绑定
                            _dmApi.node.bindUser(_seat_user);
                            // 存储当前查看的会议id，用户离线查看时，重新进入时，判断会议是否自动进入
                            if (dm.isInClient) {
                                /** 把服务器的数据储存到客户端 */
                                _dmClient.set.setData("nowmeetingId", { meetingId: _dmStore.meeting.nowmeeting.id }, function () {
                                    console.log("确认存储当前会议id");
                                });
                            }
                            dm.refresh(true);
                        }
                        else {
                            /** 设备没有在当前会议中入座人员 */

                            /** 获取当前会议中的所有人员 */
                            _dmStore.user.getMeetUserSCcco(function () {
                                /** 初始化,前往选择人员页面 */
                                dm.showModule("XZRY");
                            });
                        }
                    });

                    return
                }

                setTimeout(() => {
                    if (!_dmApi.user.id || _dmApi.user.loginType != _dmApi.config.enums.loginType.account) {
                        dm.refresh(true);
                        return
                    }
                }, 500);

            }
        });
        /** 人员离座 */
        _dmWebsocket.on("userLeave", function (_wsData) {
            // 同一台终端不处理信息
            if (_wsData.data.nodeId == _dmApi.node.id) {
                return
            }
            // 人员登录状态下不进行退出，同时发出离座命令给顶替本设备的人员
            if (_dmApi.user.loginType != _dmApi.config.enums.loginType.seating) {
                // 后台在会议中删除人员
                if (_wsData.data.isDelUser) {
                    dm.getModule("QHHY").then((moduleObj) => {
                        if (!moduleObj) return;
                        moduleObj.setGoMeetingList();
                    })
                    socket.send.userSeatOrLeave();
                    return
                }

                var sendData = {};
                sendData.userIds = [];
                sendData.userIds.push(_dmApi.user.id);
                sendData.meetingId = _dmStore.meeting.nowmeeting.id;
                sendData.nodeId = _dmApi.node.id;
                sendData.isReplace = true;
                sendData.isReplaceUser = true;

                socket.send.sendUserLeave(encodeURI(JSON.stringify(sendData)), sendData.meetingId, sendData.userIds);

                _dmApi.node.seatUser(false, _dmApi.user.id, _dmStore.meeting.nowmeeting.id).then((res) => {
                    if (res.code == 0) {
                        logic.setUserMenu(_dmStore.meeting.nowmeeting, function () {});
                    }
                    else {
                        _dmTool.tip.show(res.msg);
                    }
                });
                return
            }
            if (_wsData.data.userIds.indexOf(_dmApi.user.id) != -1 && _wsData.data.isReplace) {
                _dmTool.tipInfo.show("warning", i18next.t("用户已在其他设备登录,已自动退出"));
            }
            // 议题模式下退出到选择欢迎页
            if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "topic") {
                _dmStore.login.userExitYesFun();
            } else {
                _dmStore.login.userExitYesFun(true);
            }
            socket.send.userSeatOrLeave();
        });
        /** 修改角色身份 */
        _dmWebsocket.on("userRoleChange", function (_wsData) {
            socket.send.userSeatOrLeave();

            // 更改角色是自己时退到欢迎页面
            if (_wsData.data.topicUserId == _dmApi.user.id) {
                logic.changeRoleHideFile();
            } else {
                // 重新获取下人员数据
                _dmStore.user.getMeetUserSCcco(function () {
                    // 取当前进行中的会议，如果为会议最小单位，取第一个议题
                    _dmStore.meeting.nowmeeting.getProgressTopic().then((_topic_data) => {
                        _dmStore.topic.nowTopic = _topic_data;

                        // 取会议主持人id集合
                        _topic_data.getHosterIds().then((hosterIds) => {
                            _dmStore.user.hosterIds = hosterIds;
                        })
                    })
                })
            }

        });
        /** 重新加载更新人员数据信息（基本会议信息不变的情况下，用户换位或用户id变动后的统一重新加载用户相关信息） */
        _dmWebsocket.on("onloadInfo", function (_wsData) {
            /** 更新当前会议入座人员中的信息 以及设备参数 */
            logic.joinUserDetailsInfoFunCcco();
            /** 发送者非自己的情况下 */
            if (_dmApi.node.id != _wsData.data.nodeId) {
                /** 获取当前会议中的所有人员 并且进行跳转 */
                _dmStore.user.getMeetUserSCcco(function () {
                    /** 更新数据，不刷新页面 */
                    dm.getModule("XZRY").then((moduleObj) => {
                        if (!moduleObj) return;
                        moduleObj.setSeatingStatus(function () {
                            /** 重置进入状态 */
                            state.judgeSeat = false;
                            dm.clearPageUrl();
                        });
                    })
                });
                /** 在进入系统页面或预开始会议页面时，如果是自己，退出到人员选择页面 */
                // else if ((state.loginView == state.loginPage.into.value || state.loginView == state.loginPage.ready.value) && userId == _wsData.userIdFrom) {
                //     /** 其他人在已经确认用户且与当前用户相同时 */
                //     _dmTool.tipInfo.show("warning", "用户已在其他设备登录,已自动退出");
                //     /** 重置进入状态 */
                //     state.judgeSeat = false;
                //     /** 获取当前会议中的所有人员 并且进行跳转 */
                //     _dmStore.user.getMeetUserSCcco(function () {
                //         /** 加载人员选择页面 */
                //         dm.showModule("XZRY");
                //     });
                // }
            }
        });

    },
    send: {
        /** 入座或离座时,向所有同会议的终端发送命令 */
        userSeatOrLeave: function () {
            var sendData = {};
            sendData.nodeId = _dmApi.node.id;
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("onloadInfo", encodeURI(JSON.stringify(sendData)), null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3], "Allow");
        },
        // 人员离座
        sendUserLeave(data, meetingId, userIds) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("userLeave", data, null, meetingId, null, userIds, [2, 3], "Allow");
        },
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