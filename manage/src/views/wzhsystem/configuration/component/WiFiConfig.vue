<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">WiFi配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">配置云盘下载的WiFi配置信息</p>
    </Card>

    <!-- WiFi配置 -->
     <Modal
        v-model="openModal"
        title="修改WiFi配置"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="370">
        <Form :label-width="120">
          <FormItem label="会议室wifi账号：">
            <Input v-model="boardroomConfiguration.configValue.wifiName"
             placeholder="请输入会议室wifi账号" style="width: 180px"/>
            
          </FormItem>
          <FormItem label="会议室wifi密码："  v-if="boardroomConfiguration.configValue.isOpen != '0'">
            <Input v-model="boardroomConfiguration.configValue.password"
             placeholder="请输入会议室wifi密码" style="width: 180px"/>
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
  name: "WiFiConfig",
  data() {
    return {
      openModal:false,
      boardroomConfiguration: {// 会议配置对象数据
        configId: "",// 会议配置对象id
        businessId: "",// 会议室id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.boardroom, //业务类型
        configNo: "",// 配置编号
        configName: "WiFi配置",// 配置名称
        configValue: {
          wifiName: "",
          password: ""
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
          } else {
            // 否则使用默认的
            this.boardroomConfiguration.configValue = {// 配置内容
              wifiName: "",
              password: ""
            }
          }
          this.openModal = true;
        }
      });
    },
  },
  created() {
    this.boardroomConfiguration.businessId = this.$route.query.id;
    this.boardroomConfiguration.configNo = this.$store.state.configNos.boardroomConfigNos.cloud_disk_wifi;
  },
}
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
