/** 参会人员页面 */
let _dmApi, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "参会人员页面",
        /** 模块标识 */
        nickTitle: "CHRY",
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
    self: "#userDiv",
    /** 滑屏对象 */
    userSwiper: null,
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 当前登录用户 */
        user: {
            id: "",
            userIsSign: ""
        },
        /** 用户列表 */
        list: [{
            id: "",
            username: "",
            rank: "",
            company: "",
            userIsSign: "",
            img: "",
            hoster: "",
            sex: "0"
        }],
        /** 重组后的列表 */
        newList: []
    },
    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html("<div id='userDiv'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        this.state.user = obj.nowuser;
        this.state.list = obj.list;
        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        var that = this;

        $(this.self).parent().addClass("active");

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
                        /** 自己 */
                        user: {},
                        /** 列表 */
                        list: [],
                        /** 女性值 */
                        userSexWoman: dm.sysEnum.userSex.woman,
                        /** 签到人数 */
                        signNum: 0,
                        isLevelOpen:_dmApi.config.system['SYSTEM_LEVEL_SWITCH']
                    }
                },
                template: `
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>{{backTxt("返回")}}</span>
                        </div>
                    </div>

                    <div class="userDivMain swiper-container">
                        <div class="userDivMainDiv swiper-wrapper">
                            <div v-for="pItem in listTemp" class="swiper-slide">
                                <li v-for="(item,index) in pItem" class="userDiv" :data-index="index" :data-id="item.id" :key="index" :class="getSignStatunFun(item)" :data-txt="getSignStatusTxtFun(item)">
                                    <div class="userAvatar" v-if="item.avatarPath!=''" :style="{backgroundImage:getUserImg(item.avatarPath)}"></div>
                                    <div v-else :class="['userAvatar',{woman:item.userSex == userSexWoman}]">
                                        <div v-if='isLevelOpen'>{{item.optionName}}</div>
                                    </div>
                                    <div>
                                        <span class="userName">
                                            <span>{{item.nickname}}</span>
                                            <span v-if="user.id == item.id" class='tag'>{{backTxt("（我）")}}</span>
                                        </span>
                                        <span class="userTxt">
                                            <span class="userHoster"><span>{{backTxt(item.participateRole?(item.participateRole.name || "参会人员"):"参会人员")}}</span></span>
                                            <span class="userRank"><span>{{item.userRank || "-"}}</span></span>
                                        </span>
                                        <span class="userCompany"><span>{{item.company || "-"}}</span></span>
                                    </div>
                                </li>
                            </div>
                        </div>
                        <div class="swiper-pagination"></div>
                        <div class="userDivMainTag">
                            <i></i>
                            <span>{{backTxt("已签到：")}}</span>
                            <span class="userDivMainTagNum">{{signNum}}/{{list.length}}{{backTxt("人")}}</span>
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
                    /** 签到文本 */
                    getSignStatusTxtFun: (item) => {
                        return i18next.t(item.userIsSign ? '已签到' : '未签到')
                    },
                    /** 签到状态 */
                    getSignStatunFun: (item) => {
                        return item.userIsSign ? 'signYes' : 'signNo'
                    },
                    // 用户头像异常处理
                    getUserImg: function (url) {
                        return "url(" + dm.userImg(url) + ")";
                    }
                },
                computed: {
                    /** 一屏显示内容，分组 */
                    listTemp: function () {
                        var list = this.list;
                        var arrTemp = [];
                        var index = 0;
                        /** 一组数量 */
                        var sectionCount = 12;
                        /** 已入座人数 */
                        var signNum = 0;
                        for (var i = 0; i < list.length; i++) {
                            index = parseInt(i / sectionCount);
                            if (arrTemp.length <= index) {
                                arrTemp.push([]);
                            }
                            if (this.list[i].userIsSign != "") {
                                signNum++;
                            }
                            arrTemp[index].push(list[i]);
                        }

                        this.signNum = signNum;
                        return arrTemp;
                    },
                },
                /** 数据变化 */
                updated() {
                    /** 重新load已存在先销毁 */
                    if (that.userSwiper) {
                        that.userSwiper.destroy();
                        that.userSwiper = null;
                    }
                    that.userSwiper = new _dmTool.Swiper('#userDiv .swiper-container', {
                        pagination: {
                            el: '#userDiv .swiper-pagination',
                            clickable: true,
                        }
                    });
                    that.eventFun();
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }
        that.vueObj.list = [];

        that.vueObj.user = that.state.user;
        that.vueObj.list = that.state.list;

        /** 显示效果处理 */
        var tT = $(that.self).find(".userDivMain");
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

        /** 返回 */
        clickFun(".topBarBack", function () {
            that.trigger("reback", {});
        });

        /** 查看详情 */
        clickFun(".userDivMainDiv li", function (_this) {
            var indexT = $(_this).attr("data-index");
            var id = $(_this).attr("data-id");
            that.trigger("info", {
                n: indexT,
                i: id
            });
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

        _dmStore.user.getMeetUserSCcco(function () {

            view.init(_dom);
            /** 数据初始化 */
            view.dataFun({
                nowuser: _dmApi.user,
                list: _dmStore.user.userList
            });

            /** 返回 */
            view.on("reback", function (args) {
                dm.backPageFun();
            })

            /** 查看详情 */
            view.on("info", function (args) {
                let userInfo = _dmStore.user.userList.find(user => user.id === args.i);

                dm.showModule("YHXX", userInfo);
            })

            /** 前往签到 */
            view.on("sign", function (args) {
                dm.showModule("HYQD");
            })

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
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;