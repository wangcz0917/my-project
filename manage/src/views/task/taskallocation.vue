<style lang="less" scoped>
/deep/ .cascader-multi .ivu-cascader-menu {
  width: auto;
  min-width: 150px;
}
.vertical-center-modal {
  display: flex;
  align-items: center;
  justify-content: center;

  .ivu-modal {
    top: 0;
  }
}
textarea::-webkit-input-placeholder {
  color: #ccc;
}
/deep/ .ivu-table-cell-ellipsis {
  white-space: pre-line;
  word-break: break-all;
}
.mainFooterNav {
  margin: 14px 0;
}
.mainHeaderR {
  color: #666;
}
.lineupPeople {
  display: inline-block;
}
</style>

<template>
  <div>
    <Row type="flex" justify="center" align="middle" class="advanced-router">
      <Col span="24">
        <Card shadow="">
          <Row slot="title" class="mainHeader">
            <Col span="24">
              <Row type="flex" justify="end" class="mainHeaderR">
                <!--搜索-->
                <div style="font-size: 12px">议题搜索：</div>
                <Input
                  v-model.trim="userSearch"
                  placeholder="请输入议题名称查询"
                  style="width: 200px"
                  @on-change="searchList"
                  clearable
                />
              </Row>
            </Col>
          </Row>
          <Table
            ref="T1"
            :columns="tableColumns1"
            :data="tableData1"
            @on-selection-change="changeChose"
            stripe
          ></Table>
          <Row class="mainFooter" type="flex" align="middle" justify="center">
            <Col span="7"></Col>
            <Col span="7">
              <Row type="flex" justify="center" class="mainFooterC">
                <!-- 文字描述 -->
                通过任务分配，及时跟进任务完成情况
              </Row>
            </Col>
            <Col span="10">
              <Row type="flex" justify="end" class="mainFooterR">
                <Page
                  :total="dataTotal"
                  :current="currentPage"
                  :pageSize="pageSize"
                  @on-change="changePage"
                  show-sizer
                  @on-page-size-change="changePageSize"
                  :page-size-opts="pageSizeOpts"
                ></Page>
              </Row>
            </Col>
          </Row>
        </Card>
      </Col>
    </Row>
    <!--任务分配提示框-->
    <Modal
      :mask-closable="false"
      :width="1000"
      v-model.trim="taskDetails"
      title="任务分配"
      @on-cancel="cancelModalTask"
      class-name="vertical-center-modal"
      footer-hide
    >
      <Table
        ref="T1"
        :columns="taskListAllColumns"
        :data="taskListAll"
        @on-selection-change="changeChose"
        stripe
      ></Table>
      <Row type="flex" justify="space-between" class="mainFooterNav">
        <div class="addButton">
          <Button type="primary" icon="plus" @click="addingTaskDetails"
            >添加任务</Button
          >
        </div>
        <Page
          :total="dataTastTotal"
          :current="currentPage"
          :pageSize="pageSize"
          @on-change="changeTastPage"
        ></Page>
      </Row>
    </Modal>
    <!-- 删除提示框 -->
    <Modal :mask-closable="false" v-model.trim="modal2" width="360">
      <p slot="header" style="color: #f60; text-align: center">
        <Icon type="information-circled"></Icon>
        <span>确认删除</span>
      </p>
      <div style="text-align: center">
        <p>删除后将无法恢复</p>
      </div>
      <div slot="footer">
        <Button type="error" size="large" long @click="deleteIssueTask"
          >删除</Button
        >
      </div>
    </Modal>
    <!--完成任务提示框-->
    <Modal :mask-closable="false" v-model.trim="modal3" width="360">
      <p slot="header" style="color: #19be6b; text-align: center">
        <Icon type="information-circled"></Icon>
        <span>确认完成任务</span>
      </p>
      <div style="text-align: center">
        <p>确认完成任务</p>
      </div>
      <div slot="footer">
        <Button type="success" size="large" long @click="completeIssueTask"
          >确认完成</Button
        >
      </div>
    </Modal>
    <!--完成议题提示框-->
    <!-- <Modal :mask-closable="false" v-model.trim="issueCom" width="360">
      <p slot="header" style="color: #19be6b; text-align: center">
        <Icon type="information-circled"></Icon>
        <span>确认完成议题</span>
      </p>
      <div style="text-align: center">
        <p>确认完成，议题下所有任务变为已完成状态</p>
      </div>
      <div slot="footer">
        <Button type="success" size="large" long @click="confirmCompleted"
          >确认完成</Button
        >
      </div>
    </Modal> -->
    <!--修改任务分配提示框-->
    <modifyTaskLocation
      :modify="modifyDetails"
      :step="step"
      @task-colse="taskColse"
      @task-submit="handleSubmit"
      @showPerPeople="showPerPeople"
      :isTopicShow="isTopicShow"
      :loading="loading"
      :executorUserName="executorUserName"
    ></modifyTaskLocation>
    <!--任务详情提示框-->
    <taskallocationDetails
      :approved="approvedMemo"
      :step="step"
      :taskAbortTime="taskAbortTime"
      @module-colse="moduleColse"
    ></taskallocationDetails>
    <!-- 选择发起人弹框单双选 -->
    <!-- <SelectPersonnel
      :peopleModal="perPeopleModal"
      :chooseChanceMore="chooseChance"
      @radio-end="addUserConfirm"
      @module-colse="closeUser"
      :chooseChance="chooseChance"
    ></SelectPersonnel> -->

    <userSeletModal
      :peopleModal="perPeopleModal"
      @module-colse="perPeopleModal = false"
      @radio-end="addUserConfirm"
      componentType="radio"
      :modelUserData="modelUserData"
      @getUserData="getUsersByDept"
      :selectRadioUser="selectRadioUser"
      :isShowStyle="true">
    </userSeletModal>
  </div>
</template>
<script>
// import SelectPersonnel from "@/components/select-personnel/SelectPersonnel";
import taskallocationDetails from "./components/taskallocationDetails";
import modifyTaskLocation from "./components/modifyTaskLocation";

// 人员选择弹框
import userSeletModal from "@/components/userSelet-modal/userSeletModal";
export default {
  components: {
    // SelectPersonnel,
    taskallocationDetails,
    modifyTaskLocation,
    userSeletModal
  },
  data() {
    return {
      deptUserList: [], //选择人员的数据
      userListData: [], //确认选中的人员
      department: [], //所属部门列表
      perPeopleModal: false, //人员选择框
      rowPkid: "", //记录操作行的id
      identity: "", //用户的身份

      modal3: false, //控制完成任务提示框
      approvedMemo: false, //控制任务详情弹框
      taskTopicId: "", //记录任务分配议题的pkid
      reporterId: "", //汇报人id
      choosePerson: "", //当前选中的人员
      chooseChance: 0, //实现数据回显
      dataTotal: 0, // 总条数
      dataTastTotal: 0, // 任务总条数
      currentPage: 1, // 当前页
      pageSize: 50, // 页面显示条数
      pageSizeOpts:[10,20,30,40,50,200],

      modifyDetails: false, //修改任务详情
      loading: false, //保存时防止多次点击
      isTopicShow: false, //控制任务添加与修改
      taskDetails: false, // 任务详情弹框
      taskListAll: [], //任务的数据
      userSearch: "", // 议题名称查询
      issueCom: false, //完成议题提示框是否显示

      endSelectData: [], //人员选择器选中的人
      deleteTask: "", //单个删除任务
      executorUserName: "", //协助领导名字
      bealeaderUserName: "", //牵头领导名字
      completeTaskId: "", //完成任务的id
      modal2: false, //控制删除提示框
      taskTopicDetailsId: "", //任务的id
      taskAbortTime: "", //截止时间,解决出现标准时间
      tableData1: [], // 议题列表数据

      step: {}, //议题对象
      step1: { //议题对象备份
        taskTopicName: "", //议题名称
        taskMemo: "", //任务内容
        status: "", //任务状态
        bealeaderUserId: 0, //牵头领导id
        assistUserId: 0, //协助领导id
        executorUserId: 0, //执行人id
        executorUserName: "", //执行人名字
        departmentIds: new Array(), //呈办部门,
        undertakeDepartmentId: new Array(), //呈报部门的id,
        undertakeDepartmentName: "", //呈报部门名称,
        taskAbortTime: "", //截止时间
        creatorUserName: "", //创建人
        createTime: "", //创建时间
        taskDetailsName: "", // 党组会会次
        completeScheduleDescription: "", //完成情况
      },
      allCellSec: false, // 表格全选

      modelUserData: [],      // 选择器人员数据
      selectRadioUser: {},    // 已选发起人

      pageNo:1,
      pageSizeCon:200,

      //议题列表
      tableColumns1: [
        {
          title: "议题名称",
          key: "topicName",
          minWidth: 200,
          ellipsis: true,
          render: (h, params) => {
            let texts = params.row.topicName; //这里的params.row.id  是  key值
            return h("span",{
              attrs: {title: texts},
              style:{
                cursor:"pointer"
              }
            },texts)
            // if (params.row.topicName != null) {
            //   if (params.row.topicName.length > 60) {
            //     texts = params.row.topicName.slice(0, 60) + "..."; //进行数字截取
            //   } else {
            //     texts = params.row.topicName;
            //   }
            // }
            // return h("div", [
            //   h(
            //     "Tooltip",
            //     {
            //       props: {
            //         placement: "top",
            //         transfer: true,
            //       },
            //     },
            //     [
            //       texts,
            //       h(
            //         "span",
            //         {
            //           slot: "content",
            //           style: {
            //             whiteSpace: "normal",
            //           },
            //         },
            //         params.row.topicName
            //       ),
            //     ]
            //   ),
            // ]);
          },
        },
        {
          title: "创建时间",
          key: "createTime",
          width: 150,
          ellipsis: true, // 超出宽度部分省略
        },
        {
          title: "完成情况",
          key: "completedTaskNum",
          width: 150,
          ellipsis: true,
        },
        {
          title: "操作",
          key: "action",
          width: 160,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "任务分配",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "document",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.taskListAll = [];
                        this.taskTopicDetailsId = "";
                        this.taskTopicId = params.row.pkid;
                        this.reporterId = params.row.reporterId;
                        this.getTaskTable(params.row.reporterId);
                        this.taskDetails = true;
                      },
                    },
                  },'分配'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "完成议题",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "checkmark",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        // this.issueCom = true;
                        this.taskTopicId = params.row.pkid;
                        this.confirmCompleted()
                      },
                    },
                  },'完成'),
                ]
              ),
            ]);
          },
        },
      ],
      //任务详情
      taskListAllColumns: [
        {
          title: "任务名称",
          key: "taskDetailsName",
          minWidth: 200,
          ellipsis: true,
          render: (h, params) => {
            let texts = params.row.taskDetailsName; //这里的params.row.id  是  key值
            if (params.row.taskDetailsName != null) {
              if (params.row.taskDetailsName.length > 50) {
                texts = params.row.taskDetailsName.slice(0, 50) + "..."; //进行数字截取
              } else {
                texts = params.row.taskDetailsName;
              }
            }
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    placement: "top",
                    transfer: true,
                  },
                },
                [
                  texts,
                  h(
                    "span",
                    {
                      slot: "content",
                      style: {
                        whiteSpace: "normal",
                      },
                    },
                    params.row.taskDetailsName
                  ),
                ]
              ),
            ]);
          },
        },
        {
          title: "下发人",
          key: "fillUserName",
          width: 150,
          ellipsis: true,
        },
        {
          title: "截止时间",
          key: "taskAbortTime",
          width: 150,
          ellipsis: true,
        },
        {
          title: "状态",
          key: "status",
          width: 100,
          ellipsis: true,
          render: (h, params) => {
            const row = params.row;
            let auditStatus = row.status; //完成情况
            let mStatus = "";
            if (auditStatus == 1) {
              mStatus = 1;
            } else if (auditStatus == 2) {
              mStatus = 2;
            }

            let statusObj = {
              //s为自行添加的字母 后面数字为状态
              s1: { color: "#abbac3", text: "已完成" },
              s2: { color: "#2d8cf0", text: "未完成" },
            };
            let showobj; //返回的数字对象集合
            if (statusObj["s" + mStatus]) {
              showobj = statusObj["s" + mStatus];
            }
            return h(
              "Tag",
              {
                props: {
                  type: "border",
                  color: showobj.color,
                },
                style: {
                  cursor: "default",
                },
              },
              showobj.text
            );
          },
        },
        {
          title: "操作",
          key: "action",
          width: 300,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "修改任务",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "primary",
                      icon: "edit",
                      size: "small",
                      // shape: "circle",
                      disabled: params.row.status === 1,
                    },
                    style: {
                      margin: "0 2px",
                      // display: this.identity === "普通用户"&&!this.isShowAdd ? "none" : "",
                    },
                    on: {
                      click: () => {
                        this.loading = false;
                        this.modifyDetails = true;
                        this.isTopicShow = true;
                        this.$app
                          .post("/taskTopic/gettaskByTaskId", {
                            taskId: params.row.pkid,
                          })
                          .then((res) => {
                            if (res.data.code == 0) {
                              this.step = res.data.data;
                              this.taskTopicDetailsId = params.row.pkid;
                            }
                          });
                      },
                    },
                  },"修改"),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "任务详情",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "document-text",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.approvedMemo = true;
                        this.$app
                          .post("/taskTopic/gettaskByTaskId", {
                            taskId: params.row.pkid,
                          })
                          .then((res) => {
                            if (res.data.code == 0) {
                              this.step = res.data.data;
                              this.taskAbortTime = res.data.data.taskAbortTime;
                            }
                          });
                      },
                    },
                  },"详情"),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "完成任务",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "checkmark",
                      size: "small",
                      // shape: "circle",
                      disabled: params.row.status === 1,
                    },
                    style: {
                      margin: "0 2px",
                      display: this.identity === "普通用户" ? "none" : "",
                    },
                    on: {
                      click: () => {
                        this.completeTaskId = params.row.pkid;
                        this.modal3 = true;
                      },
                    },
                  },'完成'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "删除任务",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "error",
                      icon: "android-delete",
                      size: "small",
                    },
                    style: {
                      margin: "0 2px",
                      // display: this.identity === "普通用户"&&!this.isShowAdd ? "none" : "",
                    },
                    on: {
                      click: () => {
                        this.modal2 = true;
                        this.deleteTask = params.row.pkid;
                      },
                    },
                  },'删除'),
                ]
              ),
            ]);
          },
        },
      ],
    };
  },
  methods: {
    // 根据部门ID获取人员集合
    getUsersByDept (data, searchVal) {
      if(data[0].type){
        this.pageNo++
      }else if(data[0].type==undefined){
        this.pageNo=1
        this.modelUserData=[]
      }
      let userData = [];
      let userType = JSON.parse(sessionStorage.getItem("emums")).userType;
      this.$app
        .post("/meeting-appoint/selector-users?a=" + Math.random(), {
          "departmentId": data[0].id,
          "search": searchVal,
          "pageNo":this.pageNo,
          "pageSize":this.pageSizeCon,
          "onlyMeetingServiceUser":false,     // 查询会务人员
          "userTypes": [userType.normal, userType.work, userType.clerk, userType.temp],   // 查询人员类型
        })
        .then((response) => {
          if (response.data.code == 0) {
            var data={}
            data.total=response.data.data.total
            data.userList=[]
            response.data.data.records.map((item,index)=>{
              data.userList.push({
                nickname:item.nickname,
                id:item.pkid,
                pkid:item.pkid,
                encryptLevel:item.encryptLevel,
                encryptLevelText:item.encryptLevelText
              })
            })

            userData.push(data);
            if(this.modelUserData.length>0){
              var userList=JSON.parse(JSON.stringify(this.modelUserData[0])) 
              var newUserList =  JSON.parse(JSON.stringify(userData[0]));
              for(var i=0;i<newUserList.userList.length;i++){
                userList.userList.push(newUserList.userList[i])
              }
              userData[0].userList= userList.userList
              this.$nextTick(()=>{
                this.modelUserData = JSON.parse(JSON.stringify(userData));
              })
            }else{
              this.modelUserData = userData;
            }
    
          }
        });
    },
    showPerPeople(e, value) {
      if (value === 3) {
        this.step.judgment = 3;
        setTimeout(() => {
          this.chooseChance = this.step.assistUserId;
        }, 100);
      } else if (value === 4) {
        this.step.judgment = 4;
        setTimeout(() => {
          this.chooseChance = this.step.executorUserId;
          this.selectRadioUser = {
            userID: this.step.executorUserId,
            nickname: this.step.executorUserName
          }
        }, 100);
      }
      e.stopPropagation();
      e.preventDefault();
      setTimeout(() => {
        this.perPeopleModal = true;
      }, 100);
    },
    //添加任务详情
    addingTaskDetails() {
      // 通知客户端刷新议题任务
      this.taskTopicDetailsId = '';
      this.step = JSON.parse(JSON.stringify(this.step1));
      this.loading = false;
      this.modifyDetails = true;
      this.isTopicShow = false;
    },
    //删除任务
    deleteIssueTask() {
      this.allCellSec = false;
      this.$app
        .post("/taskTopic/deleteTask", {
          deleteId: this.deleteTask,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.changeTastPage(this.currentPage);
            this.modal2 = false;
            $(".addButton").css({ visibility:'visible' });
            this.$Message.success("删除成功");
            this.notifyClient();
            //判断任务数量决定是否要通知议题刷新
            if (this.dataTastTotal==1){
              this.clientTopicReload();
            }
            this.getTaskTable();
          }
        });
    },
    //完成任务
    completeIssueTask() {
      this.allCellSec = false;
      this.$app
        .post("taskTopic/updateTaskStatus", {
          taskId: this.completeTaskId,
          status: 1,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.changeTastPage(this.currentPage);
            this.modal3 = false;
            this.$Message.success("完成任务");
            this.notifyClient();
          }
        });
    },
    getUserName(choosePerson) {
      var getUserName = this.userListData.filter(
        (item) => item.userID == choosePerson
      )[0].userName;
      return getUserName;
    },
    //议题完成
    confirmCompleted() {
      var temp = {};
      temp.status = 6;
      temp.taskTopicId = this.taskTopicId;
      this.$app.post("/taskTopic/updateTaskTopicStatus", temp).then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("完成议题");
          // this.issueCom = false;
          this.accessIssues();
          this.notifyClient();
        }else{
          this.$Message.error(res.data.msg)
          // this.issueCom = false;
          this.accessIssues();
        }
      });
    },
    // 确认人员
    async addUserConfirm(choosePerson,choosePersonRecordData) {
      if(choosePerson==""){
        this.$Message.info("请先选择人员")
      } else {
      this.selectRadioUser = choosePersonRecordData
      this.chooseChance = choosePerson;
      // await this.findDeptData(deptUserList);
      if (this.step.judgment === 4) {
        this.step.executorUserId = choosePerson;
        this.executorUserName = choosePersonRecordData.nickname;
        this.step.executorUserName = choosePersonRecordData.nickname
      }
      this.perPeopleModal = false;
      }

    },
    findDeptData(data) {
      for (let item of data) {
        this.userListData = this.userListData.concat(item.userList);
        if (item.children) {
          this.findDeptData(item.children);
        }
      }
    },
    //关闭任务详情提示框
    moduleColse() {
      this.approvedMemo = false;
    },
    //关闭任务修改提示框
    taskColse() {
      this.modifyDetails = false;
    },
    getTaskTable(value) {
      this.$app
        .post("/taskTopic/getTaskInfoByTaskTopicId", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          taskTopicId: this.taskTopicId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.taskListAll = res.data.data.taskTopicDetailsList;
            this.rowPkid = this.taskTopicId;
            this.dataTastTotal = res.data.data.total;
          }
        });
    },
    // 选择删除
    ok() {
      if (this.endSelectData.length === 0) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
    },
    // 关闭人员选择框
    closeUser() {
      this.perPeopleModal = false;
    },
    //任务分配关闭刷新页面
    cancelModalTask() {
      this.taskDetails = false;
      this.accessIssues();
    },
    //获取我的议题列表
    accessIssues(value) {
      this.$app
        .post("/taskTopic/getTaskTopicListByAssignedTasksTopic", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          topicName: value,
        })
        .then((res) => {
          if (res.data.code == 0) {
            if (res.data.data.taskTopics) {
              this.tableData1 = res.data.data.taskTopics;
              this.tableData1.forEach((item) => {
                this.$set(item, "_checked", false);
              });
            } else {
              this.tableData1 = [];
            }
            this.dataTotal = res.data.data.total;
            this.allCellSec = false;
          }
        });
    },
    // 请输入议题名称查询
    searchList() {
      this.currentPage = 1;
      this.$misc.debounce((()=>{
        this.accessIssues(this.userSearch);
      }));
    },
    // 翻页
    changePage(pageNo) {
      this.currentPage = pageNo; // 更改当前页
      this.accessIssues(); // 重新获取数据
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.accessIssues();
      }
    },
    // 任务翻页
    changeTastPage(pageNo) {
      this.$app
        .post("/taskTopic/getTaskInfoByTaskTopicId", {
          pageNo: pageNo,
          pageSize: this.pageSize,
          taskTopicId: this.rowPkid,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.taskListAll = res.data.data.taskTopicDetailsList;
          }
        });
    },
    // 通知客户端更新议题任务
    notifyClient(){
      const clientType = this.$store.state.app.enums.clientType;
      this.$_commSocket.sendTo_Meeting_Client("issuesTask", null, null, [clientType.ELEVATOR, clientType.PAD, clientType.PAD_BIG_SCREEN, clientType.WAIT_ROOM]);
    },
    // 通知客户端刷新议题
    clientTopicReload(){
      const clientType = this.$store.state.app.enums.clientType;
      // 通知客户端、PAD、PAD大屏、候会室 门牌
      this.$_commSocket.sendTo_Meeting_Client("topicReload", {meetingId:this.step.meetingId}, this.step.meetingId, [clientType.ELEVATOR, clientType.PAD, clientType.PAD_BIG_SCREEN, clientType.WAIT_ROOM,clientType.DOORPLATE,clientType.WAIT_SCREEN]);
    },
    //保存
    handleSubmit(valid, steps) {
      if (valid) {
        this.loading = true;
        var undertakeDepartmentId = steps.departmentIds;
        var arr = {};
        if (this.taskTopicDetailsId) {
          arr.taskTopicDetailsId = this.taskTopicDetailsId;
        }
        if (this.taskTopicId) {
          arr.taskTopicId = this.taskTopicId;
        }
        arr.assistUserId = steps.assistUserId;
        arr.bealeaderUserId = steps.bealeaderUserId;
        arr.executorUserId = steps.executorUserId; //执行人
        arr.taskAbortTime = steps.taskAbortTime;
        arr.taskDetailsName = steps.taskDetailsName;
        if (steps.completeScheduleDescription) {
          arr.completeScheduleDescription = steps.completeScheduleDescription;
        }
        if (steps.taskMemo) {
          arr.taskMemo = steps.taskMemo;
        }
        //防止多次点击
        this.$app
          .post("/taskTopic/saveOrEditTaskTopicDetail", arr)
          .then((res) => {
            if (res.data.code == 0) {
              this.$Message.success("保存成功");
              this.notifyClient();
              this.modifyDetails = false;
              //判断任务数量决定是否要通知议题刷新
              if (this.dataTastTotal==0){
                this.clientTopicReload();
              }
              this.getTaskTable();
            } else if (res.data.code == 1) {
              this.$Message.error(res.data.msg);
              setTimeout(() => {
                this.loading = false;
              }, 500);
            }
          });
      }
    },
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
  },
  created() {
    //获取我的议题列表
    this.accessIssues();
  },
};
</script>
