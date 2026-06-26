/** 历史批注预览图片页面 */
let _dmApi, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "历史批注预览图片页面",
        /** 模块标识 */
        nickTitle: "PZTP",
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
    self: "#annotateImage",
    /** 数据 */
    state: {
        
    },

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html(`
                <div id="annotateImage">
                    <div class="imgCloseBtn">
                        <i></i>
                    </div>
                    <div class="imgDivItemPImg"></div>
                </div>`);
        }
    },

    /** 数据更新 */
    dataFun: function (obj) {
        $(this.self).parent().addClass("active");

        var tT = $(this.self);
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });
        this.showFun(obj);
        this.eventFun();
    },
    /** 显示 */
    showFun: function (obj) {
        this.domFun(obj);
    },
    // 隐藏
    hideFun: function () {
        if ($(this.self)) {
            $(this.self).removeClass("active");
            $(this.self).remove();
        }
    },
    /** 数据可视化 */
    domFun: function (obj) {
        $(this.self).find(".imgDivItemPImg").css({ "background-image": "url("+ obj.url +")" })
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
        clickFun(".imgCloseBtn", function (_this) {
            that.trigger("reback", {});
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
        /** DOM初始化 */
        view.init(_dom);
        /** 数据初始化 */
        view.dataFun({
            url: _data
        });

        view.on("reback", function (args) {
            logic.hide();
            
            if (dm.uiPageUrl && dm.uiPageUrl.length > 0 && dm.uiPageUrl[dm.uiPageUrl.length - 2]) {
                dm.showModule(dm.uiPageUrl[dm.uiPageUrl.length - 2].name, {});
            } else{
                dm.backPageFun();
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
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;