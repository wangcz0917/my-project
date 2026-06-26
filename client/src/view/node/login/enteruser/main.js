/**
 * 选择参会人员页面
 * 未确认参会人员时，主动选择
 */
let _dmApi, _dmTool, _dmStore, _dmWebsocket;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "进入系统选择人员",
        /** 模块标识 */
        nickTitle: "XZRY",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.login
    },
};

/** 模块视图 */
const view = {
    /** 滑屏对象 */
    userSwiper: null,
    /** 容器标识 */
    self: "#enterUser",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 用户列表 */
        list: []
    },
    isResettingSwiper: false,        // 是否重置Swiper

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            this.isResettingSwiper = true;
            _self.html("<div id='enterUser'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        var that = this;
        var list = JSON.parse(JSON.stringify(obj.list));

        /** 根据配置的参数来显示隐藏 退出到账号登录按钮 */
        if (dm.sysParam.secondaryValidation == "0") {
            $(this.self).find(".topBarBack.topLogin").hide();
        } else {
            $(this.self).find(".topBarBack.topLogin").show();
        }
        // 高等级会议不显示来宾
        if (!_dmApi.config.system['SYSTEM_LEVEL_SWITCH']) {
            /** 添加来宾 */
            list.unshift({
                meetingId: _dmStore.meeting.nowmeeting.id,
                nodeId: "",
                id: "",
                avatarPath: "",
                userSex: 0,
                nickname: i18next.t(_dmStore.meeting.nowmeeting.config?.GUEST_NAME) || i18next.t('来宾'),
                company: ""
            })
        }

        list.map((item)=>{
            // 获取最后一个"（"的位置
            let lastIndex = item.nickname.lastIndexOf("（");
            // 分割字符串
            let nickname = lastIndex != -1 
            ? [item.nickname.slice(0, lastIndex), item.nickname.slice(lastIndex + 1)]
            : [item.nickname];
            _dmApi.config.system.USER_LEVEL_CONFIG.levelConfigOptinosList.map((list)=>{
                if (item.nickname.indexOf(list.optionName) != -1) {
                    item.nickname = nickname[0];
                    item.optionName = list.optionName;
                }
            })
        })
        this.state.list = list;
        this.showFun();
    },
    /** 数据显示 */
    showFun: function () {
        $(this.self).parent().addClass("active");
        var tT = $(this.self);
        /**
         * 显示效果处理，换位等，改变数据，不加载动画
         * if (tT.hasClass("active")) {
         *     tT.removeClass("active")
         * }
         * setTimeout(function () {
         */
        tT.addClass("active");
        /** }) */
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
                        /** 用户列表 */
                        list: [],
                        /** 女性值 */
                        userSexWoman: dm.sysEnum.userSex.woman,
                        /** 当前签到数据 */
                        signNum: 0
                    }
                },
                template: `
                    <div class="topBtn">
                        <div class="topBarBack topMeet">
                            <i></i>
                            <span>{{backTxt("选择会议")}}</span>
                        </div>
                        <div class="topBarBack topLogin">
                            <i></i>
                            <span>{{backTxt("退出")}}</span>
                        </div>
                    </div>
                    <div class="enterUserTitle">
                        <span>{{backTxt("请选择参会用户")}}</span>
                    </div>
                    <div class="enterUserMain swiper-container">
                        <div class="enterUserMainBtn swiper-wrapper">
                            <div v-for="(pItem,index) in listTemp" class="swiper-slide" :key="index">
                                <div v-for="item in pItem" class="userDiv" :class="getMeetingStatusStyleFun(item)"
                                    :data-id="item.id" :data-status="getMeetingStatunFun(item)" :data-txt="getMeetingStatusTxtFun(item)">
                                    <div v-if="item.avatarPath" class="userImg userAvatar" :style="{backgroundImage:getUserImg(item.avatarPath)}">
                                        <span v-if="item.optionName">
                                            {{ item.optionName }}
                                        </span>
                                    </div>
                                    <div v-else :class="['userImg userAvatar',{woman:item.userSex == userSexWoman}]">
                                        <span v-if="item.optionName">
                                            {{ item.optionName }}
                                        </span>
                                    </div>
                                    <div class="lName">{{item.nickname}}</div>
                                    <div class="lGroup">{{item.company || "-"}}</div>
                                </div>
                            </div>
                        </div>
                        <div class="swiper-pagination"></div>
                        <div class="enterUserMainTag">
                            <i></i>
                            <span>{{backTxt("已入座：")}}</span>
                            <span class="enterUserMainTagNum">{{signNum}}/{{list.filter(item => item.id).length}}</span>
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
                    /** 状态class */
                    getMeetingStatusStyleFun: (item) => {
                        /** 入座、当前用户标识 */
                        return "status" + ((item.nodeId == '' || item.nodeId == 0) ? '0' : (item.nodeId == _dmApi.node.id ? '2' : '1'))
                    },
                    /** 状态文本 */
                    getMeetingStatusTxtFun: (item) => {
                        /** 入座、当前用户标识 */
                        return (item.nodeId == '' || item.nodeId == 0) ? '' : (item.nodeId == _dmApi.node.id ? i18next.t('当前') : i18next.t('已入座'))
                    },
                    /** 绑定状态 */
                    getMeetingStatunFun: (item) => {
                        return (item.nodeId == '' || item.nodeId == 0) ? '0' : '1'
                    },
                    // 用户头像异常处理
                    getUserImg: function (url) {
                        return "url(" + dm.userImg(url) + ")";
                    }
                },
                computed: {
                    /** 一屏显示内容，分组 */
                    listTemp: function () {
                        var list = this.list;
                        var arrTemp = [];
                        var index = 0;
                        /** 一组数量 */
                        var sectionCount = 14;
                        /** 已入座人数 */
                        var signNum = 0;
                        for (var i = 0; i < list.length; i++) {
                            index = parseInt(i / sectionCount);
                            if (arrTemp.length <= index) {
                                arrTemp.push([]);
                            }
                            if (this.list[i].nodeId != "" && this.list[i].nodeId != 0) {
                                signNum++;
                            }
                            arrTemp[index].push(list[i]);
                        }

                        this.signNum = signNum;
                        return arrTemp;
                    },
                },
                /** 数据变化 */
                updated() {
                    // 没有初始化过，但有Swiper则进行重置
                    if (that.isResettingSwiper && that.userSwiper) {
                        that.userSwiper.destroy();
                        that.userSwiper = null;
                    }
                    if (that.userSwiper) {
                        return
                    }
                    that.userSwiper = new _dmTool.Swiper('#enterUser .swiper-container', {
                        pagination: {
                            el: '#enterUser .swiper-pagination',
                            clickable: true,
                        }
                    });
                    that.eventFun();
                },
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

        /** 会议选择 */
        clickFun(".topMeet", function () {
            that.trigger("remeet", {});
        });

        /** 退出 */
        clickFun(".topLogin", function () {
            that.trigger("relogin", {});
        });

        /** 点击用户 */
        clickFun(".enterUserMain .userDiv", function (_this) {
            var userId = $(_this).attr("data-id");
            var ustatus = $(_this).attr("data-status");
            //当前会议
            var meetingId = _dmStore.meeting.nowmeeting.id;
            var uChange = $(_this).hasClass("status2");
            that.trigger("userClick", {
                id: userId,
                status: ustatus,
                meetingId: meetingId,
                userChange: uChange
            });
        });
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
        /** 数据初始化 */
        view.dataFun({
            list: _dmStore.user.userList
        })

        /** 点击返回会议列表 */
        view.on("remeet", function (args) {
            /** 获取当前终端终端所有的正在进行中的会议 */
            _dmStore.login.getMeetingListInfoFunCcco(true)
        })

        /** 点击用户登录 */
        view.on("relogin", function (args) {
            dm.showModule("ZHDL");
        })

        /** 点击选择用户 */
        view.on("userClick", function (args) {
            var enterYes = function () {
                _dmTool.loadTip.show(i18next.t("确认用户身份中..."), true);
                /** 根据内容来显示加载内容 */
                _dmStore.login.dragShow = false;
                /** 判断是来宾还是人员 为空就是添加来宾 */
                if (args.id == "") {
                    /** 来宾入座 */
                    _dmApi.node.seatUser(true, "", _dmStore.meeting.nowmeeting.id).then((res) => {
                        if (res.code == 0) {
                            _dmStore.login.userSeatYesFun(_dmStore.meeting.nowmeeting);
                        }
                        else {
                            _dmTool.tip.show(res.msg);
                        }
                    });

                } else {
                    _dmApi.user.getUserInfo(false, args.id).then((res)=>{
                        if (res.code == 0) {
                            if (res.data.userStatus != _dmApi.config.enums.userStatusEnum.normal) {
                                _dmTool.tip.show("当前人员状态不正常，请联系管理员进行处理！");
                                _dmTool.loadTip.hide();
                                return;
                            }
                        }
                        _dmStore.login.userSeatFun(args.id, _dmStore.meeting.nowmeeting)
                    })
                }
            };

            if (args.userChange) {
                /** 本人，未更换，直接进入 */
                enterYes();
            }
            else {
                var txt;
                var title;
                var isReplaceSeat = false;
                /** 已入座 */
                if (args.status == 1) {
                    txt = "本用户已在其他终端入座，确认换位？"
                    title = "用户换位中..."
                    isReplaceSeat = true;
                } else {
                    txt = "确认入座！"
                    title = "入座中..."
                    isReplaceSeat = false;
                }

                _dmTool.alertBox.show({
                    type: "info",
                    txt: i18next.t(txt),
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "default",
                        fun: function () {

                            _dmTool.tip.show(title);

                            enterYes();

                            if (args.id && isReplaceSeat) {
                                var sendData = {};
                                sendData.userIds = [];
                                sendData.userIds.push(args.id);
                                sendData.nodeId = _dmApi.node.id;
                                sendData.isReplace = true;

                                socket.send.sendUserLeave(encodeURI(JSON.stringify(sendData)), sendData.userIds);
                            }
                        }
                    }],
                    isClose: true
                });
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
    // 刷新当前参会人员得入座状态
    setSeatingStatus(callback) {
        if ($(view.self).hasClass("active")) {
            view.isResettingSwiper = false;
            /** 数据初始化 */
            view.dataFun({
                list: _dmStore.user.userList
            })
            if (callback) {
                callback()
            }
        }
    },
};

/** 模块通信 */
const socket = {
    listen: function () {
        // 参会人员发生更改
        _dmWebsocket.on("userSelectList", function (_wsData) {
            /** 获取当前会议中的所有人员 */
            _dmStore.user.getMeetUserSCcco(function () {
                if ($(view.self).is(":visible")) {
                    dm.hideModule("XZRY", true);
                    setTimeout(function () {
                        /** 初始化,前往选择人员页面 */
                        dm.showModule("XZRY");
                    }, 200);
                }
            });
            
            // 进入系统后，并且会议类型为议题模式
            if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "topic") {
                _dmStore.meeting.nowmeeting.getTopics().then(()=>{
                    if (dm.uiPageUrl.length != 0) {
                        if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTWJ") {
                            /** 加载首页议题列表 */
                            dm.showModule("YTWJ");
                        }
                    }
                });
            }
        });
    },
    send: {
        // 人员离座
        sendUserLeave(data, userIds) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("userLeave", data, null, _dmStore.meeting.nowmeeting.id, null, userIds, [2, 3], "Allow");
        },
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