/** 账号密码登录页面 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

// 引入md5加密
import hex_md5 from "../../../../assets/js/lib/md5.js";

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "账号密码登录页面",
        /** 模块标识 */
        nickTitle: "ZHDL",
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
    /** 容器标识 */
    self: "#login",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 系统名称 */
        title: "-",
        /** 其他登录方式 */
        authType: []
    },

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html(`
                <div id='login'>               
                    <div class="topBtn">
                        <div class="topBarBack topMeet">
                            <i></i>
                            <span>`+ i18next.t("快速登录") + `</span>
                        </div>
                    </div>

                    <div class="loginMain">

                        <div class="loginMainDiv">

                            <div class="loginMainDivBox">

                                <div class="loginLeft">
                                    <div class="loginLeftTitle">
                                        <span class="sysTitle"></span>
                                        <span class="sysVersion"></span>
                                    </div>
                                    <div class="loginLeftTxt">`+ i18next.t("您好，欢迎使用") + `</div>
                                    <div class="loginLeftImg"></div>
                                </div>

                                <div class="loginForm">
                                    <form>
                                        <label>`+ i18next.t("账号登录") + `</label>
                                        <div class="loginFormName">
                                            <label>`+ i18next.t("账号") + `</label>
                                            <span>
                                                <input type="text" data-type="username" placeholder="`+ i18next.t("请输入账号") + `" />
                                            </span>
                                        </div>
                                        <div class="loginFormWord">
                                            <label>`+ i18next.t("密码") + `</label>
                                            <span>
                                                <input type="password" data-type="userword" placeholder="`+ i18next.t("请输入密码") + `" autocomplete="off" />
                                            </span>
                                        </div>
                                        <div class="loginFormBtn">
                                            <span>`+ i18next.t("确认登录") + `</span>
                                        </div>
                                    </form>
                                </div>

                            </div>

                            <div class="loginOther">`+ i18next.t("选择其他方式验证身份") + `</div>

                        </div>

                    </div>
                    <i class="bottomLogo"></i>
                </div>`);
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
        this.state.title = obj.title;
        this.state.authType = obj.authType;
        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        $(this.self).parent().addClass("active");

        var tT = $(this.self).find(".loginMain");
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

    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;
        // 系统名
        $(that.self).find(".sysTitle").html(i18next.t(that.state.title));
        $(that.self).find(".sysVersion").html("V" + dm.version);
        // 更多方式
        if (that.state.authType.length > 0) {
            $(that.self).find(".loginOther").show();
        }
        else {
            $(that.self).find(".loginOther").hide();
        }
        // 事件绑定
        that.eventFun();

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
        /** 监听输入回车事件 */
        $(that.self).keydown(function (event) {
            if (event.keyCode == 13) {
                $(that.self).find(".loginFormBtn").click();
            }
        });
        /** 确认登录 */
        clickFun(".loginFormBtn", function () {
            var nameT = $(that.self).find("input[data-type='username']").val();
            var wordT = $(that.self).find("input[data-type='userword']").val();
            if (nameT == "") {
                _dmTool.tip.show("账号不能为空！");
            } else if (wordT == "") {
                _dmTool.tip.show("密码不能为空！");
            } else {
                /** 关闭软键盘 */
                _dmClient.set.closeOsk();
                that.trigger("loginCheck", {
                    userCode: nameT,
                    password: wordT
                });
            }
        });

        /** 快速登录，未确认身份的情况下，可跳过直接查看正常进行中的会议 */
        clickFun(".topMeet", function () {
            _dmTool.keyBoard.hide();
            that.trigger("remeet", {});
        });
        /** 选择其他方式登录 */
        clickFun(".loginOther", function () {
            _dmTool.keyBoard.hide();
            that.trigger("loginType", {});
        });

        // 激活按钮 
        var activeBtn = function () {
            // 监听输入框，改变按钮激活状态
            var nameT = $(that.self).find("input[data-type='username']").val();
            var wordT = $(that.self).find("input[data-type='userword']").val();
            if (nameT != "" && wordT != "") {
                $(that.self).find(".loginFormBtn").addClass("active");
            }
            else {
                $(that.self).find(".loginFormBtn").removeClass("active");
            }
        }
        $(that.self).find("input").each(function () {
            /** 清除原先的获取焦点事件 */
            $(this)
                .focus(function (event) {
                    activeBtn();
                })
                .bind("input change", function () {
                    activeBtn();
                })
        });

        // 限制键盘，禁原生
        _dmTool.keyBoard.show($(that.self).find("input"));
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

        // 清空wifi白名单和电子围栏
        if (window.dmPadControl) {
            window.dmPadControl.hmRoomSettingUtil.loadRoomSetting(true)
        }

        /** 重置当前会议 */
        _dmStore.meeting.clearNowMeeting();
        _dmStore.meeting.clearMeetingList();

        console.log("登录页面 websocket连接")
        _dmWebsocket.webkitLoad(null);

        view.init(_dom);

        if (_dmStore.meeting.nowmeeting.authentication == undefined) {
            _dmStore.meeting.nowmeeting.authentication = ""
        }
        /** 其他验证方式 */
        var authentication = _dmStore.meeting.nowmeeting.authentication == "" ? [] : JSON.parse(_dmStore.meeting.nowmeeting.authentication);
        var _obj = _dmStore.login.judgeVerify(authentication);

        if (_dmApi.user.loginType != _dmApi.config.enums.loginType.seating) {
            _dmApi.user.loginType = "seating";
        }

        /** 数据初始化 */
        view.dataFun({
            title: dm.title,
            authType: _obj
        })

        /** 验证用户密码 */
        view.on("loginCheck", function (args) {
            // 密码通过md5加密
            let passMd5 = hex_md5(args.password);
            // 提交验证人员账号密码
            _dmApi.user.login(args.userCode, passMd5).then((res) => {
                if (res.code == 0) {
                    /** 账号密码登录 */
                    _dmApi.user.loginType = _dmApi.config.enums.loginType.account;

                    // 绑定
                    _dmApi.node.bindUser(_dmApi.user);

                    // 账号密码进行记录日志
                    _dmApi.user.setUploadLog({
                        "logEvent": _dmApi.config.enums.logEventType?.login,
                        "logLevel": _dmApi.config.enums.logLevelType?.info,
                        "logTitle": "登录",
                        "logMemo": _dmApi.user.nickname + "人员账号密码登录",
                        "sourceModule": "MENU-CHRY",
                    })

                    /** 获取当前用户的所有会议 */
                    _dmStore.meeting.meetingAllFunCcco(function () {

                        /** 当前没有可以参加的会议 */
                        if (_dmApi.meetings.length == 0) {
                            _dmTool.tip.show("您没有参加过任何会议！");
                        }
                        _dmStore.login.getMeetDataCon(_dmApi.meetings);
                    }, { pageNo: 1, pageSize: 12 });
                }
                else if (res.code == 1) {
                    /** 验证失败 */
                    _dmTool.tip.show(res.msg);
                }
            })
        })
        /** 快速登录，前往选择进行中的会议 */
        view.on("remeet", function (args) {
            // 清空接口请求队列
            dm.destroyAjax();
            _dmStore.login.init();
        })

        /** 选择其他方式登录 */
        view.on("loginType", function (args) {
            // 其他认证方式 
            dm.showModule("SFRZ");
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
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;