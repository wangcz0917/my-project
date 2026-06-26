<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">条形码配置</p>
      <i-switch slot="extra" v-model="boardroomConfiguration.configValue" true-value="1" false-value="0" @on-change="barcodeConfigSubmit()"  size="large">
        <span slot="open">开启</span>
        <span slot="close">关闭</span>
      </i-switch>
      <p class="cardTitle">设置条形码配置</p>
    </Card>
  </Card>
        
</template>

  <script>
  export default {
    name: "meetingBarcodeConfig",
    data() {
      return {
        boardroomConfiguration: {// 会议室配置对象数据
          configId: "",// 会议室配置对象id
          businessId: "",// 会议室id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.boardroom, //业务类型
          configNo: "",// 配置编号
          configName: "条形码配置",// 配置名称
          configValue: "0",// 配置内容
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
      // 获取水印配置数据
      getBarcodeConfig() {
        // 水印配置数据
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          // 判断获取数据是否成功
          if (res.data.code == 0) {
            // 判断数据值是否有值
            if (res.data.data  && res.data.data.configValue) {
              // 有值则使用数据
              this.boardroomConfiguration = res.data.data;
              // 更改查询到的数据类型，参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
              this.boardroomConfiguration.configDataType = 0;
            } else{
              this.boardroomConfiguration.configValue = "0"
            }
          }
        });
      },
      //水印配置数据提交数据
      barcodeConfigSubmit() {
        // 提交修改的数据
        this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
          // 判断获取数据是否成功
          if (res.data.code == 0) {
            // 提示
            this.$Message.success("保存成功");
          } else {
            // 提示
            this.$Message.error(res.data.msg);
          }
        });
      },
    },
    created() {
      this.boardroomConfiguration.businessId = this.$route.query.id;
      this.boardroomConfiguration.configNo = this.$store.state.configNos.boardroomConfigNos.enable_bar_coding;
      // 加载数据
      // this.getBarcodeConfig();
      if (this.configObject[this.$store.state.configNos.boardroomConfigNos.enable_bar_coding]) {
        this.boardroomConfiguration = this.configObject[this.$store.state.configNos.boardroomConfigNos.enable_bar_coding];
      }
    },
  }
  </script>

  <style scoped lang="less">
    @import "./configuration.less";
  </style>
