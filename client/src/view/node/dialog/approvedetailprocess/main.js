/** 审批流程 */
let _dmTool, _dmStore, _dmApi;

/** 页面样式 */
import './css/public.less';

const approveDetailProcess = {
    // 窗体对象
    dialogObj: null,
    // 审批记录弹框的vue注册对象
    vm: null,
    /**
     * 显示
     * @param {*} approvalProcessList 流程对象
     * @param {*} approvalCreatorName 创建用户
     */
    show: function (approvalProcessList, approvalCreatorName) {

        var that = this;
        /** 是否已初始化过，load页面时是否需要重复初始化 */
        that.vm = Vue.createApp({
            data() {
                return {
                    // 审批记录数据
                    approveRecordList: [],
                    // 流程分类
                    workflowNodeActionObj: {
                        promoter: {
                            label: i18next.t("发起人"),
                            value: 0
                        },
                        approve: {
                            label: i18next.t("审批人"),
                            value: 1
                        },
                        inform: {
                            label: i18next.t("知会人"),
                            value: 2
                        },
                    },
                    // 审批类型分类
                    workflowNodeTypeObj: {
                        appoint: {
                            label: i18next.t("指定人员审批"),
                            value: 0
                        },
                        topicTasksAppoint: {
                            label: i18next.t("议题任务指定人员审批"),
                            value: 1
                        },
                        leader: {
                            label: i18next.t("发起人部门领导审批"),
                            value: 2
                        },
                        secretary: {
                            label: i18next.t("会议秘书审批"),
                            value: 3
                        },
                        department: {
                            label: i18next.t("上级部门审批"),
                            value: 4
                        },
                        roomAdmin: {
                            label: i18next.t("会议室管理员审批"),
                            value: 5
                        },
                        headUser: {
                            label: i18next.t("会议类型负责人审批"),
                            value: 6
                        },
                    },
                    // 流程处理状态
                    workflowNodeStatusObj: {
                        pending: {
                            label: i18next.t("待处理"),
                            value: 0,
                        },
                        processed: {
                            label: i18next.t("已处理"),
                            value: 1,
                        }
                    },
                    // 审批状态
                    approveStateObj: {
                        initiateApprove: {
                            label: i18next.t("已发起"),
                            value: 0,
                        },
                        processedApprove: {
                            label: i18next.t("已通过"),
                            value: 1,
                        },
                        refuseApprove: {
                            label: i18next.t("已拒绝"),
                            value: 2,
                        },
                        pendingApprove: {
                            label: i18next.t("待审批"),
                            value: 3,
                        },
                    }
                }
            },
            template: `
                <div id="approveAecordBox">
                    <div class="aecordListBox">
                        <div class="aecordList" v-for="item,index in approveRecordList" :key="index">
                            <div class="aecordListLeft">
                                <div class="aecordPhotoBox">
                                    <div class="aecordPhoto"></div>
                                    <div :class="'approveStateImg'+  (item.updateTime?' alreadyApprove':' waitApprove')"></div>

                                </div>
                                <div class="approveUser">
                                    <div class="approveTitle">
                                        <span>{{ item.typeTitle }}</span>
                                        <span :class="'approveState' + ' approveState'+item.approveState" v-if="item.workflowApprovalStatusText">{{ item.workflowApprovalStatusText }}</span>
                                    </div>
                                    <div class="userBox">
                                        <span class="userIcon"></span>
                                        <span class="userNmae">{{ item.userNames }}</span>
                                    </div>
                                </div>
                            </div>
                            <div class="aecordListRight">
                                <span class="aecordTime">{{ item.updateTime }}</span>
                            </div>

                            <div class="aecordContent" v-if="!(index == approveRecordList.length-1)">
                                <div class="aecordLeftLine"></div>
                                <div class="approveNotes" v-if="item.approveState==approveStateObj.processedApprove.value|| item.approveState==approveStateObj.refuseApprove.value">
                                    <span>{{backTxt("备注")}}</span>
                                    <span v-if="item.workflowApprovalOpinion">{{ item.workflowApprovalOpinion }}</span>
                                    <span class="nullTxt" v-else>{{backTxt("暂无备注")}}</span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            `,
            created() {
                this.setProcessListFun();
            },
            mounted() {

            },
            methods: {
                // 返回文本
                backTxt: function (txt) {
                    return i18next.t(txt);
                },
                setProcessListFun() {
                    // 是否审批拒绝
                    let isInterrupt = false;
                    // 是否是下一个要审批的人
                    let isNextApprove = true;

                    approvalProcessList.map((item, index) => {

                        // 流程审批数据展示对象
                        let approveRecord = {};

                        // 流程类型 0：发起人 1：审批人 2：知会人
                        if (item.workflowNodeAction == this.workflowNodeActionObj.promoter.value) {
                            approveRecord.typeTitle = i18next.t("发起人");
                            approveRecord.workflowApprovalStatusText = i18next.t("已提交");
                            approveRecord.updateTime = item.updateTime;
                            approveRecord.updateTimeText = i18next.t("创建时间");
                            approveRecord.userNames = approvalCreatorName;
                            // 审批状态
                            approveRecord.approveState = this.approveStateObj.initiateApprove.value;
                        }
                        // 1：审批人
                        if (item.workflowNodeAction == this.workflowNodeActionObj.approve.value) {
                            // 审批类型
                            switch (item.workflowNodeType) {
                                case this.workflowNodeTypeObj.appoint.value:
                                    approveRecord.typeTitle = this.workflowNodeTypeObj.appoint.label;
                                    break;

                                case this.workflowNodeTypeObj.topicTasksAppoint.value:
                                    approveRecord.typeTitle = this.workflowNodeTypeObj.topicTasksAppoint.label;
                                    break;

                                case this.workflowNodeTypeObj.leader.value:
                                    approveRecord.typeTitle = this.workflowNodeTypeObj.leader.label;
                                    break;

                                case this.workflowNodeTypeObj.secretary.value:
                                    approveRecord.typeTitle = this.workflowNodeTypeObj.secretary.label;
                                    break;

                                case this.workflowNodeTypeObj.department.value:
                                    approveRecord.typeTitle = this.workflowNodeTypeObj.department.label;
                                    break;

                                case this.workflowNodeTypeObj.roomAdmin.value:
                                    approveRecord.typeTitle = this.workflowNodeTypeObj.roomAdmin.label;
                                    break;

                                case this.workflowNodeTypeObj.headUser.value:
                                    approveRecord.typeTitle = this.workflowNodeTypeObj.headUser.label;
                                    break;

                                default:
                                    break;
                            }
                            // 审批状态：0已通过   1已拒绝  2待审批
                            switch (item.workflowApprovalResponse && item.workflowApprovalResponse.workflowApprovalStatus) {
                                case 0:
                                    approveRecord.workflowApprovalStatusText = i18next.t("已通过");
                                    approveRecord.updateTimeText = i18next.t("审批时间");
                                    approveRecord.approveState = this.approveStateObj.processedApprove.value;
                                    break;

                                case 1:
                                    approveRecord.workflowApprovalStatusText = i18next.t("已拒绝");
                                    isInterrupt = true;
                                    approveRecord.updateTimeText = i18next.t("审批时间");
                                    approveRecord.approveState = this.approveStateObj.refuseApprove.value;
                                    break;

                                case 2:
                                    if (!isInterrupt && item.workflowNodeStatus == this.workflowNodeStatusObj.pending.value && isNextApprove) {
                                        isNextApprove = false;
                                        approveRecord.workflowApprovalStatusText = i18next.t("待审批");
                                        approveRecord.approveState = this.approveStateObj.pendingApprove.value;
                                    }

                                    break;

                                default:
                                    if (!isInterrupt && item.workflowNodeStatus == this.workflowNodeStatusObj.pending.value && isNextApprove) {
                                        isNextApprove = false;
                                        approveRecord.workflowApprovalStatusText = i18next.t("待审批");
                                        approveRecord.approveState = this.approveStateObj.pendingApprove.value;
                                    }
                                    break;
                            }
                            approveRecord.userNames = [];
                            // 审批人员名称
                            if (item.workflowNodeUser) {
                                try {
                                    item.workflowNodeUser = JSON.parse(item.workflowNodeUser);
                                } catch (error) {
                                    item.workflowNodeUser = item.workflowNodeUser;
                                }


                                if (item.workflowNodeUser.length > 0) {
                                    for (let index = 0; index < item.workflowNodeUser.length; index++) {
                                        // updater为审批过的人的id,审批过只展示谁审批的名称
                                        if (item.updater == item.workflowNodeUser[index].userID) {
                                            approveRecord.userNames = [];
                                            approveRecord.userNames.push(item.workflowNodeUser[index].userName);
                                            break;
                                        } else {
                                            approveRecord.userNames.push(item.workflowNodeUser[index].userName);
                                        }
                                    }
                                } else {
                                    approveRecord.userNames = [i18next.t("无人审批")];
                                    approveRecord.workflowApprovalStatusText = "";
                                }
                            }

                            approveRecord.userNames = approveRecord.userNames.join(",");
                            // 审批过的显示审批时间
                            if (item.workflowNodeStatus == this.workflowNodeStatusObj.processed.value) {
                                approveRecord.updateTime = item.updateTime;
                            }
                            // 审批备注
                            if (item.workflowApprovalResponse) {
                                approveRecord.workflowApprovalOpinion = item.workflowApprovalResponse.workflowApprovalOpinion;
                            }

                        }
                        // 知会人
                        if (item.workflowNodeAction == this.workflowNodeActionObj.inform.value) {
                            approveRecord.typeTitle = i18next.t("知会人");
                            // 处理状态 0：待处理  1：已处理
                            if (item.workflowNodeStatus == this.workflowNodeStatusObj.processed.value) {
                                approveRecord.updateTime = item.updateTime;
                            }
                            try {
                                item.workflowNodeUser = JSON.parse(item.workflowNodeUser);
                            } catch (error) {
                                item.workflowNodeUser = item.workflowNodeUser;
                            }
                            approveRecord.userNames = [];

                            item.workflowNodeUser.map((item) => {
                                approveRecord.userNames.push(item.userName);
                            })
                            approveRecord.userNames = approveRecord.userNames.join(",");
                        }
                        // 有流程名称展示数据
                        if (approveRecord.userNames) {
                            this.approveRecordList.push(approveRecord);
                        }

                    })
                }
            },
        });
        that.dialogObj = new _dmTool.formBox(
            "approveAecord",
            {
                title: i18next.t("审批流程"),
                formContent: that.vm._component.template,
                btn: [
                    {},
                ],
                // 初始化完成回调
                init: function () {
                    // 初始化vue
                    that.vm.mount("#approveAecordBox");
                },

            });
    },
    // 关闭
    hide: function () {
        if (this.vm) {
            this.vm.unmount();
        }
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

export default approveDetailProcess;