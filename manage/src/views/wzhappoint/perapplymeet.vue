<template>
  <Card dis-hover
        id="perApplymeet"
        class="mainPage">
    <div slot="title"
         class="settingGroup">
      <div class="roomStates">
        <div class="stateOne">
          <div class="shenhe roll"></div>
          <span>审批中</span>
        </div>
        <div class="stateOne">
          <div class="yuyue roll"></div>
          <span>未开始</span>
        </div>
        <div class="stateOne">
          <div class="jinxing roll"></div>
          <span>进行中</span>
        </div>
        <div class="stateOne">
          <div class="guoqi roll"></div>
          <span>过时、已结束</span>
        </div>
      </div>
      <!-- yangbo修改 -->
      <!-- <div class="InputItem">
        <Select
          v-if="isShowSelectRoom"
          v-model="roomIdS"
          placeholder="请选择会议室"
          style="width:64%;height:32px;min-width:194px; margin-right: 10px; margin-top: 1px"
          filterable
        >
          <Option
            v-for="item in meetingRoomList"
            :value="item.roomNo"
            :key="item.roomNo"
          >{{ item.roomName}}</Option>
        </Select>
        <Input
          v-model.trim="roomName"
          @on-change="getMeetRoom(false)"
          search
          class="m5r"
          placeholder="请输入会议名称查询"
          style="height:32px;display:inline-block;width:150px;line-height:32px;"
        />
      </div> -->

      <div class="InputItem">
        <template v-if="isShowSelectRoom">
          <Select v-model="roomIdS"
                  placeholder="请选择会议室"
                  @on-change="selectRoomFc"
                  style="width:250px;"
                  filterable
                  class="roomInputMax">

            <Option v-for="item in meetingRoomList"
                    :label="item.roomName.trim()"
                    :value="item.roomNo"
                    :key="item.roomNo"></Option>
          </Select>
        </template>
        <!-- <template v-else>
          <Input v-model.trim="roomName"
                 @on-change="getMeetRoom(false)"
                 search
                 class="m5r padding4"
                 placeholder="请输入会议名称查询" />
          <Button ghost
                  type="primary"
                  @click.stop="advancedShow = !advancedShow"
                  v-show="sxShow"
                  style="height: 32px"
                  icon="funnel">高级筛选</Button>
        </template> -->
      </div>

      <transition name="slide-fade">
        <div class="advanced"
             v-show="advancedShow&&!isShowSelectRoom">
          <!-- <div class="settingItem">
            <label for>地点：</label>
            <cascaderMulti :data="areaData"
                           placeholder="请选择会议室地点"
                           @on-change="filterCondition($event, 'field1')"
                           clearable
                           v-model="areaIds"></cascaderMulti>
          </div> -->
          <div class="settingItem">
            <label for>设备：</label>
            <Select v-model="publicNodeId"
                    clearable
                    placeholder="请选择设备"
                    @on-change="filterCondition($event, 'field2')"
                    multiple>
              <Option v-for="item in eqpData"
                      :value="item.id+''"
                      :key="item.id">{{ item.nodeName }}</Option>
            </Select>
          </div>
          <div class="settingItem">
            <label for>容量：</label>
            <Select clearable
                    v-model="maxUserNum"
                    placeholder="请选择容量"
                    @on-change="filterCondition($event, 'field3')">
              <Option v-for="item in capaData"
                      :value="item.num"
                      :key="item.num">{{ item.num + "人" + "以上" }}</Option>
            </Select>
          </div>
        </div>
      </transition>
      <!-- yangbo 修改结束 -->
    </div>
    <!-- <div class="fc-toolbar fc-header-toolbar fc-custom-toolbar" v-show="isCustiomHeader">
      <div class="fc-left">
        <Select
          v-model="roomIdS"
          placeholder="请选择会议室"
          style="width:64%;height:32px;min-width:194px;"
          filterable
        >
          <Option
            v-for="item in meetingRoomList"
            :value="item.id.split('-')[1]"
            :key="item.id"
          >{{ item.roomName}}</Option>
        </Select>
      </div>
      <div class="fc-center custom-center">
        <div>
          <button
            type="button"
            class="fc-prev-button fc-button fc-button-primary fc-custom-buttom"
            aria-label="prev"
            @click="fcPrevDate"
          >
            <span class="fc-icon fc-icon-chevron-left"></span>
          </button>
          <h2>{{dateText}}</h2>
          <button
            type="button"
            @click="fcNextDate"
            class="fc-next-button fc-button fc-button-primary fc-custom-buttom"
            aria-label="next"
          >
            <span class="fc-icon fc-icon-chevron-right"></span>
          </button>
        </div>
      </div>
      <div class="fc-right">
        <div class="fc-button-group">
          <button
            type="button"
            class="fc-resourceTimelineDay-button fc-button fc-button-primary"
            :class="{'fc-button-active':btnAct==0}"
            @click="dayBtnClick"
          >日</button>
          <button
            type="button"
            class="fc-timeGridWeek-button fc-button fc-button-primary"
            :class="{'fc-button-active':btnAct==1}"
            @click="weekBtnClick"
          >周</button>
        </div>
      </div>
    </div> -->
    <custom-calendar ref="timeTable"
                     @setBoardId="changeBoardId"
                     :contentHeight="calendarHeight"
                     :events="events"
                     :resources="resources"
                     @setWeekSK="changeWeekSK"
                     :isWeekSk="isWeekSk"
                     :roomIds="roomIdS"
                     @getMeetRoom="getMeetRoom"
                     @changeText="changeText"
                     :weekCanAudit="weekCanAudit"
                     :meetingTemplateJson="meetingTemplateJson"
                     :rtype="rType"
                     @dateChange="dateChange"
                     @changeDay="changeDay"></custom-calendar>
                     
    <Spin fix v-if="meetingLoading"><span style="font-size: 24px;">加载中...</span></Spin>
  </Card>
</template>
<script>
import $ from "jquery";
import CustomCalendar from "@/components/custom-calendar/index.vue";
import { mapMutations } from "vuex";
// import { debuglog } from "util";
import { setTimeout } from "timers";
export default {
  components: {
    CustomCalendar,
  },
  data () {
    return {
      meetingLoading: false,
      // yangbo
      totalMeeting: [],//全部会议室数据初始化通过长度判断来获取 后期不获取
      isfilter: true,//判断是否出发周日切换事件 还是查询事件

      rType: 0,//是否是普通会议
      meetingTemplateJson: {},//跳入模板需要的数据
      advancedShow: false, //筛选切换
      roomsArr: [], //会议室的筛选框
      areaData: [], //地区数据
      eqpData: [], //设备类型集合
      capaData: [
        { num: 10 },
        { num: 20 },
        { num: 30 },
        { num: 40 },
        { num: 50 },
        { num: 100 },
        { num: 150 },
        { num: 200 }
      ], //容量集合
      areaIds: [], //地点多选框
      eqpIdArr: "", //设备类型ID
      capaNum: "", //容量id
      maxUserNum: 0,//人数
      publicNodeId: '',//设备
      areaId: '',//地点区域
      // 结束
      isShowSelectRoom: false,
      calendar: null,
      resources: [],
      events: [],
      eqpIds: "", //设备
      weekRoomName: "",

      roomName: "", //会议室名
      roomIdS: "",
      isWeekSk: false,
      boardroomId: null,
      calendarHeight: window.innerHeight - 310,
      weekCanAudit: null,
      sxShow: true,
      btnAct: 0,
      isCustiomHeader: false,
      dateText: "",
      isWatch:false,// 初次不执行监听会议室编号发生变化
    };
  },
  computed: {
    meetingRoomList () {
      return this.$store.state.app.meetingRoomList;
    },
  },
  methods: {
    ...mapMutations(["changeShowLoading", "changeisWeek"]),

    // yangbo添加
    // 筛选条件选中后执行的事件
    filterCondition (id, field) {
      //id:传过来的值，field：传过来的字段用来区分执行什么事件
      // console.log(id, field);

      // 避免第一次进来时触发会覆盖时间段
      if (this.isWatch) {
        this.getMeetRoom(true);
      }
    },
    selectRoomFc (val) {

      this.roomIdS = val
      let startDate = this.getWeekDate()[0];
      let endDate = this.getWeekDate()[1];
      if(endDate.length>10){
        let newYear=(Number(startDate.split('-')[0])+1)
        let newDay = Number(startDate.split('-')[2])-25
        endDate = newYear +'-01-0'+ newDay
      }
      this.getMeetRoom(false, startDate, endDate);


      // console.log(this.meetingRoomList)
      // let self = this
      // this.meetingRoomList.forEach(el => {
      //   if (val == el.roomNo) {
      //     self.rType = el.rType
      //     if (el.rType == 1) {
      //       self.meetingTemplateJson = el.meetingTemplateJson
      //     } else {
      //       self.meetingTemplateJson = {}
      //     }

      //     return true
      //   } else { console.log(1) }
      // });

    },
    // 结束
    /**
     * 得到会议室及其之下的所有会议
     * isReresh 如果为false的话就不用每次都给高级筛选里面的数据赋值浪费内存。
     */
    getMeetRoom (isReresh = false, startDate, endDate, isOne) {// isOne 只执行一次
      let that = this
      if (!startDate) {
        if (sessionStorage.getItem("selectNow")) {
          let selectNow = sessionStorage
            .getItem("selectNow")
            .split(/([^\u0000-\u00FF])/g);
          let selectNowYear = selectNow[0];
          let selectNowMonth =
            selectNow[2] < 10 ? "0" + selectNow[2] : selectNow[2];
          let selectNowDay =
            selectNow[4] < 10 ? "0" + selectNow[4] : selectNow[4];
          startDate = selectNowYear + "-" + selectNowMonth + "-" + selectNowDay;
        } else {
          startDate = new Date().format("yyyy-MM-dd");
        }
      }

      // if (isReresh) {
      //   // this.changeShowLoading({ status: true, text: "正在加载数据..." });
      // }

      let emums = JSON.parse(sessionStorage.getItem("emums"));
      let meetingStatusEnum = emums.meetingStatus;
      let meetingAppointStatusEnum = emums.meetingAppointStatus;
      // 如果为周视图则请求当前会议室的数据
      let roomNo = "";
      if (this.isWeekSk) {
        roomNo = this.roomIdS;
      }
      let newAreaId = that.areaIds.length > 0 ? that.areaIds[that.areaIds.length - 1] : undefined


      return this.$app.post("/boardroom/list", {
        areaId: newAreaId,
        statuses: [JSON.parse(sessionStorage.getItem('emums')).boardRoomStatus.enabled],
      }).then(res => {
        if (res.data.code == 0) {
          let boardrooms = res.data.data;  //会议室
          that.events = [];
          if (this.isWeekSk) {
            this.meetingRoomNos = [];
            that.resources = [];
            boardrooms.map((item)=>{
              if (item.roomNo == this.roomIdS) {
                this.meetingRoomNos.push(item.roomNo);
                item.roomId =  item.id;
                item.id = item.roomName;
                that.resources.push(item);
              }
            })
          } else{
            that.resources = boardrooms;
            this.meetingRoomNos = [];
            that.resources.map((item, index) => {
              item.roomId = item.id;
              item.id = item.roomName;
              this.meetingRoomNos.push(item.roomNo);
            });
          }

          this.getRoomsMeeting(startDate,endDate);
        } else {
          this.$Message.error("登录失效或服务器未开启");
          this.changeShowLoading({ status: false, text: "" });
          this.meetingLoading = false;
        }
      })
    },
    // 根据会议室获取会议
    getRoomsMeeting(meetingStartDate,meetingEndDate){
      this.$app
        .post("/meeting-appoint/meeting-list",{
          roomNos: this.meetingRoomNos,
          openTime: meetingStartDate,
          closeTime: meetingEndDate,
          meetingStatuses: [
            this.$store.state.app.enums.meetingStatus.SHZ,
            this.$store.state.app.enums.meetingStatus.notStarted,
            this.$store.state.app.enums.meetingStatus.progress,
            this.$store.state.app.enums.meetingStatus.prepare,
          ]
        }).then((res)=>{
          if (res.data.code == 0) {
            res.data.data.map((list)=>{
              this.resources.map((item)=>{
                if (list.roomNos.indexOf(item.roomNo) != -1) {
                  let data = {};
                  data.openTime = this.$misc.formatDate(new Date(list.openTime));
                  data.closeTime = this.$misc.formatDate(new Date(list.closeTime));
                  let enums = JSON.parse(sessionStorage.getItem("emums"));

                  data.color =
                    list.status == enums.meetingStatus.canceled ||
                    list.status == enums.meetingStatus.ended ||
                    list.status == enums.meetingStatus.disable ||
                    list.status == enums.meetingStatus.enabled
                      ? "rgba(180,180,180,.7)"
                      : list.status == enums.meetingStatus.progress
                      ? "rgba(3,157,231,.7)"
                      : list.status == enums.meetingStatus.notStarted
                      ? "rgb(6, 170, 47,.7)"
                      : list.status == enums.meetingStatus.SHZ
                      ? "rgba(255, 198, 2,.7)"
                      : "";

                    //resources数据的生成
                    data.resourceId = item.id;
                    data.editable = false; // 不可编辑
                    data.resourceEditable = false; // 不可编辑
                    //添加className
                    if (
                      (list.creator == sessionStorage.getItem("userId") ||
                        list.initiator == sessionStorage.getItem("userId")) &&
                      list.status != 2
                    ) {
                      data.classNames = "isMe isEdit";
                      data.editable = false; // 不可编辑
                      data.resourceEditable = false; // 不可编辑
                    } else if (
                      data.creator == sessionStorage.getItem("userId") ||
                      data.initiator == sessionStorage.getItem("userId")
                    ) {
                      data.classNames = "isMe";
                    }
                    //当前会议室下的会议是否需要审核
                    data.canAudit = item.canAudit;
  
                    data.start = list.openTime != null && list.openTime != "" ? list.openTime : list.openTime;
                    data.end = list.closeTime != null && list.realClosetime != "" ? list.closeTime : list.closeTime;
  
                    data.title = list.meetingName;
                    // 存时间表格点击元素块回传参数设置
                    // list.rType = item.rType;
                    data.roomId = item.roomId;
                    data.roomNo = item.roomNo;
                    data.roomName = item.roomName;
                    this.events.push(data);

                }
              })
            })
            
            if (this.totalMeeting.length < 1) {
              this.totalMeeting = this.resources.concat([])
            }
            this.$nextTick(() => {
              if (this.$refs.timeTable && this.$refs.timeTable.initCalendar) {
                if (meetingEndDate) {
                  this.$refs.timeTable.initCalendar(meetingEndDate)
                } else {
                  this.$refs.timeTable.initCalendar()
                }
              }
            })
          } else{
            this.$Message.error(res.data.msg);
          }

          this.meetingLoading = false;
        })
    },
    //
    changeDay () {
      this.getMeetRoom(false);
    },
    // 切换时间
    dateChange (sDate, eDate) {
      eDate = eDate || "";
      let startDate = new Date(sDate).format("yyyy-MM-dd");
      this.getMeetRoom(false, startDate, eDate);
    },
    // showSelect() {
    //   this.advancedShow = !this.advancedShow;
    // },
    //循环递归改变多选框的值
    recursionFormat (arr = [], newarr = []) {
      return arr.map((obj) => {
        const { id, text, children } = obj;
        if (children) obj.children = this.recursionFormat(children);
        return Object.assign({}, obj, { label: text, value: id });
      });
    },
    /**
     * fullcar组件调用的方法
     */
    changeBoardId (id, name) {
      this.boardroomId = id; //通过id去请求该会议室下的数据
      this.roomIdS = id;
      this.weekRoomName = name;
      this.getMeetRoom(false);
    },
    changeWeekSK (flag)   {
      //日，周 切换事件
      if(flag){
        this.areaId = ""
        this.publicNodeId = ""
        this.maxUserNum = 0
        this.meetingName = ""
      }
      //yangbo
      let that = this
      //结束
      // 解决在初始化点击第一个会议进入周会议后再返回过来初始列表数据不对
      if (this.isWeekSk != flag) {
        this.meetingLoading = true;
        this.isWeekSk = flag;
        this.resources = this.totalMeeting
        setTimeout(() => {
          if (that.$refs.timeTable && that.$refs.timeTable.initCalendar) {
            that.$refs.timeTable.initCalendar()
            if (that.isWeekSk) { //处理有时切换周时数据不刷新
              let startDate = this.getWeekDate()[0];
              let endDate = this.getWeekDate()[1];
              if(endDate.length>10){
                let newYear=(Number(startDate.split('-')[0])+1)
                let newDay = Number(startDate.split('-')[2])-25
                endDate = newYear +'-01-0'+ newDay
              }
              this.getMeetRoom(false, startDate, endDate);
            } else {
              // let startDate = this.getWeekDate()[0];
              // this.getMeetRoom(false, startDate);
            }
          }
        }, 500)
        // that.$nextTick(()=>{

        // })
      } else {
        return
      }
      if (!flag) {
        this.roomIdS = this.meetingRoomList[0].roomNo;
        this.isShowSelectRoom = false;
        this.sxShow = true;
        $(".fc-header-toolbar").not(".fc-custom-toolbar").show();
        this.isCustiomHeader = false;
        this.weekCanAudit = null;
        $(".fc-center").show();
        this.btnAct = 0;
      } else {
        // this.getMeetRoom(true)
        if (this.roomIdS == "") {
          this.roomIdS = this.meetingRoomList[0].roomNo; //如果roomId没有值就默认第一个
        }
        this.resources = this.totalMeeting
        this.meetingTemplateJson = this.resources.find(
          (item) => item.roomNo == that.roomIdS
        );
        if (this.meetingTemplateJson) {
          this.rType = this.meetingTemplateJson.rType
        }

        this.isCustiomHeader = true;
        this.isShowSelectRoom = true;
        this.sxShow = false;

        // $(".fc-header-toolbar")
        //   .not(".fc-custom-toolbar")
        //   .hide();

        // 隐藏切换日期
        $(".fc-center").hide();
        this.btnAct = 1;
      }
      this.changeText($(".fc-center:not(.custom-center)").find("h2").text());
    },
    dayBtnClick () {
      $(".fc-resourceTimelineDay-button").click();
      this.changeText($(".fc-center:not(.custom-center)").find("h2").text());
      this.boardroomId = null;
      this.getMeetRoom(false);
    },
    weekBtnClick () {
      $(".fc-timeGridWeek-button").click();
      this.changeText($(".fc-center:not(.custom-center)").find("h2").text());

      this.btnAct = 1;
    },
    fcPrevDate () {
      $(".fc-prev-button:not(.fc-custom-buttom)").click();
      this.changeText($(".fc-center:not(.custom-center)").find("h2").text());
    },
    fcNextDate () {
      $(".fc-next-button:not(.fc-custom-buttom)").click();
      this.changeText($(".fc-center:not(.custom-center)").find("h2").text());
    },

    /**
     *修改会议室
     */
    // changeRoomId(id) {
    //   this.boardroomId = id;
    //   this.getMeetRoom(false);
    // },
    changeText (text) {
      this.dateText = text;
      // console.log(text)
    },
    getWeekDate () {
      let endDate = "", startDate = ""

      let weekEndData = $(".fc-center:not(.custom-center)").find("h2").text();
      let weekYear = weekEndData.split('年')[0]
      let handleStartDate = weekEndData.split(' – ')[0]
      handleStartDate = handleStartDate.replace('年', '-')
      handleStartDate = handleStartDate.replace('月', '-')
      handleStartDate = handleStartDate.replace('日', '')
      handleStartDate.split('-').forEach((item, index) => {
        if (index == 0) {
          startDate = item
        } else {
          if (Number(item) < 10) startDate = startDate + '-0' + item
          else startDate = startDate + '-' + item
        }
      })

      let weekDay = weekEndData.split('年')
      weekDay = weekDay[1].split(' – ')
      weekDay = weekDay[1].replace('月', '-')
      weekDay = weekDay.replace('日', '')
      let newMMDD = weekDay.split('-')
      if (newMMDD.length > 1) {
        if (Number(newMMDD[0]) < 10) newMMDD[0] = '0' + newMMDD[0]
        if (Number(newMMDD[1]) < 10) newMMDD[1] = '0' + newMMDD[1]
        endDate = weekYear + '-' + newMMDD[0] + '-' + newMMDD[1]
      } else {
        let whenMM = weekEndData.split('年')[1]
        whenMM = whenMM.split('月')
        if (Number(newMMDD[0]) < 10) newMMDD[0] = '0' + newMMDD[0]
        if (Number(whenMM[0]) < 10) whenMM[0] = '0' + whenMM[0]
        endDate = weekYear + '-' + whenMM[0] + '-' + newMMDD[0]
      }
      return [startDate, endDate];
    },
    // 获取设备列表数据
    getNodes () {
      this.$app.post("/admin/publicNode/list", {}).then((res) => {
        if (res.data.code == 0) {
          this.eqpData = res.data.data;
        }
      });
    }
  },
  watch: {
    roomIdS (newVal, oldVal) {
      // console.log(newVal+':'+oldVal,'dfj')
      if (this.isWatch) {
        this.boardroomId = this.meetingRoomList.find(
          (item) => item.roomNo == this.roomIdS
        ).roomName;
        if (this.isWeekSk) {
          let startDate = this.getWeekDate()[0];
          let endDate = this.getWeekDate()[1];
          if(endDate.length>10){
            let newYear=(Number(startDate.split('-')[0])+1)
            let newDay = Number(startDate.split('-')[2])-25
            endDate = newYear +'-01-0'+ newDay
          }
          this.getMeetRoom(false, startDate, endDate);
        } else {
          this.getMeetRoom(false);
        }
      }
    },
  },
  mounted () {
    // 接收传来的参数是否为周视图
    if (this.$route.query.roomNo) {
      this.roomIdS = this.$route.query.roomNo;
      this.changeWeekSK(true)
    }
    this.getNodes()
    let self = this
    setTimeout(function () {
      if (self.$store.state.app.isWeek) {
        let startDate = self.getWeekDate()[0];
        let endDate = self.getWeekDate()[1];
        if(endDate.length>10){
          let newYear=(Number(startDate.split('-')[0])+1)
          let newDay = Number(startDate.split('-')[2])-25
          endDate = newYear +'-01-0'+ newDay
        }
        self.getMeetRoom(false, startDate, endDate).then(() => {
          // 如果初始为周视图时  默认赋值
          if (self.isWeekSk) {
            self.roomIdS = self.meetingRoomList[0].roomNo;
          }
        });
      } else {
        if (!self.$route.query.roomNo) {
          self.getMeetRoom(false);
        }
      }
      // 解决会议室编号发生变化被监听到所报的错
      this.isWatch = true
    }, 1000);

  },
};
</script>

<style lang="less" scoped>
@import url('./perapplymeet.less');
.padding4{
  :global(.ivu-input){
    padding-right: 4px;
  }
}
// .mainPage {
//   height: 100%;
// }
#perApplymeet {
  .ivu-card-head {
    .settingGroup {
      .InputItem {
        .roomInputMax {
          width: 300px;
          :global(.ivu-select-input) {
            width: 280px;
          }
        }
      }
    }
  }
  :global(.ivu-select-selection) {
    height: 32px;
    overflow: hidden;
  }
  :global(.ivu-select-item-selected) {
    &:after {
      right: 7px;
    }
  }
}
</style>

