<template>

  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">远程信号配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">设置远程信号配置</p>
    </Card>

    <!-- 终端数量 -->
     <Modal
        v-model="openModal"
        title="远程信号配置"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="400">
        <Form :label-width="50">
          <FormItem label="类型：">
            <Select v-model.trim="boardroomConfiguration.configValue.type" placeholder="请选择类型"
              class="base-config-content" @on-change="selectiveType">
              <Option value="0">流媒体</Option>
              <Option value="1">udp推流</Option>
              <Option value="2">rtmp推流</Option>
              <Option value="3">webRtc推流</Option>
            </Select>
          </FormItem>
          <FormItem label="地址：">
            <Input v-model="boardroomConfiguration.configValue.url" placeholder="请输入地址" />
          </FormItem>
        </Form>
        <div slot="footer">
          <Button type="text" @click="openModal = false">取消</Button>
          <Button type="primary" @click="configurationDataSubmit">确定</Button>
        </div>
    </Modal>
  </Card>
</template>

<script>
export default {
  name: "RemoteSignalConfig",
  data() {
    return {
      openModal:false,
      boardroomConfiguration: {// 会议配置对象数据
        configId: "",// 会议配置对象id
        businessId: "",// 会议室id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.boardroom, //会议室类型
        configNo: "",// 配置编号
        configName: "远程信号配置",// 配置名称
        configValue: {
          type: "2",
          url: "rtmp://192.168.88.6:1935/live/live200"
        },// 配置内容
        configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
      },
    }
  },
  props: {

  },
  methods: {
    changEdit(){
      this.getConfigurationData();
    },
    // 选择类型
    selectiveType() {
      // 选择配置类型配置不同的参数
      switch (this.boardroomConfiguration.configValue.type) {
        case "0": {
          this.boardroomConfiguration.configValue.url = "live100";
          break;
        }
        case "1": {
          this.boardroomConfiguration.configValue.url = "udp://@232.0.0.1:6268";
          break;
        }
        case "2": {
          this.boardroomConfiguration.configValue.url = "rtmp://192.168.88.6:1935/live/live200";
          break;
        }
        case "3": {
          this.boardroomConfiguration.configValue.url = "webrtc://192.168.88.6:444/live/live200";
          break;
        }

        default:
          break;
      }
    },
    // 配置数据提交
    configurationDataSubmit() {
      let boardroomConfiguration = JSON.parse(JSON.stringify(this.boardroomConfiguration));
      boardroomConfiguration.configValue = JSON.stringify(boardroomConfiguration.configValue);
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
        this.openModal = false;
      });
    },
    // 获取配置数据
    getConfigurationData() {
      let boardroomConfiguration = JSON.parse(JSON.stringify(this.boardroomConfiguration));
      boardroomConfiguration.configValue = JSON.stringify(boardroomConfiguration.configValue);
      this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
        // 判断获取数据是否成功
        if (res.data.code == 0) {
          // 判断数据值是否有值
          if (res.data.data && res.data.data.configValue) {
            // 有值则使用数据
            this.boardroomConfiguration = res.data.data;
            // 数据对象转换
            this.boardroomConfiguration.configValue = JSON.parse(res.data.data.configValue);
            this.boardroomConfiguration.configValue.type += ""; 
            // 更改查询到的数据类型，参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
            this.boardroomConfiguration.configurationType = 1;
          } else{
            this.boardroomConfiguration.configValue = {
              type: "2",
              url: "rtmp://192.168.88.6:1935/live/live200"
            }// 配置内容
          }

          this.openModal = true;
        }
      });
    },
  },
  created() {
    this.boardroomConfiguration.businessId = this.$route.query.id;
    this.boardroomConfiguration.configNo = this.$store.state.configNos.boardroomConfigNos.remote_signal;
  },
}
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
