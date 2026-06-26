/** 切换会议页面 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "主持切换会议",
        /** 模块标识 */
        nickTitle: "QHHY",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    },
};
/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#switchMeeting",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 会议列表 */
        list: [{
            id: "1",
            title: "无纸化软件系统发布会",
            room: "总部四楼会议室",
            otime: "2020/12/12 14:00:00",
            ctime: "2020/12/12 16:00:00",
            /** 0未开始,1进行中,2已结束 */
            status: "1",
            /** 参会人员 */
            user: ["李白", "白居易", "苏轼"]
        }],
        // 发送websocket的人员ids
        userIds: [],
        // 发送websocket的会议室编号
        roomNos: [],
        // 切换会议或者开始会议的 会议id
        currentMeetingId: "",
        // 要切换的会议室下进行中的会议列表
        roomsProgressMeeting: [],
    },

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html("<div id='switchMeeting' class='listpage'></div>");
        }
        /** 数据更新 */
        this.themeFun();
    },
    /** 主题样式 */
    themeFun: function () {
        /** 任务栏为按钮时 */
        if (_dmTool.taskbar.isBar) {
            $(this.self).addClass("logoHide");
        } else {
            $(this.self).addClass("logoShow");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        this.state.list = obj.list;
        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        var that = this;
        $(this.self).parent().addClass("active");

        var tT = $(this.self);
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });

        this.domFun();
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {
        if (this.vm) {
            this.vm.unmount();
        }
        if ($(this.self)) {
            $(this.self).removeClass("vueMounted");
        }
    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;
        /** 是否已初始化过，load页面时是否需要重复初始化 */
        if (!$(that.self).hasClass("vueMounted")) {
            that.vm = Vue.createApp({
                data() {
                    return {
                        /** 议题列表 */
                        list: [],
                        /** 会议状态 */
                        meetingStatus: dm.sysEnum.meetingStatus,
                        /** 当前展开的项 */
                        showPos: -1
                    }
                },
                template: `
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>{{backTxt("返回")}}</span>
                        </div>
                    </div>
                    <div class="listpageMain">
                        <div>
                            <div v-for="(item,index) in list" :class="['itemLi',{'active':index==0}]">
                                <div class="itemLiTop">
                                    <div class="itemLiTopL">
                                        <div class="itemLiTopLTxt">
                                            <span class="topTag"></span>
                                            <span>
                                                <span>{{item.meetingName}}</span>
                                                <label v-if="item.status == meetingStatus.notStarted" class="status0">{{backTxt("未开始")}}</label>
                                                <label v-if="item.status == meetingStatus.progress" class="status1">{{backTxt("进行中")}}</label>
                                                <label v-if="item.status == meetingStatus.ended" class="status2">{{backTxt("已结束")}}</label>
                                                <label v-if="item.status == meetingStatus.prepare" class="status1">{{backTxt("预开始")}}</label>
                                            </span>
                                        </div>
                                    </div>
                                    <div class="itemLiTopR">
                                        <span></span>
                                    </div>
                                </div>
                                <div class="itemLiMainF infoBoxDiv" :style="{'display':index>0?'none':''}">
                                    <label class="itemMainFT">{{backTxt("参会人员：")}}</label>
                                    <div class="itemLiMainFTxt">
                                        <span v-if="item.meetingUsers.length==0">{{backTxt("当前无参会人员")}}</span>
                                        <span v-else>
                                            <span v-for="(user,index) in item.meetingUsers" :key="index">{{index>0?"、":""}}{{user}}</span>
                                        </span>
                                    </div>
                                    <div class="itemMainFB">
                                        <div class="itemMainFBTxt">
                                            {{backTxt("参会人数：")}}<span>{{backTxt("共")}}{{item.meetingUsers.length}}{{backTxt("人")}}</span>
                                            {{backTxt("时间：")}}<span>{{getMeetingTime(item)}}</span>
                                            {{backTxt("会议室：")}}<span>{{getRoomNames(item.roomNames)}}</span>
                                        </div>
                                        <div class="itemMainFBBtn" :data-id="item.id">
                                            <li v-if="item.status != meetingStatus.progress && item.status != meetingStatus.prepare" class="btnStyle1 btn" data-type="change"><i></i><span>{{backTxt("切换会议")}}</span></li>
                                            <li v-if="item.status == meetingStatus.prepare" class="btnStyle1 btn" data-type="start"><i></i><span>{{backTxt("开始会议")}}</span></li>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <i class="bottomLogo"></i>`,
                created() { },
                mounted() {
                    /** vue初始化完成 */
                    $(that.self).addClass("vueMounted");

                },
                methods: {
                    // 返回文本
                    backTxt: function (txt) {
                        return i18next.t(txt);
                    },
                    /** 获取会议时间 */
                    getMeetingTime: (item) => {
                        return _dmTool.timeStatus.formatDate(item.openTime, 7) + " " + _dmTool.timeStatus.formatDate(item.openTime, 3) + "-" + _dmTool.timeStatus.formatDate(item.closeTime, 3);
                    },
                    /** 获取会议室名称 */
                    getRoomNames: (itemRoomName) => {
                        var roomNameStr = "";
                        if (itemRoomName && itemRoomName.length > 0) {
                            for (var i = 0; i < itemRoomName.length; i++) {
                                if (i > 0) {
                                    roomNameStr += ",";
                                }
                                roomNameStr += itemRoomName[i];
                            }
                        }
                        return roomNameStr;
                    }
                },
                computed: {
                },
                /** 数据变化 */
                updated() {
                    that.eventFun();

                    /*默认展开第一个议题*/
                    // if (this.showPos < 0) {
                    //     this.showPos = 0;
                    // }
                    // that.listClickFun(this.showPos, this.showPos == 0);
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }
        that.vueObj.list = [];
        that.vueObj.list = that.state.list;
    },
    /** 展开闭合 */
    listClickFun: function (i, t) {
        dm.listClickFun($(this.self), i, t);
    },
    /** 事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }

        /** 返回 */
        clickFun(".topBarBack", function () {
            that.trigger("reback", {});
        });

        /** 列表展开 */
        clickFun(".itemLiTop", function (_this, _index) {
            that.vueObj.showPos = _index;
            that.listClickFun(_index);
        });

        /** 功能按钮 */
        clickFun(".btn", function (_this, _index) {
            var mid = $(_this).parent().attr("data-id");
            var mtype = $(_this).attr("data-type");
            view.state.userIds = [];
            view.state.roomNos = [];
            view.state.list.map((item) => {
                if (item.id == mid) {
                    view.state.userIds = item.userlistIds;
                    view.state.roomNos = item.roomNos;
                }
            })

            that.trigger("meetingClick", {
                id: mid,
                type: mtype,
            })
        })
    }
};

/** 模块业务 */
const logic = {
    /**
     * 显示界面
     * @param {String} _dom jquery容器对象
     * @param {Object} _data 数据传参
     */
    show(_dom, _data) {
        view.init(_dom);

        /** 查询当前所有的议题接口 */
        _dmStore.meeting.meetingAllFunCcco(async function () {
            var meetingListHost = [];
            var getMeetingList = async function () {
                return await Promise.all(_dmApi.meetings.map(async (_meeting) => {
                    return await _meeting.getAttendingUsers().then(async (_users) => {
                        return await Promise.all(_users.map(async _user => {
                            if (_user.id == _dmApi.user.id) {
                                if (_user.participateRole.id) {
                                    return await _dmApi.config.getUserPermiss(_user.participateRole.id).then(async _permiss => {
                                        return await Promise.all(_permiss.permissions.map((_permiss_item) => {
                                            // 查询主持审批权限
                                            if (_permiss_item == "P_AdminMenu_Use") {
                                                meetingListHost.push(_meeting);
                                                return
                                            }
                                        }))
                                    })
                                }
                                else {
                                    return
                                }
                            }
                        }))
                    })
                }))
            }

            getMeetingList().then(() => {
                var endMeetingListHost = [];
                meetingListHost.forEach(item => {

                    // 取对应会议的会议室名称，并判断是否在同一会议室内的会议
                    item.roomNos.forEach(roomItem => {
                        item.roomNames = [];
                        _dmApi.config.rooms.forEach(configRoomItem => {
                            if (roomItem == configRoomItem.roomNo) {
                                item.roomNames.push(configRoomItem.name);
                                if (_dmStore.meeting.nowmeeting.roomNos.includes(roomItem)) {
                                    endMeetingListHost.push(item);
                                }
                            }
                        })
                    })
                    // 参会人员
                    var userlistArr = [];
                    // 参会人员id
                    item.userlistIds = [];
                    var isFlag = true;
                    for (var i = 0; i < item.topics.length; i++) {
                        for (var j = 0; j < item.topics[i].users.length; j++) {
                            userlistArr.push(item.topics[i].users[j].nickname);
                            // 获取进行中的议题下人员id
                            if (item.topics[i].status == dm.sysEnum.topicStatus.progress) {
                                isFlag = false;
                                item.userlistIds.push(item.topics[i].users[j].id)
                            }
                        }
                    }
                    // 没有进行中的议题时取第一个议题下的人员ids
                    if (isFlag) {
                        for (let index = 0; index < item.topics[0].users.length; index++) {
                            item.userlistIds.push(item.topics[0].users[index].id)
                        }

                    }

                    function uniqueArray(arr) {
                        return arr.filter((value, index, self) => {
                            return self.indexOf(value) === index;
                        });
                    }
                    item.meetingUsers = uniqueArray(userlistArr);
                });

                /** 数据初始化 */
                view.dataFun({
                    list: endMeetingListHost
                });

            });
        })

        /** 返回 */
        view.on("reback", function (args) {
            dm.backPageFun();
        })

        /** 功能按钮 */
        view.on("meetingClick", function (args) {
            switch (args.type) {

                /** 开始 */
                case "start":

                    _dmTool.alertBox.show({
                        type: "warning",
                        txt: i18next.t("确认开始此会议？"),
                        btn: [{
                            t: "取消"
                        },
                        {
                            t: "确认",
                            style: "warning",
                            fun: function () {
                                logic.switchMeetingFunCcco(args.id)
                                view.state.list.map((item)=>{
                                    if (item.id == args.id) {
                                        _dmApi.user.setUploadLog({
                                            "logEvent": _dmApi.config.enums.logEventType?.other,
                                            "logLevel": _dmApi.config.enums.logLevelType?.info,
                                            "logTitle": "切换会议",
                                            "logMemo": _dmApi.user.nickname + "开启" + item.meetingName + "会议",
                                            "sourceModule": "HOST-QHHY",
                                        })
                                    }
                                })
                            }
                        }],
                        isClose: true
                    });
                    break;

                /** 切换 */
                case "change":
                    _dmTool.alertBox.show({
                        type: "warning",
                        txt: i18next.t("确认切换到此会议？"),
                        btn: [{
                            t: "取消"
                        },
                        {
                            t: "确认",
                            style: "warning",
                            fun: function () {

                                if(dm.isDemo){
                                    _dmTool.tip.show("会议切换成功！");
                                    return 
                                }

                                logic.checkMeetingFunCcco(args.id)

                                view.state.list.map((item)=>{
                                    if (item.id == args.id) {
                                        _dmApi.user.setUploadLog({
                                            "logEvent": _dmApi.config.enums.logEventType?.other,
                                            "logLevel": _dmApi.config.enums.logLevelType?.info,
                                            "logTitle": "切换会议",
                                            "logMemo": _dmApi.user.nickname + "切换" + item.meetingName + "会议",
                                            "sourceModule": "HOST-QHHY",
                                        })
                                    }
                                })
                            }
                        }],
                        isClose: true
                    });
                    break;
            }
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    /** 切换会议接口 */
    checkMeetingFunCcco(meetingId) {
        var params = {
            meetingStatuses: [
                dm.sysEnum.meetingStatus.progress,
            ]
        }
        // 获取会议室中进行中的会议
        _dmApi.node.getProgressMeetings(params, view.state.roomNos).then((res) => {
            view.state.roomsProgressMeeting = _dmApi.meetings;
            _dmStore.meeting.nowmeeting.setMeetingStatus(meetingId).then((res) => {

                if (res.code == 0) {
                    _dmTool.tip.show("会议状态已变更！");
                    // 发送切换会议的命令
                    logic.changesMeetingType(meetingId);
                }

            })
        });

    },

    /** 根据会议时间偏差过大显示是否转为预开始会议 */
    judgeMeetingTime(meetingId) {

        _dmTool.alertBox.show({
            type: "info",
            txt: i18next.t("您选择的会议开始时间距离现在还比较早，您可以选择预开始或者开始会议！"),
            btn: [{
                t: "预开始",
                style: "warning",
                fun: function () {
                    logic.switchPrepareMeetingFunCcco(meetingId)

                    view.state.list.map((item)=>{
                        if (item.id == meetingId) {
                            _dmApi.user.setUploadLog({
                                "logEvent": _dmApi.config.enums.logEventType?.other,
                                "logLevel": _dmApi.config.enums.logLevelType?.info,
                                "logTitle": "切换会议",
                                "logMemo": _dmApi.user.nickname + "预开始" + item.meetingName + "会议",
                                "sourceModule": "HOST-QHHY",
                            })
                        }
                    })
                }
            },
            {
                t: "开始",
                style: "default",
                fun: function () {
                    logic.switchMeetingFunCcco(meetingId)
                }
            }],
            isClose: true
        });
    },
    /** 把会议转为预开始 */
    switchPrepareMeetingFunCcco(meetingId, callback) {
        var params = {
            meetingId: meetingId
        }
        _dmApi.switchPrepareMeetingFun(params, function (res) {

            if (res.code == 0) {
                logic.changesMeetingType(meetingId)
            }
        })
    },

    /** 开始会议接口 */
    switchMeetingFunCcco(meetingId) {
        var params = {
            meetingStatuses: [
                dm.sysEnum.meetingStatus.progress,
            ]
        }
        // 获取会议室中进行中的会议
        _dmApi.node.getProgressMeetings(params, view.state.roomNos).then((res) => {
            view.state.roomsProgressMeeting = _dmApi.meetings;
            view.state.list.map((item) => {
                if (item.id == meetingId) {
                    item.setMeetingStatus(meetingId).then((res) => {
                        if (res.code == 0) {
                            _dmTool.tip.show("会议状态已变更！");
                            // 发送切换会议的命令
                            logic.changesMeetingType(meetingId);

                        }
                    })
                }
            })
        })
    },

    /** 根据切换的会议 成功就发送指定的webscoket 使所有页面程序刷新 */
    changesMeetingType(meetingId) {
        // 人员id
        var userIds = view.state.userIds;
        // 会议室编号
        var roomNos = view.state.roomNos;
        // 要切换的会议室下进行中的id
        var progressMeetingIds = [];
        view.state.roomsProgressMeeting.map((item) => {
            progressMeetingIds.push(item.id);
        })
        var sendData = {
            roomNos: roomNos,
            meetingId: meetingId,
            lastMeetingId: progressMeetingIds,
        };

        if (progressMeetingIds.length > 0) {
            socket.send.sendMeetingStopFun(encodeURI(JSON.stringify(sendData)), roomNos, progressMeetingIds);
        }
        // 延迟发送开始会议，防止接收开始会议命令时，结束会议流程未完成导致跳转无会议页面
        setTimeout(() => {
            socket.send.sendMeetingStartFun(encodeURI(JSON.stringify(sendData)), roomNos, userIds);
        },3000)

        // 获取当前进行中的会议，根据当前切换的会议id来进入会议
        _dmApi.node.getProgressMeetings().then((res) => {
            logic.checkMeetingProgressFun(meetingId);
        })

    },

    /** 切换到进行中的会议 */
    checkMeetingProgressFun(meetingId) {
        _dmApi.meetings.map((item) => {
            if (item.id == meetingId) {
                // 重新进入当前会议
                _dmStore.login.getMeetDataCon([item]);
            }
        })
    },
    // 结束会议时初始化会议相关
    initEndMeeting() {
        // 初始化会议相关
        _dmStore.login.initMeetingFun();
        // 初始化客户端相关
        _dmStore.login.exitMainPageSetup();
        // 刷新前屏图片
        _dmClient.set.refreshFront();
        // 清空当前查看会议
        _dmStore.meeting.nowmeeting = {};
    },
    // 跳转到选择会议页面
    setGoMeetingList(isRefresh) {
        
        if (_dmApi.user.loginType != _dmApi.config.enums.loginType.seating && _dmApi.node.nodeType == dm.sysEnum.nodeType.pad) {
            //获取用换所有的会议
            _dmStore.meeting.meetingAllFunCcco(function () {
                dm.showModule("XZHY");
                // 防止视频未关闭调用删除文件方法
                setTimeout(() => {
                    logic.initEndMeeting();
                },200);
            });
            return
        }

        // 视频查看时删除客户端原文件会导致报错
        if (_dmStore.video.seeVideoId) {
            dm.getModule("SPBF").then((moduleObj) => {
                if (!moduleObj) return;
                // 关闭视频查看
                moduleObj.hide();
                // 防止视频还未关闭先去删除文件
                setTimeout(() => {
                    logic.initEndMeeting();
                }, 500);
            })
        } else{
            logic.initEndMeeting();
        }

        //获取终端关联会议室正在进行的会议
        _dmApi.node.getProgressMeetings().then(() => {

            _dmStore.meeting.meetingList = _dmApi.meetings;

            if (isRefresh) {
                dm.showModule("XZHY");
                return
            }

            /** 当前没有可以参加的会议，人员未登录，升降器跳转到无会议页面 */
            if (_dmApi.meetings.length == 0 && (_dmApi.user.loginType == _dmApi.config.enums.loginType.seating || _dmApi.node.nodeType == dm.sysEnum.nodeType.elevator)) {
                // 清空人员绑定数据
                _dmApi.node.unBindUser();
                /** 无会议，显示提示页 */
                dm.showModule("WHY");
            } else {
                /** 会议列表赋值 */
                dm.showModule("XZHY");
            }
        });
    },

};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 会议切换后刷新页面程序获取数据 */
        _dmWebsocket.on("meetingStart", function (_wsData) {
            // 没有查看会议和不是人员登录状态时
            if (!_dmStore.meeting.nowmeeting.id && _dmApi.user.loginType != _dmApi.config.enums.loginType.account) {
                dm.refresh()
            }
            // 没有人员进行登录时，有会议开始进行刷新页面
            if (_dmApi.user.loginType == _dmApi.config.enums.loginType.seating) {
                _wsData.data.roomNos.forEach((item,index)=>{
                    try {
                        if (_dmStore.meeting.nowmeeting.roomNos.indexOf(item) != -1) {
                            dm.refresh()
                        }
                    } catch (error) {
                        dm.refresh()
                    }
                })
            }
            // 当前查看的会议是否和进行中的会议是一直的
            if (_wsData.data.meetingId == _dmStore.meeting.nowmeeting.id) {
                // 获取当前进行中的会议，根据当前切换的会议id来进入会议
                _dmApi.node.getProgressMeetings().then((res) => {
                    logic.checkMeetingProgressFun(_dmStore.meeting.nowmeeting.id);
                })
            } else {
                //获取终端关联会议室正在进行的会议
                _dmApi.node.getProgressMeetings().then(() => {
 
                    _dmApi.meetings.map((item) => {
                        // 查询进行中的会议是否有自己参加
                        if (item.id == _wsData.data.meetingId) {
                            // 获取会议详情
                            item.getDetail().then(() => {
                                // 获取议题
                                item.getTopics().then(() => {

                                    dm.getModule("XZHY").then((moduleObj) => {
                                        if (!moduleObj) return;
                                        moduleObj.refreshMeeitingList();
                                    })

                                    // 会议模式中并且会议中有自己参加
                                    if (item.config.MEETING_UNIT == "meeting" ) {
                                        item.topics[0].getUsers().then((res)=>{
                                            res.map((item)=>{
                                                if (item.id == _dmApi.user.id) {
                                                    _dmTool.tipInfo.show("info", i18next.t("有您参加的会议正在进行中"));
                                                }
                                            })
                                        })
                                    } else {
                                        // 议题模式下进行中的议题有自己参见
                                        item.topics.map((_item) => {
                                            if (_item.status == _dmApi.config.enums.topicStatus.progress) {
                                                _item.getUsers().then((res)=>{
                                                    res.map((list)=>{
                                                        if (list.id == _dmApi.user.id) {
                                                            _dmTool.tipInfo.show("info", i18next.t("有您参加的会议正在进行中"));
                                                        }
                                                    })
                                                })
                                            }
                                        })
                                    }
                                })
                            })
                        }
                    })
                });

            }
        });
        /** 会议切换后刷新页面程序获取数据 */
        _dmWebsocket.on("meetingStop", function (_wsData) {
            if (dm.isEncrypt) {
                // 向客户端发送解密临时文件清除方法
                _dmClient.set.setDecryptStatus(_dmStore.decrypt.EncryptEnum.Clear);
            }
            // 清空接口请求队列
            dm.destroyAjax();

            // 清除语音条
            $(".x1").hide();

            // 在系统选择会议时刷新会议
            if ($("#enterMeeting").is(":visible")) {
                dm.hideModule("XZHY", true);
                logic.setGoMeetingList(true);
            } else {
                if (_dmStore.meeting.nowmeeting.id == _wsData.data.meetingId || _dmStore.meeting.nowmeeting.id == _wsData.data.lastMeetingId) {
                    // 清空wifi白名单和电子围栏
                    if (window.dmPadControl) {
                        window.dmPadControl.hmRoomSettingUtil.loadRoomSetting(true)
                    }
                    _dmTool.tip.show("当前会议已结束！");
                    logic.setGoMeetingList();
                }
            }
        });
    },
    send: {
        /** 切换会议 发送开始会议的websocket */
        sendMeetingStartFun: function (data, rooms, users) {
            // _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("meetingStart", data, room, null, null, null, [2, 3], "Allow");
            _dmWebsocket._commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
                "meetingStart",
                data,
                [
                    {
                        rooms: null,
                        meetings: null,
                        nodes: null,
                        users: users,
                        clients: null,
                        type: "Allow"
                    },
                    {
                        rooms: rooms,
                        meetings: null,
                        nodes: null,
                        users: null,
                        clients: null,
                        type: "Allow"
                    },
                ],
            );
        },
        /** 切换会议 发送结束会议的websocket */
        sendMeetingStopFun: function (data, rooms, meetings) {
            _dmWebsocket._commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
                "meetingStop",
                data,
                [
                    {
                        rooms: null,
                        meetings: meetings,
                        nodes: null,
                        users: null,
                        clients: null,
                        type: "Allow"
                    },
                    {
                        rooms: rooms,
                        meetings: null,
                        nodes: null,
                        users: null,
                        clients: null,
                        type: "Allow"
                    },
                ],
            );
        }
    }
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;