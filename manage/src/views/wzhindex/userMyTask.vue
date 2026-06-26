<template>
  <div class="file-list">
    <Card :padding="0" :shadow="false" :dis-hover="true" :bordered="false">
      <Row slot="title">
        <Col span="12">
          <Row type="flex" justify="start" align="middle" class="mainHeaderL">
            <Icon type="ios-checkmark-outline"></Icon>
            <span class="approvalText">已完成：</span>
            <span class="approvalNum">{{ alreadyTaskNum }}/{{ allTotal }} </span>
          </Row>
        </Col>
        <Col span="12">
          <Row type="flex" justify="end" class="mainFooterR">
            <Select style="width:200px" v-model="taskParams.status" clearable @on-change="changePage(1)" placeholder="请选择任务状态">
              <Option v-for="item in taskTypeList" :value="item.type" :key="item.type">{{ item.lable }}</Option>
            </Select>
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <Table :data="tableData1" :columns="tableColumns1" stripe></Table>
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            
          </Col>
          <Col span="7">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              查看，修改当前自身相关的任务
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
    </Card>
  </div>
</template>
<script>
export default {
  components: {},
  data() {
    return {
      taskTypeList:[
        {
          type: 1,
          lable: "未完成"
        },
        {
          type: 2,
          lable: "已完成"
        },
      ],
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      tableData1: [],
      tableColumns1: [
        {
          title: "任务名称",
          key: "title",
          sortable: false,
        },
        {
          title: "发起人",
          key: "initiateUserName",
          sortable: false,
        },
        // {
        //   title: "负责人",
        //   key: "dutyUserName",
        //   sortable: false,
        // },
        {
          title: "任务状态",
          key: "status",
          sortable: false,
          render: (h, params) => {
            let status = "";
            let color = "";
            switch (params.row.status) {
              case 0:
                status = "待审批";
                color = "#ff9900";
                break;
              case 1:
                status = "未完成";
                color = "#82af6f";
                break;
              case 2:
                status = "已完成";
                color = "#abbac3";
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
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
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
                    const row = params.row;
                    this.getAssignmentNodeList(row);
                  }
                }
              },'详情'),
              // h("Button", {
              //   class: {
              //     addressBox: true
              //   },
              //   props: {
              //     type: "error",
              //     icon: "trash-a",
              //     size: "small",
              //   },
              //   style: {
              //     margin: "0 2px"
              //   },
              //   on: {
              //     click: () => {
              //       const row = params.row;
              //       this.removeTask(row.pkid);
              //     }
              //   }
              // },'删除'),
            ]);
          }
        }
      ],

      taskParams:{
        initiateUserId: sessionStorage.getItem("setUserId"),            // 发起任务的用户ID
        dutyUserId: sessionStorage.getItem("setUserId"),                // 负责人用户ID
        executeUserId: sessionStorage.getItem("setUserId"),                 // 执行人用户id
        type:1,
        status:"",
      },

      // 已完成任务数量
      alreadyTaskNum:0,
      // 任务总数量
      allTotal:0,
    };
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  watch: {
              
  },
  methods: {
    // 删除任务
    removeTask(pkid){
      this.$app
        .post("/assignment/deleteAssignment", { pkid })
        .then(res => {
          if (res.data.code == 0) {
            this.$Message.success("删除成功");
            this.dataList();
          } else{
            this.$Message.warning(res.data.msg);
          }
        });
    },
    // 获取任务节点详情
    getAssignmentNodeList(row){
      this.$router.push({
        name: "userMyTaskInfo",
        query: { assignmentId: row.pkid, title: row.title ,completionRate:row.completionRate, creatorName:row.creatorName , status:row.status ,value:"name4"},
      });
    },
    // 获取已完成任务数量
    getAlreadyTaskNum(){
      var taskParams = {
        initiateUserId: sessionStorage.getItem("setUserId"),            // 发起任务的用户ID
        dutyUserId: sessionStorage.getItem("setUserId"),                // 负责人用户ID
        executeUserId: sessionStorage.getItem("setUserId"),                 // 执行人用户id
        type:1,
        status:2,
        pageNo:1,
        pageSize:1,
      }
      this.$app
        .post("/assignment/getAssignmentList", taskParams)
        .then(res => {
          if (res.data.code == 0) {
            this.alreadyTaskNum = res.data.data.total;
          } else{
            this.$Message.warning(res.data.msg);
          }
        });
    },

    dataList() {
      this.taskParams.pageNo = this.currentPage;
      this.taskParams.pageSize = this.pageSize;
      this.$app
        .post("/assignment/getAssignmentList", this.taskParams)
        .then(res => {
          if (res.data.code == 0) {
            this.dataTotal = res.data.data.total;
            this.tableData1 = res.data.data.records;

            if (!this.taskParams.status) {
              this.allTotal = res.data.data.total;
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
    this.dataList();
    this.getAlreadyTaskNum()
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
