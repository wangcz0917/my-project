/** 电子围栏弹框 */
let _dmTool;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "电子围栏框",
        /** 模块标识 */
        nickTitle: "DZWL",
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
    self: "#zoneDiv",
    /** 外层容器 */
    pSelf: null,
    // 计时
    setTime: null,
    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append(`
                <div id='zoneDiv'>
                    <div class="zoneDivTop">
                        <div>`+ i18next.t("警告") + `</div>
                        <!--<label class="zoneDivTopClose"></label>-->
                    </div>
                    <div class="zoneDivMain">
                        <div class="zoneDivMainLeft"></div>
                        <div class="zoneDivMainRight">
                            <div class="zoneTitle">`+ i18next.t("检测到平板已脱离电子围栏") + `</div>
                            <span class="zoneTxt">`+ i18next.t("继续脱离") + `<i>10` + i18next.t("秒") + `</i>` + i18next.t("后将强制退出会议") + `</span>
                            <div class="zoneInfo">
                                <label>` + i18next.t("可能导致这种情况的原因") + `</label>
                                <span>` + i18next.t("1、无法检测到电子围栏") + `</span>
                                <span>` + i18next.t("2、最小化APP") + `</span>
                                <span>` + i18next.t("3、电量过低") + `</span>
                            </div>
                        </div>
                    </div>
                </div>
            `);
        }
    },
    /** 数据更新 */
    dataFun: function () {
        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        state.status = true;

        this.init(this.pSelf);

        $(this.self).addClass("active");
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        state.status = false;
        clearTimeout(view.setTime);
        if ($(this.self)) {
            $(this.self).removeClass("active");
            $(this.self).remove();
        }
    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;
        clearTimeout(view.setTime);
        var _time = 10;
        var zoneSetTime = function () {
            view.setTime = setTimeout(() => {
                if (_time == 0) {
                    clearTimeout(view.setTime);
                    that.hideFun();
                }
                else {
                    $(that.self + " .zoneTxt i").html(_time + i18next.t("秒"));
                    _time--;
                    zoneSetTime();
                }
            }, 1000);
        }
        zoneSetTime();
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

        dm.stickFun($(this.self));

        /** 关闭 */
        clickFun(".zoneDivTopClose", function () {
            that.hideFun();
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
        view.dataFun();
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