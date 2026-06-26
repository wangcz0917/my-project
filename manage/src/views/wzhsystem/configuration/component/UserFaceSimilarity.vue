<template>

  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">人脸相似度</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">门牌人脸识别，人脸相似度配置</p>
    </Card>

    <Modal
        v-model="openModal"
        title="人脸相似度"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="350">
        <Form ref="dataForm" :label-width="90">
          <FormItem label="人脸相似度:">
            <Input placeholder="请输入人脸相似度" v-model="boardroomConfiguration.configValue"></Input>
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
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 会议室id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant, //业务类型
          configNo: "",// 配置编号
          configName: "人脸相似度",// 配置名称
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
              this.boardroomConfiguration.configValue = "";
            }
            this.openModal = true;
          }
        });
      },
      handleSubmit () {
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
      this.boardroomConfiguration.configNo = this.$store.state.configNos.tenantonfigNos.user_face_similarity;
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
