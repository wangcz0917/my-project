/** 功能列表 */
let _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "功能菜单列表",
        /** 模块标识 */
        nickTitle: "GNCD",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.submenu
    },
    /** 子菜单页面是否显示主菜单功能按钮的状态 */
    allMenu: false,
    /** 是否开启 */
    status: false,
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#submenuDiv",
    /** 滑屏对象 */
    submenuSwiper: null,
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 功能列表 */
        list: [],
        /** 重组后的列表 */
        newList: []
    },
    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html("<div id='submenuDiv'></div>");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {

        this.state.list = obj.list;
        this.showFun();
    },
    /** 显示 */
    showFun: function () {
        state.status = true;
        $(this.self).parent().addClass("active");

        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        state.status = false;
        if (this.vm) {
            this.vm.unmount();
        }

        if ($(this.self)) {
            $(this.self).removeClass("vueMounted");
            $(this.self).parent().removeClass("active");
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
                        /** 列表 */
                        list: []
                    }
                },
                template: `
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>{{backTxt("返回")}}</span>
                        </div>
                    </div>
                    <div class="submenuDivMain swiper-container">
                        <div class="submenuDivMainBtn swiper-wrapper">
                            <div v-for="pItem in listTemp" class="swiper-slide">
                                <div>
                                    <dl v-for="(item,index) in pItem" class="submenuBtn" :data-name="item.name" :key="item.index">
                                        <dd :class="['menu' + item.name]"></dd>
                                        <dt>{{item.title}}</dt>
                                    </dl>
                                </div>
                            </div>
                        </div>
                        <div class="swiper-pagination"></div>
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
                        for (var i = 0; i < list.length; i++) {
                            index = parseInt(i / sectionCount);
                            if (arrTemp.length <= index) {
                                arrTemp.push([]);
                            }
                            var iconObj = dm.searchPage(list[i]);
                            arrTemp[index].push(iconObj[0]);
                        }
                        return arrTemp;
                    },
                },
                /** 数据变化 */
                updated() {
                    /** 重新load已存在先销毁 */
                    if (that.submenuSwiper) {
                        that.submenuSwiper.destroy();
                        that.submenuSwiper = null;
                    }
                    that.submenuSwiper = new _dmTool.Swiper('#submenuDiv .swiper-container', {
                        pagination: {
                            el: '#submenuDiv .swiper-pagination',
                            clickable: true,
                        }
                    });

                    that.eventFun();
                },
            });
            that.vueObj = that.vm.mount(that.self)
        }
        that.vueObj.list = [];
        that.vueObj.list = that.state.list;

        var tT = $(that.self).find(".submenuDivMain");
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
        /** 返回 */
        clickFun(".topBarBack", function () {
            that.trigger("reback", {});
        });
        /** 菜单点击 */
        clickFun(".submenuBtn", function (_this) {
            that.trigger("menubtn", {
                name: $(_this).attr("data-name")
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

        dm.getModule("ZCD").then((moduleObj) => {
            if (!moduleObj) return;
            dm.getModule("ZCKZ").then((_moduleObj) => {
                if (!_moduleObj) return;
                /** 身份认证 */
                //
                // if (dm.subMenu.includes("SFRZ")) {
                /** 数据初始化 */
                //     var authentication = _dmStore.meeting.nowmeeting.authentication == "" ? [] : JSON.parse(_dmStore.meeting.nowmeeting.authentication);
                //     var _obj = _dmStore.login.judgeVerify(authentication);

                //     if (_obj.length == 0) {
                //         dm.subMenu.forEach(function (item, index) {
                //             if (item == "SFRZ") {
                //                 dm.subMenu.splice(index, 1);
                //             }
                //         })
                //     }
                // }

                view.init(_dom);

                /** 根据用户身份及入口,确认展现功能列表 */
                var iconFun = function () {
                    var _icon = [];// JSON.parse(JSON.stringify(dm.homeMenu));
                    /** 非主菜单进入合并主功能 */
                    if (state.allMenu) {
                        _icon = _icon.concat(dm.subMenu)
                    } else {
                        _icon = JSON.parse(JSON.stringify(dm.subMenu));
                    }
                    /** 合并主持人特有功能 */
                    if (_dmStore.user.isHost) {
                        _icon = _icon.concat(dm.hostMenu)
                    }
                    return _icon;
                }

                /** 数据初始化 */
                var userIconT = iconFun();
                view.dataFun({
                    list: userIconT
                })

                /** 返回 */
                view.on("reback", function (args) {
                    if (state.allMenu) {
                        logic.closeSubmenu();
                    } else {
                        /** 从主菜单进入返回主菜单 */
                        dm.showModule("ZCD");
                    }
                });
                /** 点击菜单 */
                view.on("menubtn", function (args) {
                    var iconObj = dm.searchPage(args.name);
                    iconObj[0].step();

                    /** 清除文件打开状态 */
                    _dmStore.file.hideAllFile();
                })
            })
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },
    /** 关闭菜单页 */
    closeSubmenu: function () {
        /** 非主菜单进入，退回之前的界面 */
        _dmTool.taskbar.hideMenuFun();
        dm.backPageFun();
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

        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;