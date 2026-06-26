<template>
  <div id="calendar"></div>
</template>
<script>
import $ from "jquery";
import { mapMutations } from "vuex";
import { setTimeout } from "timers";
import util from "@/libs/util";

export default {
  data () {
    return {
      isBind: true,//避免每次表格重新加载jq方法给标签重复绑事件
    }
  },
  props: {
    rtype: {
      type: Number,
      default: 0
    },
    meetingTemplateJson: {
      type: Object,
      default: () => {
        return {}
      },
    },
    resources: {
      type: Array,
      default: () => [],
    },
    events: {
      type: Array,
      default: () => [],
    },
    contentHeight: {
      type: Number,
      default: 700,
    },
    isWeekSk: {
      type: Boolean,
    },
    roomIds: {
      type: String || Number,
    },
    weekCanAudit: {},
    //需要跳转的show页面 默认是会议预约的页面
    showPageName: {
      type: String,
      default: "addMeeting",
    },
    //编辑跳转的页面
    editPageName: {
      type: String,
      default: "wizard-template",
    },
  },
  computed: {
    isWeek () {
      return this.$store.state.app.isWeek;
    },
  },
  methods: {
    ...mapMutations([
      "changeShowLoading",
      "changeisWeek",
      "changeCalendarData",
    ]),
    changeTimeType (time) {
      if (time.indexOf("年") >= 0) {
        let time1 = sessionStorage
          .getItem("selectNow")
          .replace(/(年|月)/g, "-")
          .replace(/(日)/g, "");
        let time2 = time1.split("-");
        let time3 = time2.map((item) => {
          if (parseInt(item) < 10) {
            return "0" + item;
          } else {
            return item;
          }
        });
        return time3.join("-").substring(0, 10);
      } else {
        return time;
      }
    },
    initCalendar (reTime) {
      let nowTime = new Date().format("hh:00:ss");
      let nowDays = new Date().format("yyyy-MM-dd");

      //默认标题
      let nowTitle =
        !sessionStorage.getItem("selectNow") ||
          sessionStorage.getItem("selectNow") == null ||
          sessionStorage.getItem("selectNow") == ""
          ? nowDays
          : this.changeTimeType(sessionStorage.getItem("selectNow"));

      if (reTime && reTime.indexOf('NaN') < 0) {
        nowTitle = reTime
      }
      let calendarEl = document.getElementById("calendar");
      let that = this;
      //设置默认视图
      // let defaultView = that.isWeekSk;
      calendarEl.innerHTML = "";
      this.calendar = new FullCalendar.Calendar(calendarEl, {
        editable: false,
        schedulerLicenseKey: "GPL-My-Project-Is-Open-Source",
        contentHeight: this.contentHeight,
        plugins: ["interaction", "dayGrid", "timeGrid", "resourceTimeline"],
        locale: "zh-cn",
        defaultDate: nowTitle,
        scrollTime: nowTime, // undo default 6am scrollTime
        aspectRatio: 1.8,
        eventLimit: true,
        // minTime: "08:00:00",
        maxTime: "23:59:59",
        allDaySlot: false,
        timeFormat: "HH:mm",
        axisFormat: "H:mm",
        slotDuration: "00:30:00",
        // slotLabelFormat:"H:mm",
        slotLabelFormat: [
          {
            hour: "2-digit",
            minute: "2-digit",
            omitZeroMinute: false,
            meridiem: false,
            omitCommas: false,
            hour12: false,
          },
        ],
        eventTimeFormat: {
          hour: '2-digit',
          minute: '2-digit',
          meridiem: false,
          hour12: false

        },
        header: {
          left: "today",
          center: "prev,title,next",
          right: "resourceTimelineDay,timeGridWeek"
        },
        defaultView: that.isWeekSk ? "timeGridWeek" : "resourceTimelineDay",
        views: {
          resourceTimelineThreeDays: {
            type: "resourceTimeline",
            duration: { days: 3 },
            buttonText: "3 days",
          },
        },
        resourceAreaWidth: "180px",
        // slotWidth:50,
        // resourceLabelText: "会议室",
        resources: that.resources,
        nowIndicator: true,
        resourceColumns: [
          {
            labelText: "会议室列表",
            render: function (resource, el) {
              let showText = resource.id
              showText = showText.replace('(', '（')
              showText = showText.replace(')', '）')
              $(el).children('.fc-cell-text').text(showText)
              $(el).attr({ title: showText+"【点击跳转周视图】"});
              $(el).css({
                "cursor": "pointer",
                "color": "#039CE6",
                "line-height":"24px",
                "font-size":"12px"
              });
              $(el).click(function () {
                $(".fc-timeGridWeek-button").click();
                that.$emit(
                  "setBoardId",
                  resource.extendedProps.roomNo,
                  resource.extendedProps.roomName
                );
              });
            },
          },
        ],

        //触摸时间
        longPressDelay: 100,
        eventLongPressDelay: 100,
        selectLongPressDelay: 100,
        events: this.events,
        selectHelper: true,
        selectable: true,
        selectMirror: true,
        selectAllow: (obj) => {
          //当前会议室是否需要审核
          let canAudit =
            typeof obj.resource != "undefined"
              ? obj.resource._resource.extendedProps.canAudit
              : this.weekCanAudit;

          this.$store.commit("changeCanAudit", canAudit);
          if (canAudit == 0) {
            this.$nextTick(() => {
              $(".fc-highlight").css("background", "rgba(3, 157, 231, 0.7)");
              $(".fc-mirror").css("background", "rgba(3, 157, 231, 0.7)");
            });
          } else {
            this.$nextTick(() => {
              $(".fc-highlight").css("background", "rgba(255, 198, 2, 0.7)");
              $(".fc-mirror").css("background", "rgba(255, 198, 2, 0.7)");
            });
          }
          window.SelectObj = obj;
          var now = new Date();
          var time = obj.start.getTime() + 1000 * 60 * 30;

          if (time < new Date().getTime()) {
            this.$Message.destroy();
            this.$Message.warning("不能早于现在的时间");
            return false;
          }
          var startCon=obj.startStr.split("T")[0]+"T00:00:00"
          var endTime=new Date(startCon).getTime() + 24*60*60*1000 ;

          if(new Date(obj.end).getTime()>endTime){
            this.$Message.destroy();
            this.$Message.warning("选择时间段不能跨天！");
            return false;
          }

          return true;
        },
        agendaEventMinHeight: 100,
        select: (obj, b, c, d) => {
          let startT = new Date(obj.start).format("yyyy-MM-dd hh:mm:ss"); //开始时间
          let endT = new Date(obj.end).format("yyyy-MM-dd hh:mm:ss"); //结束时间
          let roomNo = "";
          let roomId = "";
          if (that.isWeekSk) {
            let roomData = that.resources.find(
              (item) => item.roomNo == that.roomIds
            );
            roomNo = roomData.roomNo;
            roomId = roomData.roomId;
          } else {
            roomNo = obj.resource._resource.extendedProps.roomNo; // 会议室编号
            roomId = obj.resource._resource.extendedProps.roomId; // 会议室id
          }

          let todayTime = new Date(new Date(), "yyyy-MM-dd hh:mm:ss");
          // 添加默认普通会议修改的公共变量
          let newobj = that.$store.state.app
          newobj.navigationMeetingId = ''
          newobj.meetingRoomNo = roomNo
          //结束
          let routerQuery = {};
          let routerName = this.showPageName;
          let thisRType = obj.view.type == "resourceTimelineDay" ? obj.resource._resource.extendedProps.rType : that.rtype
          if (thisRType == 1) {//直接进入会议信息页
            routerName = 'wizard-template';
            let goBackUrl = this.$route.name
            let idObj = obj.view.type == "resourceTimelineDay" ? obj.resource._resource.extendedProps.meetingTemplateJson : this.meetingTemplateJson
            routerQuery = {
              templateMeetingId: idObj.templateMeetingId,// 模板会议id
              navigationId: idObj.navigationId,// 导航id
              meetingTemplateId: idObj.meetingTemplateId,//会议模板id
              startTime: startT,
              endTime: endT,
              add: true,
              rType: 1,
              roomId: roomId,
              goBackUrl,
              roomNo: roomNo,
              roomName: obj.view.type == "resourceTimelineDay" ? obj.resource._resource.extendedProps.roomName : this.meetingTemplateJson.roomName,
            };
            //修改当前操作的会议室
            that.$misc.editCurrBoardRoom(that, roomId, roomNo, (res) => {
              if (res.code == 0) {
                this.$router.push({
                  name: routerName,
                  query: routerQuery,
                });
                that.$store.commit("setMeetingRoomId", res.data.pkid);
                that.$store.commit("setMeetingRoomNo", res.data.roomNo);
                //重新获取websocket地址
                that.$misc.getSocketInfo(that, res => {
                  if (res.code == 0) {
                    that.$store.commit("setServicePath", { address: res.data.wAddress, vm: that });
                  }
                  else {
                    // that.$store.commit("setServicePath", "") ;
                    that.$store.commit("setServicePath", { address: "", vm: that });
                  }
                  that.$store.commit("toggleReload", {
                    vm: that, fn: () => {
                      //如果是在终端切换会议室 也要刷新数据，强制将id改为0
                      if (that.$route.query.id) {
                        that.$route.query.id = 0;
                      }
                    }
                  });
                });
              }
              else {
                console.error("修改当前会议室失败");
              }
            });
          } else {
            routerQuery = {
              startTime: startT,
              endTime: endT,
              isEdit: true,
              add: true,
              roomNo: roomNo,
              roomId: roomId,
            };
            this.$router.push({
              name: routerName,
              query: routerQuery,
            });
          }

          // if (obj.view.type == "resourceTimelineDay") {
          //   if (obj.resource._resource.extendedProps.rType==1) {//是否普通会议室
          //     routerName ='wizard-template';
          //     let idObj=obj.resource._resource.extendedProps.meetingTemplateJson
          //     routerQuery = {
          //       rType:1,
          //       templateMeetingId: idObj.templateMeetingId,// 模板会议id
          //       navigationId: idObj.navigationId,// 导航id
          //       meetingTemplateId: idObj.meetingTemplateId,//会议模板id
          //       startTime: startT,
          //       endTime: endT,
          //       add: true,
          //       roomNo: roomNo,
          //     };
          //   } else {
          //     routerName =this.showPageName;
          //     routerQuery = {
          //       startTime: startT,
          //       endTime: endT,
          //       isEdit: true,
          //       add: true,
          //       roomNo: roomNo,
          //       roomId: roomId,
          //     };
          //   }
          // } else {
          //   if(this.rtype==1){//是否普通会议室
          //     routerName ='wizard-template';
          //     routerQuery = {
          //       templateMeetingId: this.meetingTemplateJson.templateMeetingId,// 模板会议id
          //       navigationId: this.meetingTemplateJson.navigationId,// 导航id
          //       meetingTemplateId: this.meetingTemplateJson.meetingTemplateId,//会议模板id
          //       startTime: startT,
          //       endTime: endT,
          //       add: true,
          //       rType:this.rtype,
          //       roomId: roomId,
          //       roomNo: roomNo,
          //     };
          //   }else{
          //     routerQuery = {
          //       startTime: startT,
          //       endTime: endT,
          //       isEdit: true,
          //       add: true,
          //       roomNo: roomNo,
          //       roomId: roomId,
          //     };
          //   }
          // }

        },
        // 会触发时间切换事件
        datesRender: (views) => {
          //保存排期表当前选中的时间，后退到排期表自动是当前日期。
          if (views.view.type == "timeGridWeek") {
            sessionStorage.setItem(
              "selectNow",
              new Date(nowDays).format("yyyy年M月d日")
            );
          } else {
            sessionStorage.setItem("selectNow", views.view.title);
          }
        },
        //修改视图  周日转换
        viewSkeletonRender: (views) => {
          this.$nextTick(() => {
            if (this.isWeekSk == true && views.view.type != "timeGridWeek") {
              $('.fc-center').hide()
              setTimeout(() => {
                $('.fc-center').show()
                $(".fc-today-button").click()
              }, 500)
            }
          })
          this.$emit("setWeekSK",
            views.view.type == "timeGridWeek" ? true : false
          );


        },
        droppable: true,
        //修改event div位置 拖拽
        eventDrop: (info) => {
          let { event, newResource, el, jsEvent } = info;
          let openTime = new Date(event.start).format("yyyy-MM-dd hh:mm");
          let closeTime = new Date(event.end).format("yyyy-MM-dd hh:mm");
          let canAudit =
            newResource == null
              ? info.event.extendedProps.canAudit
              : newResource.extendedProps.canAudit;
          let [newResourceId, newResourceName] = [
            newResource == null ? "" : newResource.id.split("-")[1],
            newResource == null ? "" : newResource.title,
          ];

          if (
            !util.deteInterval(openTime.split(" ")[0], closeTime.split(" ")[0])
          ) {
            this.$Message.destroy();
            this.$Message.error({
              content: "会议不能跨天,请重新选择",
              duration: 3,
            });
            info.revert();
            return;
          }
          this.$store.commit("changeCanAudit", canAudit);
          // this.$Modal.confirm({
          //   title: "修改会议",
          //   content: "您确定要修改当前会议吗？修改后将重新发起审核。",
          //   onOk: () => {
          //     let meetId = event.id;
          //     this.changeMeetOrder(
          //       meetId,
          //       openTime,
          //       closeTime,

          //     );
          //     that.$emit("getMeetRoom",false)
          //   },
          //   onCancel: () => {
          //     info.revert();
          //   }
          // });
          this.$router.push({
            name: this.showPageName,
            query: {
              id: event.id,
              isEdit: true,
              openTime,
              closeTime,
              meetRoomId: newResourceId,
              newResourceName,
            }, //可编辑
          });
        },
        //修改event div大小伸缩
        eventResize: (info) => {
          let { endDelta, event } = info;
          if (endDelta.days >= 1) {
            this.$Message.destroy();
            this.$Message.error({
              content: "会议不能跨天,请重新选择",
              duration: 3,
            });
            info.revert();
          } else {
            this.$store.commit(
              "changeCanAudit",
              info.event.extendedProps.canAudit
            );
            let meetId = event.id;
            let openTime = new Date(event.start).format("yyyy-MM-dd hh:mm");
            let closeTime = new Date(event.end).format("yyyy-MM-dd hh:mm");
            this.$router.push({
              name: this.showPageName,
              query: { id: event.id, isEdit: true, openTime, closeTime }, //可编辑
            });
            // this.$Modal.confirm({
            //   title: "修改会议",
            //   content: "您确定要修改当前会议吗？修改后将重新发起审核。",
            //   onOk: () => {
            //     let meetId = event.id;
            //     let openTime = new Date(event.start).format("yyyy-MM-dd hh:mm");
            //     let closeTime = new Date(event.end).format("yyyy-MM-dd hh:mm");
            //     this.changeMeetOrder(meetId, openTime, closeTime);
            //   },
            //   onCancel: () => {
            //     info.revert();
            //   }
            // });
          }
        },
        dragRevertDuration: 500,
        // eventOverlap: false,
        eventClick: (calEvent, b) => {
          const { event } = calEvent;
          let canAudit = event.extendedProps.canAudit;
          let meetingStatus = event.extendedProps.meetingStatus;
          let appointStatus = event.extendedProps.appointStatus;
          let creatorId = event.extendedProps.creatorId;
          let originatorId = event.extendedProps.originatorId;
          let meetingTempId = event.extendedProps.meetingTempId;
          let navigationId = event.extendedProps.navigationId;
          this.$store.commit("changeCanAudit", canAudit);
          let userId = sessionStorage.getItem("setUserId");
          let emums = JSON.parse(sessionStorage.getItem("emums"));
          // let thisUrl = window.Location.href
          let goBackUrl = this.$route.name

          // console.log(emums, "emums");
          if (
            event.classNames[0] == "isMe" &&
            event.classNames[1] == "isEdit" &&
            (creatorId == userId || originatorId == userId) &&
            (meetingStatus == emums.meetingStatus.notStarted ||
              meetingStatus == emums.meetingStatus.canceled ||
              meetingStatus == emums.meetingStatus.enabled)
          ) {
            //进入编辑页
            this.$router.push({
              name: this.editPageName,
              query: {
                meetingId: event.extendedProps.meetingId,
                templateMeetingId: meetingTempId,
                navigationId: navigationId,
                isEdit: true,
                rType: event.extendedProps.rType,
                roomName: event.extendedProps.roomName,
                goBackUrl

              }, //可编辑
            });
          } else {
            this.$Message.warning("该会议不能编辑");
            // this.$router.push({
            //   name: this.editPageName,
            //   query: { meetingId: event.extendedProps.meetingId, meetingTemplateId: event.extendedProps.meetingTempId, isEdit: false, noEdit: true } //不可编辑
            // });
          }
        },
        eventRender: (calEvent) => {
          const { event, el } = calEvent;
          this.$nextTick(() => {
            let width = $(el).outerWidth();
            if (event.classNames[0] == "isMe") {
              let template = ``;
              if (
                event.extendedProps.meetingStatus !== 3 &&
                event.extendedProps.meetingStatus !== 4 &&
                event.extendedProps.meetingStatus !== 0
              ) {
                if (width >= 50) {
                  template = `
                  <div class="meEvent" title="${event.title}">
                    <span>${event.title}</span>
                  </div>`;
                } else if (width < 50 && width >= 20) {
                  template = `
                  <div class="meEvent" title="${event.title}">
                    <span class="meEventTxt">${event.title}</span>
                  </div>`;
                } else {
                  template = `<div class="meEvent" title="${event.title}"></div>`;
                }
              } else {
                if (width >= 50) {
                  template = `
                  <div class="meEvent" title="${event.title}">
                    <span>${event.title}</span>
                  </div>`;
                } else if (width < 50 && width >= 20) {
                  template = `
                  <div class="meEvent" title="${event.title}">
                    <span class="meEventTxt">${event.title}</span>
                  </div>`;
                } else {
                  template = `<div class="meEvent" title="${event.title}"></div>`;
                }
              }
              $(el).find(".fc-content").find(".fc-title").html(template);
            } else {
              let template = ``;
              if (width >= 50) {
                template = `
                  <div class="meEvent" title="${ event.title }">
                  <span>${ event.title }</span>
                  </div>`;
              } else if (width < 50 && width >= 20) {
                template = `
                  <div class="meEvent" title="${ event.title }">
                  </div>`;
              } else {
                template = ` <div class="meEvent" title="${ event.title }"></div>`;
              }
              $(el).find(".fc-content").find(".fc-title").html(template);
            }
          });
        },
        validRange: {
          // start: "2019-04-28"
        },
      });

      // 问题方法
      this.calendar.render();
      let btnThis=this
      // 绑定头部按钮事件
      $(".fc-prev-button,.fc-next-button,.fc-today-button").click((e) => {

        //解决左右切换按钮在点击时不请求数据
        var weekDayOpen; //状态为周时的开始时间

        if (that.isWeekSk) {

          let weekEndData = $(".fc-center:not(.custom-center)").find("h2").text();
          let weekYear = weekEndData.split('年')[0]
          let weekDay = weekEndData.split('年')
          let newMMDD=""
          let isspanYear=weekDay[1].split('月')
          if(e.target.innerText == "今天"){ //处理在选周时点击今天事件变成从当前天开始
            weekDayOpen=weekEndData.split('日')[0]
            weekDayOpen=weekDayOpen.replace('年', '-')
            weekDayOpen=weekDayOpen.replace('月', '-')
          }
          if(weekDay[1].length>12 && isspanYear.length<3){
            let spanYMD=weekEndData.split(' – ')[1]
            let spanYear=spanYMD.split('年')[0].trim()
            let spanMonth=spanYMD.split('年')[1].split('月')[0]
            let spanDay=spanYMD.split('年')[1].split('月')[1].split('日')[0]
            spanMonth=Number(spanMonth)<10?'0'+spanMonth:spanMonth
            spanDay=Number(spanDay)<10?'0'+spanDay:spanDay

            this.$emit("dateChange",
              weekDayOpen?weekDayOpen:this.calendar.getDate(),
              spanYear + '-' + spanMonth + '-' + spanDay);
          }else{
            weekDay = weekDay[1].split(' – ')
            weekDay = weekDay[1].replace('月', '-')
            weekDay = weekDay.replace('日', '')
            newMMDD = weekDay.split('-')
            if (newMMDD.length > 1) {
              if (Number(newMMDD[0]) < 10) newMMDD[0] = '0' + newMMDD[0]
              if (Number(newMMDD[1]) < 10) newMMDD[1] = '0' + newMMDD[1]
              this.$emit("dateChange", weekDayOpen?weekDayOpen:btnThis.calendar.getDate(), weekYear + '-' + newMMDD[0] + '-' + newMMDD[1]);
            } else {
              let whenMM = weekEndData.split('年')[1]
              whenMM = whenMM.split('月')
              if (Number(newMMDD[0]) < 10) newMMDD[0] = '0' + newMMDD[0]
              if (Number(whenMM[0]) < 10) whenMM[0] = '0' + whenMM[0]
              this.$emit("dateChange", weekDayOpen?weekDayOpen:btnThis.calendar.getDate(), weekYear + '-' + whenMM[0] + '-' + newMMDD[0])
            }
          }


        } else {
          setTimeout(() => {
            that.$emit("dateChange", this.calendar.getDate());
          }, 500)
        }
      });
      //
      this.$emit(
        "changeText",
        $(".fc-center:not(.custom-center)").find("h2").text()
      );
      this.changeShowLoading({ status: false, text: "正在加载数据..." });
    },
    /**
     * 刷新数据
     */
    refetchView () {
      this.calendar.refetchEvents();
      // this.calendar.refetch();
    },

    /**
     * 拖动和调整大小请求接口
     */
    changeMeetOrder (id, openTime, closeTime, boardroomId = null) {
      this.$post("/admin/meetingOrder/dragMeeting", {
        id,
        boardroomId,
        openTime,
        closeTime,
      })
        .then((res) => {
          if (res.data.code == 100) {
            this.$Message.success("修改会议成功");
          } else {
            this.$Message.destroy();
            this.$Message.warning(res.data.msg);
          }
        })
        .catch((err) => {
          console.log("连接服务器失败");
        });
    },
  },
  created () {
    console.log(this.resources, "this.resources");
  },
  // watch: {
  //   events(val) {
  //     // document.addEventListener("DOMContentLoaded", function() {
  //     this.initCalendar();
  //     // });
  //   },
  // },
};
</script>
<style lang="less">
.fc-content {
  height: 100%;
  /*预约会议的会议室表头 */
  // margin:3px;
  // box-sizing: border-box;
}
// .isMe {
.meEvent {
  // display: flex;
  // align-items: center;
  height: 34px;
  i {
    font-size: 14px;
    margin-right: 5px;
    vertical-align: text-top;
  }
  span {
    font-size: 12px;
    word-break: normal;
    width: 98%;
    height: 100%;
    display: block;
    white-space: pre-wrap;
    word-wrap: break-word;
    overflow: hidden;
  }

  // }
}
.isMe {
  .meEvent {
    span {
      // width: 80%;
    }
  }
}
.fc-left {
  width: 20%;
  text-align: left;
}
.fc-center {
  width: 60%;
  text-align: center;
}
.fc-right {
  width: 20%;
  text-align: right;
}
.meEventTxt {
  word-break: break-all;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>


