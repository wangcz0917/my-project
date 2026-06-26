<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">参会密码</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon> 编辑</div>
      </div>
      <p class="cardTitle">配置参会密码</p>
    </Card>

    <!-- 参会密码 -->
     <Modal
        v-model="openModal"
        title="修改参会密码"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="370">
        <Form :label-width="90">
          <FormItem label="参会密码：">
            <Input :type="seen?'text':'password'" :icon="seen ?'eye':'eye-disabled'" @on-click="changeIcon" v-model.trim="boardroomConfiguration.configValue" placeholder="请输入18位以下的参会密码"/>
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
    name: "AttendingPassword",
    data() {
      return {
        seen: false,
        openModal:false,
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 会议id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //业务类型
          configNo: "",// 配置编号
          configName: "参会密码",// 配置名称
          configValue: "",// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
      }
    },
    props: {
      
    },
    methods: {
      // 控制密码是否可见
      changeIcon() {
        this.seen = !this.seen;
      },
      changEdit(){
        this.getConfig();
      },
      getConfig(){
        // 来宾名称
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            if(res.data.data && res.data.data.configValue){
              this.boardroomConfiguration = res.data.data;
            } else{
              this.boardroomConfiguration.configValue = "";
            }
            this.openModal = true;
          }
        });
      },
      guestHandleSubmit() {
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
      this.boardroomConfiguration.configNo = this.$store.state.configNos.meetingConfigNos.meeting_password;
      
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
