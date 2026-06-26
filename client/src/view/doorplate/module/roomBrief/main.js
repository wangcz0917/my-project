/** 会议室详情 */
let _dmTool, _dmStore, _dmApi, _dmClient, _dmWebsocket;
/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "会议室详情",
        /** 模块标识 */
        nickTitle: "HYSXQ",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.modulePage
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#roomDetails",
    /** 数据 */
    state: {
        // 切换的时间戳
        newVar: "",
        // 渲染的时间块  开始时间和结束时间
        startEndTime: {
            start: 8,
            end: 20
        },
        // 快速预约时当前进行中的会议id
        lastMeetingId:"",
        // 快速点击节流延时器
        refreshThrottle: null,
    },
    /** 初始化 */
    init: function (_self) {
        /** DOM结构 */
        if (!$(this.self).length) {
            _self.html(`
                <div id="roomDetails">
                    <div class="roomBrief">
                        <div class="roomNameBox">
                            <div class="roomName"></div>
                            <div class="roomTemperature">
                                <div><span>室内温度：</span><span>20°</span></div>
                                <div><span>空气质量：</span><span>优</span></div>
                                <div><span>湿度：</span><span>90%</span></div>
                            </div>
                        </div>
                        <div class="roomDevice">
                            <div class="roomDeviceList">
                                <div class="deviceImg haveDevice1"></div>
                                <span class="roomDeviceText roomDeviceTextActive roomMaxNum">20人</span>
                            </div>
                            <div class="roomDeviceList">
                                <div class="deviceImg noDevice2"></div>
                                <span class="roomDeviceText">门牌</span>
                            </div>
                            <div class="roomDeviceList">
                                <div class="deviceImg noDevice3"></div>
                                <span class="roomDeviceText">升降机</span>
                            </div>
                            <div class="roomDeviceList">
                                <div class="deviceImg noDevice4"></div>
                                <span class="roomDeviceText">墨水屏</span>
                            </div>
                            <div class="roomDeviceList">
                                <div class="deviceImg noDevice5"></div>
                                <span class="roomDeviceText">麦秆</span>
                            </div>
                            <div class="roomDeviceList">
                                <div class="deviceImg noDevice6"></div>
                                <span class="roomDeviceText">桌牌</span>
                            </div>
                        </div>
                    </div>
                    <div class="roomDate">
                        <div class="roomDateTitleBox">
                            <div class="reservationDateIcon"></div>
                            <div class="roomTimeTitle">
                                <span class="timeTitle"></span>
                                <span class="weekNum"></span>
                            </div>
                            <div class="switchBox">
                                <div class="switchLeft">
                                    <div class="arrow"></div>
                                </div>
                                <div class="switchLeftLine"></div>
                                <div class="switchRingthLine"></div>
                                <div class="switchRingth">
                                    <div class="arrow"></div>
                                </div>
                            </div>
                            <div class="timeDay">今天</div>
                        </div>
                        <div class="roomTimeBox"></div>
                    </div>
                    <div class="roomBottom">
                        <div class="reservationNum">
                            <span class="reservationNumText">已预约：</span>
                            <span class="rNum">5场</span>
                        </div>
                        <div class="roomReservatBtn">
                            <div class="reservationBtn" data-type="reservation">
                                <div class="reservationBtnImg"></div>
                                <span>预约</span>
                            </div>
                            <div class="fastReservationBtn" data-type="fastReservation">
                                <div>
                                    <div class="fastReservationBtnImg"></div>
                                    <span>30min</span>
                                </div>
                                <div class="fastText">快速预约</div>
                            </div>
                        </div>
                    </div>
                </div>
            `);
        }
    },
    /** 数据更新 */
    dataFun: function (data) {
        // 切换的时间
        this.state.newVar = data.sysTime;
        // 会议列表
        this.state.meetings = data.meetings;
        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).remove();
        }
    },
    /** 数据可视化 */
    domFun: function () {
        // 渲染时间块
        this.renderingSetDate();

        // 会议室名称
        $(this.self).find(".roomNameBox .roomName").text(dm.meetRoomDeploy.name);

        this.eventFun();
    },
    // 设置详情会议室中时间日期的展示
    renderingSetDate: function (isToday) {
        var time = null;

        $(this.self).find(".timeDay").addClass("timeDayActive");
        time = new Date(this.state.newVar);
        $(this.self).find(".switchLeft").removeClass("switchLeftActive");

        if (isToday) {
            $(this.self).find(".timeDay").removeClass("timeDayActive");
            // 不能查看今天之前的日期
            $(this.self).find(".switchLeft").addClass("switchLeftActive");
        }

        var day = time.getDate() < 10 ? "0" + time.getDate() : time.getDate();

        var today = new Date(_dmTool.timeStatus.sysTime).getDate() < 10 ? "0" + new Date(_dmTool.timeStatus.sysTime).getDate() : new Date(_dmTool.timeStatus.sysTime).getDate();

        if (day == today) {
            $(this.self).find(".timeDay").removeClass("timeDayActive");
            $(this.self).find(".switchLeft").addClass("switchLeftActive");
        }

        // 大于七天则禁用按钮
        $(this.self).find(".switchRingth").removeClass("switchRingthActive");
        if (this.state.newVar >= _dmTool.timeStatus.sysTime + (6 * (24 * 60 * 60 * 1000))) {
            $(this.self).find(".switchRingth").addClass("switchRingthActive");
        }


        $(this.self).find(".timeTitle").text(_dmTool.timeStatus.formatDate(this.state.newVar, 8));
        $(this.self).find(".weekNum").text(_dmTool.timeStatus.formatDate(this.state.newVar, 9));


        this.setRenderingDate($(this.self).find(".roomTimeBox"), this.state.startEndTime.start, this.state.startEndTime.end)
    },

    // 设置会议室详情中时间块的展示
    setRenderingDate: function (dom, startTime, endTime) {
        var that = this;
        // 已占用的时间数组
        var occupiedTimes = [];

        $(this.self).find(".roomMaxNum").text("10人");

        var roomDeviceData = [];
        this.state.meetings.forEach(function (item) {
            roomDeviceData.push(item.nodeName)
        })
        $(this.self).find(".roomDeviceList").each(function (e) {
            if (e != 0) {
                $(this).find("span").removeClass("roomDeviceTextActive");
                $(this).find(".deviceImg").css("background-image", function (index, value) {
                    return value.replace("have", "no");
                });
            }

            if (roomDeviceData.indexOf($(this).text()) != -1) {
                $(this).find("span").addClass("roomDeviceTextActive");
                $(this).find(".deviceImg").css("background-image", function (index, value) {
                    return value.replace("no", "have");
                });
            }
        })


        let rNum = 0;
        if (!$(that.self).find(".timeDay").hasClass("timeDayActive")) {
            $(that.self).find(".fastReservationBtn").css({ "display": "flex" });
        }
        this.state.meetings.forEach(function (item) {
            if (item.mStatus != 2) {
                rNum++
                // 只计算当天时间
                if (!$(that.self).find(".timeDay").hasClass("timeDayActive")) {
                    let newVar = _dmTool.timeStatus.sysTime;
                    // 当前时间和半小时以后有会议占用则隐藏快速预约按钮
                    if ((newVar > item.openTime && newVar < item.closeTime) || (newVar + 1800000 > item.openTime && newVar + 1800000 < item.closeTime)) {
                        $(that.self).find(".fastReservationBtn").hide();
                        $(that.self).find(".reservationBtn").addClass("maxReservationBtn");
                    }
                }

                let openTime = _dmTool.timeStatus.formatDate(item.openTime, 4);
                let closeTime = _dmTool.timeStatus.formatDate(item.closeTime, 4);
                
                occupiedTimes.push({ start: openTime, end: closeTime })
            }
        })

        $(that.self).find(".reservationNum .rNum").html(rNum);

        dom.html("");
        for (var hour = startTime; hour <= endTime; hour++) {
            var timeValue = (hour < 10 ? '0' : '') + hour; // 格式化小时数，补零
            if (hour == 24) {
                return
            }
            var element1 = $('<div class="roomTimeList">').addClass(this.getTimeClass(hour, 0, occupiedTimes)).append($('<span class="roomTime">').text(timeValue + ':00')).append(this.getTimePeriod(hour)); // 创建显示整点的元素

            if (hour != endTime) {
                var element2 = $('<div class="roomTimeList">').addClass(this.getTimeClass(hour, 30, occupiedTimes)).append($('<span class="roomTime">').text(timeValue + ':30')).append(this.getTimePeriod(hour)); // 创建显示半点的元素
            } else {
                var element2 = "";
            }
            dom.append(element1, element2); // 添加到页面中
        }

        if (dm.meetRoomDeploy.canAudit) {
            $(that.self).find(".fastReservationBtn").hide();
            $(that.self).find(".reservationBtn").addClass("maxReservationBtn");
        }

    },

    getTimePeriod: function (hour) {
        var timePeriod = 'AM';

        if (hour >= 12) {
            timePeriod = 'PM';
        }

        return $('<span class="roomTimePM">').text(timePeriod);
    },

    // 设置半点的文字和是否过期、占用样式
    getTimeClass: function (hour, minute, occupiedTimes) {
        var date = _dmTool.timeStatus.sysTime;
        var dateString1 = new Date(this.state.newVar)
        var year = dateString1.getFullYear();
        var month = dateString1.getMonth() + 1;
        var day = dateString1.getDate();

        var dateString = year + '-' + (month < 10 ? '0' + month : month) + '-' + (day < 10 ? '0' + day : day);

        var currentTime = new Date(dateString + ' ' + (hour < 10 ? '0' + hour : hour) + ':' + (minute === 0 ? '00' : '30')).getTime();
        if (currentTime <= date) {
            return 'expiration';
        }
        
        for (var i = 0; i < occupiedTimes.length; i++) {
            var startTime = new Date(occupiedTimes[i].start).getTime();
            var endTime = new Date(occupiedTimes[i].end).getTime();
            if (currentTime >= startTime && currentTime <= endTime) {
                return 'occupied';
            }
        }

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
        // 切换到前一天
        clickFun(".switchLeft", function (_this) {
            that.trigger("switchLeft", { _this })
        })
        // 切换到后一天
        clickFun(".switchRingth", function (_this) {
            that.trigger("switchRingth", { _this })
        })

        // 切换到今天
        clickFun(".timeDay", function (_this) {
            that.trigger("timeDay", { _this })
        })
        // 点击预约
        clickFun(".roomReservatBtn>div", function (_this) {
            var type = $(_this).attr("data-type");
            if (!that.state.refreshThrottle) {
                that.state.refreshThrottle = new _dmTool.Throttle(5000);
            }
            // 调用多次时延迟执行
            that.state.refreshThrottle.run(() => {
                that.trigger("changeReservation", { type: type })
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

        logic.getProgressMeetings(_dmTool.timeStatus.sysTime, function () {
            view.dataFun({
                sysTime: _dmTool.timeStatus.sysTime,
                meetings: _dmApi.meetings
            })
        })

        // 点击预约会议
        view.on("changeReservation", function (args) {
            if (!_dmApi.user.id) {
                dm.showModule("RYDL");
                return
            }
            switch (args.type) {
                // 预约
                case "reservation":
                    dm.showModule("HYYY");
                    break;
                // 快速预约
                case "fastReservation":
                    let params = {
                        "meetingName": "席媒智能会议 " + _dmTool.timeStatus.formatDate(_dmTool.timeStatus.sysTime, 2),
                        "startDate": _dmTool.timeStatus.formatDate(_dmTool.timeStatus.sysTime, 13),
                        "endData": _dmTool.timeStatus.formatDate((_dmTool.timeStatus.sysTime + (30 * 60 * 1000)), 13),
                    }

                    logic.saveMeeting(params, true)
                    break;
            }
        })
        // 切换前一天日期
        view.on("switchLeft", function (args) {
            // 不能查看小于今天的日期
            if ($(args._this).hasClass("switchLeftActive")) {
                return
            }
            view.state.newVar -= 86400000;
            logic.getProgressMeetings(view.state.newVar, function () {
                view.state.meetings = _dmApi.meetings;
                view.renderingSetDate()
            })
        })

        // 切换后一天日期
        view.on("switchRingth", function (args) {
            // 大于七天则禁用
            if ($(args._this).hasClass("switchRingthActive")) {
                return
            }
            view.state.newVar += 86400000;
            logic.getProgressMeetings(view.state.newVar, function () {
                view.state.meetings = _dmApi.meetings;
                view.renderingSetDate()
            })

        })

        // 日期切换到今天
        view.on("timeDay", function (args) {
            view.state.newVar = _dmTool.timeStatus.sysTime;
            logic.getProgressMeetings(view.state.newVar, function () {
                view.state.meetings = _dmApi.meetings;
                view.renderingSetDate(true)
            })
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },
    // 获取今日的会议室下所有会议
    getProgressMeetings(sysTime, callBack) {
        var meetingStatus = dm.sysEnum.meetingStatus;
        var params = {
            openDate: _dmTool.timeStatus.formatDate(sysTime, 7),
            closeDate: _dmTool.timeStatus.formatDate(sysTime, 7),
            meetingStatuses: [
                meetingStatus.progress,
                meetingStatus.notStarted,
                meetingStatus.prepare,
                meetingStatus.SHZ,
            ]
        }
        _dmApi.node.getProgressMeetings(params).then((res) => {
            if (callBack) {
                callBack()
            }
        });
    },
    // 预约会议
    saveMeeting(params, isAssign) {
        if (_dmStore.meeting.nowmeeting.id) {
            // 会议进行中时查询当前参会人员并通知
            _dmStore.meeting.nowmeeting.getAttendingUsers().then((_users) => {
                view.state.userIds = [];
                _users.map((item)=>{
                    view.state.userIds.push(item.id);
                })
                // console.log(JSON.parse(JSON.stringify(_dmStore.meeting.nowmeeting.id)));
                if (_dmStore.meeting.nowmeeting.id) {
                    view.state.lastMeetingId = JSON.parse(JSON.stringify(_dmStore.meeting.nowmeeting.id));
                }
                _dmApi.node.saveMeeting(params, isAssign).then((res) => {
                    if (res.code == 0) {
                        _dmApi.meetings.map((item) => {
                            if (item.id == res.data.id) {
                                item.getDetail().then((res) => {
                                    _dmStore.meeting.nowmeeting = item;
        
                                    logic.setMeetingStatus(_dmStore.meeting.nowmeeting.id);
                                });
                            }
                        })
        
        
                    } else {
                        _dmTool.tip.show(res.msg);
                    }
                });
            })
        } else{
            _dmApi.node.saveMeeting(params, isAssign).then((res) => {
                if (res.code == 0) {
                    _dmApi.meetings.map((item) => {
                        if (item.id == res.data.id) {
                            item.getDetail().then((res) => {
                                _dmStore.meeting.nowmeeting = item;
    
                                logic.setMeetingStatus(_dmStore.meeting.nowmeeting.id);
                            });
                        }
                    })
    
                } else {
                    _dmTool.tip.show(res.msg);
                }
            });
        }

    },
    // 快速预约时把创建的会议状态改为进行中
    setMeetingStatus(meetingId) {
        _dmStore.meeting.nowmeeting.setMeetingStatus(meetingId).then((res) => {

            if (res.code == 0) {
                let data = {
                    meetingId: meetingId,
                    rooms: dm.meetRoomDeploy.roomNo,
                    lastMeetingId: view.state.lastMeetingId,
                }

                socket.send.sendMeetingStopFun(data,view.state.lastMeetingId);
                setTimeout(() => {
                    socket.send.sendMeetingStartFun(data,dm.meetRoomDeploy.roomNo,view.state.userIds);
                }, 2000);
                dm.showModule("MPSY");
            }
        })
    }
};

/** 模块通信 */
const socket = {
    listen: function () { },
    send: {
        /** 发送开始会议的websocket */
        sendMeetingStartFun: function (data, rooms, users) {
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
                        rooms: [rooms],
                        meetings: null,
                        nodes: null,
                        users: null,
                        clients: null,
                        type: "Allow"
                    },
                ],
            );
        },
        /** 发送结束会议的websocket */
        sendMeetingStopFun: function (data, meetings) {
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
                ],
            );
        }
    }
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmWebsocket = objectArg.dmWebsocket;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;