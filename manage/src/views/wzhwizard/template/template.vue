

<template>
  <div>
    <!-- <template v-if="multipleUnit=='Multiple' && currentPage=='7'">
        <Select v-model="rooms" style="width:200px" @on-change="changeRoom" placeholder="请选择会议室"	>
            <Option v-for="(item,index) in roomList" :value="item.roomNo" :key="item.roomNo">{{ item.roomName }}</Option>
        </Select>
      </template> -->
    <Row>
      <Card>
        <Steps :current="currentStep - 1"
               class="stepDiv"
               v-if="isSteps">
          <Step v-for="(item,index) in stepList"
                :key="item.navigationItemId"
                :title="item.navigationItemName"
                @click.native="submitNext(index + 1, 'step')"></Step>
        </Steps>

        <div id="wizardDiv">
          <transition>
            <meeting-page @submitFun="submitNext"
                          :isBack="isBack"
                          :is-steps="isSteps"
                          v-if="currentPage=='1'"
                          :step-num="this.currentStep"></meeting-page>
          </transition>

          <transition>
            <!-- <people-page @submitFun="submitNext"
                         v-if="currentPage=='2'"
                         :step-num="this.currentStep"></people-page> -->
            <chooseuser @submitFun="submitNext"
                         v-if="currentPage=='2'"
                         :step-num="this.currentStep"></chooseuser>
          </transition>

          <transition>
            <topic-more-page @submitFun="submitNext"
                             v-if="currentPage=='3'"
                             :isTemplate="isTemplate"
                             :step-num="this.currentStep"></topic-more-page>
          </transition>

          <transition>
            <files-page @submitFun="submitNext"
                        v-if="currentPage=='4'"
                        @windowSize="windowSize"
                        :step-num="this.currentStep"></files-page>
          </transition>

          <transition>
            <vote-page @submitFun="submitNext"
                       v-if="currentPage=='5'"
                       :step-num="this.currentStep"></vote-page>
          </transition>

          <transition>
            <screen-page @submitFun="submitNext"
                         v-if="currentPage=='6'"
                         :step-num="this.currentStep"></screen-page>
          </transition>

          <transition>
            <users-page @submitFun="submitNext"
                        v-if="currentPage=='7'"
                        :step-num="this.currentStep"></users-page>
          </transition>

          <!-- <transition>
          <harmony-page  @submitFun="submitNext"
                      v-if="currentPage=='8'"
                      :step-num="this.currentStep"></harmony-page>
          </transition> -->
          <transition>
            <end-page @submitFun="submitNext"
                      v-if="currentPage=='9'"
                      :step-num="this.currentStep"></end-page>
          </transition>
        </div>
      </Card>
    </Row>
  </div>
</template>

<script>
import meetingPage from "../step/meeting.vue";
import peoplePage from "../step/choosepeople.vue";

import chooseuser from "../step/chooseuser.vue";
import topicMorePage from "../step/topicmore.vue";
import filesPage from "../step/files.vue";
import votePage from "../step/vote.vue";
import screenPage from "../step/screen.vue";
import usersPage from "../step/user.vue";
import endPage from "../step/end.vue";
// import MeetSelect from '@/components/meet-modelsel/meetModeSel';

export default {
  components: {
    meetingPage,
    peoplePage,
    topicMorePage,
    filesPage,
    votePage,
    screenPage,
    usersPage,
    endPage,
    chooseuser
    // MeetSelect
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data () {
    return {
      isTemplate:true,
      isSteps: true,//是否显示导航条
      temp: 0,
      // rTypeP: this.$route.query.rType,
      currentStep: 1,
      currentPage: 1,
      stepList: new Array(),
      itemList: new Array(),
      navigationMeetingId: "",
      isBack:true,
    };
  },
  watch: {
    currentPage (val) {
      this.$store.commit("setCurrentPage", val);
    }
  },
  methods: {
    submitNext (e, tip) {
      this.currentStep = Number(this.currentStep);
      if (e == "prev") {

        this.currentStep = this.currentStep - 1;
        this.currentPage = this.itemList[this.currentStep - 1];
        this.isBack = false;
        if (this.currentPage == 8) {
          $(".main .single-page-con .single-page").css({ "overflow-x": "visible", "overflow-y": "visible" })
        } else {
          $(".main .single-page-con .single-page").css({ "overflow-x": "hidden", "overflow-y": "auto" })
        }

      } else if (e == "next") {
        // console.log(this.currentPage)
        // if(this.currentPage==6){
        //   $(".main .single-page-con .single-page").css({"overflow-x": "visible","overflow-y": "visible"})
        // }else{
        //   $(".main .single-page-con .single-page").css({"overflow-x": "hidden","overflow-y": "auto"})
        // }

        // if (
        //   !this.$store.state.app.isMeetingRelatedUserId &&
        //   this.currentPage == 2
        // ) {
        //   return;
        // } else {
        this.currentStep = this.currentStep + 1;
        this.currentPage = this.itemList[this.currentStep - 1];
        // }
        // console.log(this.currentPage)
        if (this.currentPage == 8) {
          $(".main .single-page-con .single-page").css({ "overflow-x": "visible", "overflow-y": "visible" })
        } else {
          $(".main .single-page-con .single-page").css({ "overflow-x": "hidden", "overflow-y": "auto" })
        }
      } else if (tip == "step") {
        let pageJump = () => {
          //console.log(this.$store.state.app.isMeetingRelatedUserId,"template-step");
          // 必须添加与会人员 当前步骤为2 并且 不等于步骤1时 拦截
          // if (!this.$store.state.app.isMeetingRelatedUserId) {
          //   return;
          // }
          let navigationMeetingId = null;
          if (
            this.$store.state.app.navigationMeetingId != null &&
            this.$store.state.app.navigationMeetingId != ""
          ) {
            navigationMeetingId = this.$store.state.app.navigationMeetingId;
          } else {
            navigationMeetingId = this.$route.query.meetingId;
          }
          // 必须添加会议才能跳转
          if (navigationMeetingId == null || navigationMeetingId == "") {
            return;
          } else {
            this.currentStep = e;
            this.currentPage = this.itemList[e - 1];
            //console.log('step', this.currentStep);
          }
        };
        
        pageJump();
      } else {
        this.currentStep = e;

        this.currentPage = this.itemList[e - 1];
      }
      /**调用同步会议步骤方法*/
      this.syncNavigationStep();

      this.$store.commit("setWizardStepNumTemp", 0); //重置头部点击
      var that = this;
      setTimeout(function () {
        that.windowSize();
      });
    }, //同步会议步骤
    syncNavigationStep () {
      let meetingId = null;
      if (
        this.$store.state.app.navigationMeetingId != null &&
        this.$store.state.app.navigationMeetingId != ""
      ) {
        meetingId = this.$store.state.app.navigationMeetingId;
      } else {
        meetingId = this.$route.query.meetingId;
      }
      this.$app
        .post("/meeting-appoint/sync-navigation-step", {
          navigationId: this.$route.query.navigationId,
          itemId: this.currentPage,
          meetingId: meetingId
        })
        .then(res => {
          //console.log('同步会议步骤成功', this.currentStep);
          //console.log('同步会议步骤成功', this.$route.query.navigationId);
          //console.log('同步会议步骤成功', meetingId);
        });
    },
    windowSize () {
      //内容区域变化
      let singleH = $(".single-page-con").height()
      let headerlength=$(".step-header-con").length
      let headerH = $(".step-header-con").eq(headerlength-1).height()
      let addHerght = headerH == 0 ? 59 : 0
      if (this.isSteps) {
        $("#wizardDiv").height(singleH - 183);
        $(".wizardMain").height(singleH - 290 + addHerght);
      } else {
        $("#wizardDiv").height(singleH - 100);
        $(".wizardMain").height(singleH - 207 + addHerght);
      }
      let that = this
      $(window).off("resize").resize(function () {
      headerH = $(".step-header-con").height()
      addHerght = headerH == 0 ? 59 : 0
        if (that.isSteps) {
          $("#wizardDiv").height($(".single-page-con").height() - 183);
          $(".wizardMain").height($(".single-page-con").height() - 290 + addHerght);
        } else {
          $("#wizardDiv").height($(".single-page-con").height() - 100);
          $(".wizardMain").height($(".single-page-con").height() - 207 + addHerght);
        }
      });
    },
  },
  mounted () {
    // alert(this.currentPage)
    this.windowSize();

    $(".ivu-steps-item").each(function (index) {
      $(this)
        .unbind()
        .bind("click", function () {
          if (that.currentStep >= index && that.currentStep != 0) {
            that.submitNext(index);
          } else {
            this.$store.commit("setWizardStepNumTemp", index); //重置头部点击
            $(".wizardBottom button")
              .eq(1)
              .click();
          }
        });
    });
  },
  created () {
    var that = this;
    // that.rTypeP = that.$route.query.rType
    //加载初始化 向导项 (判断是否为null 不为null去最后一次记录的向导项)
    if (
      this.$route.query.navigationItemId != null &&
      this.$route.query.navigationItemId != ""
    ) {
      this.currentPage = this.$route.query.navigationItemId.trim();
      this.currentStep = this.$route.query.navigationItemId;
    }
    if (
      this.$store.state.app.navigationMeetingId != null &&
      this.$store.state.app.navigationMeetingId != ""
    ) {
      this.navigationMeetingId = this.$store.state.app.navigationMeetingId;
    } else {
      this.navigationMeetingId = this.$route.query.meetingId;
    }

    //首先从请求参数中获取向导ID
    let navigationId = this.$route.query.navigationId;

    //如果请求参数中的向导ID为空则从缓存中获取
    if (navigationId == null || navigationId == "") {
      navigationId = this.$store.state.app.navigationId;
    }
    this.$app
      .post("/navigation/info", { navigationId: navigationId, roomNo: this.getMeetingRoomNo })
      .then(res => {
        if (res.data.code == 0) {
          this.stepList = res.data.data.navigationSettings;
          this.itemList = new Array();
          if (res.data.data.navigationSettings.length < 3) {
            this.isSteps = false
            this.windowSize()
          }
          for (
            let i = 0, len = res.data.data.navigationSettings.length;
            i < len;
            i++
          ) {
            // if (that.currentPage == res.data.data.navigationSettings[i].sort) {
            //   that.currentStep = (i + 1)
            // }
            // if(that.currentStep==(i+1)){
            //   that.currentPage=res.data.data.navigationSettings[i].sort
            // }
            this.itemList.push(
              res.data.data.navigationSettings[i].navigationItemId
            );

          }

          if (this.itemList.indexOf(Number(this.currentStep)) != -1) {
            this.currentStep = this.itemList.indexOf(Number(this.currentStep)) + 1;
          }
        }
      });
    // console.log(this.currentPage)
    if (this.currentPage == 8) {
      $(".main .single-page-con .single-page").css({ "overflow-x": "visible", "overflow-y": "visible" })
    } else {
      $(".main .single-page-con .single-page").css({ "overflow-x": "hidden", "overflow-y": "auto" })
    }
  }
};
</script>
<style lang="less">
  @import './../wizard.less';
</style>
