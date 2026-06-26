<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">企业微信配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">配置企业微信相关内容</p>
    </Card>

    <!-- 终端数量 -->
     <Modal
        v-model="openModal"
        title="企业微信配置"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="550">
        <div style="max-height: 530px">
          <Form label-position="top">

            <FormItem label="">
              <template slot="label">
                <div  style="display: flex; align-items: center;">
                  <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> 企业微信应用CorpId：
                </div>
              </template>
              <Input type="text" placeholder="请输入企业微信应用CorpId" v-model="wecomApplicationConfig.configValue.corpId" />
            </FormItem>

            <FormItem label="">
              <template slot="label">
                <div  style="display: flex; align-items: center;">
                  <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> 企业微信应用AgentId：
                </div>
              </template>
              <Input type="text" placeholder="请输入企业微信应用AgentId" v-model="wecomApplicationConfig.configValue.agentId" />
            </FormItem>

            <FormItem label="">
              <template slot="label">
                <div  style="display: flex; align-items: center;">
                  <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> 企业微信应用Secret：
                </div>
              </template>
              <Input type="text" placeholder="请输入企业微信应用Secret" v-model="wecomApplicationConfig.configValue.secret" />
            </FormItem>

            <FormItem label="">
              <template slot="label">
                <div  style="display: flex; align-items: center;">
                  <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> 企业微信接收消息服务器地址：
                </div>
              </template>
              <Input type="text" placeholder="请输入企业微信接收消息服务器地址" v-model="wecomApplicationConfig.configValue.receiveMessageServerUrl" />
            </FormItem>

            <FormItem label="">
              <template slot="label">
                <div  style="display: flex; align-items: center;">
                  <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> 企业微信接收消息Token：
                </div>
              </template>
              <Input type="text" placeholder="请输入企业微信接收消息Token" v-model="wecomApplicationConfig.configValue.receiveMessageToken" />
            </FormItem>



            <FormItem label="">
              <template slot="label">
                <div  style="display: flex; align-items: center;">
                  <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> 企业微信接收消息AesKey：
                </div>
              </template>
              <Input type="text" placeholder="请输入企业微信接收消息AesKey" v-model="wecomApplicationConfig.configValue.receiveMessageAesKey" />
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
    name: "EnterpriseWeCha",
    data() {
      return {
        openModal:false,
        wecomApplicationConfig: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 组织id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant, //业务类型
          configNo: "",// 配置编号
          configName: "企业微信配置",// 配置名称
          configValue: {
            corpId:"",                        // 企业微信CORPID
            agentId:"",                       // 企业微信应用ID
            secret:"",                        // 企业微信应用Secret
            receiveMessageServerUrl:"",       // 企业微信接收消息服务器地址
            receiveMessageToken:"",           // 企业微信接收消息Token
            receiveMessageAesKey:"",          // 企业微信接收消息AesKey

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
        // 企业微信配置
        this.$app.post("/paramBusiness/getConfig",this.wecomApplicationConfig).then(res => {
          if (res.data.code == 0) {
            if(res.data.data && res.data.data.configValue){
              this.wecomApplicationConfig = res.data.data;
              this.wecomApplicationConfig.configValue = JSON.parse(res.data.data.configValue);
            } else{
              this.wecomApplicationConfig.configValue =  {
                corpId:"",                        // 企业微信CORPID
                agentId:"",                       // 企业微信应用ID
                secret:"",                        // 企业微信应用Secret
                receiveMessageServerUrl:"",       // 企业微信接收消息服务器地址
                receiveMessageToken:"",           // 企业微信接收消息Token
                receiveMessageAesKey:"",          // 企业微信接收消息AesKey
              }
            }
            this.openModal = true;
          }
        });
      },
      guestHandleSubmit() {
        this.wecomApplicationConfig.configValue = JSON.stringify(this.wecomApplicationConfig.configValue);
        this.$app.post("/paramBusiness/updateConfig", this.wecomApplicationConfig).then(res => {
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
      this.wecomApplicationConfig.businessId = this.$route.query.id;
      this.wecomApplicationConfig.configNo = this.$store.state.configNos.tenantonfigNos.wecom_application_config;
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
