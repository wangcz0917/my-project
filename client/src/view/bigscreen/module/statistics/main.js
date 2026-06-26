/** 签到统计 */

// 按需引入
import * as echarts from 'echarts/core';
import { GridComponent } from 'echarts/components';
import { LineChart } from 'echarts/charts';
import { UniversalTransition } from 'echarts/features';
import { CanvasRenderer } from 'echarts/renderers';
echarts.use([GridComponent, LineChart, CanvasRenderer, UniversalTransition]);


let _dmApi, _dmWebsocket, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "签到统计",
        /** 模块标识 */
        nickTitle: "QDTJ",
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
    self: "#statisticsDiv",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 手写对象 */
    canvasObj: null,
    /** 数据 */
    state: {
        /** 签到数据 */
        statisticsData: {},
    },
    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html("<div id='statisticsDiv'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        var that = this

        var userListCon = []
        var userList = _dmStore.user.userList


        obj.absentUserNameArray1 = []
        obj.askOffUserNameArray1 = []
        obj.signInUserNameArray1 = []


        if (obj.absentUserNameArray != '') {
            obj.absentUserNameArray = obj.absentUserNameArray.split("，");
        } else {
            obj.absentUserNameArray = []
        }

        if (obj.askOffUserNameArray != '') {
            obj.askOffUserNameArray = obj.askOffUserNameArray.split("，");
        } else {
            obj.askOffUserNameArray = []
        }

        if (obj.signInUserNameArray != '') {
            obj.signInUserNameArray = obj.signInUserNameArray.split("，");
        } else {
            obj.signInUserNameArray = []
        }

        userList.forEach(function (item, index) {

            if (obj.absentUserNameArray.indexOf(item.userId + '') == -1) {
                obj.absentUserNameArray1.push({ "name": item.user.userName, "id": item.userId, "type": 1 })
            } else {
                obj.absentUserNameArray1.push({ "name": item.user.userName, "id": item.userId, "type": 2 })
            }

            if (obj.askOffUserNameArray.indexOf(item.userId + '') == -1) {
                obj.askOffUserNameArray1.push({ "name": item.user.userName, "id": item.userId, "type": 1 })
            } else {
                obj.askOffUserNameArray1.push({ "name": item.user.userName, "id": item.userId, "type": 2 })
            }

            if (obj.signInUserNameArray.indexOf(item.userId + '') == -1) {
                obj.signInUserNameArray1.push({ "name": item.user.userName, "id": item.userId, "type": 1 })
            } else {
                obj.signInUserNameArray1.push({ "name": item.user.userName, "id": item.userId, "type": 2 })
            }

        })

        that.state.statisticsData = obj;
        that.state.userListCon = userListCon
        that.showFun();
        // that.eventFun();
    },
    /** 显示 */
    showFun: function () {

        var that = this;
        $(that.self).parent().addClass("active");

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

        var that = this
        if (!$(that.self).hasClass("vueMounted")) {
            that.vm = Vue.createApp({
                data() {
                    return {
                        /** 笔触颜色 */
                        statisticsData: {},
                        userListCon: [],
                    }
                },
                template: `
                    <div class="statisticsMain topLine">
                        <div class="statisticsMainDiv">
                            <div class="statisticsMainDivT">杭州席媒电子科技有限公司2020年新版无纸化讨论会议</div>
                            <div class="statisticsMainDivB">
                                <div class="statisticsMainDivBL">
                                    <div class="statisticsMainDivBLT">
                                        <div class="statisticsMainDivBTit">签到人数</div>
                                        <div class="statisticsMainDivBLTCon">
                                            <div>参会总人数</div>
                                            <span>{{statisticsData.total}}人</span>
                                        </div>
                                        <div class="statisticsMainDivBLTCon">
                                            <div>已签到</div>
                                            <span>{{statisticsData.signInCount}}人</span>
                                        </div>
                                        <div class="statisticsMainDivBLTCon">
                                            <div>未签到</div>
                                            <span>{{statisticsData.absentCount}}人</span>
                                        </div>
                                        <div class="statisticsMainDivBLTCon">
                                            <div>请假中</div>
                                            <span>{{statisticsData.askOffCount}}人</span>
                                        </div>
                                    </div>
                                    <div class="statisticsMainDivBLB">
                                        <div class="statisticsMainDivBTit">图形统计</div>
                                        <div id="statisticsMainDivBLBE"></div>
                                    </div>
                                </div>
                                <div class="statisticsMainDivBR">
                                    <div class="statisticsMainDivBTit">签到详情</div>
                                    <div class="statisticsMainDivBRItem" v-if="statisticsData.signInUserNameArray!=0">
                                        <div class="yet"><div></div> 已签到</div>
                                        <div class="statisticsMainDivBRItemC" >
                                            <span  v-for="(item,index) in statisticsData.signInUserNameArray1"  :key="index" :class="['show' + item.type]">{{item.name}}</span>
                                        </div>
                                    </div>
                                    <div class="statisticsMainDivBRItem" v-if="statisticsData.absentUserNameArray!=0">
                                        <div class="none"><div></div>未签到</div>
                                        <div class="statisticsMainDivBRItemC">
                                            <span  v-for="(item,index) in statisticsData.absentUserNameArray1"  :key="index" :class="['show' + item.type]">{{item.name}}</span>
                                        </div>
                                    </div>
                                    <div class="statisticsMainDivBRItem" v-if="statisticsData.askOffUserNameArray!=0">
                                        <div class="leave"><div></div>请假中</div>
                                        <div class="statisticsMainDivBRItemC">
                                            <span  v-for="(item,index) in statisticsData.askOffUserNameArray1"  :key="index" :class="['show' + item.type]">{{item.name}}</span>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>`,
                created() { },
                mounted() {
                    /** vue初始化完成 */
                    $(that.self).addClass("vueMounted");
                },
                methods: {

                },
                computed: {
                },
                /** 数据变化 */
                updated() {

                },
            });
            that.vueObj = that.vm.mount(that.self)
        }

        that.vueObj.statisticsData = {};
        that.vueObj.userListCon = [];

        that.vueObj.statisticsData = that.state.statisticsData;
        that.vueObj.userListCon = that.state.userListCon;

        that.eChartsFun();
        /** 按钮点击事件赋予 */
        that.eventFun();

        /** 显示效果处理 */
        var tT = $(that.self).find(".statisticsMain");
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });
    },

    /** 签到 */
    signIn: function (name) {
        var that = this

        var statisticsData = JSON.parse(JSON.stringify(that.state.statisticsData))
        that.state.statisticsData = {}
        /** 获取请假和未签到 人员数据 */
        var absentUserNameArray = statisticsData.absentUserNameArray
        var askOffUserNameArray = statisticsData.askOffUserNameArray
        var signInUserNameArray = statisticsData.signInUserNameArray

        var absentUserNameArray1 = statisticsData.absentUserNameArray1
        var askOffUserNameArray1 = statisticsData.askOffUserNameArray1
        var signInUserNameArray1 = statisticsData.signInUserNameArray1

        for (var i = 0; i < absentUserNameArray.length; i++) {
            if (absentUserNameArray[i] == name) {
                absentUserNameArray.splice(i, 1)
                statisticsData.absentCount--
            }
        }

        for (var i = 0; i < askOffUserNameArray.length; i++) {
            if (askOffUserNameArray[i] == name) {
                askOffUserNameArray.splice(i, 1)
                statisticsData.askOffCount--
            }
        }

        if (signInUserNameArray.indexOf(name) == -1) {
            signInUserNameArray.push(name)
            statisticsData.signInCount++
        }

        signInUserNameArray1.forEach(function (item, index) {
            if (item.id == name) {
                item.type = "2"
            }
        })

        askOffUserNameArray1.forEach(function (item, index) {
            if (item.id == name) {
                item.type = "1"
            }
        })

        absentUserNameArray1.forEach(function (item, index) {
            if (item.id == name) {
                item.type = "1"
            }
        })

        that.state.statisticsData = statisticsData

        that.showFun();

    },

    /** 签到 */
    noSignIn: function (name) {
        var that = this

        var statisticsData = JSON.parse(JSON.stringify(that.state.statisticsData))
        that.state.statisticsData = {}
        /** 获取请假和未签到 人员数据 */
        var absentUserNameArray = statisticsData.absentUserNameArray
        var askOffUserNameArray = statisticsData.askOffUserNameArray
        var signInUserNameArray = statisticsData.signInUserNameArray

        var absentUserNameArray1 = statisticsData.absentUserNameArray1
        var askOffUserNameArray1 = statisticsData.askOffUserNameArray1
        var signInUserNameArray1 = statisticsData.signInUserNameArray1

        for (var i = 0; i < askOffUserNameArray.length; i++) {
            if (askOffUserNameArray[i] == name) {
                askOffUserNameArray.splice(i, 1)
                statisticsData.askOffCount--
            }
        }

        /** 签到 */
        for (var i = 0; i < signInUserNameArray.length; i++) {
            if (signInUserNameArray[i] == name) {
                signInUserNameArray.splice(i, 1)
                statisticsData.signInCount--
            }
        }

        if (absentUserNameArray.indexOf(name) == -1) {
            absentUserNameArray.push(name)
            statisticsData.absentCount++
        }

        absentUserNameArray1.forEach(function (item, index) {
            if (item.id == name) {
                item.type = "2"
            }
        })

        askOffUserNameArray1.forEach(function (item, index) {
            if (item.id == name) {
                item.type = "1"
            }
        })

        signInUserNameArray1.forEach(function (item, index) {
            if (item.id == name) {
                item.type = "1"
            }
        })

        that.state.statisticsData = statisticsData

        that.showFun();

    },

    /** 请假 */
    leave: function (name) {
        var that = this

        var statisticsData = JSON.parse(JSON.stringify(that.state.statisticsData))
        that.state.statisticsData = {}
        /** 获取请假和未签到 人员数据 */
        var absentUserNameArray = statisticsData.absentUserNameArray
        var askOffUserNameArray = statisticsData.askOffUserNameArray
        var signInUserNameArray = statisticsData.signInUserNameArray

        var absentUserNameArray1 = statisticsData.absentUserNameArray1
        var askOffUserNameArray1 = statisticsData.askOffUserNameArray1
        var signInUserNameArray1 = statisticsData.signInUserNameArray1

        /** 未签到 */
        for (var i = 0; i < absentUserNameArray.length; i++) {
            if (absentUserNameArray[i] == name) {
                absentUserNameArray.splice(i, 1)
                statisticsData.absentCount--
            }
        }

        /** 签到 */
        for (var i = 0; i < signInUserNameArray.length; i++) {
            if (signInUserNameArray[i] == name) {
                signInUserNameArray.splice(i, 1)
                statisticsData.signInCount--
            }
        }

        /** 请假 */
        if (askOffUserNameArray.indexOf(name) == -1) {
            askOffUserNameArray.push(name)
            statisticsData.askOffCount++
        }

        askOffUserNameArray1.forEach(function (item, index) {
            if (item.id == name) {
                item.type = "2"
            }
        })

        signInUserNameArray1.forEach(function (item, index) {
            if (item.id == name) {
                item.type = "1"
            }
        })

        absentUserNameArray1.forEach(function (item, index) {
            if (item.id == name) {
                item.type = "1"
            }
        })

        that.state.statisticsData = statisticsData

        that.showFun();
    },

    /** svg 饼状图 */
    eChartsFun: function () {
        var that = this
        var myChart = echarts.init(document.getElementById('statisticsMainDivBLBE'));


        /** 绘制图表 */
        myChart.setOption({
            legend: {
                orient: 'vertical',
                x: 'left',
                data: ['已签到', '未签到', '请假中']
            },
            series: [
                {
                    type: 'pie',
                    radius: ['30%', '70%'],
                    avoidLabelOverlap: false,
                    label: {
                        show: false,
                        position: 'center',
                        emphasis: {
                            show: true
                        }
                    },
                    labelLine: {
                        show: false
                    },
                    emphasis: {
                        label: {
                            show: true,
                            fontSize: '30',
                            fontWeight: 'bold'
                        }
                    },
                    data: [
                        { value: that.state.statisticsData.signInCount, name: '已签到' },
                        { value: that.state.statisticsData.absentCount, name: '未签到' },
                        { value: that.state.statisticsData.askOffCount, name: '请假中' }
                    ]
                }
            ]
        });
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
        logic.signInStatisticsFunCcco(function (res) {
            if (res.code == 0) {
                view.init(_dom);
                view.dataFun(res.data)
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

    /** 获取统计数据 */
    signInStatisticsFunCcco: function (callback) {
        _dmApi.signInStatisticsFun(function (res) {
            if (callback) {
                callback(res)
            }
        })
    },
    signChange: function (_type, _userId) {
        if ($(view.self).find(".statisticsMain").hasClass("active")) {
            if (_type == 1) {
                view.signIn(_userId)
            } else if (_type == 2) {
                view.noSignIn(_userId)
            } else {
                view.leave(_userId)
            }
        }
    }

};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 大屏获取人员签到或者请假 type==1 是签到 2 是未签到  3是请假 */
        _dmWebsocket.on("signChanges", function (_wsData) {
            logic.signChange(_wsData.data.type, _wsData.data.userId);
        });
    },
    send: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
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