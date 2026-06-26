/** 投票进行中页面 */
let _dmApi, _dmTool, _dmStore, _dmWebsocket;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "投票进行中页面",
        /** 模块标识 */
        nickTitle: "TPZ",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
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
    self: "#votingDiv",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 投票对象 */
        voteObj: {}
    },

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html("<div id='votingDiv'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        var that = this
        that.state.voteObj = obj.vote;

        that.showFun();
    },
    /** 显示 */
    showFun: function () {
        var that = this;

        $(that.self).parent().addClass("active");

        that.domFun();
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {
        if (this.vm) {
            this.vm.unmount();
        }
        if ($(this.self)) {
            $(this.self).removeClass("vueMounted");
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
                        /** 当前投票 */
                        voteObj: [],
                        /** 投票方式 */
                        voteMultiple: dm.sysEnum.voteMultiple,
                        // 默认、自定义
                        voteItemType: dm.sysEnum.voteType,
                    }
                },
                template: `
                    <div class="votingDivMain">
                        <div class="itemTitle">
                            <span>{{voteObj.title}}</span>
                        </div>
                        <div class="itemItem">
                            <dl>
                                <dd>{{voteObj.items? voteObj.items.length:"0"}}{{backTxt("项")}}</dd>
                                <dt>{{backTxt("投票项")}}</dt>
                            </dl>
                            <dl v-if="voteObj.itemType == voteItemType.SCORING">
                                <dd>{{backTxt("评分")}}</dd>
                                <dt>{{backTxt("投票方式")}}</dt>
                            </dl>
                            <dl v-else>
                                <dd>{{voteObj.itemType==voteItemType.DEFAULT? backTxt("赞成/反对"):(voteObj.isMultiple == voteMultiple.multiple ? backTxt("多选"): backTxt("单选") )}}</dd>
                                <dt>{{backTxt("投票方式")}}</dt>
                            </dl>
                            <dl>
                                <dd>{{voteObj.isAnonymous ? backTxt("匿名制") :backTxt("实名制") }}</dd>
                                <dt>{{backTxt("记票模式")}}</dt>
                            </dl>
                            <dl v-if="voteObj.timing && voteObj.timing > 0">
                                <dd :data-id="voteObj.id">{{getFormatTimeFun(voteObj)}}</dd>
                                <dt>{{backTxt("倒计时")}}</dt>
                            </dl>
                        </div>                
                        <div class="itemBottom">
                            <span class="itemBottomStatus">{{backTxt("投票已开始，请及时投票")}}</span>
                        </div>
                    </div>`,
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
                    /** 选择项class */
                    getLiStyleFun: (item, index) => {
                        return ('votingItem' + index) + " ";
                    },
                    /** 获取倒计时格式化 */
                    getFormatTimeFun: (item) => {
                        return _dmTool.timeStatus.formatTime(item.timing);
                    },
                },
                computed: {
                },
                /** 数据变化 */
                updated() {

                    dm.clockMap.forEach(function (value, key) {
                        value.destroy();
                        value = null;
                    });

                    var timing = that.state.voteObj.timing || 0;
                    if (timing != 0) {
                        var _tempObjTip = new _dmTool.ClockTip({
                            // 是否为倒计时
                            isBackSet: true,
                            // 倒计时开始时间
                            timeNum: timing,
                            // 是否显示计时框
                            isShow: false,
                            // 计时结束回调
                            setEnd: function (_this) {
                                _this.destroy();
                                _this = null;
                            },
                            // 计时过程,每秒的变化回调
                            setChange: function (_timing) {
                                $(that.self).find("dd[data-id=" + that.state.voteObj.id + "]").html(_dmTool.timeStatus.formatTime(_timing));
                            }
                        });
                        dm.clockMap.set("vote" + that.state.voteObj.id, _tempObjTip);
                    } else {
                        /** 停止倒计时 */
                        dm.clockMap.forEach(function (value, key) {
                            value.destroy();
                            value = null;
                        });
                    }

                    that.eventFun();
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }
        that.vueObj.voteObj = {};
        that.vueObj.voteObj = that.state.voteObj;

        var tT = $(that.self).find(".votingDivMain");
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });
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

        _dmStore.vote.voteAllFunCcco(function () {
            var voteObj = {};
            for (var i = 0; i < _dmStore.vote.voteList.length; i++) {
                if (_dmStore.vote.voteList[i].id == _data.id) {
                    voteObj = _dmStore.vote.voteList[i];
                }
            }

            _dmStore.vote.nowvote = voteObj;

            /** 数据初始化 */
            view.dataFun({
                vote: voteObj
            });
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
    listen: function () {
        /** 主持人发起投票 */
        _dmWebsocket.on("voteStart", function (_wsData) {
            dm.showModule("TPZ", { id: _wsData.data.voteId });
        });

        /** 主持人取消投票 */
        _dmWebsocket.on("voteCancel", function (_wsData) {

            /** 停止倒计时 */
            if (dm.clockMap.has("vote" + _wsData.data.voteId)) {
                dm.clockMap.get("vote" + _wsData.data.voteId).destroy();
                dm.clockMap.delete("vote" + _wsData.data.voteId);
            }
            if (_dmStore.vote.nowvote.id == _wsData.data.voteId) {
                dm.showModule("HYBT");
                _dmStore.vote.nowvote = {};
            }
        });
    },
    send: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmWebsocket = objectArg.dmWebsocket;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;