<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">推流配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">根据不同流媒体，配置对应模式推流方式</p>
    </Card>

    <!-- 推流配置 -->
     <Modal
        v-model="openModal"
        title="修改推流配置"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="520">
        <Form :label-width="130">
          <FormItem label="WebRTC推流配置：">
            <Input v-model="boardroomConfiguration.configValue.webrtcUrl"
                  placeholder="请输入格式如：webrtc://192.168.88.6:444/live/livestream"/>

          </FormItem>
          <FormItem label="RTMP推流配置：">
            <Input v-model="boardroomConfiguration.configValue.rtmpUrl"
                placeholder="请输入格式如：rtmp://192.168.88.6:1935/live/"/>
          </FormItem>
        </Form>
        <div slot="footer">
          <Button type="text" @click="openModal = false">取消</Button>
          <Button type="primary" @click="guestHandleSubmit">确定</Button>
        </div>
    </Modal>
  </Card>
</template>

<script>
export default {
  name: "RtmpPushFlowConfig",
  data() {
    return {
      openModal:false,
      boardroomConfiguration: {// 会议配置对象数据
        configId: "",// 会议配置对象id
        businessId: "",// 会议室id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.boardroom, //业务类型
        configNo: "",// 配置编号
        configName: "推流配置",// 配置名称
        configValue: {
          rtmpUrl: "",
          webrtcUrl: ""
        },// 配置内容
        configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
      },
    }
  },
  props: {},
  methods: {
    changEdit(){
      // 获取配置数据
      this.getConfigurationData();
    },
    // 配置数据提交
    guestHandleSubmit() {
      let boardroomConfiguration = JSON.parse(JSON.stringify(this.boardroomConfiguration));
      boardroomConfiguration.configValue = JSON.stringify(boardroomConfiguration.configValue);
      // 提交修改的数据
      this.$app.post("/paramBusiness/updateConfig", boardroomConfiguration).then(res => {
        // 判断获取数据是否成功
        if (res.data.code == 0) {
          // 提示
          this.$Message.success("保存成功");
        } else {
          // 提示
          this.$Message.error(res.data.msg);
        }
        this.openModal = false;
      });
    },
    // 获取配置数据
    getConfigurationData() {
      let boardroomConfiguration = JSON.parse(JSON.stringify(this.boardroomConfiguration));
      boardroomConfiguration.configValue = JSON.stringify(boardroomConfiguration.configValue);
      // 水印配置数据
      this.$app.post("/paramBusiness/getConfig", boardroomConfiguration).then(res => {
        // 判断获取数据是否成功
        if (res.data.code == 0) {
          // 判断数据值是否有值
          if (res.data.data && res.data.data.configValue) {
            // 有值则使用数据
            this.boardroomConfiguration = res.data.data;
            // 数据对象转换
            this.boardroomConfiguration.configValue = JSON.parse(res.data.data.configValue);
          } else{
            this.boardroomConfiguration.configValue = {
              rtmpUrl: "",
              webrtcUrl: ""
            }
          }

          this.openModal = true;
        }
      });
    },
  },
  created() {
    this.boardroomConfiguration.businessId = this.$route.query.id;
    this.boardroomConfiguration.configNo = this.$store.state.configNos.boardroomConfigNos.push_stream;
  },
}
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
