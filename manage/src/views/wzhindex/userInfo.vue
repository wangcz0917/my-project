<template>
  <div class="infoBox">
      <div class="infoTop">
        <Card class="userinfoCard" :padding="16" :dis-hover="true">
          <div class="userinfo">
            <div class="userinfoLeft">
              <div class="userPhoto">
                <img :src="avatorPath" alt="">
              </div>
              <div class="userName">{{ userInfo.nickname + setUserLevelText }}</div>
              <div class="welcome">欢迎使用{{ systemName }}</div>
            </div>
            <div class="userinfoRight">
              <div class="userCompanyBox">
                <div class="companyText">{{ userInfo.company?userInfo.company:"暂无公司" }}</div>
                <div class="departmentBox">
                  <span class="departmentText">{{ userInfo.deptNames?userInfo.deptNames:"暂无部门" }}</span>
                  <span class="dutiesText">{{ userInfo.userRank?userInfo.userRank:"暂无职务"  }}</span>
                </div>
              </div>
              <div class="statisticsNumBox">
                <div class="statisticsList">
                  <div class="statisticsListNum">{{ allMeetingCount.attendMeetingCount? allMeetingCount.attendMeetingCount: 0 }}</div>
                  <div class="statisticsListBrief">累计参加会议数（场）</div>
                </div>
                <div class="statisticsList">
                  <div class="statisticsListNum">{{ allMeetingCount.attendAssignmentCount? allMeetingCount.attendAssignmentCount: 0 }}</div>
                  <div class="statisticsListBrief">累计任务（件）</div>
                </div>
                <div class="statisticsList">
                  <div class="statisticsListNum">{{ allMeetingCount.attendApprovalCount? allMeetingCount.attendApprovalCount: 0 }}</div>
                  <div class="statisticsListBrief">累计审批（条）</div>
                </div>
                <div class="statisticsList">
                  <div class="statisticsListNum">{{ allMeetingCount.commentFileCount? allMeetingCount.commentFileCount: 0 }}</div>
                  <div class="statisticsListBrief">累计批注文件（个）</div>
                </div>
              </div>
            </div>
          </div>
        </Card>
        <Card class="quickEntranceCard" v-show="isShowQuickEntrance" :padding="16" :dis-hover="true">
          <div class="quickEntrance">
            <div class="topTitle">
              <span class="leftIcon"></span>
              <span class="title">快捷入口</span>
            </div>
            <div class="fastEntry">
              <template v-for="item,index in entranceData">
                <div class="entryList" v-if="item.isShow" :key="index" @click="goModular(item.title)">
                  <img :src="item.img" alt="">
                  <span class="entryListText">{{ item.title }}</span>
                  <Badge :count="item.newNum"></Badge>
                </div>
              </template>
            </div>
          </div>
        </Card>
      </div>
      <div class="infoMiddle">
        <Card class="taskSituationCard" :padding="16" :dis-hover="true">
          <div class="taskSituation">
            <div class="topTitle">
              <span class="leftIcon"></span>
              <span class="title">任务情况</span>
              <span v-if="isShowInfo" class="infoText" @click="goInfoPage('task')">
                任务详情&nbsp;
                <Icon type="ios-arrow-right"></Icon>
              </span>
            </div>
            <div ref="taskChart" class="taskChart"></div>
          </div>
        </Card>
        <Card class="approveSituationCard" :padding="16" :dis-hover="true">
          <div class="approveSituation">
            <div class="topTitle">
              <span class="leftIcon"></span>
              <span class="title">审批情况</span>
              <span v-if="isShowInfo" class="infoText" @click="goInfoPage('approve')">
                审批详情&nbsp;
                <Icon type="ios-arrow-right"></Icon>
              </span>
            </div>
            <div ref="approveChart" class="approveChart"></div>

            <div class="approveNumberBox">
              <div class="approveNumber">{{ approvalCount.allNum }}</div>
              <div class="approveNumberText">审批条数</div>
            </div>

            <div class="stripBox">
              <div class="stripTitle">任务</div>
              <Progress :percent="approvalCount.approvalAssignmentCount? (approvalCount.approvalAssignmentCount / approvalCount.allNum) * 100: 0">
                <span>{{ approvalCount.approvalAssignmentCount }}条</span>
              </Progress>
              <div class="stripTitle">会议</div>
              <Progress :percent="approvalCount.approvalMeetingCount? (approvalCount.approvalMeetingCount / approvalCount.allNum) * 100: 0" class="meetingStrip">
                <span>{{ approvalCount.approvalMeetingCount }}条</span>
              </Progress>
              <div class="stripTitle">议题</div>
              <Progress :percent="approvalCount.approvalTopicCount? (approvalCount.approvalTopicCount / approvalCount.allNum) * 100: 0" class="topicsStrip">
                <span>{{ approvalCount.approvalTopicCount }}条</span>
              </Progress>
            </div>
          </div>
        </Card>
        <Card class="meetingSituationCard" :padding="0" :dis-hover="true">
          <div class="meetingSituation">
            <div class="topTitle">
              <span class="leftIcon"></span>
              <span class="title">今日会议</span>
              <span v-if="isShowInfo" class="infoText" @click="goInfoPage('meeting')">
                会议详情&nbsp;
                <Icon type="ios-arrow-right"></Icon>
              </span>
            </div>
            <div class="meetingContent">
              <div class="meetingList" v-for="item,index in todayMeetingList" :key="index">
                <div class="meetingListTop">
                  <Icon type="android-time" color="#2198f2"></Icon>
                  <span class="meetingTime">{{ item.openTime.split(" ")[1] }} - {{ item.closeTime.split(" ")[1] }}</span>
                  <span :class="'meetingStatus' + (' meetingStatus'+item.mStatus)">{{setMeetingStateStr(item.mStatus)}}</span>
                </div>
                <div class="meetingName">{{ item.meetingName }}</div>
              </div>
              <div v-show="todayMeetingList.length == 0" style="text-align:center;margin-top:2%;">
                <img src="../../images/index/noData.png" alt>
                <p style="color:#bbb9b9;">今日暂无会议</p>
              </div>
            </div>
          </div>
        </Card>
      </div>
      <div class="infoBottom">
        <Card class="annualCard" :padding="16" :dis-hover="true">
          <div class="annual">
            <div class="topTitle">
              <span class="leftIcon"></span>
              <span class="title">年度参会情况</span>
              <Date-picker @on-change="changeYear" :clearable="false" v-model="participationYear" type="year" placement="top-end" placeholder="选择年" style="width: 100px"></Date-picker>
            </div>
            <div ref="annualChart" class="annualChart"></div>
          </div>
        </Card>
      </div>
  </div>
</template>

<script>
import echarts from 'echarts';

export default {
  
  data() {
    return {
      // 个人信息各个数量条数
      allMeetingCount:{},
      // 申请情况相关数据
      approvalCount:{},
      // 人员信息
      userInfo: {
        nickname: ""
      },
      // 今日会议
      todayMeetingList:[],
      // 是否展示快捷入口
      isShowQuickEntrance: true,
      // 年度参会 年时间
      participationYear: new Date(),
      // 任务数据
      taskchartData: {
        xAxisData: ['已完成', '未完成'],
        data: [0, 0]
      },
      // 年度参会数据
      annualchartData: {
        xAxisData: ["1月","2月","3月","4月","5月","6月","7月","8月","9月","10月","11月","12月"],
        data: [0,0,0,0,0,0,0,0,0,0,0,0]
      },
      entranceData:[          // 快捷入口
        {
          img:"/static/homePage/makeImg.png",
          title:"预约会议",
          newNum:"",
          isShow:false,
        },
        {
          img:"/static/homePage/meetingListImg.png",
          title:"会议列表",
          newNum:"",
          isShow:false,
        },
        {
          img:"/static/homePage/resourcesImg.png",
          title:"会议中控",
          newNum:"",
          isShow:false,
        },
        {
          img:"/static/homePage/approvalImg.png",
          title:"会议统计",
          newNum:"",
          isShow:false,
        },
      ],
      systemName:"无纸化后台管理系统"
    };
  },

  props:{
    taskCompleted: {
      type: String,
      default: ""
    },
    taskCount: {
      type: Number,
      default: 0
    },
  },

  watch: {
    taskCompleted:{
      handler(val) {
        console.log("执行；");
        this.setTaskChart();
      },
    },
  },

  computed: {
    isShowInfo(){
      // 三员不显示我的会议相关
      return !(this.$_isXtAdmin() || this.$_isSqAdmin() || this.$_isSjAdmin())
    },
    avatorPath() {
      return localStorage.avatorImgPath;
    },
    setMeetingStateStr(){
      return (state)=>{
        switch (state) {
          case 0:
              return "未开始"
            break;

          case 1:
              return "进行中"
            break;

          case 2:
              return "已结束"
            break;
        
          default:
            break;
        }
      }
    },
    setUserLevelText(){
      var encryptLevel = sessionStorage.getItem("userEncryptLevel");
      var encryptLevelName=''
      this.$store.commit("judgeMeetLevelUser", {vm:this,encryptLevel:encryptLevel,callback:(name)=>{
        encryptLevelName=name
      }} );
      return encryptLevelName? " (" + encryptLevelName + ")" : "";
    },
  },

  mounted() {
    // 个人信息
    this.getuserInfo();
    // 审批
    this.setApproveChart();
    // 年度参会
    this.setAnnualChart();
    // 快捷入口
    this.setEntrance();
    // 获取今日会议
    this.getTodayMeeting();
    // 获取系统配置
    this.getSystemConfig();
  },

  methods: {
    // 获取系统配置
    getSystemConfig() {
      var param={}
      param.systemConfigList=[
        this.$store.state.configNos.systemConfigNos.system_name,
      ]
      this.$app
        .post("/config ", param).then(res => {
          if (res.data.code == 0 && res.data.data) {
            var systemConfigList=res.data.data.systemConfigList;
            systemConfigList.map(item=>{
              switch (item.configNo) {
                  // 系统名称
                  case this.$store.state.configNos.systemConfigNos.system_name:
                    this.systemName = item.configValue;
                  break;

                default:
                  break;
              }
            }) 
          }
        });
    },
    getTodayMeeting(){
      let date = new Date();
      let openTime = date.getFullYear() + "-" + ((date.getMonth()+1)<10? "0" + (date.getMonth()+1) :date.getMonth()+1) + "-" + date.getDate();
      this.$app
        .post("/home/getMyMeetingList", {
          "pageNo": 1,
          "pageSize": 3,
          "openTime": openTime,
          "endTime": openTime,
          "status": [
            this.$store.state.app.enums.meetingStatus.notStarted,
            this.$store.state.app.enums.meetingStatus.progress,
            this.$store.state.app.enums.meetingStatus.prepare,
            this.$store.state.app.enums.meetingStatus.ended
          ]
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.todayMeetingList = res.data.data.records;
          }
        });
    },

    // 跳转详情页
    goInfoPage(type){
      this.$emit("goInfoPage",type);
    },
    // 请求个人信息
    getuserInfo(){
      // this.$app.post('/permissionInfo', {})
      //   .then((response)=>{
      //     if (response.data.code == 0) {
      //       this.userInfo = response.data.data.user;
      //     }
      //   })

      let userId = sessionStorage.getItem("setUserId");
      this.$app.post('/home/accumulative/statistics',{})
        .then((res)=>{
          if (res.data.code == 0) {
            this.allMeetingCount = res.data.data;
          }
        })
    },
    // 设置是否有快捷入口的权限
    setEntrance(){
      let userType = sessionStorage.getItem("userType");
      // 枚举对象
      let emums = JSON.parse(sessionStorage.getItem('emums'));
      // 判断是否是超级管理员
      if (userType == emums.userType.superManager) {
        this.entranceData.map((item)=>{
          item.isShow = true
        })
        this.isShowQuickEntrance = true;
        // return
      }
      this.$app
        .post("/permissionInfo")
        .then((res)=>{

          if (res.data.code == 0) {

            this.userInfo = res.data.data.user;
    
            if (!res.data.data.menus) {
              return
            }

            // for (let i = 0; i < res.data.data.menus.length; i++) {
              res.data.data.permissions
              .forEach((item)=>{
                this.showPageCon(item)
                // if(item.children){
                //   item.children.forEach((items)=>{
                //     this.showPageCon(items)
                //   })
                // }
                
              })
            // }
            
            this.isShowQuickEntrance = this.entranceData.every((item)=>{
              return item.isShow == true
            })
          }

        })
    },
    showPageCon(item){
      switch (item) {
        case "meeting:appointment:list":
          this.entranceData[0].isShow = true;
          break;

        case "meeting:list:list":
          this.entranceData[1].isShow = true;
          break;

        case "meeting:control:list":
          this.entranceData[2].isShow = true;
          break;

        case "meeting:meeting_statistics:list":
          this.entranceData[3].isShow = true;
          break;

        default:
          break;
      }
    },
    // 点击跳转具体的页面
    goModular(val){
      switch (val) {
        case "预约会议":
          this.$router.push({
            name: "wizard-index",
          });
          break;

        case "会议列表":
          this.$router.push({
            name: "meeting-list",
          });
          break;

        case "会议中控":
          this.$router.push({
            name: "control-page",
          });
          break;

        case "会议统计":
          this.$router.push({
            name: "statist-meet",
          });
          break;

        default:
          break;
      }
    },
    // 选择年度参会年份
    changeYear(){
      this.setAnnualChart();
    },
    // 任务柱状图
    setTaskChart() {
      this.taskchartData = {
        xAxisData: ['已完成', '未完成'],
        data: [this.taskCompleted, this.taskCount]
      };

      let chart = echarts.init(this.$refs.taskChart);
      let option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'line'
          },
          formatter: function(params) {
            return params[0].value + "条";
          }
        },
        grid: {
          left: '10%',
          right: '10%',
          top: '15%',
          bottom: '15%'
        },
        xAxis: {
          data: this.taskchartData.xAxisData
        },
        yAxis: {},
        series: [{
          type: 'bar',
          barWidth: 20,
          itemStyle: {
            color: '#2097f3' // 设置柱状图的背景色
          },
          data: this.taskchartData.data
        }]
      };
      chart.setOption(option);
    },
    // 审批环形图
    setApproveChart() {
      this.$app.post('/home/approval/statistics', { })
        .then((res)=>{
          if (res.data.code == 0) {
            this.approvalCount = res.data.data;
            this.approvalCount.allNum = 0;
            for (const key in this.approvalCount) {
              if (key != "allNum") {
                this.approvalCount.allNum += this.approvalCount[key]
              }
            }
            
            let chart = echarts.init(this.$refs.approveChart);
            let option = {
              tooltip: {
                trigger: 'item',
                formatter: function(params) {
                  return params.data.value + "条";
                }
              },
              series: [
                {
                  type: 'pie',
                  radius: ['50%', '70%'],
                  center:['20%','50%'],
                  avoidLabelOverlap: false,
                  label: {
                    show: false
                  },
                  labelLine: {
                    show: false
                  },
                  data: [
                    { value: this.approvalCount.approvalAssignmentCount, name: '任务', itemStyle: { color: '#2db7f5' }},
                    { value: this.approvalCount.approvalMeetingCount, name: '会议', itemStyle: { color: '#00e3bd' }},
                    { value: this.approvalCount.approvalTopicCount, name: '议题', itemStyle: { color: '#a34ef7' }},
                  ],
                }
              ]
            };
            chart.setOption(option);
          }
        })

    },
    // 年度参会折线图
    setAnnualChart() {
      let userId = sessionStorage.getItem("setUserId");
      let year = new Date(this.participationYear).getFullYear();
      this.$app.post('/home/meetingStatistics/month', { userId:userId, year: year })
        .then((res)=>{
          if (res.data.code == 0) {
            res.data.data.map((item)=>{
              this.annualchartData.data[item.month-1] = item.count;
            })
            if (res.data.data.length == 0) {
              this.annualchartData.data = [0,0,0,0,0,0,0,0,0,0,0,0];
            }

            let chart = echarts.init(this.$refs.annualChart);
      
            let option = {
              tooltip: {
                formatter: function(params) {
                  return params.value + "场";
                }
              },
              grid: {
                left: '2%',
                right: '2%',
                top: '15%',
                bottom: '15%',
                containLabel: true
              },
              xAxis: {
                type: 'category',
                data: this.annualchartData.xAxisData,
                axisLine: { show: false }, // 不显示x轴轴线
                axisTick: { show: false }, // 不显示刻度
                splitLine: {
                  show: true,
                  lineStyle: {
                    type: 'dashed', // 设置为虚线
                    color: "#e0e0e0",
                  }
                }
              },
              yAxis: {
                type: 'value',
                axisLine: { show: false }, // 不显示y轴轴线
                axisTick: { show: false }, // 不显示刻度
                splitLine: {
                  show: true,
                  lineStyle: {
                    type: 'dashed', // 设置为虚线
                    color: "#e0e0e0",
                  }
                }
              },
              series: [{
                data: this.annualchartData.data,
                type: 'line',
                symbolSize: 8, // 设置拐点的大小为8
                lineStyle: {
                  color: "#a5d5fa"
                },
                itemStyle: {
                  color: '#36a1f4' // 设置拐点的颜色
                },
                areaStyle: {
                  color: {
                      type: 'linear',
                      x: 0,
                      y: 0,
                      x2: 0,
                      y2: 1,
                      colorStops: [{
                        offset: 0, color: '#d4ebfd' // 渐变起始颜色
                      }, {
                        offset: 1, color: '#f6fbff' // 渐变结束颜色
                      }]
                  }
                },
              }]
            };
      
            chart.setOption(option);
          }
        })

    }
  },
};
</script>

<style lang="less" scoped>
  .infoBox{
    height: 91%;
    min-height: 600px;

    &>div{
      height: calc( (100% - 20px)  / 3 );
      margin-bottom: 10px;
      display: flex;

      &:nth-child(3){
        margin-bottom: 0;
      }
    }

    .userinfoCard{
      flex: 1;
      height: 100%;
      margin-right: 10px;

      /deep/.ivu-card-body{
        height: 100%;

        &>div{
          height: 100%;
        }
      }

      .userinfo{
        display: flex;
        align-items: center;
        justify-content: center;

        .userinfoLeft{
          display: flex;
          flex-direction: column;
          align-items: center;
          width: 25%;
          text-align: center;

          .userPhoto{
            width: 80px;
            height: 80px;
            margin-bottom: 16px;

            img{
              border-radius: 50%;
              width: 100%;
              height: 100%;
            }
          }

          .userName{
            font-size: 18px;
            font-weight: bold;
            margin-bottom: 8px;
          }

          .welcome{
            color: #b9b9b9;
          }
        }

        .userinfoRight{
          flex: 1;

          .userCompanyBox{
            margin-bottom: 20px;
          }

          .userCompanyBox{
            .companyText{
              font-size: 18px;
              font-weight: bold;
              margin-bottom: 8px;
            }
          }

          .departmentBox{
            color: #818181;
            
            .dutiesText{
              font-size: 14px;
            }
            .departmentText{
              font-size: 14px;

              &::after{
                content: "";
                display: inline-block;
                width: 1px;
                height: 12px;
                margin: 0 7px;
                background-color: #f3f3f3;
              }
            }
          }

          .statisticsNumBox{
            display: flex;
            
            .statisticsList{
              background-color: #f8f9fb;
              width: calc( (100% - 60px) / 4 );
              margin-right: 20px;
              height: 95px;
              display: flex;
              flex-direction: column;
              justify-content: center;
              border-radius: 5px;
              padding-left: 30px;

              &:nth-child(4){
                margin-right: 0;
              }

              .statisticsListNum{
                color: #2399f3;
                font-size: 20px;
                font-weight: bold;
              }

              .statisticsListBrief{
                padding-right: 10px;
                color: #b9b9b9;
              }
            }
            
          }
        }
      }
    }

    .quickEntranceCard{
      width: 25%;
      overflow: hidden;

      /deep/.ivu-card-body{
        height: 100%;

        &>div{
          height: 100%;
          display: flex;
          flex-direction: column;
        }
      }

      .fastEntry{
        display: flex;
        flex-wrap: wrap;
        flex: 1;
        overflow: auto;
        align-items: center;
        justify-content: center;
        padding-top: 10px;

        .entryList{
          position: relative;
          width: calc(100% / 2 - 10px);
          background-color: #f7faff;
          margin-right: 12px;
          margin-bottom: 10px;
          padding: 0 20px;
          display: flex;
          align-items: center;
          height: calc(100% / 2 - 10px);
          cursor: pointer;

          img{
            width: 35px;
            height: 35px;
          }

          &:nth-child(2n){
            margin-right: 0;
          }

          &:nth-last-of-type(-n+2){
            margin-bottom: 0;
          }

          .ivu-badge{
            position: absolute;
            right: 5px;
            top: 5px;
          }

          .entryListText{
            margin-left: 10px;
          }
        }
      }
    }

    .infoMiddle{
      .taskSituationCard,.approveSituationCard{
        margin-right: 10px;
      }
      .taskSituationCard,.approveSituationCard,.meetingSituationCard{
        overflow: hidden;
        width: calc( (100% - 20px) / 3 );
        
        /deep/.ivu-card-body{
          height: 100%;

          &>div{
            height: 100%;
            display: flex;
            flex-direction: column;
          }

          .taskChart,.approveChart{
            flex: 1;
          }
        }
      }

      .meetingSituation{
        .topTitle{
          padding: 16px 16px 0 16px;
        }

        .meetingContent{
          flex: 1;
          padding-bottom: 10px;

          .meetingList{
            height: calc( 100% / 3 );
            display: flex;
            flex-direction: column;
            justify-content: center;
            border-bottom: 1px solid #f4f4f4;

            .meetingListTop{
              display: flex;
              align-items: center;
              padding-left: 14px;
              margin-bottom: 4px;

              .meetingTime{
                color: #333333;
                font-size: 12px;
                margin-left: 5px;

                &::after{
                  content: "";
                  width: 1px;
                  height: 13px;
                  display: inline-block;
                  background-color: #d4d4d4;
                  margin: 0 9px;
                }
              }

              .meetingStatus{
                font-size: 12px;
                padding: 0;
              }

              .meetingStatus0{
                color: #2DD857;
              }
              .meetingStatus1{
                color: #2097F2;
              }
              .meetingStatus2{
                color: #abbac3;
              }
            }

            .meetingName{
              color: #333;
              font-size: 14px;
              padding-left: 33px;
              padding-right: 10px;
              overflow: hidden;
              text-overflow:ellipsis;
              white-space: nowrap;
            }
            
          }
        }
      }

      .stripBox{
        position: absolute;
        width: 40%;
        right: 8%;
        top: 60px;
        color: #999;

        .stripTitle{
          color: #ccc;
        }

        /deep/.ivu-progress-bg{
          max-width: 100%;
        }

        .meetingStrip{
          /deep/.ivu-progress-bg{
            background-color: #00e3bd;
          }
        }

        .topicsStrip{
          /deep/.ivu-progress-bg{
            background-color: #a34ef7;
          }
        }
      }

      .approveNumberBox{
        position: absolute;
        left: 16.5%;
        top: 45%;

        .approveNumber{
          text-align: center;
          color: #2097f3;
          font-size: 16px;
        }

        .approveNumberText{
          color: #ccc;
          font-size: 14px;
        }
      }
    }

    .infoBottom{
      .annualCard{
        width: 100%;

        /deep/.ivu-card-body{
          height: 100%;

          &>div{
            height: 100%;
            display: flex;
            flex-direction: column;
          }

          .annualChart{
            flex: 1;
          }
        }
      }
    }

    .topTitle{
      display: flex;
      justify-content: space-between;

      .title{
        font-weight: 700;
      }

      .infoText{
        color: #bdbdbd;
        cursor: pointer;
      }

    }

    .leftIcon{
      display: inline-block;
      width: 14px;
      height: 15px;
      background-color: #2198f2;
      border-top-right-radius: 30%;
      border-bottom-right-radius: 30%;
      position: absolute;
      left: -11px;
      top: 19px;
    }

  }
</style>