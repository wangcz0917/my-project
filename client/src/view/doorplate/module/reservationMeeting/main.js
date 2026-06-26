/** 会议详情 */
let _dmTool, _dmStore, _dmApi, _dmClient;
/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "会议预约",
        /** 模块标识 */
        nickTitle: "HYYY",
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
    self: "#reservationMeetingBox",
    /** 数据 */
    state: {
        // 当前的时间
        sysTime: "",
        // 保存选中会议时间的开始索引
        startPos: -1,
        //防止时间滑动点击
        isSelectedLi: false,
        // 选择日期的时间
        nextDateTime: "",
        // 渲染的时间块  开始时间和结束时间
        startEndTime: {
            start: 8,
            end: 20
        },
        // 会议列表
        meetings: [],
    },
    /** 初始化 */
    init: function (_self) {
        /** DOM结构 */
        if (!$(this.self).length) {
            _self.html(`
                <div id="reservationMeetingBox">
                    <div class="reservationList">
                        <div class="reservation">
                            <div class="reservationNmaeIcon"></div>
                            <div class="reservationTitle">
                                <span>会议名称</span>
                                <span>NAME OF MEETING</span>
                            </div>
                        </div>
                        <input class='meetingNameNew' maxlength='40' type='text' placeholder='请输入会议名称'>
                    </div>
                    <div class="reservationList">
                        <div class="reservation">
                            <div class="reservationDateIcon"></div>
                            <div class="reservationTitle">
                                <span>会议日期</span>
                                <span>DATE OF MEETING</span>
                            </div>
                        </div>
                        <div class="weekBox"></div>
                    </div>
                    <div class="reservationList">
                        <div class="reservation">
                            <div class="reservationTimeIcon"></div>
                            <div class="reservationTitle">
                                <span>会议时间</span>
                                <span>TIME OF MEETING</span>
                            </div>
                        </div>
                        <div class="rTimeBox">
                            <span id="rTimeBtnleft"></span>
                            <div id="rTimePeriodBox"></div>
                            <span id="rTimeBtnRight"></span>
                        </div>
                    </div>
                    <div class="rBtnBox">
                        <div class="btnClose">取消</div>
                        <div class="btnSend">发起预约</div>
                    </div>
                </div>
            `);
        }
    },
    /** 数据更新 */
    dataFun: function (data) {
        this.state.meetings = data.meetings;
        this.state.sysTime = data.sysTime;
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
        view.setWeekData();
        this.eventFun();
    },

    // 设置会议日期
    setWeekData: function () {
        var that = this;
        var nowdate = new Date(that.state.sysTime);
        // 设置默认会议名称meetingRoomName
        $(that.self).find(".meetingNameNew").val("" + "席媒智能会议 " + _dmTool.timeStatus.formatDate(nowdate, 2) + "")

        $(that.self).find(".weekBox").html("");
        var timeStr = "";
        $(that.self).find(".weekList").each(function (e) {
            $(this).removeClass("weekListActive");
        })
        timeStr += "<div class='weekListBox'>"


        // 获取之后六天的日期
        for (var i = 0; i <= 6; i++) {
            var nextDate = new Date(that.state.sysTime);
            nextDate.setDate(nextDate.getDate() + i);
            var month = nextDate.getMonth() + 1 < 0 ? "0" + nextDate.getMonth() + 1 : nextDate.getMonth() + 1;
            var day = nextDate.getDate() < 0 ? "0" + nextDate.getDate() : nextDate.getDate();
            timeStr += "<div class='weekList " + (i == 0 ? ' weekListActive' : '') + "'><div class='weekDate'>" + month + '-' + day + "</div><div class='weekText1'>" + view.setWeekText(i, nextDate) + "</div></div>"
        }
        timeStr += "<div>"
        $(that.self).find(".weekBox").append(timeStr);

        that.state.nextDateTime = nowdate;


        that.setRenderingDate($(that.self).find("#rTimePeriodBox"), that.state.startEndTime.start, that.state.startEndTime.end, function () {

            $(that.self).find("#rTimePeriodBox").animate({
                scrollLeft: ($(that.self).find(".expiration").length * $(that.self).find(".expiration").width()) + "px"
            }, function () {
                that.setTimeBtnActive();
                that.setTimescroll();
            })
        });
    },

    // 点击会议日期
    changeDate(_this) {
        var that = this;
        $(that.self).find(".weekList").each(function (e) {
            $(this).removeClass("weekListActive");
        })
        $(_this).addClass("weekListActive");

        // 设置会议预约时间块
        that.setRenderingDate($(that.self).find("#rTimePeriodBox"), that.state.startEndTime.start, that.state.startEndTime.end, function () {
            // 设置时间块自动的滚动
            $(that.self).find("#rTimePeriodBox").animate({
                scrollLeft: ($(that.self).find(".expiration").length * $(that.self).find(".expiration").width()) + "px"
            }, function () {
                // 设置时间快左右按钮的样式
                that.setTimeBtnActive();
                // 设置时间块的手动滚动
                that.setTimescroll();
            })
        });
    },

    // 点击选择的时间点
    selectTimeFun: function (_this, _index) {
        var that = this;
        //占用不可选
        if ($(_this).hasClass("expiration")) {
            _dmTool.tip.show('时间已过期，不可选');
        }
        //占用不可选
        else if ($(_this).hasClass("occupied")) {
            _dmTool.tip.show('时间占用不可选');
        } else {
            //如果index和开始时间一致，证明点击了开始时间，清除所有选中的时间
            if (_index == that.state.startPos) {
                $(that.self).find(".selectedLi").each(function () {
                    $(this).removeClass("selectedLi");
                });
                that.state.startPos = -1;
            } else {

                if ($(_this).hasClass("selectedLi")) {
                    // $(that).removeClass("selectedLi");
                    //中间时，清除后半段  +1表示不清除当前div
                    for (var i = _index + 1; i < $(that.self).find("#rTimePeriodBox .roomTimeList").length; i++) {
                        $(that.self).find("#rTimePeriodBox .roomTimeList").eq(i).removeClass("selectedLi");
                    }
                } else {
                    $(_this).addClass("selectedLi")
                }
                //去非连续时间格
                var sPos = -1; //开始位
                var ePos = -1; //结束位
                for (var i = 0; i < $(that.self).find("#rTimePeriodBox .roomTimeList").length; i++) {
                    if ($(that.self).find("#rTimePeriodBox .roomTimeList").eq(i).hasClass("selectedLi")) {
                        if (sPos < 0) {
                            sPos = i;
                            ePos = i;
                        }
                        if (i > ePos) {
                            ePos = i;
                        }
                    }
                }
                that.state.startPos = sPos;
                //是否冲突
                var meetingSlash = false;
                for (var i = sPos; i < ePos; i++) {
                    if ($(that.self).find("#rTimePeriodBox .roomTimeList").eq(i).hasClass("occupied")) {
                        meetingSlash = true;
                        _dmTool.tip.show('会议时间冲突，请重新选择');
                    }
                }
                if (meetingSlash) {
                    $(_this).removeClass("selectedLi");
                } else {
                    for (var i = sPos; i < ePos; i++) {
                        $(that.self).find("#rTimePeriodBox .roomTimeList").eq(i).addClass("selectedLi");
                    }
                }
            }
        }
    },

    //会议时间选择-点击左移右移
    setBtnMove: function (_this, _index, isLeft, isRight) {
        var that = this;
        //会议时间选择-点击右移
        if (isRight) {
            // 到底部后不执行方法
            if ($(_this).hasClass("rTimeBtnleftActive")) {
                return
            }
            $(that.self).find("#rTimeBtnleft").removeClass("rTimeBtnleftActive");
            var scrollNum = $(that.self).find('#rTimePeriodBox').scrollLeft();
            $(that.self).find("#rTimePeriodBox").animate({
                scrollLeft: (scrollNum + 200) + "px"
            }, 250, function () {
                if ($(that.self).find('#rTimePeriodBox').scrollLeft()) {
                    var scrollLeft = $(that.self).find('#rTimePeriodBox').scrollLeft();
                    var clientWidth = $(that.self).find('#rTimePeriodBox').width();
                    var scrollWidth = $(that.self).find('#rTimePeriodBox')[0].scrollWidth;
                    var scrollDifference = scrollWidth - clientWidth - scrollLeft;
                    if (scrollDifference <= 1) {
                        $(that.self).find("#rTimeBtnRight").addClass("rTimeBtnleftActive");
                    }
                }
            })
        }
        if (isLeft) {
            // 到底部后不执行方法
            if ($(this).hasClass("rTimeBtnleftActive")) {
                return
            }
            $(that.self).find("#rTimeBtnRight").removeClass("rTimeBtnleftActive");
            var scrollNum = $(that.self).find('#rTimePeriodBox').scrollLeft();
            $(that.self).find("#rTimePeriodBox").animate({
                scrollLeft: (scrollNum - 200) + "px"
            }, 250, function () {
                if (!$(that.self).find('#rTimePeriodBox').scrollLeft()) {
                    $(that.self).find("#rTimeBtnleft").addClass("rTimeBtnleftActive");
                }
            })
        }
    },

    // 设置时间块的滚动
    setTimescroll: function () {
        var that = this;

        //  时间段滑动事件集合
        var tochStopClick;
        var initialLocation = 0
        var newScrollNum = 0
        // 放开
        $(that.self).find("#rTimePeriodBox").unbind().bind("touchend click", function (e) {
            if (tochStopClick) {
                clearTimeout(tochStopClick)
            }
            tochStopClick = setTimeout(function () {
                that.state.isSelectedLi = false
                tochStopClick = null
            }, 500)
        }).bind("touchstart", function (e) {//滑动
            initialLocation = e.originalEvent.changedTouches[0].pageX;
            newScrollNum = $(that.self).find('#rTimePeriodBox').scrollLeft();
        }).bind("touchmove", function (e) {//摁下
            $(that.self).find("#rTimeBtnleft,#rTimeBtnRight").removeClass("rTimeBtnleftActive");
            that.state.isSelectedLi = true
            var moveEndX = e.originalEvent.changedTouches[0].pageX;
            $(that.self).find("#rTimePeriodBox").animate({
                scrollLeft: (newScrollNum - (moveEndX - initialLocation)) + "px"
            }, 0, function () {
                that.setTimeBtnActive();
            })
        })

    },


    // 设置时间左右按钮的样式
    setTimeBtnActive: function () {
        var that = this;
        $(that.self).find("#rTimeBtnleft,#rTimeBtnRight").removeClass("rTimeBtnleftActive");

        if (!$(that.self).find('#rTimePeriodBox').scrollLeft()) {
            $(that.self).find("#rTimeBtnleft").addClass("rTimeBtnleftActive");
        }
        if ($(that.self).find('#rTimePeriodBox').scrollLeft()) {
            var scrollLeft = $(that.self).find('#rTimePeriodBox').scrollLeft();
            var clientWidth = $(that.self).find('#rTimePeriodBox').width();
            var scrollWidth = $(that.self).find('#rTimePeriodBox')[0].scrollWidth;
            // 计算滚动位置与内容宽度之差
            var scrollDifference = scrollWidth - clientWidth - scrollLeft;
            if (scrollDifference <= 1) {
                $(that.self).find("#rTimeBtnRight").addClass("rTimeBtnleftActive");
            }
        }
    },

    // 设置预约会议中时间点的展示
    setRenderingDate: function (dom, startTime, endTime, callBack) {
        var that = this;
        // 已占用的时间数组
        var occupiedTimes = [];

        that.state.meetings.forEach(function (item) {
            if (item.mStatus != 2) {
                let openTime = _dmTool.timeStatus.formatDate(item.openTime, 4);
                let closeTime = _dmTool.timeStatus.formatDate(item.closeTime, 4);
                occupiedTimes.push({ start: openTime, end: closeTime })
            }
        })
        dom.html("");
        for (var hour = startTime; hour <= endTime; hour++) {
            var timeValue = (hour < 10 ? '0' : '') + hour; // 格式化小时数，补零
            if (hour == 24) {
                return
            }
            var element1 = $('<div class="roomTimeList">').addClass(that.getTimeClass(hour, 0, occupiedTimes)).append($('<span class="roomTime">').text(timeValue + ':00')).append(view.getTimePeriod(hour)); // 创建显示整点的元素

            if (hour != endTime) {
                var element2 = $('<div class="roomTimeList">').addClass(that.getTimeClass(hour, 30, occupiedTimes)).append($('<span class="roomTime">').text(timeValue + ':30')).append(view.getTimePeriod(hour)); // 创建显示半点的元素
            } else {
                var element2 = "";
            }
            dom.append(element1, element2); // 添加到页面中
        }
        if (callBack) {
            callBack();
        }

        that.eventFun();

    },

    getTimePeriod: function (hour) {
        var timePeriod = 'AM';

        if (hour >= 12) {
            timePeriod = 'PM';
        }

        return $('<span class="roomTimePM">').text(timePeriod);
    },

    getTimeClass: function (hour, minute, occupiedTimes) {
        var that = this;
        var date = that.state.sysTime;
        var dateString1 = "";
        // 是否切换了会议日期
        if (that.state.nextDateTime) {
            dateString1 = new Date(that.state.nextDateTime);
        } else {
            dateString1 = new Date(that.state.sysTime);
        }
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

    // 设置周几文字
    setWeekText: function (i, nextDate) {

        var dateText = "";
        var weeks = new Array("星期日", "星期一", "星期二", "星期三", "星期四", "星期五", "星期六");

        var week = weeks[nextDate.getDay()];

        switch (i) {
            case 0:
                dateText = "今天";
                break;

            default:
                dateText = week;
                break;
        }
        return dateText;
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
        // 点击会议日期
        clickFun(".weekList", function (_this) {
            that.trigger("changeWeekDate", { _this });
        })

        // 选择会议时间
        clickFun(".roomTimeList", function (_this, _index) {
            that.trigger("changeRoomTimeList", { _this, _index });
        })

        // 点击选择时间段左移
        clickFun("#rTimeBtnleft", function (_this, _index) {
            that.trigger("changeTimeBtnleft", { _this, _index });
        })

        // 点击选择时间段右移
        clickFun("#rTimeBtnRight", function (_this, _index) {
            that.trigger("changeTimeBtnRight", { _this, _index });
        })

        // 点击取消预约按钮
        clickFun(".btnClose", function (_this, _index) {
            that.trigger("btnClose", {});
        })

        // 点击预约按钮
        clickFun(".btnSend", function (_this, _index) {
            if (!$(that.self).find(".meetingNameNew").val()) {
                _dmTool.tip.show('请输入会议名称');
                return
            }

            if ($(that.self).find(".selectedLi").length < 2) {
                _dmTool.tip.show('请选择会议时间');
                return
            }
            let time = "";
            // 是否切换了会议日期
            if (that.state.nextDateTime) {
                time = new Date(that.state.nextDateTime);
            } else {
                time = new Date(that.state.sysTime);
            }

            let startDateTime = $($(that.self).find(".selectedLi")[0]).find(".roomTime").html();
            let endDateTime = $($(that.self).find(".selectedLi")[$(that.self).find(".selectedLi").length - 1]).find(".roomTime").html();
            let startDate = _dmTool.timeStatus.formatDate(time, 7) + " " + startDateTime;
            let endData = _dmTool.timeStatus.formatDate(time, 7) + " " + endDateTime;
            let saveMeetingParams = {
                "meetingName": $(that.self).find(".meetingNameNew").val(),
                "startDate": startDate,
                "endData": endData,
            }

            that.trigger("btnSend", saveMeetingParams);
        })

        // 限制键盘，禁原生
        _dmTool.keyBoard.show($(that.self).find(".meetingNameNew"));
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

        // 取消预约跳转首页
        view.on("btnClose", function () {
            dm.showModule("MPSY");
        })

        // 点击预约按钮
        view.on("btnSend", function (params) {
            _dmTool.loadTip.show("加载中");
            logic.saveMeeting(params, function () {
                _dmTool.loadTip.hide();
                _dmTool.tip.show("您已成功预约会议");
                dm.showModule("MPSY");
            })
        })

        // 点击选择时间段右移
        view.on("changeTimeBtnRight", function (args) {
            view.setBtnMove(args._this, args._index, null, true);
        })

        // 点击选择时间段左移
        view.on("changeTimeBtnleft", function (args) {
            view.setBtnMove(args._this, args._index, true);
        })

        // 选择会议时间
        view.on("changeRoomTimeList", function (args) {
            view.selectTimeFun(args._this, args._index);
        })

        // 选择会议日期
        view.on("changeWeekDate", function (args) {
            var nextDate = new Date(view.state.sysTime);
            var nextDateYear = nextDate.getFullYear();
            view.state.nextDateTime = new Date(nextDateYear + "-" + $(args._this).find(".weekDate").html()).getTime();

            logic.getProgressMeetings(view.state.nextDateTime, function () {
                view.changeDate(args._this);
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
    saveMeeting(params, callBack) {
        _dmApi.node.saveMeeting(params).then((res) => {
            if (res.code == 0) {
                if (callBack) {
                    callBack()
                }
            } else {
                _dmTool.tip.show(res.msg);
            }
        });
    }
};

/** 模块通信 */
const socket = {
    listen: function () { },
    send: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;