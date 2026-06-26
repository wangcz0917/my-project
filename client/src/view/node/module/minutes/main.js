/** 会议记录文件页面 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore;

/** 页面样式 */
import './css/public.less';

/** 语音识别事件 */
import { asrLogic } from "./js/minutes_temp.js";

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "会议记录文件页面 原版",
        /** 模块标识 */
        nickTitle: "HYJLYB",
        /** 展示方式 是否为浮动窗口 */
        isFloat: false,
        /** 是否全屏最大化 不显示菜单功能 */
        isMax: true,
        /** 非浮动窗口 判断是否显示外部logo */
        isLogo: false,
        /** 页面类型 用于判断全局功能插件的显示状态 及显示位置 */
        pageType: jsEnum.page.module
    },

    /** 当前参会人员  处理好的数据 */
    attendUsers: [],

    /** 发言意见状态 */
    opinionStatus: {
        /** 初稿 */
        FIRST_DRAFT: 1,
        /** 修订稿 */
        REVISE_DRAFT: 2,
        /** 终稿 */
        FINAL_DRAFT: 3,
    },

    /** 后台开启是语音状态 */
    voiceMeeting: "false",
    /** 语音识别是否显示其他委员已批示的内容 */
    voiceSignDisplay: false,

    paragraphId: 0,
    sel: null,
    /** 点击input的标签的焦点目标 */
    range: null,
    /** 定义最后光标对象 */
    lastEditRange: null,
    /** 选中操作的人员 */
    pitchUsers: [],
    /** 当前获取的焦点id */
    getBlurId: null,
    newgetBlurId: null,
    /** 当前选中议题的id */
    searchTopicIds: [],
    /** 当前查看的用户的id */
    searchUserIds: [],
    /** 意见状态 */
    searchOpinionStatus: [],

    topicData: null,
    /** 简报组身份 */
    bulletinStatus: false,
    /** 提示符的倒计时 */
    timeOutPBox: null,
    /** 别选中的内容是否改变 */
    pitchChanges: false,
    /** 点击后未进行编辑内容的提示内容 */
    oldDiv: "未编辑",
    /** 是否编辑 */
    isRedact: false,
    /** 锁定情况中获取的人员信息 */
    title: null,
    /** 画布 */
    context: null,
    /** 画布中画笔的历史数据 */
    imgs: [],
    /** 储存滚动条的距离数据 */
    bgTop: 0,
    /** 画布中的图片数据 */
    canvasImg: null,
    /** 延迟显示计时器 */
    voiceDelayTimer: 0,
    /** 纪录当前发言人员 */
    makeStatement: [],
    /** 弹框中的倒计时内容 */
    boxTime: null,
    /** 讯飞转写结果 { id: "", txt: "" } */
    recordArrObj: [],
    /** 正在发言的人员id */
    isSpeak: 509,
    /** 保存后 获取到的  id */
    saveConId: null,
    saveIndex: 0,
    saveSuccess: false,
    /** 主持人是否有保存权限 */
    isAdminSave: true,
    /** 是否允许保存 */
    isAllow: false,
    setTimeoutSave: null
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#caption",

    /** 初始化 */
    init: function (_self) {
        if (!$(this.self).length) {
            _self.html(`
                <div id="caption" class="caption">
                    <!-- 会议记录头部 -->
                    <div class="captionT">
                        <div class="captionTL">
                            <div class="captionTi"></div>
                            <!-- <img src="theme/black/images/captionTi.png" alt=""> -->
                            <span>`+ i18next.t("会议记录") +`</span>
                        </div>
                        <!-- <div class="captionTC">杭州席媒第一季度测试会议</div> -->
                        <div class="captionTR">
                            <!--<div class="captionTRShrink">-->
                                <!--<img class="captionTRShrink1" src="theme/black/images/captionTRShrink.png" alt="">-->
                            <!--</div>-->
                            <div class="captionTRClose"><i></i></div>
                            <!-- <img class="captionTRClose" src="theme/black/images/captionTc.png" alt=""> -->
                        </div>
                        <!-- <img class="captionTR" src="theme/black/images/captionTc.png" alt=""> -->
                    </div>
                    <!-- 会议记录内容 -->
                    <div class="captionB">
                        <!-- 书记员页面 -->
                        <div class="noPresenter">
                            <div class="noPresenterT">
                                <div class="noPresenterTLeft"></div>
                                <div class="noPresenterTC">
                                </div>
                                <div class="noPresenterTP">
                                    <div class="noPresenterTPB">
                                        <div class="noPresenterTPTit"><img src="theme/black/images/changesPresenterTT.png" alt=""><span>`+ i18next.t("请选择需要显示的人员") +`</span></div>
                                        <div class="noPresenterTPCon">
                                        </div>
                                    </div>
                                </div>
                                <div class="noPresenterTAdd">
                                    <div class="noPresenterTAddT">`+ i18next.t("请输入您的发言") +`:</div>
                                    <div class="noPresenterTAddB fontColor" contenteditable="true">`+ i18next.t("请输入您要发送的内容") +`</div>
                                    <div class="noPresenterTAddBtn"></div>
                                </div>
                
                            </div>
                
                            <div class="noPresenterB">
                                <div class="noPresenterBL">
                                    <div class="noPresenterBLSE btnAud ">
                                        <img src="theme/black/images/noPresenterBLSE.png" alt="">
                                        <span>`+ i18next.t("设置") +`</span>
                                    </div>
                                    <div class="noPresenterBLT btnAud">
                                        <div></div>
                                        <!-- <img src="theme/black/images/noPresenterBLC.png" alt=""> -->
                                        <span>`+ i18next.t("议题筛选") +`</span>
                                    </div>
                                    <div class="noPresenterBLS btnAud ">
                                        <div></div>
                                        <!-- <img src="theme/black/images/noPresenterBLS.png" alt=""> -->
                                        <span>`+ i18next.t("人员筛选") +`</span>
                                    </div>
                                    <div class="noPresenterBLH btnAud">
                                        <img src="theme/black/images/noPresenterBLH.png" alt="">
                                        <span>`+ i18next.t("换段") +`</span>
                                    </div>
                                    <div class="noPresenterBLA btnAud">
                                        <img src="theme/black/images/noPresenterBLA.png" alt="">
                                        <span>`+ i18next.t("加段") +`</span>
                                    </div>
                                    <div class="noPresenterBLC btnAud">
                                        <img src="theme/black/images/noPresenterBLC.png" alt="">
                                        <span>`+ i18next.t("删除") +`</span>
                                    </div>
                
                                    
                
                                </div>
                                <div class="noPresenterBR">
                
                                    <div class="shield btn1">
                                        <div></div>
                                        <span>`+ i18next.t("屏蔽他人发言") +`</span>
                                    </div>
                
                                    <div class="examine1 btn1" style="display: none">
                                        <div></div>
                                        <span>4条待批示</span>
                                    </div>
                
                                    <div class="noPresenterBLT btn1">
                                        <div></div>
                                        <!-- <img src="theme/black/images/noPresenterBLC.png" alt=""> -->
                                        <span>`+ i18next.t("议题筛选") +`</span>
                                    </div>
                
                                    <div class="statement btn1">
                                        <div></div>
                                        <span>`+ i18next.t("纪要导出") +`</span>
                                    </div>
                
                                    <div class="setSpeak btn1">
                                        <div></div>
                                        <span>`+ i18next.t("设置发言") +`</span>
                                    </div>
                
                                    <div class="noPresenterBRP btnAud point">
                                        <div></div>
                                        <span>`+ i18next.t("上一条") +`</span>
                                    </div>
                
                                    <div class="noPresenterBRN btnAud point">
                                        <div></div>
                                        <span>`+ i18next.t("下一条") +`</span>
                                    </div>
                
                                </div>
                            </div>
                        </div>
                
                        <!-- 选择页面 -->
                        <div class="changesPresenter showCon">
                            <div class="changesPresenterT">
                                <div class="changesPresenterTT">
                                    <img src="theme/black/images/changesPresenterTT.png" alt="">
                                    <span>`+ i18next.t("请选择需要操作的人员") +`</span>
                                </div>
                                <div class="changesPresenterTC">
                
                                    <!-- <div class="changesPresenterTCItem">
                                        <div class="changesPresenterTCItemI"></div>
                                        <sapn class="changesPresenterTCItemT">张三三</sapn>
                                    </div>
                
                                    <div class="changesPresenterTCItem pointer">
                                        <div class="changesPresenterTCItemI"></div>
                                        <span class="changesPresenterTCItemT">吴思琪<img src="theme/black/images/pointer.png" alt=""></span>
                                    </div>
                
                                    <div class="changesPresenterTCItem active">
                                        <div class="changesPresenterTCItemI"></div>
                                        <span class="changesPresenterTCItemT">赵六六</span>
                                    </div>
                
                                    <div class="changesPresenterTCItem">
                                        <div class="changesPresenterTCItemI"></div>
                                        <span class="changesPresenterTCItemT">李思思</span>
                                    </div>
                
                                    <div class="changesPresenterTCItem">
                                        <div class="changesPresenterTCItemI"></div>
                                        <span class="changesPresenterTCItemT">成吉思汗</span>
                                    </div>
                
                                    <div class="changesPresenterTCItem pointer">
                                        <div class="changesPresenterTCItemI"></div>
                                        <span class="changesPresenterTCItemT">张三三<img src="theme/black/images/pointer.png" alt=""></span>
                                    </div> -->
                                </div>
                            </div>
                            <div class="changesPresenterB">
                                <div class="changesPresenterBS active">
                                    <div></div>
                                    <span>`+ i18next.t("全选") +`</span>
                                </div>
                                <div class="changesPresenterBN">
                                    <img src="theme/black/images/changesPresenterBN.png" alt="">
                                    <span>`+ i18next.t("下一步") +`</span>
                                </div>
                            </div>
                        </div>
                
                        <!-- 简报组页面 -->
                        <div class="briefReport">
                            <div class="briefReportT"></div>
                            <div class="briefReportB">
                                <div class="briefReportBtn">
                                    <div>
                                        <div></div>
                                        <span>`+ i18next.t("纪要导出") +`</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                
                    </div>
                </div>

                <div class="captionShade"></div>
                
                <div class="captionUser">
                    <div class="captionUserC">
                        <div class="captionUserCT">
                            <img class="captionUserCT1" src="theme/black/images/noPresenterTCItemL.png" alt="">
                            <img class="captionUserCT2" src="theme/black/images/captionTc.png" alt="">
                        </div>
                
                        <div class="captionUserCTC">
                            <div class="captionUserCTCT">张三三</div>
                            <div class="captionUserCTCC">浙江席媒控股有限公司</div>
                
                            <div class="captionUserCTCZ">
                                <img class="captionUserCTCZI" src="theme/black/images/captionUserCTT1.png" alt="">
                                <span class="captionUserCTCZZ">`+ i18next.t("职位") +`</span>
                                <span class="captionUserCTCZC">销售经理</span>
                            </div>
                
                            <div class="captionUserCTCS">
                                <img class="captionUserCTCZI" src="theme/black/images/captionUserCTT2.png" alt="">
                                <span class="captionUserCTCZZ">`+ i18next.t("手机") +`</span>
                                <span class="captionUserCTCZC">13136128769</span>
                            </div>
                        </div>
                
                        <!-- <div class="captionUserCTT">
                            
                        </div> -->
                
                    </div>
                </div>
                
                <!-- <div class="captionD">导出内容</div> -->`)
        }
    },

    /** 数据更新 */
    dataFun: function (obj) {
        this.showFun();
    },

    /** 显示 */
    showFun: function () {
        var that = this;

        $(this.self).parent().addClass("active");

        var tT = $(this.self);
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        requestAnimFrame(function () {
            tT.addClass("active");
        });
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
    },

    /** 事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function (e) {
                    e.stopPropagation()
                    callback(this, index);
                }))
            })
        };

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
        view.dataFun();

        asrLogic.initMeetingminutes()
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
    listen: function () {
        /** 讯飞X1直连的语音处理 */
        _dmWebsocket.on("recordMsg", function (_wsData) {
            asrLogic.iFlytekDataDispose(_wsData.data);
        });

        /** 讯飞X1直连的语音保存触发 */
        _dmWebsocket.on("controlSave", function (_wsData) {
            /** 发送方不等于自己 */
            if (_wsData.data.userId == _dmApi.user.id && _dmStore.user.isHost) {
                return;
            }

            /** if(dmData.nowUser.isAdmin){ */
            state.isAdminSave = false
            state.isAllow = false
            state.saveConId = _wsData.data.preParagraphId
            state.recordArrObj = []
            // }

        });
        /** 通知讯飞X1服务器改变当前 通知当前设备保存信息 */
        _dmWebsocket.on("changesSpeak", function (_wsData) {
            /** 判断当前人员是否是主持人并且可以进行保存 */
            if (_dmStore.user.isHost && state.isAdminSave) {
                if ($(".noPresenterTLeft>div.showCrew").attr("data-id") == state.isSpeak && $(".caption").hasClass("active")) {
                    asrLogic.countDownSave();
                } else {
                    asrLogic.nocountDownSave();
                }
            }

            $(".noPresenterTLeft>div").removeClass("statement1")
            $(".noPresenterTLeft>div[data-id=" + _wsData.data.userId + "]").addClass("statement1");

        });
        /** 语音识别段落编辑 */
        _dmWebsocket.on("asrParagraphEdit", function (_wsData) {
            asrLogic.editParagraph(_wsData.data);
        });

        /** 语音识别段落编辑 */
        _dmWebsocket.on("asrChangesConEdit", function (_wsData) {
            if (_wsData.data.nowUser != _dmApi.user.id) {
                if ($(".caption").hasClass("active")) {
                    asrLogic.getDataChanges(_wsData.data)
                }
            }
        });

        /** 语音识别人员更换 */
        _dmWebsocket.on("asrChangesStaffEdit", function (_wsData) {
            if (_wsData.data.nowUser != _dmApi.user.id) {
                if ($(".caption").hasClass("active")) {
                    asrLogic.getStaffChanges(_wsData.data)
                }
            }
        });
        /** 语音识别段落删除 */
        _dmWebsocket.on("asrChangesDeleteEdit", function (_wsData) {
            if (_wsData.data.nowUser != _dmApi.user.id) {
                if ($(".caption").hasClass("active")) {
                    asrLogic.getDeletechanges(_wsData.data)
                }
            }

            /** asrLogic.getDataChanges(_wsData.data) */
        });

        /** 语音识别段落添加 */
        _dmWebsocket.on("asrChangesAddEdit", function (_wsData) {
            if (_wsData.data.nowUser != _dmApi.user.id) {
                if ($(".caption").hasClass("active")) {
                    asrLogic.getAddchanges(_wsData.data)
                }
            }

            // asrLogic.getDataChanges(_wsData.data)

        });
        /** 语音识别段落换段 */
        _dmWebsocket.on("asrChangesSwitchEdit", function (_wsData) {
            if (_wsData.data.nowUser != _dmApi.user.id) {
                if ($(".caption").hasClass("active")) {
                    asrLogic.getSwitchchanges(_wsData.data)
                }
            }
            // asrLogic.getDataChanges(_wsData.data)

        });
        /** 语音识别获取编辑内容 */
        _dmWebsocket.on("asrChangesRedactEdit", function (_wsData) {

            if (_wsData.data.nowUser != _dmApi.user.id) {
                if ($(".caption").hasClass("active")) {
                    asrLogic.getRedactchanges(_wsData.data)
                }
            }
            // asrLogic.getDataChanges(_wsData.data)
        });
    },
    send: {

        /** 讯飞X1直连的语音保存触发 */
        controlSave: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("controlSave", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3], "Allow");
        },

        /** 通知讯飞X1服务器改变当前发言人员 通知当前设备保存信息 */
        changesSpeak: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("changesSpeak", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3,], "Allow");
        },

        /** 语音识别段落编辑 */
        asrParagraphEdit: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("asrParagraphEdit", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3,], "Allow");
        },

        /** 发送编辑段落内容的socket命令 */
        asrChangesConEdit: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("asrChangesConEdit", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3,], "Allow");
        },

        /** 语音识别人员更换 */
        asrChangesStaffEdit: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("asrChangesStaffEdit", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3,], "Allow");
        },

        /** 语音识别段落删除 */
        asrChangesDeleteEdit: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("asrChangesDeleteEdit", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3,], "Allow");
        },

        /** 语音识别段落添加 */
        asrChangesAddEdit: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("asrChangesAddEdit", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3,], "Allow");
        },

        /** 语音识别段落换段 */
        asrChangesSwitchEdit: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("asrChangesSwitchEdit", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3,], "Allow");
        },

        /** 语音识别获取编辑内容 */
        asrChangesRedactEdit: function (data) {
            _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("asrChangesRedactEdit", data, null, _dmStore.meeting.nowmeeting.id, null, null, [2, 3,], "Allow");
        },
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
let moduleExport = Object.assign(state, logic, socket, asrLogic);
export default moduleExport;