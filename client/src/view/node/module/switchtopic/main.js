/** 切换议题页面 */
let _dmApi, _dmWebsocket, _dmTool, _dmStore, _dmClient;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "主持切换议题",
        /** 模块标识 */
        nickTitle: "QHYT",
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
    self: "#switchTopic",
    /** Vue对象 */
    vueObj: null,
    /** vue注册对象 */
    vm: null,
    /** 数据 */
    state: {
        /** 会议列表 */
        list: [{
            id: "1",
            title: "",
            /** 状态 未0，中1，已2 */
            status: "2",
            /** 汇报人 */
            reporter: "",
            fList: []
        }]
    },

    /** 初始化 */
    init: function (_self) {

        if (!$(this.self).length) {
            _self.html("<div id='switchTopic' class='listpage'></div>");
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

        this.domFun();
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
                        /** 议题列表 */
                        list: [],
                        /** 议题状态 */
                        topicStatus: dm.sysEnum.topicStatus,
                        /** 当前展开的项 */
                        showPos: -1
                    }
                },
                template: `
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>{{backTxt("返回")}}</span>
                        </div>
                    </div>
                    <div class="listpageMain">
                        <div>
                            <div v-for="(item,index) in list" :key="item.id" :class="['itemLi',{'active':index==0}]">
                                <div class="itemLiTop">
                                    <div class="itemLiTopL">
                                        <div class="itemLiTopLTxt">
                                            <span class="topTag"></span>
                                            <span>
                                                <span>{{item.title}}</span>
                                                <label v-if="item.status==topicStatus.regular || item.status==topicStatus.normal" class="status0">{{backTxt("未开始")}}</label>
                                                <label v-if="item.status==topicStatus.progress" class="status1">{{backTxt("进行中")}}</label>
                                                <label v-if="item.status==topicStatus.over" class="status2">{{backTxt("已结束")}}</label>
                                            </span>
                                        </div>
                                    </div>
                                    <div class="itemLiTopR">
                                        <span></span>
                                    </div>
                                </div>
                                <div class="itemLiMainF infoBoxDiv" :style="{'display':index>0?'none':''}">
                                    <label class="itemMainFT">{{backTxt("参会人员：")}}</label>
                                    <div class="itemLiMainFTxt">
                                        <span v-for="(uitem,index) in item.users" :key="uitem.id">{{index>0?'、':''}}{{uitem.nickname}}</span>
                                    </div>
                                    <div class="itemMainFB">
                                        <div class="itemMainFBTxt">
                                            {{backTxt("参会人数：")}}<span>{{backTxt("共")}}{{item.users.length}}{{backTxt("人")}}</span>
                                        </div>
                                        <div class="itemMainFBBtn" :data-id="item.id">
                                            <li v-if="item.status==topicStatus.regular || item.status==topicStatus.normal" class="btnStyle1 btn">
                                                <i></i><span>{{backTxt("切换议题")}}</span></li>
                                        </div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <i class="bottomLogo"></i>`,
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
                },
                computed: {
                },
                /** 数据变化 */
                updated() {
                    that.eventFun();

                    /*默认展开第一个议题*/
                    // if (this.showPos < 0) {
                    //     this.showPos = 0;
                    // }
                    // that.listClickFun(this.showPos, this.showPos == 0);
                },
            });
            that.vueObj = that.vm.mount(that.self);
        }
        that.vueObj.list = [];
        that.vueObj.list = that.state.list;
    },

    /** 展开闭合 */
    listClickFun: function (i, t) {
        dm.listClickFun($(this.self), i, t);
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

        /** 列表展开 */
        clickFun(".itemLiTop", function (_this, _index) {
            that.vueObj.showPos = _index;
            that.listClickFun(_index);
        });

        /** 功能按钮 */
        clickFun(".btn", function (_this) {
            var tid = $(_this).parent().attr("data-id");
            that.trigger("topicClick", {
                id: tid
            })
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

        /** 查询当前所有的议题接口 */
        _dmStore.meeting.nowmeeting.getTopics().then(async () => {
            var topicListHost = [];
         
            // 查找当前用户可切换的议题列表
            async function getTopicsList() {
                for (const item of _dmStore.meeting.nowmeeting.topics) {
                    // 等待获取用户列表
                    await item.getUsers();
         
                    for (const user of item.users) {
                        if (user.id === _dmApi.user.id) {
                            const _permiss = await _dmApi.config.getUserPermiss(user.participateRole.id);
                            // 查询主持人审批权限
                            if(_permiss.permissions.indexOf("P_AdminMenu_Use")>-1){
                                topicListHost.push(item);
                            }
                            break;
                        }
                    }
                }
            }
         
            // 等待所有议题处理完成
            await getTopicsList();
         
            // 通过排序号进行排序
            topicListHost.sort((a, b) => a.sort - b.sort);
         
            /** 数据初始化 */
            view.dataFun({
                list: topicListHost
            });
         
        })

        /** 返回 */
        view.on("reback", function (args) {
            dm.backPageFun();
        })

        /** 功能按钮 */
        view.on("topicClick", function (args) {

            // 会议最小单位，如果是议题模式，可以切换
            if (_dmStore.meeting.nowmeeting.config.MEETING_UNIT == "topic") {
                _dmTool.alertBox.show({
                    type: "warning",
                    txt: i18next.t("确认进行此议题？"),
                    btn: [{
                        t: "取消"
                    },
                    {
                        t: "确认",
                        style: "warning",
                        fun: function () {
                            logic.switchTopicFunCcco(args.id, function () {
                                // 重新获取议题
                                logic.show(_dom);
                            })
                        }
                    }],
                    isClose: true
                });
            }
            else {
                _dmTool.tip.show("当前会议无需求切换议题！");
            }
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    /** 查询当前所有的议题接口 */
    topicListArrayFunCcco: function (callback) {
        _dmApi.TopicListArrayFun(function (res) {
            if (callback) {
                callback(res.data)
            }
        })
    },

    /** 执行切换议题 */
    switchTopicFunCcco: function (topicId, callback) {
        // 切换议题
        _dmStore.meeting.nowmeeting.setTopicStatus(topicId).then((res) => {
            if (res.code == 0) {
                let userIds = [];
                _dmStore.user.userList.map((item) => {
                    userIds.push(item.id);
                })


                /** 切换议题发送websocket时带上要切换的议题id */
                var sendData = { "topicId": topicId, "topicStatus": _dmApi.config.enums.topicStatus.progress, "meetingId": _dmStore.meeting.nowmeeting.id };
                socket.send.sendTopicFun(encodeURI(JSON.stringify(sendData)), userIds)

                if (callback) {
                    callback(res.data)
                }

                view.state.list.map((item)=>{
                    if (item.id == topicId) {
                        _dmApi.user.setUploadLog({
                            "logEvent": _dmApi.config.enums.logEventType?.other,
                            "logLevel": _dmApi.config.enums.logLevelType?.info,
                            "logTitle": "切换议题",
                            "logMemo": _dmApi.user.nickname + "切换" + item.title + "议题",
                            "sourceModule": "HOST-QHYT",
                        })
                    }
                })
            }
        })
    },
};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 切换议题 */
        _dmWebsocket.on("topicStart", function (_wsData) {

            /** 议题状态 */
            var topicStatus = _wsData.data.topicStatus;
            /** 切换的议题id */
            var handoverTopicId = _wsData.data.topicId;
            /** 当前的会议id */
            var currentMeetingId = _wsData.data.meetingId;

            /** 判断人员是否改变位置 */
            _dmStore.login.getWhetherTheMobileFunCcco(topicStatus, handoverTopicId, currentMeetingId)
        });
    },
    send: {
        /** 切换议题 */
        sendTopicFun: function (data, userIds) {
            /** 通知客户端、门牌、候会室、茶水间、大屏 通知PADV16 */
            // _dmWebsocket._commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("topicStart", data, null, null, null, userIds, [2, 3], 'Allow');
            _dmWebsocket._commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
                "topicStart", 
                data,
                [
                  {
                    rooms: null,
                    meetings: [data.meetingID],
                    nodes: null,
                    users: null,
                    clients: [2,3,4,14],
                    type: "Allow"
                  },
                ],
                [
                  {
                    rooms: null,
                    meetings: [data.meetingID],
                    nodes: null,
                    users: userIds,
                    clients: [2,3,4],
                    type: "Allow"
                  },
                ],
              );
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