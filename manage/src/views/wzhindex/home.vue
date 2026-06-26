<style lang="less">
#index-main {
  height: 100%;
  width: 100%;
  background: url("../../images/item/index-backgroud.png") no-repeat top center;
  background-size: 100% 100%;

}
#index-main div ul {
  margin: 0px;
  padding: 0px;
  width: 100%;
    text-align: center;
  /* height: 100%;; */
}
#index-main li {
  display: inline-block;
  width: 5%;
  height: 5vw;
  margin: 34.3% 0px 3% 0px;
  background-size: contain !important;
  cursor: pointer;
}
/* #index-main li:nth-child(1) {
  background: url("../../images/item/index_01.png") no-repeat;
}
#index-main li:nth-child(2) {
  background: url("../../images/item/index_02.png") no-repeat;
}
#index-main li:nth-child(3) {
  background: url("../../images/item/index_03.png") no-repeat;
}
#index-main li:nth-child(4) {
  background: url("../../images/item/index_04.png") no-repeat;
}
#index-main li:nth-child(5) {
  background: url("../../images/item/index_05.png") no-repeat;
}
#index-main li:nth-child(6) {
  background: url("../../images/item/index_06.png") no-repeat;
} */
.select{

  -webkit-user-select:none;

  -moz-user-select:none;

  -ms-user-select:none;

  user-select:none;

}
#index-meeting-box>.ivu-card-body{
  height: 100%;

  .ivu-row{
    height: 100%;
  }
}

#modalId {
  .ivu-radio-wrapper{
    margin:6px;
  }
}

.approveBadgeStyle{
  position: absolute !important;
  left: 499px;
  top: 18px;
  transform: scale(0.8);
}

.taskBadgeStyle{
  position: absolute !important;
  left: 395px;
  top: 18px;
  transform: scale(0.8);
}

#tabHead{
  height: 54px;
  margin-bottom: 10px;

  .ivu-tabs-bar{
    border-bottom: none;
  }

  .ivu-tabs-tab{
    height: 43px;
  }
}

#tabContent{
  .ivu-card-body{
    height: 100%;
  }
}

.tenantStyle{
  position: absolute;
  top: 10px;
  right: 10px;
}
</style>

<style lang="less" scoped>
  #tabContent{
    /deep/.ivu-table-body{
      max-height: 515px;
    }
  }
</style>

<template>
  <div style="height: 100%">
    <!-- <meet-select></meet-select> -->
    <Card id="tabHead" :padding="10" :dis-hover="true">
      <div v-if="isShowTab">
        <Badge :count="approveCount" class="approveBadgeStyle"></Badge>
        <Badge :count="taskCount" class="taskBadgeStyle"></Badge>
      </div>
      <Tabs v-model="value" @on-click="changeTabs" style="height: 100%">
        <Tab-pane label="个人信息" name="name1">
        </Tab-pane>
        <template v-if="isShowTab">
          <Tab-pane label="我的会议" name="name2" style="height: 100%">
          </Tab-pane>
          <Tab-pane label="我的批注" name="name3">
          </Tab-pane>
          <Tab-pane label="我的任务" name="name4">
          </Tab-pane>
          <Tab-pane label="我的审批" name="name5">
          </Tab-pane>
        </template>
      </Tabs>
    </Card>

    <userInfo :taskCompleted="taskCompleted" :taskCount="taskCount"  @goInfoPage="goInfoPage" v-if="value == 'name1'"></userInfo>
    <Card id="tabContent" :dis-hover="true" v-else>
      <userMeeting v-if="value == 'name2'"></userMeeting>
      <annotationfile v-if="value == 'name3'"></annotationfile>
      <userMyTask v-if="value == 'name4'"></userMyTask>
      <myApprove @getApproveNum="getApproveNum" v-if="value == 'name5'"></myApprove>
    </Card>
  </div>
</template>

<script>
import MeetSelect from "@/components/meet-modelsel/meetModeSel";
import Calendar from 'vue-calendar-component';
// 审批
import myApprove from "./myApprove.vue";
// 任务
import userMyTask from "./userMyTask.vue";
// 会议
import userMeeting from "./userMeeting.vue";
// 批注
import annotationfile from "./annotationfile.vue";
// 个人信息
import userInfo from "./userInfo.vue"
export default {
  components: {
    MeetSelect,
    Calendar,
    userMeeting,
    myApprove,
    userMyTask,
    annotationfile,
    userInfo,
  },
  data() {
    return {
      pageList: this.list(),
      isShowTitle:true,       // 是否展示快捷入口四字
      meetingData:[],
      calendarDate:"",        // 日历选择的年月日期
      calendarTime:"",        // 日历展示的日期
      meetingDate:"",         // 显示当日会议的时间
      textTop:['日','一', '二', '三', '四', '五', '六'],    // 日历头部的文字
      markDate:[],            // 标记的时间
      monthMeetingList:[],    // 这个月的全部数据
      isIdenticalDate:null,   // 切换月份时选择的日期，用于不重复执行代码
      isIdenticalDay:null,    // 选择了某一天的日期，用于不重复执行代码
      isInit:true,            // 是否初始化
      orChoseCompany:false,
      companyList:[],
      choseValue:'',
      approveCount:0,         // 待审批数量
      taskCount:0,            // 待完成任务数量
      taskCompleted:"",        // 已完成任务数量
      value:"name1",          // tab切换点击标识
    };
  },
  computed:{
    isShowTab(){
      // 三员不显示我的会议相关
      return !(this.$_isXtAdmin() || this.$_isSqAdmin() || this.$_isSjAdmin())
    },

    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  methods: {
    // 点击tab
    changeTabs(){
      if (this.value == "name1") {
        this.getTaskCountNum();
      }
    },
    // 点击详情跳转页面
    goInfoPage(type){
      switch (type) {
        case "task":
          this.value = "name4";
          break;

        case "approve":
          this.value = "name5";
          break;

        case "meeting":
          this.value = "name2";
          break;
      
        default:
          break;
      }
    },
    // 获取待审批数量
    getApproveNum(){
      this.$app
        .post("/workflow/getWorkApprovalList", {
          pageNo: 1,
          pageSize: 1,
          workflowApprovalStatus: 2,
          approvalUser: sessionStorage.getItem("setUserId"),
        })
        .then(res => {
          if (res.data.code == 0) {
            this.approveCount = res.data.data.total;
          } else{
            this.$Message.warning(res.data.msg);
          }
        });
    },
    // 获取待完成任务数量
    getTaskCountNum(){
      let taskParams = {
        initiateUserId: sessionStorage.getItem("setUserId"),            // 发起任务的用户ID
        dutyUserId: sessionStorage.getItem("setUserId"),                // 负责人用户ID
        executeUserId: sessionStorage.getItem("setUserId"),                 // 执行人用户id
        type:1,
        status:1,
        pageNo:1,
        pageSize:1,
      }
      this.$app
        .post("/assignment/getAssignmentList", taskParams)
        .then(res => {
          if (res.data.code == 0) {
            this.taskCount = res.data.data.total;
            
            // 获取已完成任务数量
            this.getTasktaskCompleted();
          } else{
            this.$Message.warning(res.data.msg);
          }
        });
    },
    // 获取已完成任务数量
    getTasktaskCompleted(){
      this.taskCompleted = "";
      let taskParams = {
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
            this.taskCompleted = res.data.data.total + "";
          } else{
            this.$Message.warning(res.data.msg);
          }
        });
    },
    list() {
      let data = [];
      data.push({ item: "meeting-list" });
      data.push({ item: "control-page" });
      data.push({ item: "user-list" });
      data.push({ item: "services-list" });
      data.push({ item: "vote-list" });
      data.push({ item: "notice-list" });
      return data;
    },
    pageFun(e) {
      this.$router.push({
        name: this.pageList[e].item
      });
    },
  },
  created() {
    if (this.$route.query.value) {
      this.value = this.$route.query.value;
    }
    // this.$app.post("/identity");
    // console.log(JSON.stringify(this.$store.state.configNos.systemConfigNos))
    // 获取待审批数量
    this.getApproveNum();
    // 获取未完成任务数量
    this.getTaskCountNum();
  },
  mounted(){
    
  }
};
</script>
