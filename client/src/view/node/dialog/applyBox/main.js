/** 申请框 */
let _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "申请审批框",
        /** 模块标识 */
        nickTitle: "SQ",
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
    self: "#applyDiv",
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
        /** 用户申请列表 */
        applyList: []
    },
    /** 初始化 */
    init: function (_dom) {

        if (!$(this.self).length) {
            $(_dom).append("<div id='applyDiv'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        this.state.applyList = obj.applyList;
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
                        /** 用户申请列表 */
                        applyList: [],
                        /** 未处理的申请数量 */
                        applyHas: 0,
                        /** 状态枚举 */
                        ShareEnum: _dmStore.share.ShareEnum
                    }
                },
                template: `
                    <div class="applyDivTop">
                        <div>{{backTxt("申请列表")}}</div>
                        <label class="userDivTopClose"></label>
                    </div>

                    <div class="applyDivMain">
                        <div :class="['applyDivMainBox',{noApply:applyList.length==0}]">
                            <li v-for="(item,index) in applyList" class="applyTopicBtn" :data-index="index">
                                <div class="userAvatar" v-if="hasAvatar(item)" :style="{backgroundImage:getUserImg(item)}"></div>
                                <div v-else :class="['userAvatar',{woman:getSexWoman(item)}]"></div>
                                <span class="listF">
                                    <label>
                                        {{item.username}} {{backTxt("申请")}}<span class="applyType">【{{item.model==ShareEnum.same?backTxt("同屏"):item.model==ShareEnum.bigscreen?backTxt("上大屏"):backTxt("协同")}}】</span>
                                        <span v-if="item.status=='yes'" class="applyStatus applyTagYes">{{backTxt("已同意")}}</span>
                                        <span v-if="item.status=='no'" class="applyStatus applyTagNo">{{backTxt("已拒绝")}}</span>
                                    </label>
                                    <label>{{getDateTime(item.time)}}</label>
                                </span>
                                <span class="listB">
                                    <label v-if="item.status==''" class="applyYes">{{backTxt("同意")}}</label>
                                    <label v-if="item.status==''" class="applyNo">{{backTxt("拒绝")}}</label>
                                </span>
                            </li>
                            <div v-if="applyList.length==0" class="nullStyle2">
                                <label>{{backTxt("暂无申请")}}</label>
                            </div>
                        </div>

                        <div v-if="applyList.length>0" class="applyDivBottom">
                            <span>{{backTxt("未处理：")}}<span>{{applyHas}}/{{applyList.length}}</span></span>
                        </div>
                        <div v-if="applyHas>0" class="applyDivMainFooter">
                            <span class="applyAllNo">{{backTxt("全部拒绝")}}</span>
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
                    // 是否有头像
                    hasAvatar: (item) => {
                        return _dmStore.user.getUserInfo(item.userId).avatarPath != "";
                    },
                    // 格式时间
                    getDateTime: (_dT) => {
                        return _dmTool.timeStatus.formatDate(_dT, 4);
                    },
                    // 用户头像异常处理
                    getUserImg: function (item) {
                        var _url = _dmStore.user.getUserInfo(item.userId).avatarPath
                        return "url(" + dm.userImg(_url) + ")";
                    },
                    // 是否为女性头像
                    getSexWoman: (item) => {
                        return _dmStore.user.getUserInfo(item.userId).userSex == dm.sysEnum.userSex.woman;
                    }
                },
                computed: {
                },
                /** 数据变化 */
                updated() {
                    that.vueObj.applyHas = 0;
                    that.vueObj.applyList.forEach(function (item) {
                        if (item.status == "") {
                            that.vueObj.applyHas++;
                        }
                    });
                    that.eventFun();
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }
        that.vueObj.applyList = [];
        that.vueObj.applyList = that.state.applyList;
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

        /** 返回 */
        clickFun(".userDivTopClose", function () {
            that.hideFun();
        });

        /** 同意 */
        clickFun(".applyYes", function (_this) {
            var _index = parseInt($(_this).parent().parent().attr("data-index"));
            var enumT = _dmStore.share.ShareEnum;

            var _item = _dmStore.share.applyList[_index];
            var _type = _item.model == enumT.same ? i18next.t("同屏") : _item.model == enumT.bigscreen ? i18next.t("上大屏") : i18next.t("协同");
            // 验证是否可验证
            _dmStore.share.askUserShareBefore({ type: _item.model, userId: _item.userId }).then((_result) => {
                if (_result) {
                    _dmTool.alertBox.show({
                        type: "info",
                        txt: dm.isZhLang() ? "确认同意【" + _item.username + "】申请的" + _type : "Confirm to agree to the application of " + _type + " from " + _item.username + "",
                        btn: [{
                            t: "取消"
                        },
                        {
                            t: "确认",
                            style: "default",
                            fun: function () {
                                _dmTool.tip.show("申请已同意");
                                that.trigger("applyYes", _item);
                            }
                        }],
                        isClose: true
                    });
                }
            })
        });
        /** 拒绝 */
        clickFun(".applyNo", function (_this) {
            var _index = parseInt($(_this).parent().parent().attr("data-index"));
            var enumT = _dmStore.share.ShareEnum;

            var _item = _dmStore.share.applyList[_index];
            _dmTool.alertBox.show({
                type: "warning",
                txt: dm.isZhLang() ? "确认拒绝【" + _item.username + "】申请的" + (_item.model == enumT.same ? "同屏" : _item.model == enumT.bigscreen ? "上大屏" : "协同") + "！" : "Confirm to reject the application of " + _item.username + "!",
                btn: [{
                    t: "取消"
                },
                {
                    t: "确认",
                    style: "warning",
                    fun: function () {
                        _dmTool.tip.show("申请已拒绝");
                        that.trigger("applyNo", _item);
                    }
                }],
                isClose: true
            });
        });
        /** 全部拒绝 */
        clickFun(".applyAllNo", function () {
            _dmTool.alertBox.show({
                type: "warning",
                txt: i18next.t("确认拒绝全部的申请！"),
                btn: [{
                    t: "取消"
                },
                {
                    t: "确认",
                    style: "warning",
                    fun: function () {
                        _dmTool.tip.show("已拒绝所有申请");
                        that.trigger("applyAllNo", {});
                    }
                }],
                isClose: true
            });
        });
    },
    /** 窗口移动 */
    moveFun: function () {
        dm.stickFun($(this.self));
        if (!this.moveObj) {
            this.moveObj = new _dmTool.DragBind($(".applyDivTop"), $(this.self));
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
        /** 数据初始化 */
        var applyInit = function () {
            view.dataFun({
                applyList: _dmStore.share.applyList
            });
        };
        applyInit();

        /** 打开页面后，重置任务栏显示图标样式 */
        _dmTool.taskbar.iconStatusFun("SQ", false)

        /** 同意 */
        view.on("applyYes", function (args) {
            _dmStore.share.applyList.forEach(function (item, index) {
                /** 同个发起人的同个申请类型的 */
                if (item.id == args.id) {
                    /** 状态未处理的 */
                    if (item.status == "") {
                        item.status = "yes";
                        _dmStore.share.apply.hosterAskFun(item.userId, item.model, true);
                    }
                    else {
                        _dmTool.tip.show("该申请已有其他主持人审批完成！");
                    }
                }
            })
            applyInit();
        });
        /** 拒绝 */
        view.on("applyNo", function (args) {
            _dmStore.share.applyList.forEach(function (item, index) {
                /** 同个发起人的同个申请类型的 */
                if (item.id == args.id) {
                    /** 状态未处理的 */
                    if (item.status == "") {
                        item.status = "no";
                        _dmStore.share.apply.hosterAskFun(item.userId, item.model, false);
                    }
                    else {
                        _dmTool.tip.show("该申请已有其他主持人审批完成！");
                    }
                }
            })
            applyInit();
        });
        /** 全部拒绝 */
        view.on("applyAllNo", function (args) {
            _dmStore.share.applyList.forEach(function (item) {
                if (item.status == "") {
                    item.status = "no"
                    _dmStore.share.apply.hosterAskFun(item.userId, item.model, false);
                }
            })
            applyInit();
        });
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