<style lang="less">
@import '../wizard.less';
</style>

<template>
  <div>
    <Row>
      <Card>

        <Steps :current="currentStep - 1"
               class="stepDiv">
          <Step v-for="(item,index) in stepList"
                :key="item.navigationItemId"
                :title="item.navigationItemName"
                @click.native="submitNext(index + 1, 'step')"></Step>
        </Steps>
        <div id="wizardDiv">
          <!--name="slide-fade"-->
          <transition>
            <template-page @submitFun="submitNext"
                           v-if="currentPage=='1'"
                           :step-num="this.currentStep"></template-page>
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
            <harmony-page @consummation="consummation"
                      @submitFun="submitNext"
                      v-if="currentPage=='8'"
                      :step-num="this.currentStep"></harmony-page>
          </transition> -->
          <transition>
            <end-page @consummation="consummation"
                      @submitFun="submitNext"
                      v-if="currentPage=='9'"
                      :step-num="this.currentStep"></end-page>
          </transition>
        </div>

      </Card>
    </Row>
  </div>
</template>

<script>

import templatePage from '../step/meetingtemplate.vue';
import topicOnePage from '../step/topicone.vue';
import topicMorePage from '../step/topicmore.vue';
import filesPage from '../step/files.vue';
import votePage from '../step/vote.vue';
import screenPage from '../step/screen.vue';
import usersPage from '../step/user.vue';
import endPage from '../step/end.vue';
// import peoplePage from '../step/choosepeople.vue';
import chooseuser from "../step/chooseuser.vue";


export default {
  components: {
    templatePage,
    // peoplePage,
    chooseuser,
    topicMorePage,
    filesPage,
    votePage,
    screenPage,
    usersPage,
    endPage
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data () {
    return {
      isTemplate:false,
      temp: 0,
      currentStep: 1,
      currentPage: 1,
      stepList: new Array(),
      itemList: new Array(),
      navigationMeetingId: null,
    };
  },
  methods: {
    consummation () {
      this.submitNext(1, 'step')
    },
    submitNext (e, tip) {

      this.currentStep = Number(this.currentStep);
      if (e == 'prev') {
        this.currentStep = this.currentStep - 1;
        this.currentPage = this.itemList[this.currentStep - 1];
      } else if (e == 'next') {
        this.currentStep = this.currentStep + 1;
        this.currentPage = this.itemList[this.currentStep - 1];
      } else if (tip == 'step') {
        //必须添加会议才能跳转
        let navigationMeetingId = this.navigationMeetingId;
        if (navigationMeetingId == null || navigationMeetingId == '') {
          return;
        } else {
          this.currentStep = e;
          this.currentPage = this.itemList[e - 1];
        }
      } else {
        this.currentStep = e;
        this.currentPage = this.itemList[e - 1];
      }
      this.$store.commit("setWizardStepNumTemp", 0)//重置头部点击
      /**调用同步会议步骤方法*/
      this.syncNavigationStep();

      var that = this;
      setTimeout(function () {
        that.windowSize();
      });
    },
    windowSize () {
      //内容区域变化
      $('#wizardDiv').height($('.single-page-con').height() - 183);
      $('.wizardMain').height($('.single-page-con').height() - 290);
      $(window).resize(function () {
        $('#wizardDiv').height($('.single-page-con').height() - 183);
        $('.wizardMain').height($('.single-page-con').height() - 290);
      });

    },
    /**同步会议步骤*/
    syncNavigationStep () {
      if (this.$store.state.app.navigationMeetingId != null && this.$store.state.app.navigationMeetingId != '') {
        this.navigationMeetingId = this.$store.state.app.navigationMeetingId;
      } else {
        this.navigationMeetingId = this.$route.query.meetingId;
      }

      this.$app.post('/meeting-appoint/sync-navigation-step', {
        'navigationId': this.$route.query.navigationId,
        'itemId': this.currentStep,
        'meetingId': this.navigationMeetingId
      }).then(res => {
        
      });
    },

  },
  watch: {
    currentPage (val) {
      this.$store.commit("setCurrentPage", val)
    }
  },
  mounted () {
    this.windowSize();
    var that = this;
    $('.ivu-steps-item').each(function (index) {
      $(this).unbind().bind('click', function () {
        if (that.currentStep >= index && that.currentStep != 0) {
          that.submitNext(index);
        } else {
          this.$store.commit("setWizardStepNumTemp", index)//重置头部点击
          $('.wizardBottom button').eq(1).click();
        }
      });
    });
  },
  created () {
    //得到向导会议编号
    if (this.$store.state.app.navigationMeetingId != null && this.$store.state.app.navigationMeetingId != '') {
      this.navigationMeetingId = this.$store.state.app.navigationMeetingId;
    } else {
      this.navigationMeetingId = this.$route.query.meetingId;
    }

    this.$app.post('/navigation/info', { 'navigationId': this.$route.query.navigationId, "roomNo": this.getMeetingRoomNo }).then(res => {
      // 会议类型中不显示人员排座
      this.stepList =  res.data.data.navigationSettings.filter(item => item.navigationItemName !== "人员排座");
      this.itemList = new Array();

      for (let i = 0, len = this.stepList.length; i < len; i++) {
        this.itemList.push(this.stepList[i].navigationItemId);
      }
      //加载初始化 向导项 (判断是否为null 不为null去最后一次记录的向导项)
      if (this.$route.query.navigationItemId != null && this.$route.query.navigationItemId != '') {
        this.currentStep = this.$route.query.navigationItemId;
        this.currentPage = this.itemList[this.currentStep - 1];
      }
    });

  }
};
</script>
