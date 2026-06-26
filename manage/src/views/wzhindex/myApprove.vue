<template>
  <div>
    <Card :padding="0" :shadow="false" :dis-hover="true" :bordered="false">
      <Row slot="title">
        <Col span="12">
          <Row type="flex" justify="start" align="middle" class="mainHeaderL">
            <Icon type="ios-checkmark-outline"></Icon>
            <span class="approvalText">已审批：</span>
            <span class="approvalNum">{{ alreadyApprovalNum }}/{{ allTotal }} </span>
          </Row>
        </Col>
        <Col span="12">
          <Row type="flex" justify="end"  class="mainHeaderR">
            <Select style="width:200px" v-model="step.workflowApprovalStatus" clearable @on-change="changePage(1)" placeholder="请选择审批状态">
              <Option v-for="item in approvalStatusList" :value="item.type" :key="item.type">{{ item.lable }}</Option>
            </Select>
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle">
        <Table :data="tableData1" :columns="tableColumns1" stripe></Table>
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            
          </Col>
          <Col span="7">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              可进行会议，议题，议题任务等审批
            </Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="end" class="mainFooterR">
              <Page
                :total="dataTotal"
                :page-size="pageSize"
                :current="currentPage"
                @on-change="changePage"
                show-sizer
                @on-page-size-change="changePageSize"
                :page-size-opts="pageSizeOpts"
              ></Page>
            </Row>
          </Col>
        </Row>
      </Row>

      <Modal v-model="approveMode"
          title="审批"
          :mask-closable="false">
        <div class="modal-content">
          <Form ref="formItem"
                :model="formItem"
                :rules="ruleValidate"
                :label-width="80">
            <FormItem label="审批类型：">
              {{ workflowTypeStr }}
            </FormItem>
            <FormItem label="审核结果："
                      prop="approvalStatus">
              <RadioGroup v-model="formItem.workflowApprovalStatus">
                <Radio :label="0">通过</Radio>
                <Radio :label="1">不通过</Radio>
              </RadioGroup>
            </FormItem>
            <FormItem label="备注：" prop="workflowApprovalOpinion">
              <Input v-model.trim="formItem.workflowApprovalOpinion"
                  type="textarea"
                  :autosize="{ minRows: 5 }"
                  placeholder="请输入审核备注"></Input>
            </FormItem>
          </Form>
        </div>
        <div slot="footer">
          <Button type="text" @click="approveMode = false">取消</Button>
          <Button type="primary" :loading="approveLoading" @click="approveModalConfirm">确定</Button>
        </div>
      </Modal>
    </Card>
  </div>
</template>
<script>

export default {
  components: {
  },
  data() {
    return {
      approvalUserList:[],      // 审批人员集合
      approveMode:false,
      step:{
        workflowApprovalStatus:"",
      },
      approvalStatusList:[
        {
          type: 0,
          lable: "已通过"
        },
        {
          type: 1,
          lable: "审核拒绝"
        },
        {
          type: 2,
          lable: "待审批"
        },
        
      ],
      workflowTypeStr:"会议流程",
      relationId:"",
      workflowType:"",
      endSelectData:[],
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      meetingId:"",
      tableData1: [],
      tableColumns1: [
        {
          title: "审批名称",
          key: "relationName",
          sortable: false,
        },
        {
          title: "创建人",
          key: "creatorName",
          sortable: false,
          width:250,
        },
        {
          title: "审批状态",
          key: "workflowApprovalStatus",
          sortable: false,
          width:250,
          render: (h, params) => {
            let status = "";
            let color = "";
            switch (params.row.workflowApprovalStatus) {
              case 0:
                status = "已通过";
                color = "#82af6f";
                break;
              case 1:
                status = "审核拒绝";
                color = "#ed3f14";
                break;
              case 2:
                status = "待审批";
                color = "#ff9900";
                break;
              default:
                status = "无";
                color = "#abbac3";
            }
            return h(
              "div",
              [
                h(
                  "Tag",
                  {
                    props: {
                      type: "border",
                      color: color,
                    },
                    style: {
                      cursor: "default",
                    },
                  },
                  status
                ),
              ]
            );
          }
        },
        {
          title: "操作时间",
          key: "updateTime",
          sortable: false,
          width:250,
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          width:250,
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h("Button", {
                class: {
                  addressBox: true
                },
                props: {
                  type: "info",
                  icon: "document",
                  size: "small",
                },
                style: {
                  margin: "0 2px"
                },
                on: {
                  click: () => {
                    const row = params.row;
                    this.workflowType = row.workflowType;
                    this.relationType = row.relationType;
                    this.relationId = row.relationId;
                    this.noInfo(row.pkid, row);
                  }
                }
              },'详情'),
              h("Button", {
                class: {
                  addressBox: true
                },
                props: {
                  type: "warning",
                  icon: "android-checkbox-outline",
                  size: "small",
                  disabled: params.row.workflowApprovalStatus != 2
                },
                style: {
                  margin: "0 2px"
                },
                on: {
                  click: () => {
                    const row = params.row;
                    let setUserId = sessionStorage.getItem("setUserId");
                    this.formItem = {
                      workflowApprovalStatus: 0,            // 审批状态
                      workflowApprovalOpinion: "",          // 审批备注
                      workflowId: row.workflowId,           // 工作流id
                      approvalUser: setUserId,              // 审批用户
                      workflowNodeId: row.workflowNodeId,   // 工作流节点id
                      relationId: row.relationId,
                      approvalId: row.pkid,
                    }
                    this.approvalUserList = row.approvalUserList? JSON.parse(row.approvalUserList): [];
                    this.workflowType = row.workflowType;
                    this.workflowTypeStr = "";
                    switch(row.workflowType){
                      case 0:
                        this.workflowTypeStr = "会议流程";
                      break;
                      case 1:
                        this.workflowTypeStr = "会议纪要流程"
                      break;
                      case 2:
                        this.workflowTypeStr = "任务流程"
                      break;
                      case 3:
                        this.workflowTypeStr = "议题审核流程"
                      break;
                    }

                    this.relationId = row.relationId;
                    this.meetingId = row.meetingId;

                    this.approveMode = true;
                  }
                }
              },'审批'),
            ]);
          }
        }
      ],

      formItem:{
        workflowApprovalStatus: 0,     // 审批状态
        workflowApprovalOpinion: "",   // 审批备注
        workflowId:"",                 // 工作流id
        approvalUser:"",               // 审批用户
        workflowNodeId:"",             // 工作流节点id
        approvalId:"",
      },
      approveLoading: false,
      ruleValidate: {
        workflowApprovalOpinion: [
          { required: true, message: "请输入备注", trigger: "blur" },
          { validator: this.$misc.validateEmoji, trigger: "blur" },
        ]
      },
      // 已审批数量
      alreadyApprovalNum:0,
      // 全部的审批数量
      allTotal:0,
    };
  },
  computed: {
    
  },
  watch: {
   
  },
  methods: {
    // 跳转详情
    noInfo(pkid,row){
      // this.relationId;
      switch(this.workflowType){
        case 0:
          this.$router.push({
            name: "meeting_detail",
            query: { 
              meetingId: this.relationId, 
              closeMeeting: true, 
              resendMeeting: true, 
              auditStatus:true , 
              value:"name5",
              creatorName:row.creatorName, 
              approvalId: row.relationId, 
              relationType: row.relationType, 
              workflowType: row.workflowType,
              downloadFile: true,
            },
          });
          
        break;
        case 1:
          
        break;

        case 2:
          this.$router.push({
            name: "userMyTaskInfo",
            query: { 
              approvalId: row.relationId, 
              taskApprovalId: row.pkid, 
              relationType: row.relationType, 
              workflowType: row.workflowType, 
              value:"name5",
              creatorName:row.creatorName,
              completionRate:row.completionRate, 
              status:row.status,
              workflowId: row.workflowId,
            },
          });
          break;

        case 3:
          this.$router.push({
            name: "issueDetails",
            query: { 
              approvalId: row.relationId, 
              relationType: row.relationType, 
              workflowType: row.workflowType, 
              pkid: this.relationId, 
              taskTopicId:this.relationId,
              isTopics:true,
              value:"name5",
              creatorName:row.creatorName
            },
          });
          
        break;
      }

      
    },
    // 审批
    approveModalConfirm(){
      this.$refs['formItem'].validate((valid) => {
        if (valid) {
          this.approveLoading = true;
          this.$app
            .post("/workflow/modifyWorkApproval", this.formItem)
            .then(res => {
              if (res.data.code == 0) {
                this.approveLoading = false;
                this.approveMode = false;
                this.$Message.success("审批成功");
                this.changePage(1);
                this.$emit('getApproveNum');

                this.getPendingApproval();

                switch(this.workflowType){
                  // 会议流程
                  case 0:
                    this.sendChangeMeetingInfo();
                  break;
                  // 会议纪要流程
                  case 1:
                    
                  break;
                  // 任务流程
                  case 2:
                    this.notifyClient(this.meetingId);
                  break;
                  // 议题审核流程
                  case 3:
                    
                  break;
                }
              } else{
                this.$Message.warning(res.data.msg);
              }
            });
        }
      })
    },
    // 会议审批websocket
    sendChangeMeetingInfo(){
      const clientType = this.$store.state.app.enums.clientType;
      let userId = [];
      this.approvalUserList.map((item)=>{
        userId.push(item.userID);
      })
      this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type("changeMeetingInfo", null, 
        [
          {
            rooms: null,
            meetings: null,
            nodes: null,
            users: userId,
            clients: null,
            type: "Allow"
          },
          {
            rooms: null,
            meetings: null,
            nodes: null,
            users: null,
            clients: [clientType.DOORPLATE,,clientType.WAIT_SCREEN],
            type: "Allow"
          },
        ]
      );
    },
    // 通知客户端更新议题任务
    notifyClient(_meetingID){
      const clientType = this.$store.state.app.enums.clientType;
      // this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type("onloadInfo", null, 
      //   [
      //     {
      //       rooms: null,
      //       meetings: [_meetingID],
      //       nodes: null,
      //       users: null,
      //       clients: [clientType.ELEVATOR, clientType.PAD, clientType.PAD_BIG_SCREEN, clientType.WAIT_ROOM],
      //       type: "Allow"
      //     },
      //   ]
      // );
    },
    // 获取待审批数量
    getPendingApproval(){
      this.$app
        .post("/workflow/getWorkApprovalList", {
          pageNo: 1,
          pageSize: 1,
          workflowApprovalStatus: 2,
          approvalUser: sessionStorage.getItem("setUserId"),
        })
        .then(res => {
          if (res.data.code == 0) {
            // 总审批数量减去待审批的数量为已审批的数量
            this.alreadyApprovalNum = this.allTotal - res.data.data.total;
          } else{
            this.$Message.warning(res.data.msg);
          }
        });
    },
    dataList(callBack) {
      this.$app
        .post("/workflow/getWorkApprovalList", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          workflowApprovalStatus: this.step.workflowApprovalStatus,
          approvalUser: sessionStorage.getItem("setUserId"),
        })
        .then(res => {
          if (res.data.code == 0) {
            this.endSelectData = [];
            this.dataTotal = res.data.data.total;
            this.tableData1 = res.data.data.records;

            if (callBack) {
              this.allTotal = res.data.data.total;
              callBack();
            }
          } else{
            this.$Message.warning(res.data.msg);
          }
        });
    },
    //翻页
    changePage(page) {
      this.currentPage = page;
      this.dataList();
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.dataList();
      }
    },
  },

  created() {
   
  },
  mounted() {
    this.dataList(this.getPendingApproval);
  }
};
</script>
<style lang="less" scoped>
  /deep/.ivu-card-head{
    margin-bottom: 15px;
    padding: 15px 0;
    padding-top: 0;
  }

  .mainHeaderL{
    height: 32px;

    .approvalNum{
      color: #2d8cf0;
    }

    .approvalText{
      margin-left: 5px;
    }
  }
</style>
