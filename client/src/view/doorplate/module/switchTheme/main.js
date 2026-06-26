/** 主题切换页面 */

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "主题切换",
        /** 模块标识 */
        nickTitle: "ZTQH",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.modulePage
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#changeThemeBg",
    /** 数据 */
    state: {

    },
    /** 初始化 */
    init: function (_self) {
        /** DOM结构 */
        if (!$(this.self).length) {
            _self.html(`
                <div id="changeThemeBg">
                    <div class="changeThemeBox">
                        <div class="themeListNew themeListSelected">
                            <div class="themeListImg">
                                <div class="themeBlack"></div>
                            </div>
                            <div class="themeText">暗夜黑</div>
                        </div>
                        <div class="themeListNew">
                            <div class="themeListImg">
                                <div class="themeBlue"></div>
                            </div>
                            <div class="themeText">企业蓝</div>
                        </div>
                    </div>
                </div>
            `);
        }
        this.dataFun();
        this.showFun();
    },
    /** 数据更新 */
    dataFun: function () {

    },
    /** 显示 */
    showFun: function () {
        $(this.self).find(".themeListNew").removeClass("themeListSelected");
        switch($("body").attr("class").split(" ")[0]){
          case "black" :
            $(this.self).find($(".themeListNew")[0]).addClass("themeListSelected");
          break;
    
          case "artblue" :
            $(this.self).find($(".themeListNew")[1]).addClass("themeListSelected");
          break;
        }
    
        this.eventFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).remove();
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

        clickFun(".themeListNew",function(_this,_index){
            $("body").removeAttr('class');
            switch(_index) {
                case 0 :
                    $("body").addClass("black")
                    break;
                case 1 :
                    $("body").addClass("artblue")
                    break;
            }

            dm.showModule("HYXX");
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
        view.init(_dom);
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
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;