/** 预开始页面 */
let _dmApi, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "欢迎页面",
        /** 模块标识 */
        nickTitle: "HYY",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: false,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.mask
    },
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#readyDiv",
    /** 数据 */
    state: {
        /** 会议名 */
        title: "-",
        /** 开会时间 */
        time: "-",
        /** 地址 */
        roomName: ""
    },

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html(`
                <div id="readyDiv">
                    <div class="topBtn">
                    </div>
                    <div id="readyDivMain"></div>
                
                    <div id="readyDivBottom">
                        <span id="readyDivBottomDate"></span>
                        <span id="readyDivBottomCompany"></span>
                    </div>
                </div>`);
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        this.state.title = obj.title;
        this.state.time = obj.time;
        this.state.roomName = obj.roomName;

        /** 根据配置的参数来显示隐藏 退出到账号登录按钮 */
        if (dm.sysParam.secondaryValidation == "0") {
            $(this.self).find(".topBarBack.topLogin").hide();
        } else {
            $(this.self).find(".topBarBack.topLogin").show();
        }

        this.showFun();
        this.eventFun();
    },
    /** 数据显示 */
    showFun: function () {
        $(this.self).parent().addClass("active");

        var tT = $(this.self);
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });

        this.domFun();
    },
    // 隐藏
    hideFun: function () { },
    /** 数据可视化 */
    domFun: function () {
        _dmTool.splitWord.format(this.state.title, $("#readyDivMain")[0]);
        if (this.state.title.length > 45) {
            $("#readyDivMain").css({ "font-size": "3.2rem" });
        }
        $(this.self).find("#readyDivBottomDate").html(this.state.time);
        if (this.state.roomName) {
            $(this.self).find("#readyDivBottomCompany").html(this.state.roomName);
        }
        else {
            $(this.self).find("#readyDivBottomCompany").hide();
        }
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

        /** 点击全局 */
        clickFun("#readyDivMain,#readyDivBottom", function (e) {
            that.trigger("into", {});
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


        // 遍历会议，查找会议室名称
        var meetingItem = _dmStore.meeting.nowmeeting;
        var roomNameStr = "";
        meetingItem.roomNos.forEach(roomItem => {
            _dmApi.config.rooms.forEach(configRoomItem => {
                if (roomItem == configRoomItem.roomNo) {
                    if (roomNameStr != "") {
                        roomNameStr += ",";
                    }
                    roomNameStr += configRoomItem.name;
                }
            })
        })

        view.init(_dom);

        let sreenTxt = _dmStore.meeting.nowmeeting.bigScreenWelcome || _dmStore.meeting.nowmeeting.meetingName;
        let dateStr = _dmTool.timeStatus.formatDate(_dmStore.meeting.nowmeeting.openTime, 8);
        let weekStr = _dmTool.timeStatus.formatDate(_dmStore.meeting.nowmeeting.openTime, 9);
        let openTimeStr = _dmTool.timeStatus.formatDate(_dmStore.meeting.nowmeeting.openTime, 3);
        let closeTimeStr = _dmTool.timeStatus.formatDate(_dmStore.meeting.nowmeeting.closeTime, 3);
        /** 数据初始化 */
        view.dataFun({
            // 默认显示欢迎词，无欢迎词显示会议名称
            title: sreenTxt,
            time: dateStr + " " + weekStr + " " + openTimeStr + "-" + closeTimeStr,
            roomName: roomNameStr
        })

        /** 点击全局 */
        view.on("into", function (args) {
            /** 只有主持人才可以退出休会状态 */
            if (_dmStore.user.isHost) {
                _dmTool.alertBox.show({
                    type: "info",
                    txt: i18next.t("可临时入会（其他终端无影响）或取消欢迎页（所有终端将取消欢迎页）"),
                    btn: [{
                        t: "临时进入",
                        style: "default",
                        fun: function () {
                            dm.backPageFun();
                        }
                    }, {
                        t: "取消欢迎页",
                        style: "warning",
                        fun: function () {
                            /** 控制他人取消欢迎页 */
                            dm.getModule("ZCKZ").then((moduleObj) => {
                                if (!moduleObj) return;

                                var sendData = {}
                                sendData.moduleName = "HYY"
                                sendData.user = _dmApi.user.id;
                                sendData.status = false;
                                moduleObj.send.sendFun(encodeURI(JSON.stringify(sendData)));

                                var _pageChangeObj = moduleObj.stepList.find((item) => { return item.moduleName == "HYY" });
                                _pageChangeObj.step();
                            })
                        }
                    }],
                    isClose: true
                });
            }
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