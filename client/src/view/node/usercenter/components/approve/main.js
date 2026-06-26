/** 个人中心我的审批 */
let _dmTool, _dmStore, _dmApi, _dmClient, _dmWebsocket;;

/** 页面样式 */
import './css/public.less';

/** 模块数据 */
const state = {
    approveList: [],
};

/** 模块视图 */
const view = {
    /** 容器标识 */
    self: "#userApprove",
    /** 外层容器 */
    pSelf: null,
    /** 数据 */
    state: {
        // 筛选选中值
        workflowApprovalStatusList: [0, 1, 2],
        // 搜索
        keyword: "",
        // 分页
        pageNo: 1,
        // 分页数量
        pageSize: 18,
        // 切换类型
        approveTabRelationType: 0,
        // tab切换状态
        approveTabStatus: {
            meeting: {
                label: i18next.t("会议"),
                value: 0
            },
            task: {
                label: i18next.t("任务"),
                value: 4
            },
            topics: {
                label: i18next.t("议题"),
                value: 5
            },
        },
        // 审批列表workflowType用于判断是否是会议、议题、任务
        workflowType: {
            meeting: {
                label: i18next.t("会议"),
                value: 0
            },
            task: {
                label: i18next.t("任务"),
                value: 2
            },
            topics: {
                label: i18next.t("议题"),
                value: 3
            },
        },
        // 审批状态:
        approveStatus: {
            pass: {
                label: i18next.t("已通过"),
                value: 0
            },
            refuse: {
                label: i18next.t("已驳回"),
                value: 1
            },
            pending: {
                label: i18next.t("待审批"),
                value: 2
            },
        },
        // 会议详情
        meetingInfo: "",
        // 会议详情中议题、投票、审批的type
        detailsType: {
            topics: {
                label: i18next.t("议题详情"),
                value: 0
            },
            vote: {
                label: i18next.t("投票详情"),
                value: 2
            },
            record: {
                label: i18next.t("审批记录详情"),
                value: 3
            },
        },
        // 当前点击的会议id
        currentMeetingId: "",
        // 当前点击的任务id或者议题id
        currentTopicsTaskId: "",
        // 审批流程用户
        approvalCreatorName: "",
        // 审批流程详情数据
        approvalNodeList: [],
    },
    /** 初始化 */
    init: function (_dom) {
        if (!$(this.self).length) {
            $(_dom).html(`<div id="userApprove">
                <div class="userApproveHeader">
                    <div class="approveHeader">
                        <div class="userApproveTabBox">
                            <div data-permission='PERSONAL-APPROVE-MEETING' class="userApproveTabList userApproveTabListActive" data_type="`+ this.state.approveTabStatus.meeting.value + `">` + i18next.t("会议") + `</div>
                            <div data-permission='PERSONAL-APPROVE-TASK' class="userApproveTabList" data_type="`+ this.state.approveTabStatus.task.value + `">` + i18next.t("任务") + `</div>
                            <div data-permission='PERSONAL-APPROVE-TOPIC' class="userApproveTabList" data_type="`+ this.state.approveTabStatus.topics.value + `">` + i18next.t("议题") + `</div>
                        </div>
                        <div class="userApproveHeaderCheckBox">
                            <span class="userApproveHeaderBox">
                                <span class="approveHeaderCheckBox active" data-approve=`+ this.state.approveStatus.pass.value +`></span>
                                <span>` + i18next.t("已通过") + `</span>
                            </span>
                            <span class="userApproveHeaderBox">
                                <span class="approveHeaderCheckBox active" data-approve=`+ this.state.approveStatus.refuse.value +`></span>
                                <span>` + i18next.t("已驳回") + `</span>
                            </span>
                            <span class="userApproveHeaderBox">
                                <span class="approveHeaderCheckBox active" data-approve=`+ this.state.approveStatus.pending.value +`></span>
                                <span>` + i18next.t("待审批") + `</span>
                            </span>
                        </div>
                    </div>
                    <div class="userApproveTop">
                        <div>` + i18next.t("名称") + `</div>
                        <div>` + i18next.t("时间") + `</div>
                        <div class="relationTitle">` + i18next.t("发起人") + `</div>
                        <div>` + i18next.t("状态") + `</div>
                    </div>
                </div>
                <div class="userApproveMain"></div>
            </div>`);

            this.setApproveDot();
        }
    },
    /** 更新数据 */
    dataFun: function (obj) {
        state.approveList = obj.dataList;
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

        // 根据后台配置来显示隐藏功能
        $(that.self).find(".userApproveTabList").each((index,item)=>{
            if($(item).attr("data-permission") && _dmApi.user.participateRole.permiss.indexOf($(item).attr("data-permission"))==-1  ){
                $(item).hide()
            }
        })


        // 审批列表
        var approveStr = '';
        if (!state.approveList) {
            state.approveList = [];
        }
        // state.approveList = [{
        //     workflowType: view.state.workflowType.topics.value,
        //     relationId: 1,
        //     id: 2,
        //     creatorName: "asdfa",
        //     relationName: "asdfa",
        //     updateTime: "2024-01-01 12:00:00",
        //     workflowApprovalStatus: view.state.approveStatus.pass.value
        // }];
        for (var i = 0; i < state.approveList.length; i++) {
            // 列表图片展示
            switch (state.approveList[i].workflowType) {
                case view.state.workflowType.meeting.value:
                    state.approveList[i].type = "Meeting";
                    break;

                case view.state.workflowType.task.value:
                    state.approveList[i].type = "Task";
                    break;

                case view.state.workflowType.topics.value:
                    state.approveList[i].type = "Topics";
                    break;

                default:
                    break;
            }

            approveStr += `
                <div class="userApproveItem" data_relationId="`+ state.approveList[i].relationId + `" data_workflowType="` + state.approveList[i].workflowType + `" data_id="` + state.approveList[i].id + `" creator_name="` + state.approveList[i].creatorName + `">
                    <div class="userApproveItemImg"><span class="type`+ state.approveList[i].type + `"></span></div>
                    <div class="userApproveItemMain">`+ state.approveList[i].relationName + `</div>
                    <div>`+ _dmTool.timeStatus.formatDate(state.approveList[i].updateTime, 4) + `</div>
                    <div>` + state.approveList[i].creatorName + `</div>
                    <div><span class="status status`+ state.approveList[i].workflowApprovalStatus + `">` + (state.approveList[i].workflowApprovalStatus == view.state.approveStatus.pending.value ? i18next.t("未审批") : (state.approveList[i].workflowApprovalStatus == view.state.approveStatus.pass.value ? i18next.t("已通过") : i18next.t("已驳回"))) + `</span></div>
                </div>
            `;
        }

        if (!approveStr) {
            approveStr = `
                <div class="notData">
                    <div class="notDataImg"></div>
                    <div class="notDataText">`+ i18next.t("暂无数据") + `</div>
                </div>
            `
        }

        $(that.self).find(".userApproveMain").html(approveStr);

        that.eventFun();
    },

    // 设置列表数据html展示
    setListHtml: function (data) {
        var that = this;
        // 审批列表
        var approveStr = '';

        for (var i = 0; i < data.length; i++) {
            // 列表图片展示
            switch (data[i].workflowType) {
                case view.state.workflowType.meeting.value:
                    data[i].type = "Meeting";
                    break;

                case view.state.workflowType.task.value:
                    data[i].type = "Task";
                    break;

                case view.state.workflowType.topics.value:
                    data[i].type = "Topics";
                    break;

                default:
                    break;
            }

            approveStr += `
                <div class="userApproveItem" data_relationId="`+ data[i].relationId + `" data_workflowType="` + data[i].workflowType + `" data_id="` + data[i].id + `" creator_name="` + data[i].creatorName + `">
                    <div class="userApproveItemImg"><span class="type`+ data[i].type + `"></span></div>
                    <div class="userApproveItemMain">`+ data[i].relationName + `</div>
                    <div>`+ _dmTool.timeStatus.formatDate(data[i].updateTime, 4) + `</div>
                    <div>` + data[i].creatorName + `</div>
                    <div><span class="status status`+ data[i].workflowApprovalStatus + `">` + (data[i].workflowApprovalStatus == view.state.approveStatus.pending.value ? i18next.t("未审批") : (data.workflowApprovalStatus == view.state.approveStatus.pass.value ? i18next.t("已通过") : i18next.t("已驳回"))) + `</span></div>
                </div>
            `;
        }

        $(that.self).find(".userApproveMain").append(approveStr);
    },

    // 审批详情弹框
    approveMode: function (index, res) {
        var nowApprove = state.approveList[index];
        _dmTool.approveDetail.show(nowApprove, res, view.state.workflowType, view.state.meetingInfo, view.state.detailsType, view.state.approveStatus,
            // 审批回调
            function (formItem) {
                logic.modifyWorkApproval(formItem);
            },
            // 会议点击查看议题、投票、流程
            function (detailType) {
                switch (detailType) {
                    // 打开议题详情弹框
                    case view.state.detailsType.topics.value:
                        _dmTool.approveDetailTopic.show(view.state.meetingInfo);
                        break;

                    // 打开投票详情弹框
                    case view.state.detailsType.vote.value:
                        _dmTool.approveDetailVote.show(view.state.meetingInfo.voteList);
                        break;

                    // 打开审批流程弹框
                    case view.state.detailsType.record.value:

                        _dmTool.approveDetailProcess.show(view.state.approvalNodeList, view.state.approvalCreatorName);
                        break;

                    default:
                        break;
                }
            });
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
        // 选择筛选框
        var changeCheck = function (_obj, callback) {
            $(that.self).find(_obj).each(function (index) {
                $(this).unbind().bind("change", $.debounce(dm.clickDelay, function () {
                    callback(this, index);
                }))
            })
        }

        /** 点击审批 */
        clickFun(".userApproveItem", function (_this, _index) {
            var id = $(_this).attr("data_id");
            var relationId = $(_this).attr("data_relationId");
            var type = $(_this).attr("data_workflowType");
            that.state.approvalCreatorName = $(_this).attr("creator_name");
            that.trigger("openApprove", { id: id, type: type, index: _index, relationId: relationId })
        })

        /** 复选框点击筛选 */
        clickFun(".userApproveHeaderBox", function (_this) {

            if ($(_this).find(".approveHeaderCheckBox").hasClass("active")) {
                $(_this).find(".approveHeaderCheckBox").removeClass("active");
            } else{
                $(_this).find(".approveHeaderCheckBox").addClass("active");
            }

            let changeValueList = [];
            $(that.self).find(".userApproveHeaderCheckBox").find(".active").each(function () {
                var changeValue = $(this).attr("data-approve");
                changeValueList.push(Number(changeValue));
            })

            that.trigger("userApproveHeaderCheckBoxInput", { changeValue: changeValueList })
        })

        // 复选框点击筛选
        // changeCheck(".userApproveHeaderCheckBoxInput", function (_this) {

        //     var changeValue = [];
        //     $('.userApproveHeaderCheckBoxInput').each(function () {
        //         if ($(this).is(':checked')) {
        //             changeValue.push(Number($(this).attr('value')));
        //         } else {
        //         }
        //     });
        //     that.trigger("userApproveHeaderCheckBoxInput", { changeValue: changeValue })
        // })

        /** 点击切换类型 */
        clickFun(".userApproveTabList", function (_this, _index) {
            $(that.self).find(".userApproveTabList").each(function () {
                $(this).removeClass("userApproveTabListActive");
            });

            $(_this).addClass("userApproveTabListActive");
            var type = $(_this).attr("data_type");

            $(view.self).find(".relationTitle").html(i18next.t("发起人"));
            // 任务发起人改为创建人
            if (type == view.state.approveTabStatus.task.value) {
                $(view.self).find(".relationTitle").html(i18next.t("创建人"));
            }
            if (type == view.state.approveTabRelationType) {
                return
            }
            that.trigger("userApproveTabList", { type: type })
        })


        {
            // 选择你想要监听滚动的div元素  
            var scrollDiv = $(that.self).find(".userApproveMain");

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
                    if ($(that.self + " .userApproveMain .dataEnd").length > 0) {
                        return;
                    }
                    else {
                        // 加载数据提示
                        if ($(that.self + " .userApproveMain .dataLoading").length == 0) {
                            $(that.self + " .userApproveMain").append("<span class='dataLoading'>- " + i18next.t("更多数据加载中") + " -</span>");
                            that.state.pageNo++
                            // 请求审批列表
                            var params = {
                                "keyword": view.state.keyword,
                                "pageNo": view.state.pageNo,
                                "pageSize": view.state.pageSize,
                                "relationType": [view.state.approveTabRelationType],              // 类型
                                "workflowApprovalStatusList": view.state.workflowApprovalStatusList,      // 审批状态
                            }
                            _dmApi.user.getWorkApprovalList(params, true).then((res) => {
                                if (res.code == 0) {
                                    if (res.data.records.length > 0) {
                                        state.approveList = JSON.parse(JSON.stringify(_dmApi.user.infoApprovalList))
                                        that.setListHtml(res.data.records);
                                        // 重新计算div的高度和滚动位置，以便下一次能够正确加载更多内容  
                                        divHeight = scrollDiv.height();
                                        scrollPosition = scrollDiv.scrollTop();
                                        contentHeight = scrollDiv[0].scrollHeight;
                                        that.eventFun();
                                        $(that.self + " .userApproveMain").find(".dataLoading").remove();
                                    } else {
                                        $(that.self + " .userApproveMain .dataLoading").html("- " + i18next.t("没有更多数据了") + " -").addClass("dataEnd").removeClass("dataLoading");
                                    }
                                } else {
                                    _dmTool.tip.show(res.msg);
                                }
                            })
                        }
                    }

                }
            });
        }

    },
    // 设置tab待审批红点样式
    setApproveDot() {
        let that = this;
        $(view.self).find(".userApproveTabList").each(function () {
            let approveTabRelationType = $(this).attr("data_type");
            $(this).removeClass("userApproveDot");
            let workflowApprovalStatusList = [that.state.approveStatus.pending.value];
            let params = {
                approveTabRelationType: [approveTabRelationType],
                workflowApprovalStatusList,
                pageSize: 1,
            }
            logic.getWorkApprovalList(function (res) {
                if (res.data.records.length > 0) {
                    switch (res.data.records[0].workflowType) {
                        case view.state.workflowType.meeting.value:
                            $(view.self).find($('div[data_type="' + that.state.approveTabStatus.meeting.value + '"]')).addClass("userApproveDot");
                            break;

                        case view.state.workflowType.task.value:
                            $(view.self).find($('div[data_type="' + that.state.approveTabStatus.task.value + '"]')).addClass("userApproveDot");
                            break;

                        case view.state.workflowType.topics.value:
                            $(view.self).find($('div[data_type="' + that.state.approveTabStatus.topics.value + '"]')).addClass("userApproveDot");
                            break;

                        default:
                            break;
                    }
                }
            }, params)
        })
    },
    /** 议题展开闭合 */
    listClickFun: function (dom, i, t) {
        dm.listClickFun(dom, i, t);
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

        // 筛选选中值
        view.state.workflowApprovalStatusList = [0, 1, 2];
        // 初始化类型
        view.state.approveTabRelationType = 0;

        // 请求审批列表
        logic.getWorkApprovalList(function () {
            /** 数据初始化 */
            view.dataFun({
                dataList: JSON.parse(JSON.stringify(_dmApi.user.infoApprovalList))
            });
        })

        /** 点击审批 */
        view.on("openApprove", function (args) {
            // 为任务类型时请求任务详情
            if (args.type == view.state.workflowType.task.value) {
                // 置空会议id
                view.state.currentMeetingId = "";
                // 点击的任务id或者议题id
                view.state.currentTopicsTaskId = args.id;
                logic.getAssignmentByApprovalId(args.id, function (res) {
                    state.approveList[args.index].approvalName = res.data.approvalName;
                    view.approveMode(args.index, res);
                })
            } else if (args.type == view.state.workflowType.meeting.value) {          // 为会议类型时请求会议详情
                // 置空任务id或者议题id
                view.state.currentTopicsTaskId = "";
                // 点击的会议id
                view.state.currentMeetingId = args.relationId;
                logic.getMeetingDetail(args.relationId, function (res) {
                    state.approveList[args.index].approvalName = res.data.approvalName;
                    view.approveMode(args.index);
                })
            } else {
                // 置空会议id
                view.state.currentMeetingId = "";
                // 点击的任务id或者议题id
                view.state.currentTopicsTaskId = args.id;

                // 获取审批记录
                logic.getAllNodeList(function (result) {

                    state.approveList[args.index].approvalName = result.data.approvalName;

                    view.approveMode(args.index);
                })
            }
        })

        // 筛选审批
        view.on("userApproveHeaderCheckBoxInput", function (args) {
            view.state.workflowApprovalStatusList = args.changeValue;
            // 筛选状态为空时，不去请求接口，并清空数据
            if (view.state.workflowApprovalStatusList.length == 0) {
                view.dataFun({
                    dataList: []
                });
                return
            }
            logic.getWorkApprovalList(function () {
                view.dataFun({
                    dataList: JSON.parse(JSON.stringify(_dmApi.user.infoApprovalList))
                });
            })
        })

        // 点击切换类型
        view.on("userApproveTabList", function (args) {
            // 筛选状态为空时，不去请求接口，并清空数据
            if (view.state.workflowApprovalStatusList.length == 0) {
                view.dataFun({
                    dataList: []
                });
                return
            }
            view.state.approveTabRelationType = args.type;
            logic.getWorkApprovalList(function () {
                view.dataFun({
                    dataList: JSON.parse(JSON.stringify(_dmApi.user.infoApprovalList))
                });
            })
        })
    },
    // 获取审批列表
    getWorkApprovalList(callback, param) {
        view.state.pageNo = 1;
        $(view.self + " .userTaskMain").find(".dataLoading").remove();

        var params = {
            "keyword": view.state.keyword,
            "pageNo": view.state.pageNo,
            "pageSize": view.state.pageSize,
            "relationType": [view.state.approveTabRelationType],              // 类型
            "workflowApprovalStatusList": view.state.workflowApprovalStatusList,      // 审批状态
        }

        // 是否赋值改变渲染数据
        let isAssignment = true;
        if (param) {
            params.pageSize = param.pageSize;
            params.relationType = param.approveTabRelationType;
            params.workflowApprovalStatusList = param.workflowApprovalStatusList;
            isAssignment = false
        }
        _dmApi.user.getWorkApprovalList(params, isAssignment).then((res) => {
            if (callback) {
                callback(res);
            }

        })
    },
    // 根据审批id获取任务详情
    getAssignmentByApprovalId(approvalId, callback) {
        var params = {
            "approvalId": approvalId,
        }
        _dmApi.user.getAssignmentByApprovalId(params).then((res) => {
            if (res.code == 0) {

                // 获取审批记录
                logic.getAllNodeList(function (result) {
                    res.data.approvalName = result.data.approvalName;
                    if (callback) {
                        callback(res);
                    }
                })
            } else {
                _dmTool.tip.show(res.msg);
            }
        })
    },

    // 根据会议id获取会议详情
    getMeetingDetail(meetingId, callback) {
        for (let index = 0; index < _dmApi.user.infoApprovalList.length; index++) {
            let item = _dmApi.user.infoApprovalList[index];
            if (item.relationId == meetingId) {
                // 获取会议详情
                item.getDetail({ id: meetingId }).then((_data) => {
                    view.state.meetingInfo = _data.data;
                    // 获取会议议题、资料、人员
                    item.renewTopicsAndDatums().then(() => {
                        view.state.meetingInfo.userMeetingTopic = item.topics;
                        // 获取会议投票
                        item.getVotes().then(() => {
                            view.state.meetingInfo.voteList = item.votes;

                            logic.getAllNodeList(function (result) {
                                _data.data.approvalName = result.data.approvalName;

                                if (callback) {
                                    callback(_data);
                                }
                            })
                        })
                    })
                })
                break;
            }
        }
    },

    // 根据会议id获取会议审批流程/根据审批id获取任务，议题审批流程
    getAllNodeList(callback) {
        let params = {
            meetingId: view.state.currentMeetingId,
            approvalId: view.state.currentTopicsTaskId
        }
        _dmApi.user.getAllNodeList(params).then((res) => {
            if (res.code == 0) {
                let approvalName = i18next.t("无需审批");
                let approvalNames = [];
                res.data.map((item) => {
                    // 为审批类型和未进行审批时     workflowApprovalStatus 审批状态：0已通过   1已拒绝  2待审批
                    if (approvalNames.length == 0) {

                        if (item.workflowNodeAction == 1 && item.workflowApprovalResponse.workflowApprovalStatus == 0) {
                            approvalName = i18next.t("已处理");
                        }
                        if (item.workflowNodeAction == 1 && (item.workflowApprovalResponse.workflowApprovalStatus == 2)) {
                            JSON.parse(item.workflowNodeUser).map((item) => {
                                approvalNames.push(item.userName);
                            })

                            approvalName = approvalNames.join(",")
                        }
                    }

                })

                view.state.approvalNodeList = res.data;

                res.data.approvalName = approvalName;
                if (callback) {
                    callback(res);
                }
            } else {
                _dmTool.tip.show(res.msg);
            }
        })
    },

    // 进行审批
    modifyWorkApproval(params) {
        var params = {
            "workflowApprovalStatus": params.workflowApprovalStatus,     // 审批状态
            "workflowApprovalOpinion": params.workflowApprovalOpinion,   // 审批备注
            "workflowId": params.workflowId,                             // 工作流id
            "approvalUser": params.approvalUser,                          // 审批用户
            "workflowNodeId": params.workflowNodeId,                      // 工作流节点id
            "approvalId": params.approvalId,                              // 审批id
            "relationId": params.relationId,                              // 所属会议/议题/任务id

        }
        _dmApi.user.modifyWorkApproval(params).then((res) => {
            if (res.code == 0) {
                _dmTool.tip.show("审批成功");
                logic.getWorkApprovalList(function () {
                    /** 数据初始化 */
                    view.dataFun({
                        dataList: JSON.parse(JSON.stringify(_dmApi.user.infoApprovalList))
                    });
                })
                // 获取是否有待审批数据
                _dmApi.user.getIsApprovalFlag(function () {
                    _dmTool.topMenu.setApproveDotFun();
                })

                let relationName = "";
                dmApi.user.infoApprovalList.map((item)=>{
                    if (item.approvalId == params.approvalId) {
                        relationName = item.relationName;
                    }
                })

                switch (view.state.workflowType) {
                    case view.state.workflowType.meeting.value:
                        relationName + "会议";
                        break;

                    case view.state.workflowType.task.value:
                        relationName + "任务";
                        break;

                    case view.state.workflowType.topics.value:
                        relationName + "议题";
                        break;
                }

                _dmApi.user.setUploadLog({
                    "logEvent": _dmApi.config.enums.logEventType?.edit,
                    "logLevel": _dmApi.config.enums.logLevelType?.info,
                    "logTitle": "审批",
                    "logMemo": _dmApi.user.nickname + "审批" + relationName,
                    "sourceModule": "PERSONAL-APPROVE",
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
    }
};

/** 模块通信 */
const socket = {
    listen: function () {
        /** 会议状态发生变化 */
        _dmWebsocket.on("changeMeetingInfo", function (_wsData) {
            if ($(view.self).is(":visible")) {
                // 请求审批列表
                logic.getWorkApprovalList(function () {
                    /** 数据初始化 */
                    view.dataFun({
                        fileList: JSON.parse(JSON.stringify(_dmApi.user.infoApprovalList))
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
        _dmWebsocket = objectArg.dmWebsocket;
        /** 合并事件监听 */
        Object.assign(view, _dmTool.triggerBind());
        // 初始化
        socket.listen();
    });
});

export default logic;