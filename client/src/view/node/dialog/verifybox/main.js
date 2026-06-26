/** 功能列表页面 验证弹出框 */
let _dmTool, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "验证弹出框",
        /** 模块标识 */
        nickTitle: "YZFS",
        /** 展示方式 是否为浮动窗口 */
        isFloat: true,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    },
    /** 当前识别方式 card是刷卡 face是人脸 hand是指纹 */
    verifyType: "card"
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#verifyBoxBg",
    /** 外层容器 */
    pSelf: null,

    /** 初始化 */
    init: function (_dom) {

        if (!$(this.self).length) {
            $(_dom).append(`
                <div id="verifyBoxBg">
                    <div class="verifyBoxBgCon">
                        <div class="verifyBoxBgConT">
                            <div class="verifyBoxBgConTL">
                                <span class="verifyBoxBgConTLI"></span>
                                <span class="verifyBoxBgConTLT"></span>
                            </div>
                            <div class="verifyBoxBgConTR"></div>
                        </div>
                        <div class="verifyBoxBgConB">
                            <div class="verifyBoxBgConBT"></div>
                            <div class="verifyBoxBgConBI"></div>
                            <div class="verifyBoxBgConBB">
                                <span class="verifyBoxBgConBBI"></span>
                                <span class="verifyBoxBgConBBT">`+ i18next.t("正在进行验证...") + `</span>
                            </div>
                        </div>
                    </div>
                </div>`);
        }
    },

    /** 数据更新 */
    dataFun: function (type) {
        dm.stickFun($(this.self));

        this.init(this.pSelf);

        $(this.self).addClass("active");
        if (type == "card") {
            $(this.self).find(".verifyBoxBgConBI").addClass("swiping")
            $(this.self).find(".verifyBoxBgConTLT").html(i18next.t("刷卡识别"));
            $(this.self).find(".verifyBoxBgConBT").html(i18next.t("请将ID卡置于屏幕上"));
            _dmClient.set.showCheckCard(true);
        } else if (type == "face") {
            $(this.self).find(".verifyBoxBgConBI").removeClass("fingerprint");
            $(this.self).find(".verifyBoxBgConBI").removeClass("swiping");
            $(this.self).find(".verifyBoxBgConTLT").html(i18next.t("人脸识别"));
            $(this.self).find(".verifyBoxBgConBT").html(i18next.t("请对准屏幕，勿遮挡面部"));
            _dmClient.set.showCheckFace(true);
        } else {
            $(this.self).find(".verifyBoxBgConBI").addClass("fingerprint")
            $(this.self).find(".verifyBoxBgConTLT").html(i18next.t("指纹识别"));
            $(this.self).find(".verifyBoxBgConBT").html(i18next.t("请将手指放置在指纹录入机上"));
            _dmClient.set.showCheckFinger(true);
        }

        this.eventFun();

    },

    /** 隐藏 */
    hideFun: function (_destroy) {
        $(this.self).removeClass("active");
        $(this.self).remove();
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

        /** 返回上一级 */
        clickFun(".verifyBoxBgConTR", function () {
            that.trigger("returnBox");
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
        var _data = _data || { type: "card" };

        state.verifyType = _data.type;

        view.dataFun(state.verifyType);

        /** 返回 */
        view.on("returnBox", function (args) {
            view.hideFun();

            if (state.verifyType == "card") {
                _dmClient.set.showCheckCard(false)
            } else if (state.verifyType == "face") {
                _dmClient.set.showCheckFace(false)
            } else {
                _dmClient.set.showCheckFinger(false)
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

/** 模块业务 */
const socket = {
    listen: function () { },
    send: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmTool = objectArg.dmTool;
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