<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">禁止文件下载开关</p>
      <i-switch slot="extra" v-model="boardroomConfiguration.configValue" true-value="1" false-value="0" @on-change="handleSubmit()"  size="large">
        <span slot="open">开启</span>
        <span slot="close">关闭</span>
      </i-switch>
      <p class="cardTitle">如果启动，在上传文件的时候可以选择文件是否离线查看</p>
    </Card>
  </Card>
</template>
  
<script>
export default {
  name: "IsNoFileDownload",
  data () {
    return {
      boardroomConfiguration: {// 会议室配置对象数据
        configId: "",// 会议室配置对象id
        businessId: "",// 会议id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //业务类型
        configNo: "",// 配置编号
        configName: "禁止文件下载开关",// 配置名称
        configValue: '0',// 配置内容
        configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
      },
    }
  },
  props: {
    configObject:{
      type: Object,
      default:() => ({}),
    },
  },
  methods: {
    getConfig () {
      this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
        if (res.data.code == 0) {
          if (res.data.data && res.data.data.configValue) {
            this.boardroomConfiguration = res.data.data;
          }
        }
      });
    },
    handleSubmit () {
      this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
        if (res.data.code == 0) {
          this.$Message.success("保存成功");
        } else {
          this.$Message.error(res.data.msg);
        }
        this.getConfig();
      });
    },
  },
  created () {
    this.boardroomConfiguration.businessId = this.$route.query.id;
    this.boardroomConfiguration.configNo = this.$store.state.configNos.meetingConfigNos.disable_file_download;
    // this.getConfig();
    if (this.configObject[this.$store.state.configNos.meetingConfigNos.disable_file_download]) {
      this.boardroomConfiguration = this.configObject[this.$store.state.configNos.meetingConfigNos.disable_file_download];
    }
  },
}

</script>
  
<style scoped lang="less">
  @import "./configuration.less";
</style>
  