/** 签到页面 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';
import { dmCanvas } from './js/signcanvas.js'

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "签到页面",
        /** 模块标识 */
        nickTitle: "HYQD",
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
    self: "#signDiv",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 手写对象 */
    canvasObj: null,
    /** 数据 */
    state: {
        /** 笔触颜色 */
        signColor: "#000"
    },
    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html(`
                <div id="signDiv">
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>`+ i18next.t("返回") + `</span>
                        </div>
                    </div>
                    <div class="signDivMain">
                        <div class="signDivMainDiv subPageBg">
                            <label class="signDivMainDivTag">
                                <i></i>
                                <span>`+ i18next.t("请在空白区域书写您的姓名") + `</span>
                            </label>
                            <div class="signDivMainBox">
                                <canvas class="signDivMainBoxCanvas"></canvas>
                                <img class="signDivMainImg" alt="" />
                            </div>
                            <div class="signBtn">
                                <li class="btnStyle2 returnBtn">
                                    <i></i>
                                    <span>`+ i18next.t("清除签名") + `</span>
                                </li>
                                <li class="btnStyle1 submitBtn">
                                    <i></i>
                                    <span>`+ i18next.t("确认签到") + `</span>
                                </li>
                                <li class="btnStyle2 anewBtn">
                                    <i></i>
                                    <span>`+ i18next.t("重新签到") + `</span>
                                </li>
                            </div>
                        </div>
                    </div>
                </div>`);
        }
    },
    /** 数据更新 */
    dataFun: function (obj) {
        var that = this
        that.state.signColor = obj.color;
        /** 判断是否已经签到 */
        if (obj.url && _dmApi.user.userIsSign) {
            that.getData(obj.url)
        }
        that.showFun();
    },
    /** 显示 */
    showFun: function () {

        var that = this;
        $(that.self).parent().addClass("active");

        this.domFun();
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).remove();
        }
    },

    /** 渲染获取的签到图片 */
    getData: function (data) {
        $(this.self).find(".signDivMainDivTag span").html(i18next.t("请查看您的签到信息！"))
        $(this.self).find(".signDivMainBoxCanvas").hide()
        $(this.self).find(".signDivMainImg").show().attr("src", dmRootPath.rootPath + data + '?' + Math.random())
        $(this.self).find(".signBtn .returnBtn,.signBtn .submitBtn").hide();
        $(this.self).find(".signBtn .anewBtn").css({ "display": "flex" });
    },

    /** 重新显示签到画板 */
    showCanvas: function () {
        $(this.self).find(".signDivMainDivTag span").html(i18next.t("请在空白区域书写您的姓名"))
        $(this.self).find(".signDivMainBoxCanvas").show()
        $(this.self).find(".signDivMainImg").hide()
        $(this.self).find(".signBtn .returnBtn,.signBtn .submitBtn").show();
        $(this.self).find(".signBtn .anewBtn").hide();

        /** 初始化对象 */
        this.canvasObj.init();
    },

    /** 数据可视化 */
    domFun: function () {

        var that = this

        var tT = $(that.self).find(".signDivMain");
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });


        /** 创建对象 */
        if (that.canvasObj) {
            that.canvasObj.clearsCanvasid();
            that.canvasObj = null;
        }
        that.canvasObj = new dmCanvas("signDivMainBoxCanvas");
        that.canvasObj.color = that.state.signColor;
        /** 设置画板宽高 加延迟防止canva获取到的高度不对 */
        setTimeout(() => {
            that.canvasObj.reSize("signDivMainBox");
        },300);
        /** 按钮点击事件赋予 */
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
        }

        /** 重置 */
        clickFun(".returnBtn", function () {
            that.canvasObj.clearsCanvasid();
            _dmTool.tip.show("签名已重置");
        })

        /** 重新签到 */
        clickFun(".anewBtn", function () {
            that.canvasObj.clearsCanvasid();
            that.showCanvas();
        })

        /** 保存 */
        clickFun(".submitBtn", function () {
            if (!that.canvasObj.isDraw) {
                _dmTool.tip.show("请先手写签名");
            } else {
                /** 画板数据 */
                var imgbase64 = that.canvasObj.getCanvasImg();
                that.trigger("saveClick", {
                    imgbase64: "data:image/png;base64," + imgbase64
                });
            }
        })

        /** 返回 */
        clickFun(".topBarBack", function () {
            that.trigger("reback", {});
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
        var cT = "#2DD2FC";
        if (dm.sysTheme == "red") {
            cT = "#000";
        }
        if (_dmStore.user.userList && _dmStore.user.userList.length > 0) {
            // 重新获取人员信息
            _dmStore.user.getMeetUserSCcco(function () {
                _dmStore.user.userList.map((item)=>{
                    if (item.id == _dmApi.user.id) {
                        _dmApi.user.signPath = item.signPath;
                        _dmApi.user.signTime = item.signTime;
                        _dmApi.user.userIsSign = item.userIsSign;
                    }
                })
                 /** 判断是否已经签到 */
                view.dataFun({ color: cT, sign: _dmApi.user.userIsSign, url: _dmApi.user.signPath });
            })
        }

        /** 返回 */
        view.on("reback", function (args) {
            dm.backPageFun();
        })
        /** 保存 */
        view.on("saveClick", function (args) {
            /** 提交签到信息 */
            logic.handwritingSignSeverFunCcco(args.imgbase64);
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    /** 人员签到手写类型提交接口 */
    handwritingSignSeverFunCcco(_drawData) {

        // 判断是否是进行中会议，是否可以请求接口
        if (dm.getIsProgressMeeting(true)) {
            return false
        }

        if (!dm.isOnline) {
            _dmTool.tip.show("处于离线模式，不可用！");
            return;
        }

        /** 提交签到信息 */
        _dmApi.user.setUserSign(_dmStore.meeting.nowmeeting.id, _drawData).then((_res) => {
            if (_res.code == 0 && _res.data) {
                /** 设置当前人员以签到 */
                _dmApi.user.userIsSign = true;
                _dmTool.tip.show("已成功签到！");
                
                /** 完成签到通知大屏的签到统计页面渲染内容 1是签到成功 2是未签到 3是请假 */
                var params = {}
                params.userId = _dmApi.user.id
                params.type = 1

                // 进行记录日志
                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.other,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "人员签到",
                    "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议签到",
                    "sourceModule": "MENU-HYQD",
                })

                // socket.send.notifyBigScreen(params)
                // 重新获取人员信息
                _dmStore.user.getMeetUserSCcco(function () {
                    for (var i = 0; i < _dmStore.user.userList.length; i++) {
                        if (_dmStore.user.userList[i].id == _dmApi.user.id) {
                            _dmApi.user.signPath = _dmStore.user.userList[i].signPath;
                            _dmApi.user.signTime = _dmStore.user.userList[i].signTime;
                            _dmApi.user.userIsSign = _dmStore.user.userList[i].userIsSign;
                        }
                    }

                    view.getData(_dmApi.user.signPath);
                })

            }
            else {
                _dmTool.tip.show(_res.msg);
            }
        })

    }
};

/** 模块通信 */
const socket = {
    listen: function () { },
    send: {
        /** 完成签到通知大屏的签到统计页面渲染内容 */
        notifyBigScreen: function (data) {
            /** 大屏 */
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("signChanges", data, null, _dmStore.meeting.nowmeeting.id, null, null, [4], 'Allow');
        }
    }
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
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