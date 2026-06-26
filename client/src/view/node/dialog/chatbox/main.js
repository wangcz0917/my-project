/** 交流列表框 用户列表 */
let _dmApi, _dmTool, _dmStore, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "交流列表框",
        /** 模块标识 */
        nickTitle: "JLTS",
        /** 展示方式 是否为浮动窗口 */
        isFloat: true,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    },
    /** 是否开启 */
    status: false,
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#chatBox",
    /** 外层容器 */
    pSelf: null,
    /** Vue对象 */
    vueObj: null,
    /** 移动对象 */
    moveObj: null,
    /** 数据 */
    state: {
        /** 搜索内容 */
        inputVal: "",
        /** 自己对象 */
        user: {},
        /** 用户列表 */
        userList: [],
        /** 与会务交流 */
        waiter: {},
        /** 有交流的用户列表 */
        list: [{
            /** 最后记录时间"2020/08/15 15:44" */
            time: "",
            /** 用户id */
            userId: "1",
            /** 未读数量 */
            num: "2",
            /** 最后一条记录 */
            t: "会后等我一下!我有事找你,楼道口见面"
        }]
    },

    /** 初始化 */
    init: function (_dom) {

        if (!$(this.self).length) {
            $(_dom).append("<div id='chatBox'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {

        this.init(this.pSelf);

        var that = this
        that.state.user = obj.user;
        that.state.userList = obj.userList

        dm.getModule("LTK").then((moduleObj) => {
            if (!moduleObj) return;
            /** 会务消息状态 */
            moduleObj.userWaiterHistoryCcco(function (res) {
                that.state.waiter = res;
                obj.userList.forEach(function (item) {
                    var _chatKey = "chat_" + _dmApi.user.id + "_" + item.id;
                    moduleObj.chatContentCallBack(_chatKey, function (chatHistory) {
                        if (chatHistory.length > 0) {
                            item.chatTime = chatHistory[chatHistory.length - 1].time;
                            item.chatT = chatHistory[chatHistory.length - 1].t;
                        }
                    })
                })
                /** 人之间的聊天状态 */
                moduleObj.getNoReadChat().then((noReadChat) => {
                    obj.userList.forEach(function (item) {
                        item.noReadNum = 0;
                        for (var i = 0; i < noReadChat.length; i++) {
                            if (noReadChat[i].userId == item.id) {
                                item.noReadNum = noReadChat[i].num;
                            }
                        }
                    })
                    setTimeout(function () {
                        that.showFun();
                    }, 500)
                })
            })
        })
    },

    /** 显示加载 */
    showFun: function () {
        state.status = true;
        var that = this;
        $(that.self).addClass("active");
        that.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        state.status = false;
        if (this.vm) {
            this.vm.unmount();
        }

        if (this.moveObj) {
            this.moveObj.destroy();
            this.moveObj = null;
        }
        var that = this;
        if ($(this.self)) {
            $(this.self).removeClass("vueMounted");
            $(that.self).removeClass("active");
            dm.stickFun($(that.self), "no");
            $(that.self).remove();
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
                        /** 女性值 */
                        userSexWoman: dm.sysEnum.userSex.woman,
                        /** 自己对象 */
                        user: {},
                        /** 用户列表 */
                        userList: [],
                        /** 搜索内容 */
                        inputVal: "",
                        /** 与会务的交流 */
                        waiter: {},
                        /** 接收的会务消息未读数量 */
                        waiterNoReadNum: 0,
                        isLevelOpen:_dmApi.config.system['SYSTEM_LEVEL_SWITCH']
                    }
                },
                template: `
                    <div class="chatBoxTop">
                        <div>
                            {{backTxt("交流提示")}}
                        </div>
                        <label></label>
                    </div>
                    <div class="chatBoxMain">
                        <div>
                            <input id="chatBoxInput" :placeholder="backTxt('请输入关键字')" maxlength="10">
                        </div>
                        <li data-id="0">
                            <label class="userAvatar woman">
                                <i :class="{show:waiterNoReadNum > 0} ">{{waiterNoReadNum}} </i> 
                            </label>
                            <div class="liR">
                                <div :class="getWaiterTxt()?'':'notWaiterTxt'">
                                    <span>{{backTxt("会务")}}</span>
                                    <span>{{getWaiterTime()}}</span>
                                </div>
                                <span v-if="getWaiterTxt()" v-html="getWaiterTxt()"></span>
                            </div>
                        </li>
                        <template v-for="(item,index) in userList">
                            <li v-if="item.id!=user.id && (item.nickname.indexOf(inputVal) >= 0 || !inputVal)"
                                :data-id="item.id" :data-nickname="item.nickname">
                                <label class="userAvatar" v-if="item.avatarPath" :style="{backgroundImage:getUserImg(item.avatarPath)}">
                                    <i :class="{show:item.noReadNum > 0} ">{{item.noReadNum}} </i>
                                    <div v-if='isLevelOpen'>{{item.optionName}}</div>
                                </label>
                                <label v-else :class="['userAvatar',{woman:item.userSex == userSexWoman}]">
                                    <i :class="{show:item.noReadNum > 0}">{{item.noReadNum}}</i>
                                    <div v-if='isLevelOpen'>{{item.optionName}}</div>
                                </label>
                                <div class="liR">
                                    <div :class="item.chatT?'':'notWaiterTxt'">
                                        <span>{{item.nickname}}</span>
                                        <span class="liRTime">{{getTime(item)}}</span>
                                    </div>
                                    <span v-if="item.chatT" class="liRTitle">{{item.chatT}}</span>
                                </div>
                            </li>
                        </template>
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
                    /** 取与会务的时间 */
                    getWaiterTime: () => {
                        if (that.vueObj && that.vueObj.waiter.length > 0 && that.vueObj.waiter[that.vueObj.waiter.length - 1].time) {
                            return that.vueObj.waiter.length > 0 ? _dmTool.timeStatus.formatDate(that.vueObj.waiter[that.vueObj.waiter.length - 1].time, 3) : "";
                        }
                        else {
                            return "";
                        }
                    },
                    /** 取与会务的内容 */
                    getWaiterTxt: () => {
                        if (that.vueObj) {
                            return that.vueObj.waiter.length > 0 ? that.vueObj.waiter[that.vueObj.waiter.length - 1].t : "";
                        }
                        else {
                            return "";
                        }
                    },
                    /** 取用户的时间 */
                    getTime: (item) => {
                        return item.chatTime ? _dmTool.timeStatus.formatDate(item.chatTime, 3) : "";
                    },
                    // 用户头像异常处理
                    getUserImg: function (url) {
                        return "url(" + dm.userImg(url) + ")";
                    }
                },
                computed: {
                },
                /** 数据变化 */
                updated() {
                    dm.getModule("LTK").then((moduleObj) => {
                        if (!moduleObj) return;
                        that.vueObj.waiterNoReadNum = moduleObj.noReadWaiterNum;
                        that.eventFun();
                    })
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }

        that.vueObj.userList = [];
        that.vueObj.userList = that.state.userList;
        // 未读信息人员放到上方
        that.vueObj.userList.sort((a, b) => {
            return b.noReadNum - a.noReadNum
        })
        that.vueObj.user = that.state.user;
        that.vueObj.waiter = that.state.waiter;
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
        /** 关闭 */
        clickFun(".chatBoxTop label", function () {
            _dmTool.keyBoard.hide();
            that.hideFun();
            that.trigger("close");
        });

        /** 搜索 */
        var searchInputFun = function () {
            var inputVal = $(that.self).find("#chatBoxInput").val()
            that.vueObj.inputVal = inputVal;
        };

        $(that.self).find("#chatBoxInput")
            .bind("input propertychange", function () {
                searchInputFun();
            })
            .blur(function () {
                searchInputFun();
            });

        // 限制键盘，禁原生
        _dmTool.keyBoard.show($(that.self).find("#chatBoxInput"));

        /** 点击对方 */
        clickFun(".chatBoxMain li", function (_this) {
            var userId = $(_this).attr("data-id");
            var nickname = $(_this).attr("data-nickname");

            if (userId == 0) { }
            else {
                $(_this).find("i").removeClass("show")
                $(_this).find("i").html(0)
            }

            if (userId) {
                that.trigger("userClick", {
                    userId: userId,
                    nickname: nickname
                })
            } else {
                _dmTool.tipInfo.show("warning", i18next.t("用户ID不存在"));
            }
        });
    },
    /** 移动 */
    moveFun: function () {
        var that = this;
        /** pc支持移动 */
        if (!this.moveObj) {
            dm.stickFun($(this.self));
            this.moveObj = new _dmTool.DragBind($(".chatBoxTop"), $(this.self));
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
        // _dmTool.tip.show("测试中...");
        // return
        /** 数据初始化 */
        view.dataFun({
            /** 自己 */
            user: _dmApi.user,
            /** 用户列表 */
            userList: _dmStore.user.userList,
            /** 与会务交流 */
            waiter: {
                // /** 最后记录时间 */
                // time: "2020/08/15 15:44",
                // /** 用户id */
                // userId: "1",
                // /** 未读数量 */
                // num: "2",
                // /** 最后一条记录 */
                // t: "请稍等"
            },
            /** 聊天记录 */
            list: [
                // {
                //     /** 最后记录时间 */
                //     time: "2020/08/15 15:44",
                //     /** 用户id */
                //     userId: "1",
                //     /** 未读数量 */
                //     num: "2",
                //     /** 最后一条记录 */
                //     t: "会后等我一下!我有事找你,楼道口见面"
                // }, {
                //     time: "2020/08/15 14:07",
                //     userId: "2",
                //     num: "0",
                //     t: "你觉得怎么样"
                // }, {
                //     time: "2020/08/15 12:01",
                //     userId: "4",
                //     num: "0",
                //     t: "我在门口等你"
                // }, {
                //     time: "2020/08/15 11:00",
                //     userId: "5",
                //     num: "3",
                //     t: "你好"
                // }
            ]
        });

        /** 点击用户 */
        view.on("userClick", function (args) {
            dm.showModule("LTK", { userId: args.userId });
        })

        /** 关闭 */
        view.on("close", function (args) {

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