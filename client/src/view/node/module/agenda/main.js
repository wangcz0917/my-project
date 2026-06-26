/** 会议议程 */
let _dmApi, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "会议议程",
        /** 模块标识 */
        nickTitle: "HYYC",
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
    self: "#agenda",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 当前显示会议对象 */
        meeting: {
            /** 名称 */
            title: "",
            /** 开会时间 */
            opentime: "",
            /** 地点 */
            roomNames: [],
            /** 主持人 */
            hoster: ""
        },
        /** 议题列表 */
        topicList: {
            /** 名称 */
            title: ""
        }
    },

    /** 初始化 */
    init: function (_self) {

        if (!$(this.self).length) {
            _self.html("<div id='agenda'></div>");
        }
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

        this.state.meeting = obj.meeting;
        this.state.topicList = obj.topicList;

        this.showFun();
    },
    /** 显示 */
    showFun: function () {

        $(this.self).parent().addClass("active");

        var tT = $(this.self);
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        /** 动画延迟 */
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
                        meeting: {},
                        topicList: []
                    }
                },
                template: `
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>{{backTxt("返回")}}</span>
                        </div>
                    </div>
                    <div class="agendaDiv subPageBg">
                        <div class="agendaDivTop">
                            <div class="agendaDivTopTitle"></div>
                            <div class="agendaDivTopTxt">
                                <span class="agendaDivTopTxtTime">{{getMeetingTimeFun(meeting)}}</span>
                                <span class="agendaDivTopTxtAddr">{{getRoomNames(meeting.roomNames)}}</span>
                                <span class="agendaDivTopTxtHoster"><span>{{getMeetingHosters()}}</span></span>
                            </div>
                        </div>
                
                        <div class="agendaDivMain">
                            <div>
                                <li v-for="(item,index) in topicList" class="itemLi">
                                    <div class="itemLiTitle"><label>{{getNoFun(index)}}</label><span>{{item.title}}</span></div>
                                    <div v-for="(extendsItem,vindex) in item.extendProperties" :key="'f'+vindex">
                                        <label>{{extendsItem.propertyName}}：</label>
                                        <span>{{extendsItem.propertyValue=="" ?"-" : extendsItem.propertyValue}}</span>
                                    </div>
                                </li>
                            </div>
                            <i class="bottomLogo"></i>
                        </div>
                    </div>`,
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
                    /** 格式化序号 */
                    getNoFun: (index) => {
                        if (dm.isZhLang()) {
                            return dm.cNo[index + 1] + "、";
                        }
                        else {
                            return index + 1 + ".";
                        }
                    },
                    /** 格式化会议时间 */
                    getMeetingTimeFun: (_meeting) => {
                        if (_meeting.openTime) {
                            return _dmTool.timeStatus.formatDate(_meeting.openTime, 7) + " " + _dmTool.timeStatus.formatDate(_meeting.openTime, 3) + "-" + _dmTool.timeStatus.formatDate(_meeting.closeTime, 3);
                        } else {
                            return "-";
                        }
                    },
                    /** 格式化用户 */
                    getFormatUserFun: (item) => {
                        if (item.confereeArray) {
                            return (item.confereeArray).toString().replace(/,/g, "，");
                        }
                        else {
                            return "";
                        }
                    },
                    // 会议主持人
                    getMeetingHosters: () => {
                        var hosterNames = ""
                        _dmStore.user.hosterIds.forEach((item, index) => {
                            if (index > 0) {
                                hosterNames += ",";
                            }
                            hosterNames += _dmStore.user.getUserInfo(item).nickname;
                        })
                        // 自己是主持人时把自身名称也渲染到页面上
                        if (_dmStore.user.isHost) {
                            hosterNames += (hosterNames? "," : "") + _dmApi.user.nickname;
                        }
                        return hosterNames;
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
                    _dmTool.splitWord.format(that.vueObj.meeting.meetingName, $(".agendaDivTopTitle")[0]);
                    that.eventFun();
                },
            });
            that.vueObj = that.vm.mount(that.self)
        }
        that.vueObj.meeting = "";
        that.vueObj.topicList = [];
        that.vueObj.meeting = that.state.meeting;
        that.vueObj.topicList = that.state.topicList;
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

        // 遍历会议，查找会议室名称
        var meetingItem = _dmStore.meeting.nowmeeting;
        meetingItem.roomNames = [];
        meetingItem.roomNos.forEach(roomItem => {
            _dmApi.config.rooms.forEach(configRoomItem => {
                if (roomItem == configRoomItem.roomNo) {
                    meetingItem.roomNames.push(configRoomItem.name);
                }
            })
            // 处理空值
            if (!(meetingItem.roomNames && meetingItem.roomNames.length > 0)) {
                meetingItem.roomNames = [""];
            }
        })

        /** DOM初始化 */
        view.init(_dom);
        /** 数据初始化 */
        view.dataFun({
            meeting: meetingItem,
            topicList: _dmStore.meeting.nowmeeting.topics
        });

        /** 返回 */
        view.on("reback", function (args) {
            dm.backPageFun();
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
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