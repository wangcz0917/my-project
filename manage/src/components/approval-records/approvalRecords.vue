<template>
  <div>
    <div class="detailTitle" style="margin-bottom: 15px">
      <span>审核记录</span>
    </div>
    <Timeline>
      <Timeline-item v-for="item,index in approveRecordList" :key="index">
        <Icon :type="item.icon" slot="dot" :color="item.color" v-if="item.icon"></Icon>
        <p class="time" style="width: 450px;">
          <span style="font-weight: bold;">
            {{ item.typeTitle }}
          </span>
          <span style="float: right;">
            <span v-if="item.updateTimeText">
              {{ item.updateTimeText + "：" }} 
            </span>
            {{ item.updateTime }}
          </span>
        </p>
        <p class="content">
          {{ item.userNames }}
          <span :style="'color:' + item.textColor" v-if="item.workflowApprovalStatusText"> ({{item.workflowApprovalStatusText }}) </span>
        </p>
        <p v-if="item.workflowApprovalOpinion">
          备注：<span> {{item.workflowApprovalOpinion }} </span>
        </p>
      </Timeline-item>
    </Timeline>
    <div v-if="approveRecordList.length == 0" style="text-align:center;margin-top:13%;margin-bottom:13%;">
      <img src="../../images/index/noData.png" alt>
      <p style="color:#bbb9b9;">暂无审批记录</p>
    </div>
  </div>
</template>

<script>
export default {
  name: 'approvalRecords',

  data() {
    return {
      approveRecordList:[],
    };
  },

  props:{
    approvalObj:{
      type: Object,
      default: ()=>{}
    }
  },

  mounted() {
    this.getAllNodeList();
  },

  methods: {
    // 获取审批流程
    getAllNodeList(){
      let emums = JSON.parse(sessionStorage.getItem("emums"));

      let params = { 
        "relationId": this.$route.query.approvalId? this.$route.query.approvalId: this.approvalObj? this.approvalObj.approvalId: "",
        "relationType": (typeof this.$route.query.relationType === 'number' || this.$route.query.relationType === '0')? Number(this.$route.query.relationType) : this.approvalObj? Number(this.approvalObj.relationType): "",
        "workflowType":"",
      };
      params.workflowId = this.$route.query.workflowId? this.$route.query.workflowId: undefined;
      switch (params.relationType) {
        // 会议审批类型
        case emums.WorkflowRelationTypeEnum.MEETING_ID:
          // 会议审批流程
          params.workflowType = emums.WorkflowTypeEnum.MEETING_PROCESS;
          break;
        // 任务审批类型
        case emums.WorkflowRelationTypeEnum.TASK_ID:
          // 任务审批流程
          params.workflowType = emums.WorkflowTypeEnum.TASK_PROCESS;
          break;
        // 任务议题审批类型
        case emums.WorkflowRelationTypeEnum.TASK_TOPIC_ID:
           // 议题任务审批流程
          params.workflowType = emums.WorkflowTypeEnum.REVIEW_PROCESS;
          break;
      
        default:
          break;
      }

      if (!params.workflowType && this.$route.query.workflowType) {
        params.workflowType = this.$route.query.workflowType
      }

      if (!params.relationId) {
        return
      }

      this.$app.post("/workflow/relationNodeList", params)
        .then(res => {
          if (res.data.code == 0) {
            if (!res.data.data || res.data.data.length <= 0 ) {
              return
            }
            // 是否审批拒绝
            let isInterrupt = false;
            // 是否是下一个要审批的人
            let isNextApprove = true;
            res.data.data.map((item,index)=>{

              // 流程审批数据展示对象
              let approveRecord = {};

              // 审批类型 0：发起人 1：审批人 2：知会人
              if (item.workflowNodeAction == 0) {
                approveRecord.typeTitle = "发起人";
                approveRecord.icon = "person";
                approveRecord.color = "#2db7f5";
                approveRecord.workflowApprovalStatusText= "已提交";
                approveRecord.textColor = "#2db7f5";
                approveRecord.userNames = this.$route.query.creatorName;
                approveRecord.updateTime = item.updateTime;
                approveRecord.updateTimeText = "创建时间";
              }

              if (item.workflowNodeAction == 1) {
                switch (item.workflowNodeType) {
                  case 0:
                    approveRecord.typeTitle = "指定人员审批";
                    break;

                  case 1:
                    approveRecord.typeTitle = "议题任务指定人员审批";
                    break;

                  case 2:
                    approveRecord.typeTitle = "发起人部门领导审批";
                    break;

                  case 3:
                    approveRecord.typeTitle = "会议秘书审批";
                    break;

                  case 4:
                    approveRecord.typeTitle = "上级部门审批";
                    break;

                  case 5:
                    approveRecord.typeTitle = "会议室管理员审批";
                    break;

                  case 6:
                    approveRecord.typeTitle = "会议类型负责人审批";
                    break;
                
                  default:
                    break;
                }
                // 审批状态：0已通过   1已驳回  2待审批
                switch (item.tblWorkflowApproval.workflowApprovalStatus) {
                  case 0:
                    approveRecord.icon = "checkmark";
                    approveRecord.color = "#00cc66";
                    approveRecord.workflowApprovalStatusText= "已通过";
                    approveRecord.textColor = "#00cc66";
                    approveRecord.updateTimeText = "审批时间";
                    break;

                  case 1:
                    approveRecord.icon = "close-round";
                    approveRecord.color = "#ff3300";
                    approveRecord.workflowApprovalStatusText= "审核拒绝";
                    approveRecord.textColor = "#ff3300";
                    isInterrupt = true;
                    approveRecord.updateTimeText = "审批时间";
                    break;

                  case 2:
                    approveRecord.icon = "ios-circle-outline";
                    approveRecord.color = "#ff9900";
                    if (!isInterrupt && item.workflowNodeStatus == 0 && isNextApprove) {
                      isNextApprove = false;
                      approveRecord.workflowApprovalStatusText= "待审批";
                      approveRecord.textColor = "#ff9900";
                    }
                    
                    break;
                
                  default:
                    approveRecord.icon = "ios-circle-outline";
                    approveRecord.color = "#ff9900";
                    if (!isInterrupt && item.workflowNodeStatus == 0 && isNextApprove) {
                      isNextApprove = false;
                      approveRecord.workflowApprovalStatusText= "待审批";
                      approveRecord.textColor = "#ff9900";
                    }
                    break;
                }
                approveRecord.userNames = [];
                if (item.workflowNodeUser) {
                  item.workflowNodeUser = JSON.parse(item.workflowNodeUser);

                  if (item.workflowNodeUser.length > 0) {
                    for (let index = 0; index < item.workflowNodeUser.length; index++) {
                      if (item.updater == item.workflowNodeUser[index].userID) {
                        approveRecord.userNames = [];
                        approveRecord.userNames.push(item.workflowNodeUser[index].userName);
                        break;
                      } else{
                        approveRecord.userNames.push(item.workflowNodeUser[index].userName);
                      }
                    }
                  } else{
                    approveRecord.userNames = ["无人审批"];
                    approveRecord.workflowApprovalStatusText= "";
                    item.updateTime = "";
                  }
                }

                approveRecord.userNames = approveRecord.userNames.join(",");
                if (item.workflowNodeStatus == 1) {
                  approveRecord.updateTime = item.updateTime;
                }
                approveRecord.workflowApprovalOpinion = item.tblWorkflowApproval.workflowApprovalOpinion;
                
              }
              // 知会人
              if (item.workflowNodeAction == 2) {
                approveRecord.typeTitle = "知会人";
                approveRecord.icon = "paper-airplane";
                approveRecord.color = "#3399ff";
                // 处理状态 0：待处理  1：已处理
                if (item.workflowNodeStatus == 1) {
                  approveRecord.workflowApprovalStatusText= "已发送";
                  approveRecord.textColor = "#3399ff";
                  approveRecord.updateTime = item.updateTime;
                  approveRecord.updateTimeText = "发送时间";
                }
                item.workflowNodeUser = JSON.parse(item.workflowNodeUser);
                approveRecord.userNames = [];
                item.workflowNodeUser.map((item)=>{
                  approveRecord.userNames.push(item.userName);
                })
                approveRecord.userNames = approveRecord.userNames.join(",");
              }

              if (approveRecord.userNames) {
                this.approveRecordList.push(approveRecord);
              }
            })
          } else {
            // this.$Message.error(res.data.msg);
          }
        });
    }
  },
};
</script>

<style lang="less" scoped>
  .detalBox{
    box-sizing: border-box;
    border: 1px solid #E5E5E5;
    border-radius: 4px;
    padding: 40px 20px;
    width: 100%;
    background: #fff;
    overflow: hidden;
    vertical-align: top;
    position: relative;
    // padding-left: 240px;
    display: flex;
    .detailMenu{
        // position: absolute;
        flex-grow:0;
        vertical-align: top;
        height: 100%;
        color: #999999;
        // display: inline-block;
        :global(.ivu-icon){
            width: 15px;
        }
        :global(.ivu-menu-item){
            font-size: 16px;
        }
    }
    .ivu-menu-light.ivu-menu-vertical .ivu-menu-item-active:not(.ivu-menu-submenu) {
        border-right: 2px solid #2097F3;
    }
    .ivu-menu-light.ivu-menu-vertical .ivu-menu-item-active:not(.ivu-menu-submenu){
        color: #2d8cf0;
    }
    .detailCotent{
        flex-grow:1;
        height:  calc(100% - 10px);
        width: 100%;
        padding-left: 40px;
        overflow: auto;
        .contenTitle{
            :global(.ivu-icon){
                font-size: 20px;
                margin-right: 4px;
            }
            font-size: 18px;
            color: #2097F3;
            padding-bottom:14px
        }
        .textBox{
            .detailTitle{
              &::before{
                content:"";
                width:2px;
                height: 12px;
                background:#2097F3;
                display: inline-block;
                vertical-align: middle;
                margin-right: 10px;
              }
              &>span{
                font-size: 14px;
                color: #2097F3;
                vertical-align: middle;
                font-weight: bold;
                &>span{
                  color:#999;
                  text-shadow: none;
                  font-weight: 100;
                }
              }
            }
            .detailMHeader{
              padding: 16px 12px 20px;
              border-bottom: 1px #eee solid;
              margin-bottom: 20px;
              &>div{
                font-size: 16px;
                color:#333;
                margin-bottom: 12px;
                font-weight: bold;
              }
              &>span{
                  color: #999;
                  font-size: 14px;
                  margin-right: 60px;
                  &>span{
                    color: #333;
                }
              }
            }
            &>div,.themeList{
                &>dl{
                    padding: 28px 12px 0;
                    &>dt{
                        color: #999;
                        font-size: 14px;
                        min-width: 105px;
                    }
                    &>dd{
                        padding-top:12px;
                        color: #333;
                        font-size: 14px;
                        letter-spacing: 1px;
                        word-break:break-all;
                        &>.fileList{
                            padding: 5px 0;
                            display: flex;
                            span{
                              display: block;
                              vertical-align: middle;
                              img{
                                width: 20px;
                                margin-right:10px;
                              }
                            }
                            .fileTitle{
                              max-width:80%; flex-grow: 1;flex-shrink: 1;
                            }
                        }

                        .previewList{
                          border-bottom: 1px solid #eee;
                          margin-bottom: 5px;


                            .fileTitle:hover{
                              color: #57a3f3;
                              cursor: pointer;
                            }

                            .downloadFile{
                              margin-left: auto;
                              margin-right: 15px;
                              height: 28px;
                            }
                        }
                    }
                }
            }

        }
        .textBox{
            &>div{
                width: 100%;
                &>.wizardMainBoxVote {
                  &>div{
                    width: 30%;
                    float: left;
                    margin:12px;
                    p{
                      line-height: 28px;
                      label{
                        color:#999;
                      }
                      span{
                        colol:#333;
                        float: right;
                      }
                    }
                  }
                }
                .themeList{
                    border-bottom: 1px #eee solid;
                    &>.h7{
                        font-weight: 600;
                        font-size: 16px;
                        margin:16px 12px;
                    }
                    &>dl{
                        padding: 0 12px 28px 12px;
                        &:last-child{
                          padding-bottom: 16px;
                        }
                    }
                }
            }
        }

    }
}
</style>