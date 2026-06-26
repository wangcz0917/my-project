// 主持人记录、各类申请、终端上线量、询问状态等
var _dmClient, _dmApi, _dmStore, _dmWebsocket, _dmTool;

// 选择上大屏
const selectScreen = require("./components/selectscreen/main.js").default;
// 选择外接信号
const selectSignal = require("./components/selectsignal/main.js").default;

const state = {
    // 当前会议所在会议室的大屏
    bigscreenIds: [],
    // 外接信号
    signalList: [],
    // 申请队列，接收到的申请和发起的申请队列
    applyList: [
        // {
        //     // 随机码，用于查看
        //     id: "",
        //     // 发起用户id
        //     userId: "",
        //     // 发起时间
        //     time: "",
        //     // 发起的申请类型
        //     model: "srs",
        //     // 协同时有用,协同模式
        //     type: "host",
        //     // 处理状态 是否同意
        //     result: false,
        //     // 主持人同意后要触发的回调方法
        //     callback: null
        // }
    ],
    // 接收到的状态记录
    get: {
        // 同屏中
        same: {
            // 是否有人发起了同屏
            status: false,
            // 用户id
            userId: "",
            // 推流方式 srs-webRTC\nginx-RTMP
            model: "",
            // 同屏参数
            modelConst: {
                // 推流地址
                serverUrl: ""
            }
        },
        // 上大屏
        bigscreen: {
            // 是否有人发起了上大屏
            status: false,
            // 用户id
            userId: "",
            // 选择的大屏id，多个大屏时，通过选择决定
            bigscreenIds: [],
            // 推流方式 srs-webRTC\nginx-RTMP
            model: "",
            // 参数
            modelConst: {
                // 推流地址
                serverUrl: ""
            }
        },
        // 协同
        syn: {
            status: false,
            // 用户id
            userId: "",
            // 文件id_用户id
            fuid: "",
            // 协同模式 （主持host）true、（讨论discuss）false
            synControl: true,
            // 协同文件类型 _dmStore.file.FileEnum.XX
            fType: "",
            /** 图片协同时，大图还是正常图片 */
            bigImages: false,
            // 协同时，是否为单独查看
            isSingle: true,
            // 别人协同发起后，查看是否进行了二次确认
            isCheck: false,
        }
    },
    // 发送的状态记录
    set: {
        // 本机支持的推流方式
        config: {
            // 推流模式 srs nginx
            model: "",
            // 推流地址 "webrtc://192.168.88.33/live/livestream","rtmp://192.168.88.33:1935/live/"
            serverUrl: "",
            // 环境中包含的操作系统
            systemTypeList: []
        },
        // 当前是否开始了推流，推流状态
        publistStatus: false,
        // 同屏
        same: {
            // 是否发起了同屏申请，只在有主持人时有用
            apply: false,
            // 是否发起了同屏
            status: false,
            // 推流方式 srs-webRTC\nginx-RTMP
            model: "",
            // 同屏参数
            modelConst: {
                // 推流地址
                serverUrl: ""
            }
        },
        // 上大屏
        bigscreen: {
            // 是否发起了上大屏申请，只在有主持人时有用
            apply: false,
            // 是否上了大屏
            status: false,
            // 选择的大屏id，多个大屏时，通过选择决定
            bigscreenIds: [],
            // 推流方式 srs-webRTC\nginx-RTMP
            model: "",
            // 同屏参数
            modelConst: {
                // 推流地址
                serverUrl: ""
            }
        },
        // 协同
        syn: {
            // 是否发起了协同申请，只在有主持人时有用
            apply: false,
            // 是否开启了协同
            status: false,
            // 文件id_用户id
            fuid: "",
            // 协同模式 （主持host）true、（讨论discuss）false
            synControl: true,
            // 协同文件类型 _dmStore.file.FileEnum
            fType: "",
            /** fType==4时，图片协同时，大图还是正常图片 */
            bigImages: false
        }
    },
    // 外部信号
    signal: {
        // 是否在查看外接信号
        status: false,
        // 查看模式
        model: "",
        // 查看的外接信号地址
        url: ""
    },
    /** 是否休会 */
    isAdjourn: false,
    /** 是否在欢迎页 */
    isWelcome: false,
    // 被协同时，是否需要确认框
    beSynCheckBox: false,
    // 类型枚举
    ShareEnum: {
        // 同屏
        same: 0,
        // 上大屏
        bigscreen: 1,
        // 协同
        syn: 2,
    }
};

const logic = {
    // 更新左上角状态
    shareTipUi: function () {

        // 更新左上角视图
        var initView = function () {

            $("body .topBarLogo,.topMeetingLogo").css({ "visibility": "hidden", "position": "absolute" });

            if (!$(".topBar .topBarShareStatus").length) {
                $(".topBar").append(`
                    <div class="topBarShareStatus">
                        <i></i>
                        <span>`+ i18next.t("跟随主讲") + `</span>
                    </div>
                `)
                $(".topBar").addClass("fixed");
            }
        }
        // 非大屏
        if (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen && state.get.same.status) {
            initView();
            if (state.get.syn.status && !state.get.syn.isSingle) {
                var shareUserName = _dmStore.user.getUserInfo(state.get.syn.userId).nickname;
                $(".topBar .topBarShareStatus span").html(shareUserName);
            }
            else {
                $(".topBar .topBarShareStatus span").html(i18next.t("跟随主讲"));
            }
            $(".topBar .topBarShareStatus").unbind().bind("click", function () {
                socket.send.enquireShareStatus(true);
                _dmTool.tip.show("正在打开发起人画面，请等待");
            })
        }
        // 是大屏，被上了大屏
        else if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen && state.get.bigscreen.status && _dmStore.share.get.bigscreen.bigscreenIds.indexOf(_dmApi.node.id) != -1) {
            initView();
            var shareUserName = _dmStore.user.getUserInfo(state.get.bigscreen.userId).nickname;
            $(".topBar .topBarShareStatus span").html(shareUserName);

            if (state.get.syn.status) {
                // 主持
                if (state.get.syn.synControl) {
                    $(".topBar .topBarShareStatus span").html(shareUserName + (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen ? i18next.t("正在主持") : ""));
                }
                // 讨论
                else {
                    $(".topBar .topBarShareStatus span").html(shareUserName + (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen ? i18next.t("发起了讨论") : ""));
                }
            }
        }
        else if (state.get.syn.status) {
            if (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen) {

                // 被协同状态下，没有被协同的文件不进行展示协同状态
                if (state.get.syn.status && state.get.syn.fuid) {
                    let fielId = state.get.syn.fuid.split("_")[0];
                    _dmStore.file.searchFile(fielId, function (item) {
                        if (!item) {
                            return;
                        }
                        initView();
                    }, true)
                }
                $(".topBar .topBarShareStatus").unbind();
                // 只在本地查看时，点击才有效
                if (state.get.syn.isSingle) {
                    $(".topBar .topBarShareStatus span").html(i18next.t("跟随主讲"));
                    // 点击跟随主讲
                    $(".topBar .topBarShareStatus").bind("click", function () {
                        socket.send.enquireShareStatus(true);
                    })
                }
                else {
                    var shareUserName = _dmStore.user.getUserInfo(state.get.syn.userId).nickname;
                    // 主持
                    if (state.get.syn.synControl) {
                        $(".topBar .topBarShareStatus span").html(shareUserName + (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen ? i18next.t("正在主持") : ""));
                    }
                    // 讨论
                    else {
                        $(".topBar .topBarShareStatus span").html(shareUserName + (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen ? i18next.t("发起了讨论") : ""));
                    }
                    $(".topBar .topBarShareStatus").unbind();
                }
            }
        }
        else if (state.set.syn.status) {
            if (state.set.syn.fType != _dmStore.file.FileEnum.Video) {
                initView();
                // 主持
                if (state.set.syn.synControl) {
                    $(".topBar .topBarShareStatus span").html(i18next.t("您正在主持中"));
                }
                // 讨论
                else {
                    $(".topBar .topBarShareStatus span").html(i18next.t("您发起了讨论"));
                }
            }
        }
        else {
            $(".topBar").removeClass("fixed");
            $(".topBar .topBarShareStatus").unbind().remove();
            $("body .topBarLogo").css("visibility", "visible");
            $("body .topBarLogo").css({ "visibility": "visible", "position": "static" });

            if (_dmApi.config.system['SYSTEM_LEVEL_SWITCH'] && _dmStore.meeting.nowmeeting.encryptLevel) {
                $(".topMeetingLogo").css("visibility", "visible");
                $(".topMeetingLogo").css({ "visibility": "visible", "position": "static" });
            }


        }
    },
    // 申请
    apply: {
        /**
         * 验证是否需要申请
         * @param {*} model 申请类型
         * @param {*} callback1 无需或不能申请，直接执行
         * @param {*} callback2 需要或可以申请
         */
        checkIsApply: function (model, callback1, callback2) {
            /** 直接执行,无需申请 */
            var gotoFun = function () {
                if (callback1) {
                    callback1();
                }
            };
            /** 是否为有申请模式的开启状态下 */
            var statusT = false;
            switch (model) {
                case state.ShareEnum.same:
                    /** 同屏中 */
                    if (state.set.same.status) {
                        statusT = true;
                    }
                    break;
                case state.ShareEnum.bigscreen:
                    /** 上大屏中 */
                    if (state.set.bigscreen.status) {
                        statusT = true;
                    }
                    break;
                case state.ShareEnum.syn:
                    /** 协同中 */
                    if (state.set.syn.status) {
                        statusT = true;
                    }
                    break;
            }
            /** 判断当前人员是否在协同、同屏、上大屏 */
            if (statusT) {
                gotoFun();
            } else {
                /** 判断是不是主持人 */
                if (!_dmStore.user.isHost) {
                    /** 判断是否有在线的主持人在会议里 */
                    if (_dmStore.user.hosterIds.length > 0) {
                        /** 找主持人申请 */
                        if (callback2) {
                            callback2();
                        }
                    }
                    else {
                        gotoFun();
                    }
                } else {
                    gotoFun();
                }
            }
        },
        /** 向主持人申请 e 申请类型 state.ShareEnum */
        askHoster: function (e) {
            socket.send.hostApply(e);
        },
        /**
         * 主持人收到申请，状态及弹框
         * @param  { object} data - 参数
         */
        hosterGetAsk: function (data) {

            _dmTool.tip.show("有人发起了新的申请");

            /** 是否存在 */
            var applyPos = -1;
            state.applyList.forEach(function (item, index) {
                /** 存在同一个发起的同一种类型的申请 */
                if (item.userId == data.userId && item.model == data.model) {
                    /** 未处理 */
                    if (item.status == "") {
                        applyPos = index;
                    }
                }
            })
            /** 已存在未处理的同人同类型的请求，先删除 */
            if (applyPos >= 0) {
                state.applyList.splice(applyPos, 1);
            }
            /** 加入申请队列 */
            state.applyList.unshift({
                id: Math.random(),
                userId: data.userId,
                username: data.nickName,
                time: _dmTool.timeStatus.time,
                status: "",
                model: data.model,
                type: data.type || ""
            });
            /** 打开申请窗口 */
            dm.showModule("SQ");
            _dmTool.alertBox.hide();
        },
        /** 
         * 主持人回复申请点击
         * @param {number} _applyUserid - 申请者ID
         * @param {string} _aModel - 申请类型
         * @param {string} _isPass - 同意||拒绝
         */
        hosterAskFun: function (_applyUserid, _aModel, _isPass) {
            var sendData = {
                judge: _isPass,
                userId: _dmApi.user.id,
                model: _aModel,
                applyUser: _applyUserid
            };
            socket.send.hostCheck(sendData);
        },
        /**
         * 收到主持人回复 同意||拒绝
         * @param  {object} args - 对象参数
         */
        hosterBackAsk: function (args) {
            /** 接收者为主持人 */
            if (_dmStore.user.isHost) {
                /** 更新交互申请 */
                _dmTool.tip.show("其他主持人审批了申请");

                state.applyList.forEach(function (item, index) {
                    if (item.userId == args.applyUser && item.status == "" && item.model == args.model) {
                        item.status = args.judge ? "yes" : "no";
                    }
                })
                /** 是否已打开了申请窗口 */
                dm.getModule('SQ').then((moduleObj) => {
                    if (!moduleObj) return;
                    if (moduleObj.status) {
                        dm.showModule("SQ");
                        _dmTool.alertBox.hide();
                    }
                    else {
                        var noCheckArr = state.applyList.filter(function (item) {
                            if (item.status == "") {
                                return item;
                            }
                        })
                        /** 修改任务栏图标效果 */
                        if (noCheckArr.length) {
                            _dmTool.taskbar.iconStatusFun("SQ", true);
                        }
                        else {
                            _dmTool.taskbar.iconStatusFun("SQ", false);
                        }
                    }
                })
            }
            else {

                /** 申请者为自己 */
                if (args.applyUser == _dmApi.user.id) {

                    _dmTool.alertBox.hide();

                    switch (args.model) {
                        /** 同屏 */
                        case state.ShareEnum.same:
                            if (args.judge) {
                                /** 申请了同屏 */
                                if (state.set.same.apply) {
                                    _dmTool.tipInfo.show("success", i18next.t("主持人同意了您的同屏申请"));
                                    logic.sameScreen.start();
                                }
                            }
                            else {
                                _dmTool.tipInfo.show("warning", i18next.t("主持人拒绝了您的同屏申请"));
                            }
                            /** 重置申请 */
                            state.set.same.apply = false;
                            break;
                        /** 上大屏 */
                        case state.ShareEnum.bigscreen:
                            if (args.judge) {
                                /** 申请了上大屏 */
                                if (state.set.bigscreen.apply) {
                                    _dmTool.tipInfo.show("success", i18next.t("主持人同意了您的上大屏申请"));
                                    logic.sameBigScreen.start();
                                }
                            }
                            else {
                                _dmTool.tipInfo.show("warning", i18next.t("主持人拒绝了您的上大屏申请"));
                            }
                            /** 重置申请 */
                            state.set.bigscreen.apply = false;
                            break;
                        /** 协同 */
                        case state.ShareEnum.syn:
                            if (args.judge) {
                                /** 申请了协同 */
                                if (state.set.syn.apply) {
                                    /** 表格 */
                                    if (state.set.syn.fType == _dmStore.file.FileEnum.Xlsx) {
                                        if (_dmStore.xlsx.xlsxView && state.set.syn.fuid == _dmStore.xlsx.xlsxView.state.fuid) {
                                            _dmStore.xlsx.xlsxView.shareBtnFun(state.set.syn.synControl ? "host" : "discuss");
                                        }
                                        else {
                                            _dmTool.tip.show("主持人同意了您的协同申请，但已失效");
                                        }
                                    }
                                    /** 图片 */
                                    else if (state.set.syn.fType == _dmStore.file.FileEnum.Img) {
                                        /** 同意协同后 配置当前打开是大图还是正常图片 */
                                        dm.getModule("TPCK").then((moduleObj) => {
                                            if (!moduleObj) return;
                                            state.set.syn.bigImages = moduleObj.state.bigImages
                                            moduleObj.shareBtnFun(state.set.syn.synControl ? "host" : "discuss");
                                        })
                                    }
                                    /** 白板 */
                                    else if (state.set.syn.fType == _dmStore.file.FileEnum.Blank) {
                                        _dmStore.blank.blankView.shareBtnFun(state.set.syn.synControl ? "host" : "discuss");
                                    }
                                    /** pdfjs */
                                    else if (state.set.syn.fType == _dmStore.file.FileEnum.Pdf) {
                                        var pdfId = state.set.syn.fuid.split("_");
                                        document.getElementById("fileId" + state.set.syn.fuid).contentWindow.dmPdf.sendShare(pdfId[0], state.set.syn.synControl);
                                    }
                                    /** H5 */
                                    else if (state.set.syn.fType == _dmStore.file.FileEnum.H5) {
                                        if (_dmStore.h5.h5DemoObj) {
                                            _dmStore.h5.h5DemoObj.shareBtnFun(state.set.syn.synControl ? "host" : "discuss");
                                        }
                                        else {
                                            _dmTool.tip.show("主持人同意了您的协同申请，但已失效");
                                        }
                                    }

                                    /** 其他文档 */
                                    else {
                                        /** 判断协同文件，正在查看当前文档 */
                                        if ($("#fileId" + state.set.syn.fuid).length && !$("#fileId" + state.set.syn.fuid).hasClass("hide")) {
                                            dm.getModule("WJCK").then((moudleObj) => {
                                                if (moudleObj.pdfFolder.get(state.set.syn.fuid) && moudleObj.pdfFolder.get(state.set.syn.fuid).mupdfObj) {
                                                    _dmTool.tip.show("主持人同意了您的协同申请");
                                                    moudleObj.pdfFolder.get(state.set.syn.fuid).mupdfObj.openShareFun(state.set.syn.synControl ? "host" : "discuss");
                                                }
                                                else {
                                                    _dmTool.tip.show("主持人同意了您的协同申请，但已失效");
                                                }
                                            })
                                        }
                                        else {
                                            _dmTool.tip.show("主持人同意了您的协同申请，但已失效");
                                        }
                                    }
                                }
                            }
                            else {
                                _dmTool.tip.show("主持人拒绝了您的协同申请");
                            }
                            /** 重置申请 */
                            state.set.syn.apply = false;
                            break;
                    }
                }
            }
        },
    },
    /**
     * 检测是否可以执行同屏、协同等功能,是否限制了操作
     * @param {*} _shareType 触发分享类型
     * @returns 
     */
    checkBoxBefore: function (_shareType) {
        var enableStatus = false;
        if (!dm.isOnline) {
            _dmTool.tip.show("处于离线模式，不可用！");
        }
        else if (state.isAdjourn) {
            _dmTool.tip.show("休会中不可操作！");
        } else if (state.isWelcome) {
            _dmTool.tip.show("欢迎页未取消不可操作！");
        }
        else if (_dmStore.meeting.nowmeeting.status != dm.sysEnum.meetingStatus.progress) {
            _dmTool.tip.show("只有进行中的会议才允许交互！");
        }
        else {
            switch (_shareType) {
                // 发起同屏
                case "sameScreen": {
                    if (state.get.same.status) {
                        // _dmTool.tip.show("被同屏中，不可操作！");
                        // 返回同屏
                        enableStatus = true;
                    }
                    else if (state.get.syn.status) {
                        _dmTool.tip.show("当前有人员正在协同中，不可操作！");
                    }
                    else if (state.set.syn.status && state.set.syn.fType != _dmStore.file.FileEnum.Video) {
                        _dmTool.tip.show("协同中，不可操作！");
                    }
                    else {
                        enableStatus = true;
                    }
                } break;
                // 发起上大屏
                case "sameBigScreen": {
                    if (state.get.same.status) {
                        _dmTool.tip.show("被同屏中，不可操作！");
                    }
                    else if (state.get.syn.status) {
                        _dmTool.tip.show("当前有人员正在协同中，不可操作！");
                    }
                    else if (state.get.bigscreen.status) {
                        _dmTool.tip.show("其他人上大屏中，不可操作！");
                    }
                    else {
                        enableStatus = true;
                    }
                } break;
                // 查看远程信号
                case "signal": {
                    if (state.set.same.status) {
                        _dmTool.tip.show("同屏中，不可操作！");
                    }
                    else if (state.set.bigscreen.status) {
                        _dmTool.tip.show("上大屏中，不可操作！");
                    }
                    else if (state.set.syn.status) {
                        _dmTool.tip.show("协同中，不可操作！");
                    }
                    else {
                        enableStatus = true;
                    }
                } break;
                // 发起协同
                case "syn": {
                    if (state.set.same.status) {
                        _dmTool.tip.show("同屏中，不可操作！")
                    }
                    else if (state.get.same.status) {
                        _dmTool.tip.show("被同屏中，不可操作！")
                    }
                    else if (state.get.syn.status) {
                        _dmTool.tip.show("当前有人员正在协同中，不可操作！")
                    }
                    else {
                        enableStatus = true;
                    }
                } break;
            }
        }
        return enableStatus;
    },
    /**
     * 同屏或协同时，确认执行方法或主持同意后，判断当前状态，如有人上大屏时，需要将其下大屏，由自己接替等操作
     * @param {*} _fType 协同类型，协同时上大屏，不用播放，直接显示协同内容
     */
    checkBoxAfter: function (_fType) {
        return new Promise((rej, res) => {
            // 有人在上大屏中，让其下大屏，自己顶替
            if (state.get.bigscreen.status) {

                // 记录对方上的大屏ID
                state.set.bigscreen.bigscreenIds = state.get.bigscreen.bigscreenIds;

                console.log("让对方下大屏，自己上大屏");
                socket.send.askUserBigscreenClose(state.get.bigscreen.userId);

                // 存在下和上的先后顺序
                setTimeout(function () {
                    // 自己上大屏 如果为协同，默认走协同，大屏端默认无需接收推流等信号播放
                    if (_fType) {
                        logic.sameBigScreen.start(true);
                    }
                    else {
                        logic.sameBigScreen.start();
                    }
                    rej()
                }, 600);
            }
            else {
                rej()
            }
        })
    },
    // 获取最新的同屏相关的参数
    getSameParmFun: function () {
        return new Promise((res, rej) => {
            // 获取同屏参数
            _dmApi.node.getSameParam(_dmStore.meeting.nowmeeting.id, _dmApi.node.id).then((_sameParam) => {
                if (_sameParam && _sameParam.code == 0 && _sameParam.data) {

                    // 判断同屏推流方式，重定义
                    if (_sameParam.data.sameScreenProtocol == dm.sysEnum.nodeSameScreenProtocolEnum.WEBRTC) {
                        state.set.config.model = "srs";
                    }
                    else if (_sameParam.data.sameScreenProtocol == dm.sysEnum.nodeSameScreenProtocolEnum.RTMP) {
                        state.set.config.model = "nginx";
                    }
                    else {
                        _dmTool.tip.show("未获取到推流相关配置！");
                        return res(false);
                    }
                    // 当前会议中，包含的操作系统
                    var systemTypeList = [];
                    for (var i = 0; i < _sameParam.data.systemTypeList.length; i++) {
                        switch (_sameParam.data.systemTypeList[i]) {
                            case dm.sysEnum.nodeSystemEnum.WINDOWS:
                                systemTypeList.push("windows")
                                break;
                            case dm.sysEnum.nodeSystemEnum.ANDROID:
                                systemTypeList.push("android")
                                break;
                            case dm.sysEnum.nodeSystemEnum.HARMONY_OS:
                                systemTypeList.push("harmony")
                                break;
                            case dm.sysEnum.nodeSystemEnum.LINUX:
                                systemTypeList.push("linux")
                                break;
                            case dm.sysEnum.nodeSystemEnum.KYLIN_OS:
                                systemTypeList.push("kylin")
                                break;
                            case dm.sysEnum.nodeSystemEnum.UNIONTECH_OS:
                                systemTypeList.push("uos")
                                break;
                            case dm.sysEnum.nodeSystemEnum.OTHER:
                            default:
                                systemTypeList.push("other")
                                break;
                        }
                    }
                    state.set.config.systemTypeList = systemTypeList;
                    // 组合推流地址，serverip+live,无live时，使用随机数代替
                    if (_dmApi.node.nodeDetailInfo.live) {
                        var _nodeLive = _dmApi.node.nodeDetailInfo.live;
                        for (var i = 0; i < _dmApi.config.rooms.length; i++) {
                            if (_dmApi.config.rooms[i].roomNo == _dmStore.meeting.nowmeeting.roomNos[0]) {
                                if (_dmApi.config.rooms[i].config.PUSH_STREAM) {
                                    if (state.set.config.model == 'nginx' && _dmApi.config.rooms[i].config.PUSH_STREAM.rtmpUrl) {
                                        state.set.config.serverUrl = _dmApi.config.rooms[i].config.PUSH_STREAM.rtmpUrl + _nodeLive;
                                    }
                                    else if (state.set.config.model == 'srs' && _dmApi.config.rooms[i].config.PUSH_STREAM.webrtcUrl) {
                                        state.set.config.serverUrl = _dmApi.config.rooms[i].config.PUSH_STREAM.webrtcUrl + _nodeLive;
                                    }
                                }
                            }
                        }
                    }
                    else {
                        _dmTool.tip.show("终端未配置LIVE别名！");
                        return res(false);
                    }
                }
                if (!state.set.config.serverUrl) {
                    _dmTool.tip.show(i18next.t("未获取到会议室配置：") + state.set.config.model);
                    return res(false);
                }

                // state.set.config.model = "nginx";
                // state.set.config.serverUrl = "rtmp://192.168.17.217:1935/live/live" + parseInt(Math.random() * 1000);

                return res(true);
            })
        })
    },
    /**
     * 主持人或有权限控制其他人同屏、协同、上大屏等控制前，进行判断是否可执行
     * @param {*} args {type:_dmStore.share.ShareEnum.x,userId:被控制人员ID}
     * @returns 
     */
    askUserShareBefore: function (args) {
        return new Promise((res, rej) => {
            var result = true;
            switch (args.type) {
                // 控制人员同屏
                case _dmStore.share.ShareEnum.same: {
                    // 有人在同屏
                    if (_dmStore.share.get.same.status || _dmStore.share.set.same.status) {
                        _dmTool.tip.show("会场已经有人同屏中,不可操作！")
                        result = false;
                    }
                    // 有人在协同
                    else if ((_dmStore.share.get.syn.status && _dmStore.share.get.syn.fType != _dmStore.file.FileEnum.Video) || (_dmStore.share.set.syn.status && _dmStore.share.set.syn.fType != _dmStore.file.FileEnum.Video)) {
                        _dmTool.tip.show("会场有人在协同中,不可操作！");
                        result = false;
                    }
                } break;
                // 控制人员上大屏
                case _dmStore.share.ShareEnum.bigscreen: {
                    // 有人在同屏
                    if (_dmStore.share.get.same.status || _dmStore.share.set.same.status) {
                        if (_dmStore.share.get.same.userId != args.userId && (!_dmStore.share.set.same.status || (_dmStore.share.set.same.status && args.userId != _dmApi.user.userId))) {
                            _dmTool.tip.show("会场有其他人在同屏中,不可操作！")
                            result = false;
                        }
                    }
                    // 有人在协同
                    else if ((_dmStore.share.get.syn.status && _dmStore.share.get.syn.fType != _dmStore.file.FileEnum.Video && _dmStore.share.get.syn.userId != args.userId) || (_dmStore.share.set.syn.status && _dmStore.share.set.syn.fType != _dmStore.file.FileEnum.Video && args.userId != _dmApi.user.userId)) {
                        _dmTool.tip.show("会场有人在协同中,不可操作！");
                        result = false;
                    }
                } break;
                // 控制人员协同
                case _dmStore.share.ShareEnum.syn: {
                    // 有人在同屏
                    if (_dmStore.share.get.same.status || _dmStore.share.set.same.status) {
                        _dmTool.tip.show("会场已经有人同屏中,不可操作！")
                        result = false;
                    }
                    // 有人在协同
                    else if ((_dmStore.share.get.syn.status && _dmStore.share.get.syn.fType != _dmStore.file.FileEnum.Video) || (_dmStore.share.set.syn.status && _dmStore.share.set.syn.fType != _dmStore.file.FileEnum.Video)) {
                        _dmTool.tip.show("会场有人在协同中,不可操作！");
                        result = false;
                    }
                } break;
            }
            res(result)
        })
    },
    // 同屏
    sameScreen: {
        // 点击同屏按钮，检测框，是否需要申请、确认
        checkBox: function () {
            // 单机版本限制同屏 大屏 远程信号功能
            if (dm.isDemo) {
                _dmTool.tip.show("处于离线模式，不可用！")
                return;
            }

            if (!logic.checkBoxBefore("sameScreen")) {
                return;
            }
            /** 正在同屏中 */
            if (state.set.same.status) {
                _dmTool.alertBox.show({
                    type: "info",
                    txt: i18next.t("您正在同屏中，确认取消同屏？"),
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "default",
                        fun: function () {
                            logic.sameScreen.end();
                        }
                    }],
                    isClose: true
                });
            }
            /** 未同屏时 */
            else {
                /** 在被同屏中时，触发返回同屏 */
                if (state.get.same.status) {
                    _dmTool.tip.show("正在打开发起人画面，请等待");
                    socket.send.enquireShareStatus();
                }
                else {
                    /** 是否需要申请 */
                    logic.apply.checkIsApply(
                        state.ShareEnum.same,
                        /** 无需要申请 */
                        function () {
                            _dmTool.alertBox.show({
                                type: "info",
                                txt: i18next.t("确认发起同屏，将自己画面同步显示于其他终端？"),
                                btn: [{
                                    t: "取消"
                                },
                                {
                                    t: "确认",
                                    style: "default",
                                    fun: function () {
                                        logic.sameScreen.start();
                                    }
                                }],
                                isClose: true
                            });
                        },
                        /** 找主持人申请 */
                        function () {
                            _dmTool.alertBox.show({
                                type: "info",
                                txt: i18next.t("发起同屏需主持人同意，确认继续发起同屏？"),
                                btn: [{
                                    t: "取消"
                                },
                                {
                                    t: "确认",
                                    style: "default",
                                    fun: function () {
                                        /** 当前人员正在请求协同中 */
                                        state.set.same.apply = true;
                                        /** 向主持人发送协同请求 */
                                        logic.apply.askHoster(state.ShareEnum.same);
                                        _dmTool.tip.show("申请主持同屏已发送");
                                    }
                                }],
                                isClose: true
                            });
                        }
                    );
                }
            }
        },
        // 开启
        start: function () {
            logic.getSameParmFun().then((_isOk) => {
                if (_isOk) {
                    logic.checkBoxAfter().then(async () => {

                        // 如果没有发起过推流，则检测系统对推流是否授权
                        if (!state.set.publistStatus) {
                            shareFun.startPublish();
                            await _dmClient.set.checkPublishReady();
                            state.set.publistStatus = true;
                        }

                        state.set.same.model = state.set.config.model;
                        state.set.same.modelConst.serverUrl = state.set.config.serverUrl;

                        state.set.same.status = true;
                        socket.send.sameOpen();
                        _dmTool.topMenu.topMenuStatus();

                        console.log("sameScreen start")
                    });
                }
            })
        },
        // 结束
        end: function () {
            socket.send.sameClose();
            if (!state.set.bigscreen.status) {
                if (state.set.syn.status && state.set.syn.fType == _dmStore.file.FileEnum.Video) {
                    _dmStore.video.setShareFun().close();
                }
            }
            state.set.same.status = false;
            shareFun.stopPublish();
            _dmTool.topMenu.topMenuStatus();
            console.log("sameScreen end")

            if (!state.set.bigscreen.status) {
                if (state.set.syn.status && state.set.syn.fType == _dmStore.file.FileEnum.Video) {
                    _dmStore.share.syn.end();
                }
            }
        },
        // 显示播放
        play: function () {
            if (state.get.same.model) {
                shareFun[state.get.same.model].startPlay(state.get.same.modelConst.serverUrl);
            }
            console.log("sameScreen play")
        },
        // 关闭播放
        stop: function () {
            if (state.get.same.model) {
                shareFun[state.get.same.model].stopPlay();
            }
            console.log("sameScreen stop")
        }
    },
    // 上大屏
    sameBigScreen: {
        // 点击上大屏按钮，检测框，是否需要申请、确认
        checkBox: function () {
            // 单机版本限制同屏 大屏 远程信号功能
            if (dm.isDemo) {
                _dmTool.tip.show("处于离线模式，不可用！")
                return;
            }
            if (!logic.checkBoxBefore("sameBigScreen")) {
                return;
            }
            /** 正在上大屏中 */
            if (state.set.bigscreen.status) {
                _dmTool.alertBox.show({
                    type: "info",
                    txt: i18next.t("您正在上大屏中，确认下大屏？"),
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "default",
                        fun: function () {
                            logic.sameBigScreen.end();
                        }
                    }],
                    isClose: true
                });
            }
            /** 未上大屏时 */
            else {
                // 确认要上大屏，申请或直接上
                var applyCheck = function () {
                    /** 是否需要申请 */
                    logic.apply.checkIsApply(
                        state.ShareEnum.bigscreen,
                        /** 无需要申请 */
                        function () {
                            _dmTool.alertBox.show({
                                type: "info",
                                txt: i18next.t("确认投大屏，将自己画面同步显示于大屏？"),
                                btn: [{
                                    t: "取消"
                                },
                                {
                                    t: "确认",
                                    style: "default",
                                    fun: function () {
                                        logic.sameBigScreen.start();
                                    }
                                }],
                                isClose: true
                            });
                        },
                        /** 找主持人申请 */
                        function () {
                            _dmTool.alertBox.show({
                                type: "info",
                                txt: i18next.t("发起上大屏需主持人同意，确认继续发起上大屏？"),
                                btn: [{
                                    t: "取消"
                                },
                                {
                                    t: "确认",
                                    style: "default",
                                    fun: function () {
                                        /** 当前人员正在请求协同中 */
                                        state.set.bigscreen.apply = true;
                                        /** 向主持人发送协同请求 */
                                        logic.apply.askHoster(state.ShareEnum.bigscreen);
                                        _dmTool.tip.show("申请主持投大屏已发送");
                                    }
                                }],
                                isClose: true
                            });
                        }
                    );
                }
                // 无大屏
                if (state.bigscreenIds.length == 0) {
                    _dmTool.tip.show("当前会议室无大屏端！");
                }
                // 会场有一个大屏
                else if (state.bigscreenIds.length == 1) {
                    state.set.bigscreen.bigscreenIds = state.bigscreenIds[0].id;
                    applyCheck();
                }
                // 会场有超过一个大屏
                else {
                    selectScreen.show(state.bigscreenIds, function (ids) {
                        state.set.bigscreen.bigscreenIds = ids;
                        applyCheck();
                    })
                }
            }
        },
        /**
         * 开启
         * 是否为数据协同上大屏
         */
        start: function (_isSyn) {
            logic.getSameParmFun().then(async (_isOk) => {
                if (_isOk) {

                    // 如果没有发起过推流，则检测系统对推流是否授权
                    if (!state.set.publistStatus) {
                        shareFun.startPublish();
                        await _dmClient.set.checkPublishReady();
                        state.set.publistStatus = true;
                    }

                    state.get.bigscreen.status = false;
                    state.set.bigscreen.model = state.set.config.model;
                    state.set.bigscreen.modelConst.serverUrl = state.set.config.serverUrl;

                    state.set.bigscreen.status = true;
                    socket.send.bigscreenOpen({
                        isSyn: _isSyn || state.set.syn.status
                    });
                    _dmTool.topMenu.topMenuStatus();
                    console.log("sameBigScreen start")
                }
            })
        },
        // 结束
        end: function () {

            if (!state.set.same.status) {
                if (state.set.syn.status && state.set.syn.fType == _dmStore.file.FileEnum.Video) {
                    _dmStore.video.setShareFun().close();
                }
            }

            state.set.bigscreen.status = false;

            socket.send.bigscreenClose();
            shareFun.stopPublish();
            _dmTool.topMenu.topMenuStatus();
            console.log("sameBigScreen end")

            if (!state.set.same.status) {
                if (state.set.syn.status && state.set.syn.fType == _dmStore.file.FileEnum.Video) {
                    _dmStore.share.syn.end();
                }
            }
        },
        // 显示播放
        play: function () {
            if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                if (state.get.bigscreen.model && _dmStore.share.get.bigscreen.bigscreenIds.indexOf(_dmApi.node.id) != -1) {
                    shareFun[state.get.bigscreen.model].startPlay(state.get.bigscreen.modelConst.serverUrl);
                }
            }
            console.log("sameBigScreen play")
        },
        // 关闭播放
        stop: function () {
            if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                if (state.get.bigscreen.model) {
                    shareFun[state.get.bigscreen.model].stopPlay();
                }
            }
            console.log("sameBigScreen stop")
        }
    },
    // 查看外部信号
    signal: {
        // 点击查看外部信号按钮，检测框，是否确认
        checkBox: function () {
            // 单机版本限制同屏 大屏 远程信号功能
            if (dm.isDemo) {
                _dmTool.tip.show("处于离线模式，不可用！")
                return;
            }
            if (!logic.checkBoxBefore("signal")) {
                return;
            }

            if (_dmStore.share.signalList.length > 0) {
                if (_dmStore.share.signalList.length > 1) {
                    // 选择信号源
                    selectSignal.show(state.signalList, function (_index) {
                        _dmTool.topMenu.btnStatus({ btn: "1", status: "default", time: true }, function () { });
                        logic.signal.open(_dmStore.share.signalList[_index].remote);
                    })
                }
                else {
                    _dmTool.alertBox.show({
                        type: "info",
                        txt: i18next.t("确认查看外接信号？(请确认信号已接入)"),
                        btn: [{
                            t: "取消",
                            fun: function () {
                                return;
                            }
                        },
                        {
                            t: "确认",
                            style: "default",
                            fun: function () {
                                _dmTool.topMenu.btnStatus({ btn: "1", status: "default", time: true }, function () { });
                                logic.signal.open(_dmStore.share.signalList[0].remote);
                            }
                        }],
                        isClose: true,
                        onClose: function () { return; }
                    });
                }
            }
            else {
                _dmTool.tip.show("会议室无外接信号！")
            }
        },

        // 查看
        open: function (_signal) {
            if (_signal) {
                if (_signal.type == dm.sysEnum.remoteSignalEnum.webrtc) {
                    state.signal.model = "srs";
                }
                else {
                    state.signal.model = "nginx";
                }
                state.signal.status = true;
                state.signal.url = _signal.url;
                console.log("打开信号：", state.signal.url);
                // openHarmony使用easyPlayer查看外部信号，其他使用应用端播放
                if (_dmTool.equipmentType.sysTypeItem != "openHarmony") {
                    // 使用应用端播放外部信号
                    _dmClient.set.signalOpen(state.signal.url);
                }
                else {
                    // openHarmony使用easyPlayer查看外部信号
                    shareFun['srs'].startPlay(state.signal.url);
                }
            }
            else {
                _dmTool.tip.show("信号源配置异常");
            }
            let logMemo = _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议打开远程信号";
            if (!_signal) {
                logMemo = _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议打开远程信号异常";
            }
            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.other,
                "logLevel": _signal ? _dmApi.config.enums.logLevelType?.info : _dmApi.config.enums.logLevelType?.error,
                "logTitle": "远程信号",
                "logMemo": logMemo,
                "sourceModule": "HOMES",
            })
        },
        // 关闭
        close: function () {
            state.signal.status = false;
            state.signal.model = "";
            state.signal.url = "";
            _dmClient.set.signalClose();

            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.other,
                "logLevel": _dmApi.config.enums.logLevelType?.info,
                "logTitle": "远程信号",
                "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议关闭远程信号",
                "sourceModule": "HOMES",
            })
        }
    },
    // 协同
    syn: {
        /**
         * 点击协同提示，文件、表格、图片
         * @param {*} fuid 文件fuid
         * @param {*} fType 协同文件类型
         * @param {*} switchDefaultModel 发起对应的模式，如H5无讨论模式，直接发起主持演示模式
         * @returns 
         */
        checkBox: function (fuid, fType, switchDefaultModel) {
            return new Promise(function (res, rej) {
                if (!logic.checkBoxBefore("syn")) {
                    res({ status: false })
                    return;
                }

                // 电子白板无需请求文件是否可以协同
                let isBlank = false;
                if (_dmStore.file.FileEnum.Blank == fType) {
                    isBlank = true;
                }

                let fileId = fuid.split("_")[0];
                _dmStore.file.searchFile(fileId, function (_fItem) {
                    if (!isBlank && dm.getIsProgressMeeting(true, _fItem.topicId)) {
                        res({})
                        return
                    }

                    /** 开启协同提示选择模式确认框 */
                    var shareFun = function (type) {

                        /** 取消协同按钮 */
                        var boxBtnExitFun = {
                            t: "取消协同",
                            style: "warning",
                            fun: function () {
                                res({ status: true, type: "exit" })
                            }
                        };
                        /** 主持模式按钮 */
                        var shareBtnFun1 = {
                            t: "主持模式",
                            style: "default",
                            fun: function () {
                                res({ status: true, type: "host" })
                            }
                        };
                        /** 讨论模式按钮 */
                        var shareBtnFun2 = {
                            t: "讨论模式",
                            style: "default",
                            fun: function () {
                                res({ status: true, type: "discuss" })
                            }
                        };

                        switch (type) {
                            /** 新发起 */
                            case "add":
                                if (switchDefaultModel) {
                                    _dmTool.alertBox.show({
                                        type: "info",
                                        txt: i18next.t("确认进行主持协同？"),
                                        btn: [{
                                            t: "取消",
                                            fun: function () {
                                                res({ status: true, type: "exit" })
                                            }
                                        },
                                        {
                                            t: "确认",
                                            style: "default",
                                            fun: function () {
                                                res({ status: true, type: "host" })
                                            }
                                        }],
                                        isClose: true,
                                        onClose: function () {
                                            res({ status: true, type: "exit" })
                                        }
                                    });
                                }
                                else {

                                    _dmTool.alertBox.show({
                                        type: "info",
                                        txt: i18next.t("请选择协同模式"),
                                        btn: [shareBtnFun1, shareBtnFun2],
                                        isClose: true,
                                        onClose: function () {
                                            res({ status: false })
                                        }
                                    });
                                }
                                break;
                            /** 发起中，修改模式 */
                            case "edit":
                                if (switchDefaultModel) {
                                    _dmTool.alertBox.show({
                                        type: "info",
                                        txt: i18next.t("确认取消当前协同?"),
                                        btn: [{
                                            t: "取消",
                                            fun: function () {
                                                res({ status: false })
                                            }
                                        },
                                        {
                                            t: "确认",
                                            style: "warning",
                                            fun: function () {
                                                res({ status: true, type: "exit" })
                                            }
                                        }],
                                        isClose: true,
                                        onClose: function () {
                                            res({ status: false })
                                        }
                                    });
                                }
                                else {
                                    if (state.set.syn.synControl) {
                                        _dmTool.alertBox.show({
                                            type: "info",
                                            txt: i18next.t("当前为协同-主持模式，请选择取消协同或变更模式"),
                                            btn: [boxBtnExitFun, shareBtnFun2],
                                            isClose: true,
                                            onClose: function () {
                                                res({ status: false })
                                            }
                                        });
                                    }
                                    else {
                                        _dmTool.alertBox.show({
                                            type: "info",
                                            txt: i18next.t("当前为协同-讨论模式，请选择取消协同或变更模式"),
                                            btn: [boxBtnExitFun, shareBtnFun1],
                                            isClose: true,
                                            onClose: function () {
                                                res({ status: false })
                                            }
                                        });
                                    }
                                }
                                break;
                        }
                    };

                    /** 判断当前人员是否已经在协同中 */
                    if (state.set.syn.status) {
                        shareFun("edit");
                    } else {
                        /** 是否需要申请 */
                        logic.apply.checkIsApply(
                            /** 协同文件 */
                            state.ShareEnum.syn,
                            /** 无需要申请 */
                            function () {
                                shareFun("add");
                            },
                            /** 找主持人申请 */
                            function () {

                                /** 发送协同申请 type 主持模式 || 讨论模式 */
                                var sendShareSameFun = function (e) {
                                    /** 当前人员正在请求协同中 */
                                    state.set.syn.apply = true;
                                    state.set.syn.synControl = e;
                                    state.set.syn.fuid = fuid || 0;
                                    state.set.syn.fType = fType;
                                    /** 向主持人发送协同请求 */
                                    logic.apply.askHoster(state.ShareEnum.syn);
                                    _dmTool.tip.show("申请主持协同已发送");
                                    res({ status: false })
                                }

                                if (switchDefaultModel) {
                                    _dmTool.alertBox.show({
                                        type: "info",
                                        txt: i18next.t("发起主持协同需主持人同意，确认继续发起主持协同？"),
                                        btn: [{
                                            t: "取消",
                                            fun: function () {
                                                res({ status: false })
                                            }
                                        },
                                        {
                                            t: "确认",
                                            style: "default",
                                            fun: function () {
                                                sendShareSameFun(true);
                                            }
                                        }],
                                        isClose: true,
                                        onClose: function () {
                                            res({ status: false })
                                        }
                                    });
                                }
                                else {
                                    _dmTool.alertBox.show({
                                        type: "info",
                                        txt: i18next.t("发起协同需主持人同意，确认继续发起协同（选择协同模式）？"),
                                        btn: [{
                                            t: "主持模式",
                                            style: "default",
                                            fun: function () {
                                                sendShareSameFun(true);
                                            }
                                        }, {
                                            t: "讨论模式",
                                            style: "default",
                                            fun: function () {
                                                sendShareSameFun(false);
                                            }
                                        }],
                                        isClose: true,
                                        onClose: function () {
                                            res({ status: false })
                                        }
                                    });
                                }
                            }
                        );
                    }
                }, isBlank)

            })
        },
        /** 当打开文件时 被协同 会主动退出并且保存当前打开的文件 */
        openShareSaveFile: function (callback) {
            /** 文件打开 */
            if ($(".fileDiv").length) {
                console.log("文件被打开！")

                $(".fileDiv").addClass("hide");

                return false
            }

            /** xlsx文件打开 */
            if ($("#xlsxPage").hasClass("active")) {

                console.log("xlsx文件被打开！")
                /** 退出xlsx文件 */
                _dmStore.xlsx.xlsxView.clear(function () {
                    if (callback) {
                        callback()
                    }
                })

                return false
            }

            /** 图片被打开 */
            if ($("#imgPage").hasClass("active")) {
                _dmStore.img.closeImg(function () {
                    if (callback) {
                        callback()
                    }
                })
                console.log("图片文件被打开！")

                return false
            }

            /** 视频被打开 */
            if ($("#videoPage").hasClass("active")) {
                dm.getModule("SPBF").then((moduleObj) => {
                    if (!moduleObj) return;
                    moduleObj.hide(function () {
                        if (callback) {
                            callback()
                        }
                    })
                })
                console.log("视频文件被打开！")

                return false
            }

            if (callback) {
                callback()
            }
        },
        // 开启协同
        start: function (args, callBack) {
            logic.checkBoxAfter(args.fType).then(() => {
                state.set.syn.status = true;
                state.set.syn.fuid = args.fuid;
                state.set.syn.fType = args.fType;
                logic.shareTipUi();
                _dmTool.topMenu.topMenuStatus();

                if (callBack) {
                    callBack()
                }
            })
        },
        // 关闭协同
        end: function () {
            state.set.syn.status = false;
            state.set.syn.fuid = "";
            state.set.syn.fType = "";
            logic.shareTipUi();
            _dmTool.topMenu.topMenuStatus();
        },
        // 控制模式切换
        synModel: function (e) {
            state.set.syn.synControl = e;
            logic.shareTipUi();
        },
        // 接收协同
        play: function (args) {
            // 接收协同状态
            state.get.syn.status = true;
            // 用户id
            state.get.syn.userId = args.userId;
            // 文件id_用户id
            state.get.syn.fuid = args.fuid;
            // 控制模式
            state.get.syn.synControl = args.synControl;
            // 协同文件类型 
            state.get.syn.fType = args.fType;
            // 协同时，是否为单独查看
            state.get.syn.isSingle = false;
            logic.shareTipUi();
            _dmTool.topMenu.topMenuStatus();
            // 关闭原文件
            _dmClient.set.wiCloseAllFiles();
        },
        // 接收协同停止
        stop: function () {
            // 接收协同状态 置否
            state.get.syn.status = false;
            // 用户id
            state.get.syn.userId = "";
            // 文件id_用户id
            state.get.syn.fuid = "";
            // 协同文件类型 
            state.get.syn.fType = "";
            // 协同时，是否为单独查看
            state.get.syn.isSingle = true;
            // 别人协同发起后，查看是否进行了二次确认
            state.get.syn.isCheck = false;
            logic.shareTipUi();
            _dmTool.topMenu.topMenuStatus();
        },
        // 被控制模式切换
        beSynModel: function (e) {
            state.get.syn.synControl = e;
            logic.shareTipUi();
        },
        // 是否在协同中
        hintQuitSynergy: function (_callback) {
            if (_dmStore.share.set.syn.status) {
                _dmTool.alertBox.show({
                    type: "info",
                    txt: i18next.t("当前正在协同中确认退出协同?"),
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "warning",
                        fun: function () {
                            if (_callback) {
                                _callback()
                            }
                        }
                    }],
                    isClose: true
                });
            }
            else {
                if (_callback) {
                    _callback()
                }
            }
        },
    },

    // 同屏、上大屏正常反馈
    success: {
        // 推流
        start: function () {
            _dmTool.tip.show("信号数据发送中!")
        },
        // 播放
        play: function () {
            _dmTool.tip.show("正在开启信号查看!")
        }
    },
    // 同屏、上大屏异常反馈
    error: {
        // 推流异常
        start: function () {

            if (state.set.bigscreen.status) {
                logic.sameBigScreen.end();
            }

            if (state.set.same.status) {
                logic.sameScreen.end();
            }

            state.set.bigscreen.status = false;
            state.set.same.status = false;

            _dmTool.tip.show("推流异常!")
        },
        // 播放异常
        play: function () {
            _dmTool.tip.show("播放异常!")
        }
    },

    /** 清空所有状态 判断当前 状态如果是 同屏 上大屏 协同 等功能开启就自动关闭 */
    clearShareType: function () {

        /** 判断是否是协同文件 */
        if (state.set.syn.status) {
            /** 表格 */
            if (state.set.syn.fType == _dmStore.file.FileEnum.Xlsx) {
                _dmStore.xlsx.xlsxView.shareBtnFun("exit")
            }
            /** 图片 */
            else if (state.set.syn.fType == _dmStore.file.FileEnum.Img) {
                dm.getModule("TPCK").then((moduleObj) => {
                    if (!moduleObj) return;
                    moduleObj.shareBtnFun("exit");
                    moduleObj.hide();
                })
            }
            /** 白板 */
            else if (state.set.syn.fType == _dmStore.file.FileEnum.Blank) {
                _dmStore.blank.blankView.shareBtnFun("exit")
            }
            /** PDFJS文档协同 */
            else if (state.set.syn.fType == _dmStore.file.FileEnum.Pdf) {
                var pdfId = state.set.syn.fuid.split("_");
                if (_dmStore.pdf.synFileIframe.contentWindow) {
                    _dmStore.pdf.synFileIframe.contentWindow.dmPdf.sendCloseShare(pdfId[0]);
                }
            }
            /** H5 */
            else if (state.set.syn.fType == _dmStore.file.FileEnum.H5) {
                if (_dmStore.h5.h5DemoObj) {
                    _dmStore.h5.h5DemoObj.shareBtnFun("exit");
                    _dmStore.h5.close();
                }
            }
            /** 文件 */
            else if (state.set.syn.fType == _dmStore.file.FileEnum.MuPdf) {
                // _dmStore.pdfold.fileViewList[0].shareBtnFun("exit");
            }
            /** 视频 */
            else if (state.set.syn.fType == _dmStore.file.FileEnum.Video) {
                _dmStore.video.setShareFun().close();
                dm.getModule("SPBF").then((moduleObj) => {
                    if (!moduleObj) return;
                    moduleObj.hide();
                })
            }
        }
        /** 关闭客户端打开的外部信号 */
        if (state.signal.status) {
            logic.signal.close();
        }
        /** 判断是否是同屏 */
        if (state.set.same.status) {
            /** 取消同屏 */
            logic.sameScreen.end()
        }
        /** 判断是否是上大屏 */
        if (state.set.bigscreen.status) {
            /** 取消同屏 */
            logic.sameBigScreen.end()
        }
        /** 判断是否是被同屏 关闭播放*/
        if (state.get.same.status && _dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen) {
            logic.sameScreen.stop()
        }
        state.get.same.apply = false;
        state.get.same.status = false;

        /** 判断是否是被上大屏 关闭播放 */
        if (state.get.bigscreen.status && _dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
            logic.sameBigScreen.stop()
        }
        state.get.bigscreen.apply = false;
        state.get.bigscreen.status = false;

        state.get.syn.status = false;
        state.set.syn.status = false;

        logic.shareTipUi();
        _dmTool.topMenu.topMenuStatus();

        // 矩阵情况下
        /** LVDS */
        // _dmClient.set.setHex("D50104DA0A");
        /** VGA */
        // _dmClient.set.setHex("D50102D80A");
        /** HDMI */
        // _dmClient.set.setHex("D50103D90A");
    },
};

// 同屏、上大屏，具体执行方法
const shareFun = {
    // 开始发起
    startPublish: function () {
        // 开启推流时，验证是否已经在推流中，防止重复推流
        if (!state.set.publistStatus) {
            shareFun[state.set.config.model].startPublish(state.set.config.serverUrl);
        }
    },
    // 结束发起
    stopPublish: function () {
        // 结束推流时，验证是否在同屏或上大屏，只有两者都取消时，才执行结束方法
        if (!state.set.same.status && !state.set.bigscreen.status) {
            state.set.publistStatus = false;
            shareFun[state.set.config.model].stopPublish();
        }
        else {
            console.log("推流还有用，不用结束！");
        }
    },
    // srs-webRTC
    srs: {
        // 开始推流
        startPublish: function (url) {
            _dmTool.srs.startPublish(url,
                // 成功
                function () {
                    logic.success.start();
                },
                // 失败
                function () {
                    logic.error.start();
                }
            );
        },
        // 停止推流 
        stopPublish: function () {
            _dmTool.srs.stopPublish();
        },
        // 开始播放流
        startPlay: function (url) {
            // url = "http://192.168.88.6:8085/live?port=1935&app=live&stream=live9527";
            // dmTool.easyPlayer.startPlay("http://192.168.88.6:8085/live?port=1935&app=live&stream=live9527");
            // dmTool.easyPlayer.startPlay("http://192.168.17.211:1936/live?app=live&stream=live200") 外部信号查看
            _dmTool.easyPlayer.startPlay(url,
                // 成功
                function () {
                    logic.success.play();
                },
                // 失败
                function () {
                    logic.error.play();
                }
            );
            // _dmTool.srs.startPlay(url,
            //     // 成功
            //     function () {
            //         logic.success.play();
            //     },
            //     // 失败
            //     function () {
            //         logic.error.play();
            //     }
            // );
        },
        // 关闭播放 
        stopPlay: function () {
            _dmTool.easyPlayer.stopPlay();
            // _dmTool.srs.stopPlay();
        },
        // 检查推流状态
        checkPublishState: function () {
            // 无
        },
        // 检查播放状态
        checkPlayerState: function () {
            // 无
        },
    },
    // nginx-RTMP
    nginx: {
        // 开始推流
        startPublish: function (url) {
            _dmClient.set.startRtmpPublish(url, state.set.config.systemTypeList);
        },
        // 停止推流 
        stopPublish: function () {
            _dmClient.set.stopRtmpPublish();
        },
        // 开始播放流
        startPlay: function (url) {
            var sendUserId = state.get.same.userId || 0;
            if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                sendUserId = state.get.bigscreen.userId;
            }
            var _name = _dmStore.user.getUserInfo(sendUserId).nickname;
            _dmClient.set.startRtmpPlay(url, _name);
        },
        // 关闭播放 
        stopPlay: function () {
            _dmClient.set.stopRtmpPlay();
        },
        // 检查推流状态
        checkPublishState: function () {
            _dmClient.set.checkRtmpPublishState();
        },
        // 检查播放状态
        checkPlayerState: function () {
            _dmClient.set.checkRtmpPlayerState();
        },
    }
};

const socket = {

    listen: function () {
        // 平板退出应用时，服务端会发送消息,终端会收到消息 平板最小化时，也会触发，不可用
        // _dmWebsocket.on("disconnect", function (_wsData) {
        //     // 当前会议中
        //     if (_wsData.data.Meeting == _dmStore.meeting.nowmeeting.id && _wsData.data.User) {
        //         var changeMenuStatus = false;
        //         // 协同的人是退出app的人
        //         if (_dmStore.share.get.syn.userId == _wsData.data.User) {
        //             if (!_dmStore.share.get.syn.isSingle) {
        //                 switch (_dmStore.share.get.syn.fType) {
        //                     // 表格
        //                     case _dmStore.file.FileEnum.Xlsx: {
        //                         // 无需处理
        //                     } break;
        //                     // 图片
        //                     case _dmStore.file.FileEnum.Img: {
        //                         dm.getModule("TPCK").then((moduleObj) => {
        //                             if (!moduleObj) return;
        //                             moduleObj.hide();
        //                         })
        //                     } break;
        //                     // 白板
        //                     case _dmStore.file.FileEnum.Blank: {
        //                         // 无需处理
        //                     } break;
        //                     // pdfjs文档
        //                     case _dmStore.file.FileEnum.Pdf: {
        //                         /** 关闭协同的文件 */
        //                         $("#fileId" + _dmStore.share.get.syn.fuid).remove();
        //                     } break;
        //                     // MuPdf文档
        //                     case _dmStore.file.FileEnum.MuPdf: {
        //                         // 暂不处理
        //                     } break;
        //                     // 视频
        //                     case _dmStore.file.FileEnum.Video: {
        //                         dm.getModule("SPBF").then((moduleObj) => {
        //                             if (!moduleObj) return;
        //                             moduleObj.hide();
        //                         })
        //                     } break;
        //                     // H5
        //                     case _dmStore.file.FileEnum.H5: {
        //                         _dmStore.h5.close();
        //                     } break;
        //                 }
        //             }
        //             _dmStore.share.get.syn.status = false;
        //             _dmStore.share.get.syn.userId = "";
        //             changeMenuStatus = true;
        //         }
        //         // 同屏的人是退出app的人
        //         if (_dmStore.share.get.same.userId == _wsData.data.User) {
        //             _dmStore.share.sameScreen.stop();
        //             _dmStore.share.get.same.status = false;
        //             _dmStore.share.get.same.userId = "";

        //             // 同屏时，在播放视频
        //             if (_dmStore.share.get.syn.fType == _dmStore.file.FileEnum.Video) {
        //                 dm.getModule("SPBF").then((moduleObj) => {
        //                     if (!moduleObj) return;
        //                     moduleObj.hide();
        //                 })
        //             }
        //             changeMenuStatus = true;
        //         }
        //         // 上大屏的人是退出app的人
        //         if (_dmStore.share.get.bigscreen.userId == _wsData.data.User) {
        //             _dmStore.share.sameBigScreen.stop();
        //             _dmStore.share.get.bigscreen.status = false;
        //             _dmStore.share.get.bigscreen.userId = "";
        //             changeMenuStatus = true;
        //         }

        //         if (changeMenuStatus) {
        //             logic.shareTipUi();
        //             _dmTool.topMenu.topMenuStatus();
        //         }
        //     }
        // })
        /** 普通人向主持人申请同屏、协同、上大屏，接收在线终端及大屏等设备状态 */
        _dmWebsocket.on("enquireShareStatus", function (_wsData) {

            // 询问终端、用户
            var _nodeId = _wsData.data.nodeId;
            var _userId = _wsData.userIdFrom;
            var _ask = _wsData.data.ask;
            var _type = _wsData.data.type;

            /** 用户或会议必须存在 */
            if (!_dmStore.login.judgeSeat) {
                return;
            }
            console.log("收到用户询问同屏、上大屏、协同是否开启!")

            // 同屏中
            if (state.set.same.status && (_type == "sameScreen" || _type == "")) {
                socket.send.sameOpen(_userId, _nodeId);
                /** 视频协同 */
                // if (state.set.syn.status && state.set.syn.fType == _dmStore.file.FileEnum.Video) {
                //     setTimeout(function () { 
                //         var fid = state.set.syn.fuid.split("_")
                //         _dmStore.video.setShareFun().open(fid[0], _userId);
                //     }, 3000)
                // }
            }
            // 上大屏中
            if (state.set.bigscreen.status && (_type == "sameBigScreen" || _type == "")) {
                socket.send.bigscreenOpen({
                    isSyn: _dmStore.share.set.syn.status,
                    userId: _userId,
                    nodeId: _nodeId
                });
            }
            // 协同中
            if (state.set.syn.status && (_type == "syn" || _type == "")) {
                /** 表格协同 */
                if (state.set.syn.fType == _dmStore.file.FileEnum.Xlsx) {
                    _dmStore.xlsx.setShareFun(_dmStore.xlsx.XlsxEnum.Open, { userId: _userId, nodeId: _nodeId }, _ask);
                }
                /** 图片协同 */
                else if (state.set.syn.fType == _dmStore.file.FileEnum.Img) {
                    dm.getModule("TPCK").then((moduleObj) => {
                        moduleObj.shareImgFun(_dmStore.img.ImgEnum.Open, { userId: _userId, nodeId: _nodeId }, _ask)
                    })
                }
                /** 白板协同 */
                else if (state.set.syn.fType == _dmStore.file.FileEnum.Blank) {
                    // 将当前协同文件,单独向询问者发送协同命令
                    /** askType是否为主动问 */
                    _dmStore.blank.isShareCheckFun(function (e) {
                        _dmStore.blank.blankView.state.fv._share().OpenShareLate({ userId: _userId, nodeId: _nodeId }, _ask);
                    });
                }
                /** PDFJS文档协同 */
                else if (state.set.syn.fType == _dmStore.file.FileEnum.Pdf) {
                    var pdfId = state.set.syn.fuid.split("_");
                    if (_dmStore.pdf.synFileIframe.contentWindow) {
                        _dmStore.pdf.synFileIframe.contentWindow.dmPdf.singleSendShare(pdfId[0], state.set.syn.synControl, { userId: _userId, nodeId: _nodeId }, _ask);
                    }
                }
                /** 文档协同 */
                else if (state.set.syn.fType == _dmStore.file.FileEnum.MuPdf) {
                    /** 将当前协同文件,单独向询问者发送协同命令 */
                    //     fileArr.forEach(_item => {
                    //         if (_item.pdfView && _item.pdfView._action.isShare && _item.pdfView.fuid == _item.pdfView.id + "_" + _dmApi.user.id) {
                    //             /** 当前定位 */
                    //             var nowPageTop = _item.pdfView._getCurrentPst();
                    //             _item.setShare(STEnum.OpenShare, { pageTop: nowPageTop.pageTop });
                    //         }
                    //     })
                    _dmStore.mupdf.synFile?.singleSendShare(state.set.syn.synControl, { userId: _userId, nodeId: _nodeId }, _ask);
                }
                /** H5协同 */
                else if (state.set.syn.fType == _dmStore.file.FileEnum.H5) {
                    _dmStore.h5.setShareFun(_dmStore.h5.STEnum.OpenShare, { userId: _userId, nodeId: _nodeId });
                }
            }

            /** 休会中 并且 是主持人 */
            if (state.isAdjourn && _dmStore.user.isHost && _type == "") {
                /** 控制他人进入休会 */
                dm.getModule("ZCKZ").then((moduleObj) => {
                    if (!moduleObj) return;

                    var sendData = {}
                    sendData.moduleName = "XHYM"
                    sendData.user = _dmApi.user.id;
                    sendData.status = state.isAdjourn;

                    moduleObj.send.sendFun(encodeURI(JSON.stringify(sendData)));
                })
            }

            /** 未取消欢迎页 并且 是主持人 */
            if (state.isWelcome && _dmStore.user.isHost && _type == "") {
                /** 控制他人进入休会 */
                dm.getModule("ZCKZ").then((moduleObj) => {
                    if (!moduleObj) return;

                    var sendData = {}
                    sendData.moduleName = "HYY"
                    sendData.user = _dmApi.user.id;
                    sendData.status = state.isWelcome;

                    moduleObj.send.sendFun(encodeURI(JSON.stringify(sendData)));
                })
            }
        });
        /** 普通人向主持人申请同屏、协同、上大屏 */
        _dmWebsocket.on("hostApply", function (_wsData) {

            /** 用户或会议必须存在 */
            if (!_dmStore.login.judgeSeat) {
                return;
            }

            if (_dmStore.user.isHost) {
                logic.apply.hosterGetAsk(_wsData.data);
            }
        });
        /** 主持人回复发起人的申请 */
        _dmWebsocket.on("hostCheck", function (_wsData) {

            /** 申请者为自己 或 自己是主持人 */
            if (_wsData.data.applyUser == _dmApi.user.id || _dmStore.user.isHost) {
                logic.apply.hosterBackAsk(_wsData.data);
            }
        });
        /** 有人开启同屏 */
        _dmWebsocket.on("nodeSameScreen", function (_wsData) {
            var _data = _wsData.data;

            /** 用户或会议必须存在 */
            if (!_dmStore.login.judgeSeat) {
                return;
            }

            // 存储同屏用户信息
            state.get.same.status = true;
            state.get.same.userId = _data.userId;
            state.get.same.model = _data.model;
            state.get.same.modelConst = _data.modelConst;

            // 隐藏其他文件
            _dmStore.file.hideAllFile();

            // 关闭原文件
            _dmClient.set.wiCloseAllFiles();
            // 非大屏
            if (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen) {

                // 进行记录日志
                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.other,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "同屏",
                    "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议接收同屏",
                    "sourceModule": "HOMES",
                })

                _dmClient.set.signalClose();

                logic.sameScreen.play();
            }

            _dmTool.topMenu.topMenuStatus();
            logic.shareTipUi();
        });
        /** 有人关闭同屏 */
        _dmWebsocket.on("nodeCloseSameScreen", function (_wsData) {

            /** 用户或会议必须存在 */
            if (!_dmStore.login.judgeSeat) {
                return;
            }

            // 非大屏
            if (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen) {
                logic.sameScreen.stop();

                // 下大屏时 之前同步了视频的情况下，关闭视频
                if (_dmStore.share.get.syn.status && _dmStore.share.get.syn.fType == _dmStore.file.FileEnum.Video) {
                    dm.getModule("SPBF").then((moduleObj) => {
                        if (!moduleObj) return;
                        moduleObj.hide();
                    })

                    state.get.syn.status = false;
                    state.get.syn.userId = "";
                }
            }

            // 清除同屏用户信息
            state.get.same.status = false;
            state.get.same.userId = "";
            state.get.same.model = "";
            state.get.same.modelConst = {
                serverUrl: ""
            };

            _dmTool.topMenu.topMenuStatus();
            logic.shareTipUi();

        });
        /** 有人上大屏 */
        _dmWebsocket.on("nodeUpBigScreen", function (_wsData) {
            var _data = _wsData.data;
            // 重置自身上大屏状态
            state.set.bigscreen.status = false;
            // 存储同屏用户信息
            state.get.bigscreen.status = true;
            state.get.bigscreen.userId = _data.userId;
            state.get.bigscreen.bigscreenIds = _data.bigscreenIds;
            state.get.bigscreen.model = _data.model;
            state.get.bigscreen.modelConst = _data.modelConst;

            // 是大屏 同时 用户上的大屏中包含自己 
            if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen && _dmStore.share.get.bigscreen.bigscreenIds.indexOf(_dmApi.node.id) != -1) {
                // 不是视频同屏 不是协同顶大屏
                if (!_data.isVideo && !_data.isSyn) {
                    logic.sameBigScreen.play();
                }
                else if (_data.isSyn) {
                    // 让用户补发协同命令
                    socket.send.enquireShareStatus(true, "syn");
                }

                logic.shareTipUi();
            }

            _dmTool.topMenu.topMenuStatus();
        });
        /** 有人下大屏 */
        _dmWebsocket.on("nodeDownBigScreen", function (_wsData) {

            // 是大屏
            if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen && _dmStore.share.get.bigscreen.bigscreenIds.indexOf(_dmApi.node.id) != -1) {
                logic.sameBigScreen.stop();

                // 下大屏时 之前同步了视频的情况下，关闭视频
                if (_dmStore.share.get.syn.status) {

                    switch (_dmStore.share.get.syn.fType) {
                        // 表格
                        case _dmStore.file.FileEnum.Xlsx: {
                            /** xlsx文件打开 */
                            if ($("#xlsxPage").hasClass("active")) {
                                /** 退出xlsx文件 */
                                _dmStore.xlsx.xlsxView.clear(function () { })
                            }
                        } break;
                        // 图片
                        case _dmStore.file.FileEnum.Img: {
                            dm.getModule("TPCK").then((moduleObj) => {
                                if (!moduleObj) return;
                                moduleObj.hide();
                            })
                        } break;
                        // 白板
                        case _dmStore.file.FileEnum.Blank: {
                            // 无需处理
                        } break;
                        // pdfjs文档
                        case _dmStore.file.FileEnum.Pdf: {
                            /** 关闭协同的文件 */
                            $("#fileId" + _dmStore.share.get.syn.fuid).remove();
                        } break;
                        // MuPdf文档
                        case _dmStore.file.FileEnum.MuPdf: {
                            /** 关闭协同的文件 */
                            $("#fileId" + _dmStore.share.get.syn.fuid).remove();
                        } break;
                        // 视频
                        case _dmStore.file.FileEnum.Video: {
                            dm.getModule("SPBF").then((moduleObj) => {
                                if (!moduleObj) return;
                                moduleObj.hide();
                            })
                        } break;
                        // H5
                        case _dmStore.file.FileEnum.H5: {
                            _dmStore.h5.close();
                        } break;
                    }

                    // 清除下大屏用户信息
                    state.get.syn.status = false;
                    state.get.syn.userId = "";
                    state.get.syn.model = "";
                }
            }

            // 清除下大屏用户信息
            state.get.bigscreen.status = false;
            state.get.bigscreen.userId = "";
            state.get.bigscreen.bigscreenIds = [];
            state.get.bigscreen.model = "";
            state.get.bigscreen.modelConst = {
                serverUrl: ""
            };

            _dmTool.topMenu.topMenuStatus();
            logic.shareTipUi();
        });

        /** 有人让人下大屏 被顶替之类的情况 */
        _dmWebsocket.on("askNodeDownBigScreen", function (_wsData) {
            if (_dmApi.node.nodeType != dm.sysEnum.nodeType.bigScreen) {
                logic.sameBigScreen.end();
            }
        });
    },
    send: {
        /**
         * 参会端进入系统后发送询问命令，告知其他终端当前终端信息，回收同屏、协同、上大屏的信息
         * @param {*} _ask 是否为主动询问
         * @param {*} _type 想要反馈的信息类型，如syn,只询问协同消息
         */
        enquireShareStatus: function (_ask, _type) {
            var _data = {
                // 用户id
                userId: _dmApi.user.id,
                // 终端id
                nodeId: _dmApi.node.id,
                // 是否为主动询问
                ask: _ask || false,
                // 想要反馈的信息类型，如syn,只询问协同消息
                type: _type || ""
            }
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("enquireShareStatus", encodeURI(JSON.stringify(_data)), null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow")
        },
        /** 向主持人申请 协同、同屏、上大屏 */
        hostApply: function (e) {
            var data = {
                "model": e,
                "userId": _dmApi.user.id,
                "nickName": _dmApi.user.nickname
            };

            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("hostApply", encodeURI(JSON.stringify(data)), null, _dmStore.meeting.nowmeeting.id, null, _dmStore.user.hosterIds, null, "Allow");
        },
        /** 申请协同，主持人反馈 */
        hostCheck: function (data) {
            var userIds = [data.applyUser];
            var sendUserIds = [...userIds, ..._dmStore.user.hosterIds];
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("hostCheck", encodeURI(JSON.stringify(data)), null, _dmStore.meeting.nowmeeting.id, null, sendUserIds, null, "Allow");
        },
        /**
         * 开启同屏
         * @param {*} _userId 指定用户
         * @param {*} _nodeId 指定终端
         */
        sameOpen: function (_userId, _nodeId) {
            var seeVideo = $("#videoPage").hasClass("active");
            var _data = {
                userId: _dmApi.user.id,
                // 同屏模式
                model: state.set.same.model,
                // 同屏参数
                modelConst: state.set.same.modelConst,
                // 是否同屏时在看视频
                isVideo: seeVideo
            };

            // 进行记录日志
            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.other,
                "logLevel": _dmApi.config.enums.logLevelType?.info,
                "logTitle": "同屏",
                "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议发起同屏",
                "sourceModule": "HOMES",
            })

            if (_userId) {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("nodeSameScreen", encodeURI(JSON.stringify(_data)), null, _dmStore.meeting.nowmeeting.id, null, [_userId], [2, 3, 4], "Allow")
            } else if (_nodeId) {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("nodeSameScreen", encodeURI(JSON.stringify(_data)), null, _dmStore.meeting.nowmeeting.id, [_nodeId], null, [2, 3, 4], "Allow")
            } else {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("nodeSameScreen", encodeURI(JSON.stringify(_data)), null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow")
            }
            // 同屏在看视频，发送视频协同
            if (seeVideo) {
                // 加延时器防止流还没播导致接收方不会关闭推流播放
                setTimeout(() => {
                    _dmStore.video.setShareFun().open(_dmStore.video.seeVideoId, _userId);
                }, 3000);
            }
        },
        // 关闭同屏
        sameClose: function () {
            // 进行记录日志
            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.other,
                "logLevel": _dmApi.config.enums.logLevelType?.info,
                "logTitle": "同屏",
                "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议关闭同屏",
                "sourceModule": "HOMES",
            })
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("nodeCloseSameScreen", null, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow")
        },
        /**
         * 开启上大屏
         * @param {*} _userId 指定用户
         * @param {*} _nodeId 指定终端
         */
        bigscreenOpen: function (param) {
            var _isSyn = param.isSyn;
            // 指定用户
            var _userId = param.userId;
            // 指定终端
            var _nodeId = param.nodeId;

            var seeVideo = $("#videoPage").hasClass("active");
            // 如果未选择，默认所有
            var screenIds = [];
            if (state.set.bigscreen.bigscreenIds.length > 0) {
                screenIds = state.set.bigscreen.bigscreenIds;
            }
            else {
                screenIds = state.bigscreenIds.map((item) => { return item.id });
            }
            var _data = {
                userId: _dmApi.user.id,
                // 同屏模式
                model: state.set.bigscreen.model,
                // 同屏参数
                modelConst: state.set.bigscreen.modelConst,
                // 投屏ids
                bigscreenIds: screenIds,
                // 是否同屏时在看视频
                isVideo: seeVideo,
                // 是否为发起协同，文件等，发起协同顶其他人上大屏时
                isSyn: _isSyn
            };
            // 进行记录日志
            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.other,
                "logLevel": _dmApi.config.enums.logLevelType?.info,
                "logTitle": "大屏",
                "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议上大屏",
                "sourceModule": "HOMES",
            })
            if (_userId) {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("nodeUpBigScreen", encodeURI(JSON.stringify(_data)), null, _dmStore.meeting.nowmeeting.id, null, [_userId], [2, 3, 4], "Allow")
            } else if (_nodeId) {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("nodeUpBigScreen", encodeURI(JSON.stringify(_data)), null, _dmStore.meeting.nowmeeting.id, [_nodeId], null, [2, 3, 4], "Allow")
            } else {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("nodeUpBigScreen", encodeURI(JSON.stringify(_data)), null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow")
            }
            // 上大屏在看视频，发送视频协同
            if (seeVideo) {
                setTimeout(() => {
                    _dmStore.video.setShareFun().open(_dmStore.video.seeVideoId, _userId);
                }, 3000);
            }
        },
        /** 关闭上大屏 */
        bigscreenClose: function () {
            // 进行记录日志
            _dmApi.user.setUploadLog({
                "logEvent": _dmApi.config.enums.logEventType?.other,
                "logLevel": _dmApi.config.enums.logLevelType?.info,
                "logTitle": "大屏",
                "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议下大屏",
                "sourceModule": "HOMES",
            })
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("nodeDownBigScreen", null, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow")
        },
        /**
         * 让人下大屏
         * @param {*} _userId 指定用户
         */
        askUserBigscreenClose: function (_userId) {
            if (_userId) {
                _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("askNodeDownBigScreen", null, null, _dmStore.meeting.nowmeeting.id, null, _userId, [2, 3, 4], "Allow")
            }
        },
        // 切换协同模式
        fileShareMode: function (_data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shareModel", encodeURI(JSON.stringify(_data)), null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow")
        }
    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmClient = objectArg.dmClient;
        _dmApi = objectArg.dmApi;
        _dmStore = objectArg.dmStore;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic, socket);
export default moduleExport;