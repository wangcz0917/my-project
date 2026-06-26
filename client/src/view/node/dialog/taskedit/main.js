/** 任务编辑 */
let _dmTool, _dmStore, _dmApi;

/** 页面样式 */
import './css/public.less';

const taskEdit = {
    // 窗体对象
    dialogObj: null,
    // 是否有审批人
    isApprovalUser: false,
    // 选中的负责人id
    selectedApproveId: [],
    // 选中的执行人ids
    selectedExecutorIds: [],
    // 是否满足条件可以进行提交任务
    isAdoptFlag: false,
    // 表单
    formItem: {
        title: "",                         // 任务名称
        execUserIds: "",                   // 执行人
        finishTime: "",                     // 任务截至时间
        description: "",                    // 任务描述
        type: 1,                            // 一般任务
        relationId: "",                     // 议题id
        relationType: 2,                    // 议题任务
        approvalUserIds: "",                // 选择的审批人
        initiateUserId: "",                 // 发起人
        dutyUserId: "",                     // 负责人
    },

    /**
     * 显示
     * @param {*} _taskStateEnum 状态枚举
     * @param {*} _taskStateIndex 状态枚举值
     * @param {*} _id 当前议题id
     * @param {*} _callback 回调
     */
    show: function (_taskStateEnum, _taskStateIndex, _id, _callback) {

        var that = this;
        // 重置选择的执行人
        that.selectedExecutorIds = [];
        // 重置选择的审批人
        that.selectedApproveId = [];
        var topicTitle = "";
        _dmStore.meeting.nowmeeting.topics.map((item) => {
            if (item.id == _id) {
                topicTitle = item.title
            }
        })

        var infoStr = `
            <div id="taskInfoEdit">
                <div class="taskInfoTitle">`+ topicTitle + `</div>                    
                <div class="taskInfoInput taskInfoName isSure">
                    <label>`+ i18next.t("任务名称") + `</label>
                    <div>
                        <label><input class="taskName" type="text" placeholder="`+ i18next.t("请输入任务名称") + `"></label>
                    </div>
                </div>
                <div class="taskInfoInput taskInfoHost isSure">
                    <label>`+ i18next.t("审批人") + `</label>
                    <div>
                        <label class="selectBtn"><input type="text" placeholder="`+ i18next.t("请选择任务审批人") + `" disabled></label>
                    </div>
                </div>
                <div class="taskInfoInput taskInfoUsers isSure">
                    <label>`+ i18next.t("执行人") + `</label>
                    <div>
                        <label class="selectBtn"><input type="text" placeholder="`+ i18next.t("请选择任务执行人") + `" disabled></label>
                    </div>
                </div>
                <div class="taskInfoInput taskInfoTime isSure">
                    <label>`+ i18next.t("截止时间") + `</label>
                    <div>
                        <label class="selectBtn"><input type="text" placeholder="`+ i18next.t("请选择截止时间") + `" disabled title="` + i18next.t("选择截止时间") + `"></label>
                    </div>
                </div>
                <div class="taskInfoInput taskInfoTxt">
                    <label>`+ i18next.t("内容") + `</label>
                    <div>
                        <label><textarea class="taskContent" placeholder="`+ i18next.t("请简要描述任务内容") + `"></textarea></labe>
                    </div>
                </div>
            </div>`;

        var btn = [];
        // 1：为新增  2：审批   3：修改  4：查看
        switch (_taskStateIndex) {
            // 新增
            case _taskStateEnum.add:
                btn = [
                    {
                        t: "提交",
                        style: "submit",
                        fun: function () {
                            that.setParamsFun(_id);

                            if (that.isAdoptFlag) {
                                that.hide();
                                // 回调事件
                                that.addAssignment(that.formItem, function () {
                                    if (_callback) {
                                        _callback();
                                    }

                                    // 进行记录日志
                                    _dmApi.user.setUploadLog({
                                        "logEvent": _dmApi.config.enums.logEventType?.add,
                                        "logLevel": _dmApi.config.enums.logLevelType?.info,
                                        "logTitle": "议题任务",
                                        "logMemo": _dmApi.user.nickname + "在" + _dmStore.meeting.nowmeeting.meetingName + "会议中增加议题任务",
                                        "sourceModule": "MENU-YTRW",
                                    })
                                });
                            }
                        }
                    }
                ]
                break;

            // 审批
            case _taskStateEnum.approve:
                btn = [
                    {
                        t: "驳回",
                        style: "no",
                        fun: function () {
                            that.hide();
                            // 回调事件
                        }
                    },
                    {
                        t: "通过",
                        style: "yes",
                        fun: function () {
                            that.hide();
                            // 回调事件
                        }
                    }
                ]
                break;

            // 修改
            case _taskStateEnum.edit:
                btn = [
                    {
                        t: "提交",
                        style: "submit",
                        fun: function () {
                            that.setParamsFun(_id);

                            if (that.isAdoptFlag) {
                                that.hide();
                                // 回调事件
                                that.addAssignment(that.formItem, function () {
                                    if (_callback) {
                                        _callback();
                                    }
                                });
                            }
                        }
                    }
                ]
                break;

            // 查看
            case _taskStateEnum.look:
                btn = [
                    {
                        t: "删除",
                        style: "del",
                        fun: function () {
                            that.hide();
                            // 回调事件
                        }
                    },
                ]
                break;
            default:
                break;
        }

        that.dialogObj = new _dmTool.formBox(
            "taskEditBox",
            {
                title: i18next.t("新增任务"),
                formContent: infoStr,
                btn: btn,
                // 初始化完成回调
                init: function () {
                    // 根据议题id获取到是否需要审批人
                    $(that.dialogObj.self).find(".taskInfoHost").hide();
                    that.getIsApprovalUser({ relationId: _id }, function (res) {
                        that.isApprovalUser = res.data;
                        if (res.data) {
                            $(that.dialogObj.self).find(".taskInfoHost").show();
                        }
                    });

                    // 审批人
                    $(that.dialogObj.self).find(".taskInfoHost").unbind().bind("click", function () {
                        // 选择人员
                        dm.showModule("XZYH", {
                            // 是否为多选
                            mulType: false,
                            // 用户集合
                            data: _dmStore.user.userList,
                            // 已选中用户id
                            userIds: [that.selectedApproveId],
                            // 回调事件
                            callback: function (ids) {

                                that.selectedApproveId = ids[0];
                                var nameStr = "";
                                for (var j = 0; j < _dmStore.user.userList.length; j++) {
                                    if (_dmStore.user.userList[j].id == ids[0]) {
                                        nameStr = _dmStore.user.userList[j].nickname;
                                    }
                                }
                                $(that.dialogObj.self).find(".taskInfoHost").find("input").val(nameStr);
                            }
                        });
                    });
                    // 执行人
                    $(that.dialogObj.self).find(".taskInfoUsers").show().unbind().bind("click", function () {
                        // 选择人员
                        dm.showModule("XZYH", {
                            // 是否为多选
                            mulType: true,
                            // 用户集合
                            data: _dmStore.user.userList,
                            // 已选中用户id
                            userIds: that.selectedExecutorIds,
                            // 回调事件
                            callback: function (ids) {

                                that.selectedExecutorIds = ids;
                                var nameStr = [];
                                for (var j = 0; j < _dmStore.user.userList.length; j++) {
                                    for (var i = 0; i < ids.length; i++) {
                                        if (_dmStore.user.userList[j].id == ids[i]) {
                                            nameStr.push(_dmStore.user.userList[j].nickname)
                                        }
                                    }
                                }
                                $(that.dialogObj.self).find(".taskInfoUsers").find("input").val(nameStr.join(","));
                            }
                        });
                    });
                    // 截止时间
                    $(that.dialogObj.self).find(".taskInfoTime").show().unbind().bind("click", function () {
                        $(this).find("input").datePicker({
                            showHandler: function (ctx) {
                                //   console.log("显示时间选择器:",ctx);
                            },
                            hideHandler: function (ctx) {
                                //   console.log("隐藏时间选择器:",ctx);
                            },
                            changeHandler: function (vals, ctx) {
                                //   console.log("时间改变:",vals,ctx);
                            },
                            okHandler: function (vals, ctx) {
                                //   console.log("确定选择:",vals,ctx);
                                $(that.dialogObj.self).find(".taskInfoTime input").val(vals[0] + '-' + vals[1] + '-' + vals[2] + ' ' + vals[3] + ':' + vals[4]);
                            },
                            cancelHandler: function (ctx) {
                                // console.log("取消选择:", ctx);
                            }
                        });
                    });

                    // 限制键盘，禁原生
                    _dmTool.keyBoard.show($(that.dialogObj.self).find(".taskName"));
                    _dmTool.keyBoard.show($(that.dialogObj.self).find(".taskContent"));
                }
            });
    },
    // 关闭
    hide: function () {
        if (this.dialogObj) {
            this.dialogObj.hideFun();
        }
    },
    // 议题任务所需参数
    setParamsFun: function (id) {
        var that = this;
        // 议题任务所需参数
        that.isAdoptFlag = false;
        if (!$(that.dialogObj.self).find(".taskName").val()) {
            _dmTool.tip.show("请输入任务名称");
            return
        }

        if (that.isApprovalUser && that.selectedApproveId.length == 0) {
            _dmTool.tip.show("请选择审批人");
            return
        }

        if (that.selectedExecutorIds && that.selectedExecutorIds.length == 0) {
            _dmTool.tip.show("请选择执行人");
            return
        }

        if (!$(that.dialogObj.self).find(".taskInfoTime input").val()) {
            _dmTool.tip.show("请选择任务截至时间");
            return
        }
        let taskInfoTime = new Date($(that.dialogObj.self).find(".taskInfoTime input").val()).getTime();
        if (taskInfoTime < _dmTool.timeStatus.sysTime) {
            _dmTool.tip.show("截至时间不能小于当前时间");
            return
        }

        that.isAdoptFlag = true;

        that.formItem = {
            title: $(that.dialogObj.self).find(".taskName").val(),                         // 任务名称
            execUserIds: that.selectedExecutorIds,                                      // 执行人
            finishTime: $(that.dialogObj.self).find(".taskInfoTime input").val(),           // 任务截至时间
            description: $(that.dialogObj.self).find(".taskContent").val(),                 // 任务描述
            type: 1,                                                                     // 一般任务
            relationId: id,                                                              // 议题id
            relationType: 2,                                                             // 议题任务
            approvalUserIds: that.selectedApproveId,                                     // 选择的审批人
            initiateUserId: _dmApi.user.id,                                              // 发起人
            dutyUserId: that.selectedApproveId,                                          // 负责人为审批人
        }
    },

    // 增加议题接口
    addAssignment(params, callback) {
        var that = this;
        // 找到议题下所属议题的新增议题任务接口
        _dmStore.meeting.nowmeeting.topics.map((item) => {
            if (item.id == params.relationId) {
                item.addAssignment(params).then((res) => {
                    if (res.code == 0) {
                        if (callback) {
                            callback();
                        }
                    } else {
                        _dmTool.tip.show(res.msg);
                    }
                })
            }
        })
    },

    // 增加议题任务时是否需要审批人
    getIsApprovalUser(params, callback) {
        // 找到议题下所属议题的新增议题任务接口
        _dmStore.meeting.nowmeeting.topics.map((item) => {
            if (item.id == params.relationId) {
                item.getIsApprovalUser(params).then((res) => {
                    if (res.code == 0) {
                        if (callback) {
                            callback(res);
                        }
                    } else {
                        _dmTool.tip.show(res.msg);
                    }
                })
            }
        })
    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmApi = objectArg.dmApi;
    });
})

export default taskEdit;