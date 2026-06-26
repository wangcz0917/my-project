<style lang="less" scoped>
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
.leftMenuTree {
  & > .ivu-tree-children {
    color: #495060 !important;
  }
}
.auditResult {
  line-height: 20px;
  margin: 12px 8px 22px;
  .auditTitle {
    margin-right: 10px;
  }
}
.mainHeaderL {
  height: 600px;
}
.detailMenu {
  width: 144px !important;
}
/deep/ .ivu-table-cell-ellipsis {
  white-space: pre-line;
  word-break: break-all;
}
/deep/ .attendance-name .ivu-table-cell-ellipsis {
  white-space: nowrap;
}
/deep/ .vertical-center-modal .ivu-card-head {
  border: none;
}
.mainHeader .promitText {
  margin-left: 10px;
}
</style>

<template>
  <div>
    <Row justify="center" align="middle">
      <Col span="24">
        <Card shadow="" style="heigth: 100%">
          <Row slot="title" class="mainHeader">
            <Col span="8">
              <Row type="flex" justify="start">
                <Button type="primary" icon="plus" @click="addUser"
                  >添加</Button
                >
              </Row>
            </Col>
            <Col span="16">
              <Row type="flex" justify="end" class="mainHeaderR">
                <!--搜索-->
                <div style="font-size: 12px">状态搜索：</div>
                <Select
                  v-model.trim="stateSearch"
                  placeholder="请选择议题状态"
                  clearable
                  style="width: 200px"
                  @on-change="changeMeetingEvent"
                >
                  <Option
                    v-for="item in performanceDetail"
                    :value="item.pkid"
                    :key="item.pkid"
                    >{{ item.pkid }}</Option
                  >
                </Select>
                <div style="margin-left: 10px; font-size: 12px">议题搜索：</div>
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
            <Col span="7">
              <Row type="flex" justify="start" class="mainFooterL">
                <Poptip
                  confirm
                  placement="top-start"
                  title="是否删除所选议题？"
                  @on-ok="ok"
                  @on-cancel="cancel"
                >
                  <Button type="error"  :disabled="endSelectData.length==0" icon="trash-a">删除</Button>
                </Poptip>
              </Row>
            </Col>
            <Col span="7">
              <Row type="flex" justify="center" class="mainFooterC">
                <!-- 文字描述 -->
                通过议题上报，组织时间开会，同时，可以跟进议题及任务情况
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
    <!-- 议题审批弹框 -->
    <Modal
      :mask-closable="false"
      v-model.trim="issueApproval"
      @on-cancel="cancelModal"
      width="520"
      id="issueApproval"
    >
      <p slot="header">
        <span>审批</span>
      </p>
      <div class="auditResult">
        <span class="auditTitle">审核结果：</span>
        <RadioGroup v-model="disabledGroup">
          <Radio label="通过"></Radio>
          <Radio label="不通过"></Radio>
        </RadioGroup>
      </div>
      <Form ref="step" :model="step" :label-width="80" :rules="stepRules">
        <FormItem label="备注：" prop="approvalRemarks">
          <Input
            v-model.trim="step.approvalRemarks"
            type="textarea"
            :autosize="{ minRows: 5 }"
            :maxlength="151"
            placeholder="请输入审核备注"
          ></Input>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button type="text" @click="issueApproval = false">关闭</Button>
        <Button type="primary" @click="addUserConfirm" :loading="loading"
          >确定</Button
        >
      </div>
    </Modal>
    <!--提交审核提示框-->
    <Modal :mask-closable="false" v-model.trim="modal3" width="360">
      <p slot="header" style="color: #19be6b; text-align: center">
        <Icon type="information-circled"></Icon>
        <span>提交审核</span>
      </p>
      <div style="text-align: center">
        <p>确认提交审核</p>
      </div>
      <div slot="footer">
        <Button type="success" size="large" long @click="submitAudit"
          >提交审核</Button
        >
      </div>
    </Modal>

    <addTaskMode 
      :taskMode="taskMode"
      @closeTaskMode="taskMode = false"
      @taskModalConfirm="taskModalConfirm"
      :isApprovalUsers="isApprovalUsers"
      :approveUserData="approveUser"
      :relationId="relationId"
      >
    </addTaskMode>
  </div>
</template>
<script>
import UploadFiles from "@/components/upload-files/upload-files";
import addTaskMode from "./component/addTaskMode.vue"
export default {
  components: {
    UploadFiles,
    addTaskMode,
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data() {
    return {
      identity: "", //获取身份
      issueCom: false, //完成议题提示框是否显示
      receiveMessage: [], //获取通知跳转的详情
      receiveMessageTotal: "", //获取通知跳转的总数
      judgmentAudit: false, //审核时只刷新审核中与已采纳
      dataTotal: 0, // 总条数
      currentPage: 1, // 当前页
      pageSize: 50, // 页面显示条数
      pageSizeOpts:[10,20,30,40,50,200],
      step: { approvalRemarks: "" }, //备注
      stateSearch: "全部", //状态搜索
      stateSearch1: "", //议题状态
      taskDetails: false, // 任务详情弹框
      issueApproval: false, //议题审批框
      disabledGroup: "通过", //议题审批框,默认通过
      userSearch: "", //议题名称查询
      endSelectData: [], //选中的议题
      modal3: false, //提交审核显示控制
      tableData1: [], // 议题列表数据
      allCellSec: false, // 表格全选
      taskTopicId: "", //审核时选则的对象
      creatorUserId: "", //记录创建人的id
      loading: false, //防止多次点击
      numberClicks: 0, //点击切换数据源

      //议题状态
      performanceDetail: [
        { pkid: "全部" },
        { pkid: "编辑中" },
        { pkid: "审核中" },
        { pkid: "已采纳" },
        { pkid: "已组会" },
        { pkid: "审核拒绝" },
        { pkid: "已完成" },
      ],
      stepRules: {
        approvalRemarks: [
          {
            required: true,
            type: "string",
            message: "请输入备注信息",
            trigger: "blur",
          },
        ],
      },

      approvedMemoColumns: [
        // 审核记录
        {
          title: "任务名称",
          key: "topicName",
          minWidth: 250,
          ellipsis: true,
        },
        {
          title: "截止时间",
          key: "time",
          width: 150,
          ellipsis: true,
        },
        {
          title: "牵头领导",
          key: "leadership",
          width: 90,
          ellipsis: true,
        },
        {
          title: "承办部门",
          key: "department",
          width: 160,
          ellipsis: true,
        },
        {
          title: "协助领导",
          key: "assistLeaders",
          width: 90,
          ellipsis: true,
        },
        {
          title: "状态",
          key: "static",
          width: 100,
          ellipsis: true, // 超出宽度部分省略
        },
        {
          title: "执行人",
          key: "executor",
          width: 90,
          ellipsis: true,
        },
      ],

      //议题列表
      tableColumns1: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec,
                disabled:
                  this.tableData1.filter((item, index) => {
                    return item.isSelect;
                  }).length == 0,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec = !this.allCellSec;
                  this.endSelectData = [];
                  this.tableData1.forEach((item) => {
                    if (item.status != 6 && item.status != 4) {
                      item._checked = value;
                      if (value) {
                        this.endSelectData.push(item);
                      }
                    }
                  });
                },
              },
            });
          },
          width: 60,
          align: "center",
          render: (h, params) => {
            return h(
              "Tooltip",
              {
                props: {
                  transfer: true,
                  content: "不可删除此议题",
                  placement: "right",
                  disabled: params.row.status != 4 && params.row.status != 6,
                },
              },
              [
                h("Checkbox", {
                  props: {
                    value: params.row._checked,
                    disabled: !(
                      params.row.status != 4 && params.row.status != 6
                    ),
                  },
                  on: {
                    "on-change": (value) => {
                      //与数据双向绑定
                      params.row._checked = value;
                      this.tableData1[params.index]._checked =
                        params.row._checked;
                      if (value) {
                        this.addChose(params.row);
                      } else {
                        this.removeChose(params.row);
                      }
                      let flag = true; //默认选中
                      //判断全选
                      this.tableData1.forEach((item) => {
                        if (item.status != 4 && item.status != 6) {
                          if (!item._checked) {
                            flag = false;
                          }
                        }
                      });
                      this.allCellSec = flag;
                    },
                  },
                }),
              ]
            );
          },
        },
        {
          title: "议题名称",
          key: "topicName",
          minWidth: 200,
          // ellipsis: true,
          render: (h, params) => {
            let texts = params.row.topicName; //这里的params.row.id  是  key值
            return h("span",{
              attrs: {title: texts},
              style:{
                cursor:"pointer"
              }
            },texts)
          },
        },
        {
          title: "发起人",
          key: "originatorUserName",
          width: 150,
          ellipsis: true,
          className: "attendance-name",
        },
        {
          title: "创建人",
          key: "creatorUserName",
          width: 150,
          ellipsis: true,
          className: "attendance-name",
        },
        {
          title: "创建时间",
          key: "createTime",
          width: 140,
          ellipsis: true,
        },
        {
          title: "状态",
          key: "status",
          width: 100,
          ellipsis: true,
          render: (h, params) => {
            const row = params.row;
            let auditStatus = row.status; //状态
            let mStatus = "";
            switch (auditStatus) {
              case 1:
                mStatus = 1;
                break;
              case 2:
                mStatus = 2;
                break;
              case 3:
                mStatus = 3;
                break;
              case 4:
                mStatus = 4;
                break;
              case 5:
                mStatus = 5;
                break;
              case 6:
                mStatus = 6;
                break;
              default:
                mStatus = 6;
            }

            let statusObj = {
              //s为自行添加的字母 后面数字为状态
              s1: { color: "#FFCC00", text: "编辑中" },
              s2: { color: "#f90", text: "审核中" },
              s3: { color: "#2d8cf0", text: "已采纳" },
              s4: { color: "#82af6f", text: "已组会" },
              s5: { color: "#ed3f14", text: "审核拒绝" },
              s6: { color: "#abbac3", text: "已完成" },
            };
            let showobj; //返回的数字对象集合
            if (statusObj["s" + mStatus]) {
              showobj = statusObj["s" + mStatus];
            } else {
              showobj = statusObj["s"];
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
          width: 400,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "edit",
                      size: "small",
                      disabled: !(
                        params.row.status == 1 || params.row.status == 5
                      ),
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.taskDetails = true;
                        this.$router.push({
                          name: "issueAdd",
                          params: { step: params.row },
                        });
                      },
                    },
                  },'修改'),
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "document-text",
                      size: "small",
                    },
                    style: {
                      margin: "0 2px",
                      display: false ? "none" : "inline-block",
                    },
                    on: {
                      click: () => {
                        let emums = JSON.parse(sessionStorage.getItem("emums"));
                        this.$router.push({
                          name: "issueDetails",
                          query: { 
                            pkid: params.row.pkid,
                            taskTopicId: params.row.pkid,
                            isTopics: true, 
                            approvalId:params.row.pkid, 
                            relationType: emums.WorkflowRelationTypeEnum.TASK_TOPIC_ID,
                            creatorName: params.row.creatorUserName,
                          },
                        });
                      },
                    },
                  },'详情'),
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "checkmark",
                      size: "small",
                      disabled: !(params.row.status == 4),
                    },
                    style: {
                      margin: "0 2px",
                      display: this.identity ? "" : "none",
                    },
                    on: {
                      click: () => {
                        this.taskTopicId = params.row.pkid;
                        this.$Modal.confirm({
                          title: '完成议题',
                          content: '<p>是否完成本次议题？</p>',
                          onOk: () => {
                            this.confirmCompleted();
                          },
                          onCancel: () => {
                            
                          }
                        });
                      },
                    },
                  },'完成'),

                  h("Button", {
                    props: {
                      type: "info",
                      icon: "plus-round",
                      size: "small",
                      disabled: params.row.status == 5 || params.row.status == 2,
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.getIsApprovalUser(params.row)
                      },
                    },
                  },'任务'),
            ]);
          },
        },
      ],

      perPeopleModal:false,
      modelUserData:[],  // 全部的人员
      selectDelUser:[],  // 选择的人员
      userPageNo:1,
      userPageSize:200,
      taskMode:false,
      relationId:"",      // 议题id
      isApprovalUsers:false,    // 是否显示参会人员内添加审批人
      approveUser: [],           // 参会人员
    };
  },
  methods: {
    // 获取参会人员当执行人
    getIsApprovalUser(row){
      this.relationId = row.pkid;
      this.approveUser = [];
      row.taskTopicSeatsUserIds.map((item)=>{
        this.approveUser.push({
          userID:item,
        })
      })
      row.seatsuser.split(",").map((item,index)=>{
        this.approveUser[index].userName = item;
      })

      this.taskMode = true;
    },
    // 保存议题任务
    taskModalConfirm(formItem,callBack){
      // 议题任务
      formItem.relationType = 6; 
      formItem.relationId = this.relationId;
      this.$app
        .post("/assignment/addAssignment", formItem)
        .then(res => {
          if (res.data.code == 0) {
            this.taskMode = false;
            this.$Message.success("新增成功");
            this.dataList();
            if (callBack) {
              callBack();
            }
          } else{
            this.$Message.warning(res.data.msg);
          }
        });
    },
    // 选择删除
    ok() {
      this.allCellSec = false;
      if (this.endSelectData.length === 0) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
      var str = "";
      this.endSelectData.map((item) => {
        str += item.pkid + ",";
      });
      str = str.slice(0, str.length - 1);
      this.$app
        .post("/taskTopic/deleteTaskTopic", {
          deleteId: str,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("删除成功");
            this.accessIssues();
            this.unexamiunedIssues();
          }
        });
    },
    // 删除取消
    cancel() {
      this.endSelectData = [];
      this.dataList();
    },
    // 关闭模态框清空表单验证
    cancelModal() {
      this.taskDetails = false;
      this.issueApproval = false;
    },
    //提交审核
    submitAudit() {
      var temp = {};
      temp.taskTopicId = this.taskTopicId;
      temp.status = 2;
      this.$app.post("/taskTopic/updateTaskTopicStatus", temp).then((res) => {
        //获取排序最大值
        if (res.data.code == 0) {
          this.modal3 = false;
          this.$Message.success("提交审核成功，等待秘书审核");
          this.accessIssues();
          this.unexamiunedIssues();
        } else if (res.data.code == 1) {
          this.$Message.error(res.data.msg);
        }
      });
    },
    changeMeetingEvent() {
      switch (this.stateSearch) {
        case "编辑中":
          this.stateSearch1 = 1;
          break;
        case "审核中":
          this.stateSearch1 = 2;
          break;
        case "已采纳":
          this.stateSearch1 = 3;
          break;
        case "已组会":
          this.stateSearch1 = 4;
          break;
        case "审核拒绝":
          this.stateSearch1 = 5;
          break;
        case "已完成":
          this.stateSearch1 = 6;
          break;
        default:
          this.stateSearch1 = "";
      }
      this.judgmentAudit = this.stateSearch1 == 2
      this.accessIssues();
    },
    //议题审批
    addUserConfirm() {
      this.$refs["step"].validate((valid) => {
        if (valid) {
          this.loading = true;
          var temp = {};
          if (this.disabledGroup === "通过") {
            temp.auditStatus = 3;
          } else if (this.disabledGroup === "不通过") {
            temp.auditStatus = 5;
          }
          temp.taskTopicId = this.taskTopicId;
          temp.approvalRemarks = this.step.approvalRemarks;
          this.$app.post("/taskTopic/audit", temp).then((res) => {
            if (res.data.code == 0) {
              //通知普通用户审核结果
              var arr = {};
              arr.creatorUserId = this.creatorUserId;
              arr.auditStatus = temp.auditStatus;
              this.$_commSocket.sendStorage("auditResult", arr);
              this.loading = false;
              this.$Message.success("审核成功");
              this.issueApproval = false;
              if (!this.judgmentAudit) {
                this.accessIssues();
                this.unexamiunedIssues("onlyRead");
              } else {
                this.unexamiunedIssues();
              }
              //初始化
              this.step.approvalRemarks = "";
            }
          });
        }
      });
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
        }else{
          this.$Message.error(res.data.msg)
          // this.issueCom = false;
          this.accessIssues();
        }
      });
    },
    //获取我的议题列表
    accessIssues(value) {
      this.$app
        .post("/taskTopic/taskTopicList", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          topicName: value,
          status: this.stateSearch1,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.tableData1 = res.data.data.taskTopics;
            // 创建人ids
            let creatorUserIds = [];
            // 发起人ids
            let originatorUserIdS = [];
            this.tableData1.forEach((item) => {
              if (item.status != 4 && item.status != 6) {
                item.isSelect = true;
              }
              this.$set(item, "_checked", false);
              creatorUserIds.push(item.creator);
              originatorUserIdS.push(item.originatorUserId);
            });

            let userIds = [];
            userIds = [...new Set([...creatorUserIds, ...originatorUserIdS])];
            this.dataTotal = res.data.data.total;
            this.allCellSec = false;
            this.getUserList(userIds);
          }
        });
    },
    // 根据人员ids获取人员信息
    getUserList(userIds){
      this.$app
        .post("/user/list", { userIds })
        .then((res) => {
          if (res.data.code == 0) {
            let ids = [];
            res.data.data.map((item)=>{
              ids.push(item.id);
            })
            this.tableData1.forEach((item) => {
              if (ids.indexOf(item.creator) != -1) {
                item.creatorUserName = res.data.data[ids.indexOf(item.creator)].nickName;
              }
              if (ids.indexOf(item.originatorUserId) != -1) {
                item.originatorUserName = res.data.data[ids.indexOf(item.originatorUserId)].nickName;
              }
            });
          } else{
            this.$Message.error(res.data.msg)
          }
        });
    },
    
    dataList(value) {
      this.accessIssues(value);
    },
    // 搜索
    searchList() {
      this.currentPage = 1;
      this.$misc.debounce((()=>{
        this.accessIssues(this.userSearch);
      }));
    },
    // 翻页
    changePage(pageNo) {
      this.allCellSec = false;
      this.currentPage = pageNo; // 更改当前页
      this.dataList(); // 重新获取数据
    },
    // 切换分页数量
    changePageSize(size){
      this.allCellSec = false;
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.dataList();
      }
    },
    // 添加
    addUser() {
      this.$router.push({
        name: "issueAdd",
        query: {},
      });
    },
    //获取未审核的议题
    unexamiunedIssues(value) {
      this.$app.post("/taskTopic/approvalTaskTopicList").then((res) => {
        if (res.data.data) {
          this.receiveMessage = res.data.data.taskTopics;
          if(this.receiveMessage.length === 0){
            this.judgmentAudit = false;
            this.stateSearch = "全部"
            this.accessIssues()
          }
          this.receiveMessageTotal = res.data.data.auditSize;
        }
        this.receiveMessage.forEach((item) => {
          switch (item.meetingType) {
            case 1:
              item.meetingType = "党组会";
              break;
            case 2:
              item.meetingType = "办公会";
              break;
            case 3:
              item.meetingType = "碰头会";
              break;
            case 4:
              item.meetingType = "检委会";
              break;
          }
          if (this.judgmentAudit && value != "onlyRead") {
            this.tableData1 = this.receiveMessage;
          }
        });
      });
    },
    //未审核议题的详情
    headerTitle() {
      //审核时只刷新审核中与已采纳
      if (!this.judgmentAudit) {
        this.judgmentAudit = true;
        this.unexamiunedIssues();
        this.stateSearch = "审核中"
      }
    },
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
    addChose(data) {
      //选项发生变化的时候使用
      this.endSelectData.push(data);
    },
    removeChose(data) {
      // if(data.pkid == this.endSelectDatad)
      this.endSelectData.forEach((item, index) => {
        if (item.pkid == data.pkid) {
          this.endSelectData.splice(index, 1);
        }
      });
    },
  },
  created() {
    this.accessIssues();
    //获取未审核的议题
    this.unexamiunedIssues();
    // 是否是会务人员
    this.identity = this.$_isSpecialRole().CONFERENCE_COORDINATOR;
  },
};
</script>
