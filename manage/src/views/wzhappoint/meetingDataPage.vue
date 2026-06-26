<template>
  <div>
    <div class="screenBox">
      <Button type="primary" icon="plus" @click="goMeeting">快速预订</Button>
      <div class="timeBox">
        <!-- 上一周 -->
        <Button
          size="small"
          type="ghost"
          @click="lastWeek"
          class="fc-button leftBtn"
        >
          <span class="fc-icon fc-icon-chevron-left"></span>
        </Button>
        <div class="pickerTime">{{timeShow}}</div>
        <Button
          size="small"
          @click="nextWeek"
          class="fc-button rightBtn"
        >
          <span class="fc-icon fc-icon-chevron-right"></span>
          <!-- 下一周 -->
        </Button>
      </div>
      <Button
        @click="setThisWeekFun"
        :class="'rightBtn' + (isToday?' disabledBtn':'')"
        :disabled="isToday"
      >
        <div class="today">本周</div>
      </Button>
    </div>
    <Card shadow="">
      <div class="contentBox">
        <div class="titleBox" v-for="list,index in meetingData" :key="index">
            <div
              v-for="item,i in timeArr" 
              :key="item.time"
              :class="'timeTitle' + (item.time == '操作'? ' titleWidth' :'') + (index != 0? (list.roomData.data == item.data || item.time == '操作'? ' titleCenter' :'') + ' notTopBorder': '')" >
              <div class="title" v-if="index == 0">{{item.time}}&nbsp;{{item.weekTime}}</div>
              <div v-else :class="'contentList' + (index != 0? ' notTopBorder': '')">
                <div class="roomName" v-if="list.roomData.data == item.data">
                  <div class="roomNameTooltip">
                    <div class="roomNameTitle" @click="getResources(list)">{{list.roomData.roomName}}</div>
                    <!-- <Tooltip :content="list.roomData.roomName">  
                    </Tooltip> -->
                  </div>
                </div>
                <div class="meetingName" v-if="Object.keys(list)[i] == item.data">
                  <div :class="('contentItem' + j.status)" v-for="j,k in list[item.data]" :key="k">
                    <div class="meetingNameList" v-if="j">
                      <div :class="('contentTime' + j.status)">
                        <div class="meetingTitle">
                          <span class="meetingTime">
                            <Icon type="android-time"></Icon>
                            {{j.openTime.slice(11,16)}} - {{j.closeTime.slice(11,16)}}
                          </span>
                          
                          <!-- <Tooltip :content="j.meetingName" placement="top">
                            <span class="userName">
                                {{ j.meetingName }}
                            </span>
                          </Tooltip> -->
                        </div>
                      </div>
                      <Tooltip :content="j.meetingName" placement="top">
                        <div class="contentMeeting">
                          {{j.meetingName}} 
                        </div>
                      </Tooltip>
                    </div>
                  </div>
                </div>
                <div v-if="item.time == '操作'">
                  <div>
                    <div class="operationBtn">
                      <!-- <Tooltip content="预约会议" placement="top"> -->
                          <Button 
                            type= "info" 
                            icon= "flag" 
                            @click="goMeetingBtn(list)">预约
                          </Button>
                      <!-- </Tooltip> -->
                    </div>
                    <div class="operationBtn">
                      <!-- <Tooltip content="会场资源" placement="top"> -->
                          <!-- <Button 
                            type= "warning" 
                            icon= "ios-briefcase"
                            @click="getResources(list)">资源
                          </Button> -->
                      <!-- </Tooltip> -->
                    </div>
                  </div>
                </div>
              </div>
            </div>
        </div>
        <div class="noData" v-if="meetingData.length == 1">暂无数据</div>
      </div>
      <Row>
        <Col span="12">&nbsp;
          <Row type="flex" align="middle" class="mainFlexL">
            <div>
              <span class="approval"></span>
              待审批
            </div>
            <div>
              <span class="start"></span>
              未开始
            </div>
            <div>
              <span class="conduct"></span>
              进行中
            </div>
            <div>
              <span class="end"></span>
              已结束
            </div>
          </Row>
        </Col>
        <Col span="12">&nbsp;
          <Row type="flex" justify="end" class="mainFooterR" style="margin-left: 15px;">
            <Page
              :total="dataTotal"
              :page-size="pageSize"
              :current="currentPage"
              @on-change="changePage"
            ></Page>
          </Row>
        </Col>
    </Row>
    </Card>

    <Modal
      width="35%"
      v-model="remarkBol"
      title="会场资源列表"
      @on-ok="remarkBol = false"
      @on-cancel="remarkBol = false"
      footer-hide
    >
      <Form class="step-form"
            ref="step"
            :label-width="120">
          <FormItem label="会议室名称：">
            <div class="contentText">{{step.roomName}}</div>
          </FormItem>
          <FormItem label="建议人数：">
            <div class="contentText">{{step.maxUserNum}}</div>
          </FormItem>
          <!-- <FormItem label="会议室类型："> -->
            <!-- <div class="contentText">{{step.rType == 1? "普通会议室" : "智能会议室"}}</div> -->
          <!-- </FormItem> -->
          <!-- <FormItem label="楼层：">
            <div class="contentText">{{step.address}}</div>
          </FormItem> -->
          <FormItem label="会场资源：">
            <template v-for="(item, index) in remarkList">
              <div :key="index" class="publicBox">
                <Avatar
                  :src="item.uploadUrl + item.img"
                  class="publicImg"
                  size="small"
                />
                <Tooltip class="publicName contentText" :content="item.nodeName" placement="top">
                  {{ item.nodeName }}
                </Tooltip>
              </div>
            </template>
          <template v-if="remarkList.length == 0">
            <p>
              暂无设备
            </p>
          </template>
          </FormItem>
        </Form>
    </Modal>


    
  </div>
</template>

<script>
  export default {
    components:{},
    data() {
      return{
        meetingRoomNos:[],      // 会议室编号
        // 会议展示数据
        meetingData: [],
        // 会场资源展示的数据
        remarkList:[],
        step: {
          waitUploadFiles: new Array(), //所有的资料
          // yangbo
          rType: '2',//会议室类型，默认为智能会议室
          userIds: '',// 选择的审批人员id集合
          areaIdStr: "",//楼层变化
          address: '',//楼层名称
          areaId: [], //楼层
          maxUserNum: 0, //人数
          detailedAddress: '',
          publicNodeIds: "",//会议设备集合
          canAudit: 0,//审批
          // 结束
          roomNo: "",
          roomName: "",
          sort: 1,
          rStatus: 1,
          directionForUse: "",
          rtmpPushFlow: "",
          wifiInfo:"",
        },
        meetingStartDate:"",// 周开始时间
        meetingEndDate:"",// 周结束时间
        remarkBol:false,// 会议资源弹框
        remarkList:[],  // 会场资源数据
        timesWeek: [], // 按照当前默认时间
        getList: {
          scheduleStartDate: '', // 排班开始日期
          scheduleEndDate: '', // 排班结束日期
        },
        // 固定展示的表格数据
        timeArr:[
          {time:"会议室",data:"room",weekTime:""},
          {time:"周一", data:"one",weekTime:""},
          {time:"周二", data:"two",weekTime:""},
          {time:"周三", data:"three",weekTime:""},
          {time:"周四", data:"four",weekTime:""},
          {time:"周五", data:"five",weekTime:""},
          {time:"周六", data:"six",weekTime:""},
          {time:"周日", data:"day",weekTime:""},
          {time:"操作", data:"operation",weekTime:""},
        ],
        weekList:[], // 每周每一天时间的集合
        timeShow:"",// 渲染这一周开始时间和结束时间
        isToday:false,// 是否是今天
        dataTotal: 0,
        currentPage: 1,
        pageSize: 7,
      }
    },
    methods:{
      // 点击分页
      changePage(page){
        this.currentPage = page;
        this.getRoomsPage();
      },
      goMeeting(){
        sessionStorage.setItem("selectNow","")
        this.$router.push({
          name: 'meeting-data-page',
        });
      },
      // 跳转预约页面按钮
      goMeetingBtn(list){
        list.roomData.endDate = this.timesWeek[1];
        let routerQuery = list.roomData;
        this.$router.push({
          name: 'meeting-data-page',
          query: routerQuery,
        });
      },
      // 查看会场资源按钮
      getResources(list){
        let roomNo = list.roomData.roomNo;
        this.$app
          .post("/boardroom/info",{ roomNo: roomNo })
          .then((res)=>{
            this.step = res.data.data;
            let publicNodeIds = this.step.publicNodeIds.split(",");
            this.$app
              .post("/admin/publicNode/list",{ publicNodeIds: publicNodeIds })
              .then((res)=>{
                this.remarkList = res.data.data;
                this.remarkBol = true;
              })
          })
      },
      getWeek(n, type) { // 周
        let now = new Date()
        let day = now.getDay() //返回星期几的某一天;
        if (!type) {
          let dayNumber = day == 0 ? 6: day - 1
          now.setDate(now.getDate() - dayNumber)
        } else {
          let dayNumber = day == 0 ? 0: 7 - day
          now.setDate(now.getDate() + dayNumber)
        }
        let date = now.getDate()
        let month = now.getMonth() + 1

        let s = now.getFullYear() + '-' + (month < 10 ? '0' + month : month) + '-' + (date < 10 ? '0' + date : date)
        return s
      },
      getWeekday(date){
        var weekArray = new Array("day","one", "two", "three", "four", "five", "six")
        var week  = weekArray[new Date(date).getDay()]
        return week
      },
      // 获取会议室列表
      getRoomsPage(){
        // if (today == "today") {
        //   this.meetingStartDate = this.getWeek(0, 0) // 获取本周开始日期
        //   this.meetingEndDate = this.getWeek(0, 1) // 获取本周结束日期
        // } else{
          this.meetingStartDate = this.timesWeek[0]
          this.meetingEndDate = this.timesWeek[1]
        // }
        var meeting={
          "openTime":this.meetingStartDate,
          "closeTime":this.meetingEndDate,
          "meetingStatuses":[
              this.$store.state.app.enums.meetingStatus.SHZ,
              this.$store.state.app.enums.meetingStatus.notStarted,
              this.$store.state.app.enums.meetingStatus.progress,
              this.$store.state.app.enums.meetingStatus.prepare,
              this.$store.state.app.enums.meetingStatus.ended,
          ],
        }
        this.$app
          .post("/meeting-appoint/boardroom/page",{
            // search:"",
            pageSize: this.pageSize,
            pageNo: this.currentPage,
            meeting:meeting,
            // statuses: JSON.parse(sessionStorage.getItem('emums')).boardRoomStatus.enabled,
          }).then((res)=>{
            if (res.data.code == 0) {
              this.dataTotal = res.data.data.total;
              this.meetingData = [];
              this.meetingRoomNos = [];
              res.data.data.records.map((item)=>{
                this.meetingData.push(
                  {
                    roomData:{
                      roomName:item.roomName,
                      roomNo:item.roomNo,
                      roomId:item.id,
                      data:"room"
                    },
                    one:[],
                    two:[],
                    three:[],
                    four:[],
                    five:[],
                    six:[],
                    day:[]
                  }
                )
                this.meetingRoomNos.push(item.roomNo);
              })

              this.meetingData.unshift([])

              this.getMeetingList();
            } else{
              this.$Message.error(res.data.smg);
            }

          })
      },
      // 根据日期获取会议室下的会议
      getMeetingList(today){
        if (today == "today") {
          this.meetingStartDate = this.getWeek(0, 0) // 获取本周开始日期
          this.meetingEndDate = this.getWeek(0, 1) // 获取本周结束日期
        } else{
          this.meetingStartDate = this.timesWeek[0]
          this.meetingEndDate = this.timesWeek[1]
        }

         this.$app
          .post("/meeting-appoint/meeting-list",{
            roomNos: this.meetingRoomNos,
            openTime: this.meetingStartDate,
            closeTime: this.meetingEndDate,
            meetingStatuses: [
              this.$store.state.app.enums.meetingStatus.SHZ,
              this.$store.state.app.enums.meetingStatus.notStarted,
              this.$store.state.app.enums.meetingStatus.progress,
              this.$store.state.app.enums.meetingStatus.prepare,
              this.$store.state.app.enums.meetingStatus.ended,
            ]
          }).then((res)=>{
            if (res.data.code == 0) {
              let meetigIndex = 0;
              this.meetingData.map((list)=>{
                list.one = [];
                list.two = [];
                list.three = [];
                list.four = [];
                list.five = [];
                list.six = [];
                list.day = [];
              })
              res.data.data.map((item,index)=>{
                this.meetingData.map((list)=>{
                  if (meetigIndex == index) {
                    meetigIndex = index;
                  }
                  if (list.roomData && item.roomNos.indexOf(list.roomData.roomNo) != -1) {
                    item.openTime = this.$misc.formatDate(new Date(item.openTime));
                    item.closeTime = this.$misc.formatDate(new Date(item.closeTime));
                    list[this.getWeekday(item.openTime)].push(item);
                  }
                })
              })

            } else{
              this.$Message.error(res.data.msg);
            }
          })
      },
      getRoomData(today){

        if (today == "today") {
          this.meetingStartDate = this.getWeek(0, 0) // 获取本周开始日期
          this.meetingEndDate = this.getWeek(0, 1) // 获取本周结束日期
        } else{
          this.meetingStartDate = this.timesWeek[0]
          this.meetingEndDate = this.timesWeek[1]
        }
        let emums = JSON.parse(sessionStorage.getItem("emums"));
        let meetingStatusEnum = emums.meetingStatus;
        let meetingAppointStatusEnum = emums.meetingAppointStatus;
        this.$app
          .post("/meeting/appoint/room/pageInfo",{
            meetingEndDate: this.meetingEndDate,
            meetingName: "",
            meetingStartDate: this.meetingStartDate,
            appointStatuses: [
              meetingAppointStatusEnum.auditing,
              meetingAppointStatusEnum.pass,
              meetingAppointStatusEnum.roomWait,
            ],
            meetingStatuses: [
              meetingStatusEnum.notStarted,
              meetingStatusEnum.progress,
            ],
            queryIsWeek: false,
            roomNo: "",
            pageSize: this.pageSize,
            pageNo: this.currentPage
          })
          .then((res)=>{
            this.meetingData = []
            this.dataTotal = res.data.data.total;
            res.data.data.records.map((item,index)=>{
              item.roomName = item.roomName.slice(0,-6)
              this.meetingData.push({
                roomData:{
                  roomName:item.roomName,
                  roomNo:item.roomNo,
                  roomId:item.roomId,
                  data:"room"
                },
                one:[],
                two:[],
                three:[],
                four:[],
                five:[],
                six:[],
                day:[]
              })
              item.meetingList.map((list)=>{
                this.meetingData[index][this.getWeekday(list.openTime)].push([])
              })
            })
            this.meetingData.unshift([])
          })
      },
      // 转换展示的时间格式
      setTimeShow(){
        let scheduleStartDate = this.getList.scheduleStartDate.split("-")
        let scheduleEndDate = this.getList.scheduleEndDate.split("-")
        this.timeShow = scheduleStartDate[0] + "年" + scheduleStartDate[1] + "月" + scheduleStartDate[2] + "日" + "-" + scheduleEndDate[2] + "日"
        let selectNow = scheduleStartDate[0] + "年" + Number(scheduleStartDate[1]) + "月" + Number(scheduleStartDate[2])
        sessionStorage.setItem("selectNow",selectNow)
      },
      //  转换时间格式
      fun (unixTimestamp) {
        const dt = new Date(unixTimestamp)
        const y = dt.getFullYear()
        const m = (dt.getMonth() + 1 + '').padStart(2, '0')
        const d = (dt.getDate() + '').padStart(2, '0')
        return `${y}-${m}-${d}`
      },
      // 上一周
      // 604800000为一周的时间戳
      // 24 * 60 * 60 * 1000 * 7 = 604800000
      lastWeek () {
        this.getList.scheduleStartDate = this.fun(
          Date.parse(new Date(this.getList.scheduleStartDate)) - 604800000
        )
        this.getList.scheduleEndDate = this.fun(
          Date.parse(new Date(this.getList.scheduleEndDate)) - 604800000
        )
        this.timesWeek = []
        this.timesWeek.push(this.getList.scheduleStartDate,this.getList.scheduleEndDate)
        this.getWeekDataList(this.getList.scheduleStartDate)
        this.getMeetingList();
        this.$forceUpdate() // 强制更新
      },
      // 下一周
      nextWeek () {
        this.getList.scheduleStartDate = this.fun(
          Date.parse(new Date(this.getList.scheduleStartDate)) + 604800000
        )
        this.getList.scheduleEndDate = this.fun(
          Date.parse(new Date(this.getList.scheduleEndDate)) + 604800000
        )

        this.timesWeek = []
        this.timesWeek.push(this.getList.scheduleStartDate,this.getList.scheduleEndDate)
        this.getWeekDataList(this.getList.scheduleStartDate)
        this.getMeetingList();
        this.$forceUpdate() // 强制更新
      },
      getWeekDataList(data) {
        //根据日期获取本周周一~周日的年-月-日
        var weekList = [];
        var date = new Date(data);
        //判断本日期是否为周日，获取本周一日期
        if(date.getDay()=="0"){
          date.setDate(date.getDate() -6);
        }else {
          date.setDate(date.getDate() - date.getDay() + 1);
        }
        var myDate=date.getDate();
        var myMonth=date.getMonth() + 1;
        if(date.getDate()<10){
          myDate= '0'+ myDate;
        }
        if(date.getMonth() + 1<10){
          myMonth='0'+myMonth;
        }
        weekList.push(date.getFullYear() + "-" + myMonth+ "-" + myDate);
        // 获取周二以后日期
        for(var i=0;i<6;i++) {
          date.setDate(date.getDate() + 1);
          myDate=date.getDate();
          myMonth=date.getMonth() + 1;
          if(date.getDate()<10){
            myDate= '0'+ myDate;
          }
          if(date.getMonth() + 1<10){
            myMonth='0'+myMonth;
          }
          weekList.push(date.getFullYear() + "-" + myMonth+ "-" +myDate);
        }
        this.weekList = weekList;
        this.isToday = false
        this.timeArr.map((item,index)=>{
          if (item.time != "会议室" && item.time != "操作") {
            let today = new Date(new Date()).toLocaleDateString()
            today = today.split("/")
            today = today[0] + "-" + (today[1]<10?'0' + today[1] : today[1]) + '-' + (today[2]<10?'0' + today[2] : today[2])
            item.isToday = false
            if (new Date(this.weekList[index-1]).getTime() == new Date(today).getTime()) {
              this.isToday = true
              item.isToday = true
            }
            let weekList = this.weekList[index-1].split("-") 
            item.weekTime = "(" + weekList[1] + "-" + weekList[2] + ")" + (item.isToday?'今天':'')
          }
        })
        this.setTimeShow()
        return weekList
      },
      // 获取到本周
      setThisWeekFun(){

        this.getList.scheduleStartDate = this.getWeek(0, 0) // 获取本周开始日期
        this.getList.scheduleEndDate = this.getWeek(0, 1) // 获取本周结束日期

        this.timesWeek = []
        this.timesWeek.push(this.getList.scheduleStartDate,this.getList.scheduleEndDate)
        this.getWeekDataList(this.getList.scheduleStartDate)
        // 获取会议数据
        this.getRoomsPage();
      }
    },
    mounted(){
      var that=this
      setTimeout(function(){
        // 获取到本周
        that.setThisWeekFun()
      },500)
  
    }
  }
</script>
<style lang="less" scoped>
  .screenBox{
    position: relative;
    border-bottom: 1px solid #e9eaec;
    padding: 14px 16px;
    line-height: 1;
    background: #fff;
    display: flex;
    align-items: center;
    justify-content: space-between;

    .marginLeft{
      margin-left: 10px;
    }

    .meetingBtn{
      position: absolute;
      left: 16px;
      top: 14px;
    }

    .timeBox{
      display: flex;
      align-items: center;
    }

    .pickerTime{
      margin: 0 20px;
      font-size: 18px;
    }
    // .rightBtn{
    //   margin: 0 10px;
    // }
    .leftBtn,.rightBtn{
      color: #2db7f5;
      background-color: rgba(244, 252, 248, 0.5);
      border-color: #2db7f5;
    }
    .leftBtn:hover,.rightBtn:hover{
      color: #fff;
      background-color: #2d8cf0;
      border-color: #2d8cf0;
    }

    .disabledBtn{
      color: #c5c8ce;
      border-color: #dcdee2;
    }
    
  }
  .publicBox {
    display: inline-block;
    width: 97px;
    padding: 0 5px;
    text-align: center;

    .publicName {
      display: block;
      word-break: break-all;

      /deep/.ivu-tooltip-inner{
        word-break: break-all;
        white-space: normal;
      }
      :global(.ivu-tooltip-rel) {
        display: block;
        width: 100%;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }
  }

  .publicImg {
    border-radius: 0;
  }
  .contentBox{
    background: #fff;
    max-height: 640px;
    overflow: auto;

    .titleBox{
      display: flex;
      justify-content: space-between;
      border-left: 1px solid #dddee1;

      .timeTitle{
        text-align: center;
        width: 100%;
        border:1px solid #dddee1;
        border-left-color: transparent;
        font-size: 12px;
        color: #495060;

        .title{
          height: 40px;
          line-height: 40px;
          background: #f8f8f9;
          font-weight: 700;
          // background: rgba(32, 151, 243, .1);
        }

        .roomName{
          font-weight: 700;

          .roomNameTitle{
            cursor: pointer;

            &:hover{
              color: #2d8cf0;
            }
            // display: -webkit-box;
            // -webkit-box-orient: vertical;
            // -webkit-line-clamp: 3;
            // overflow: hidden;
          }

          .roomNameTooltip{
            /deep/.ivu-tooltip-inner{
              white-space: normal;
            }
            /deep/.ivu-tooltip-popper{
              left: 0 !important;
            }
          }
        }
      }

      .titleWidth{
        width: 70% !important;

        .operationBtn{
          margin: 5px 0;
        }
      }

      .contentList{
        display: grid;
        place-items: center;
        border-top: 1px solid #dddee1;
        min-height: 80px;
        // overflow: auto;
        padding-top: 5px;
        // padding: 0 10px;

        .meetingName{
          text-align: left;
          width: 100%;
          max-height: 180px;
          overflow: auto;


          &::-webkit-scrollbar{
            width: 5px;
          }

          .meetingNameList{
            .meetingTitle{
              display: flex;
              justify-content: space-between;

              .meetingTime{
                white-space: nowrap;
              }
              .userName{
                // margin-left: 10px;
                height: 18px;
                overflow: hidden; 
                text-overflow: ellipsis;
                display: -webkit-box;
                -webkit-line-clamp: 1;
                -webkit-box-orient: vertical;
                cursor: default;
                margin-left: 5px;
              }
            }
          }

          /deep/.ivu-tooltip-inner{
            white-space: normal;
          }

          .contentMeeting{
            overflow: hidden; 
            text-overflow: ellipsis;
            display: -webkit-box;
            -webkit-line-clamp: 2;
            -webkit-box-orient: vertical;
            word-break: break-all;
            margin-top: 2px;
            cursor: default;
          }

          .contentItem0, .contentItem1, .contentItem2, .contentItem9, .contentItem5{
            margin: 0 5px;
            margin-bottom: 5px;
            background: #e8ffe5;
            border-radius: 4px;
            padding: 5px;
            // min-height: 74px;
          }

          .contentItem1{
            background: #f1f8ff;
          }

          .contentItem2{
            background: #f7f7f7;
          }

          .contentItem9{
            background: #fff4e7;
          }

          .contentTime0, .contentTime1, .contentTime2, .contentTime9{
            // font-size: 12px;
            // transform: scale(.9);
          }
          .contentTime0,.contentTime5{
            color: #39da60;
          }
          .contentTime1{
            color: #2074f2;
          }
          .contentTime2{
            color: #dbdbdb;
          }
          .contentTime9{
            color: #ffc000;
          }
        }
      }

      .notTopBorder{
        border-top: none;
        // display: flex;
        // align-items: center;
        // justify-content: center;
        width: 100%;
      }

      .titleCenter{
        display: flex;
        align-items: center;
        justify-content: center;
      }
      .isTodayBack{
        background: #fcf8e3;
      }
    }

    .noData{
      text-align: center;
      padding: 20px 0;
      border: 1px solid #dddee1;
      border-top-color: transparent;
      font-size: 12px;
    }
  }
  /deep/.ivu-table-body{
    .ivu-table-column-center{
      height: 100px !important;
    }
    .ivu-table-cell{
      display: grid;
      place-items: center;
      height: 100px !important;
      overflow: auto;
      // line-height: 100px;
    }

    .ivu-table-cell:hover{
      background: #ebf7ff;
    }
  }

  /deep/.ivu-table-row-hover{

    .ivu-table-column-center{
      background-color: rgba(0, 0, 0, 0) !important;
    }
    td{
      background-color: rgba(0, 0, 0, 0) !important;
    }

    &:nth-child(2n) td{
      background-color: #f8f8f9 !important;
    }
  } 

  .step-form{
    /deep/.ivu-form-item-label{
      color: #999;
    }

    .contentText{
      color: #666;
    }

    .detailedAddress{
      color: #2d8cf0;
      display: inline;
      cursor: pointer;
    }
  }

  .noIvuModal{
    /deep/.ivu-modal-body{

      padding: 0;
    }
  }

  .mainFlexL{
    height: 32px;
    div{
      display: flex;
      align-items: center;
      margin-right: 8px;
    }

    .approval, .start, .conduct, .end{
      display: inline-block;
      width: 20px;
      height: 20px;
      background: #ffc000;
      border-radius: 4px;
      margin: 0 8px;
    }
    .approval{
      margin-left: 0;
    }
    .start{
      background: #35c522;
    }
    .conduct{
      background: #2074f2;
    }
    .end{
      background: #dbdbdb;
    }
  }
</style>