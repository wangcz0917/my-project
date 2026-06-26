/** 当前无会议 */
let _dmApi, _dmTool, _dmStore, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "当前无会议",
        /** 模块标识 */
        nickTitle: "WHY",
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
    self: "#noMeetingDiv",
    /** 数据 */
    state: {
        /** 会议名 */
        title: "-",
        /** 开会时间 */
        time: "-",
        /** 主办方 */
        company: ""
    },

    /** 初始化 */
    init: function (_self) {

        if (!$(this.self).length) {
            _self.html(`
            <div id="noMeetingDiv">
                <div class="topBtn">
                    <div class="topBarBack topUser">
                        <i></i>
                        <span>`+ i18next.t("退出") + `</span>
                    </div>
                </div>
                <div id="noMeetingDivMain"></div>
            
                <div id="noMeetingDivBottom">
                    <span id="noMeetingDivBottomDate"></span>
                    <span id="noMeetingDivBottomCompany"></span>
                </div>
            </div>`);
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        this.state.title = obj.title;
        this.state.time = obj.time;
        this.state.company = obj.company;

        /** 根据配置的参数来显示隐藏 退出到账号登录按钮 */
        // if (dm.sysParam.secondaryValidation.value == "0") {
        $(this.self).find(".topBarBack.topUser").hide();
        // } else {
        //     $(this.self).find(".topBarBack.topUser").show();
        //     if (_dmApi.user.loginType != _dmApi.config.enums.loginType.seating) {
        //         $(this.self).find(".topBarBack.topUser span").html("注销");
        //     }
        //     else {
        //         $(this.self).find(".topBarBack.topUser span").html("用户登录");
        //     }
        // }

        this.showFun();
        this.eventFun();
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
    // 隐藏
    hideFun: function () {
        if ($(this.self)) {
            $(this.self).removeClass("active");
            $(this.self).remove();
        }
    },
    /** 数据可视化 */
    domFun: function () {
        $(this.self).find("#noMeetingDivMain").html(this.state.title);
        $(this.self).find("#noMeetingDivBottomDate").html(this.state.time);
        this.state.company = "";
        if (_dmApi.node.roomNos.length == 0) {
            this.state.company = i18next.t("请在后台启用终端！");
        }
        if (this.state.company) {
            $(this.self).find("#noMeetingDivBottomCompany").html(this.state.company);
        }
        else {
            $(this.self).find("#noMeetingDivBottomCompany").hide();
        }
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

        /** 点击切换账号登录 */
        // clickFun(".topUser", function () {
        //     that.trigger("into", {});
        // });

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
            title: i18next.t("当前无会议进行"),
            time: _dmTool.timeStatus.formatDate(_dmTool.timeStatus.time, 8) + " " + _dmTool.timeStatus.formatDate(_dmTool.timeStatus.time, 9),
            company: i18next.t("请在后台启用终端！")
        })
        // 停止下载文件
        _dmStore.downfile.stopDownloadFile();
        // 删除文件前先调用客户端关闭
        _dmClient.set.closeAll();
        // 如果无会议 删除所有已下载的文件
        _dmClient.set.deleteDirectory("/");

        /** 点击全局 */
        // view.on("into", function (args) {
        //     dm.showModule("ZHDL");
        // })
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
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;