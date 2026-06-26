<!--  -->
<template>
  <div>
    <div v-for="item,index in taskData" :key="index">
      <div class="detailTitle" style="margin-bottom: 15px">
        <span class="detailTitleBefore">任务名称：{{ item.title }}</span>
        <div class="classification">
          <!-- <span>状态：{{ setStatusText(item.status) }}</span> -->
          <span>总执行进度：{{ item.completionRate?item.completionRate:0 }}%</span>
          <span>发起人：{{ item.initiateUserName?item.initiateUserName:"--" }}</span>
          <!-- <span>负责人：{{ item.dutyUserName?item.dutyUserName:"--" }}</span> -->
        </div>
      </div>
      <Table :data="item.tableData2" :columns="tableColumns2" @on-selection-change="changeChose($event,index)" stripe></Table>

      <Row class="mainFooter" type="flex" align="middle" justify="center">
        <Col span="24">
          <Poptip confirm
                  title="是否删除此任务？"
                  @on-ok="delTask(item.pkid,index)"
                  placement="top-start"
                  v-if="setIsHideDel(index)">
            <Button type="error"
                    style="margin-right: 10px;"
                    class="meetingListDelete"
                    icon="trash-a">删除</Button>
          </Poptip>
          <Button type="info"
                  class="meetingListDelete"
                  @click="setApprovalRecords(item.pkid)">审批流程</Button>
        </Col>
      </Row>
    </div>

    <div
      v-if="taskData.length === 0"
      style="text-align: center; margin-top: 13%"
    >
      <img src="@/images/index/noData.png" alt />
      <p style="color: #bbb9b9">无数据</p>
    </div>

    <Modal 
        v-model="editTaskMode"
        title="编辑任务"
        :mask-closable="false"
        class="editTaskMode"
        width="500">
      <div class="modal-content">
        <Form ref="formItem"
              :model="step"
              :label-width="80">
          <FormItem label="任务名称：">
            {{ taskName }}
          </FormItem>
          <FormItem label="执行人："
                    prop="approvalStatus">
            {{ executeUserName }}
          </FormItem>
          
          <FormItem label="执行状态："
                    prop="approvalStatus">
            <Radio-group v-model="step.completeStatus" @on-change="changeCompleteStatus">
              <Radio :label="1">已完成</Radio>
              <Radio :label="2">未完成</Radio>
          </Radio-group>
          </FormItem>
          <FormItem label="执行进度：">
            <Slider :max="100" :min="0" v-model="step.complateRate" :disabled="step.completeStatus == 1"></Slider>
          </FormItem>
          <FormItem label="完成备注：" prop="completeRemark">
            <Input v-model.trim="step.completeRemark"
                type="textarea"
                :autosize="{ minRows: 5 }"
                placeholder="请输入完成备注"></Input>
          </FormItem>
        </Form>
      </div>
      <div slot="footer">
        <Button type="text" @click="editTaskMode = false">取消</Button>
        <Button type="primary" @click="editTaskModeConfirm">确定</Button>
      </div>
    </Modal>
    <Modal 
        v-model="nodeExecuteMode"
        title="执行历史"
        :mask-closable="false"
        class="editTaskMode"
        width="550">
      <div class="timelineContent">
        <div v-if="nodeExecuteList[0]" class="nodeExecuteTitle">
          执行人：{{ nodeExecuteList[0].executeUserName }}
        </div>
        <Timeline>
          <Timeline-item v-for="item,index in nodeExecuteList" :key="index">
            <Icon type="checkmark" slot="dot" color="#00cc66" v-if="item.recordRate == 100"></Icon>
            <Icon type="ios-circle-outline" color="#2d8cf0" slot="dot" v-else></Icon>
            <p class="time" style="width: 375px;margin-bottom: 10px;">
              <span style="font-weight: bold;">
                {{ item.updateTime }} 
                <span class="vertical">|</span>
                执行进度：
                <span class="schedule">
                  {{ item.recordRate?item.recordRate:0 }}%
                </span>
              </span>
            </p>
            <p class="content taskRemark">
              <span class="taskRemarkText">备注： {{item.remark?item.remark:"--" }} </span>
            </p>
          </Timeline-item>
        </Timeline>
        <div v-if="nodeExecuteList.length == 0">
          <div
            v-if="nodeExecuteList.length === 0"
            style="text-align: center;"
          >
            <img src="@/images/index/noData.png" alt />
            <p style="color: #bbb9b9">无数据</p>
          </div>
        </div>
      </div>
      <div slot="footer">
        
      </div>
    </Modal>

    <Modal 
      v-model="approvalRecordsModal"
      title="审核流程"
      :mask-closable="false"
      class="editTaskMode"
      width="500">
      <div class="modal-content">
        <approvalRecords v-if="approvalRecordsModal" :approvalObj="approvalObj"></approvalRecords>
      </div>
      <div slot="footer">
      </div>
    </Modal>

  </div>
</template>

<script>
import approvalRecords from "@/components/approval-records/approvalRecords.vue"
export default {
  name:"codeUserMyTaskInfo",
  components: {
    approvalRecords
  },
  props:{
    topicData:{
      type: Object,
      default: ()=> {}
    }
  },
  data() {
    return {
      approvalObj:{},               // 任务审核所需参数
      approvalRecordsModal:false,   // 审核流程弹框
      nodeExecuteList:[],     // 个人任务历史进程
      taskData:[],            // 议题下所有的任务
      editTaskMode:false,
      nodeExecuteMode:false,
      // 修改任务节点
      taskName:"",
      executeUserName:"",
      // 任务节点
      step:{
        assignmentNodeId: 0,              // 任务节点id
        executeUserId: "",                // 任务节点执行人id
        completeStatus:2,                // 完成状态 0：待确认，1：已完成，2：未完成，3：已转交
        complateRate:0,                  // 完成进度
        completeRemark:"",                // 完成备注
        pkid:"",
      },
      taskInfo:{},                // 任务详情
      endSelectData:[],
      allCellSec: false,
      isDisabled:false,
      tableData2:[],
      tableColumns2: [
        // {
        //   type: "selection",
        //   width: 60,
        //   align: "center",
        // },
        {
          title: "执行人",
          key: "executeUserName",
          sortable: false,
        },
        {
          title: "执行进度",
          key: "complateRate",
          sortable: false,
          render: (h, params) => {
            let scheduleWidth = 0;
            scheduleWidth = params.row.complateRate / 2;
            return h("div",
              {
                class: {
                  scheduleAll: true
                }
              },
              [
                h("div", {
                  style: {
                    width: scheduleWidth + 'px'
                  },
                  class: {
                    schedule: true
                  },
                }),
              ]
            );
          }
        },
        {
          title: "执行进度",
          key: "complateRate",
          sortable: false,
          render: (h, params) => {
            return h("div",params.row.complateRate? params.row.complateRate + "%": 0 + "%");
          }
        },
        {
          title: "操作时间",
          key: "updateTime",
          sortable: false
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            let setUserId = sessionStorage.getItem("setUserId");
            let isHideEdit = false;
            // 审批状态和议题管理中查看任务详情隐藏修改按钮
            let emums = JSON.parse(sessionStorage.getItem("emums"));
            if (this.taskData[params.row.taskIndex].status == 0 || this.$route.query.taskApprovalId || this.$route.query.relationType == emums.WorkflowRelationTypeEnum.TASK_TOPIC_ID) {
              isHideEdit = true
            }
            return h("div", [
              h("Button", {
                class: {
                  addressBox: true,
                  isHideEdit: isHideEdit,
                },
                props: {
                  type: "success",
                  icon: "edit",
                  size: "small",
                  disabled: params.row.executeUserId != setUserId
                },
                style: {
                  margin: "0 2px"
                },
                on: {
                  click: () => {
                    const row = params.row;
                    this.taskData.map((item,index)=>{
                      if (item.tableData2) {
                        item.tableData2.map((list)=>{
                          if (list.assignmentNodeId == row.assignmentNodeId) {
                            this.taskName = item.title;
                            this.taskDataIndex = index;
                          }
                        })
                      }
                    })
                    this.executeUserName = row.executeUserName;
                    this.step.assignmentNodeId = row.assignmentNodeId;
                    this.step.executeUserId = row.executeUserId;
                    this.step.completeStatus = row.completeStatus?row.completeStatus:2;
                    this.step.pkid = row.pkid;
                    this.step.complateRate = row.complateRate?row.complateRate:0;
                    this.editTaskMode = true;
                  }
                }
              },'修改'),
              h("Button", {
                class: {
                  addressBox: true
                },
                props: {
                  type: "info",
                  icon: "document-text",
                  size: "small",
                },
                style: {
                  margin: "0 2px"
                },
                on: {
                  click: () => {
                    this.$app
                      .post("/assignment/getAssignmentNodeExecute", { assignmentNodeExecuteId: params.row.pkid })
                      .then(res => {
                        if (res.data.code == 0) {
                          this.nodeExecuteList = [];
                          res.data.data.tblAssignmentNodeExecuteRecordList.map((item)=>{
                            this.nodeExecuteList.push({
                              executeUserName: res.data.data.executeUserName,
                              assignmentStartTime:res.data.data.assignmentStartTime,
                              updateTime: item.updateTime,
                              remark: item.remark,
                              recordRate: item.recordRate,
                            })
                          })

                          this.nodeExecuteMode = true;
                        } else{
                          this.$Message.warning(res.data.msg);
                        }
                      });
                  }
                }
              },'详情'),
            ]);
          }
        }
      ],

      tableData3:[],
      tableColumns3:[
        {
          title: "执行人",
          key: "executeUserName",
          sortable: false,
        },
        {
          title: "执行进度",
          key: "complateRate",
          sortable: false,
          render: (h, params) => {
            let scheduleWidth = 0;
            scheduleWidth = params.row.recordRate / 2;
            return h("div",
              {
                class: {
                  scheduleExecuteAll: true
                }
              },
              [
                h("div", {
                  style: {
                    width: scheduleWidth + 'px'
                  },
                  class: {
                    schedule: true
                  },
                }),
              ]
            );
          }
        },
        {
          title: "备注",
          key: "remark",
          sortable: false,
        },
        {
          title: "操作时间",
          key: "updateTime",
          sortable: false
        },
      ],
    };
  },
  //方法集合
  methods: {
    setApprovalRecords(id){
      let emums = JSON.parse(sessionStorage.getItem("emums"));
      this.approvalObj = {
        relationType: emums.WorkflowRelationTypeEnum.TASK_ID,
        approvalId : id,
      }
      this.approvalRecordsModal = true;
    },
    changeCompleteStatus(){
      if (this.step.completeStatus == 1) {
        this.step.complateRate = 100;
        this.isDisabled = true;
      } else{
        this.isDisabled = false;
      }
    },
    // 是否显示删除
    setIsHideDel(index){
      let isHidedel = false;
      let setUserId = sessionStorage.getItem("setUserId");
      if (this.taskData[index] && (this.taskData[index].initiateUserId == setUserId)) {
        isHidedel = true
      }
      return isHidedel
    },
    setStatusText(status){
      switch (Number(status)) {
        case 0:
          return "待审批";
          break;

        case 1:
          return "未完成";
          break;

        case 2:
          return "已完成";
          break;
      
        default:
          break;
      }
    },
    changeChose(data,index) {
      //选项发生变化的时候使用
      this.taskData[index].endSelectData = data;
      this.$forceUpdate();
    },
    //选择删除任务子节点
    delTask (pkid,index) {
      let delIds = [];
      if (pkid) {
        delIds.push(pkid);
        this.$app
          .post("/assignment/delete", { ids: delIds })
          .then(res => {
            if (res.data.code == 0) {
              this.$Message.success("删除成功");
              this.getTaskInfo();
              
              // 普通议题中删除通知客户端刷新任务
              if (this.$route.query.isTopics) {
                this.notifyClient(index);
              }
            } else{
              this.$Message.warning(res.data.msg);
            }
          });

      }
    },
    // 通知客户端更新议题任务
    notifyClient(index){
      
      let userIds = [];
      this.taskData[index].tableData2.map((item)=>{
        if (item.executeUserId) {
          userIds.push(item.executeUserId);
        }
      })

      const clientType = this.$store.state.app.enums.clientType;
      this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type("issuesTask", 
        { topicId: this.$route.query.meetingTopicId }, 
        [
          {
            rooms: null,
            meetings: null,
            nodes: null,
            users: userIds,
            clients: [clientType.ELEVATOR, clientType.PAD, clientType.PAD_BIG_SCREEN, clientType.WAIT_ROOM],
            type: "Allow"
          },
        ]
      );
    },
    // 编辑任务节点
    editTaskModeConfirm(){

      if (this.step.completeRemark.length > 150) {
        this.$Message.warning("备注字数不可超过150字");
        return
      }

      this.step.completeStatus = 2;
      // 执行进度为100时任务状态为已完成
      if (this.step.complateRate == 100) {
        this.step.completeStatus = 1;
      }
      this.step.complateRate = this.step.complateRate?this.step.complateRate:0;
      let assignmentNodeExecuteRecord = {
        nodeExecuteId:this.step.pkid,
        recordRate:this.step.complateRate,
        remark:this.step.completeRemark,
      }
      this.$app
        .post("/assignment/modifyAssignmentNodeExecute", { "assignmentNodeExecute": this.step , "assignmentNodeExecuteRecord":assignmentNodeExecuteRecord } )
        .then(res => {
          if (res.data.code == 0) {
            this.editTaskMode = false;
            this.$Message.success("编辑任务成功");
            this.getAssignmentNodeList(null, this.taskData[this.taskDataIndex].assignmentId);
          } else{
            this.$Message.warning(res.data.msg);
          }
        });
    },
    // 获取任务节点详情
    getAssignmentNodeList(taskInfo,id) {
      let assignmentId = ""
      if (id) {
        assignmentId = id;
      } else{
        if (this.$route.query.assignmentId) {
          assignmentId =  this.$route.query.assignmentId;
        }
        
        if (taskInfo && taskInfo.pkid) {
          assignmentId = taskInfo.pkid;
          // this.tableColumns2.splice(this.tableColumns2.length-1 ,1);
        }
      }


      this.$app.post("/assignment/getAssignmentNodeList", { assignmentId })
        .then(res => {
          if (res.data.code == 0) {
            if (this.$route.query.isTopics) {
              // 议题下所有任务
              this.taskData.map((item,index)=>{
                let taskDataObj = {};
                if (res.data.data.length > 0 && res.data.data[0].assignmentId == item.pkid) {
                  let tableData2 = [];
                  res.data.data.map((list)=>{
                    list.tblAssignmentNodeExecuteList[0]._checked = false;
                    list.tblAssignmentNodeExecuteList[0].taskIndex = index; 
                    tableData2.push(list.tblAssignmentNodeExecuteList[0]);
                  })
                  taskDataObj = {
                    completionRate: res.data.data[0].assignmentCompletionRate,
                    assignmentId: res.data.data[0].assignmentId,
                    tableData2:tableData2,
                    endSelectData:[],
                    creator: res.data.data[0].creator,
                    allCellSec: false,
                    taskIndex:index,
                    dutyUserName: res.data.data[0].dutyUserName,
                    initiateUserName: res.data.data[0].initiateUserName,
                    dutyUserId: res.data.data[0].dutyUserId,
                  }
                  this.taskData[index] = { ...this.taskData[index], ...taskDataObj };
                  this.$forceUpdate();
                }
              })

            } else{
              // 查看单个任务
              this.taskData = [];
              this.taskInfo.tableData2 = [];
              res.data.data.map((item,index)=>{
                item.tblAssignmentNodeExecuteList[0]._checked = false;
                item.tblAssignmentNodeExecuteList[0].taskIndex = 0; 
                this.taskInfo.tableData2.push(item.tblAssignmentNodeExecuteList[0]);
                if (index == 0) {
                  this.taskInfo.completionRate = item.assignmentCompletionRate;
                  this.taskInfo.endSelectData = [];
                  this.taskInfo.creatorName = this.$route.query.creatorName;
                  this.taskInfo.allCellSec =false;
                  this.taskInfo.taskIndex = 0
                  this.taskInfo.dutyUserName = res.data.data[0].dutyUserName;
                  this.taskInfo.dutyUserId = res.data.data[0].dutyUserId;
                  this.taskInfo.initiateUserName = res.data.data[0].initiateUserName;
                  this.taskInfo.initiateUserId = res.data.data[0].initiateUserId,
                  this.taskInfo.pkid = res.data.data[0].pkid;

                  if (!this.$route.query.taskApprovalId) {
                    this.taskInfo.title = this.$route.query.title;
                    this.taskInfo.status = this.$route.query.status;
                  }
                }
              })

              this.taskData.push(this.taskInfo)
            }
          } else{
            this.$Message.warning(res.data.msg);
          }
        });
    },
    // 返回上一页面数据
    goBackPage() {
      let value = this.$route.query.value;
      // 判断标识是否有效
      if(value){
        this.$router.push({
          name: "home_index",
          query: {
            value: value,
          },
        });
      } else {
        // 无效则返回上一页面数据
        this.$router.go(-1);
      }
    },
    // 根据任务议题或者普通议题来请求议题下所有的任务
    getAssignmentByTopicId() {
      let meetingTopicId = "";
      if (this.$route.query.meetingTopicId) {
        meetingTopicId = this.$route.query.meetingTopicId;
        this.$app
        .post("/assignment/getAssignmentByTopicId", {
          meetingTopicId:meetingTopicId
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.taskData = [];
            res.data.data.map((item)=>{
              this.taskData.push({
                pkid:item.pkid,
                title: item.title,
                status: item.status,
                creatorName: item.creatorName,
                initiateUserId: item.initiateUserId,
              })
              // 根据议题下所有的任务id去请求任务列表
              this.getAssignmentNodeList(null,item.pkid);
            })
          }
        });
      }
      if (this.$route.query.taskTopicId) {
        // this.tableColumns2.splice(this.tableColumns2.length-1 ,1);
        meetingTopicId = this.$route.query.taskTopicId;
        this.$app
        .post("assignment/getAssignmentByTaskTopicId", {
          taskTopicId:meetingTopicId
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.taskData = [];
            res.data.data.map((item)=>{
              this.taskData.push({
                pkid:item.pkid,
                title: item.title,
                status: item.status,
                creatorName: item.creatorName,
                initiateUserId: item.initiateUserId,
              })
              // 根据议题下所有的任务id去请求任务列表
              this.getAssignmentNodeList(null,item.pkid);
            })
          }
        });
      }
    },
    // 任务列表初始化
    getTaskInfo(){
      if (this.$route.query.taskApprovalId && !this.$route.query.isTopics) {
        // 审批页面查看单个任务
        this.$app
          .post("/assignment/getAssignmentByApprovalId", { "approvalId": this.$route.query.taskApprovalId } )
          .then(res => {
            if (res.data.code == 0) {
              this.taskInfo = res.data.data;
              this.getAssignmentNodeList(res.data.data);
            } else{
              this.$Message.warning(res.data.msg);
            }
          });
      } else if(this.$route.query.isTopics){
        // 查看议题下所有任务
        this.getAssignmentByTopicId();
      } else{
        // 查看单个任务
        this.getAssignmentNodeList();
      }
    },
  },
  created() {},
  mounted() {
    this.getTaskInfo()
  },
}
</script>
<style lang='less' scoped>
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
  display: flex;
  height: 100%;

  .detailMenu{
    flex-grow:0;
    vertical-align: top;
    height: 100%;
    color: #999999;
    :global(.ivu-icon){
      width: 15px;
    }
    :global(.ivu-menu-item){
      font-size: 16px;
    }
  }

  .detailCotent{
    height: 100%;
    flex-grow:1;
    height:  calc(100% - 10px);
    width: 100%;
    padding-left: 40px;
    overflow: auto;

    .detailTitle{

      .classification{
        margin-top: 5px;
        &>span{
          margin-right: 15px;
        }
      }

      .detailTitleBefore{
        &::before{
          content:"";
          width:2px;
          height: 12px;
          background:#2097F3;
          display: inline-block;
          vertical-align: middle;
          margin-right: 10px;
        }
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
  }

  .btnList{
    position: absolute;
    bottom: 16px;
    right: 18px;
    padding: 0;
    width: 100%;
    text-align: right;
  }
}

/deep/.scheduleAll{
  width: 50px;
  background-color: #ccc;
  height: 10px;
  position: relative;
  border-radius: 5px;

  .schedule{
    position: absolute;
    left: 0;
    top: 0;
    height: 10px;
    width: 10px;
    background-color: #2097F3;
    border-radius: 5px;
  }
}

/deep/.scheduleExecuteAll{
  width: 50px;
  background-color: #ccc;
  height: 10px;
  position: relative;

  .schedule{
    position: absolute;
    left: 0;
    top: 0;
    height: 10px;
    width: 10px;
    background-color: #2097F3;
  }
}

.meetingListDelete{
  margin-bottom: 20px;
}

/deep/.isHideEdit, /deep/.isHidedel{
  display: none;
}

.timelineContent{
  max-height: 500px;
  overflow: auto;
  /deep/.ivu-timeline{
    display: flex;
    flex-wrap: wrap;
    // justify-content: center;
    margin-left: 25px;
  }

  .nodeExecuteTitle{
    margin-bottom: 20px;
    font-weight: 700;
    font-size: 14px;
  }

  .vertical{
    color: #ccc;
    font-weight: 400;
    margin: 0 5px;
  }

  .schedule{
    color: #2097F3;
  }
}

.taskRemark{
  width: 375px;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 6;
  overflow: hidden;

  .taskRemarkText{
    color: #999;
  }
}
</style>
