<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">钉钉应用配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">配置钉钉应用相关内容</p>
    </Card>

    <!-- 终端数量 -->
    <Modal
      v-model="openModal"
      title="钉钉应用配置"
      :mask-closable="false"
      @on-cancel="openModal = false"
      width="550">
      <div style="max-height: 500px; overflow-y: auto; padding-right: 5px;">
        <Form label-position="top">
          <FormItem label="">
            <template slot="label">
              <div  style="display: flex; align-items: center;">
                <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> dingtalk.corpId：
              </div>
            </template>
            <Input type="text" placeholder="请输入dingtalk.corpId" v-model="boardroomConfiguration.configValue.corpId" />
          </FormItem>
          <FormItem label="">
            <template slot="label">
              <div  style="display: flex; align-items: center;">
                <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> dingtalk.agentId：
              </div>
            </template>
            <Input type="text" placeholder="请输入dingtalk.agentId" v-model="boardroomConfiguration.configValue.agentId" />
          </FormItem>
          <FormItem label="">
            <template slot="label">
              <div  style="display: flex; align-items: center;">
                <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> dingtalk.appKey：
              </div>
            </template>
            <Input type="text" placeholder="请输入dingtalk.appKey" v-model="boardroomConfiguration.configValue.appKey" />
          </FormItem>
          <FormItem label="">
            <template slot="label">
              <div  style="display: flex; align-items: center;">
                <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> dingtalk.appSecret：
              </div>
            </template>
            <Input type="text" placeholder="请输入dingtalk.appSecret" v-model="boardroomConfiguration.configValue.appSecret" />
          </FormItem>

          <FormItem label="">
            <template slot="label">
              <div  style="display: flex; align-items: center;">
                <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> dingtalk.aesKey：
              </div>
            </template>
            <Input type="text" placeholder="请输入dingtalk.aesKey" v-model="boardroomConfiguration.configValue.aesKey" />
          </FormItem>

          <FormItem label="">
            <template slot="label">
              <div  style="display: flex; align-items: center;">
                <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> dingtalk.token：
              </div>
            </template>
            <Input type="text" placeholder="请输入dingtalk.token" v-model="boardroomConfiguration.configValue.token" />
          </FormItem>



          <FormItem label="">
            <template slot="label">
              <div  style="display: flex; align-items: center;">
                <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> 钉钉会议预约消息推送地址配置：
              </div>
            </template>
            <Input type="text" placeholder="请输入钉钉会议预约消息推送地址配置" v-model="boardroomConfiguration.configValue.dingPushUrl" />
          </FormItem>
        </Form>
      </div>
      <div slot="footer">
        <Button type="text" @click="openModal = false">取消</Button>
        <Button type="primary" @click="guestHandleSubmit">确定</Button>
      </div>
    </Modal>
  </Card>
</template>

<script>
export default {
  name: "DingTalkApplication",
  data() {
    return {
      openModal:false,
      boardroomConfiguration: {// 会议配置对象数据
        configId: "",// 会议配置对象id
        businessId: "",// 组织id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant, //业务类型
        configNo: "",// 配置编号
        configName: "钉钉应用配置",// 配置名称
        configValue: {
          corpId:"",              // dingtalk.corpId
          token:"",               // dingtalk.token
          appSecret:"",           // dingtalk.appSecret
          agentId:"",             // dingtalk.agentId
          aesKey:"",              // dingtalk.aesKey
          appKey:"",              // dingtalk.appKey
          dingPushUrl:"",         // 钉钉会议预约消息推送地址配置
        },// 配置内容
        configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
      },
    }
  },
  methods: {
    changEdit(){
      this.getConfig();
    },
    getConfig(){
      // 钉钉应用配置
      this.$app.post("/paramBusiness/getConfig",this.boardroomConfiguration).then(res => {
        if (res.data.code == 0) {
          if(res.data.data && res.data.data.configValue){
            this.boardroomConfiguration = res.data.data;
            this.boardroomConfiguration.configValue = JSON.parse(res.data.data.configValue);
          } else{
            this.boardroomConfiguration.configValue =  {
              corpId:"",              // dingtalk.corpId
              token:"",               // dingtalk.token
              appSecret:"",           // dingtalk.appSecret
              agentId:"",             // dingtalk.agentId
              aesKey:"",              // dingtalk.aesKey
              appKey:"",              // dingtalk.appKey
              dingPushUrl:"",         // 钉钉会议预约消息推送地址配置
            }
          }
          this.openModal = true;
        }
      });
    },
    guestHandleSubmit() {
      this.boardroomConfiguration.configValue = JSON.stringify(this.boardroomConfiguration.configValue);
      this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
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
    this.boardroomConfiguration.configNo = this.$store.state.configNos.tenantonfigNos.dingding_application_config;
  },
}
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
