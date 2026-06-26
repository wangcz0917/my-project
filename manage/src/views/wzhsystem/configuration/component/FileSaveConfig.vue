<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">文件保存方式</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">设置文件保存方式</p>
    </Card>

    <!-- 文件保存方式配置 -->
    <Modal
      v-model="openModal"
      title="文件保存方式"
      :mask-closable="false"
      @on-cancel="openModal = false"
      width="400">
      <Form :label-width="80">
        <FormItem label="保存方式：">
          <Select v-model.trim="boardroomConfiguration.configValue" placeholder="请选择保存方式" class="base-config-content">
            <Option v-for="item in fileSaveSource" :value="item.value" :key="item.value">{{item.name}}</Option>
          </Select>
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
    name: "FileSaveConfig",
    data() {
      return {
        fileSaveSource:[
          {
            name:"覆盖原文件",
            value:"OriginalFile"
          },
          {
            name:"个人新文件",
            value:"NewFile"
          }
        ],// 文件保存方式

        openModal:false,
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 会议id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //会议类型
          configNo: "",// 配置编号
          configName: "文件保存方式",// 配置名称
          configValue: "",// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
      }
    },
    props: {

    },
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
              this.boardroomConfiguration.configValue = this.fileSaveSource[0].value;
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
      this.boardroomConfiguration.configNo = this.$store.state.configNos.meetingConfigNos.datum_save_method;
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
