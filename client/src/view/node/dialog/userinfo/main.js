/** 用户信息框 */
let _dmApi, _dmTool, _dmStore, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "用户信息框",
        /** 模块标识 */
        nickTitle: "YHXX",
        /** 展示方式 是否为浮动窗口 */
        isFloat: true,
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
    self: "#userInfo",
    /** 外层容器 */
    pSelf: null,
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 当前用户 */
        nowuser: {},
        /** 用户对象 */
        userObj: {},
    },
    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append("<div id='userInfo'></div>");
        }
    },
    /** 更新数据 */
    dataFun: function (obj) {

        this.state.nowuser = obj.nowuser;
        this.state.userObj = obj.userinfo;


        // 在离线模式下不是账号登录进行提示
        if (!dm.isOnline && this.state.userObj.id == this.state.nowuser.id && !(_dmApi.user.loginType && _dmApi.user.loginType != dm.sysEnum.loginType.seating)) {
            _dmTool.tip.show('处于离线模式，不可用！');
            return
        }

        this.init(this.pSelf);
        this.showFun();
    },
    /** 显示框 */
    showFun: function () {
        $(this.self).addClass("active");
        dm.stickFun($(this.self));
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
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
        var that = this;
        /** 是否已初始化过，load页面时是否需要重复初始化 */
        if (!$(that.self).hasClass("vueMounted")) {
            that.vm = Vue.createApp({
                data() {
                    return {
                        /** 女性值 */
                        userSexWoman: dm.sysEnum.userSex.woman,
                        // 来宾别名
                        guestName: i18next.t(_dmStore.meeting.nowmeeting.config?.GUEST_NAME) || i18next.t('来宾'),
                        /** 当前用户 */
                        nowuser: {
                            user: {
                                pkid: -1
                            }
                        },
                        /** 查看用户 */
                        userObj: {
                            pkid: 0,
                            avatarPath: "",
                            userSex: 0,
                            participateRole: {
                                name: ""
                            }
                        },
                        isLevelOpen:_dmApi.config.system['SYSTEM_LEVEL_SWITCH']
                    }
                },
                template: `
                    <div class="userInfoDiv">
                        <!-- 关闭 -->
                        <div class="userInfoDivClose"></div>
                        <!-- 信息部分 -->
                        <div class="userInfoDivMain">
                            <!-- 头像 -->
                            <div class="userInfoDivMainImg">
                                <span>
                                    <label class="userAvatar" v-if="userObj.avatarPath" :style="{backgroundImage:getUserImg(userObj.avatarPath)}">
                                        <div v-if='isLevelOpen'>{{userObj.optionName}}</div>
                                    </label>
                                    <label v-else :class="['userAvatar',{woman:userObj.id==0 || userObj.userSex == userSexWoman}]">
                                        <div v-if='isLevelOpen'>{{userObj.optionName}}</div>
                                    </label>
                                </span>
                            </div>
                            <!-- 详细信息 -->
                            <div class="userInfoDivMainMain">

                                <div class="userInfoDivMainName">{{userObj.nickname || guestName}}</div>

                                <div class="userInfoDivMainItem">
                                    <li class="itemHoster">
                                        <i></i>
                                        <span>{{backTxt(userObj.participateRole?(userObj.participateRole.name || "参会人员"):"参会人员")}}</span>
                                    </li>
                                    <li class="itemRank">
                                        <i></i>
                                        <span>{{userObj.userRank || "-"}}</span>
                                    </li>
                                    <li class="itemCompany">
                                        <i></i>
                                        <span>{{userObj.company || "-"}}</span>
                                    </li>
                                </div>

                                <i v-if="userObj.userSignTime" class="signTag"></i>
                            </div>

                        </div>
                        <!-- 按钮区域 -->
                        <div class="userInfoDivBtn">
                            <li v-if="userObj.id == nowuser.id" class="userExitBtn" data-type="exit">
                                <span>{{backTxt("退出")}}</span>
                            </li>
                            <li v-if="userObj.id == nowuser.id" class="userSignBtn" data-type="sign">
                                <span v-if="userObj.userSignTime">{{backTxt("重新签到")}}</span>
                                <span v-else>{{backTxt("签到")}}</span>
                            </li>
                            <li v-if="userObj.id == nowuser.id && nowuser.userCode!=''" class="userDetailBtn" data-type="detail">
                                <span>{{backTxt("个人中心")}}</span>
                            </li>
                            <li v-if="userObj.id != nowuser.id" class="userSendBtn" data-type="send">
                                <span>{{backTxt("发送消息")}}</span>
                            </li>
                        </div>
                    </div>
                    <div class="userInfoBg"></div>`,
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
                    // 用户头像异常处理
                    getUserImg: function (url) {
                        return "url(" + dm.userImg(url) + ")";
                    }
                },
                computed: {
                },
                /** 数据变化 */
                updated() {
                    that.eventFun();
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }
        that.vueObj.nowuser = that.state.nowuser;
        that.vueObj.userObj = that.state.userObj;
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
        /** 点击关闭 */
        clickFun(".userInfoDivClose,.userInfoBg", function () {
            that.hideFun();
        });
        /** 点击按钮 */
        clickFun(".userInfoDivBtn li", function (_this) {
            that.hideFun();
            var tT = $(_this).attr("data-type");
            that.trigger("userClick", { type: tT })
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

        /** 数据初始化 */
        view.dataFun({
            userinfo: _data,
            nowuser: _dmApi.user
        });

        /** 点击用户 */
        view.on("userClick", function (args) {
            switch (args.type) {
                /** 注销 */
                case "exit":
                    _dmStore.login.userExitFun();
                    break;
                /** 签到 */
                case "sign":
                    dm.showModule("HYQD");

                    // 点击签到时隐藏所有文件
                    if (_dmStore.file && _dmStore.file.hideAllFile) {
                        _dmStore.file.hideAllFile()
                    }
                    break;
                /** 个人中心 */
                case "detail":
                    if (_dmApi.user.loginType == _dmApi.config.enums.loginType.seating) {
                        _dmTool.userCheckBox.show(function () {
                            // 验证成功后                         
                            dm.showModule("YHZX");
                            // 跳转个人中心页面时隐藏所有文件
                            if (_dmStore.file && _dmStore.file.hideAllFile) {
                                _dmStore.file.hideAllFile()
                            }
                        });
                    } else {
                        dm.showModule("YHZX");

                        // 跳转个人中心页面时隐藏所有文件
                        if (_dmStore.file && _dmStore.file.hideAllFile) {
                            _dmStore.file.hideAllFile()
                        }
                    }
                    break;
                /** 发送消息 */
                case "send":
                    dm.showModule("LTK", { userId: _data.id });
                    break;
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