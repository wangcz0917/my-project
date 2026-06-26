/** 审批详情 */
let _dmTool, _dmStore, _dmApi;

/** 页面样式 */
import './css/public.less';

const approveDetail = {
    // 窗体对象
    dialogObj: null,
    // 查看任务审批时展示的详情
    taskInfo: null,
    /**
     * 显示
     * @param {*} approveInfo 审批的数据
     * @param {*} res 查看任务审批时展示的详情
     * @param {*} workflowType 查看审批类型枚举
     * @param {*} meetingInfo 查看会议审批时展示的详情
     * @param {*} detailsType 查看会议审批时详情中的枚举项
     * @param {*} approveStatus 审批状态枚举项
     * @param {*} setModifyWorkApproval 审批回调
     * @param {*} detailMoreBack 会议点击查看议题、投票、流程
     */
    show: function (approveInfo, res, workflowType, meetingInfo, detailsType, approveStatus, setModifyWorkApproval, detailMoreBack) {

        var that = this;

        // 查看任务审批时展示的详情
        if (res) {
            that.taskInfo = res.data;
        }

        // 任务详情的部分展示内容
        var taskStr = ""

        // 审批类型
        var infoTypeText = "";
        // 时间
        var infoTime = "";
        // 人员
        var infoUser = "";

        switch (approveInfo.workflowType) {
            case workflowType.meeting.value:
                infoTypeText = "meeting";
                infoTime = meetingInfo ? (_dmTool.timeStatus.formatDate(meetingInfo.openTime, 4) + " - " + _dmTool.timeStatus.formatDate(meetingInfo.closeTime, 4)) : "-";
                infoUser = meetingInfo.originatorName;

                taskStr = `
                    <li>
                        <label>`+ i18next.t("发起人") + `</label>
                        <span>`+ meetingInfo.originatorName + `</span>
                    </li>
                    <li>
                        <label>`+ i18next.t("议题详情") + `</label>
                        <span>`+ i18next.t("议题数量：") + `<i>` + meetingInfo.userMeetingTopic.length + `` + i18next.t("个") + `</i></span>
                        <span class="detailsText" data_type=`+ detailsType.topics.value + `>` + i18next.t("查看详情") + `</span>
                    </li>
                    <li>
                        <label>`+ i18next.t("投票详情") + `</label>
                        <span>`+ i18next.t("投票数量：") + `<i>` + meetingInfo.voteList.length + `` + i18next.t("个") + `</i></span>
                        <span class="detailsText" data_type=`+ detailsType.vote.value + `>` + i18next.t("查看详情") + `</span>
                    </li>
                    <li>
                        <label>`+ i18next.t("审批记录") + `</label>
                        <span>`+ i18next.t("当前审批人：") + `<i>` + approveInfo.approvalName + `</i></span>
                        <span class="detailsText" data_type=`+ detailsType.record.value + `>` + i18next.t("查看详情") + `</span>
                    </li>
                `
                break;

            case workflowType.task.value:
                infoTypeText = "task";
                infoTime = _dmTool.timeStatus.formatDate(that.taskInfo.createTime, 12) + " - " + _dmTool.timeStatus.formatDate(that.taskInfo.finishTime, 12);
                infoUser = approveInfo.creatorName;

                taskStr = `
                    <li>
                        <label>`+ i18next.t("内容") + `</label>
                        <span>`+ (that.taskInfo.description || "-") + `</span>
                    </li>
                    <li>
                        <label>`+ i18next.t("执行人") + `</label>
                        <span>`+ that.taskInfo.executeUserName.join("、") + `</span>
                    </li>
                    <li>
                        <label>`+ i18next.t("所属议题") + `</label>
                        <span>`+ approveInfo.relationName + `</span>
                    </li>
                    <li>
                        <label>`+ i18next.t("审批记录") + `</label>
                        <span>`+ i18next.t("当前审批人：") + `<i>` + approveInfo.approvalName + `</i></span>
                        <span class="detailsText" data_type=`+ detailsType.record.value + `>` + i18next.t("查看详情") + `</span>
                    </li>
                `
                break;

            case workflowType.topics.value:
                infoTypeText = "topic";
                infoTime = _dmTool.timeStatus.formatDate(approveInfo.updateTime, 4);
                infoUser = approveInfo.creatorName;
                taskStr = `
                    <li>
                        <label>`+ i18next.t("审批记录") + `</label>
                        <span>`+ i18next.t("当前审批人：") + `<i>` + approveInfo.approvalName + `</i></span>
                        <span class="detailsText" data_type=`+ detailsType.record.value + `>` + i18next.t("查看详情") + `</span>
                    </li>
                `
                break;

            default:
                break;
        }
        var infoStr = `
            <div id="approveInfo">            
                <div class="approveInfoTopMain">
                    <div class="approveInfoTopMainImg `+ infoTypeText + `"></div>
                    <div class="approveInfoMainTxt">
                        <div class="approveInfoMainTxtTitle">
                            <span>`+ approveInfo.relationName + `</span>
                            <span class="status status`+ approveInfo.workflowApprovalStatus + `">` + (approveInfo.workflowApprovalStatus == approveStatus.pass.value ? i18next.t("已通过") : (approveInfo.workflowApprovalStatus == approveStatus.refuse.value ? i18next.t("已驳回") : i18next.t("待审批"))) + `</span>
                        </div>
                        <div class="approveInfoMainTxtmore">
                            <span class="time">`+ infoTime + `</span>
                            <span class="user">`+ (infoUser || "-") + `</span>
                        </div>
                    </div>
                </div>
                <div class="approveInfoList">
                    `+ taskStr + `
                </div>
                <div class="approveInfoEnd">
                    <label>`+ i18next.t("审批意见") + `</label>
                    <div>
                        <label><textarea class="approveOpinion" placeholder="`+ i18next.t("请输入审批意见") + `"></textarea></label>
                    </div>
                </div>
            </div>`;
        // <li class="approveText"><label>审批意见</label><span>`+ approveInfo.workflowApprovalOpinion + `</span></li>

        that.dialogObj = new _dmTool.formBox(
            "approveInfoBox",
            {
                title: i18next.t("审批详情"),
                formContent: infoStr,
                btn: [
                    {
                        t: "驳回",
                        style: "no",
                        fun: function () {
                            if (!$('.approveOpinion').val()) {
                                _dmTool.tip.show("请输入审批意见");
                                return
                            }
                            var formItem = {
                                "workflowApprovalStatus": approveStatus.refuse.value,  // 审批状态
                                "workflowApprovalOpinion": $('.approveOpinion').val().trim(),            // 审批备注
                                "workflowId": approveInfo.workflowId,                             // 工作流id
                                "approvalUser": _dmApi.user.id,                                    // 审批用户
                                "workflowNodeId": approveInfo.workflowNodeId,                      // 工作流节点id
                                "approvalId": approveInfo.id,                                      // 审批id
                                "relationId": approveInfo.relationId,                             // 所属会议/议题/任务id
                            }
                            // 回调事件
                            if (setModifyWorkApproval) {
                                setModifyWorkApproval(formItem);
                            }
                            that.hide();
                        }
                    },
                    {
                        t: "通过",
                        style: "yes",
                        fun: function () {
                            if (!$('.approveOpinion').val()) {
                                _dmTool.tip.show("请输入审批意见");
                                return
                            }
                            var formItem = {
                                "workflowApprovalStatus": approveStatus.pass.value,    // 审批状态
                                "workflowApprovalOpinion": $('.approveOpinion').val().trim(),            // 审批备注
                                "workflowId": approveInfo.workflowId,                             // 工作流id
                                "approvalUser": _dmApi.user.id,                                    // 审批用户
                                "workflowNodeId": approveInfo.workflowNodeId,                      // 工作流节点id
                                "approvalId": approveInfo.id,                                      // 审批id
                                "relationId": approveInfo.relationId,                             // 所属会议/议题/任务id
                            }
                            // 回调事件
                            if (setModifyWorkApproval) {
                                setModifyWorkApproval(formItem);
                            }
                            that.hide();
                        }
                    }
                ],
                // 初始化完成回调
                init: function () {
                    $(that.dialogObj.self).find(".approveText").show();

                    // 审批类型为待审批时不展示审批意见输入框
                    if (approveInfo.workflowApprovalStatus == approveStatus.pending.value) {
                        $(that.dialogObj.self).find(".approveInfoEnd").show();
                        $(that.dialogObj.self).find(".approveText").hide();
                    } else {
                        $(that.dialogObj.self).find(".approveInfoEnd").hide();
                        // 已审批过不展示通过按钮
                        $(that.dialogObj.self).find(".formBoxMainBtn").hide();
                    }

                    // 限制键盘，禁原生
                    _dmTool.keyBoard.show($(that.dialogObj.self).find(".approveOpinion"));

                    if (that.dialogObj && that.dialogObj.self) {
                        $(that.dialogObj.self).find(".detailsText").each(function (index) {
                            $(this).unbind().bind("click", $.debounce(dm.clickDelay, function () {
                                var detailType = Number($(this).attr("data_type"));
                                // 会议点击查看议题、投票、流程
                                if (detailMoreBack) {
                                    detailMoreBack(detailType)
                                }
                            }))
                        })
                    }
                },
                // 关闭
                close: function () {
                    // 同步关闭相关弹框
                    _dmTool.approveDetailProcess.hide();
                    _dmTool.approveDetailTopic.hide();
                    _dmTool.approveDetailVote.hide();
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

export default approveDetail;