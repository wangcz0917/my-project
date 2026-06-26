/** 主菜单页面 */
let _dmApi, _dmTool;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "主菜单页面",
        /** 模块标识 */
        nickTitle: "ZCD",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: false,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: true,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.menu
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#menuDiv",
    /** 数据 */
    state: {
        /** 菜单列表 */
        list: [],
        /** 重组后的列表 */
        newList: []
    },

    /** 初始化 */
    init: function (_self) {

        if (!$(this.self).length) {
            _self.html(`
                <div id="menuDiv">
                    <div class="menuDivMain">
                        <div class="menuDivMainTime">
                            <div class="menuDivMainTimeH">-:-</div>
                            <div class="menuDivMainTimeD">-</div>
                        </div>
                        <div class="menuDivMainBtn"></div>
                    </div>
                    <i class="bottomLogo"></i>
                </div>`);
        }
        this.themeFun();
    },
    /** 主题样式 */
    themeFun: function () {
        /** 任务栏为按钮时 */
        if (_dmTool.taskbar.isBar) {
            $(this.self).addClass("logoHide");
        } else {
            $(this.self).addClass("logoShow");
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {

        this.state.list = obj.list;
        this.showFun();

    },
    /** 数据显示 */
    showFun: function () {
        var that = this;
        $(this.self).parent().addClass("active");

        setTimeout(function () {
            $(that.self).addClass("active");
        }, 100);

        this.domFun();

    },
    /** 隐藏 */
    hideFun: function (_destroy) { },
    /** 数据可视化 */
    domFun: function () {

        var that = this;

        /** 遍历菜单 */
        var _icon = that.state.list;
        if (_icon) {
            that.state.newList = [];
            for (var i = 0; i < _icon.length; i++) {
                var iconObj = dm.searchPage(_icon[i]);
                that.state.newList.push(iconObj[0]);
            }
        }
        /** 生成菜单DOM */
        var menuStr = "";
        for (var i = 0; i < that.state.newList.length; i++) {
            let item = that.state.newList[i];
            menuStr += `<dl class="menuBtn" data-name="` + item.name + `" style="transition-delay:` + (i * 100) + `ms">`;
            menuStr += `    <dd class="homeMenu` + item.name + `"></dd>`;
            menuStr += `    <dt>` + item.title + `</dt>`;
            menuStr += `</dl>`;
        }
        menuStr += `<dl class="menuMore" style="transition-delay:` + (that.state.newList.length * 100) + `ms"><dd class="homeMenuMore"></dd><dt>` + i18next.t("更多功能") + `</dt></dl>`;
        $("#menuDiv .menuDivMainBtn").html(menuStr);

        /** 绑定事件 */
        that.eventFun();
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
        };

        /** 菜单点击 */
        clickFun(".menuBtn", function (_this) {
            that.trigger("menubtn", {
                name: $(_this).attr("data-name")
            });
        });

        /** 更多功能 */
        clickFun(".menuMore", function () {
            that.trigger("menuMore", {});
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
        /** 调用显示 */
        var showView = function () {
            view.init(_dom);
            /** 数据初始化 */
            view.dataFun({
                list: dm.homeMenu
            })

            /** 主菜单功能点击 */
            view.on("menubtn", function (args) {
                var iconObj = dm.searchPage(args.name);
                iconObj[0].step();
            })

            /** 更多功能 */
            view.on("menuMore", function (args) {
                dm.showModule("GNCD");;
            })
        }

        /** 判断是否已加载菜单  当前未动态化 */
        if (dm.homeMenu.length == 0) {
            logic.loadMenu(function () {
                showView();
            })
        }
        else {
            showView();
        }
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    /** 初次激活菜单页 */
    loadMenu() {

        /** 向后台请求菜单数据 */
        logic.getFunctionOpenPermissionFunCcco(function () {
            dm.showModule("ZCD");
        })
    },

    /** 向后台请求菜单数据 */
    getFunctionOpenPermissionFunCcco(callback) {
        var that = this
        // /** 向后台请求菜单数据 */

        // _dmApi.getFunctionOpenPermissionFun(function (res) {
        //     if (res.code == 0) {
        //         var data = res.data
        //         /** 主菜单 */
        //         var menu = []

        //         /** 更多菜单 */
        //         var submenu = []

        //         /** 主持人额外显示菜单 */
        //         var hoster = []

        //         /** 底部菜单栏 */
        //         var bottomMenu = []

        //         /** 处理传过来的菜单数据 转成页面要求使用的数据 */
        //         var disposeMenu = function (data) {
        //             var menuData = []
        //             if (data.length != 0) {
        //                 for (var i = 0; i < data.length; i++) {
        //                     if (data[i].mIdentity == "QHYT") {
        //                         if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "topic") {
        //                             menuData.push(data[i].mIdentity)
        //                         }
        //                     } else {
        //                         menuData.push(data[i].mIdentity)
        //                     }
        //                 }
        //             }
        //             return menuData
        //         };

        //         for (var i = 0; i < data.length; i++) {
        //             /** 主持人控制 */
        //             if (data[i].mNo == "emcee_control") {
        //                 hoster = disposeMenu(data[i].permissions)
        //                 /** 客户端 */
        //             } else if (data[i].mNo == "Client") {
        //                 submenu = disposeMenu(data[i].permissions)
        //                 /** 客户端主页面 */
        //             } else if (data[i].mNo == "Client_home") {
        //                 menu = disposeMenu(data[i].permissions)
        //                 /** 客户端任务栏所属模块 */
        //             } else {
        //                 bottomMenu = disposeMenu(data[i].permissions)
        //             }
        //         }

        //         // console.log(menu, submenu, hoster, bottomMenu) 

        //     }
        // })

        if (callback) {
            callback();
        }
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
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
        /** 实时时间更新 */
        _dmTool.timeStatus.on("timeChange", function (_time) {
            var time = _time.time;
            if ($("#menuDiv").length) {
                $("#menuDiv .menuDivMainTimeH").html(time[4] + ":" + time[5]);
                $("#menuDiv .menuDivMainTimeD").html(time[0] + "/" + time[1] + "/" + time[2] + " " + time[3]);
            }
        })
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;