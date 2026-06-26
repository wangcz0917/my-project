<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">微信公共号配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">配置微信公共号相关内容</p>
    </Card>

    <!-- 终端数量 -->
     <Modal
        v-model="openModal"
        title="微信公共号配置"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="550">
        <div style="max-height: 500px; overflow: auto;">
          <Form label-position="top">
            <FormItem label="">
              <template slot="label">
                <div  style="display: flex; align-items: center;">
                  <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> 微信公众号密钥secret：
                </div>
              </template>
              <Input type="text" placeholder="请输入微信公众号密钥secret" v-model="boardroomConfiguration.configValue.publicAppSecretKey" />
            </FormItem>
            <FormItem label="">
              <template slot="label">
                <div  style="display: flex; align-items: center;">
                  <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> 微信公众号aeskey：
                </div>
              </template>
              <Input type="text" placeholder="请输入微信公众号aeskey" v-model="boardroomConfiguration.configValue.publicEncodingAESKey" />
            </FormItem>
            <FormItem label="">
              <template slot="label">
                <div  style="display: flex; align-items: center;">
                  <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> 微信公众号Token：
                </div>
              </template>
              <Input type="text" placeholder="请输入微信公众号Token" v-model="boardroomConfiguration.configValue.publicAppToken" />
            </FormItem>
            <FormItem label="">
              <template slot="label">
                <div  style="display: flex; align-items: center;">
                  <Icon type="help-circled" style="margin-right: 5px" color="#2d8cf0" size="20"></Icon> 微信公众号AppId：
                </div>
              </template>
              <Input type="text" placeholder="请输入微信公众号AppId" v-model="boardroomConfiguration.configValue.publicAppId" />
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
    name: "WeChatOfficial",
    data() {
      return {
        openModal:false,
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 组织id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant, //业务类型
          configNo: "",// 配置编号
          configName: "微信公众号",// 配置名称
          configValue: {
            publicAppSecretKey:"",        // 微信公众号密钥secret
            publicEncodingAESKey:"",      // 微信公众号aeskey
            publicAppToken:"",            // 微信公众号Token
            publicAppId:"",               // 微信公众号AppId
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
        // 微信公众号配置
        this.$app.post("/paramBusiness/getConfig",this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            if(res.data.data && res.data.data.configValue){
              this.boardroomConfiguration = res.data.data;
              this.boardroomConfiguration.configValue = JSON.parse(res.data.data.configValue);
            } else{
              this.boardroomConfiguration.configValue = {
                publicAppSecretKey:"",        // 微信公众号密钥secret
                publicEncodingAESKey:"",      // 微信公众号aeskey
                publicAppToken:"",            // 微信公众号Token
                publicAppId:"",               // 微信公众号AppId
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
      this.boardroomConfiguration.configNo = this.$store.state.configNos.tenantonfigNos.wechat_public_config;
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
