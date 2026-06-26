/** 用户登录方式 */
let _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "用户登录方式",
        /** 模块标识 */
        nickTitle: "SFRZ",
        /** 展示方式 是否为浮动窗口 */
        isFloat: true,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    }
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#loginType",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {
        /** 弹窗对象 */
        type: [{
            s: "card",
            t: i18next.t("刷卡识别")
        }, {
            s: "face",
            t: i18next.t("人脸识别")
        }, {
            s: "hand",
            t: i18next.t("指纹识别")
        }]
    },

    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append(`
                <div id="loginType">
                    <div class="loginTypeMain">
                        <div class="loginTypeMaintag">
                            <i></i>
                            <span>`+ i18next.t("请选择认证方式") + `</span>
                            <label class="loginTypeMaintagClose"></label>
                        </div>
                        <div class="loginTypeMainBtn"></div>
                    </div>
                    <div class="loginTypeBg"></div>
                </div>`);
        }

    },

    /** 数据更新 */
    dataFun: function (obj) {
        // this.state.type = obj;

        this.init(this.pSelf);

        this.showFun();
    },

    /** 显示 */
    showFun: function () {
        var that = this;
        $(function () {
            $(that.self).addClass("active");
        })
        /** 置顶 */
        dm.stickFun($(this.self));
        this.domFun();
    },

    /** 隐藏 */
    hideFun: function (_destroy) {
        $(this.self).removeClass("active");
        dm.stickFun($(this.self), "no");
        $(this.self).remove();
    },

    /** 数据可视化 */
    domFun: function () {
        var that = this;
        var btn = that.state.type;
        if (btn.length) {
            var btnT = "";
            for (var i = 0; i < btn.length; i++) {
                btnT += '<li class="' + btn[i].s + '"><i></i><span>' + btn[i].t + '</span></li>'
            }
            $(this.self).find(".loginTypeMainBtn").html(btnT);
        }

        that.eventFun();
    },

    /** 事件绑定 */
    eventFun: function () {
        var that = this;
        /** 关闭 */
        $(this.self).find(".loginTypeMaintagClose").unbind().bind("click", $.debounce(dm.clickDelay, function (e) {
            that.hideFun();
        }));

        /** 按钮点击 */
        $(this.self).find(".loginTypeMainBtn li").each(function (index) {
            $(this).unbind().bind("click", $.debounce(dm.clickDelay, function (e) {
                that.trigger("userClick", {
                    type: that.state.type[index].s
                })
            }))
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

        if (_dmStore.meeting.nowmeeting.authentication == undefined) {
            _dmStore.meeting.nowmeeting.authentication = ""
        }
        /** 数据初始化 */
        var authentication = _dmStore.meeting.nowmeeting.authentication == "" ? [] : JSON.parse(_dmStore.meeting.nowmeeting.authentication);
        var _obj = _dmStore.login.judgeVerify(authentication);

        if (_obj.length == 0) {
            _dmTool.tipInfo.show("warning", i18next.t("当前会议不支持设备身份认证！"));
            return
        }

        view.dataFun({
            type: _obj
        });

        /** 点击功能 */
        view.on("userClick", function (args) {
            switch (args.type) {
                case "card":
                    _dmTool.tip.show("打开刷卡识别程序");
                    dm.showModule("YZFS", { type: "card" });
                    break;
                case "face":
                    _dmTool.tip.show("打开人脸识别程序");
                    dm.showModule("YZFS", { type: "face" });
                    break;
                case "hand":
                    _dmTool.tip.show("打开指纹识别程序");
                    dm.showModule("YZFS", { type: "hand" });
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
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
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