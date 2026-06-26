/** 任务栏 */
let _dmTool, _dmStore, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
var state = {
    /** 任务栏显示方式，是否为任务条，还是按钮 */
    isBar: true,
    /** 文件同时打开最大限制 */
    fileMax: 4,
    /** 容器标识 */
    self: "#taskBar",
    // 记录是否已经被初始化
    initStatus: false
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#taskBar",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {
        /** 任务栏显示方式，是否为任务条，还是按钮 */
        isBar: false,
        /** 任务栏的显示状态 */
        status: false,
        /** 快捷菜单 */
        icon: [],
        /** 默认显示功能菜单 */
        iconOther: [],
        /** 最大支持主动打开数 */
        fileMax: 0,
        /** 历史中打开过的文件列表,是否选中active */
        fileList: [
            // 文件id，标题，格式，文件id_用户id，是否当前显示文件
            // { id: 1, txt: "标题这是个测试标题这是个测试标题这是个测试标题这是个测试", ext: "ppt", fuid: "0", active: false },
            // { id: 2, txt: "标题这是个测试", ext: "pdf", fuid: "0", active: true },
        ],
        /** 是否显示用户确认后的菜单 */
        iconStatus: false,
        /** 是否打开多文档模式 */
        morefileStatus: false,
    },

    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append(`
                <div id="taskBar">
                    
                    <div id="taskBarLogo"></div>
                    
                    <div id="taskBarMenu" style="display:none"><i></i></div>

                    <div id="taskBarSearch" style="display:none"><i>`+ i18next.t("菜单") + `</i></div>
                
                    <div id="taskBarFile">
                        <div id="taskBarFileBtn"><i></i><span>`+ i18next.t("文件打开") + `</span></div>
                        <div id="taskBarFileList" data-txt="`+ i18next.t("文件查看") + `"></div>
                    </div>

                    <div id="taskBarQuick"></div>
                    
                    <!-- 时间 -->
                    <div id="taskBarTime">
                        <span>-</span>
                    </div>
                
                    <!-- 桌面 -->
                    <div id="taskBarPc">
                        <span></span>
                    </div>
                </div>`);
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        this.init(this.pSelf);

        $(this.self).addClass("active");

        this.state.isBar = obj.isBar;
        this.state.icon = obj.icon;
        this.state.iconOther = obj.iconOther;
        this.state.fileMax = obj.fileMax;

        this.domFun();
    },
    /** 数据可视化 */
    domFun: function () {
        // 文件列表
        if (this.state.fileList.length > 0) {
            var fileStr = "<div>";
            for (var i = 0; i < this.state.fileList.length; i++) {
                var item = this.state.fileList[i];
                fileStr += `
                    <li class="fileLi ` + (item.active ? 'active' : '') + `" data-id="` + item.id + `" data-userfile-id="` + item.fuid + `">
                        <span class="fileExt `+ item.ext + `"></span>
                        <span class="fileTxt">
                            <span>` + item.txt + `</span>
                        </span>
                    </li>`
            }
            fileStr += "</div>";
            // fileStr += `<label class="fileMoreShow ` + (this.state.fileList.length > 0 ? "active" : "") + `" for="doubleFileCheckBox">
            // 双文档：
            // <input class="tgl tgl-skewed" id="doubleFileCheckBox" type="checkbox" checked="` + (this.state.morefileStatus && this.state.fileList.length > 0 ? 'true' : 'false') + `" />
            //     <i class="tgl-btn" data-tg-off="OFF" data-tg-on="ON"></i>
            // </label>`
            $("#taskBarFileList").html(fileStr);
        }
        else {
            $("#taskBarFileList").html('');
        }

        // 记录原图标状态
        var iconClass = [];
        $("#taskBarQuick>li").each((index, item) => {
            if ($(item).hasClass("differ")) {
                iconClass.push($(item).attr("data-icon"))
            }
        });

        var iconStr = "";
        for (var i = 0; i < this.state.iconOther.length; i++) {
            iconStr += `<li data-icon='` + this.state.iconOther[i] + `'><span class="icon` + this.state.iconOther[i] + `"></span></li>`;
        }
        for (var i = 0; i < this.state.icon.length; i++) {
            if (this.state.iconStatus) {
                iconStr += `<li data-icon='` + this.state.icon[i] + `'><span class="icon` + this.state.icon[i] + `"></span></li>`;
            }
        }
        $("#taskBarQuick").html(iconStr);
        // 还原状态
        iconClass.forEach((item) => {
            $("#taskBarQuick>li[data-icon='" + item + "']").addClass("differ");
        })

        // 展现形式
        var menuDom = $("#taskBarSearch");
        if (this.state.isBar) {
            // 原来是按钮形式时
            if ($("#taskBar").hasClass("barStyle")) {
                if (menuDom.position().top > 10) {
                    menuDom.attr("data-top", menuDom.position().top).attr("data-left", menuDom.position().left);
                }
            }
            $("#taskBar").removeClass("btnStyle").addClass("barStyle");

            menuDom.removeClass("show").css({ "top": "0", "left": "0" });
            $(this.self).find("#taskBarFileBtn").hide();
            $(this.self).find("#taskBarFile").show();
            /** 任务栏文件列表变更 */
            if (this.state.fileList.length > 0) {
                /** 有文件时，隐藏logo */
                $(this.self).addClass("noLogo");
            } else {
                /** 无文件时，显示logo */
                $(this.self).removeClass("noLogo");
                this.state.morefileStatus = false;
            }

            // 在线模式访问时,不显示最小化按钮
            if (dm.isWebBrowse && !dm.isDemo) {
                $(this.self).find("#taskBarPc").hide();
            }
        }
        else {
            $("#taskBar").removeClass("barStyle").addClass("btnStyle");
            menuDom.removeClass("show");

            $(this.self).find("#taskBarFileBtn").show();
            if (this.state.fileList.length > 0) {
                /** 显示文件按钮 */
                $(this.self).find("#taskBarFile").show();
            }
            else {
                /** 显示文件按钮 */
                $(this.self).find("#taskBarFile").hide();
            }

            var topN = menuDom.attr("data-top") > 0 ? (menuDom.attr("data-top") + 'px') : '50%';
            var leftN = menuDom.attr("data-left") > 0 ? (menuDom.attr("data-left") + 'px') : '1rem';
            menuDom.addClass("show").css({ "top": topN, "left": leftN });
        }

        this.eventFun();
    },

    /** 修改展现方式 */
    changeBarStyle: function (e) {
        if (this.state.isBar != e) {
            this.state.isBar = e;
            // 更新全局logo动画状态
            if (e) {
                $(".logoShow").addClass("logoHide").removeClass("logoShow");
            }
            else {
                $(".logoHide").addClass("logoShow").removeClass("logoHide");
            }
            this.domFun();
        }
    },

    /** 文件列表数据更新 刷新文件在任务栏的选中状态 */
    refreshFile: function (_fileList) {

        this.state.fileList = _fileList;

        if (!this.state.isBar) {
            $(this.self).find("#taskBarFile").show();
            if (this.state.fileList.length > 0) {
                /** 显示文件按钮 */
                $(this.self).find("#taskBarFile").show();
            }
            else {
                /** 显示文件按钮 */
                $(this.self).find("#taskBarFile").hide();
            }
        }
        else {
            $(this.self).find("#taskBarFileBtn").hide();
            $(this.self).find("#taskBarFile").show();
        }

        this.domFun();
    },

    /**
     * 更新状态及状态重置
     * @param {*} obj = {
     * status：是否显示任务栏
     * allClear：是否清除所有图标，只显示logo
     * menu:是否显示菜单、搜索按钮
     * icon：图标集合
     * fileList:已打开的文件集合
     * }
     * @returns 
     */
    refresh: function (obj) {

        /** 页面中尚未生成 */
        if ($('#taskBar').html() == "") return false;

        /** 是否显示任务栏 */
        if (obj.status) {
            this.showToorFun(true);
        } else {
            this.showToorFun(false);

            /** 同时隐藏提示消息 */
            _dmTool.news.hide();
        }
        /** 是否只显示logo */
        if (obj.allClear) {
            $(this.self).children("div").hide();
        } else {
            $(this.self).children("div").show();

            /** 刷新状态，是否显示总菜单 */
            if (obj.menu) {
                $(this.self).find("#taskBarMenu").show();
                // 是否显示搜索栏，默认与菜单一样，排除手动打开的情况
                dm.getModule("LIB").then((moduleObj) => {
                    if (!moduleObj) return;
                    if (moduleObj.status) {
                        $(this.self).find("#taskBarSearch").hide();
                    }
                    else {
                        $(this.self).find("#taskBarSearch").show();
                    }
                })
            } else {
                $(this.self).find("#taskBarMenu").hide();
                $(this.self).find("#taskBarSearch").hide();

                // 清除移动的位置
                var menuDom = $(this.self).find("#taskBarSearch");
                menuDom.removeAttr("data-top").removeAttr("data-left");
            }
        }

        /** 刷新状态，是否显示总菜单||固定菜单 */
        if (this.state.iconStatus != obj.icon) {
            this.state.iconStatus = obj.icon;
        }

        /** 文件打开按钮 刷新状态 */
        if (!this.state.isBar) {
            $(this.self).find("#taskBarFileBtn").show();
            if (this.state.fileList.length > 0) {
                /** 显示文件按钮 */
                $(this.self).find("#taskBarFile").show();
            }
            else {
                /** 显示文件按钮 */
                $(this.self).find("#taskBarFile").hide();
            }
        }
        else {
            $(this.self).find("#taskBarFileBtn").hide();
            $(this.self).find("#taskBarFile").show();
        }
        this.fileStatus(obj.fileList);

        this.domFun();
    },

    /** 刷新文件在任务栏的状态 */
    fileStatus: function (fList) {
        var fList = fList || [];
        var that = this;
        $(this.self).find("li.fileLi").each(function (index) {
            var fid = $(this).attr("data-id");
            var fStatus = false;
            for (var i = 0; i < fList.length; i++) {
                if (fList[i].state.fileObj.id == fid) {
                    fStatus = true;
                }
            }
            if (fStatus) {
                $(this).addClass("active");
            } else {
                $(this).removeClass("active");
            }
        });
    },

    /** 是否显示任务栏 */
    showToorFun: function (e, callback) {
        if (e) {
            $(this.self).addClass("active");
            this.state.status = true;
        } else {
            $(this.self).removeClass("active");
            this.state.status = false;
        }
    },

    /** 是否选中主菜单 */
    showMenuFun: function (e) {
        if (e) {
            /** 打开菜单 */
            $(this.self).find("#taskBarMenu").addClass("active");
        } else {
            /** 关闭菜单 */
            $(this.self).find("#taskBarMenu").removeClass("active");
        }
    },
    /** 点击搜索框 关闭显示按钮 */
    showSearchFun: function (e) {
        if (e) {
            $(this.self).find("#taskBarSearch").show();
        }
        else {
            $(this.self).find("#taskBarSearch").hide();
        }
    },

    /** 刷新右下角菜单状态 */
    iconStatus: function (n, t) {
        if ($(this.self)) {
            if (t) {
                $(this.self).find("li[data-icon='" + n + "']").addClass("differ");
            } else {
                $(this.self).find("li[data-icon='" + n + "']").removeClass("differ");
            }
        }
    },

    /** 绑定事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }

        /** 菜单 */
        clickFun("#taskBarMenu", function (_this) {
            var statusT = $(_this).hasClass("active");
            that.trigger("openMenuClick", {
                status: statusT ? false : true
            })
        });

        /** 菜单 */
        var dragStatus = false;
        var dragSet = null;
        var searchBtn = $("#taskBarSearch");
        searchBtn.unbind("click touchend").bind("click touchend", $.debounce(dm.clickDelay, function () {
            if (!dragStatus) {
                var differT = searchBtn.hasClass("differ");
                that.trigger("openSearchClick", {
                    newStatus: differT ? true : false
                })
            }
        }))

        /** 绑定拖动 */
        try { searchBtn.draggable("destroy"); } catch (e) { }
        if (!this.state.isBar) {
            searchBtn.draggable({
                containment: [20, 80, $(window).width() - 80, $(window).height() - 80],
                start: function (event, ui) {
                    clearTimeout(dragSet);
                    dragStatus = false;
                },
                drag: function (event, ui) {
                    // 移动位置超过指定大小，认定为移动
                    if (Math.abs(ui.originalPosition.top - ui.offset.top) > 30 || Math.abs(ui.originalPosition.left - ui.offset.left) > 30) {
                        dragStatus = true;
                    }
                },
                stop: function (event, ui) {
                    event.stopPropagation();

                    // 记录移动的位置
                    var menuDom = $(that.self).find("#taskBarSearch");
                    menuDom.attr("data-top", menuDom.position().top).attr("data-left", menuDom.position().left);

                    // 判断是否要主动触发点击
                    if (dragStatus) {
                        clearTimeout(dragSet);
                        dragSet = setTimeout(function () {
                            dragStatus = false;
                        }, 500);
                    }
                    else {
                        searchBtn.click();
                    }
                },
            })
        }

        /** 切换文件 */
        if (this.state.isBar) {
            /** 点击任务栏文件标签 */
            clickFun("li.fileLi", function (_this) {
                var fuid = $(_this).attr("data-userfile-id");
                var fStatus = $(_this).hasClass("active");
                that.trigger("fileClick", {
                    fuid: fuid,
                    fStatus: fStatus
                })
            });
        }
        else {
            clickFun("li.fileLi", function (_this) {
                var fuid = $(_this).attr("data-userfile-id");
                var fStatus = $(_this).hasClass("active");
                that.trigger("fileClick", {
                    fuid: fuid,
                    fStatus: fStatus
                })
            });
        }

        /** 双文档切换开关 */
        $(that.self).find("#doubleFileCheckBox").unbind().bind("change", function () {
            var statusT = $(that.self).find("#doubleFileCheckBox").is(':checked');
            that.state.morefileStatus = statusT;
        })

        /** 点击快捷功能菜单 */
        clickFun("#taskBarQuick li", function (_this) {
            var posT = $(_this).attr("data-icon");
            that.trigger("menuClick", {
                icon: posT
            })
        });

        /** 日期时间 */
        clickFun("#taskBarTime", function (event) {
            try {
                var e = window.event || event;
                if (e.stopPropagation) {
                    e.stopPropagation();
                } else {
                    e.cancelBubble = true;
                }
                that.trigger("timeClick", {})
            } catch (e) { }
        });

        /** 桌面 */
        clickFun("#taskBarPc", function () {
            that.trigger("minClick", {})
        });
    }
};

/** 模块业务 */
const logic = {
    /**
     * 显示任务栏
     */
    show() {
        
        // 是否初始化过
        if (state.initStatus) return;
        state.initStatus = true;

        /** 初始化功能 */
        view.dataFun({
            /** 任务栏显示方式 */
            isBar: state.isBar,
            /** 快捷菜单 */
            icon: dm.taskbarMenu,
            /** 默认显示功能菜单 */
            iconOther: dm.taskbarOtherMenu,
            /** 默认显示功能菜单 */
            fileMax: state.fileMax,
        })

        /** 点击主菜单 */
        view.on("openMenuClick", function (args) {
            /** 打开 */
            if (args.status) {
                /** 显示所有菜单 */
                dm.getModule("GNCD").then((moduleObj) => {
                    if (!moduleObj) return;
                    moduleObj.allMenu = true;
                })
                /** 显示页面 */
                dm.showModule("GNCD");
                /** 更新任务栏选中状态 */
                view.showMenuFun(true);
            }
            /** 关闭 */
            else {
                dm.getModule("GNCD").then((moduleObj) => {
                    if (!moduleObj) return;
                    moduleObj.closeSubmenu();
                })
            }
        })
        /** 搜索点击 */
        view.on("openSearchClick", function (args) {
            /** 任务栏为按钮时，有消息时 */
            if (args.newStatus && !state.isBar) {
                _dmTool.tipInfo.show("info", i18next.t("打开最近一条消息窗口,待处理"));
                /** 任务栏状态变更 */
                logic.iconStatusFun("", false);
            } else {
                // 隐藏按钮
                view.showSearchFun(false);
                dm.showModule("LIB", {
                    callback: function () {
                        // 显示按钮
                        view.showSearchFun(true);
                    }
                });
            }
        })

        /** 文件点击 */
        view.on("fileClick", function (args) {
            _dmStore.file.taskBarFileClickFun(args.fuid);
        })

        /** 点击快捷功能菜单 */
        view.on("menuClick", function (args) {
            var iconObj = dm.searchPage(args.icon);
            if (iconObj) {
                iconObj[0].step();
            }
        })

        /** 点击时间 */
        view.on("timeClick", function (args) {
            _dmTool.calendar.show();
        })

        /** 最小化 */
        view.on("minClick", function (args) {
            _dmTool.alertBox.show({
                type: "info",
                txt: i18next.t("确认要最小化至桌面吗？"),
                btn: [{
                    t: "取消"
                },
                {
                    t: "确认",
                    style: "default",
                    fun: function () {
                        _dmTool.tip.show("最小化至桌面");
                        _dmClient.set.minApp();
                    }
                }],
                isClose: true
            });
        })
    },
    /** 页面切换，原始状态更新 */
    refresh: function (obj) {
        if (view) {
            view.refresh(obj);
        }
    },
    /** 更新任务栏文件记录 */
    refreshFile: function (_fileList) {
        view.refreshFile(_fileList)
    },
    // 更新搜索框 是否显示按钮
    refreshShowSearchFun: function (e) {
        if (view) {
            if (e) {
                view.showSearchFun(true);
            } else {
                view.showSearchFun(false);
            }
        }

    },
    /** 是否显示任务栏，文件最大化等情况下 */
    showFun: function (e) {
        if (view) {
            if (e) {
                view.showToorFun(true);
            } else {
                view.showToorFun(false);
            }
        }
    },
    /** 关闭主菜单显示 */
    hideMenuFun: function () {
        try {
            dm.getModule("GNCD").then((moduleObj) => {
                if (!moduleObj) return;
                moduleObj.allMenu = false;
            })
        } catch (e) { }
        /** 隐藏菜单 */
        try {
            dm.hideModule("GNCD");
        } catch (e) { }
        /** 重置任务栏按钮 */
        if (view) {
            view.showMenuFun(false);
        }
    },

    /** 刷新功能菜单状态 */
    iconStatusFun: function (n, t) {
        /** 任务栏为按钮时 */
        if (!state.isBar) {
            switch (n) {
                /** 网络状态 */
                case "LWZT":
                    if (t) {
                        // _dmTool.tip.show("网络已断开，当前处于离线模式");
                    }
                    view.iconStatus(n, t);
                    break;
                /** 呼叫服务 */
                case "HJFW":
                    if (t) {
                        _dmTool.tipInfo.show("info", i18next.t("您有新消息！"));
                    }
                    view.iconStatus(n, t);
                    break;
                /** 交流提示 */
                case "JLTS":
                    if (t) {
                        _dmTool.tipInfo.show("info", i18next.t("您有新消息！"));
                    }
                    view.iconStatus(n, t);
                    break;
                default:
                    view.iconStatus(n, t);
                    break;
            }
        } else {
            view.iconStatus(n, t);
        }
    },

    // 根据权限过滤图标
    updateIcon: function () {
        logic.show();
    }
};

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());

        dm.addPlugin().then((pluginObj) => {
            view.pSelf = pluginObj.dom;
            /** 实时时间更新 */
            _dmTool.timeStatus.on("timeChange", function (_time) {
                var time = _time.time;
                if ($("#taskBarTime>span").length) {
                    $("#taskBarTime>span").html(time[0] + "/" + time[1] + "/" + time[2] + " " + time[4] + ":" + time[5]);
                }
            })
        });
    });
})

export default Object.assign(state, logic);