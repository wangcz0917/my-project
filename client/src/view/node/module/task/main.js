/** 议题任务 */
let _dmTool, _dmStore, _dmApi, _dmWebsocket;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    /** 模块信息 */
    info: {
        /** 模块标题 */
        title: "议题任务",
        /** 模块标识 */
        nickTitle: "YTRW",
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
    self: "#topicTask",
    /** 数据 */
    state: {
        meeting: {
            title: "会议名称",
            topic: []
        },
        // 查看的任务弹框是否属于新增/编辑/查看
        stateEnum: {
            // 新增
            add: 1,
            // 审批
            approve: 2,
            // 修改
            edit: 3,
            // 查看
            look: 4
        },
        topicClickIndex: 0,
    },

    /** 初始化 */
    init: function (_self) {

        if (!$(this.self).length) {
            _self.html(`
                <div id="topicTask">
                    <div class="topBtn">
                        <div class="topBarBack">
                            <i></i>
                            <span>`+ i18next.t("返回") + `</span>
                        </div>
                    </div>
                    <div class="topicTaskDiv subPageBg">                
                        <div class="topicTaskDivMain">
                            <div class="topicTaskDivMainLeft">
                                <div class="topicTaskDivMainLeftTop">
                                    <div>`+ i18next.t("议题任务") + `</div>
                                </div>
                                <div class="topicTaskDivMainLeftList"></div>
                            </div>
                            <div class="topicTaskDivMainBtn"></div>
                            <div class="topicTaskDivMainBox">
                                <div class="topicTaskDivMainBoxTop">
                                    <div class="zoomBtn"></div>
                                    <div class="itemLiTopRBtn" data-id="">`+ i18next.t("任务") + `</div>
                                </div>
                                <div class="topicTaskDivMainBoxList"></div>
                            </div>
                        </div>
                    </div>
                    <i class="bottomLogo"></i>
                </div>
            `);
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
        this.state.meeting.title = obj.title;
        this.state.meeting.topic = obj.topic;
        this.showFun();
    },
    /** 显示 */
    showFun: function () {

        $(this.self).parent().addClass("active");

        var tT = $(this.self);
        /** 显示效果处理 */
        if (tT.hasClass("active")) {
            tT.removeClass("active")
        }
        /** 动画延迟 */
        requestAnimFrame(function () {
            tT.addClass("active");
        });

        this.domFun();
    },
    /** 隐藏销毁 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).remove();
        }
    },

    /** 数据可视化 */
    domFun: function () {

        var that = this;
        var topicTaskHtml = "";
        for (var i = 0; i < that.state.meeting.topic.length; i++) {
            let item = that.state.meeting.topic[i];
            topicTaskHtml += `<li class="topicItem">` + (dm.isZhLang() ? (dm.cNo[i + 1] + `、`) : (i + 1 + ".")) + item.title + `</li>`
        }
        $(that.self + " .topicTaskDivMainLeftList").html(topicTaskHtml);
        view.topicTaskClick(0);
    },
    // 展开项
    topicTaskClick: function (_index) {
        var that = this;
        if (that.state.meeting.topic.length == 0) return;

        $(that.self + " .itemLiTopRBtn").attr("data-id", that.state.meeting.topic[_index].id);

        $(that.self + " .topicTaskDivMainLeftList .topicItem").removeClass("active");
        $(that.self + " .topicTaskDivMainLeftList .topicItem").eq(_index).addClass("active");

        let item = that.state.meeting.topic[_index];
        if (!item.tasks) {
            item.tasks = [];
        }
        let taskHtml = "";
        for (var j = 0; j < item.tasks.length; j++) {
            let loadT = (item.tasks[j].completionRate < 100 ? '0' : '1');
            taskHtml += `
                <div class="itemDiv" data_fatherIndex="`+ _index + `" data_sonIndex="` + j + `" data-id="` + item.tasks[j].pkid + `" data-status="` + item.tasks[j].status + `">
                    <div class="itemDivImg">
                        <span class="load`+ loadT + `"></span>
                    </div>
                    <div class="itemDivMain">
                        <div class="itemDivTitle">
                            <span>`+ item.tasks[j].title + `</span>
                            <i class="status`+ item.tasks[j].status + `">` + (item.tasks[j].status == 0 ? i18next.t("未审批") : (item.tasks[j].status == 1 ? i18next.t("已通过") : item.tasks[j].status == 2 ? i18next.t("已完成") : i18next.t("已驳回"))) + `</i>
                        </div>
                        <div class="itemDivInfo">
                            <span class="time">`+ _dmTool.timeStatus.formatDate(item.tasks[j].createTime, 12) + "-" + _dmTool.timeStatus.formatDate(item.tasks[j].finishTime, 12) + `</span>
                            <i></i>
                            <span class="user"><span>` + item.tasks[j].initiateUserName + `</span></span>
                            <i></i>
                            <span class="size">`+ i18next.t("进度：") + `<span class="load` + loadT + `">` + (item.tasks[j].completionRate ? item.tasks[j].completionRate : 0) + `%</span></span>
                        </div>
                    </div>
                </div>
            `;
        }
        $(that.self + " .topicTaskDivMainBoxList").html(taskHtml ? taskHtml : "<div class='noTask'><div class='nullStyle1'><label>" + i18next.t("暂无数据") + "</label></div></div>");
        that.eventFun();
    },

    /** 事件 */
    eventFun: function () {
        var that = this;
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function (event) {
                    callback(this, index);
                }))
            })
        }

        var _pW = $(that.self + " .topicTaskDiv").width();
        var _pL = $(that.self + " .topicTaskDiv").offset().left;
        /** 绑定拖动 */
        try { $(that.self + " .topicTaskDivMainBtn").draggable("destroy"); } catch (e) { }
        $(that.self + " .topicTaskDivMainBtn").draggable({
            zIndex: 10000,
            refreshPositions: true,
            axis: "x",
            containment: [_pW * 0.3 + _pL, 100, _pW * 0.7 + _pL, $(window).height() - 100],
            start: function (event, ui) {
                $(that.self + " .topicTaskDivMainLeft").addClass("dragging");
                $(that.self + " .topicTaskDivMainBtn").addClass("dragging");
            },
            drag: function (event, ui) {
                var x = ui.offset.left - _pL;
                var _cW = parseInt(x / _pW * 1000) / 10;
                $(that.self + " .topicTaskDivMainLeft").css({ "width": _cW + "%" });
            },
            stop: function (event, ui) {
                $(that.self + " .topicTaskDivMainLeft").removeClass("dragging");
                $(that.self + " .topicTaskDivMainBtn").removeClass("dragging");
            }
        });

        /** 返回 */
        clickFun(".topBarBack", function () {
            that.trigger("reback", {});
        })

        /** 议题展开 */
        clickFun(".topicItem", function (_this, _index) {

            that.state.topicClickIndex = _index;
            logic.getAssignmentByTopicId(function () {
                view.topicTaskClick(_index);
            });
        })

        /** 点击新增 */
        $(that.self).find(".itemLiTopRBtn").unbind().bind("click", function (event) {
            if (!dm.isOnline) {
                _dmTool.tip.show('处于离线模式，不可用！');
                return
            }
            event.stopPropagation();
            // 判断是否是进行中的会议
            if (dm.getIsProgressMeeting(true)) {
                return
            }
            that.trigger("addTask", { id: $(event.currentTarget).attr("data-id") });
        })

        /** 点击任务项 */
        clickFun(".itemDiv", function (_this, _index) {
            let itemStatus = $(_this).attr("data-status");
            let fatherIndex = $(_this).attr("data_fatherIndex");
            let sonIndex = $(_this).attr("data_sonIndex");
            let id = $(_this).attr("data-id");

            that.trigger("taskInfo", { id, fatherIndex, sonIndex });
            // switch (itemStatus) {
            //     // 未审批 
            //     case "0": {
            //         that.trigger("taskAppove", {});
            //     } break;
            //     // 已通过
            //     case "1": {
            //         that.trigger("taskInfo", { id, fatherIndex, sonIndex });
            //     } break;
            //     // 已驳回
            //     case "2": {
            //         that.trigger("taskEdit", {});
            //     } break;
            // }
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
        /** DOM初始化 */
        view.init(_dom);
        /** 数据初始化 */

        logic.getAssignmentByTopicId();

        /** 返回 */
        view.on("reback", function (args) {
            dm.backPageFun();
        })

        /** 新增任务 */
        view.on("addTask", function (args) {
            if (!dm.isOnline) {
                _dmTool.tip.show('处于离线模式，不可用！');
                return
            }
            _dmTool.taskEdit.show(view.state.stateEnum, view.state.stateEnum.add, args.id, function () {
                logic.getAssignmentByTopicId();
            });
        })
        /** 审批任务 */
        view.on("taskAppove", function (args) {
            _dmTool.taskEdit.show(view.state.stateEnum, view.state.stateEnum.approve);
        })
        /** 查看任务 */
        view.on("taskInfo", function (args) {

            var params = {
                assignmentId: args.id
            }
            _dmApi.user.getAssignmentNodeList(params).then((res) => {
                if (res.code == 0) {
                    _dmTool.taskDetail.show(
                        // 当前任务
                        view.state.meeting.topic[args.fatherIndex].tasks[args.sonIndex],
                        // 执行人列表
                        res.data,
                        // 提交修改
                        function (taskStep) {
                            _dmTool.taskDetail.hide();
                            logic.modifyAssignmentNodeExecute(taskStep, function () {
                            })
                        }
                    );

                } else {
                    _dmTool.tip.show(res.msg);
                }
            })

        })
        /** 修改任务 */
        view.on("taskEdit", function (args) {
            _dmTool.taskEdit.show(view.state.stateEnum, view.state.stateEnum.edit, "", function () {
                logic.getAssignmentByTopicId();
            });
        })
    },
    /**
     * 隐藏界面
     * @param {boolean} _destroy 是否销毁
     */
    hide(_destroy) {
        view.hideFun(_destroy);
    },

    // 获取议题下的任务
    getAssignmentByTopicId(callback) {
        // 找到议题下所属议题的新增议题任务接口
        let index = view.state.topicClickIndex;
        _dmStore.meeting.nowmeeting.topics[index].geTasks(_dmStore.meeting.nowmeeting.topics[index].id).then((res) => {
            if (callback) {
                callback();
                return
            }
            view.dataFun({
                title: _dmStore.meeting.nowmeeting.meetingName,
                topic: _dmStore.meeting.nowmeeting.topics
            });
        })
    },

    // 修改任务
    modifyAssignmentNodeExecute(params, callback) {
        _dmApi.user.modifyAssignmentNodeExecute(params).then((res) => {
            if (res.code == 0) {
                if (callback) {
                    callback();
                }
                logic.getAssignmentByTopicId()

                // 进行记录日志
                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.other,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "议题任务",
                    "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中修改议题任务",
                    "sourceModule": "MENU-YTRW",
                })
            } else {
                _dmTool.tip.show(res.msg);
            }
        })
    },

};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 更新议题任务 */
        _dmWebsocket.on("issuesTask", function (_wsData) {
            if (_wsData.data) {
                // 重新加载议题任务
                if (dm.uiPageUrl.length != 0) {
                    if (dm.uiPageUrl[dm.uiPageUrl.length - 1].name == "YTRW") {
                        _dmStore.meeting.nowmeeting.topics.map((item) => {
                            if (item.id == _wsData.data.topicId) {
                                item.geTasks(item.id).then((res) => {
                                    if (res.code == 0) {
                                        view.dataFun({
                                            title: _dmStore.meeting.nowmeeting.meetingName,
                                            topic: _dmStore.meeting.nowmeeting.topics
                                        });
                                    } else {
                                        _dmTool.tip.show(res.msg);
                                    }
                                })
                            }
                        })
                    }
                }
            }
        });
    },
    send: {}
};

$(function () {
    /** 输出对象集合 */
    dm.addModule(moduleExport).then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmApi = objectArg.dmApi;
        _dmWebsocket = objectArg.dmWebsocket;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

/** 合并输出对象 */
let moduleExport = Object.assign(state, logic);
export default moduleExport;