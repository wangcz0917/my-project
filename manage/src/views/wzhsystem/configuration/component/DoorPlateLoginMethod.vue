<template>

  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">门牌登录配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">配置门牌登录方式</p>
    </Card>

    <Modal
        v-model="openModal"
        title="门牌登录配置"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="350">
          <CheckboxGroup v-model="configValue">
            <Checkbox 
              :label="item.type" 
              v-for="item in loginMethodList" 
              :key="item.type"
            >
              {{ item.name }}
            </Checkbox>
          </CheckboxGroup>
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
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 会议室id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant, //业务类型
          configNo: "",// 配置编号
          configName: "门牌登录配置",// 配置名称
          configValue: "",// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
        loginMethodList:[
          {
            type:1,
            name:"人脸登录"
          },
          {
            type:2,
            name:"扫码登录"
          },
          {
            type:4,
            name:"账号登录"
          },
          {
            type:8,
            name:"刷卡登录"
          },
        ],
        configValue:[1,2,4,8],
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
              this.configValue = [];
              this.loginMethodList.map((item)=>{
                this.configValue.push(item.type & res.data.data.configValue)
              })
            } else{
              this.boardroomConfiguration.configValue = "";
              this.configValue = [1,2,4,8];
            }
            this.openModal = true;
          }
        });
      },
      handleSubmit () {
        this.boardroomConfiguration.configValue = 0;
        this.configValue.map((item)=>{
          this.boardroomConfiguration.configValue += item;
        })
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
      this.boardroomConfiguration.configNo = this.$store.state.configNos.tenantonfigNos.door_plate_login_method;
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
