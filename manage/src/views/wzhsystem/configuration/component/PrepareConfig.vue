<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">会议预开始开关</p>
      <div slot="extra" class="extra" >
        <i-switch slot="extra" :disabled="isMeeting" v-model="boardroomConfiguration.configValue" true-value="1" false-value="0" @on-change="prepareHandleSubmit()"  size="large">
          <span slot="open">开启</span>
          <span slot="close">关闭</span>
        </i-switch>
      </div>
      <p class="cardTitle">启动会议预开始，会多一个会议预开始状态</p>
    </Card>
  </Card>
</template>

<script>
  export default {
    name: "PrepareConfig",
    data() {
      return {
        openModal:false,
        prepareSwitch:"0",
        boardroomConfiguration: {// 会议室配置对象数据
          configId: "",// 会议室配置对象id
          businessId: "",// 会议id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //业务类型
          configNo: "",// 配置编号
          configName: "会议预开始开关",// 配置名称
          configValue: "0",// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
      }
    },
    props: {
      isMeeting:{
        type: Boolean,
        default:false,
      },
      configObject:{
        type: Object,
        default:() => ({}),
      },
    },
    methods: {
      prepareHandleSubmit() {
        this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error(res.data.msg);
          }
          this.getPrepareSwitch();
        });
      },
      getPrepareSwitch(){
        // 会议预开始开关
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          if(res.data.data && res.data.data.configValue){
            this.boardroomConfiguration = res.data.data;
          }
        });
      },
    },
    created() {
      this.boardroomConfiguration.businessId = this.$route.query.id;
      this.boardroomConfiguration.configNo = this.$store.state.configNos.meetingConfigNos.enable_meeting_prep_start;
      // this.getPrepareSwitch();
      if (this.configObject[this.$store.state.configNos.meetingConfigNos.enable_meeting_prep_start]) {
        this.boardroomConfiguration = this.configObject[this.$store.state.configNos.meetingConfigNos.enable_meeting_prep_start];
      }
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
