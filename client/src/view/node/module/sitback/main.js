/** 休会页面 */
let _dmApi, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "休会页面",
        /** 模块标识 */
        nickTitle: "XHYM",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: false,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.mask
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#sitback",
    /** 数据 */
    state: {
        /** 提示内容 */
        txt: ""
    },

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html(`
                <div id="sitback">
                    <div class="sitbackMain">
                        <div class="sitbackMainTime">
                            <div class="sitbackMainTimeH">--:--</div>
                            <div class="sitbackMainTimeD"></div>
                        </div>
                        <div class="sitbackMainImg"></div>
                        <div class="sitbackMainTxt"></div>
                    </div>
                </div>`);
        }
    },

    /** 数据更新 */
    dataFun: function (obj) {

        this.state.txt = obj.t;
        this.showFun();
        this.eventFun();
    },
    /** 显示 */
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
        $(this.self).find(".sitbackMainTxt").html("<span>" + this.state.txt + "</span>");
    },

    /** 加载功能按钮 */
    eventFun: function () {
        var that = this;
        $(this.self).unbind().bind("click", $.debounce(dm.clickDelay, function () {
            that.trigger("reback", {});
        }));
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
            t: _dmStore.user.isHost ? i18next.t("当前休会中，点击屏幕继续开会") : i18next.t("休会中请稍作休息,会议稍后开始")
        });

        /** 返回 */
        view.on("reback", function (args) {
            /** 只有主持人才可以退出休会状态 */
            if (_dmStore.user.isHost) {
                _dmTool.alertBox.show({
                    type: "info",
                    txt: i18next.t("可临时入会（其他终端无影响）或正式开会（所有终端将取消休会）"),
                    btn: [{
                        t: "临时进入",
                        style: "default",
                        fun: function () {
                            dm.backPageFun();
                        }
                    }, {
                        t: "正式开会",
                        style: "warning",
                        fun: function () {
                            /** 控制他人取消休会 */
                            dm.getModule("ZCKZ").then((moduleObj) => {
                                if (!moduleObj) return;

                                var sendData = {}
                                sendData.moduleName = "XHYM"
                                sendData.user = _dmApi.user.id;
                                sendData.status = false;
                                moduleObj.send.sendFun(encodeURI(JSON.stringify(sendData)));

                                var _pageChangeObj = moduleObj.stepList.find((item) => { return item.moduleName == "XHYM" });
                                _pageChangeObj.step();
                            })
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
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
        /** 实时时间更新 */
        _dmTool.timeStatus.on("timeChange", function (_time) {
            var time = _time.time;
            if ($("#sitback").length) {
                $("#sitback .sitbackMainTimeH").html(time[4] + ":" + time[5]);
                if (dm.isZhLang()) {
                    $("#sitback .sitbackMainTimeD").html(time[0] + "年" + time[1] + "月" + time[2] + "日 " + time[3]);
                } else {
                    $("#sitback .sitbackMainTimeD").html(time[0] + "/" + time[1] + "/" + time[2] + " " + time[3]);
                }
            }
        })
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;