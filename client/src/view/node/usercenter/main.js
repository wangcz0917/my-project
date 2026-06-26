/** 个人中心 */
let _dmApi, _dmTool, _dmStore;

/** 加载模块 */
const userInfo = require('./components/info/main.js').default;
const userMeeting = require('./components/meeting/main.js').default;
const userFiles = require('./components/files/main.js').default;
const userTask = require('./components/task/main.js').default;
const userApprove = require('./components/approve/main.js').default;
const sysConfig = require('./components/sysconfig/main.js').default;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "个人中心",
        /** 模块标识 */
        nickTitle: "YHZX",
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
    self: "#userCenter",
    /** 数据 */
    state: {},

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            // 我得批注暂时隐藏
            // <li data-type="userFiles"><span>我的批注</span></li>
            _self.html(`
                <div id="userCenter">
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>`+ i18next.t("返回") + `</span>
                        </div>
                    </div>
                    <div class="userCenterContent subPageBg">
                        <div class="userCenterMenu">
                            <ul>
                                <i class="pos0"></i>
                                <li data-permission='PERSONAL-INFO' data-type="userInfo"><span>`+ i18next.t("个人信息") + `</span></li>
                                <li data-permission='PERSONAL-MEETING' data-type="userMeeting"><span>`+ i18next.t("我的会议") + `</span></li>
                                <li data-permission='PERSONAL-TASK' data-type="userTask"><span>`+ i18next.t("我的任务") + `</span></li>
                                <li data-permission='PERSONAL-APPROVE' data-type="userApprove"><span>`+ i18next.t("我的审批") + `</span></li>
                                <li data-permission='PERSONAL-SYSCONFIG' data-type="sysConfig"><span>`+ i18next.t("系统设置") + `</span></li>
                            </ul>
                        </div>
                        <div class="userCenterMain"></div>
                    </div>
                </div>
            `);
        }
    },

    /** 数据更新 */
    dataFun: function (obj) {
        this.showFun();
    },

    /** 显示 */
    showFun: function () {

        $(this.self).parent().addClass("active");

        var tT = $(this.self).find(".userCenterContent");
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });

        this.domFun();
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {
        $(this.self).remove();
    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;

        $(that.self).find(".userCenterMenu li").each((index,item)=>{
            if($(item).attr("data-permission") && _dmApi.user.participateRole.permiss.indexOf($(item).attr("data-permission"))==-1  ){
                $(item).remove();
            }
        })

        that.eventFun();
    },

    /** 事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function (e) {
                    e.stopPropagation()
                    callback(this, index);
                }))
            })
        }

        /** 初始化 选中项 */
        setTimeout(() => {
            var objDom = "userInfo";
            // 是否有待审批的数据，如果有则跳转到待审批列表
            if (_dmApi.user.isApprovalFlag) {
                objDom = "userApprove";
            }
            that.trigger("menuClick", {
                obj: objDom,
                dom: $(that.self).find(".userCenterMain")
            });

            $(that.self).find(".userCenterMenu li").each(function (_index, _item) {
                $(_item).removeClass("active");
                if ($(_item).attr("data-type") == objDom) {
                    $(that.self).find(".userCenterMenu i").removeClass().addClass("pos" + _index);
                    $(_item).addClass("active");
                }
            })
        }, 300);

        /** 返回 */
        clickFun(".topBarBack", function (_this) {
            that.trigger("reback", {});
        })

        /** 菜单点击 */
        clickFun(".userCenterMenu li", function (_this, _index) {
            $(that.self).find(".userCenterMenu i").removeClass().addClass("pos" + _index);
            const menuObj = $(that.self).find(".userCenterMenu li").removeClass("active").eq(_index);
            menuObj.addClass("active");
            that.trigger("menuClick", {
                obj: menuObj.attr("data-type"),
                dom: $(that.self).find(".userCenterMain")
            });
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

        /** 数据初始化 */
        view.dataFun({});

        /** 返回 */
        view.on("reback", function (args) {
            dm.backPageFun();
        })
        /** 切换模块 */
        view.on("menuClick", function (args) {
            switch (args.obj) {
                /** 个人信息 */
                case "userInfo": {
                    userInfo.show($(args.dom));
                }
                    break;
                /** 我的会议 */
                case "userMeeting": {
                    userMeeting.show($(args.dom));
                }
                    break;
                /** 我的批注 */
                case "userFiles": {
                    userFiles.show($(args.dom));
                }
                    break;
                /** 我的任务 */
                case "userTask": {
                    userTask.show($(args.dom));
                }
                    break;
                /** 我的审批 */
                case "userApprove": {
                    userApprove.show($(args.dom));
                }
                    break;
                /** 系统设置 */
                case "sysConfig": {
                    sysConfig.show($(args.dom));
                }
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
    },
    /** 初始公共显示 */
    themeFun() {
        view.themeFun();
    },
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
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;