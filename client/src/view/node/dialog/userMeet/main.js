/** 选择用户议题，上传文件 */
let _dmTool, _dmStore, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "选择用户议题，上传文件",
        /** 模块标识 */
        nickTitle: "XZYT",
        /** 展示方式 是否为浮动窗口 */
        isFloat: true,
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
    self: "#userMeetBg",
    /** 外层容器 */
    pSelf: null,
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 获取到的议题数据 */
        topicList: [],
        /** 获取到的议题的id */
        topicId: [],
        /** 获取到的文件的数据 */
        fileData: [],
    },

    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append("<div id='userMeetBg'></div>");
        }
    },

    /** 数据更新 */
    dataFun: function (_data) {

        this.init(this.pSelf);

        dm.stickFun($(this.self));

        this.state.topicList = _dmStore.meeting.nowmeeting.topics;
        this.state.fileData = _data;

        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        $(this.self).addClass("active");
        this.domFun();
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {
        if (this.vm) {
            this.vm.unmount();
        }
        if ($(this.self)) {
            $(this.self).removeClass("vueMounted");

            $(this.self).removeClass("active");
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
                        /** 获取到的议题数据 */
                        topicList: [],
                    }
                },
                template: `
                    <div class="userMeetBgCon">
                        <div class="userMeetBgConT">
                            <div class="userMeetBgConTL">
                                <span class="userMeetBgConTLI"></span>
                                <span class="userMeetBgConTLT">{{backTxt("选择议题上传文件")}}</span>
                            </div>
                            <div class="userMeetBgConTR"></div>
                        </div>
                        <div class="userMeetBgConB">
                
                            <div class="userMeetBgConBt meetType">
                                <div class="userMeetBgConBtCon" v-for="(item,index) in topicList" :data-id="item.id">
                                    <div class="meetTypeIndex">{{getNoFun(index)}}</div>
                                    <div class="meetTypeTitle">{{item.title}}</div>
                                </div>
                            </div>
                
                            <div class="userMeetBgConBtn">                
                                <div class="userMeetBgConBtnB">
                                    <div class="userMeetBgConBtnBI"></div>
                                    <div class="userMeetBgConBtnBT">{{backTxt("开始上传")}}</div>
                                </div>
                            </div>
                
                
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
                    /** 格式化序号 */
                    getNoFun: (index) => {
                        if (dm.isZhLang()) {
                            return dm.cNo[index + 1] + "、";
                        }
                        else {
                            return index + 1 + ".";
                        }
                    },
                },
                computed: {
                },
                /** 数据变化 */
                updated() {
                    that.eventFun();
                },
            });
            that.vueObj = that.vm.mount(that.self)
        }
        that.vueObj.topicList = [];
        that.vueObj.topicList = that.state.topicList;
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
        clickFun(".userMeetBgConTR", function () {
            that.trigger("returnBox", {});
        });

        /** 点击 */
        clickFun(".userMeetBgConBtCon", function (_this) {

            if ($(_this).hasClass("active")) {
                $(_this).removeClass("active")
            } else {
                $(that.self + " .userMeetBgConBtCon").removeClass("active")
                $(_this).addClass("active")
            }

            var _tId = '';
            $(that.self).find(".userMeetBgConBtCon.active").each(function (index, item) {
                _tId = $(item).attr("data-id");
            })
            that.state.topicId = _tId;

        });

        /** 点击确定 */
        clickFun(".userMeetBgConBtnB", function () {
            var _topicId = that.state.topicId;
            var _fileData = that.state.fileData;
            that.trigger("getData", { topicId: _topicId, fileList: _fileData });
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

        view.dataFun(_data.fileList);
        /** 返回 */
        view.on("returnBox", function (args) {
            view.hideFun();
        })

        /** 获取数据 */
        view.on("getData", function (args) {
            if (args.topicId == "" || args.fileList.length == 0) {
                _dmTool.tip.show("请先选择议题！")
                return false
            }

            _dmTool.tip.show("开始上传文件！")

            /** 关闭窗口 */
            dm.hideModule("USB");
            logic.hide();

            dm.showModule("WJSC", args);
            _dmClient.set.setUploadFile(args.topicId, args.fileList);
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
    sendet: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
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