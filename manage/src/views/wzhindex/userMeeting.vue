<style lang="less" scoped>
.switchBox{
  display: flex;
  position: absolute;
  right: 20px;
  top: -55px;
  z-index: 9;

  &>div{
    width: 60px;
    text-align: center;
    padding: 3px 5px;
    border: 1px solid #dddee1;
    cursor: pointer;

    &:hover{
      color: #1090f1;
      border-color: #1090f1;
    }
  }

    
  .listBtn{
    border-left: none;
    border-top-right-radius: 5px;
    border-bottom-right-radius: 5px;
  }

  .timeBtn{
    border-top-left-radius: 5px;
    border-bottom-left-radius: 5px;

    &:hover{
      border-right:1px solid #1090f1;
    }
    &:hover ~ .listBtn {
      border-left: none;
    }
  }


  .switchActive{
    color: #1090f1;
    border-color: #1090f1;
    border-left:1px solid #1090f1;
  }
}
</style>

<template>
  <div style="height: 100%">
    <div class="switchBox">
      <div :class="'timeBtn'+ (isTime?' switchActive':'')" @click="switchList('time')">时间轴</div>
      <div :class="'listBtn'+ (isTime?'':' switchActive')  " @click="switchList('list')">列表</div>
    </div>

    <div class="indexBox" v-if="isTime">
      <userMeetingTime></userMeetingTime>
    </div>
    <div v-else>
      <userMeetingList></userMeetingList>
    </div>
  </div>
</template>

<script>
import userMeetingTime from "./userMeeting/userMeetingTime.vue"
import userMeetingList from "./userMeeting/userMeetingList.vue"
export default {
  components: {
    userMeetingTime,
    userMeetingList
  },
  data() {
    return {
      isTime:true,            // 是否切换到时间轴展示
    };
  },
  computed:{

  },
  methods: {
    // 切换时间轴/列表
    switchList(str){
      if (this.isTime && str == "time") {
        return;
      }
      if (!this.isTime && str == "list") {
        return;
      }
      switch (str) {
        case "time":
          this.isTime = true;
          localStorage.setItem("switchList","time");
          break;

        case "list":
          this.isTime = false;
          localStorage.setItem("switchList","list");
          break;
      
        default:
          break;
      }
    },
  },
  created() {
    
  },
  mounted(){
    if (this.$route.query.value) {
      let str = localStorage.getItem("switchList");
      switch (str) {
        case "time":
          this.isTime = true;
          localStorage.setItem("switchList","time");
          break;

        case "list":
          this.isTime = false;
          localStorage.setItem("switchList","list");
          break;
      
        default:
          break;
      }
    }
  }
};
</script>
