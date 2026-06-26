<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">电子围栏</p>
      <i-switch slot="extra" v-model="boardroomConfiguration.configValue" true-value="1" false-value="0" @on-change="handleSubmit()"  size="large">
        <span slot="open">开启</span>
        <span slot="close">关闭</span>
      </i-switch>
      <p class="cardTitle">可以针对每个会议室，设置一个或者多个会议室电子围栏定位器设备</p>
    </Card>
  </Card>
</template>
  
<script>
export default {
  name: "TenantIsElectronicFence",
  data () {
    return {
      boardroomConfiguration: {// 租户配置对象数据
        configId: "",// 租户配置对象id
        businessId: "",// 租户id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant, //业务类型
        configNo: "",// 配置编号
        configName: "电子围栏",// 配置名称
        configValue: '0',// 配置内容
        configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
      },
    }
  },
  props: {
    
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
    this.boardroomConfiguration.configNo = this.$store.state.configNos.tenantonfigNos.enable_electronic_fence;
    this.getConfig();
  },
}

</script>
  
<style scoped lang="less">
  @import "./configuration.less";
</style>
  