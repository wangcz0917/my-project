/** 任务详情 */
let _dmTool, _dmStore, _dmApi;

/** 页面样式 */
import './css/public.less';

const taskDetail = {
    // 窗体对象
    dialogObj: null,
    // 任务状态
    taskStatus: {
        complete: {
            label: i18next.t("已完成"),
            value: 1
        },
        incomplete: {
            label: i18next.t("未完成"),
            value: 2
        },
    },
    /**
     * 显示
     * @param {*} _task 当前任务对象
     * @param {*} _userTaskInfo 执行人情况
     * @param {*} _callback 回调
     */
    show: function (_task, _userTaskInfo, _callback) {

        var that = this;
        // 执行人名称
        var taskExecutorNames = [];
        _userTaskInfo.map((item) => {
            taskExecutorNames.push(item.assignmentNodeExecuteListResponses[0].executeUserName);
        })

        // 个人的执行状态、进度、和简介
        var taskInfoStatusHtml = "";

        for (let index = 0; index < _userTaskInfo.length; index++) {

            // 执行人的执行列表
            var assignmentNodeExecuteListResponses = _userTaskInfo[index].assignmentNodeExecuteListResponses[0];

            // 执行人是自己时才可以更改任务状态
            if (!taskInfoStatusHtml && assignmentNodeExecuteListResponses.executeUserId == _dmApi.user.id && (_task.status == that.taskStatus.complete.value || _task.status == that.taskStatus.incomplete.value)) {
                var radioStatus1 = "";
                var radioStatus2 = "";
                if (assignmentNodeExecuteListResponses.complateRate == 100) {
                    radioStatus1 = "checked";
                } else {
                    radioStatus2 = "checked";
                }

                taskInfoStatusHtml = `
                    <div class="taskInfoStatus">
                        <label>`+ i18next.t("个人任务状态") + `</label>
                        <div>
                            <label><input type="radio" class="radioStatus" name="radioStatus" value="`+ that.taskStatus.complete.value + `"` + radioStatus1 + `>` + i18next.t("已完成") + `</label>
                            <label><input type="radio" class="radioStatus" name="radioStatus" value="`+ that.taskStatus.incomplete.value + `"` + radioStatus2 + `>` + i18next.t("未完成") + `</label>
                        </div>
                    </div>
                    <div class="taskInfoSchedule">
                        <label class="scheduleText">`+ i18next.t("个人完成进度") + `</label>
                        <div class="scheduleBox">
                            <label>
                                <input type="text" class="complateRateNumber" value="`+ assignmentNodeExecuteListResponses.complateRate + `" placeholder="` + i18next.t("请输入") + `" value="">
                                <span class="scheduleLine"></span>
                                %
                            </label>
                        </div>
                    </div>
                    <div class="taskInfoUser">
                        <label>`+ i18next.t("转交人") + `</label>
                        <div>
                            <label><input type="text" placeholder="`+ i18next.t("请选择任务转交人") + `" disabled></label>
                        </div>
                    </div>
                    <div class="taskInfoEnd">
                        <label>`+ i18next.t("完成情况") + `</label>
                        <div>
                            <label><textarea class="completeRemark" placeholder="`+ i18next.t("请简要描述任务完成情况") + `">` + assignmentNodeExecuteListResponses.completeRemark + `</textarea></label>
                        </div>
                    </div>
                `
            }
        }

        let statusT = (_task.completionRate < 100 ? '0' : '1');

        var infoStr = `
            <div id="taskInfo" class="listpageMain">
                <div class="itemLi">
                    <div class="itemLiTop">
                        <div class="itemLiTopMain">
                            <div class="itemLiTopMainImg status`+ statusT + `"></div>
                            <div class="itemLiTopMainTxt">
                                <div class="itemLiTopMainTxtTitle">`+ _task.title + `</div>
                                <div class="itemLiTopMainTxtmore">
                                    <span class="time">`+ _dmTool.timeStatus.formatDate(_task.createTime, 4) + " - " + _dmTool.timeStatus.formatDate(_task.finishTime, 4) + `</span>
                                    <span class="user">`+ (_task.initiateUserName ? _task.initiateUserName : "-") + `</span>
                                </div>
                            </div>
                        </div>
                        <div class="itemLiTopBtn">
                            <div class="itemLiTopBtnIcon"></div>
                        </div>
                    </div>
                    <div class="taskInfoList itemLiMainF">                    
                        <li><label>`+ i18next.t("所属议题") + `</label><span>` + _userTaskInfo[0].topicName + `</span></li>
                        <li>
                            <label>`+ i18next.t("任务进度") + `</label>
                            <span>
                                `+ i18next.t("当前进度：") + `<span class="status` + statusT + `">` + (_task.completionRate ? _task.completionRate : 0) + `%</span>
                                <div class="historyDetails">`+ i18next.t("查看详情") + `</div>
                            </span>                            
                        </li>
                        <li><label>`+ i18next.t("执行人") + `</label><span>` + (taskExecutorNames.join("、")) + `</span></li>
                        <li><label>`+ i18next.t("内容") + `</label><span>` + (_task.description ? _task.description : "-") + `</span></li>
                    </div>
                </div>
                `+ taskInfoStatusHtml + `
            </div>`;

        that.dialogObj = new _dmTool.formBox(
            "taskInfoBox",
            {
                title: i18next.t("任务详情"),
                formContent: infoStr,
                btn: [
                    {
                        t: "提交",
                        style: "submit",
                        fun: function () {
                            // 状态
                            var selectedValue = $(that.dialogObj.self).find(".radioStatus:checked").val();
                            // 备注
                            var completeRemark = $(that.dialogObj.self).find('.completeRemark').val();
                            var complateRate = "";
                            // 未完成状态时输入进度
                            if (selectedValue == that.taskStatus.incomplete.value) {
                                complateRate = $(that.dialogObj.self).find('.complateRateNumber').val();
                                if (isNaN(Number(complateRate))) {
                                    _dmTool.tip.show("请输入数字");
                                    return
                                }

                                if (complateRate > 100 || complateRate < 0) {
                                    _dmTool.tip.show("请输入0-100的数字");
                                    return
                                }
                            } else {
                                complateRate = 100;
                            }

                            var assignmentNodeId = "";
                            var nodePkid = "";
                            _userTaskInfo.map((item) => {
                                // 执行人id和执行人列表的人一致时获取任务执行节点id和任务id
                                if (item.assignmentNodeExecuteListResponses[0].executeUserId == _dmApi.user.id) {
                                    assignmentNodeId = item.assignmentNodeExecuteListResponses[0].assignmentNodeId;
                                    nodePkid = item.assignmentNodeExecuteListResponses[0].id;
                                }
                            })

                            var taskStep = {
                                assignmentNodeExecute: {
                                    "assignmentNodeId": assignmentNodeId,     // 任务执行节点id
                                    "executeUserId": _dmApi.user.id,          // 执行人id
                                    "completeStatus": selectedValue,          // 完成状态  1:未完成  2：已完成
                                    "complateRate": complateRate,             // 进度
                                    "completeRemark": completeRemark,         // 备注
                                    "pkid": nodePkid,                         // 任务的id
                                },
                                assignmentNodeExecuteRecord: {
                                    "nodeExecuteId": nodePkid,                // 任务的id
                                    "recordRate": complateRate,               // 执行进度
                                    "remark": completeRemark                  // 备注
                                }
                            }
                            if (_callback) {
                                _callback(taskStep);
                            }
                        }
                    },
                ],
                // 初始化完成回调
                init: function () {
                    // 不是执行人不展示提交按钮
                    if (!taskInfoStatusHtml) {
                        $(that.dialogObj.self).find(".submit").hide();
                    }

                    // 默认不显示转交人选项
                    $(that.dialogObj.self).find(".taskInfoUser").hide();

                    // 已完成状态不显示输入进度
                    var selectedValue = $('.radioStatus:checked').val();

                    if (selectedValue == that.taskStatus.complete.value) {
                        $(that.dialogObj.self).find(".taskInfoSchedule").hide();
                    }

                    // 审批和未审批状态不显示
                    if (_task.status != that.taskStatus.complete.value && _task.status != that.taskStatus.incomplete.value) {
                        $(that.dialogObj.self).find(".submit").hide();
                    }

                    // 任务状态切换
                    $(that.dialogObj.self).find(".radioStatus").on("change", function () {
                        let radioVal = $(this).val();
                        if (radioVal == that.taskStatus.complete.value) {
                            $(that.dialogObj.self).find(".taskInfoSchedule").hide();
                        } else if (radioVal == that.taskStatus.incomplete.value) {
                            // 状态未完成时展示输入进度
                            $(that.dialogObj.self).find(".taskInfoSchedule").show();
                        }
                        else {
                            $(that.dialogObj.self).find(".taskInfoUser").hide();
                            $(that.dialogObj.self).find(".taskInfoUser input").val("");
                        }
                    });

                    // 限制键盘，禁原生
                    _dmTool.keyBoard.show($(that.dialogObj.self).find(".complateRateNumber"));
                    _dmTool.keyBoard.show($(that.dialogObj.self).find(".completeRemark"));

                    // 任务详情点击
                    $(that.dialogObj.self).find(".historyDetails").each(function (index) {
                        $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                            var flagIndex = 0;
                            // 历史执行数据
                            var executeRecordList = [];
                            // 根据执行人来请求执行人详情接口
                            var getUserTaskInfo = _userTaskInfo.map((item, index) => {
                                var params = {
                                    assignmentNodeExecuteId: item.assignmentNodeExecuteListResponses[0].id
                                }
                                return _dmApi.user.getAssignmentNodeExecute(params).then((result) => {
                                    if (result.code == 0) {
                                        flagIndex++
                                        // 执行人弹框节点id等于执行人历史节点id时存放数据,防止数据混乱
                                        if (item.assignmentNodeExecuteListResponses[0].assignmentNodeId == result.data.assignmentNodeId) {
                                            executeRecordList.push({
                                                _index: index,
                                                company: item.assignmentNodeExecuteListResponses[0].company,
                                                userRank: item.assignmentNodeExecuteListResponses[0].userRank,
                                                executeUserName: item.assignmentNodeExecuteListResponses[0].executeUserName,
                                                list: result.data,
                                            })
                                        }
                                        // 请求完毕后打开执行人历史弹框
                                        if (flagIndex >= _userTaskInfo.length) {
                                            executeRecordList.sort(function (a, b) {
                                                return a._index - b._index
                                            })
                                        }

                                    } else {
                                        _dmTool.tip.show(res.msg);
                                    }
                                })
                            })
                            Promise.all(getUserTaskInfo).then(() => {
                                /** 点击查看详情窗口容器 */
                                _dmTool.taskHistory.show(executeRecordList);
                            })
                        }))
                    })

                    setTimeout(() => {
                        // 初始化折叠面板
                        dm.listClickFun($(that.dialogObj.self), 0, true);
                    }, 200);

                    // 执行历史点击 任务展开
                    $(that.dialogObj.self).find(".itemLiTop").each(function (_index) {
                        $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                            dm.listClickFun($(that.dialogObj.self), _index)
                        }))
                    })

                },
                // 关闭弹框
                close: function () {
                    _dmTool.taskHistory.hide();
                }
            });
    },
    // 关闭
    hide: function () {
        if (this.dialogObj) {
            this.dialogObj.hideFun();
        }
    }
}

$(function () {
    dm.pageInit().then((objectArg) => {
        _dmTool = objectArg.dmTool;
        _dmStore = objectArg.dmStore;
        _dmApi = objectArg.dmApi;
    });
})

export default taskDetail;