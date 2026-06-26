/**
 * 选择会议页面
 * 多会议情况下，初始未确认进入会议
 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "进入系统选择会议",
        /** 模块标识 */
        nickTitle: "XZHY",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.login
    }
};

/** 模块视图 */
const view = {
    /** 滑屏对象 */
    meetingSwiper: null,
    /** 容器标识 */
    self: "#enterMeeting",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 会议列表 */
        list: []
    },

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html("<div id='enterMeeting'></div>")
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
        /** 根据配置的参数来显示隐藏 账号登录按钮 */
        if (dm.sysParam.secondaryValidation == "0") {
            $(this.self).find(".topBarBack.topLogin").hide();
        } else {
            $(this.self).find(".topBarBack.topLogin").show();
        }

        this.state.list = obj.list;
        this.showFun();
    },
    /** 数据显示 */
    showFun: function () {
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
        if (!$(this.self).hasClass("vueMounted")) {
            that.vm = Vue.createApp({
                data() {
                    return {
                        /** 用户列表 */
                        list: [],
                        /** 终端是否为PC端 */
                        nodePc: false,
                        // 会议分页
                        pageNo: 1,
                        pageSize: 12,
                    }
                },
                template: `
                    <div class="topBtn">
                        <div class="topBarBack topLogin">
                            <i></i>
                            <span>{{backTxt("退出")}}</span>
                        </div>
                    </div>
                    <div class="enterMeetingTitle">
                        <span>{{backTxt("请选择要加入的会议")}}</span>
                    </div>
                    <div class="enterMeetingMain swiper-container">

                        <div class="enterMeetingMainBtn swiper-wrapper">
                            <div v-for="(pItem,pindex) in listTemp" class="swiper-slide" :key="pindex">
                                <div v-for="item in pItem" :key="item.id" :data-id="item.id" :data-status="item.status" :data-index="item.index" :class="['itemBox','status' + item.status]">
                                    <div class="lTitle"><span>{{item.meetingName}}</span></div>
                                    <div class="lList">
                                        <li>
                                            <label>{{backTxt("状态：")}}</label>
                                            <span>{{getMeetingStatusTxt(item)}}</span>
                                        </li>
                                        <li>
                                            <label>{{backTxt("时间：")}}</label>
                                            <span>{{getMeetingTimeTxt(item)}}</span>
                                        </li>
                                        <li>
                                            <label>{{backTxt("会议室：")}}</label>
                                            <span>{{getRoomNames(item.roomNames)}}</span>
                                        </li>
                                    </div>
                                    <div class="lBtn">
                                        <span>{{getBtnTxt(item)}}</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div class="swiper-pagination"></div>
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
                    /** 获取会议状态文本 */
                    getMeetingStatusTxt: (item) => {
                        switch (item.status) {
                            case dm.sysEnum.meetingStatus.notStarted:
                                return i18next.t("未开始")
                                break;
                            case dm.sysEnum.meetingStatus.progress:
                                return i18next.t("进行中")
                                break;
                            case dm.sysEnum.meetingStatus.prepare:
                                return i18next.t("预开始")
                                break;
                            case dm.sysEnum.meetingStatus.ended:
                                return i18next.t("已结束")
                                break;
                            default:
                                return i18next.t("其他")
                                break;
                        }
                    },
                    // 按钮文字
                    getBtnTxt: (item) => {
                        if (item.status == dm.sysEnum.meetingStatus.progress || item.status == dm.sysEnum.meetingStatus.prepare) {
                            return i18next.t("进入会议");
                        }
                        else {
                            return i18next.t("查看会议");
                        }
                    },
                    /** 获会议时间 */
                    getMeetingTimeTxt: (item) => {
                        let openTime = _dmTool.timeStatus.formatDate(item.openTime, 13);
                        let closeTime = _dmTool.timeStatus.formatDate(item.closeTime, 13);
                        return _dmTool.timeStatus.formatDate(openTime, 7) + " " + _dmTool.timeStatus.formatDate(openTime, 3) + "-" + _dmTool.timeStatus.formatDate(closeTime, 3);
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
                    },
                    chunkArray(arr, chunkSize = 3) {
                        let result = [];
                        for (let i = 0; i < arr.length; i += chunkSize) {
                            let chunk = arr.slice(i, i + chunkSize);
                            result.push(chunk);
                        }
                        return result;
                    }
                },
                computed: {
                    /** 一屏显示内容，分组 */
                    listTemp: function () {
                        var list = this.list;
                        var arrTemp = [];
                        var index = 0;
                        /** 一组数量 */
                        var sectionCount = 3;
                        for (var i = 0; i < list.length; i++) {
                            index = parseInt(i / sectionCount);
                            if (arrTemp.length <= index) {
                                arrTemp.push([]);
                            }
                            list[i].index = i + 1;
                            arrTemp[index].push(list[i]);
                        }
                        return arrTemp;
                    },
                },
                /** 数据变化 */
                updated() {
                    let self = this;
                    if (that.meetingSwiper) {
                        that.meetingSwiper.destroy();
                        that.meetingSwiper = null;
                    }
                    that.meetingSwiper = new _dmTool.Swiper(that.self + " .swiper-container", {
                        pagination: {
                            el: that.self + " .swiper-pagination",
                            clickable: true,
                        },
                        on: {
                            reachEnd: function () {
                                self.pageNo++;
                                // 判断用户绑定 是入座还是账号等方式登录
                                if (_dmApi.user.loginType != _dmApi.config.enums.loginType.seating) {
                                    _dmStore.meeting.meetingAllFunCcco(((_data) => {
                                        that.vueObj.list = _dmStore.meeting.meetingList;
                                        // 设置数据分组
                                        let list = self.chunkArray(_data);
                                        for (let index = 0; index < list.length; index++) {
                                            let str = "";
                                            for (let i = 0; i < list[index].length; i++) {
                                                let item = list[index][i];
                                                str += `
                                                    <div data-id="${item.id}" data-status="${item.status}" class="itemBox status${item.status}">
                                                        <div class="lTitle"><span>${item.meetingName}</span></div>
                                                        <div class="lList">
                                                            <li>
                                                                <label>`+ i18next.t("状态：") + `</label>
                                                                <span>${self.getMeetingStatusTxt(item)}</span>
                                                            </li>
                                                            <li>
                                                                <label>`+ i18next.t("时间：") + `</label>
                                                                <span>${self.getMeetingTimeTxt(item)}</span>
                                                            </li>
                                                            <li>
                                                                <label>`+ i18next.t("会议室：") + `</label>
                                                                <span>${self.getRoomNames(item.roomNames)}</span>
                                                            </li>
                                                        </div>
                                                        <div class="lBtn">
                                                            <span>${self.getBtnTxt(item)}</span>
                                                        </div>
                                                    </div>
                                                `
                                            }
                                            that.meetingSwiper.appendSlide(`<div class="swiper-slide">${str}</div>`);
                                        }

                                        that.eventFun();

                                    }), { pageNo: self.pageNo, pageSize: self.pageSize })
                                }
                            },
                        },
                    });
                    that.eventFun();
                },
                beforeUnmount() {
                }
            });
            that.vueObj = that.vm.mount(that.self);
        }
        that.vueObj.list = [];
        that.vueObj.list = that.state.list;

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

        /** 注销退出 */
        clickFun(".topLogin", function () {
            that.trigger("reback", {});
        });

        /** 选择进入会议 */
        clickFun(".itemBox", function (_this) {

            var mid = $(_this).attr("data-id");
            var mstatus = $(_this).attr("data-status");

            that.trigger("meetingClick", {
                id: mid,
                status: mstatus
            });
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
        /** 重置当前会议 */
        _dmStore.meeting.clearNowMeeting();

        console.log("登录页面 websocket连接")
        _dmWebsocket.webkitLoad(null);

        view.init(_dom);
        /** 数据初始化 */
        view.dataFun({
            list: _dmStore.meeting.meetingList
        })

        /** 点击注销退出 */
        view.on("reback", function (args) {
            // 用户登录方式进入 或 已绑定入座时 退出时 提示清除内容
            if (_dmApi.user.loginType != _dmApi.config.enums.loginType.seating || _dmApi.user.id) {
                _dmStore.login.userExitFun(true);
            }
            else {
                _dmStore.login.userExitYesFun();
            }
        })

        /** 点击查看会议详情 */
        view.on("meetingClick", function (args) {
            /** 选择的会议是否存在于集合中 */
            var meetingCheckT = [];
            if (_dmStore.meeting.meetingList.length > 0) {
                for (var i = 0; i < _dmStore.meeting.meetingList.length; i++) {
                    if (_dmStore.meeting.meetingList[i].id == args.id) {
                        meetingCheckT = _dmStore.meeting.meetingList[i];
                    }
                }

                if (_dmApi.user.id) {
                    var sendData = {};
                    sendData.userIds = [];
                    sendData.userIds.push(_dmApi.user.id);
                    sendData.meetingId = args.id;
                    sendData.nodeId = _dmApi.node.id;
                    sendData.isReplace = true;

                    socket.send.sendUserLeave(encodeURI(JSON.stringify(sendData)), sendData.meetingId, sendData.userIds);
                }


                /** 根据会议获取会议中的人员，并判断下一步 */
                _dmStore.login.detailFunCcco(meetingCheckT);
            }
            else {
                /** 操作过程中会议被删除 */
                _dmTool.tipInfo.show("warning", i18next.t("你操作的会议发生了变更。"));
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
    refreshMeeitingList(){
        if ($(view.self).is(":visible")) {
            /** 获取当前用户的所有会议 */
            _dmStore.meeting.meetingAllFunCcco(function () {
                /** 会议列表赋值 */
                dm.showModule("XZHY");
            }, { pageNo: 1, pageSize: 12 });
        }
    },
};

/** 模块通信 */
const socket = {
    listen: function () {
        // 会议列表发生变化
        _dmWebsocket.on("changeMeetingInfo", function (_wsData) {
            logic.refreshMeeitingList();
        });
    },
    send: {
        // 人员离座
        sendUserLeave(data, meetingId, userIds) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("userLeave", data, null, meetingId, null, userIds, [2, 3], "Allow");
        },
    }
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