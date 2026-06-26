<template>
  <div id="improveTime">
    <div class="improveTimeTable" v-if="!isOnlyClash">
      <div class="lineTable today">
        <div class="lineTableTr" style="position:relative;">
          <div
            class="lineTableTd todayTableTd"
            :today-hours="item.split(':')[0]"
            :today-minute="item.split(':')[1]"
            v-for="(item,index) in allTime"
            :key="'yesterday'+index"
          ></div>
          <div
            class="zhanyouDrop"
            v-for="(item,index) in todayDayData"
            :key="`zhanyouDropYDrop${index}`"
            :open-time="item.open_time"
            :close-time="item.close_time"
            :style="{left:item.left + 'px',width:item.width + 'px',background:item.color}"
          >
            <div
              class="neibu neibuTime"
              :title="item.meetingName"
            >{{item.meetTime}}</div>
            <div
              class="neibu neibuName"
              :title="item.meetingName"
            >{{item.meetName}}</div>
          </div>
          <!-- 今天的时间 如果不写两个 当nowBoxLeft为0  向右拖不过去 -->
          <div class="isNowBox" :style="{left:nowBoxLeft + 'px'}" v-if="showToday">
            <vue-drag-resize
              v-if="isShowResize"
              :parentLimitation="true"
              @dragstop="v=>{onDragStop(v)}"
              @resizestop="v=>{onResizeStop(v)}"
              :isDraggable="isEdit"
              :isResizable="isEdit"
              :w="dropInfo.width"
              :h="70"
              :minh="70"
              :minw="1"
              :isActive="true"
              :preventActiveBehavior="true"
              :x="dropInfo.left"
              :style="{background:this.dropInfo.backgroundColor}"
            >
              <div class="isNow">{{isEdit?"":"当前"}}</div>
            </vue-drag-resize>
          </div>
          <!--不是今天的时间 -->
          <vue-drag-resize
            :parentLimitation="true"
            @dragstop="v=>{onDragStop(v)}"
            @resizestop="v=>{onResizeStop(v)}"
            :isDraggable="isEdit"
            :isResizable="isEdit"
            :w="dropInfo.width"
            :isActive="isActive"
            :preventActiveBehavior="true"
            :h="70"
            :minh="70"
            v-if="showNoToday && isShowResize"
            :minw="1"
            :x="dropInfo.left"
            :style="{background:this.dropInfo.backgroundColor}"
          >
            <div class="isNow">{{isEdit?"":"当前"}}</div>
          </vue-drag-resize>
        </div>
        <div class="lineTableTr">
          <div
            class="lineTableTd timeTableTd"
            v-for="(item,index) in timeArr"
            :key="'yesterday1'+index"
          >{{item + ":00"}}</div>
        </div>
      </div>
    </div>
    <Alert type="warning" show-icon v-if="clashDetail.length > 0" style="margin-top: 10px; width: 300px">
        会议时间冲突，请重新选择时间
    </Alert>
    <div class="clashBox" v-if="false">
      <div class="clashheader">
        <div>冲突会议信息</div>
        <div>
          <Icon type="md-alert" color="#ff4229" />
          <span>时间冲突</span>
        </div>
        <div class="clear"></div>
      </div>

      <div class="clashcontent">
        <swiper :options="swiperOption" style="height:100%;" ref="mySwiper">
          <swiper-slide v-for="(item,i) in clashDetail" :key="i">
            <div class="clashTitle">
              <div>
                <span class="clashDetailLabel">会议名称：</span>
                <span>{{item.meetingName}}</span>
              </div>
            </div>
            <div class="clashDetail">
              <div>
                <span class="clashDetailLabel">时间：</span>
                <!-- <span>{{item.openTime + " ~ " + item.closeTime}}</span> -->
                <span>{{item.openTime.split(" ")[0] == item.closeTime.split(" ")[0] ?
                  item.openTime.split(" ")[0]+" "+item.openTime.split(" ")[1]+"~"+item.closeTime.split(" ")[1] :
                  item.openTime.split(" ")[0]+"&nbsp;&nbsp;-&nbsp;&nbsp;"+item.closeTime.split(" ")[0]+"&nbsp;&nbsp;&nbsp;"+item.openTime.split(" ")[1]+"~"+item.closeTime.split(" ")[1]}}</span>
              </div>
              <div>
                <span class="clashDetailLabel">发起人：</span>
                <span>{{item.createName}}</span>
              </div>
            </div>
          </swiper-slide>
          <div class="swiper-pagination" :style="{bottom:paginBtm}" slot="pagination"></div>
        </swiper>
      </div>
    </div>
    <transition name="fade">
      <div class="ivu-message ivu-custom-message sf33333" v-show="isTishi">
        <div class="ivu-message-notice">
          <div class="ivu-message-notice-content">
            <div class="ivu-message-notice-content-text">
              <Icon color="#ff9900" type="md-warning" />
              <span style="vertical-align: middle;">不能预约之前的时间</span>
            </div>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script>
import $ from "jquery";
import VueDragResize from "vue-drag-resize";
import util from '@/libs/util';
import "swiper/dist/css/swiper.css";
import { swiper, swiperSlide } from "vue-awesome-swiper";
import { type } from "os";
import { setTimeout, clearTimeout } from "timers";
export default {
  components: {
    VueDragResize,
    swiper,
    swiperSlide
  },
  props: {
    isAdd: {
      type: Boolean,
      default: true
    },
    occData: {
      type: Array,
      default: () => []
    },
    meetingData: {
      type: Array,
      default: () => []
    },
    clashDetail: {
      type: Array,
      default: () => []
    },
    isEdit: {
      type: Boolean,
      default: true
    },
    isActive: {
      type: Boolean,
      default: true
    },
    paginBtm: {
      type: String,
      default: "0px"
    },
    currStatus: {},
    isMeetRoomAudit: {
      //是否根据会议室状态来
      type: Boolean,
      default: false
    },
    isOnlyClash: {
      type: Boolean,
      default: false
    },
    newTime:{
      type: String,
      default: ''
    },
  },
  data() {
    return {
      isShowResize: true,
      checkSTime: "",
      allTime: [
        "00:00",
        "01:00",
        "02:00",
        "03:00",
        "04:00",
        "05:00",
        "06:00",
        "07:00",
        "08:00",
        "09:00",
        "10:00",
        "11:00",
        "12:00",
        "13:00",
        "14:00",
        "15:00",
        "16:00",
        "17:00",
        "18:00",
        "19:00",
        "20:00",
        "21:00",
        "22:00",
        "23:00"
      ],
      timeArr: [],
      TodayLeft: [],
      showToday: false,
      showNoToday: false,
      showNowBox: false,

      dropInfo: {
        left: 0,
        width: 60,
        backgroundColor: "#fff"
      },
      isTishi: false,
      nowData: new Date(),
      swiperOption: {
        autoplay: 3000,
        notNextTick: true,
        observer: true,
        observeParents: true,
        mousewheelControl: true,
        hide: false,
        // grabCursor: true,
        // navigation: {
        //   nextEl: ".swiper-button-next",
        //   prevEl: ".swiper-button-prev"
        // }
        pagination: {
          el: ".swiper-pagination",
          clickable: true
        },
        on: {
          slideChangeTransitionStart: () => {
            // this.isEnd = false;
            // this.num = this.swiper.activeIndex + 1;
            // setTimeout(() => {
            //   this.isEnd = true;
            // }, 10);
          }
          /*   slideChangeTransitionEnd:()=>{
            this.isEnd = true;
          } */
        }
      },
      dropLeft: 0, //拖拽的全局变量
      yesterdayData: [], //昨天的会议
      todayDayData: [], //今天的会议
      tomorrowData: [], //明天的会议
      nowBoxLeft: 0, //现在时间box的left
      nowHours: ""
    };
  },
  computed: {
    tdWidth() {
      return $(".lineTableTd").outerWidth();
    },
    canAudit() {
      return this.$store.state.app.canAudit;
    }
  },
  methods: {
    getTimeArr() {
      this.timeArr = []; //初始化
      for (let i = 0; i <= 23; i++) {
        this.timeArr.push(i);
      }
    },
    /**
     * 滑动到当前选中的时间
     */
    findTime(timeArr) {
      if (!this.isEdit) {
        $(".improveTimeTable").css("overflow", "hidden");
      }
      // this.getNowData();
      //今天的日期
      let nowYMD =
        this.nowData.getFullYear() +
        "-" +
        (this.nowData.getMonth() + 1 < 10
          ? "0" + (this.nowData.getMonth() + 1)
          : this.nowData.getMonth() + 1) +
        "-" +
        (this.nowData.getDate() < 10
          ? "0" + this.nowData.getDate()
          : this.nowData.getDate());
      let nowHour = this.nowData.getHours();
      let startDate = timeArr[0].split(" ")[0]; //开始时间 -日期
      let startTime = timeArr[0].split(" ")[1]; //开始时间
      let endTime = timeArr[1] == "00:00:00" ? "23:59:59" : timeArr[1]; //结束时间

      // if(new Date().getTime(this.newTime)<new Date().getTime(nowYMD)){
      //   nowHour=24
      // }else if(new Date().getTime(this.newTime)>new Date().getTime(nowYMD)){
      //   nowHour=0
      // }
      
      if (nowYMD == startDate) {
        this.getNowData();
        $(".isBeforeTime").show(); //如果是当前天加上限制时间线
        this.showToday = true;
        this.showNoToday = false;
        for (let i = 0; i < nowHour; i++) {
          // setTimeout(() => {
          //   $(".today")
          //     .find(".lineTableTr")
          //     .eq(1)
          //     .find(".timeTableTd")
          //     .eq(i)
          //     .css("background", "#F3F3F3");
          // }, 100);
          i = i < 10 ? "0" + i : i;
          $(`[today-hours='${i}']`).css("background", "#F3F3F3");
        }
        //如果选择时间比当前时间早 就让他自适应
        //如果不是添加 就不要限制时间了
        if (this.isAdd) {
          if (
            new Date(startDate + " " + startTime).getTime() <
            this.nowData.getTime()
          ) {
            startTime = this.nowHours;
            if (
              new Date(startDate + " " + endTime).getTime() <
              this.nowData.getTime()
            ) {
              endTime = this.getTowAfter(startTime);
            }
            this.$emit("changeTime", [startTime, endTime]);
          }
        }
      } else {
        $(".isBeforeTime").hide(); //如果是当前天加上限制时间线
        this.nowBoxLeft = 0;
        this.showToday = false;
        this.showNoToday = true;
        $(".todayTableTd").css("background", "#fff");
        // setTimeout(() => {
        //   $(".today")
        //     .find(".lineTableTr")
        //     .eq(1)
        //     .find(".timeTableTd")
        //     .css("background", "#fff");
        // }, 100);
      }
      let Shour = startTime.split(":")[0];
      let SminTime = startTime.split(":")[1];
      let Ehour = endTime.split(":")[0];
      let EminTime = endTime.split(":")[1];
      $(".improveTimeTable").scrollLeft(0);
      let td_left =
        $(`[today-hours='${Shour}']`).offset().left -
        $(".improveTimeTable").offset().left;
      $(".improveTimeTable").scrollLeft(
        td_left - $(".improveTimeTable").outerWidth() / 2 + this.tdWidth * 2
      );

      let start_left =
        $(`[today-hours='${Shour}']`)[0].offsetLeft - this.nowBoxLeft;
      //先求出小时的left然后根据分钟计算比例
      this.dropInfo.left =
        start_left + parseFloat(SminTime) * (this.tdWidth / 60);

      let end_left =
        $(`[today-hours='${Ehour}']`)[0].offsetLeft - this.nowBoxLeft; //找到结束时间的div并且减去开始left得到宽度
      this.dropInfo.width =
        end_left +
        parseFloat(EminTime) * (this.tdWidth / 60) -
        this.dropInfo.left;
      //计算出颜色
      if (this.currStatus == null || this.isMeetRoomAudit) {
        this.dropInfo.backgroundColor =
          this.canAudit == "0"
            ? "rgba(3, 157, 231, 0.7)"
            : "rgba(255, 198, 2, 0.7)";
      } else {
        if (this.currStatus == 0 || this.currStatus == 5) {
          this.dropInfo.backgroundColor = "rgba(255, 198, 2,.7)";
        } else if (this.currStatus == 1 || this.currStatus == 2) {
          this.dropInfo.backgroundColor = "rgba(3,157,231,.7)";
        } else if (this.currStatus == 3) {
          this.dropInfo.backgroundColor = "rgb(6, 170, 47,.7)";
        } else if (this.currStatus == 4) {
          this.dropInfo.backgroundColor = "rgba(180,180,180,.7)";
        }
      }
      // 解决修改时间后不能改变大小的问题
      this.isShowResize = false;
      setTimeout(()=> {
        this.isShowResize = true;
      }, 100)
    },
    //根据left和width去计算时间
    computedTime(newRect) {
      this.getTodayLeft();
      this.judgeOver(newRect);
      /**
       * closest 函数根据一个数 找到这个数组中离得最近的并大于他的数值索引，比如传进去(1,[2,3]),返回的是3的索引
       */
      let [self, left] = [this, newRect.left + this.nowBoxLeft];
      let Lindex = util.closest(self.TodayLeft, left); //找到左边拖动div 的index；
      let rightLeft = newRect.left + newRect.width + this.nowBoxLeft; //右边距离左边的距离
      let Rindex = util.closest(self.TodayLeft, rightLeft); //找到右边div的 index
      //计算开始时间，找到left所在的td,并其绑定的today-hours就是当前的时间，然后根据这个当前时间的div求出分钟
      let startTime = $(".todayTableTd")
        .eq(Lindex)
        .attr("today-hours");
      //比例
      let startMin = Math.abs(self.TodayLeft[Lindex] - left)/this.tdWidth * 60;
      startMin = parseInt(startMin)

      if(startMin > 59) {
        startTime++
        startMin = 0
      }

      startMin = startMin > 10 ? startMin : "0" + startMin;
      let openTime = startTime + ":" + startMin; //得到开始时间
      //计算结束时间
      let endTime = $(".todayTableTd")
        .eq(Rindex)
        .attr("today-hours");
      let endMin = Math.floor(
        Math.abs((self.TodayLeft[Rindex] - rightLeft)/this.tdWidth * 60)
      );

      if(endMin > 59) {
        endTime++
        endMin = 0
      }
      endMin = endMin > 10 ? endMin : "0" + endMin;

      let closeTime = endTime + ":" + endMin;
      if (closeTime == "24:00") closeTime = "23:59"; //得到结束时间

      this.$emit("changeTime", [openTime, closeTime]);
    },
    onDragStop(newRect) {
      this.computedTime(newRect);
      this.$emit("editTime"); //告诉父组件重新请求冲突接口
    },
    onResizeStop(newRect) {
      this.computedTime(newRect);
      this.$emit("editTime"); //告诉父组件重新请求冲突接口
    },
    //判断超出滚动
    judgeOver(newRect) {
      if (
        newRect.left !== this.dropInfo.left &&
        newRect.width !== this.dropInfo.width
      ) {
        if ($(".vdr").position().left <= 2) {
          this.isTishi = true;
        } else {
          this.isTishi = false;
        }

        if ($(".improveTimeTable").offset().left > $(".vdr").offset().left) {
          let SCLeft = $(".improveTimeTable").scrollLeft();
          $(".improveTimeTable").scrollLeft(SCLeft - 20);
        }
      } else if (
        newRect.left < this.dropInfo.left &&
        newRect.width === this.dropInfo.width
      ) {
        if ($(".vdr").position().left <= 2) {
          this.isTishi = true;
        } else {
          this.isTishi = false;
        }

        if ($(".improveTimeTable").offset().left > $(".vdr").offset().left) {
          let SCLeft = $(".improveTimeTable").scrollLeft();
          $(".improveTimeTable").scrollLeft(SCLeft - 20);
        }
      } else if (
        newRect.left === this.dropInfo.left &&
        newRect.width !== this.dropInfo.width
      ) {
        this.isTishi = false;
        let imRight =
          $(document.body).outerWidth() -
          $(".improveTimeTable").offset().left -
          $(".improveTimeTable").outerWidth();
        let vdrRight =
          $(document.body).outerWidth() -
          $(".vdr").offset().left -
          $(".vdr").outerWidth();
        if (vdrRight < imRight) {
          let SCLeft = $(".improveTimeTable").scrollLeft();
          $(".improveTimeTable").scrollLeft(SCLeft + 20);
        }
      } else if (
        newRect.left > this.dropInfo.left &&
        newRect.width === this.dropInfo.width
      ) {
        this.isTishi = false;
        let imRight =
          $(document.body).outerWidth() -
          $(".improveTimeTable").offset().left -
          $(".improveTimeTable").outerWidth();
        let vdrRight =
          $(document.body).outerWidth() -
          $(".vdr").offset().left -
          $(".vdr").outerWidth();
        if (vdrRight < imRight) {
          let SCLeft = $(".improveTimeTable").scrollLeft();
          $(".improveTimeTable").scrollLeft(SCLeft + 20);
        }
      }
    },
    //获取到所有今天的td的left值 并一会拿来和拖拽时间比较
    getTodayLeft() {
      let self = this;
      self.TodayLeft = [];
      $.each($(".todayTableTd"), function(index, item) {
        self.TodayLeft.push(item.offsetLeft);
      });
    },
    getTimeDiv(arr) {
      let enums = JSON.parse(sessionStorage.getItem("emums"))
      arr.map(item => {

        item.color =
          item.status == enums.meetingStatus.canceled ||
          item.status == enums.meetingStatus.ended ||
          item.status == enums.meetingStatus.disable ||
          item.status == enums.meetingStatus.enabled
            ? "rgba(180,180,180,.7)"
            : item.status == enums.meetingStatus.progress
            ? "rgba(3,157,231,.7)"
            : item.status == enums.meetingStatus.notStarted
            ? "rgb(6, 170, 47,.7)"
            : item.status == enums.meetingStatus.SHZ
            ? "rgba(255, 198, 2,.7)"
            : "";
        
        let STime = item.openTime.split(" ")[1];
        let [Shour, Smin] = [STime.split(":")[0], STime.split(":")[1]];
        let start_left = $(`[today-hours='${Shour}']`)[0].offsetLeft;
        item.left = start_left + parseFloat(Smin) * (this.tdWidth / 60);
        let ETime = item.closeTime.split(" ")[1];
        let [Ehour, Emin] = [ETime.split(":")[0], ETime.split(":")[1]];
        let end_left = $(`[today-hours='${Ehour}']`)[0].offsetLeft; //找到结束时间的div并且减去开始left得到宽度
        item.width =
          end_left + parseFloat(Emin) * (this.tdWidth / 60) - item.left;
        //计算两个时间差 得出div的宽，并根据宽去赋值
        if (util.diffTime(STime, ETime) >= 90) {
          item.meetTime = STime + "-" + ETime;
          item.meetName = item.name;
        } else if (
          util.diffTime(STime, ETime) >= 60 &&
          util.diffTime(STime, ETime) < 90
        ) {
          item.meetTime = STime + "-" + ETime;
          item.meetName = "";
        } else if (util.diffTime(STime, ETime) <= 30) {
          item.meetTime = "";
          item.meetName = "";
        }
      });
    },
    setMeetData(arr) {
      // this.yesterdayData = arr.filter(item => {
      //   return item.type == "beforeDay";
      // });
      // if (this.yesterdayData.length > 0) {
      //   this.getTimeDiv(this.yesterdayData);
      // }
      // this.todayDayData = arr.filter(item => {
      //   return item.type == "nowDay";
      // });
      this.todayDayData = arr
      if (this.todayDayData.length > 0) {
        this.getTimeDiv(this.todayDayData);
      }
      // this.tomorrowData = arr.filter(item => {
      //   return item.type == "lastDay";
      // });
      // if (this.tomorrowData.length > 0) {
      //   this.getTimeDiv(this.tomorrowData);
      // }
    },
    getNowData() {
      let [hour, min] = [this.nowData.getHours(), this.nowData.getMinutes()];
      hour = hour < 10 ? "0" + hour : "" + hour;
      //根据当前时间小时分钟找到当前时间td中的定位，并加入样式
      $(`[today-hours='${hour}']`)
        .html("")
        .html(
          `<div class="isBeforeTime"
           style="height:100%;width:${min * (this.tdWidth / 60)}px;background:#f3f3f3;z-index:6;">
           <div style="float:right;height:98px;width:1px;background:red;"></div>
           </div>`
        );
      let mins = min < 10 ? "0" + min : "" + min;
      let index = $(`[today-hours='${hour}']`).index();
      //如果不是添加 就不要限制时间了
      if (!this.isAdd) {
        this.nowBoxLeft = 0;
        return;
      }
      let td_left = $(".todayTableTd")[index].offsetLeft + min * (this.tdWidth / 60);
      this.nowBoxLeft = td_left;
      this.nowHours = hour + ":" + mins;
    },
    //得到两小时后 如果两个小时后超过24点 默认变成23:59
    getTowAfter(time) {
      let hour = time.split(":")[0];
      hour = parseFloat(hour) + 2;
      if (hour > 23) {
        return "23:59";
      } else {
        hour = hour < 10 ? "0" + hour : hour + "";
        return hour + ":" + time.split(":")[1];
      }
    }
  },
  watch: {
    occData: {
      deep: true,
      handler(val) {
        // if (!this.isOnlyClash) {
        //   this.findTime(this.occData);
        // }
        var that=this;
        setTimeout(function(){
          that.findTime(that.occData);
        },300)

        // this.$emit("editTime"); //告诉父组件重新请求冲突接口
      }
    },
    meetingData: {
      deep: true,
      handler(val) {
        // if (!this.isOnlyClash) {
        //   this.setMeetData(val);
        // }
        this.setMeetData(val);
      }
    },
    isTishi(val) {
      let timer = "";
      if (val) {
        timer = setTimeout(() => {
          this.isTishi = false;
        }, 5000);
      } else {
        clearTimeout(timer);
      }
    }
  },
  mounted() {
    if (!this.isOnlyClash) {
      this.$store.commit("initCanAudit");
      this.$nextTick(() => {
        this.getTimeArr();
        let self = this;
        $(".improveTimeTable")[0].onwheel = function(event) {
          event.preventDefault();
          //设置鼠标滚轮滚动时屏幕滚动条的移动步长
          if (self.isEdit) {
            var step = 30;
            if (event.deltaY < 0) {
              //向上滚动鼠标滚轮，屏幕滚动条左移
              this.scrollLeft -= step;
            } else {
              //向下滚动鼠标滚轮，屏幕滚动条右移
              this.scrollLeft += step;
            }
          }
        };
      });
    }
    // 处理窗口大小改变
    var that=this;
    $(window).off("resize").resize(function() {
      setTimeout(function(){
        that.findTime(that.occData);
      },300)
    })
  },
  // 页面销毁前  清除页面的窗口大小改变
  beforeDestroy(){
    $(window).off("resize").resize();
  }
};
</script>
<style lang="less" scoped>
@import url("./index.less");
</style>
