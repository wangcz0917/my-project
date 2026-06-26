/** 设备管控页面 */
let _dmWebsocket, _dmStore, _dmTool, _dmClient;

// 管控详情
import mdmDetail from './components/detail/main.js';

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "设备管控",
        /** 模块标识 */
        nickTitle: "XHKZ",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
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
    self: "#mdmDiv",
    /** 数据 */
    state: {
        mdmList: []
    },
    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html(`
                <div id='mdmDiv'>
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>`+ i18next.t("返回") + `</span>
                        </div>
                    </div>
                    <div class="mdmDivMain subPageBg">
                        <div class="mdmDivMainBox">
                            <div class="mdmDivMainBoxTag">
                                <i></i>
                                <span>`+ i18next.t("设备管控") + `</span>
                            </div>
                            <div class="mdmDivMainBoxLi"></div>
                        </div>
                    </div>
                </div>`);
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {

        this.state.mdmList = obj.mdmList;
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

    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;
        var controlHtml = "";
        if (that.state.mdmList.length > 0) {
            for (var i = 0; i < that.state.mdmList.length; i++) {
                var _item = that.state.mdmList[i];
                controlHtml += `
                    <li data-title="` + _item.collectName + `" data-collectId='` + _item.collectId + `'>
                        <div class="mdmTitle">` + _item.collectName + `</div>
                        <div class="mdmTxt">`+ i18next.t("点击查看具体管控详情") + `</div>
                        <div class="mdmBtn ` + (_item.isActive ? 'active' : '') + `">` + (_item.isActive ? i18next.t('关闭') : i18next.t('开启')) + `</div>
                    </li>
                `
            }
        }
        else {
            controlHtml = `<div class='noList notStyle'><div class="nullStyle1"><label>暂无数据</label></div></div>`
        }
        $(that.self + " .mdmDivMainBoxLi").html(controlHtml);
        that.eventFun();

        /** 显示效果处理 */
        var tT = $(that.self).find(".mdmDivMain");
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

        // 管控详情
        $(that.self).find(".mdmDivMainBoxLi li").each(function (index) {
            $(this).unbind().bind("click", $.debounce(dm.clickDelay, function (event) {
                var _this = this;
                if (!$(event.target).closest('.mdmBtn').length) {
                    var _collectId = $(_this).attr("data-collectId");
                    var nowMdmGroup = that.state.mdmList.find((item) => {
                        return item.collectId == _collectId;
                    })

                    mdmDetail.show(nowMdmGroup);
                }
            }))
        })

        /** 管控组 */
        clickFun(".mdmDivMainBoxLi li .mdmBtn", function (_this) {
            var _collectId = $(_this).parent().attr("data-collectId");
            var _title = $(_this).parent().attr("data-title");
            if ($(_this).hasClass("active")) {
                _dmTool.alertBox.show({
                    type: "info",
                    txt: i18next.t("确认关闭管控：" + _title),
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "default",
                        fun: function () {

                            _dmStore.meeting.nowmeeting.setUsedMdmGroup({
                                collectId: _collectId,
                                active: false
                            }).then(() => {

                                _dmStore.login.mdmSet().then((_mdmConfig) => {
                                    if (_mdmConfig) {
                                        socket.send.setMdm(_mdmConfig);
                                    }
                                    else {
                                        _dmClient.set.hemSettingReset();
                                        socket.send.setMdmReset();
                                    }
                                    logic.updatePage();
                                })
                            })
                        }
                    }],
                    isClose: true
                });
            }
            else {
                _dmTool.alertBox.show({
                    type: "warning",
                    txt: i18next.t("确认开启管控：") + _title,
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "warning",
                        fun: function () {

                            _dmStore.meeting.nowmeeting.setUsedMdmGroup({
                                collectId: _collectId,
                                active: true
                            }).then(() => {

                                _dmStore.login.mdmSet().then((_mdmConfig) => {
                                    if (_mdmConfig) {
                                        socket.send.setMdm(_mdmConfig);
                                    }
                                    else {
                                        _dmClient.set.hemSettingReset();
                                        socket.send.setMdmReset();
                                    }
                                    logic.updatePage();
                                })
                            })
                        }
                    }],
                    isClose: true
                });
            }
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

        view.init(_dom);

        logic.updatePage();

    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },
    // 更新页面
    updatePage() {
        return _dmStore.meeting.nowmeeting.getMdmGroup().then((_data) => {

            var mdmList = [];
            if (_data && _data.data && _data.data.length > 0) {
                mdmList = _data.data;
            }

            /** 数据初始化 */
            view.dataFun({
                mdmList: mdmList
            });

            /** 返回 */
            view.on("reback", function (args) {
                dm.backPageFun();
            })
        })
    }
};

/** 模块通信 */
const socket = {
    listen: function () {
        // 设置MDM管控
        _dmWebsocket.on("nodeControl", function (_wsData) {

            // 在线访问模式下，不支持
            if (!dm.isWebBrowse) {

                switch (_wsData.data.type) {
                    // 重置mdm
                    case "mdmReset":
                        _dmClient.set.hemSettingReset();
                        _dmTool.tip.show("关闭设备管控");
                        break;
                    // 设置MDM管控
                    case "mdmSet":
                        if (_wsData.data.data) {
                            // 主持控制，有发送内容时
                            _dmClient.set.hemSettingFlag(_wsData.data.data, true);
                        }
                        else {
                            // 后台控制无内容时
                            _dmStore.login.mdmSet();
                        }
                        _dmTool.tip.show("开启设备管控");
                        break;

                    case "delMdm":
                        _dmClient.set.hemSettingReset();
                        break;

                    case "addMdm":

                        break;
                }
            }

            if (dm.uiPageUrl.length != 0) {
                if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "XHKZ") {
                    logic.updatePage();

                    if (_wsData.data.type == "delMdm" || _wsData.data.type == "addMdm") {
                        _dmTool.tip.show("管控列表刷新");
                    }
                }
            }
        })
    },
    send: {
        // 设置设备管控
        setMdm: function (_config) {
            var sendData = {
                type: "mdmSet",
                data: _config
            };
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("nodeControl", encodeURI(JSON.stringify(sendData)), null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
        },
        // 重置管控状态 无设置
        setMdmReset: function () {
            var sendData = { type: "mdmReset" };
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("nodeControl", encodeURI(JSON.stringify(sendData)), null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3, 4], "Allow");
        }
    }
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmWebsocket = objectArg.dmWebsocket;
        _dmStore = objectArg.dmStore;
        _dmTool = objectArg.dmTool;
        _dmClient = objectArg.dmClient;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;