/** 申请框 */
let _dmTool, _dmClient, _dmApi;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "网站浏览查看框",
        /** 模块标识 */
        nickTitle: "WZLL",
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
    self: "#websiteBrowsing",
    /** 外层容器 */
    pSelf: null,
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 移动对象 */
    moveObj: null,
    /** 数据 */
    state: {
        websiteList: [],
    },
    /** 初始化 */
    init: function (_dom) {

        if (!$(this.self).length) {
            $(_dom).append("<div id='websiteBrowsing'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        this.init(this.pSelf);

        this.state.websiteList = obj.websiteList;
        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        $(this.self).addClass("active");
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if (this.vm) {
            this.vm.unmount();
        }

        if (this.moveObj) {
            this.moveObj.destroy();
            this.moveObj = null;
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
                        websiteList: [],
                    }
                },
                template: `
                    <div class="websiteDivTop">
                        <div>{{backTxt("网站浏览")}}</div>
                        <label class="websiteTopClose"></label>
                    </div>
                    <div class="websiteDivMain">
                        <div :class="['websiteDivMainBox',{noList:websiteList.length==0}]">
                            <div class="websiteListBox">
                                <div v-for="(item,index) in websiteList" class="websiteBrowsingList" :data-index="index">
                                    <div class="websiteTop">
                                        <span class="websiteIcon"></span>
                                        <span class="websiteName">{{ item.websiteName }}</span>
                                    </div>
                                    <span class="websiteUrl">{{ item.websiteUrl }}</span>
                                </div>
                            </div>
                            <div v-if="websiteList.length==0" class="nullStyle2">
                                <label>{{backTxt("暂无数据")}}</label>
                            </div>
                        </div>
                    </div>
                    `,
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
        that.vueObj.websiteList = [];
        that.vueObj.websiteList = that.state.websiteList;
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
        this.moveFun();

        /** 点击网页浏览 */
        clickFun(".websiteBrowsingList", function (_this) {
            let _index = $(_this).attr("data-index");
            let websiteUrl = view.state.websiteList[_index].websiteUrl;
            let type = view.state.websiteList[_index].chrome;

            if (_dmTool.equipmentType.sysType == 'az' || _dmTool.equipmentType.sysType == 'harmony') {
                _dmClient.set.openUrlByBrowser(websiteUrl);
            }

            if (_dmTool.equipmentType.sysType == "win") {
                if (type) {
                    _dmClient.set.openOfficeWebsiteinChrome(websiteUrl);
                } else {
                    _dmClient.set.openOfficeWebsite(websiteUrl);
                }
            }

            if (_dmTool.equipmentType.sysType == 'gc' || _dmTool.equipmentType.sysType == 'winqt') {
                let data = view.state.websiteList[_index];
                if (typeof data.chrome === 'boolean') {
                    // 如果未选择国产浏览器，那么默认给奇安信浏览器
                    data.chrome = "1";
                }
                _dmClient.set.openUrlByBrowser(JSON.stringify({
                    websiteUrl: data.websiteUrl,
                    websiteName: data.websiteName,
                    browserType: data.chrome,
                }));

            }
        });

        /** 返回 */
        clickFun(".websiteTopClose", function () {
            that.hideFun();
        });
    },
    /** 窗口移动 */
    moveFun: function () {
        dm.stickFun($(this.self));
        if (!this.moveObj) {
            this.moveObj = new _dmTool.DragBind($(".websiteDivTop"), $(this.self));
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
        view.init(_dom);
        /** 数据初始化 */
        var applyInit = function () {
            view.dataFun({
                websiteList: _dmApi.config.tenantSystem.WEBSITE_BROWSER_CONFIG || []
            });
        };
        applyInit();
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
        _dmClient = objectArg.dmClient;
        _dmApi = objectArg.dmApi;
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