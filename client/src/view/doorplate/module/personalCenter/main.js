/** 个人中心 */
let _dmTool, _dmStore, _dmApi, _dmClient;
/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "个人中心",
        /** 模块标识 */
        nickTitle: "GRZX",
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
    self: "#personalCenter",
    /** 数据 */
    state: {
        // 点击切换的时间
        newVar: "",
        // 人员信息
        user: {},
        // 会议列表
        nowUserMeetingList: [],
    },
    /** 初始化 */
    init: function (_self) {
        /** DOM结构 */
        if (!$(this.self).length) {
            _self.html(`
                <div id="personalCenter">
                    <div class="userInfoBox">
                        <div class="userInfo">
                            <div class="userPicture"></div>
                            <div class="userInfoNameBox">

                            </div>
                        </div>
                        <div class="userInfoExit">
                            <span>退出登录</span>
                            <div class="exitBtnBg"></div>
                        </div>
                    </div>
                    <div class="userMeeting">
                        <div class="userMeetingDateBox">
                            <div>
                                <div class="userReservationDateIcon"></div>
                                <div class="userMeetingDate"></div>
                                <div class="userMeetingWeek"></div>
                                <div class="userSwitchBox">
                                    <div class="userSwitchLeft">
                                        <div class="userArrow"></div>
                                    </div>
                                    <div class="userSwitchLeftLine"></div>
                                    <div class="userSwitchRingthLine"></div>
                                    <div class="userSwitchRingth">
                                        <div class="userArrow"></div>
                                    </div>
                                </div>
                                <div class="userToday">今天</div>
                            </div>
                            <div class="todayReservation">
                                <span class="todayReservationText">今日预约：</span>
                                <span class="todayReservationNum">5场</span>
                            </div>
                        </div>
                        <div class="userMeetingListBox">
                           
                        </div>
                    </div>
                    <div class="exitLogon">
                        <div class="exitLogonTitle">退出登录</div>
                        <div class="exitLogonBtnBox">
                            <div class="cancelBtn">关闭</div>
                            <div class="exitBtn">退出</div>
                        </div>
                    </div>
                    <div class="exitLogonBg"></div>
                </div>
            `);
        }
    },
    /** 数据更新 */
    dataFun: function (data) {
        // 初始化日期时间
        view.state.newVar = data.sysTime;
        // 人员信息
        this.state.user = data.user;
        // 会议列表
        this.state.nowUserMeetingList = data.nowUserMeetingList;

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
        // 设置个人信息
        $(this.self).find(".userInfo").html("");
        var companyLine = ""
        if (this.state.user.company && this.state.user.userRank) {
            companyLine = `
                `+ this.state.user.company && this.state.user.company ?'<span class="companyLine"></span>':"" +`
            `
        }

        var companyStr = `
            <div class="userInfoCompany">
                <span class="company">`+ (this.state.user.company ? this.state.user.company : "") + `</span>
                `+ companyLine +`
                <span class="position">`+ (this.state.user.userRank ? this.state.user.userRank : "") + `</span>
            </div>`

        if (!this.state.user.company && !this.state.user.userRank) {
            companyStr = "";
        }
        
        
        var userInfoStr = "";
        userInfoStr = `
            <div class="userPicture"></div>
            <div class="userInfoNameBox">
                <div class="userInfoName">`+ this.state.user.nickname + `</div>
                `+ companyStr +`
            </div>
        `

        $(this.self).find(".userInfo").append(userInfoStr);

        if (this.state.user.avatarPath) {
            var that = this;
            var img = new Image();

            // 设置图片的源路径
            img.src = this.state.user.avatarPath;

            // 当图片加载完成后触发 onload 事件
            img.onload = function () {
                $(that.self).find(".userPicture").css({
                    "backgroundImage": this.state.user.avatarPath
                })
            };

        }
        // 会议列表
        this.renderingSetDate();

        this.eventFun();
    },

    // 设置自身相关会议
    setUserMeeting: function () {
        // 设置自身相关会议
        $(this.self).find(".userMeetingListBox").html("");
        // 今日的会议列表
        var userMeetingListBoxStr = "";
        // 今日会议数量
        var todayReservationNum = 0;
        this.state.nowUserMeetingList.map((item, index) => {
            var openTimeYear =  _dmTool.timeStatus.formatDate(item.openTime, 12)

            var currentTime = _dmTool.timeStatus.formatDate(this.state.newVar, 12);

            // 会议时间不等于当前选择时间时则不展示数据
            if (openTimeYear != currentTime) {
                return
            }
            todayReservationNum++

            var openTime = _dmTool.timeStatus.formatDate(item.openTime, 3);
            var closeTime = _dmTool.timeStatus.formatDate(item.closeTime, 3);
            // 会议状态 0未开始、1进行中、2已结束
            var statusStr = "";
            switch (item.status) {
                case 0:
                    statusStr = "未开始";
                    break;

                case 1:
                    statusStr = "进行中";
                    break;

                case 2:
                    statusStr = "已结束";
                    break;

                case 9:
                    statusStr = "待审批";
                    break;

                default:
                    break;
            }

            userMeetingListBoxStr += `
                <div class="userMeetingList">
                    <div class="userMeetingListTop">
                        <div class="userMeetingListIcon"></div>
                        <div class="meetingListTime">`+ openTime + ` - ` + closeTime + `</div>
                        <div class="usermeetingStateText usermeetingStateText`+ item.status + `">` + statusStr + `</div>
                        <div class="usermeetingState usermeetingState`+ item.status + `"></div>
                    </div>
                    <div class="userMeetingContent">`+ item.meetingName + `</div>
                </div>
            `
        })

        if (!userMeetingListBoxStr) {
            userMeetingListBoxStr = `<div class='notData'><div class='notDataImg'></div><span>暂无会议</span></div>`
        }

        $(this.self).find(".todayReservationNum").html(todayReservationNum);

        $(this.self).find(".userMeetingListBox").append(userMeetingListBoxStr);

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
        // 切换前一天日期
        clickFun(".userSwitchLeft", function (_this) {
            that.trigger("userSwitchLeft", { _this });
        })
        // 切换后一天日期
        clickFun(".userSwitchRingth", function (_this) {
            that.trigger("userSwitchRingth", { _this });
        })
        // 点击今天日期
        clickFun(".userToday", function (_this) {
            that.trigger("userToday", { _this });
        })
        // 点击退出登录
        clickFun(".userInfoExit", function (_this) {
            $(that.self).find(".exitLogon").css({ "display": "flex" });
            $(that.self).find(".exitLogonBg").show();
        })
        // 退出登录点击取消
        clickFun(".cancelBtn", function (_this) {
            $(that.self).find(".exitLogon").hide();
            $(that.self).find(".exitLogonBg").hide();
        })

        // 退出登录
        clickFun(".exitBtn", function (_this) {
            _dmApi.user.id = "";
            _dmApi.user.nickname = "";
            $(that.self).find(".exitLogon").hide();
            $(that.self).find(".exitLogonBg").hide();
            dm.showModule("MPSY");
        })

    },
    // 设置切换日期时元素的展示
    renderingSetDate: function (isToday) {
        var that = this;

        var time = null;

        $(this.self).find(".userToday").addClass("timeDayActive");
        time = new Date(that.state.newVar);
        $(this.self).find(".userSwitchLeft").removeClass("userSwitchLeftActive");
        if (isToday) {
            $(this.self).find(".userToday").removeClass("timeDayActive");
            // 不能查看今天之前的日期
            $(this.self).find(".userSwitchLeft").addClass("userSwitchLeftActive");
        }


        var day = time.getDate() < 10 ? "0" + time.getDate() : time.getDate();

        var today = new Date(_dmTool.timeStatus.sysTime).getDate() < 10 ? "0" + new Date(_dmTool.timeStatus.sysTime).getDate() : new Date(_dmTool.timeStatus.sysTime).getDate();
        if (day == today) {
            $(this.self).find(".userToday").removeClass("timeDayActive");
            $(this.self).find(".userSwitchLeft").addClass("userSwitchLeftActive");
        }


        $(this.self).find(".userSwitchRingth").removeClass("userSwitchRingthActive");

        // 大于七天禁用按钮
        if (that.state.newVar >= _dmTool.timeStatus.sysTime + (6 * (24 * 60 * 60 * 1000))) {
            $(this.self).find(".userSwitchRingth").addClass("userSwitchRingthActive");
        }

        $(this.self).find(".userMeetingDate").text(_dmTool.timeStatus.formatDate(view.state.newVar, 8));
        $(this.self).find(".userMeetingWeek").text(_dmTool.timeStatus.formatDate(view.state.newVar, 9));

        logic.getMeetings(that.state.newVar, function () {
            that.setUserMeeting()
        })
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
        view.init(_dom);


        logic.getMeetings(_dmTool.timeStatus.sysTime, function () {
            view.dataFun({
                sysTime: _dmTool.timeStatus.sysTime,
                user: _dmApi.user,
                nowUserMeetingList: _dmApi.meetings,
            })

        })

        // 切换前一天日期
        view.on("userSwitchLeft", function (args) {
            // 不能查看小于今天的日期
            if ($(args._this).hasClass("userSwitchLeftActive")) {
                return
            }
            view.state.newVar -= 86400000;
            view.renderingSetDate()
        })

        // 切换后一天日期
        view.on("userSwitchRingth", function (args) {
            // 大于七天则禁用
            if ($(args._this).hasClass("userSwitchRingthActive")) {
                return
            }
            view.state.newVar += 86400000;
            view.renderingSetDate()
        })

        // 点击今天的日期
        view.on("userToday", function (args) {
            view.state.newVar = _dmTool.timeStatus.sysTime;
            view.renderingSetDate(true)
        })


    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },
    getMeetings(sysTime, callback) {
        var startDate = _dmTool.timeStatus.formatDate(sysTime, 7);
        var endDate = _dmTool.timeStatus.formatDate(sysTime, 7);
        _dmApi.user.getMeetings(startDate, endDate).then(function () {
            /** 当前用户可参加的会议列表 */
            view.state.nowUserMeetingList = _dmApi.meetings;

            if (callback) {
                callback()
            }
        });
    },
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
        _dmClient = objectArg.dmClient;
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