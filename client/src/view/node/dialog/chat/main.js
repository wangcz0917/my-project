/** 聊天框 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "聊天框",
        /** 模块标识 */
        nickTitle: "LTK",
        /** 展示方式 是否为浮动窗口 */
        isFloat: true,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    },
    /** 未读的会务消息数量 */
    noReadWaiterNum: 0,
    /** 未读的用户消息总人数 */
    noReadUserNum: 0,
    // 当前聊天用户的id
    nowChatUserId: "",
    /** 会务内容 */
    waiter: {},
    /** 自己对象 */
    user: {
        // id: "",
        // avatarPath: "",
        // userSex: "",
        // nickname: ""
    },
    /** 对方对象 */
    bUser: {
        // id: "",
        // avatarPath: "",
        // userSex: "",
        // nickname: ""
    },
    /** 聊天内容,会务的user为0 */
    txt: [
        // {
        //     time: "1703659154000",
        //     userId: "0",
        //     t: "您好！"
        // }
    ],
    /** 是否开启 */
    status: false,
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#chatDiv",
    /** 外层容器 */
    pSelf: null,
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 移动对象 */
    moveObj: null,
    /** 数据 */
    state: {
        /** 自己对象 */
        user: null,
        /** 对方对象 */
        bUser: null,
        /** 聊天内容,会务的user为0 */
        txt: [],
        /** 短语,与会务交流专用 */
        short: [
            { id: "1", name: i18next.t("服务人员"), ico: "../../../static/temp/call/1.png" },
            { id: "2", name: i18next.t("笔"), ico: "../../../static/temp/call/2.png" },
            { id: "3", name: i18next.t("咖啡"), ico: "../../../static/temp/call/3.png" },
            { id: "4", name: i18next.t("通讯录"), ico: "../../../static/temp/call/4.png" },
            { id: "5", name: i18next.t("话筒"), ico: "../../../static/temp/call/5.png" },
            { id: "6", name: i18next.t("纸"), ico: "../../../static/temp/call/6.png" },
            { id: "7", name: i18next.t("茶"), ico: "../../../static/temp/call/7.png" },
            { id: "8", name: i18next.t("矿泉水"), ico: "../../../static/temp/call/8.png" }
        ]
    },

    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append("<div id='chatDiv'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function () {
        var that = this
        that.state.user = state.user;
        that.state.bUser = state.bUser;
        that.state.txt = state.txt;

        this.init(this.pSelf);
        this.showFun();
    },

    /** 显示加载 */
    showFun: function () {
        state.status = true;
        $(this.self).addClass("active");
        this.domFun();
    },

    /** 隐藏 */
    hideFun: function (_destroy) {
        state.status = false;

        if (this.moveObj) {
            this.moveObj.destroy();
            this.moveObj = null;
        }
        if (this.vm) {
            this.vm.unmount();
        }

        if ($(this.self)) {
            $(this.self).removeClass("vueMounted");
            $(this.self).removeClass("active");
            dm.stickFun($(this.self), "no");
            $(this.self).remove();
        }
    },

    /** 数据可视化 */
    domFun: function () {
        var that = this
        /** 是否已初始化过，load页面时是否需要重复初始化 */
        if (!$(that.self).hasClass("vueMounted")) {
            that.vm = Vue.createApp({
                data() {
                    return {
                        /** 女性值 */
                        userSexWoman: dm.sysEnum.userSex.woman,
                        /** 自己对象 */
                        user: {},
                        /** 对方对象 */
                        bUser: {},
                        /** 聊天内容 */
                        txt: [],
                        /** 短语,与会务交流专用 */
                        short: []
                    }
                },
                template: `
                    <div class="chatDivTop">
                        <span class="chatDivTopTxt">{{backTxt("与")}} {{bUser.nickname}} {{backTxt("沟通中")}}</span>
                        <label></label>
                    </div>
                    <div class="chatDivMain">
                        <template v-if="txt.length>0">
                            <div v-for="(item,index) in txt">
                                <p :class="['timePos' + index]">{{getTimeFun(item)}}</p>
                                <!-- 区别身份 -->
                                <li v-if="item.userId != user.id" class="boxL" :data-id="item.userId">
                                    <!-- 会务 -->
                                    <label v-if="bUser.id == 0" class="userImg userAvatar woman"></label>
                                    <!-- 其他用户 -->
                                    <label v-if="bUser.id != 0 && bUser.avatarPath" class="userImg userAvatar" :style="{backgroundImage:getUserImg(bUser.avatarPath)}"></label>
                                    <label v-if="bUser.id != 0 && !bUser.avatarPath" :class="['userImg userAvatar',{woman:bUser.userSex == userSexWoman}]"></label>
                                    <div>
                                        <span v-html='item.t'></span>
                                    </div>
                                </li>
                                <li v-else class="boxR" :data-id="item.userId">
                                    <div>
                                        <span v-html='item.t'></span>
                                    </div>
                                    <label v-if="user.avatarPath" class="userImg userAvatar" :style="{backgroundImage:getUserImg(user.avatarPath)}"></label>
                                    <label v-else :class="['userImg userAvatar',{woman:user.userSex == userSexWoman}]"></label>
                                </li>
                            </div>
                        </template>
                        <template v-else>
                            <p>{{backTxt("无记录")}}</p>
                        </template>
                    </div>
                    <!-- 快捷短语 -->
                    <div class="callIconBox" v-if="bUser.id == 0 && isHideBtn">
                        <div class="callIconBoxList">
                            <div v-for="item in short" class="callBtn" :key="item.id" :data-txt="item.name">
                                <i :style="{backgroundImage:'url('+getIconUrl(item.ico)+')'}"></i>
                                <span>{{backTxt(item.name)}}</span>
                            </div>
                        </div>
                    </div>
                    <div class="chatDivBottom">
                        <div class="chatDivBottomTxt">
                            <textarea id="chatTxt" :placeholder="backTxt('你要说点什么吗')"></textarea>
                        </div>
                        <div class="chatDivBottomBtn">
                            <div class="sendBtn">
                                <i></i>
                                <span>{{backTxt("发送")}}</span>
                            </div>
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
                    /** 获取时间格式 */
                    getTimeFun: (item) => {
                        return _dmTool.timeStatus.formatDate(item.time, 6);
                    },
                    // 用户头像异常处理
                    getUserImg: function (url) {
                        return "url(" + dm.userImg(url) + ")";
                    },
                    // 获取呼叫服务图标
                    getIconUrl: (itemIcon) => {
                        return dmRootPath.rootPath + itemIcon;
                    },
                    // 格式化时间戳
                    getDateTime: (itemTime) => {
                        return _dmTool.timeStatus.formatDate(itemTime, 13);
                    }
                },
                computed: {
                    isHideBtn() {
                        return !dm.getIsProgressMeeting();
                    },
                },
                /** 数据变化 */
                updated() {
                    /** 过滤不必要的时间显示 */
                    var chatLastTime = 0;
                    for (var i = 0; i < that.vueObj.txt.length; i++) {
                        var chatObj = that.vueObj.txt[i];
                        if ((i > 1 && (chatObj.time - that.vueObj.txt[i - 1].time) > 600000) || (chatObj.time - chatLastTime) > 600000) {
                            /** 显示 */
                            $(that.self).find(".chatDivMain p.timePos" + i).show();
                        } else {
                            /** 不显示 */
                            $(that.self).find(".chatDivMain p.timePos" + i).hide();
                        }
                        chatLastTime = chatObj.time;
                    }

                    /** 滚动至底部 */
                    var boxObj = $(that.self).find(".chatDivMain");
                    if ($(boxObj).scrollTop() != (parseInt($(boxObj)[0].scrollHeight) - $(boxObj).height())) {
                        $(boxObj).animate({
                            scrollTop: $(boxObj)[0].scrollHeight
                        }, 1000);
                    }
                    that.eventFun();
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }

        that.vueObj.user = that.state.user;
        that.vueObj.bUser = that.state.bUser;
        that.vueObj.txt = that.state.txt;

        that.vueObj.short = [];
        that.vueObj.short = _dmApi.config.shoutList || that.state.short;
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

        /** 窗口移动 */
        that.moveFun();

        /** 点击头像 */
        clickFun(".userImg", function (_this) {
            var userId = $(_this).parent().attr("data-id");
            that.trigger("userClick", {
                userId: userId
            });
        });

        // 限制键盘，禁原生
        _dmTool.keyBoard.show($(that.self).find("#chatTxt"));

        /** 向会务提交数据 */
        var sendWaitFun = function (txtT) {
            // 接口提交
            logic.sendShoutFunCcco(txtT, function () {
                /** 清除数据并且取消焦点 */
                $(that.self).find("#chatTxt").val("").focus();

                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.other,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "呼叫服务",
                    "logMemo": _dmApi.user.nickname + txtT,
                    "sourceModule": "MENU-HJFW",
                })

                /** 重新获取后台数据渲染 */
                logic.userWaiterHistoryCcco(function (res) {

                    /** 打开时，刷新人员交流列表 */
                    dm.getModule("JLTS").then((moduleObj) => {
                        if (!moduleObj) return;
                        if (moduleObj.status) {
                            state.waiter = res;
                            dm.showModule("JLTS");
                        }
                    })

                    state.txt = res;
                    // 触发消息发送
                    that.trigger("send", { txt: txtT });

                    $(that.self).find("#chatTxt").val("").focus();
                    logic.show("", { userId: state.bUser.id });
                })
            })
        }

        /** 发送 */
        clickFun(".sendBtn", function () {
            if (!dm.isOnline) {
                _dmTool.tip.show('处于离线模式，不可用！');
                return
            }
            // 判断是否是进行中的会议
            if (dm.getIsProgressMeeting(true)) {
                return
            }
            var chatTxt = $(that.self).find("#chatTxt").val().trim();
            if (chatTxt) {
                /** 判断是否为会务 */
                if (state.bUser && state.bUser.id == 0) {
                    sendWaitFun(chatTxt);
                }
                else {
                    $(that.self).find("#chatTxt").val("").focus();
                    // 触发消息发送
                    that.trigger("send", {
                        txt: chatTxt
                    });
                }

            } else {
                _dmTool.tip.show("您想说什么？");
            }
        });
        /** 图标按钮 */
        clickFun(".callBtn", function (__this) {
            if (!dm.isOnline) {
                _dmTool.tip.show('处于离线模式，不可用！');
                return
            }
            var txtT = $(__this).attr("data-txt");
            sendWaitFun(i18next.t("发送一条需求消息") + "【" + i18next.t(txtT) + "】");
        })

        /** 关闭 */
        clickFun(".chatDivTop label", function () {
            _dmTool.keyBoard.hide();
            that.hideFun();
        });
    },
    /** 窗口移动 */
    moveFun: function () {
        dm.stickFun($(this.self));
        if (!this.moveObj) {
            this.moveObj = new _dmTool.DragBind($(".chatDivTop"), $(this.self));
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
        var _data = _data || {};
        // 当前聊天用户id
        state.nowChatUserId = _data.userId || 0;

        /** 对方对象 */
        var bUser = {};

        // 渲染页面
        var showChatFun = function (_txt) {
            state.user = _dmApi.user;
            state.bUser = bUser;
            state.txt = _txt || "";

            /** 数据初始化 */
            view.dataFun();

            /** 删除当前用户的未读数据 */
            logic.saveNoReadChat({ userId: state.nowChatUserId }, true);
            /** 判断是否全部已读 取消底部闪烁 */
            if (state.noReadUserNum == 0) {
                _dmTool.taskbar.iconStatusFun("JLTS", false)
            }
        }

        var pos = -1;
        var meetingUserArr = _dmStore.user.userList;
        /** 当前选中的 */
        if (meetingUserArr.length) {
            for (var i = 0; i < meetingUserArr.length; i++) {
                if (meetingUserArr[i].id == state.nowChatUserId) {
                    pos = i;
                }
            };
        }

        if (pos >= 0) {
            bUser = meetingUserArr[pos];
            showChatFun();

            /** 获取与人员交流的数据内容 */
            var _chatKey = "chat_" + state.user.id + "_" + state.bUser.id;
            logic.chatContentCallBack(_chatKey, function (res) {
                var chatCon = [];
                for (var i = 0; i < res.length; i++) {
                    chatCon.push({
                        "t": res[i].t,
                        "userId": res[i].userId,
                        "time": res[i].time
                    })
                }
                showChatFun(chatCon);
            })
        } else {
            bUser = {
                nickname: i18next.t("会务"),
                id: 0,
                avatarPath: "",
                userSex: 0
            }

            /** 打开页面后，重置任务栏显示图标样式 */
            _dmTool.taskbar.iconStatusFun("HJFW", false);

            // 获取与会务记录
            logic.userWaiterHistoryCcco(function (_res, _noReadNotice) {
                showChatFun(_res);

                // 清除通知读数据
                if (_noReadNotice.length > 0) {
                    var noReadNoticeIds = [];
                    for (var i = 0; i < _noReadNotice.length; i++) {
                        noReadNoticeIds.push(_noReadNotice[i].id);
                    }
                    _dmApi.user.readChat(noReadNoticeIds).then((res) => {
                        if (res.code == 0) {
                            /** 未读的消息 */
                            state.noReadWaiterNum = 0;
                        }
                    });
                }
            })
        }

        /** 点击头像 */
        view.on("userClick", function (args) {
            var pos = -1;
            if (meetingUserArr.length) {
                for (var i = 0; i < meetingUserArr.length; i++) {
                    if (meetingUserArr[i].id == args.userId) {
                        pos = i;
                    }
                };
            }
            if (pos >= 0) {
                dm.showModule("YHXX", meetingUserArr[pos]);
            } else {
                dm.showModule("YHXX", {
                    nickname: i18next.t("会务"),
                    id: 0,
                    avatarPath: "",
                    userSex: 0,
                    participateRole: {
                        name: i18next.t("会务")
                    }
                });
            }
        })

        /** 发送 */
        view.on("send", function (args) {
            /** 向会务发送 */
            if (state.bUser.id == 0) {
                socket.send.sendWaiterFun(args.txt);
            }
            else {

                var data = { "t": args.txt, "time": new Date(_dmTool.timeStatus.time).getTime(), "userId": state.user.id };

                /** 储存到缓存中 */
                var _chatKey = "chat_" + state.user.id + "_" + state.bUser.id;

                var _historyChat = JSON.parse(sessionStorage.getItem(_chatKey)) || [];

                if (_historyChat.length > 0) {
                    _historyChat.push(data);
                }
                else {
                    _historyChat = [data];
                }
                sessionStorage.setItem(_chatKey, JSON.stringify(_historyChat));

                /** 更新列表 */
                dm.getModule("JLTS").then((moduleObj) => {
                    if (!moduleObj) return;
                    if (moduleObj.status) {
                        dm.showModule("JLTS");
                    }
                })
                /** 发送完成后更新 */
                logic.show("", { userId: state.bUser.id });
                /** 发送命令 */
                socket.send.sendFun(data);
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

    /** 获取历史聊天记录 */
    chatContentCallBack: function (_chatKey, callback) {

        var historyString = sessionStorage.getItem(_chatKey);
        var historyStrings = []

        if (historyString != null && historyString != '') {
            if (callback) {
                callback(JSON.parse(historyString))
            }
        } else {
            if (callback) {
                callback(historyStrings)
            }
        }
    },
    /** 是否有人发起了聊天 */
    chatStatus: function () {
        logic.getNoReadChat().then((noReadChat) => {
            if (noReadChat.length > 0) {
                for (var i = 0; i < _dmStore.user.userList.length; i++) {
                    if (noReadChat[noReadChat.length - 1].userId == _dmStore.user.userList[i].id) {
                        // 是否有下方按钮
                        if (_dmTool.taskbar.isBar) {
                            _dmTool.taskbar.iconStatusFun("JLTS", true);
                        }
                        /** 显示提示框 */
                        dm.news({
                            /** HJFW,JLTS */
                            type: "JLTS",
                            title: _dmStore.user.userList[i].nickname + i18next.t("发起了聊天"),
                            txt: i18next.t("您有新消息，请确认"),
                            time: _dmTool.timeStatus.formatDate(_dmTool.timeStatus.time, 7) + " " + _dmTool.timeStatus.formatDate(_dmTool.timeStatus.time, 3)
                        })
                    }
                }
            }
        });
    },
    /** 查询当前人员与会务人员的对话通知接口 */
    userWaiterHistoryCcco(callback) {
        var that = this;

        var params = {
            meetingId: _dmStore.meeting.nowmeeting.id,
            status: null
        }
        // 查询当前人员与会务人员的对话通知内容
        _dmApi.user.getWaitChat(params).then((res) => {

            var chatCon = res.data || [];
            var noReadNotice = res.userNoReadNoticeList || [];

            /** 未读的消息 */
            state.noReadWaiterNum = res.noReadNum;

            if (callback) {
                callback(chatCon, noReadNotice)
            }
        })

    },
    /** 当前人员对会务发送的信息 */
    sendShoutFunCcco(chatTxt, callback) {
        var params = {
            meetingId: _dmStore.meeting.nowmeeting.id,
            // 枚举值【呼叫类型】 必需
            type: dm.sysEnum.shoutType.WZ,
            // 需要发送的呼叫定义id
            // defineId: id,
            // 自定义文字呼叫内容
            content: chatTxt,
            // 手写图片base64
            // handwrite: "",
        }
        /** 当前人员对会务发送的信息 */
        _dmApi.user.setShout(params).then((res) => {
            if (res.code == 0) {
                if (callback) {
                    callback()
                }
            }
        })
    },

    /**
     * 更新未读的消息存储
     */
    saveNoReadChat: function (o, t) {
        var noReadChatArray = sessionStorage.getItem("noReadChat") || "[]";
        noReadChatArray = JSON.parse(noReadChatArray);

        var kStatus = false;
        for (var i = 0; i < noReadChatArray.length; i++) {
            if (noReadChatArray[i].userId == o.userId) {
                if (!t) {
                    kStatus = true;
                    noReadChatArray[i].num++;
                    noReadChatArray[i].txt = o.t;
                    noReadChatArray[i].time = o.time;
                }
                else {
                    noReadChatArray.splice(i, 1);
                }
            }
        }

        var noReadChatSet = new Set(noReadChatArray);
        if (!kStatus) {
            if (!t) {
                noReadChatSet.add({
                    userId: o.userId,
                    num: 1,
                    txt: o.t,
                    time: o.time,
                });
            }
        }
        /** 未读的用户消息总人数 */
        state.noReadUserNum = noReadChatArray.length;

        sessionStorage.setItem("noReadChat", JSON.stringify(Array.from(noReadChatSet)));
    },
    /**
     * 取未读的统计内容
     * @returns 
     */
    getNoReadChat: function () {

        var noReadChatArray = sessionStorage.getItem("noReadChat") || "[]";
        noReadChatArray = JSON.parse(noReadChatArray);

        return Promise.resolve(noReadChatArray);
    }

};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 会务发送信息 */
        _dmWebsocket.on("noticeSend", function (_wsData) {
            /** 判断接收人为全体或是否包括自己，并进入了会议 */
            if ((!_wsData.data.userIds || _wsData.data.userIds.includes(_dmApi.user.id)) && _dmStore.login.judgeSeat) {
                if (dm.getIsProgressMeeting(null, _wsData.data.topicId)) {
                    return
                }

                /** 列表打开时 */
                dm.getModule("JLTS").then((moduleObj) => {
                    if (!moduleObj) return;
                    if (moduleObj.status) {
                        logic.userWaiterHistoryCcco(function (res) {
                            state.waiter = res;
                            dm.showModule("JLTS");
                        })
                    }
                })

                /** 与会务聊天中 */
                if (state.status && state.bUser.id == 0) {
                    logic.userWaiterHistoryCcco(function (res) {
                        state.txt = res
                        dm.showModule("LTK");
                    })
                }
                else {
                    // 是否有下方按钮
                    if (_dmTool.taskbar.isBar) {
                        /** 修改任务栏图标效果 */
                        _dmTool.taskbar.iconStatusFun("HJFW", true);
                    }
                    /** 显示提示框 */
                    dm.news({
                        /** HJFW,JLTS */
                        type: "HJFW",
                        title: i18next.t("会务"),
                        txt: i18next.t("您有新消息，请确认"),
                        time: _dmTool.timeStatus.formatDate(_dmTool.timeStatus.time, 7) + " " + _dmTool.timeStatus.formatDate(_dmTool.timeStatus.time, 3)
                    })
                }
            }
        });

        // 删除通知
        _dmWebsocket.on("noticeDel", function (_wsData) {
            /** 判断接收人为全体或是否包括自己，并进入了会议 */
            if (_dmStore.login.judgeSeat) {
                /** 列表打开时 */
                dm.getModule("JLTS").then((moduleObj) => {
                    if (!moduleObj) return;
                    if (moduleObj.status) {
                        logic.userWaiterHistoryCcco(function (res) {
                            state.waiter = res;
                            dm.showModule("JLTS");
                        })
                    }
                })

                /** 与会务聊天中 */
                if (state.status && state.bUser.id == 0) {
                    logic.userWaiterHistoryCcco(function (res) {
                        state.txt = res
                        dm.showModule("LTK");
                    })
                }
            }
        });

        /** 聊天交流发送信息 */
        _dmWebsocket.on("messageSend", function (_wsData) {
            /** 储存到缓存中 */
            var _chatKey = "chat_" + _dmApi.user.id + "_" + _wsData.data.userId;

            var _historyChat = JSON.parse(sessionStorage.getItem(_chatKey)) || [];

            if (_historyChat.length > 0) {
                _historyChat.push(_wsData.data);
            }
            else {
                _historyChat = [_wsData.data];
            }
            sessionStorage.setItem(_chatKey, JSON.stringify(_historyChat));

            /** e 是否不保存当前收到的未读记录 */
            var saveNowGetChat = function (e) {
                logic.saveNoReadChat({ userId: _wsData.data.userId, t: _wsData.data.t, time: _wsData.data.time }, e);
            }

            if (_dmStore.login.judgeSeat && state.status && state.nowChatUserId == _wsData.data.userId) {
                /** 正在聊天删除当前用户的未读数据 */
                saveNowGetChat(true);
            }
            else {
                saveNowGetChat();
            }

            /** 如果进入系统的话 */
            if (_dmStore.login.judgeSeat) {

                /** 判断聊天框是否显示 */
                if (state.status) {
                    /** 判断当前聊天的人员是否是呼叫的人员 */
                    if (state.nowChatUserId == _wsData.data.userId) {
                        /** 更新数据 */
                        logic.show("", { userId: state.nowChatUserId });
                    }
                }
                else {
                    /** 聊天列表开着并未聊天 */
                    dm.getModule("JLTS").then((moduleObj) => {
                        if (!moduleObj) return;
                        if (moduleObj.status) {
                            dm.showModule("JLTS");
                        }
                        else {
                            logic.chatStatus();
                        }
                    })
                }
            }

        });
    },
    send: {
        /** 发送消息 */
        sendFun: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("messageSend", encodeURI(JSON.stringify(data)), null, null, null, [state.nowChatUserId], null, "Allow");
        },
        /** 向会务发送消息 */
        sendWaiterFun: function (shoutContent) {
            var data = { "meetingId": _dmStore.meeting.nowmeeting.id, "userId": _dmApi.user.id, "shoutContent": shoutContent };
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("shoutReload", encodeURI(JSON.stringify(data)), _dmStore.meeting.nowmeeting.roomNo, _dmStore.meeting.nowmeeting.id, null, null, [dm.sysEnum.clientType.SYSTEM, dm.sysEnum.clientType.TEA_ROOM], "Allow");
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
        view.pSelf = objectArg.dom;
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;