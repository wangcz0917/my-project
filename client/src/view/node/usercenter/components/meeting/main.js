/** 个人中心用户会议 */
let _dmApi, _dmTool, _dmStore, _dmWebsocket;

/** 页面样式 */
import './css/public.less';
import SimpleCalendar from './js/simple-calendar.js';

/** 模块数据 */
const state = {
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#userMeeting",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {
        /** 当前用户 */
        nowuser: {},
        /** 用户会议列表 */
        meetingList: [],
        // 当前是哪一月，用于相同月份不重复请求
        changeMonth: "",
        // 日历标记
        infoMeetingCalendar: "",
    },
    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).html(`<div id="userMeeting">
                <div class="userMeetingDate">
                    <div id="userMeetingDateMain"></div>
                </div>
                <div class="userMeetingList">
                    <div class="userMeetingListDate">-</div>
                    <div class="userMeetingListList">
                        
                    </div>
                </div>
            </div>`);
        }
    },
    /** 更新数据 */
    dataFun: function (obj) {

        this.state.nowuser = obj.nowuser;
        this.state.meetingList = obj.meetingList;

        this.init(this.pSelf);
        this.showFun();
    },
    /** 显示框 */
    showFun: function () {
        $(this.self).addClass("active");
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).removeClass("active");
            $(this.self).remove();
        }
    },
    /** 数据可视化 */
    domFun: function () {

        var that = this;

        // 右边会议列表
        var dayMeetingFun = function (_data, date) {
            $(that.self).find(".userMeetingListDate").html(_data);

            // 会议列表
            var meetingStr = '';

            var meetingList = that.state.meetingList;
            if (meetingList) {
                for (var i = 0; i < meetingList.length; i++) {
                    var meetingItem = meetingList[i];
                    var meetingNum = meetingItem.meetingNum ? meetingItem.meetingNum : 0;
                    let meetingStatusNmae = "";
                    switch (meetingItem.status) {
                        case dm.sysEnum.meetingStatus.notStarted:
                            meetingStatusNmae = i18next.t("未开始");
                            break;

                        case dm.sysEnum.meetingStatus.progress:
                            meetingStatusNmae = i18next.t("进行中");
                            break;

                        case dm.sysEnum.meetingStatus.prepare:
                            meetingStatusNmae = i18next.t("预开始");
                            break;

                        case dm.sysEnum.meetingStatus.ended:
                            meetingStatusNmae = i18next.t("已结束");
                            break;

                        case dm.sysEnum.meetingStatus.SHZ:
                            meetingStatusNmae = i18next.t("待审批");
                            break;

                        case dm.sysEnum.meetingStatus.SHJJ:
                            meetingStatusNmae = i18next.t("审批拒绝");
                            break;

                        default:
                            break;
                    }
                    meetingStr += `
                        <div class="meetingItem">
                            <label class="itemTime">`+ _dmTool.timeStatus.formatDate(meetingItem.openTime, 3) + "-" + _dmTool.timeStatus.formatDate(meetingItem.closeTime, 3) + `</label>
                            <div class="itemMain" data-id=`+ meetingItem.id + ` data-status=` + meetingItem.status + `>
                                <div>
                                    <span class="title">`+ meetingItem.meetingName + `</span>
                                    <span class="status status`+ meetingItem.status + `">` + meetingStatusNmae + `</span>
                                </div>
                                <div>
                                    <span class="room"><span>`+ (meetingItem.roomNames ? meetingItem.roomNames.join("、") : "") + `</span></span>
                                    <span class="host"><span>`+ meetingItem.originatorName + `</span></span>
                                </div>
                            </div>
                        </div>
                    `;
                }
            }

            if (!meetingStr) {
                meetingStr = `
                    <div class="notData">
                        <div class="notDataImg"></div>
                        <div class="notDataText">`+ i18next.t("暂无数据") + `</div>
                    </div>
                `
            }

            $(that.self).find(".userMeetingListList").html(meetingStr);


            view.eventFun();
        }

        // 左边日历选择
        {
            /** 日历标记，值不为空既可 */
            var dateTemp = {};
            var sch = null;
            sch = new SimpleCalendar('#userMeetingDateMain', {
                showLunarCalendar: false,   //是否显示阴历日期
                showHoliday: false,         //是否显示休假休假
                showFestival: false,        //是否显示国际节日
                showLunarFestival: false,   //是否显示农历节日
                showSolarTerm: false,       //是否显示节气
                showMark: true,             //是否显示标记日期
                mark: dateTemp,
                onSelect: (date) => {
                    var dataStr = logic.dataTime(date);
                    $(that.self).find(".schDate").html(dataStr);
                    // 会议列表中的键值
                    var meetingListDate = logic.dataTime(date, true);
                    var changeMonth = meetingListDate.split("-");
                    logic.getInfoMeetingList(meetingListDate, function () {
                        dayMeetingFun(dataStr);
                    })
                    // 相同月的不重复进行请求
                    if (that.state.changeMonth != changeMonth[1]) {
                        // 不切换月份但是点击上月的时间时不请求月标记 英文版为Mouth
                        if ($(that.self).find(".schMonth").attr("data-month") != Number(changeMonth[1])) {
                            return
                        }
                        that.state.changeMonth = changeMonth[1];
                        // 请求日历标记
                        logic.getUserMeetingCalendar(meetingListDate, function () {
                            
                            that.state.infoMeetingCalendar.map((item) => {
                                var date = item.day.split("-");
                                date[1] = Number(date[1]);
                                date[2] = Number(date[2]);
                                item = date[0] + "-" + date[1] + "-" + date[2];
                                // 刷新月标记
                                sch.addMark(date[0],date[1], item, "1")
                            })
                        })
                    }

                },
                onSelectToday: (date) => {
                    $(that.self).find(".sc-today").click();
                },

            });
            $(that.self).find(".sc-today").click();


        }

        that.eventFun();

    },

    /** 加载功能按钮 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }
        /** 点击按钮 */
        clickFun(".userInfoDivBtn li", function (_this) {
            that.hideFun();
            var tT = $(_this).attr("data-type");
            that.trigger("userClick", { type: tT })
        })

        /** 上月 */
        clickFun($(".sc-mleft"), function (_this) {
            that.trigger("sc-mleft", {})
        })

        /** 下月 */
        clickFun($(".sc-mright"), function (_this) {
            that.trigger("sc-mright", {})
        })

        // 点击切换会议
        clickFun($(".itemMain"), function (_this) {
            let id = $(_this).attr("data-id");
            let status = $(_this).attr("data-status");
            if (status == dm.sysEnum.meetingStatus.SHZ) {
                _dmTool.tip.show("未审批会议不可切换");
                return
            }

            if (status == dm.sysEnum.meetingStatus.SHJJ) {
                _dmTool.tip.show("审批拒绝会议不可切换");
                return
            }
            that.trigger("changeMeeting", { id })
        })
    },
    /** 判断提示是否切换会议 */
    isSwitchMeeting: function (_callback) {
        if (!dm.isOnline) {
            _dmTool.tip.show('处于离线模式，不可用！');
            return
        }
        _dmTool.alertBox.show({
            type: "info",
            txt: i18next.t("确认切换到该当前会议"),
            btn: [{
                t: "取消"
            },
            {
                t: "确认",
                style: "default",
                fun: function () {
                    if (_callback) {
                        // 停止下载文件
                        _dmStore.downfile.stopDownloadFile();
                        _callback()
                    }
                }
            }],
            isClose: true
        });
    },

};

/** 模块业务 */
const logic = {
    /**
     * 显示界面
     * @param {String} _dom jquery容器对象
     * @param {Object} _data 数据传参
     */
    show(_dom, _data) {

        view.state.changeMonth = "";

        view.pSelf = _dom;
        var showMeetimgFun = function () {
            view.dataFun({
                nowuser: _dmApi.user,
            });
        }

        showMeetimgFun()

        /** 点击用户 */
        view.on("userClick", function () {
        })

        /** 点击上月 */
        view.on("sc-mleft", function () {
            // 切换月份时默认点击当月的第一天
            $(".item-nolunar").each((index, item) => {
                if (!$(item).hasClass("sc-othermenth")) {
                    $(item).click();
                    return false; // 中断循环
                }
            })
        })

        /** 点击下月 */
        view.on("sc-mright", function (args) {
            // 切换月份时默认点击当月的第一天
            $(".item-nolunar").each((index, item) => {
                if (!$(item).hasClass("sc-othermenth")) {
                    $(item).click();
                    return false; // 中断循环
                }
            })
        })

        // 切换会议
        view.on("changeMeeting", function (args) {
            view.isSwitchMeeting(function () {
                logic.checkMeetingFunCcco(args.id);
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

    /** 切换会议接口 */
    checkMeetingFunCcco(meetingId) {
        if (_dmStore.meeting.nowmeeting.id == meetingId) {
            _dmTool.tip.show("已是当前会议");
            return
        }

        // 循环会议列表根据会议列表查询是否等于当前点击会议
        view.state.meetingList.map((item) => {
            if (item.id == meetingId) {
                // 重新进入当前会议
                _dmStore.login.getMeetDataCon([item]);
            }
        })
    },


    /** 格式化日期 */
    dataTime(date, isNotText) {
        var weekDay = [i18next.t("星期日"), i18next.t("星期一"), i18next.t("星期二"), i18next.t("星期三"), i18next.t("星期四"), i18next.t("星期五"), i18next.t("星期六")];
        var weekT = weekDay[date.getDay()];

        var nowDateTime = "";
        if (dm.isZhLang()) {
            nowDateTime = date.getFullYear() + "年" + (date.getMonth() + 1) + "月" + date.getDate() + "日" + " " + weekT + "";
        }
        else {
            nowDateTime = date.getFullYear() + "-" + (date.getMonth() + 1) + "-" + date.getDate() + " " + weekT + "";
        }

        if (isNotText) {
            var getMonthDate = date.getMonth() + 1;
            getMonthDate < 10 ? getMonthDate = '0' + getMonthDate : getMonthDate = getMonthDate;

            var getDayDate = date.getDate();
            getDayDate < 10 ? getDayDate = '0' + getDayDate : getDayDate = getDayDate;
            return nowDateTime = date.getFullYear() + "-" + getMonthDate + "-" + getDayDate;
        }
        return nowDateTime;
    },
    // 获取会议数据
    getInfoMeetingList(date, callback) {

        var params = {
            userId: _dmApi.user.id,
            openDate: date,
            closeDate: date
        }
        _dmApi.user.getUserMonthMeetingList(params).then(() => {
            view.state.meetingList = _dmApi.user.infoMeetingList;
            if (callback) {
                callback()
            }
        })
    },
    // 获取日历会议数据
    getUserMeetingCalendar(date, callback) {
        var dateList = "";
        // 请求的开始时间
        if (date) {
            dateList = date.split("-");
        } else {
            dateList = logic.dataTime(new Date(), true).split("-");
        }
        var startDate = dateList[0] + "-" + dateList[1] + "-" + "01";

        var endDate = dateList[0] + "-" + dateList[1] + "-" + new Date(dateList[0], dateList[1], 0).getDate();

        var params = {
            startDate: startDate,
            endDate: endDate,
        }
        _dmApi.user.userMeetingCalendar(params).then((res) => {
            if (res.code == 0) {
                view.state.infoMeetingCalendar = _dmApi.user.infoMeetingCalendar;
                if (callback) {
                    callback()
                }
            } else {
                _dmTool.tip.show(res.msg);
            }
        })
    },
};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 会议状态发生变化 */
        _dmWebsocket.on("changeMeetingInfo", function (_wsData) {
            if ($(view.self).is(":visible")) {
                view.dataFun({
                    nowuser: _dmApi.user,
                });
            }
        });
    },
    send: {}
};

$(function () {
    dm.pageInit().then((objectArg) => {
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

export default logic;