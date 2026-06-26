<style lang="less">
#index-meeting-box>.ivu-card-body{
  height: 100%;

  .ivu-row{
    height: 100%;
  }
}

#index-meeting-box{
  width: 100%;
  height: 100%;

  .indexBox{
    display: flex;
    height: 100%;

    .indexBackImg{
      width: calc(100% - 400px);
      position: absolute;
      bottom: 0;
      left: 400px;

      img{
        width: 100%;
      }
    }

    .ivu-card-head{
      border-bottom: none;
    }

    .indexLeft{
      overflow: auto;
      width: 400px;
      flex-shrink: 0;
      border-right: 1px solid #ededed;
      display: flex;
      flex-direction: column;
      // justify-content: space-between;
      height: 100%;

      // 取消卡表标题的内边距
      .ivu-card-head{
        padding-left: 0;
      }

      .calendarBox{
        margin-right: 16px;
        position: relative;
        height: 580px;

        .calendarHead{
          width: 100%;
          height: 80px;
          .changeMonth{
            width: 100%;
            display: flex;
            justify-content: space-between;
            padding: 0 20px;
            align-items: center;

            .ivu-icon:hover{
              cursor: pointer;
            }
          }

          .todayTime{
            text-align: center;
            font-size: 16px;
            padding-top: 10px;
          }
          // 设置选中年月的样式
          .ivu-date-picker-rel{
            .ivu-icon{
              display: none;
            }
            .ivu-input{
              border: none;
              color: #1090f1;
              font-size: 18px;
              text-align: center;
              padding-right: 0;
            }
            .ivu-input:focus {
              box-shadow: none;
            }
            .ivu-input:hover{
              cursor: pointer;
            }
          }
        }
        // 设置日历的样式
        .wh_container{
          max-width: 300px;

          .wh_content_all{
            background-color: #fff;

            .wh_top_changge:nth-child(1){
              display: none;
            }
            .wh_content:nth-child(2){
              background-color: #f7faff;

              .wh_content_item{
                color: #4cabf5;
                height: 50px;
                display: flex;
                width: 40px;
              }
            }
            .wh_content:nth-child(3){
              .wh_content_item{
                color: #666;
                height: 47px;
                width: 40px;
                display: flex;

                .wh_item_date{
                  height: 35px;
                  width: 35px;
                }

                .wh_item_date:hover{
                  background-color: #fff;
                  // background-color: #000;
                  // opacity: .2;
                  // border-radius: 50%;
                }

                .wh_isMark{
                  background-color: #fff;
                  border-radius: 0;
                }

                .wh_isToday{
                  background-color: #e9f5fe !important;
                  color: #1090f1;
                  border-radius: 50%;
                }

                .wh_chose_day{
                  background: linear-gradient(180deg, #20CEF1 0%, #208CF1 100%) !important;
                  color: #fff;
                  border-radius: 50%;
                }

                .wh_isMark::before{
                  content: '';
                  width: 6px;
                  height: 6px;
                  border-radius: 50%;
                  background-color: #ffc000;
                  position: absolute;
                  bottom: 9px;
                }
              }
            }
          }
        }

        .calendarTips{
          position: absolute;
          width: 100%;
          bottom: 70px;
          text-align: center;
          color: #dddddd;
        }
      }
    }

    .indexRight{
      width: 100%;
      height: 100%;

      .ivu-card{
        height: calc(100% - 50px);
      }
      .meetingScroll{
        padding: 2px;
        height: 100%;
        overflow: auto;

        .ivu-timeline-item-content{
          top: -5px;
        }
      }
      .circular{
        display: inline-block;
        width: 12px;
        height: 12px;
        border-radius: 50%;
        background-color: #2097f3;
        position: relative;


        .circularWhite{
          position: absolute;
          top: 50%;
          left: 50%;
          width: 5px;
          height: 5px;
          border-radius: 50%;
          background-color: #fff;
          transform: translate(-50% , -50%);
        }
      }

      .stateBox{
        font-size: 14px;

        .verticalBar{
          display: inline-block;
          width: 1px;
          height: 10px;
          background-color: #e4e4e4;
          line-height: 14px;
          margin: 0 5px;
        }
        .meetingState{
          color: #1e89e5;
        }
      }

      .meetingList{
        margin-top: 8px;
        padding: 15px;
        background-color: #f7faff;
        border-radius: 4px;
        cursor: pointer;

        .meetingTitle{
          color: #333;
          font-size: 16px;
          margin-bottom: 10px;
        }
      }

      .meetingBelow{
        display: flex;
        align-items: center;

        .belowList{
          margin-right: 60px;

          .belowText{
            margin-left: 3px;
            color: #c3c4c6;
            font-size: 14px;
          }

          .belowTextImg{
            width: 18px;
            vertical-align: sub;
          }
        }
      }


      .ivu-timeline-item-tail{
        border-left: 1px solid #d8e9ff;
      }

    }
  }
}
#modalId {
  .ivu-radio-wrapper{
    margin:6px;
  }
}
</style>

<template>
  <div style="height: 100%" id="index-meeting-box">
    <div class="indexBox">
      <div class="indexLeft">
        <Card :bordered="false" :dis-hover="true">
          <p slot="title">
            <img style="width:30px;margin-right:5px;vertical-align: text-top;" src="/static/homePage/myMeetingImg.png" alt="">
            我的会议
          </p>
          <div class="calendarBox">
            <div class="calendarHead">
              <div class="changeMonth">
                <Icon type="arrow-left-b" size="32" color="#1090f1" @click="preMonth"></Icon>
                  <div>
                    <Date-picker
                      :clearable="false"
                      :editable="false"
                      type="month"
                      @on-change="changeDate"
                      placeholder="选择月"
                      style="width: 200px"
                      format="yyyy年MM月"
                      v-model="calendarDate"
                      ref="detePicker"></Date-picker>
                    <div class="todayTime">{{ calendarTime }}</div>
                  </div>
                <Icon type="arrow-right-b" size="32" color="#1090f1" @click="nextMonth"></Icon>
              </div>
            </div>
            <Calendar ref="Calendar"
              @choseDay="clickDay"
              @changeMonth="changeMonth"
              :sundayStart="true"
              :textTop="textTop"
              :markDate="markDate"></Calendar>

            <div class="calendarTips">选择日期，查看会议安排</div>
          </div>

        </Card>
      </div>
      <div class="indexRight">
        <Card :bordered="false" :dis-hover="true">
          <p slot="title" style="color: #2097f3;font-size: 18px;">
            <!-- <Icon type="ios-film-outline"></Icon> -->
            <img style="width:20px;margin-right:5px;vertical-align:text-bottom;" src="/static/homePage/calendarImg.png" alt="">
            {{ meetingDate }}
          </p>
          <div class="meetingScroll">
            <Timeline>
              <Timeline-item v-for="item,index in meetingData" :key="index">
                <span slot="dot" class="circular">
                  <span class="circularWhite">
                  </span>
                </span>
                <span class="stateBox">
                  <span>{{ item.openTime.slice(11,item.openTime.length) }} - {{ item.closeTime.slice(11,item.closeTime.length) }}</span>
                  <span class="verticalBar"></span>
                  <span :style="{'color':meetingState(item.mStatus,item.auditStatus,item.appointStatus).color}">
                    {{ meetingState(item.mStatus,item.auditStatus,item.appointStatus).text }}
                  </span>
                </span>

                <div class="meetingList" @click="goDetailed(item)">
                  <div class="meetingTitle">
                    {{ item.meetingName }}
                  </div>
                  <div class="meetingBelow">
                    <div class="belowList">
                      <img class="belowTextImg" src="/static/homePage/addressImg.png" alt="">
                      <span class="belowText">{{ item.roomNames.join(",") }}</span>
                    </div>
                    <div class="belowList" style="white-space: nowrap;">
                      <img class="belowTextImg" src="/static/homePage/userNumImg.png" alt="">
                      <span class="belowText">{{ item.meetingNum?item.meetingNum + "人":"暂无人员" }}</span>
                    </div>
                    <div class="belowList" style="white-space: nowrap;">
                      <img class="belowTextImg" src="/static/homePage/userNameImg.png" alt="">
                      <span class="belowText">{{ item.originatorName }}</span>
                    </div>
                    <div class="belowList" style="white-space: nowrap;" v-if="$misc.getSecrecySystem()">
                      <img class="belowTextImg" src="/static/homePage/levelImg.png" alt="">
                      <span class="belowText">{{ setEncryptLevelText(item.encryptLevel) }}</span>
                    </div>
                  </div>
                </div>
              </Timeline-item>
              <Timeline-item> <span slot="dot"></span> </Timeline-item>
            </Timeline>

            <div v-show="meetingData.length == 0" style="text-align:center;margin-top:13%;">
              <img src="../../../images/index/noData.png" alt>
              <p style="color:#bbb9b9;">当日暂无会议</p>
            </div>
          </div>
        </Card>
      </div>
      <div class="indexBackImg">
        <img src="/static/homePage/indexBackImg.png" alt="">
      </div>
    </div>

  </div>
</template>

<script>
import Calendar from 'vue-calendar-component';
export default {
  components: {
    Calendar
  },
  data() {
    return {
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
    };
  },
  computed:{
    setEncryptLevelText(){
      return val =>{

        var encryptLevel = val;
        var encryptLevelName=''
        this.$store.commit("judgeMeetLevel", {vm:this,encryptLevel:encryptLevel,callback:(name)=>{
          encryptLevelName=name
        }} );
        return encryptLevelName;
      }
    },
    // 会议状态文字和颜色
    meetingState(){
      return ((mStatus,auditStatus,appointStatus)=>{
        // case 0: "审批中"  case 1: "已通过"  case 2: "未通过"  case 3: "已取消"  case '': "无审核"   status = "无"; 审核
        // case 1: "审批中"  case 2: "已通过"  case 3: "未通过"  case 4: "已取消"  case '': "无审核"   status = "无"; 预约
        if (auditStatus === 0 || auditStatus === '0' || appointStatus == 1) { //预约和审核有一个是审批中 会议状态为审批
          mStatus = 9
        }
        if (auditStatus == 2 || appointStatus == 3) { //预约和审核有一个是未通过 会议状态已驳回
          mStatus = 10
        }
        if (auditStatus == 3 || appointStatus == 4) { //预约和审核有一个是已取消 会议状态已取消
          mStatus = 3
        }

        let statusObj = { //s为自行添加的字母 后面数字为状态
          s0: { color: "#82af6f", text: "未开始" },
          s1: { color: "#2d8cf0", text: "进行中" },
          s2: { color: "#abbac3", text: "已结束" },
          s3: { color: "#abbac3", text: "已取消" },
          s4: { color: "#abbac3", text: "禁用" },
          s5: { color: "#FFCC00", text: "预开始" },
          s8: { color: "#abbac3", text: "未启用" },
          s9: { color: "#f90", text: "审批中" },
          s: { color: "#ed3f14", text: "审核拒绝" }
        }
        let showobj;//返回的数字对象集合
        if (statusObj['s' + mStatus]) {
          showobj = statusObj['s' + mStatus]
        } else {
          showobj = statusObj['s']
        }
        return showobj
      })
    },

    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  methods: {
    // 跳转详情
    goDetailed(params){
      let closeMeeting = this.determineColumn('closeMeeting', params)
      let resendMeeting = this.determineColumn('resendMeeting', params)
      let appointId = params.appointId
      let meetingTemplateId = params.meetingTemplateId
      let navigationId = params.navigationId
      let rType = this.setRType()
      let value = "name2";
      // 是否可以下载文件
      let downloadFile = true;
      this.$router.push({
        name: "meeting_detail",
        query: { downloadFile:downloadFile, value:value, meetingId: params.pkid, closeMeeting, resendMeeting, appointId, rType, meetingTemplateId, navigationId ,},
      });
    },
    // 取会议室状态函数 rType
    setRType () {
      let rType = ""
      let roomList = this.$store.state.app.meetingRoomList
      let thisRoomNo = this.$store.state.app.meetingRoomNo
      roomList.forEach(item => {
        if (item.roomNo == thisRoomNo) {
          rType = item.rType
        }
      })
      return rType
    },
    determineColumn (key, params) {
      //  0: "未开始（审核通过）1:  "进行中" 2: "已结束" 3: "已取消" 4: "禁用" 5: "预开始" 8: "未启用" 9: "审批中" 10: "已驳回"
      var isSelfT = false //判断审核人或发起人或创建人是否是本人
      let setUserId = sessionStorage.getItem("setUserId");
      let isAdmin = this.$_isAdmin() //是否是超级管理员
      if (params.originator == setUserId || params.creator == setUserId || params.auditUserId == setUserId || isAdmin) {
        isSelfT = true
      }

      // 目前只通过会议状态及是否是审核人判断
      const enumerateColumn = {
        // 取消会议 （审核审批中）只能是创建人或发起人或审核人
        'closeMeeting': params.mStatus == 9 && isSelfT ? false : true,
        // 重新发起 （已取消、拒绝）只能是创建人或发起人或审核人
        'resendMeeting': (params.mStatus == 3 || params.mStatus == 10) && isSelfT ? false : true,
      }
      return enumerateColumn[key]
    },

    // 根据时间获取参会信息
    getUserMonthMeetingList(date){
      this.$app
        .post("/home/getMyMeetingList", {
          "pageNo": 1,
          "pageSize": 999,
          "openTime": date,
          "endTime": date,
          "status": [
            this.$store.state.app.enums.meetingStatus.notStarted,
            this.$store.state.app.enums.meetingStatus.progress,
            this.$store.state.app.enums.meetingStatus.prepare,
            this.$store.state.app.enums.meetingStatus.ended
          ]
        })
        .then((res)=>{
          // this.meetingData = [];
          this.meetingData = [];
          res.data.data.records.map((item)=>{
            item.roomNames = [];
            this.meetingData.push(item);
          })

          this.getMeetingRoom()
          // this.markDate = [];
          // for (let key in res.data.data) {
          //   this.markDate.push(key);
          //   this.markDate = [...new Set(this.markDate)];
          //   if (this.meetingDate == key) {
          //     this.meetingData = res.data.data[key];
          //   }
          // }

          this.isInit = false;
        })
    },
    // 根据会议id获取所属会议室
    getMeetingRoom(){
      let ids = [];
      this.meetingData.map((item)=>{
        ids.push(item.pkid);
      })
      if (ids.length > 0) {
        this.$app
          .post("/meeting/meetingRoomRels", { meetingIds:ids })
          .then((res)=>{
            if (res.data.code == 0) {
              res.data.data.map((item)=>{
                if (ids.indexOf(item.meetingId) != -1) {
                  this.meetingData[ids.indexOf(item.meetingId)].roomNames.push(item.roomName);
                }
              })

            } else{
              this.$Message.error(res.data.msg);
            }
          })
      }
    },
    // 获取当前时间的年月
    getTimeDate(){
      let date = new Date(); // 获取时间
      let year = date.getFullYear(); // 获取年
      let month = date.getMonth() + 1; // 获取月
      let strDate = date.getDate(); // 获取日
      let day = '日一二三四五六'.charAt(new Date().getDay()) // 周一返回的是1，周六是6，但是周日是0
      this.calendarDate = year + '-' + month;
      this.calendarTime = year + '年' + month + '月' + strDate + '日' + ' 星期' + day;
      this.meetingDate = year + '-' + month + '-' + strDate;
      this.$refs.Calendar.ChoseMonth(year + '-' + month + '-' + strDate);
      // this.getUserMonthMeetingList(year + '-' + month + '-' + strDate);
      this.getMonthMeetingMark(new Date(year + '-' + month + '-' + strDate));
    },
    // 切换时间时触发
    changeMonth(val){
      this.calendarDate = val;
      this.$refs.detePicker.focusedDate = new Date(this.calendarDate);
      // 相同日期和初始化时不重复进行请求
      if (this.isIdenticalDate != val && !this.isInit) {
        this.clickDay(val);
        this.isIdenticalDate = val;
        this.changeDate(val);
      }
    },
    // 选择某一天
    clickDay(val){
      if (this.isIdenticalDay != val) {
        this.isIdenticalDay = val
        let day = '日一二三四五六'.charAt(new Date(val).getDay());
        let today = val.split('/');
        today[1] = today[1] < 10? '0' + today[1] : today[1];
        today[2] = today[2] < 10? '0' + today[2] : today[2];
        this.calendarTime = today[0] + '年' + today[1] + '月' + today[2] + '日' + ' 星期' + day;
        this.meetingDate = today[0] + '-' + today[1] + '-' + today[2];

        this.meetingData = [];

        // for (let key in this.monthMeetingList) {
        //   if (this.meetingDate == key) {
        //     this.meetingData = this.monthMeetingList[key];
        //   }
        // }
        this.getUserMonthMeetingList(this.meetingDate);
      }

    },
    // 选择年月
    changeDate(val){
      
      // 调用方法实现转到某个月 第二个参数选中日期
      this.$refs.Calendar.ChoseMonth(val.slice(0,4) + '-' + val.slice(5,7),true);

      let meetingDate = val.split("/");
      // 长度小于2说明是iview组件选择器选中的，不执行方法
      if (meetingDate.length<2) {
        return
      }

      // meetingDate[1] = meetingDate[1]<10? '0' + meetingDate[1]: meetingDate[1];
      // meetingDate[2] = meetingDate[2]<10? '0' + meetingDate[2]: meetingDate[2];
      // meetingDate = meetingDate[0] + '-' + meetingDate[1] + '-' + meetingDate[2];
      this.$misc.firstTrigger((()=>{
        this.getMonthMeetingMark(new Date(val));
      }));
    },
    // 获取每月的会议日期标识
    getMonthMeetingMark(date){ 
      let monthDate = this.getMonthRange(date);
      let userId = sessionStorage.getItem("setUserId");
      this.$app
        .post("/home/meetingStatistics/day", {
          "userId": userId,
          "startDate": monthDate.firstDay,
          "endDate": monthDate.lastDay,
        })
        .then((res)=>{
          if (res.data.code == 0) {
            this.markDate = [];
            res.data.data.map((item)=>{
              this.markDate.push(item.day);
            })
          }
        })
    },
    // 获取指定日期所在月份的第一天和最后一天（YYYY-MM-DD格式）
    getMonthRange(inputDate) {
      const date = new Date(inputDate);
      
      // 当月第一天
      const firstDay = new Date(date.getFullYear(), date.getMonth(), 1);
      
      // 当月最后一天（下个月第0天即当月最后一天）
      const lastDay = new Date(date.getFullYear(), date.getMonth() + 1, 0);
      
      // 格式化为YYYY-MM-DD
      const format = d => [
        d.getFullYear(),
        (d.getMonth() + 1).toString().padStart(2, '0'),
        d.getDate().toString().padStart(2, '0')
      ].join('-');

      return {
        firstDay: format(firstDay),
        lastDay: format(lastDay)
      };
    },
    // 点击上月
    preMonth(){
      let date = new Date(); // 获取时间
      let year = date.getFullYear(); // 获取年
      let month = date.getMonth() + 1; // 获取月
      // 调用方法实现转到上个月 第二个参数不选中日期
      this.$refs.Calendar.PreMonth(year + '-' + month + "-1", false);
    },
    // 点击下月
    nextMonth(){
      let date = new Date(); // 获取时间
      let year = date.getFullYear(); // 获取年
      let month = date.getMonth() + 1; // 获取月
      this.$refs.Calendar.NextMonth(year + '-' + month + "-1", false);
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

  },
  mounted(){
    this.getTimeDate();
  }
};
</script>
