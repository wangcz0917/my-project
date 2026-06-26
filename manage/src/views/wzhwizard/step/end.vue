<template>
  <div class="step-div">
    <div class="step-header-con" style="height: 0 !important">

    </div>
    <div class="wizardMain">
      <!-- 会议详情 -->
      <meetingDetail
        class="detail"
        :stepList="stepList"
        :meetingData="detailData"
        :voteData="voteData?voteData:[]"
        :meetingTemplateId="$route.query.meetingTemplateId+''"
        :meetingId="meetingId+''"
        @getTopicUser="getTopicUser"/>

      <div class="wizardBottom">
        <Button @click="handleSubmit('prev')" type="primary">上一步</Button>
        <Button @click="gotoEnd" :loading="isLoading" style="float: right" type="primary">完成</Button>
      </div>
      <Modal
        :mask-closable="false"
        v-model="morPathModal"
        title="选择跳转"
        width="460"
        class="morPathModal"
        :footer-hide="true"
        :closable="false"
      >
        <Row>
          <Col
            span="12"
            v-for="item in morPathData"
            :key="item.text"
            style="text-align: center"
          >
            <template v-if="item.disabled">
              <Poptip
                content="该会议不在当前会议室创建，无法跳转中控"
                placement="top"
                trigger="hover"
                :transfer="true"
              >
                <div
                  :class="
                    item.disabled ? 'disabledHomeModalCard' : 'homeModalCard'
                  "
                >
                  <Icon :type="item.icon" size="25"></Icon>
                  <p>{{ item.text }}</p>
                </div>
              </Poptip>
            </template>

            <template v-else>
              <div class="homeModalCard" @click="morPathJumps(item.id)">
                <Icon :type="item.icon" size="25"></Icon>
                <p>{{ item.text }}</p>
              </div>
            </template>
          </Col>
        </Row>
      </Modal>
    </div>
  </div>
</template>

<script>
import "swiper/dist/css/swiper.css";
import { swiper, swiperSlide } from "vue-awesome-swiper";
import meetingDetail from "../../../components/detail-modal/index.vue";
export default {
  props: ["stepNum",'stepList'],
  components: {
    meetingDetail,
    swiper,
    swiperSlide,
  },
  data() {
    return {
      userIds:[],     // 参会人员ids
      isDisableBtn:true,
      // 新会议详情数据
      detailData:{},
      voteData:[],
      //
      rooms: [],
      fuzeren: "",
      renyuan: "",
      neirong: "",
      isyiti: true,
      meetingId: "",
      actionUrl: ajaxUrl,
      isEnd: true,
      isLoading:true,
      num: 1,
      topicShow: true,
      lazy: {
        loadPrevNext: true,
      },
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
          clickable: true,
        },
        on: {
          slideChangeTransitionStart: () => {
            this.isEnd = false;
            this.num = this.swiper.activeIndex + 1;
            setTimeout(() => {
              this.isEnd = true;
            }, 10);
          },
          /*   slideChangeTransitionEnd:()=>{
            this.isEnd = true;
          } */
        },
      },
      topicData: [],
      voteData: [],
      morPathModal: false,
      morPathData: [
        { id: 1, text: "会议中控", icon: "android-desktop", disabled: false },
        { id: 2, text: "会议列表", icon: "ios-paper-outline", disabled: false },
      ],
    };
  },
  computed: {
    swiper() {
      return this.$refs.mySwiper.swiper;
    },
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  methods: {

    // 新会议详情数据
    getDetailData() {
      let that=this
      this.$app.post("/navigation/vote/list", { meetingId: this.meetingId })
        .then(res => {
            if (res.data.code == 0) {
                that.voteData = res.data.data;
            } else {
                that.$Message.error(res.data.msg);
            }
      });
      this.$app
        .post("/meeting-appoint/audit/detail", {
          meetingId: this.meetingId
        })
        .then(res => {
          if (res.data.code == 0) {
            that.detailData = res.data.data;

            let userIds = [];

            userIds.push(that.detailData.creator);
            userIds.push(that.detailData.originator);
            
            that.$misc.getUserListLevel(that,userIds,(res)=>{
              res.data.map((item)=>{
                if (item.id == that.detailData.originator) {
                  that.detailData.originatorName += "(" + item.encryptLevelText + ")";
                }

                if (item.id == that.detailData.creator) {
                  that.detailData.createName += "(" + item.encryptLevelText + ")";
                }
              })
            })
          } else {
            this.$Message.error("出现错误")
          }
        })
    },
    //
    changeTopicStatus(name) {
      this.topicShow = name == "0";
    },
    handleSubmit(num) {
      //跳转到指定位置
      let stepTemp = this.$store.state.app.wizardStepNumTemp;
      if (stepTemp > this.stepNum) {
        //事件监听到父级执行
        this.$emit("submitFun", stepTemp);
      } else {
        //事件监听到父级执行
        this.$emit("submitFun", num);
      }
    },
    removeDuplicatesByUserId(arr) {  
      let seen = new Set(); // 用于存储已经见过的userId  
      return arr.filter(item => {  
        if (!seen.has(item.userId)) {  
          seen.add(item.userId); // 如果userId未见过，则添加到Set中，并返回true（保留该对象）  
          return true;  
        }  
        // 如果userId已见过，则不添加到结果数组中，返回false  
        return false;  
      });  
    },
    // 获取参会人员数据
    getTopicUser(data){
      // 是否禁用完成按钮
      this.isLoading = false;
      let users = this.removeDuplicatesByUserId(data);
      this.userIds = [];
      users.map((item)=>{
        this.userIds.push(item.userId);
      })
    },
    gotoEnd() {
      let that = this;
      const clientType = that.$store.state.app.enums.clientType;
      this.isLoading = true
      this.$app
        .post("/navigation/meeting/completeMeeting", {
          meetingId: this.meetingId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$store.commit("setNavigationMeetingId", null);
            this.$store.commit("setMeetingTemplateId", null);
            this.$emit("consummation");
            //预约会议

            if (res.data.data.isAppoint) {
              //我的预约
              this.morPathModal = true;

              // this.$router.push({
              //   name: "my-appoint"
              // });

              //重置预约会议标记
              this.$store.commit("setIsNavigationAppoint", false);
              //   发送系统在线审核消息
              this.$app
                .post("/boardroom/getroominfobyid", {
                  pkid: this.$store.state.app.meetingRoomId,
                })
                .then((res) => {
                  if (res.data.code == 0) {
                    if (res.data.data.userIds != "") {
                      // 向后台发送审批通知命令，带上审批人员集合id数据
                      this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                        "meetingAudit",
                        { userIds: res.data.data.auditUserIds },
                        null,
                        null,
                        null,
                        null,
                        [this.$store.state.app.enums.clientType.SYSTEM],
                        "Allow"
                      );
                    }
                  }
                });
            }
            //非预约会议
            else {
              //根据不同的会议类型跳转到不同的列表
              if (res.data.data.mType == 2) {
                //模板会议
                this.$router.push({
                  name: "meeting-template",
                });
              } else {
                this.morPathModal = true;
              }
              //通知门牌、候会室
              that.$_commSocket.sendTo_Rooms_Meeting_Nodes_Users_Client_Type(
                "meetingReload",
                "",
                that.rooms,
                null,
                null,
                null,
                [clientType.DOORPLATE, clientType.WAIT_ROOM,clientType.WAIT_SCREEN],
                "Allow"
              );

              //通知导览屏
              that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("meetingReload", "", null, null, null, null, [clientType.GUIDE], 'Allow');
              //若会议不需要审核，会议完成后修改议题状态
              this.$app
                .post("/taskTopic/updateTaskTopicStatusByMeetingId", {"meetingId":this.meetingId})
                .then((res) => {
                  if (res.data.code == 0) {
                  } else {
                    this.$Message.error(res.data.msg);
                  }
                });
            }
            this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("refreshData", null , this.rooms, null, null, null,null, 'Allow');

            that.$_commSocket.sendTo_Rooms_Meeting_Nodes_Users_Client_Type("refreshData", "", that.rooms, null, null, null, null, 'Allow');


            this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type("changeMeetingInfo", null, 
              [
                {
                  rooms:this.rooms.join(","),
                  meetings: null,
                  nodes: null,
                  users: this.userIds,
                  clients: [clientType.ELEVATOR,clientType.PAD],
                  type: "Allow"
                },
                {
                  rooms: null,
                  meetings: null,
                  nodes: null,
                  users: null,
                  clients: [clientType.DOORPLATE,clientType.ELEVATOR_BIG_SCREEN,clientType.WAIT_SCREEN],
                  type: "Allow"
                },
              ]
            );
            
          }else {
            this.$Message.error(res.data.msg);
          }
          this.isLoading = false
        });
    },
    getRoomMeeting(meetingId) {
      this.$app
        .post("/roomMeeting/meetingRoomList", { meetingId: meetingId })
        .then((res) => {
          if (res.data.code == 0) {
            this.rooms = [];
            res.data.data.map((item)=>{
              this.rooms.push(item.roomNo);
            })

            if (this.rooms.indexOf(this.$store.state.app.meetingRoomNo) == -1) {
              this.morPathData[0].disabled = true;
            }
          } else {
            this.$Message.info("getMeetingRooms请求失败！");
          }
        });
    },
    morPathJumps(id) {
      if (id == 1) {
        let query = { id: this.meetingId };
        //  会议中控
        this.$router.push({
          name: "control-page",
          query: query,
        });
      } else {
        //普通会议
        this.$router.push({
          name: "meeting-list",
        });
      }
    },
    // 增加默认前屏后屏模板
    addDefaultFrontScreen: function (meetingId) {
      // 查询向导数据
      this.$app
        .post("/navigation/info", {
          navigationId: this.$route.query.navigationId,
          roomNo: this.getMeetingRoomNo
        })
        .then((res) => {
          // 向导集合对象数据
          var navigationSettings = res.data.data.navigationSettings;
          // 向导id集合数据
          var map = navigationSettings.map((obj) => {
            // 返回收集向导的id
            return obj.navigationItemId;
          });
          // 判断向导中是否不存在前后屏向导id为6
          if (map.indexOf(6) === -1) {
            // 不存在则获取默认前后屏数据提交
            this.$app.post("/sreen/all", {}).then((res) => {
              if (res.data.code == 0) {
                // 提交绑定的前后屏数据
                var step = {
                  beforeScreen: "",
                  afterScreen: "",
                  beforeScreenId: "",
                  afterScreenId: "",
                  meetingId: meetingId,
                };
                // 前后屏模板数据
                var data = res.data.data;
                // 前屏数据
                var beforeData = data.filter((item) => {
                  return item.tempType === 1;
                });
                // 后屏数据
                var afterData = data.filter((item) => {
                  return item.tempType === 2;
                });
                // 是否找到前屏默认数据标识
                var isBeforeDefault = false;
                // 是否找到后屏默认数据标识
                var isAfterDefault = false;
                // 循环查找前屏模板数据
                for (let index in beforeData) {
                  let item = beforeData[index];
                  if (item.isDefault === 1) {
                    // 设置找到默认前屏模板数据
                    isBeforeDefault = true;
                    // 绑定默认的前屏数据id
                    step.beforeScreenId = item.pkid;
                    // 退出循环
                    break;
                  }
                }
                // 判断是否没有有默认前屏模板
                if (!isBeforeDefault) {
                  // 没有默认则绑定默认的第一条数据id
                  step.beforeScreenId = beforeData[0].pkid;
                }

                // 循环查找后屏模板数据
                for (let index in afterData) {
                  let item = afterData[index];
                  if (item.isDefault === 1) {
                    // 设置找到默认后屏模板数据
                    isAfterDefault = true;
                    // 绑定默认的后屏数据id
                    step.afterScreenId = item.pkid;
                    // 退出循环
                    break;
                  }
                }
                // 判断是否没有有默认后屏模板
                if (!isBeforeDefault) {
                  // 没有默认则绑定默认的第一条数据id
                  step.afterScreenId = afterData[0].pkid;
                }
                // 提交会议绑定默认前后屏模板数据
                this.$app
                  .post("/navigation/screen/saveScreen", step)
                  .then((res) => {});
              }
            });
          }
        });
    },
  },
  mounted() {
    if (
      this.$store.state.app.navigationMeetingId != null &&
      this.$store.state.app.navigationMeetingId != ""
    ) {
      this.meetingId = this.$store.state.app.navigationMeetingId;
    } else {
      this.meetingId = this.$route.query.meetingId;
    }
    this.getDetailData()
    // 当向导中没有前后屏向导时，增加默认前屏后屏模板
    this.addDefaultFrontScreen(this.meetingId);

    this.getRoomMeeting(this.meetingId);

  },
};
</script>
<style lang="less" scoped>
.circle {
  position: relative;
  top: 1px;
  right: 5px;
  display: inline-block;
  width: 18px;
  height: 18px;
  line-height: 18px;
  text-align: center;
  border-radius: 50%;
  border: 1px solid;
}
.morPathModal .ivu-modal {
  top: 315px;
}
#wizardDiv{
  overflow: auto;
}
.detail{
  height: 99%;
  border:none !important;
  // border-top:1px solid #E5E5E5;
}
// .swiper-button-next{background-image:url("../../../images/right.png");width: 35px;height: 35px;background-size: cover;top:55%;}
/*改变了颜色和加粗的样式*/
// .swiper-button-prev{background-image:url("../../../images/left.png");width: 35px;height: 35px;background-size: cover;top:55%;}



.homeModalCard {
  height: 100px;
  overflow: hidden;
  width: 180px;
  display: inline-block;
  background-color: #f9fafc;
  border: 1px solid #e8eaec;
  border-radius: 4px;
  cursor: pointer;
  text-align: center;
  padding-top: 21px;
  &:hover {
    border: 1px solid #2d8cf0;
  }
  p {
    margin-top: 10px;
  }
}

.disabledHomeModalCard {
  height: 100px;
  overflow: hidden;
  width: 180px;
  display: inline-block;
  background-color: #f7f7f7;
  color: #c5c8ce;
  border: 1px solid #dcdee2;
  border-radius: 4px;
  cursor: not-allowed;
  text-align: center;
  padding-top: 21px;
  p {
    margin-top: 10px;
  }
}
</style>

