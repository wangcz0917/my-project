/** 截屏批注 */
import "./css/public.less";
import "./js/lib/fabric.js";
import "./js/canvasFabric.js";
import "./js/viewer.js";

let _dmApi, _dmWebsocket, _dmTool, _dmStore;

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "白板查看",
        /** 模块标识 */
        nickTitle: "BBCK",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: false,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.blank
    },
};
/** 模块视图 */
const view = {
    /** 外层容器 */
    pSelf: null,
    init: function (_dom) {
        if (!$("#blankPage").length) {
            $(_dom).append(`
                <div id="blankPage" class="uiPage bg">
                    <div class="topBtn">
                        <div class="topBarClose">
                            <i></i>
                        </div>
                    </div>
                    <!-- 背景 -->
                    <div class="blankBg">
                        <div></div>
                        <span></span>
                    </div>

                    <!-- 遮罩 -->
                    <div class="filePageShade"></div>

                    <!-- 功能区 -->
                    <div class="filePageBtn">
                        <!-- 批注用户 -->
                        <div class="filePageBtnRC">
                            <ul class="filePageBtnRCUl">
                                <!-- <li><i></i><span>用户名</span></li> -->
                            </ul>
                        </div>
                        <!-- 左下角按钮  -->
                        <div class="filePageBtnBL">
                            <div class="fTool"></div>
                        </div>
                        <!-- 右下角按钮  -->
                        <div class="filePageBtnBR">
                            <div class="pFileBtn fShareBtn">
                                <i></i>
                                <span>`+ i18next.t("协同") + `</span>
                            </div>
                        </div>
                    </div>
                </div>
            `);
        }
    },
};

/** 模块视图 */
const blankFile = function (config, callback) {
    this.obj = null;
    this.content = "#blankPage";
    /** 数据 */
    this.state = {
        obj: null,
        userId: 0,
        fuid: "",
        id: '',
        fv: null,

        /** 是否有新的批注内容未保存 */
        isNewDraw: false,
        /** 批注参数 */
        fileConst: {
            /** 批注用户 */
            pzUser: [
                // { id: "1", username: "李白", color: "#00d2ff" }
            ]
        },
        drawData: [],
    };

    /** 初始化 */
    this.init = function () {
        var that = this;

        view.init($(view.pSelf));

        this.obj = $(that.content);
        this.state.obj = config.obj;
        this.state.userId = config.userId;
        this.state.fuid = config.fuid;
        this.state.id = config.id;
        this.state.drawData = config.drawData;
        this.dom();
    };

    this.dom = function () {
        var that = this;
        /** 层级处理问题 */
        that.obj.addClass("active");

        that.loadFabric();

        that.bShareFun(false);

        that.eventFun();
    };

    /** 初始化批注对象 */
    this.loadFabric = function () {
        var that = this;

        that.state.fv = new BlankViewer({
            id: that.state.fuid,
            container: that.obj.find(".blankBg>div")[0],
            file: {
                data: that.state.obj
            },
            currentInfo: {
                roomNo: _dmStore.meeting.nowmeeting.roomNo,
                meetingID: _dmStore.meeting.nowmeeting.id,
                datumID: that.state.fuid,
                user: {
                    id: _dmApi.user.id,
                    name: _dmApi.user.nickname,
                    color: _dmStore.file.postilColor,
                    fuid: that.state.fuid
                }
            },
            canvasParas: {
                tool: "Pencil",
                color: _dmStore.file.postilColor,
                stroke: 3
            },
            pages: that.state.drawData,
            communication: _dmWebsocket._commSocket,
            events: {
                onLoad: function () {
                    /**
                     * 缩放居中等
                     * that.zoomMaxFun();
                     * that.refreshView();
                     */
                    if (callback) {
                        callback();
                    }
                },
                /** 缩放后的回调 */
                showScale: function (scale) {
                    // that.state.limit.stepScale = parseInt(scale * 100) / 100 / that.state.fv.scale;
                    // obj.find(".filePageBtnBL .fZoomBtn2>span").html(parseInt(scale * 100) + "%");
                },
                /*批注开关事件 点击批注开关时的回调*/
                commentAction: function (isComment) {
                    // 判断是否可以滚动文件
                    // that.state.nowScroll.enabled = !isComment;
                },
                /*被分享事件*/
                beShareAction: function (isBeShare) {
                    // if (isBeShare) {
                    //     obj.find(".fShareBtn,.fBookBtn,.fFileBtn").hide();
                    // } else {
                    //     obj.find(".fShareBtn,.fBookBtn,.fFileBtn").show();
                    // }
                }
            }
        });
    };
    /** 批注用户更新 */
    this.pzUserFun = function () {
        var that = this;
        var _obj = that.obj;
        _obj.find(".filePageBtnRC").show();

        var pzUserT = ""
        var userList = this.state.fileConst.pzUser;
        if (userList.length) {
            for (var i = 0; i < userList.length; i++) {
                pzUserT += "<li class='" + (userList[i].active ? "active" : "") + "' data-id='" + userList[i].id + "' style='background-image:linear-gradient(to right,#fff, " + userList[i].color + ")'>"
                pzUserT += "    <span class='shape' style='background:" + userList[i].color + "'></span>"
                pzUserT += "    <span class='name'>" + userList[i].username + "</span>"
                pzUserT += "</li>"
            }
        }
        _obj.find(".filePageBtnRCUl").html("").html(pzUserT);

        /** 显示关闭批注用户 */
        _obj.find(".filePageBtnRCUl li").each(function (index) {
            $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                if ($(this).hasClass("active")) {
                    $(this).removeClass("active")
                    that.state.fileConst.pzUser[index].active = false;
                } else {
                    $(this).addClass("active")
                    that.state.fileConst.pzUser[index].active = true;
                }
                that.trigger("penUser")
            }))
        });
    };
    /** 批注用户变化 */
    this.pzUserChangeFun = function (data) {
        var that = this;
        /** 是否显示批注 */
        var showPz = true;
        /** 是否存在 */
        var hasUser = false;
        that.state.fileConst.pzUser.forEach(function (item, index) {
            if (item.id == data.sender.user) {
                showPz = item.active;
                hasUser = true;
                that.state.fileConst.pzUser.splice(index, 1);
            }
        });
        /** 向前增加批注用户 */
        that.state.fileConst.pzUser.unshift({
            id: data.sender.user,
            username: data.sender.name,
            color: data.data.command.commentData.stroke,
            active: true
        })
        /** 用户已存在，继承显示状态 */
        if (hasUser) {
            that.state.fileConst.pzUser[0].active = showPz;
        }

        that.pzUserFun();
    };
    /** 协同过程中，是否批注激活状态 */
    this.btnStatusChange = function (e) {
        // 被协同方，无批注保存按钮
        this.obj.find(".drawSave").hide();
        if (e) {
            this.drawTool.btnStatus("pen");
            /** 讨论模式下提示 */
            if (!_dmStore.share.get.syn.synControl) {
                // _dmTool.tip.show("发起人切换至批注模式");
            }
        }
        else {
            this.drawTool.btnStatus("mouse");
            /** 讨论模式下提示 */
            if (!_dmStore.share.get.syn.synControl) {
                _dmTool.tip.show("发起人切换至鼠标模式");
            }
        }
    };

    /** 发起协同弹框按钮执行方法，e切换模式,t不管当前状态，直接再发起一次协同或关闭（原文件在协同时打开白板批注） */
    this.shareBtnFun = function (e, t) {
        var that = this;
        /** 开始分享 */
        var shareStartFun = function () {
            that.pzUserFun();
            that.trigger("share", {
                status: true
            })
        };

        var _obj = that.obj;

        var statusT = _obj.find(".fShareBtn").hasClass("active");
        switch (e) {
            /** 取消 */
            case "exit":
                /** 判断是打开协同还是关闭协同 */
                if (statusT) {
                    _obj.find(".filePageBtnRC").hide();
                    _obj.find(".fShareBtn").removeClass("active shareHost shareDiscuss");

                    that.trigger("share", {
                        status: false
                    })

                    /** 非被协同状态 */
                    that.bShareFun(false);
                }
                break;
            /** 主持模式 */
            case "host":

                _dmStore.share.syn.synModel(true);
                /** 判断是打开协同还是关闭协同 或再次发起 */
                if (!statusT || t) {
                    shareStartFun();
                }

                if (_obj.find(".fShareBtn").hasClass("shareDiscuss")) {
                    _obj.find(".fShareBtn").removeClass("shareDiscuss");
                }
                _obj.find(".fShareBtn").addClass("active shareHost");
                setTimeout(function () {
                    that.bShareFun(true, true);
                }, 300)

                that.trigger("shareType", {
                    type: "host"
                })
                break;
            /** 讨论模式 */
            case "discuss":
                _dmStore.share.syn.synModel(false);
                /** 判断是打开协同还是关闭协同 或再次发起 */
                if (!statusT || t) {
                    shareStartFun();
                }
                if (_obj.find(".fShareBtn").hasClass("shareHost")) {
                    _obj.find(".fShareBtn").removeClass("shareHost");
                }
                _obj.find(".fShareBtn").addClass("active shareDiscuss");
                setTimeout(function () {
                    that.bShareFun(true, false);
                }, 300)

                that.trigger("shareType", {
                    type: "discuss"
                })
                break;
        }
    };

    /** 协同或被协同时的状态等控制,e是否协同中，t协同模式，true 主持，false 讨论 */
    this.bShareFun = function (e, t) {
        var that = this;
        var _obj = this.obj;
        if (e) {

            /** 判断当前是否是大屏 */
            if (_dmApi.node.nodeType == dm.sysEnum.nodeType.bigScreen) {
                _obj.find(".topBtn,.filePageBtnBL").hide();
            }


            /** 是否为发起方 */
            if (_dmStore.share.set.syn.status) {
                _obj.find(".topBarClose").show();
                if (t) {
                    _dmTool.tip.show("请开始主持会议");
                }
                else {
                    _dmTool.tip.show("您已发起讨论");
                }
                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.other,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "电子白板",
                    "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议以" + (t ? '主持模式' : '讨论模式') + "协同电子白板",
                    "sourceModule": "MENU-DZBB",
                })
            }
            else {
                _obj.find(".topBarClose").show();
                _obj.find(".fShareBtn").hide();
                _dmStore.share.syn.beSynModel(t);
                var shareUserName = _dmStore.user.getUserInfo(_dmStore.share.get.syn.userId).nickname;
                if (t) {
                    _dmTool.tip.show(shareUserName + i18next.t("开始主持会议"));
                    _obj.find(".filePageShade").show();
                    _obj.find(".fTool").hide();
                }
                else {
                    _dmTool.tip.show(shareUserName + i18next.t("发起了讨论"));
                    _obj.find(".filePageShade").hide()
                    _obj.find(".fTool").show();
                }

                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.other,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "电子白板",
                    "logMemo": _dmApi.user.nickname + "会议接收了" + shareUserName + "发起的" + (t ? '主持模式' : '讨论模式') + "电子白板",
                    "sourceModule": "MENU-DZBB",
                })
            }
        } else {
            _obj.find(".topBarClose").show()
            _obj.find(".fShareBtn").show().removeClass("active shareHost shareDiscuss")
            _obj.find(".filePageShade").hide();
            _obj.find(".fTool").show();
        }
        // 左上角标识
        _dmStore.share.shareTipUi();
    };
    /** 绑定事件 */
    this.eventFun = function () {
        var that = this;
        var _obj = $(that.content);
        /** 关闭 */
        _obj.find(".topBarClose").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            /** 判断是否在协同 */
            if (_dmStore.share.set.syn.status) {
                _dmStore.share.syn.hintQuitSynergy(function () {
                    that.shareBtnFun("exit");
                    that.trigger("close", {});
                })
            } else {
                that.trigger("close", {});
            }

        }));
        /** 协同按钮 */
        _obj.find(".fShareBtn").unbind().bind("click", $.debounce(dm.clickDelay, function () {
            that.trigger("shareBtn", {});
        }));
        /** 点击遮罩时的提示 */
        _obj.find(".filePageShade").unbind().bind("click touchstart", $.debounce(dm.clickDelay, function (event) {
            event.preventDefault();
            _dmTool.tip.show("主持模式，无法操作！");
        }));
    };

    /** 清除 */
    this.clear = function () {
        var that = this;
        var _obj = $(that.content);
        _obj.find(".topBarClose").show()
        _obj.find(".topBarBack").hide();
        _obj.find(".fShareBtn").show()
        _obj.find(".filePageShade").hide();
        _obj.find(".fTool").show();
        _obj.find(".filePageBtnRC").hide();
        _obj.removeClass("active");

        /** 清除参数及历史数据 */
        if (that.state.fv) {
            that.state.fv.close();
            that.state.fv = null;
        }
        // 左上角标识
        _dmStore.share.shareTipUi();
    }

    this.init();
};

$(function () {

    /** 输出对象集合 */
    dm.addModule(state).then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;

        view.pSelf = objectArg.dom;

        blankFile.prototype = _dmTool.triggerBind();
        state.blankFile = blankFile;

    });
})

export default state;