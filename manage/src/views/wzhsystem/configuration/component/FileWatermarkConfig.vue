<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">水印配置</p>
      <i-switch slot="extra" v-model="boardroomConfiguration.configValue" true-value="1" false-value="0" @on-change="watermarkConfigSubmit()"  size="large">
        <span slot="open">开启</span>
        <span slot="close">关闭</span>
      </i-switch>
      <p class="cardTitle">设置文件水印配置</p>
    </Card>
  </Card>
</template>

<script>
export default {
  name: "WatermarkConfig",
  data() {
    return {
      watermarkHeader: false, // 编辑/取消/保存状态
      watermarkSelectStatus: true,// 可编辑/禁止编辑
      boardroomConfiguration: {// 会议室配置对象数据
        configId: "",// 会议室配置对象id
        businessId: "",// 会议id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //业务类型
        configNo: "",// 配置编号
        configName: "文件水印配置",// 配置名称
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
    getWatermarkConfig() {
      // 水印配置数据
      this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
        // 判断获取数据是否成功
        if (res.data.code == 0) {
          // 判断数据值是否有值
          if (res.data.data && res.data.data.configValue) {
            // 有值则使用数据
            this.boardroomConfiguration = res.data.data;
            // 更改查询到的数据类型，参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
            this.boardroomConfiguration.configurationType = 0;
          }
        }
      });
    },
    //水印配置数据提交数据
    watermarkConfigSubmit() {
      // 提交修改的数据
      this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
        // 判断获取数据是否成功
        if (res.data.code == 0) {
          // 提示
          this.$Message.success("保存成功");

          this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
            "watermarkSwitch", 
            null,
            [
              {
                rooms: null,
                meetings: null,
                nodes: null,
                users: null,
                clients: null,
                type: "Allow"
              },
            ],
          );
        } else {
          // 提示
          this.$Message.error(res.data.msg);
        }
        // 刷新数据
        this.getWatermarkConfig();
      });
    },
  },
  created() {

    this.boardroomConfiguration.businessId = this.$route.query.id;
    this.boardroomConfiguration.configNo = this.$store.state.configNos.meetingConfigNos.enable_file_watermark;

    // 加载数据
    // this.getWatermarkConfig();
    if (this.configObject[this.$store.state.configNos.meetingConfigNos.enable_file_watermark]) {
      this.boardroomConfiguration = this.configObject[this.$store.state.configNos.meetingConfigNos.enable_file_watermark];
    }
  },
}
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
