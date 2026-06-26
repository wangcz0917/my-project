<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">来宾名称配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon> 编辑</div>
      </div>
      <p class="cardTitle">配置来宾显示名称，默认"来宾"</p>
    </Card>

    <Modal
        v-model="openModal"
        title="来宾名称配置"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="350">
        <Form ref="dataForm" :label-width="100">
          <FormItem label="来宾名称配置：">
            <Input v-model="boardroomConfiguration.configValue" class="base-config-content"></Input>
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
    name: "GuestConfig",
    data() {
      return {
        openModal:false,
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 会议id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //业务类型
          configNo: "",// 配置编号
          configName: "来宾名称配置",// 配置名称
          configValue: "来宾",// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
      }
    },
    props: {
      
    },
    methods: {
      changEdit(){
        this.getGuestName();
      },
      getGuestName(){
        // 来宾名称
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            if(res.data.data && res.data.data.configValue){
              this.boardroomConfiguration = res.data.data;
            } else{
              this.boardroomConfiguration.configValue = "来宾";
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
      this.boardroomConfiguration.configNo = this.$store.state.configNos.meetingConfigNos.guest_name;
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
