<template>

  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">语音识别</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon> 编辑</div>
      </div>
      <p class="cardTitle">配置语音识别，终端显示语音识别界面</p>
    </Card>

    <Modal
        v-model="openModal"
        title="语音识别"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="350">
        <Form ref="dataForm" :label-width="90">
          <FormItem label="语音识别状态:">
            <Select v-model.trim="boardroomConfiguration.configValue" placeholder="请选择状态">
              <Option value="1">开启</Option>
              <Option value="0">关闭</Option>
              <Option value="X1">X1</Option>
            </Select>
          </FormItem>
          <FormItem label="识别服务地址:">
            <Input type="text" v-model="recognitionConfiguration.configValue" placeholder="请输入识别服务地址" />
          </FormItem>
        </Form>
        <div slot="footer">
          <Button type="text" @click="openModal = false">取消</Button>
          <Button type="primary" @click="handleSubmit">确定</Button>        
        </div>
    </Modal>
  </Card>
</template>

<script>
  export default {
    name: "VoiceMeetingSwitchConfig",
    data() {
      return {
        openModal:false,
        // 语音识别相关参数
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 会议室id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant, //业务类型
          configNo: "",// 配置编号
          configName: "语音识别",// 配置名称
          configValue: "0",// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
        // 识别服务地址相关参数
        recognitionConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 会议室id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant, //业务类型
          configNo: "",// 配置编号
          configName: "识别服务地址",// 配置名称
          configValue: "",// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
      }
    },
    props: {  },
    methods: {
      changEdit(){
        this.getConfig();
      },
      getConfig () {
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            if (res.data.data && res.data.data.configValue) {
              this.boardroomConfiguration = res.data.data;
            } else{
              this.boardroomConfiguration.configValue = "0";
            }
            this.openModal = true;
          }
        });

        this.$app.post("/paramBusiness/getConfig", this.recognitionConfiguration).then(res => {
          if (res.data.code == 0) {
            if (res.data.data && res.data.data.configValue) {
              this.recognitionConfiguration = res.data.data;
            } else{
              this.recognitionConfiguration.configValue = "";
            }
          }
        });
      },
      handleSubmit () {
        this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            
          } else {
            this.$Message.error(res.data.msg);
          }
          this.openModal = false;
        });

        this.$app.post("/paramBusiness/updateConfig", this.recognitionConfiguration).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error(res.data.msg);
          }
          this.openModal = false;
        });
      },
    },
    created() {
      this.boardroomConfiguration.businessId = this.$route.query.id;
      this.boardroomConfiguration.configNo = this.$store.state.configNos.tenantonfigNos.enable_speech_recognition;

      this.recognitionConfiguration.businessId = this.$route.query.id;
      this.recognitionConfiguration.configNo = this.$store.state.configNos.tenantonfigNos.speech_recognition_wsurl;
      
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
