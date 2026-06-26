/** 头部功能栏 */
let _dmApi, _dmTool, _dmStore, _dmClient;
/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 顶部工具栏对应样式 */
    enum: {
        none: { name: "不显示", value: 0 },
        barTime: { name: "条-倒计时隐藏", value: 1 },
        line: { name: "线条", value: 2 },
        barShow: { name: "条-固定常显示", value: 3 },
        lineShow: { name: "线条-固定显示不倒计时", value: 4 },
    },
    // 是否有大屏
    hasBigscreen: true,
    // 是否有远程信号查看
    hasVideo: true,
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#topMenu",
    /** 数据 */
    state: {
        /** 显示类型 */
        type: "",
        /** 倒计时5秒 */
        setMenu: null,
        /** 倒计时进行中 */
        setMenuStatus: false,
        /** 延迟绑定事件 */
        setMenu2: null,
        /** 按钮激活状态 */
        btnActive: true,
        /** 当前用户 */
        nowuser: {},
    },

    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).append(`
                <div id="topMenu">
                    <div>
                        <li class="topMenuUser">
                            <label class="userAvatar">
                                <div></div>
                            </label>
                            <span>用户名</span>
                        </li>
                        <li class="topMenuShare">
                            <label></label>
                            <span>`+ i18next.t("同屏") + `</span>
                        </li>
                        <li class="topMenuShareBack highLight">
                            <label></label>
                            <span>`+ i18next.t("返回同屏") + `</span>
                        </li>
                        <li class="topMenuShareClose highLight">
                            <label></label>
                            <span>`+ i18next.t("取消同屏") + `</span>
                        </li>
                        <li class="topMenuScreen">
                            <label></label>
                            <span>`+ i18next.t("大屏") + `</span>
                        </li>
                        <li class="topMenuScreenClose highLight">
                            <label></label>
                            <span>`+ i18next.t("取消大屏") + `</span>
                        </li>
                        <li class="topMenuVideo">
                            <label></label>
                            <span>`+ i18next.t("远程信号") + `</span>
                        </li>
                    </div>
                </div>`);
        }
        /** 绑定默认事件 */
        this.defautlBtnStatus();
    },
    /** 页面回调 */
    dataFun: function (obj) {

        this.state.type = obj.type;
        this.state.nowuser = obj.nowuser;

        /** 去动画 */
        $(this.self).addClass("noAnimate");

        switch (this.state.type) {
            /** 不显示 */
            case state.enum.none.value:
                this.hideFun();
                break;
            /** 显示条 */
            case state.enum.barTime.value:
                this.showFun();
                break;
            /** 显示线 */
            case state.enum.line.value:
                this.showFun("line");
                break;
            /** 显示条,不隐藏 */
            case state.enum.barShow.value:
                this.showFun("show");
                break;
            /** 显示线,不倒计时 */
            case state.enum.lineShow.value:
                this.showFun("lineshow");
                break;
        }
    },

    /** 显示短消息 */
    showFun: function (t) {
        this.domFun(t);
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        $(this.self).removeClass("active");
    },

    /** 数据可视化 */
    domFun: function (type) {
        var that = this;
        $(that.self).addClass("active");
        // 用户头像、名字
        if (that.state.nowuser) {
            // 先重置 
            $(that.self).find(".topMenuUser label.userAvatar").css({ "background-image": "" });
            if (that.state.nowuser.avatarPath) {
                $(that.self).find(".topMenuUser label.userAvatar").css({ "background-image": "url(" + dm.userImg(that.state.nowuser.avatarPath) + ")" });
            } else {
                $(that.self).find(".topMenuUser label.userAvatar").addClass(that.state.nowuser.userSex == dm.sysEnum.userSex.woman.value ? "woman" : "");
            }

            // // 获取最后一个"（"的位置
            // let lastIndex = that.state.nowuser.nickname.lastIndexOf("（");
            // // 分割字符串
            // let nickname = lastIndex != -1 
            // ? [that.state.nowuser.nickname.slice(0, lastIndex), that.state.nowuser.nickname.slice(lastIndex + 1)]
            // : [that.state.nowuser.nickname];
            
            // _dmApi.config.system.USER_LEVEL_CONFIG.levelConfigOptinosList.map((list)=>{
            //     if (that.state.nowuser.nickname.indexOf(list.optionName) != -1) {
            //         that.state.nowuser.nickname = nickname[0];
            //         that.state.nowuser.optionName = list.optionName;
            //     }
            // })
            console.log(that.state.nowuser)
            if (!that.state.nowuser.optionName) {
                $(that.self).find(".topMenuUser label.userAvatar div").hide();
            }
            $(that.self).find(".topMenuUser label.userAvatar div").html(that.state.nowuser.optionName);
            $(that.self).find(".topMenuUser span").html(that.state.nowuser.nickname);
        }
        if (type == "line") {
            that.setLineFun(type);
        }
        else if (type == "lineshow") {
            that.startSetTimeFun(1);
        }
        else {
            $(that.self).removeClass("lineStyle")
            that.setLineFun(type);
        }

        // 请求审批设置头像待审批红点
        logic.setApproveDotFun();

    },
    // 设置头像待审批红点
    setApproveDot: function () {
        var that = this;
        $(that.self).find(".topMenuUser label.userAvatar").removeClass("userAvatarActive");
        // 是否有待审批数据以及是通过账号密码登录的
        if (that.state.nowuser.isApprovalFlag && that.state.nowuser.loginType != _dmApi.config.enums.loginType.seating) {
            $(that.self).find(".topMenuUser label.userAvatar").addClass("userAvatarActive");
        }
    },

    /** 开始倒计时动画 */
    startSetTimeFun: function (_time) {
        var that = this;
        var _time = _time || 5000;
        clearTimeout(that.state.setMenu);
        if (!$(that.self).hasClass("lineStyle")) {
            that.state.setMenu = setTimeout(function () {
                that.state.setMenuStatus = false;
                that.state.btnActive = false;
                /** 加动画 */
                $(that.self).removeClass("noAnimate").addClass("lineStyle");
            }, _time);
        }

        $(that.self)
            .unbind()
            .bind("touchstart touchmove mousedown mousemove click", function () {
                // 当被视频协同时，没有单独查看不弹出菜单栏
                if (_dmStore.share.get.syn.status && _dmStore.share.get.syn.fType == _dmStore.file.FileEnum.Video && !_dmStore.share.get.syn.isSingle) {
                    return
                }

                /** 加动画 */
                $(this).removeClass("noAnimate lineStyle");
                clearTimeout(that.state.setMenu);

                clearTimeout(that.state.setMenu2);
                that.state.setMenu2 = setTimeout(function () {
                    that.state.btnActive = true;

                    that.startSetTimeFun();
                }, 250)
            })
            .bind("touchend mouseout mouseLeave", function () {
                that.startSetTimeFun();
            });
    },
    /** 倒计时隐藏 */
    setLineFun: function (t) {
        var that = this;
        /** 常显示 */
        if (t == "show") {
            clearTimeout(this.state.setMenu);
            that.state.setMenuStatus = false;
            that.state.btnActive = true;
            $(that.self).unbind();
        } else {
            /** 当前非线条状态时，并且未进行倒计时 */
            if (!$(that.self).hasClass("lineStyle") && !that.state.setMenuStatus) {
                that.state.setMenuStatus = true;
                that.startSetTimeFun();
            }
        }
    },
    /** 按钮状态 */
    btnStatus: function (_parp, _callback) {
        var that = this;
        /** btn：1远程，2同屏，3大屏，status:0默认，1开启，2禁用，3隐藏,time:是否倒计时（默认否） */
        var _parp = _parp || { btn: "", status: "", time: false };

        // 远程正常
        // _dmTool.topMenu.btnStatus({btn:"1",status:"default", time: true},function(){})
        // 同屏正常
        // _dmTool.topMenu.btnStatus({btn:"2",status:"default", time: true},function(){})
        // 上大屏正常
        // _dmTool.topMenu.btnStatus({btn:"3",status:"default", time: true},function(){})

        // 同屏开启后
        // _dmTool.topMenu.btnStatus({btn:"2",status:"active", time: true},function(){})
        // 大屏开启后
        // _dmTool.topMenu.btnStatus({btn:"3",status:"active", time: true},function(){})

        // 远程禁用
        // _dmTool.topMenu.btnStatus({btn:"1",status:"disable", time: false},function(){})
        // 同屏禁用
        // _dmTool.topMenu.btnStatus({btn:"2",status:"disable", time: false},function(){})
        // 大屏禁用
        // _dmTool.topMenu.btnStatus({btn:"3",status:"disable", time: false},function(){})

        // 远程隐藏
        // _dmTool.topMenu.btnStatus({btn:"1",status:"hide", time: false},function(){})
        // 同屏隐藏
        // _dmTool.topMenu.btnStatus({btn:"2",status:"hide", time: false},function(){})
        // 大屏隐藏
        // _dmTool.topMenu.btnStatus({btn:"3",status:"hide", time: false},function(){})

        /**
         * 被同屏
         * _dmTool.topMenu.btnStatus({btn:"2",status:"beshare", time: false},function(){})
         */
        var loadingFun = function (_obj, _time, _callback) {
            if (_time) {
                var numSet = function (obj, e) {
                    setTimeout(function () {
                        e--;
                        if (e > 0) {
                            numSet(obj, e);
                            $(obj).attr("data-num", e);
                        }
                        else {
                            $(obj).removeAttr("data-num").removeClass("time disable");
                            if (_callback) {
                                _callback();
                            }
                        }
                    }, 1000);
                }
                $(_obj).attr("data-num", "3").addClass("disable time");
                numSet(_obj, 3);
            }
            else {
                if (_callback) {
                    _callback();
                }
            }
        }

        switch (_parp.status) {
            /** 常规状态显示 */
            case "default":
                if (_parp.btn == "1") {
                    $(".topMenuVideo").removeClass("hide").removeClass("disable");
                    /** 远程信号 */
                    loadingFun(".topMenuVideo", _parp.time, function () { })
                }
                else if (_parp.btn == "2") {
                    $(".topMenuShareBack,.topMenuShareClose").addClass("hide");
                    $(".topMenuShare").removeClass("hide").removeClass("disable");
                    /** 同屏 */
                    loadingFun(".topMenuShare", _parp.time, function () { })
                }
                else if (_parp.btn == "3") {
                    $(".topMenuScreenClose").addClass("hide");
                    $(".topMenuScreen").removeClass("hide").removeClass("disable");
                    /** 大屏 */
                    loadingFun(".topMenuScreen", _parp.time, function () { })
                }
                break;

            /** 开启后激活 */
            case "active":
                if (_parp.btn == "1") {
                    /** 取消同屏 */
                    loadingFun(".topMenuVideo", _parp.time, function () { })
                }
                else if (_parp.btn == "2") {
                    $(".topMenuShareBack,.topMenuShare").addClass("hide");
                    $(".topMenuShareClose").removeClass("hide");
                    /** 取消同屏 */
                    loadingFun(".topMenuShareClose", _parp.time, function () { })
                }
                else if (_parp.btn == "3") {
                    $(".topMenuScreen").addClass("hide");
                    $(".topMenuScreenClose").removeClass("hide");
                    /** 取消大屏 */
                    loadingFun(".topMenuScreenClose", _parp.time, function () { })
                }
                break;

            /** 禁用后 */
            case "disable":
                if (_parp.btn == "1") {
                    $(".topMenuVideo").removeClass("hide")
                    loadingFun(".topMenuVideo", _parp.time, function () {
                        $(".topMenuVideo").addClass("disable");
                    })
                }
                else if (_parp.btn == "2") {
                    $(".topMenuShareBack,.topMenuShareClose").addClass("hide");
                    $(".topMenuShare").removeClass("hide")
                    loadingFun(".topMenuShare", _parp.time, function () {
                        $(".topMenuShare").addClass("disable");
                    })
                }
                else if (_parp.btn == "3") {
                    $(".topMenuScreenClose").addClass("hide");
                    $(".topMenuScreen").removeClass("hide")
                    loadingFun(".topMenuScreen", _parp.time, function () {
                        $(".topMenuScreen").addClass("disable");
                    })
                }
                break;

            /** 隐藏按钮 */
            case "hide":
                if (_parp.btn == "1") {
                    $(".topMenuVideo").addClass("hide");
                }
                else if (_parp.btn == "2") {
                    $(".topMenuShareBack,.topMenuShare,.topMenuShareClose").addClass("hide");
                }
                else if (_parp.btn == "3") {
                    $(".topMenuScreen,.topMenuScreenClose").addClass("hide");
                }
                break;

            /** 被同屏 */
            case "beshare":
                if (_parp.btn == "2") {
                    /** 返回同屏 */
                    $(".topMenuShare,.topMenuShareClose").addClass("hide");
                    $(".topMenuShareBack").removeClass("hide");
                    /** 返回同屏 */
                    loadingFun(".topMenuShareBack", _parp.time, function () { })
                }
                break;

        }
        if (_callback) {
            _callback();
        }
    },
    /** 默认按钮状态及事件绑定 */
    defautlBtnStatus: function () {
        $(".topMenuShareBack,.topMenuShareClose,.topMenuScreenClose").addClass("hide");
        $(".topMenuShare,.topMenuScreen,.topMenuVideo").removeClass("hide").removeClass("disable");
        this.eventFun();
    },

    // 设置菜单按钮是否显示
    setBtnRemove: function () {
        // 是否在上大屏 或者 是否开启了离线服务
        if (state.hasBigscreen || dm.isWebBrowse) {
            $(this.self).find(".topMenuScreen,.topMenuScreenClose").removeClass("remove");
        }
        else {
            $(this.self).find(".topMenuScreen,.topMenuScreenClose").addClass("remove");
        }
        // 是否在查看外部信号
        if (state.hasVideo) {
            $(this.self).find(".topMenuVideo").removeClass("remove");
        }
        else {
            $(this.self).find(".topMenuVideo").addClass("remove");
        }
        // 在线访问模式下，不显示同屏、外部信号按钮
        if (dm.isWebBrowse  && !dm.isDemo) {
            $(this.self).find(".topMenuShare").addClass("remove");
            $(this.self).find(".topMenuShareBack").addClass("remove");
            $(this.self).find(".topMenuShareClose").addClass("remove");
            $(this.self).find(".topMenuVideo").addClass("remove");
        }

        // 如果是openharmony系统，则不显示同屏
        if (_dmTool.equipmentType.sysTypeItem == "openHarmony") {
            $(this.self).find(".topMenuShare").addClass("remove");
        }
    },
    /** 事件绑定 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, _callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    if (that.state.btnActive) {
                        /** 被禁用 */
                        if ($(this).hasClass("disable")) {
                            _dmTool.tip.show("当前状态不可操作！");
                        } else {
                            if (_callback) {
                                _callback(this, index);
                            }
                        }
                    }
                }))
            })
        }

        /** 个人信息 */
        clickFun(".topMenuUser", function () {
            that.trigger("userClick", {})
        });
        /** 分享同屏 */
        clickFun(".topMenuShare", function () {
            that.trigger("same", {})
        });
        /** 返回同屏 */
        clickFun(".topMenuShareBack", function () {
            that.trigger("same", {})
        });
        /** 取消同屏 */
        clickFun(".topMenuShareClose", function () {
            that.trigger("same", {})
        });
        /** 投大屏 */
        clickFun(".topMenuScreen", function () {
            that.trigger("screen", {})
        });
        /** 取消大屏 */
        clickFun(".topMenuScreenClose", function () {
            that.trigger("screen", {})
        });
        /** 查看外接信号 */
        clickFun(".topMenuVideo", function () {
            that.trigger("video", {})
        });
    }

};

/** 模块业务 */
const logic = {
    /**
     * 显示 重置按钮样式
     */
    show(e) {

        /** 数据初始化 */
        view.dataFun({
            type: e,
            nowuser: _dmApi.user
        });

        /** 点击头像 */
        view.on("userClick", function (args) {
            // 有审批数据时以及是通过账号密码登录的
            if (_dmApi.user.isApprovalFlag && _dmApi.user.loginType != dm.sysEnum.loginType.seating) {
                dm.showModule("YHZX");
            } else {
                dm.showModule("YHXX", _dmApi.user);
            }
        });

        /** 同屏 返回同屏 结束同屏 */
        view.on("same", function () {
            _dmStore.share.sameScreen.checkBox();
        });
        /** 上大屏 结束上大屏 */
        view.on("screen", function () {
            _dmStore.share.sameBigScreen.checkBox();
        });
        /** 远程信号 */
        view.on("video", function () {
            _dmStore.share.signal.checkBox();
        })

    },
    /** 顶部栏按钮状态更新 */
    topMenuStatus() {
        var signalT = "default";
        var sameT = "default";
        var sreenT = "default";

        // 发起了同屏 或 上了大屏 或 发起了协同 不可查看远程信号 
        if (_dmStore.share.set.same.status || _dmStore.share.set.bigscreen.status || _dmStore.share.set.syn.status) {
            signalT = "disable";
        }

        // 发起了同屏
        if (_dmStore.share.set.same.status) {
            sameT = "active";
        }
        // 接收了同屏
        else if (_dmStore.share.get.same.status) {
            sameT = "beshare";
        }
        else if (_dmStore.share.set.syn.fType != _dmStore.file.FileEnum.Video && (_dmStore.share.set.syn.status || _dmStore.share.get.syn.status)) {// 非视频协同状态下禁用同屏
            sameT = "disable";
        }

        // 发起了上大屏
        if (_dmStore.share.set.bigscreen.status) {
            sreenT = "active";
        }
        // 接收了 协同、同屏、上大屏
        else if (_dmStore.share.get.syn.status || _dmStore.share.get.same.status || _dmStore.share.get.bigscreen.status) {
            sreenT = "disable";
        }
        /** 远程 */
        logic.btnStatus({ btn: "1", status: signalT, time: true }, function () { });
        /** 同屏 */
        logic.btnStatus({ btn: "2", status: sameT, time: true }, function () { });
        /** 上大屏 */
        logic.btnStatus({ btn: "3", status: sreenT, time: true }, function () { });
    },
    /* 
        顶部按钮显示样式
        whetherShow: 不知道当前页面进行调用
    */
    topMenuShowStyle(_status, whetherShow) {
        /** 授权类型 大屏*/
        if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
            // 不显示
            logic.show(state.enum.none.value);
        }
        else {
            if (_status == state.enum.barShow.value && whetherShow) {
                if (dm.uiPageUrl.length != 0) {
                    // 议题页和主菜单常显示
                    if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTWJ" || dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "ZCD") {
                        logic.show(_status);
                    }
                }
            } else {
                // 在线访问模式下，不显示同屏、外部信号按钮
                if (dm.isWebBrowse  && !dm.isDemo) {
                    if (_dmStore.video.seeVideoId != "") {
                        $(view.self).find(".topMenuShare").removeClass("remove");
                        $(view.self).find(".topMenuShareClose").removeClass("remove");
                    }
                    else {
                        $(view.self).find(".topMenuShare").addClass("remove");
                        $(view.self).find(".topMenuShareClose").addClass("remove");
                    }

                }
                logic.show(_status);
            }
        }
    },
    /** 重置按钮样式 */
    btnStatus(_obj, _callback) {
        view.btnStatus(_obj, _callback);
    },

    // 设备大屏按钮是否显示
    setBtnRemoveLogic() {
        view.setBtnRemove();
    },

    // 修改头像是否还有待审批红点
    setApproveDotFun() {
        view.setApproveDot();
    },
};

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());

        dm.addPlugin().then((pluginObj) => {
            view.init(pluginObj.dom);
        });
    });
});


export default Object.assign(state, logic);