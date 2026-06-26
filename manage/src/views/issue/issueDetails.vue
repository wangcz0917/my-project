<template>
  <div class="detailPage">
    <!--详情内容页  -->
    <div class="detalBox">
      <Menu
        :theme="theme3"
        active-name="1"
        class="detailMenu"
        @on-select="henderSelect"
      >
        <MenuItem name="1">
          <Icon type="document-text"></Icon>
          议题详情
        </MenuItem>
        <MenuItem name="3" v-if="$route.query.isTopics">
          <Icon type="ios-paper"></Icon>
          任务内容
        </MenuItem>
        <!-- <MenuItem name="2" v-if="$route.query.taskTopicId">
          <Icon type="ios-speedometer"></Icon>
          历史会议
        </MenuItem> -->
        <MenuItem name="4" v-if="$route.query.approvalId">
            <Icon type="ios-list-outline"></Icon>
            审核记录
        </MenuItem>
      </Menu>
      <div class="detailCotent">
        <Row
          type="flex"
          justify="center"
          align="middle"
          class="advanced-router"
          :style="
            issueSwitch === 'issue' ? 'display: block;' : 'display: none;'
          "
        >
          <Col span="24">
            <div  class="textBox">
              <!-- <Row slot="title" class="mainHeaderow">
                <Col span="24">
                  <h3>{{ issueDetails.topicName }}</h3>
                </Col>
              </Row> -->
              <div>
                <div class="detailTitle">
                      <span>议题简介</span>
                    </div>
                <dl>
                  <dt>议题名称：</dt><dd>{{issueDetails.topicName}}</dd>
                </dl>
                 <dl v-if="issueDetails.status">
                    <dt>议题状态：</dt><dd>{{issueDetails.status ? issueDetails.status : "--"}}</dd>
                 </dl>
                 <dl>
                    <dt>创建时间：</dt><dd>{{issueDetails.createTime ? issueDetails.createTime : "--"}}</dd>
                 </dl>
                 <dl>
                    <dt>参会人员：</dt><dd>{{issueDetails.seatsuser ? issueDetails.seatsuser : "--"}}</dd>
                 </dl>
                 <dl>
                    <dt>议题内容：</dt><dd>{{issueDetails.content ? issueDetails.content : "--"}}</dd>
                 </dl>
                 <!-- <dl>
                    <dt>审核信息：</dt><dd>{{issueDetails.approvalRemarks ? issueDetails.approvalRemarks : "--"}}</dd>
                 </dl> -->
                 <dl>
                    <dt>文件信息：</dt><dd> <Row type="flex" justify="start" class="mainHeaderR" v-for="(item, index) in issueDetails.taskTopicDatum" :key="index"
                    >{{(index+1) + '、'}}{{ item.fileName ? item.fileName : "无" }}
                  </Row>
                  <Row type="flex" justify="start" class="mainHeaderR" v-if="issueDetails.taskTopicDatum&&issueDetails.taskTopicDatum.length === 0"
                    >无
                  </Row></dd>
                 </dl>
              </div>
            </div>
          </Col>
        </Row>
        <Row
          type="flex"
          justify="center"
          align="middle"
          class="advanced-router"
          :style="
            issueSwitch === 'meeting' ? 'display: block;' : 'display: none;'
          "
        >
            <Card
              shadow=""
              style="box-shadow: none"
              v-for="(item, index) in historicMeeting"
              :key="index"
            >
              <div  class="textBox">
                
              <div class="themeList">
                <dl>
                  <dt>会议名称：</dt><dd>{{item.meetingName}}</dd>
              </dl>
              <dl>
                  <dt>议题名称：</dt><dd>{{item.topicName}}</dd>
              </dl>
              <dl>
                  <dt>参会人员：</dt><dd>{{item.seatUserList ? item.seatUserList : "--"}}</dd>
              </dl>
              <dl>
                  <dt>会议开始时间：</dt><dd>{{item.openTime}}</dd>
              </dl>
              <dl>
                  <dt>会议结束时间：</dt><dd>{{item.closeTime}}</dd>
              </dl>
              <dl>
                  <dt>议题内容：</dt><dd>{{item.content ? item.content : "--" }}</dd>
              </dl>
            </div>
            </div>
            </Card>
        </Row>
        <Col
          span="24"
          :style="issueSwitch === 'task' ? 'display: block;' : 'display: none;'"
        >
          <taskInfo v-if="isRefresh && $route.query.isTopics"></taskInfo>
        </Col>

        <Col
          span="24"
          :style="issueSwitch === 'record' ? 'display: block;' : 'display: none;'"
        >
          <div class="textBox">
            <approvalRecords></approvalRecords>
          </div>
        </Col>
        <div
          v-if="historicMeeting.length === 0 && issueSwitch === 'meeting'"
          style="text-align: center; margin-top: 13%"
        >
          <img src="../../images/index/noData.png" alt />
          <p style="color: #bbb9b9">无数据</p>
        </div>
      </div>
    </div>
    <div class="btnList">
      <Button class="goBack" @click="goBackPage"
        >返回</Button
      >
      <Button type="info" v-show="issueSwitch === 'task' && $route.query.isTopics && !$route.query.value" class="addTask" @click="addTaskFun"
        >添加任务</Button
      >
    </div>
    <!--任务详情提示框-->
    <mytaskDetails
      :approved="approvedMemo"
      :taskDetailsList="taskDetailsList"
      @module-colse="moduleColse"
    ></mytaskDetails>

    <addTaskMode 
      ref="addTaskMode"
      :taskMode="taskMode"
      :isApprovalUsers="isApprovalUsers"
      @closeTaskMode="taskMode = false"
      @taskModalConfirm="taskModalConfirm"
      :relationId="relationId"
      >
    </addTaskMode>
  </div>
</template>

<script>
import mytaskDetails from "../task/components/mytaskDetails";
import addTaskMode from "./component/addTaskMode.vue"
import approvalRecords from "@/components/approval-records/approvalRecords.vue"
import taskInfo from "./component/taskInfo.vue"
export default {
  components: {
    mytaskDetails,
    addTaskMode,
    approvalRecords,
    taskInfo
  },
  data() {
    return {
      isRefresh:true,
      approvedMemo: false, //任务详情弹框控制
      taskDetailsList: {}, //任务详情数据
      theme3: "light", //Menu的主题色
      detailIndex: 2, // 切换索引默认展示这个
      issueSwitch: "issue", //切换会议信息与任务详情
      historicMeeting: [], //历史会议记录
      dataTotal: 0, // 总条数
      currentPage: 1, // 当前页
      pageSize: 12, // 页面显示条数

      //议题详情
      issueDetails: {
        topicName: "", //议题名称
        meetingType: "", //会议类型
        deptName: "", //呈报部门
        originatorUserName: "", //发起人
        creatorUserName: "", //创建人
        reporterName: "", //汇报人
        seatsuser: "", //参会人员
        createTime: "", //创建时间
        status: "", //议题状态
      },

      approvedMemoColumns: [ //任务详情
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
          title: "截至时间",
          key: "taskAbortTime",
          width: 200,
          ellipsis: true,
        },
        {
          title: "状态",
          key: "status",
          width: 100,
          ellipsis: true, // 超出宽度部分省略
          render: (h, params) => {
            const row = params.row;
            let auditStatus = row.status; //完成情况
            let mStatus = "";
            if (auditStatus === 1) {
              mStatus = 1;
            }
            if (auditStatus == 2) {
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
          title: "执行人",
          key: "executorUserName",
          width: 120,
          ellipsis: true,
        },
        {
          title: "操作",
          key: "action",
          width: 150,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "任务内容",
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
                              this.taskDetailsList = res.data.data;
                            }
                          });
                      },
                    },
                  },'内容'),
                ]
              ),
            ]);
          },
        },
      ],
      approvedMemoList: [], //任务详情数据
      relationId:"",        // 议题id
      taskMode:false,
      isApprovalUsers:false,  // 是否可以选择审批人
    };
  },
  methods: {
    // 添加任务
    addTaskFun(){
      if (this.$route.query.taskTopicId) {
        this.taskMode = true;
      }
      // 获取任务是否有审批人
      if (this.$route.query.meetingTopicId) {
        this.$app
          .post("/workflow/getIsApprovalUser", { topicId: this.$route.query.meetingTopicId })
          .then(res => {
            if (res.data.code == 0) {
              this.isApprovalUsers = res.data.data;
              this.taskMode = true;
            } else{
              this.$Message.warning(res.data.msg);
            }
          });
      }
      
    },
    // 保存议题任务
    taskModalConfirm(data,callBack){
      let meetingTopicId = "";
      // 普通议题下relationType类型为2
      if (this.$route.query.meetingTopicId) {
        meetingTopicId = this.$route.query.meetingTopicId;
        data.relationType = 2;
      }
      // 议题任务下relationType类型为6
      if (this.$route.query.taskTopicId) {
        meetingTopicId = this.$route.query.taskTopicId;
        data.relationType = 6;
      }
      data.relationId = meetingTopicId;
      this.isRefresh = false;
      this.$app
        .post("/assignment/addAssignment", data)
        .then(res => {
          if (res.data.code == 0) {
            this.taskMode = false;
            this.$Message.success("新增成功");
            if (callBack) {
              callBack();
            }
          } else{
            this.$Message.warning(res.data.msg);
          }
          this.isRefresh = true;
        });
    },
    //关闭任务详情组件
    moduleColse() {
      this.approvedMemo = false;
    },
    changePage(pageNo) {
      this.currentPage = pageNo; // 更改当前页
      this.tableLoading = true; // 开启加载动画
      this.dataList(); // 重新获取数据
    },
    // 菜单选择事件
    henderSelect(val) {
      this.detailIndex = val;
      if (this.detailIndex == "1") {
        this.issueSwitch = "issue";
      } else if (this.detailIndex == "2") {
        this.issueSwitch = "meeting";
        this.$app
          .post("/taskTopic/getMeetingInfoByTaskTopicId", {
            taskTopicId: this.$route.query.pkid,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.historicMeeting = res.data.data;
              this.historicMeeting.forEach(item=>{
                item.seatUserList = item.seatUserList.split(',').join('，')
              })
            }
          });
      } else if (this.detailIndex == "3") {
        this.issueSwitch = "task";
        // this.dataList(); // 获取数据
      } else if (this.detailIndex == "4") {
        this.issueSwitch = "record";
      }
    },
    //获取页面数据
    getData(){
      this.relationId = this.$route.query.pkid;

      this.$app
      .post("/taskTopic/gettaskTopicByTopicId", {
        taskTopicId: this.$route.query.pkid,
      })
      .then((res) => {
        if (res.data.code == 0) {
          this.issueDetails = res.data.data;
          // this.step.approvalUserIds = res.data.data;

          switch(this.issueDetails.status){
            case 1: this.issueDetails.status = "编辑中"; break;
            case 2: this.issueDetails.status = "审核中"; break;
            case 3: this.issueDetails.status = "已采纳"; break;
            case 4: this.issueDetails.status = "已组会"; break;
            case 5: this.issueDetails.status = "审核拒绝"; break;
            case 6: this.issueDetails.status = "已完成"; break;
          }
        }
      });
    },
    getMeetingTopicData(){
      this.relationId = this.$route.query.meetingTopicId;

      this.$app
        .post("/meetingTopic/getTopic", {
          meetingTopicId: this.$route.query.meetingTopicId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            // this.issueDetails = res.data.data;
            let data = res.data.data;
            
            this.issueDetails = {
              topicName: data.title,
              createTime: data.createTime,
              content: data.content,
            };
            
            // 获取议题资料
            this.getTopicDatumList(data.meetingDatums);
            // 获取议题人员
            this.getMeetingTopicUser(data.topicUsers);

          }
        });
    },
    // 获取资料信息
    getTopicDatumList(data){

      this.issueDetails.taskTopicDatum = [];
      if (data) {
        let fileIds = [];
        data.map((item)=>{
          fileIds.push(item.meetingDatumId);
          this.issueDetails.taskTopicDatum.push({
            fileName: item.datumTitle
          })
        })

        this.$misc.getMeetingDatumLevel(this, fileIds, (res) => {
          res.data.map((list)=>{
            data.map((item,index)=>{
              if (list.id == item.meetingDatumId) {
                this.issueDetails.taskTopicDatum[index].fileName += "(" + list.encryptLevelText + ")";
                this.$forceUpdate();
              }
            })
          })
        });

        this.$forceUpdate();
      }

    },
    // 获取议题参会人员
    async getMeetingTopicUser(data){
      this.issueDetails.seatsuser = "";
      if (data) {
        let seatsuser = [];
        let userIds = [];
        data.map((item)=>{
          userIds.push(item.userId);
          seatsuser.push(item.nickName);
        })

        await new Promise((resolve) => {
          this.$misc.getUserListLevel(this, userIds, (res) => {
            res.data.map((list)=>{
              data.map((item,index)=>{
                if (list.id == item.userId) {
                  seatsuser[index] += "(" + list.encryptLevelText + ")";
                }
              })
            })
            resolve(); // 回调完成时手动触发resolve
          });
        });
        
        this.issueDetails.seatsuser = seatsuser.join(",");
        this.$forceUpdate();
      }

    },
    goBackPage(){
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
  },
  created() {
    //获取页面数据
    if (this.$route.query.meetingTopicId) {
      // 普通议题查看详情
      this.getMeetingTopicData();
    } else{
      // 任务议题详情查看
      this.getData();
    }
  },
};
</script>

<style lang="less" scoped>
.detailPage {
  height: 100%;
  position: relative;
  // padding-bottom: 70px;
  :global(.ivu-select-dropdown) {
    width: 50px;
    margin: auto;
    top: -190px !important;
    .downBtnBox {
      min-width: 50px;
      width: 50px;
      button {
        margin: 2px 0px;
      }
    }
  }

  & > .detail {
    height: 100%;
    overflow: auto;
  }
  & > .btnList {
    position: absolute;
    bottom: 16px;
    right: 18px;
    padding: 0;
    width: 100%;
    text-align: right;
    & > .ivu-dropdown {
      width: 100px;
      text-align: center;
      background-color: #2d8cf0;
      border-color: #2d8cf0;
      padding: 6px 15px;
      font-size: 12px;
      border-radius: 4px;
      border: 1px solid transparent;
      vertical-align: top;
      :global(a) {
        color: #fff !important;
        .ivu-icon {
          margin-right: 5px;
        }
      }
    }
    & > button {
      width: 100px;
    }
    
    .addTask{
      margin-left: 10px;
    }
  }
}
.detalBox {
  box-sizing: border-box;
  border: 1px solid #e5e5e5;
  border-radius: 4px;
  padding: 40px 20px;
  width: 100%;
  height: 100%;
  background: #fff;
  overflow: hidden;
  vertical-align: top;
  position: relative;
  // padding-left: 240px;
  display: flex;
  .detailMenu {
    // position: absolute;
    flex-grow: 0;
    vertical-align: top;
    height: 100%;
    color: #999999;
    // display: inline-block;
    :global(.ivu-icon) {
      width: 15px;
    }
    :global(.ivu-menu-item) {
      font-size: 16px;
    }
  }
  .ivu-menu-light.ivu-menu-vertical
    .ivu-menu-item-active:not(.ivu-menu-submenu) {
    border-right: 2px solid #2097f3;
  }
  .ivu-menu-light.ivu-menu-vertical
    .ivu-menu-item-active:not(.ivu-menu-submenu) {
    color: #2d8cf0;
  }
  .detailCotent {
    flex-grow: 1;
    height: calc(100% - 10px);
    width: 100%;
    padding-left: 40px;
    overflow: auto;
    .contenTitle {
      :global(.ivu-icon) {
        font-size: 20px;
        margin-right: 4px;
      }
      font-size: 18px;
      color: #2097f3;
      padding-bottom: 14px;
    }
    .textBox {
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
    &>div,.themeList{
        & > dl {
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
            & > .fileList {
              padding: 5px 0;
            }
          }
        }
      }
    }
    .textBox {
      & > div {
        width: 100%;
        & > .wizardMainBoxVote {
          line-height: 2rem;
          color: #666;
          font-size: 1rem;
          padding: 0px 5px;
          border-bottom: 1px dashed #eee;
          & > .voteTitle {
            font-size: 14px;
            font-weight: 600;
            color: #333;
          }
          & > .voteContent {
            font-size: 14px;
            font-weight: 600;
            color: #999;
          }
        }
        .themeList {
          & > .h7 {
            font-weight: 600;
            font-size: 15px;
            padding-bottom: 15px;
          }
          & > dl {
            padding: 10px 0;
            &:last-child{
                          padding-bottom: 16px;
                        }
          }
        }
      }
    }
  }
}
.mainHeaderT {
  color: #999;
  margin-right: 10px;
}
.mainHeaderR,
.mainHeaderow {
  color: #666;
  line-height: 36px;
  width: 100%;
}
/deep/ .ivu-table-cell-ellipsis {
  white-space: pre-line;
  word-break: break-all;
}
/deep/ .ivu-card-head {
  border: none;
  padding: 0;
}
/deep/ .vertical-center-modal .ivu-card-head {
  border: none;
}
.mainFooterR {
  margin-top: 14px;
}
.titleColWidth {
  min-width: 105px;
}

.approveUserBox{
  /deep/.ivu-checkbox-group{
    line-height: 2;
  }
}
</style>
