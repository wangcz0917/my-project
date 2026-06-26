/** 个人中心用户信息 */
let _dmApi, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

// 按需引入
import * as echarts from 'echarts/core';
import { GridComponent } from 'echarts/components';
import { LineChart } from 'echarts/charts';
import { UniversalTransition } from 'echarts/features';
import { CanvasRenderer } from 'echarts/renderers';
echarts.use([GridComponent, LineChart, CanvasRenderer, UniversalTransition]);

/** 模块数据 */
const state = {
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#userDetail",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {
        /** 当前用户 */
        nowuser: {},
        /** 图表对象 */
        chartObj: null,
        // 会议统计数据
        countObj: {
            dayMeetingNum: 0,
            monthMeetingNum: 0,
            taskNum: 0,
            approveNum: 0,
        },
        // 请求到的年度参数数据列表
        meetingStatisticsList: [],
        // 年度参会统计数据
        meetingStatistics: [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0],
        // 年度统计图表对象
        option: {},
        // 年度统计中的哪一年
        fullYear: null,
    },
    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).html(`<div id="userDetail">

                <div class="userDetailInfo">
                    <div class="userDetailInfoMain">
                        <div class="userDetailInfoMainImg"></div>
                        <div class="userDetailInfoMainMain">
                            <div class="userDetailInfoMainItem">
                                <div class="itemName"></div>
                            </div>
                            <div class="userDetailInfoMainItem">
                                <li class="itemCompany"><span></span></li>
                                <li class="itemRank"><span></span></li>
                            </div>
                        </div>
                        <div class="userDetailInfoMainBtn">
                            <li class="exitBtn">`+ i18next.t("退出登录") + `</li>
                        </div>
                    </div>
                </div>
            
                <div class="userDetailData">
                    <label>`+ i18next.t("会议统计") + `</label>
                    <ul>
                        <li class="dayMeeting">
                            <i></i>
                            <div>
                                <div><span></span>`+ i18next.t("/场") + `</div>
                                <div>`+ i18next.t("今日参加会议") + `</div>
                            </div>
                        </li>
                        <li class="monthMeeting">
                            <i></i>
                            <div>
                                <div><span></span>`+ i18next.t("/场") + `</div>
                                <div>`+ i18next.t("本月参加会议") + `</div>
                            </div>
                        </li>
                        <li class="taskData">
                            <i></i>
                            <div>
                                <div><span></span>`+ i18next.t("/个") + `</div>
                                <div>`+ i18next.t("我的任务数量") + `</div>
                            </div>
                        </li>
                        <li class="approveData">
                            <i></i>
                            <div>
                                <div><span></span>`+ i18next.t("/个") + `</div>
                                <div>`+ i18next.t("我的审批数量") + `</div>
                            </div>
                        </li>
                    </ul>
                </div>
            
                <div class="userDetailMeeting">
                    <div class="userDetailMeetingTitle">
                        <label>`+ i18next.t("年度参会") + `</label>
                        <span class="userYearLeft"></span>
                        <span class="userYear">-</span>
                        <span class="userYearRight userYearNot"></span>
                    </div>
                    <div id="userDetailMeetingChart"></div>
                </div>
            
            </div>`);
        }
    },
    /** 更新数据 */
    dataFun: function (obj) {
        this.state.nowuser = obj.nowuser;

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
        if (this.state.chartObj) {
            this.state.chartObj.clear();
        }
    },
    /** 数据可视化 */
    domFun: function () {

        var that = this;
        // 人员数据
        var userObj = this.state.nowuser;
        // 会议统计数据
        var countObj = this.state.countObj;

        // 用户信息
        {
            var userImgHtml = "";
            // 是否有头像
            if (userObj.avatarPath) {
                userImgHtml = `<span class="userAvatar" style="background-image:url(` + dm.userImg(userObj.avatarPath) + `)"></span>`;
            }
            // 无用户或者用户性别为女性时
            else if (userObj.id == 0 || userObj.userSex == dm.sysEnum.userSex.woman) {
                userImgHtml = `<span class="userAvatar woman"></span>`;
            }
            // 默认
            else {
                userImgHtml = `<span class="userAvatar"></span>`;
            }
            $(that.self).find(".userDetailInfoMainImg").html(userImgHtml)
            // 用户名
            $(that.self).find(".itemName").html(i18next.t(userObj.nickname || _dmStore.meeting.nowmeeting.config?.GUEST_NAME || '来宾'));
            // 单位
            $(that.self).find(".itemCompany>span").html(userObj.company || "-");
            // 职务
            $(that.self).find(".itemRank>span").html(userObj.userRank || "-");
        }

        // 会议统计
        {
            var numAnimtionFun = function (numBox, baseNumber, finalNum) {
                var step = (finalNum - baseNumber) / 30;//颗粒化可以控制速度
                var count = baseNumber; // 计数器
                var initial = 0;
                var timer = function () {
                    requestAnimFrame(() => {
                        count = count + step;
                        if (count >= finalNum) {
                            count = finalNum;
                        }
                        else {
                            timer();
                        }
                        initial = count.toFixed(0);
                        numBox.html(initial);
                    });
                }
                timer();
            }
            numAnimtionFun($(that.self).find(".dayMeeting span"), 0, countObj.dayMeetingNum);
            numAnimtionFun($(that.self).find(".monthMeeting span"), 0, countObj.monthMeetingNum);
            numAnimtionFun($(that.self).find(".taskData span"), 0, countObj.taskNum);
            numAnimtionFun($(that.self).find(".approveData span"), 0, countObj.approveNum);
        }

        that.state.meetingStatistics = [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0];
        that.state.meetingStatisticsList.map((item) => {
            that.state.meetingStatistics[item.month - 1] = item.count
        })
        that.state.meetingStatistics = that.state.meetingStatistics;

        var colorConst = {}
        switch (dm.sysTheme) {
            case "red": {
                colorConst = {
                    color: "#C73333",
                    Axisline: "rgba(199,51,51,0.4)",
                    AxisLabel: 'rgb(153,153,153)',
                    seriesLabel: "rgb(199,51,51)",
                    seriesColor: '#fff',
                    seriesAreaStyleColor1: 'rgba(223, 88, 88,0.6)',
                    seriesAreaStyleColor2: 'rgba(223, 88, 88,0.1)'
                }
            }
                break;
            case "artblue":
            default: {
                colorConst = {
                    color: "rgb(44, 210, 252)",
                    Axisline: "rgba(255,255,255,0.2)",
                    AxisLabel: 'rgba(255,255,255,0.7)',
                    seriesLabel: "rgba(0,0,0,0.3)",
                    seriesColor: '#fff',
                    seriesAreaStyleColor1: 'rgba(44, 210, 252,0.3)',
                    seriesAreaStyleColor2: 'rgba(44, 210, 252,0.03)'
                }
            }
                break;
        }

        // 参会情况
        {
            var chartDom = document.getElementById('userDetailMeetingChart');
            that.state.chartObj = echarts.init(chartDom);
            that.state.option = {
                color: [colorConst.color],
                grid: {
                    left: '2%',
                    right: '2%',
                    top: '15%',
                    bottom: '2%',
                    containLabel: true
                },
                xAxis: [
                    {
                        type: 'category',
                        data: [i18next.t('1月'), i18next.t('2月'), i18next.t('3月'), i18next.t('4月'), i18next.t('5月'), i18next.t('6月'), i18next.t('7月'), i18next.t('8月'), i18next.t('9月'), i18next.t('10月'), i18next.t('11月'), i18next.t('12月')],
                        splitLine: {
                            show: true,
                            lineStyle: {
                                color: colorConst.Axisline,
                                type: [3, 3],
                            },
                        },
                        axisLine: {
                            lineStyle: {
                                color: colorConst.Axisline,
                                type: [3, 3]
                            }
                        },
                        axisLabel: {
                            color: colorConst.AxisLabel,
                        }
                    }
                ],
                yAxis: [
                    {
                        type: 'value',
                        splitLine: {
                            show: true,
                            lineStyle: {
                                color: colorConst.Axisline,
                                type: [3, 3],
                            },
                        },
                        axisLine: {
                            lineStyle: {
                                color: colorConst.Axisline,
                                type: [3, 3]
                            }
                        },
                        axisLabel: {
                            color: colorConst.AxisLabel,
                        }
                    }
                ],
                series: [
                    {
                        type: 'line',
                        label: {
                            show: true,
                            position: 'top',
                            color: colorConst.seriesColor,
                            fontSize: 12,
                            backgroundColor: colorConst.seriesLabel,
                            padding: [6, 10, 2, 10]
                        },
                        areaStyle: {
                            opacity: 0.5,
                            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                                {
                                    offset: 0,
                                    color: colorConst.seriesAreaStyleColor1
                                },
                                {
                                    offset: 1,
                                    color: colorConst.seriesAreaStyleColor2
                                }
                            ])
                        },
                        data: this.state.meetingStatistics
                    }
                ]
            };

            that.state.option && that.state.chartObj.setOption(that.state.option);

        }

        var date = new Date();
        $(that.self).find(".userYear").html(date.getFullYear() + i18next.t("年"))
        that.eventFun();
    },

    // 更新年度参会视图
    setOption() {

        view.state.meetingStatistics = [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0];
        view.state.meetingStatisticsList.map((item) => {
            view.state.meetingStatistics[item.month - 1] = item.count
        })
        view.state.meetingStatistics = view.state.meetingStatistics;

        // 更新图表中数据
        view.state.option.series[0].data = view.state.meetingStatistics;
        // 刷新年度统计数据
        view.state.option && view.state.chartObj.setOption(view.state.option);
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
        clickFun(".exitBtn", function (_this) {
            that.trigger("exitBtn", {})
        })

        // 点击上一年
        clickFun(".userYearLeft", function (_this) {

            $(that.self).find(".userYearRight").removeClass("userYearNot");
            var date = new Date();

            state.fullYear = Number($(that.self).find(".userYear").html().slice(0, -1))
            // 小于四年时添加禁用样式
            if (date.getFullYear() - 4 == state.fullYear) {
                $(that.self).find(".userYearLeft").addClass("userYearNot")
            }
            if (date.getFullYear() - 5 == state.fullYear) {
                return
            }
            state.fullYear--
            $(that.self).find(".userYear").html(state.fullYear + i18next.t("年"));
            logic.setMeetingStatistics(state.fullYear);

        })
        // 点击下一年
        clickFun(".userYearRight", function (_this) {
            var date = new Date();
            $(that.self).find(".userYearLeft").removeClass("userYearNot");

            if ($(that.self).find(".userYear").html().slice(0, -1) >= date.getFullYear() - 1) {
                $(".userYearRight").addClass("userYearNot")
            }

            if ($(that.self).find(".userYear").html().slice(0, -1) >= date.getFullYear()) {

                return
            }

            state.fullYear++
            $(that.self).find(".userYear").html(state.fullYear + i18next.t("年"));

            logic.setMeetingStatistics(state.fullYear);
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

        view.pSelf = _dom;
        // 渲染页面
        var showStatisticsFun = function () {
            /** 数据初始化 */
            view.dataFun({
                nowuser: _dmApi.user,
                countObj: view.state.countObj,
            });
        }
        Promise.all([
            logic.getMonthUserMeeting(),
            logic.getDayMonthUserMeeting(),
            logic.getUserTaskNum(),
            logic.getUserApprovalNum(),
        ]).then((results) => {
            // 获取当前日期  
            let date = new Date();
            date = _dmTool.timeStatus.formatDate(date, 7);
            // 请求个人中心年度会议统计
            logic.setMeetingStatistics(date.split("-")[0], function () {
                showStatisticsFun()
            });
        }).catch((error) => {
            view.dataFun({
                nowuser: _dmApi.user,
                countObj: view.state.countObj,
            });
        });

        /** 点击注销 */
        view.on("exitBtn", function (args) {
            _dmStore.login.userExitFun(true);
        })

    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },
    // 年度参会数据
    setMeetingStatistics(year, callback) {
        var params = {
            "year": year
        }
        // 请求视图数据
        _dmApi.user.getMonthStatistics(params).then((res) => {
            if (res.code == 0) {
                view.state.meetingStatisticsList = res.data;
                if (callback) {
                    callback()
                } else {
                    view.setOption();
                }

            } else {
                _dmTool.tip.show(res.msg);
            }
        })
    },
    // 获取本月参加会议数量
    getMonthUserMeeting() {
        // 获取当前日期  
        let now = new Date();

        // 获取当前年份和月份  
        let year = now.getFullYear();
        let month = now.getMonth();

        // 计算本月的开始时间  
        let startOfMonth = new Date(year, month, 1);

        // 计算本月的结束时间  
        // 下个月的第一天减去 1 毫秒就是本月的最后一天（因为 JavaScript 的 Date 对象按毫秒计算）  
        let endOfMonth = new Date(year, month + 1, 0);

        startOfMonth = _dmTool.timeStatus.formatDate(startOfMonth, 7);

        endOfMonth = _dmTool.timeStatus.formatDate(endOfMonth, 7);

        var params = {
            startDate: startOfMonth,
            endDate: endOfMonth,
        }
        return _dmApi.user.userMeetingCalendar(params).then((res) => {
            if (res.code == 0) {
                view.state.countObj.monthMeetingNum = 0;
                _dmApi.user.infoMeetingCalendar.map((item) => {
                    view.state.countObj.monthMeetingNum += item.count
                })

                return view.state.countObj.monthMeetingNum;
            } else {
                _dmTool.tip.show(res.msg);
            }
        })
    },

    // 获取今日参加会议
    getDayMonthUserMeeting() {
        // 获取当前日期  
        let date = new Date();
        date = _dmTool.timeStatus.formatDate(date, 7);
        var params = {
            userId: _dmApi.user.id,
            openDate: date,
            closeDate: date
        }
        return _dmApi.user.getUserMonthMeetingList(params).then(() => {
            return view.state.countObj.dayMeetingNum = _dmApi.user.infoMeetingList.length;
        })
    },

    // 获取我的任务总数量
    getUserTaskNum() {
        var params = {
            "type": 1,                                  // 议题任务
            "pageNo": 1,
            "pageSize": 1,
            "initiateUserId": _dmApi.user.id,               // 发起任务的用户ID
            "dutyUserId": _dmApi.user.id,                   // 负责人用户ID
            "executeUserId": _dmApi.user.id,                // 执行人用户id
        }

        return _dmApi.user.getAssignmentList(params).then((res) => {
            if (res.code == 0) {
                return view.state.countObj.taskNum = res.data.total;
            } else {
                _dmTool.tip.show(res.msg);
            }
        })
    },

    // 获取审批总数量
    getUserApprovalNum() {
        var params = {
            "keyword": "",
            "pageNo": 1,
            "pageSize": 1,
            "relationType": [0, 4, 5],                    // 类型
            "workflowApprovalStatusList": [0, 1, 2],    // 审批状态
        }
        let isAssignment = false;
        return _dmApi.user.getWorkApprovalList(params, isAssignment).then((res) => {
            if (res.code == 0) {
                return view.state.countObj.approveNum = res.data.total;
            } else {
                _dmTool.tip.show(res.msg);
            }
        })
    },

};

/** 模块通信 */
const socket = {
    listen: function () { },
    send: {}
};

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

export default logic;