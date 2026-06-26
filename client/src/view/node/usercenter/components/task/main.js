/** 个人中心用户任务 */
let _dmTool, _dmStore, _dmApi, _dmClient, _dmWebsocket;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    taskList: []
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#userTask",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {
        // 搜索输入
        keyword: "",
        // 筛选选择
        changeValueList: [],
        // 分页
        pageNo: 1,
        // 分页数量
        pageSize: 18,
        // 搜索内容
        searchTxt: '',
        // 筛选状态
        changeValueStatus: {
            initiated: {
                label: i18next.t("我发起的"),
                value: '1'
            },
            execute: {
                label: i18next.t("我执行的"),
                value: '2'
            },
        }
    },
    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).html(`<div id="userTask">
                <div class="userTaskHeader">
                    <div class="userTaskHeaderSearch">
                        <input type="text" placeholder="`+ i18next.t("搜索任务名称") + `" class="userTaskHeaderSearchInput" />
                    </div>
                    <div class="userTaskHeaderCheckBox">
                        <span class="userTaskHeaderBox">
                            <span class="taskHeaderCheckBox active" data-task=`+ view.state.changeValueStatus.initiated.value +`></span>
                            <span class="taskHeaderCheckBoxText">`+ i18next.t("我发起的") + `</span>
                        </span>
                        <span class="userTaskHeaderBox">
                            <span class="taskHeaderCheckBox active" data-task=`+ view.state.changeValueStatus.execute.value +`></span>
                            <span class="taskHeaderCheckBoxText">`+ i18next.t("我执行的") + `</span>
                        </span>
                    </div>
                </div>
                <div class="userTaskTop">
                    <div>`+ i18next.t("任务名称") + `</div>
                    <div>`+ i18next.t("开始时间") + `</div>
                    <div>`+ i18next.t("截止时间") + `</div>
                    <div>`+ i18next.t("发起人") + `</div>
                    <div>`+ i18next.t("进度") + `</div>
                </div>
                <div class="userTaskMain"></div>
            </div>`);
        }
    },
    /** 更新数据 */
    dataFun: function (obj) {
        state.taskList = obj.taskList;
        this.init(this.pSelf);
        this.showFun();
    },
    /** 显示框 */
    showFun: function () {
        $(this.self).addClass("active");
        this.domFun();
    },
    /** 隐藏 */
    hideFun: function (_destroy) {
        if ($(this.self)) {
            $(this.self).removeClass("active");
            $(this.self).remove();
        }
    },
    /** 数据可视化 */
    domFun: function () {
        var that = this;
        var taskStr = '';

        for (var i = 0; i < state.taskList.length; i++) {
            let statusT = (state.taskList[i].completionRate < 100 ? '0' : '1');
            taskStr += `
                <div class="userTaskItem" data-id="`+ state.taskList[i].id + `"data-index="` + [i] + `">
                    <div class="userTaskItemImg"><span class="status`+ statusT + `"></span></div>
                    <div class="userTaskItemMain">`+ state.taskList[i].title + `</div>
                    <div>`+ _dmTool.timeStatus.formatDate(state.taskList[i].createTime, 12) + `</div>
                    <div>` + _dmTool.timeStatus.formatDate(state.taskList[i].finishTime, 12) + `</div>
                    <div>` + state.taskList[i].initiateUserName + `</div>
                    <div>
                        <span class="status status`+ statusT + `">
                            <span><i style="width:` + (state.taskList[i].completionRate ? state.taskList[i].completionRate : 0) + `%;"></i></span>
                            ` + (state.taskList[i].completionRate ? state.taskList[i].completionRate : 0) + `%
                        </span>
                    </div>
                </div>
            `;
        }

        if (!taskStr) {
            taskStr = `
                <div class="notData">
                    <div class="notDataImg"></div>
                    <div class="notDataText">`+ i18next.t("暂无数据") + `</div>
                </div>
            `
        }

        $(that.self).find(".userTaskMain").html(taskStr);

        that.eventFun();
    },

    /** 加载功能按钮 */
    eventFun: function () {
        var that = this;
        // 点击
        var clickFun = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }

        // 筛选框点击
        var changeCheck = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("change", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }

        /** 点击任务 */
        clickFun(".userTaskItem", function (_this) {
            var tT = $(_this).attr("data-id");
            var index = $(_this).attr("data-index");
            that.trigger("openTask", { id: tT, index: index })
        })

        // 搜索任务
        var searchInputFun = $.debounce(1000, function () {
            var tT = $(that.self).find(".userTaskHeaderSearchInput").val();
            if (that.state.searchTxt != tT) {
                that.state.searchTxt = tT;
                that.trigger("userTaskHeaderSearchInput", { txt: tT })
            }
        })
        // 搜索框点击出现软键盘
        $(that.self).find(".userTaskHeaderSearchInput")
            .unbind()
            .focus("input propertychange", function () {
                searchInputFun();
            });

        // 限制键盘，禁原生
        _dmTool.keyBoard.show($(that.self).find(".userTaskHeaderSearchInput"));


        /** 复选框点击筛选 */
        clickFun(".userTaskHeaderBox", function (_this) {

            if ($(_this).find(".taskHeaderCheckBox").hasClass("active")) {
                $(_this).find(".taskHeaderCheckBox").removeClass("active");
            } else{
                $(_this).find(".taskHeaderCheckBox").addClass("active");
            }

            let changeValueList = [];
            $(that.self).find(".userTaskHeaderCheckBox").find(".active").each(function () {
                var changeValue = $(this).attr("data-task");
                changeValueList.push(changeValue);
            })

            that.trigger("userTaskHeaderCheckBoxInput", { changeValue: changeValueList })
        })
        {
            // 选择你想要监听滚动的div元素  
            var scrollDiv = $(that.self).find(".userTaskMain");

            // 监听div的滚动事件  
            scrollDiv.scroll(function () {
                // 获取div元素的高度  
                var divHeight = scrollDiv.height();

                // 获取div元素的滚动条滚动的距离  
                var scrollPosition = scrollDiv.scrollTop();

                // 获取div元素内部内容的总高度  
                var contentHeight = scrollDiv[0].scrollHeight;

                // 如果滚动到接近底部（例如，距离底部还有div高度的1/4），则加载更多内容  
                if (scrollPosition + divHeight >= contentHeight - divHeight / 10) {
                    if ($(that.self + " .userTaskMain .dataEnd").length > 0) {
                        return;
                    }
                    else {
                        // 加载数据提示
                        if ($(that.self + " .userTaskMain .dataLoading").length == 0) {
                            $(that.self + " .userTaskMain").append("<span class='dataLoading'>- " + i18next.t("更多数据加载中") + " -</span>");
                            that.state.pageNo++
                            logic.getAssignmentList(null, function (res) {
                                if (res.data.records.length > 0) {
                                    state.taskList = _dmApi.user.infoAssignmentList;
                                    that.setListHtml(res.data.records);
                                    // 重新计算div的高度和滚动位置，以便下一次能够正确加载更多内容  
                                    divHeight = scrollDiv.height();
                                    scrollPosition = scrollDiv.scrollTop();
                                    contentHeight = scrollDiv[0].scrollHeight;
                                    that.eventFun();
                                    $(that.self + " .userTaskMain").find(".dataLoading").remove();
                                } else {
                                    $(that.self + " .userTaskMain .dataLoading").html("- " + i18next.t("没有更多数据了") + " -").addClass("dataEnd").removeClass("dataLoading");
                                }
                            })
                        }
                    }

                }
            });
        }

    },

};

/** 模块业务 */
const logic = {
    /**
     * 显示界面
     * @param {String} _dom jquery容器对象
     * @param {Object} _data 数据传参
     */
    show(_dom, _data) {
        view.pSelf = _dom;

        view.state.changeValueList = ['1', '2'];

        view.state.pageNo = 1;

        logic.getAssignmentList(null, function () {
            view.dataFun({
                taskList: _dmApi.user.infoAssignmentList
            });
        })

        /** 点击任务 */
        view.on("openTask", function (args) {
            var params = {
                assignmentId: args.id
            }
            _dmApi.user.getAssignmentNodeList(params).then((res) => {
                if (res.code == 0) {

                    _dmTool.taskDetail.show(
                        // 当前任务
                        state.taskList[args.index],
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


        /** 搜索任务 */
        view.on("userTaskHeaderSearchInput", function (args) {
            view.state.keyword = args.txt;
            view.state.pageNo = 1;
            logic.getAssignmentList(null, function () {
                view.dataFun({
                    taskList: _dmApi.user.infoAssignmentList
                });
            })
        })

        // 筛选任务
        view.on("userTaskHeaderCheckBoxInput", function (args) {
            view.state.changeValueList = args.changeValue;
            view.state.pageNo = 1;
            logic.getAssignmentList(null, function () {
                view.dataFun({
                    taskList: _dmApi.user.infoAssignmentList
                });
            })
        })
    },
    // 获取任务列表
    getAssignmentList(param, callback) {

        var params = {
            "keyword": view.state.keyword,                 // 搜索
            "type": 1,                                  // 议题任务
            "pageNo": view.state.pageNo,
            "pageSize": view.state.pageSize,
            "initiateUserId": "",               // 发起任务的用户ID
            "dutyUserId": _dmApi.user.id,       // 负责人用户ID
            "executeUserId": "",                // 执行人用户id
        }

        if (param && param.pageNo) {
            params.pageNo = param.pageNo;
        }

        if (param && param.pageSize) {
            params.pageSize = param.pageSize;
        }


        // 没有筛选
        if (view.state.changeValueList.length == 0) {
            params.initiateUserId = "";
            params.executeUserId = "";
            params.dutyUserId = "";
        } else {
            view.state.changeValueList.map((item) => {
                switch (item) {
                    case view.state.changeValueStatus.initiated.value:
                        params.initiateUserId = _dmApi.user.id
                        break;

                    case view.state.changeValueStatus.execute.value:
                        params.executeUserId = _dmApi.user.id
                        break;

                    default:
                        break;
                }
            })
        }

        _dmApi.user.getAssignmentList(params).then((res) => {
            if (callback) {
                callback(res);
            }
        })
    },
    // 修改任务
    modifyAssignmentNodeExecute(params, callback) {
        _dmApi.user.modifyAssignmentNodeExecute(params).then((res) => {
            if (res.code == 0) {
                view.state.pageNo = 1;
                logic.getAssignmentList(null, function () {
                    view.dataFun({
                        taskList: _dmApi.user.infoAssignmentList
                    });
                    if (callback) {
                        callback();
                    }

                    // 进行记录日志
                    _dmApi.user.setUploadLog({
                        "logEvent": _dmApi.config.enums.logEventType?.edit,
                        "logLevel": _dmApi.config.enums.logLevelType?.info,
                        "logTitle": "议题任务",
                        "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中修改议题任务",
                        "sourceModule": "MENU-YTRW",
                    })
                })
            } else {
                _dmTool.tip.show(res.msg);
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
};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 更新议题任务 */
        _dmWebsocket.on("issuesTask", function (_wsData) {
            if ($(view.self).is(":visible")) {
                view.state.pageNo = 1;
                logic.getAssignmentList(null, function () {
                    view.dataFun({
                        taskList: _dmApi.user.infoAssignmentList
                    });
                })
            }
        });
    },
    send: {}
};

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmApi = objectArg.dmApi;
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmClient = objectArg.dmClient;
        _dmWebsocket = objectArg.dmWebsocket;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

export default logic;