<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">文件发送邮件配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">设置文件发送邮件配置</p>
    </Card>

    <!-- 文件发送邮件配置 -->
     <Modal
        v-model="openModal"
        title="文件发送邮件配置"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="400">
        <Form :label-width="120">
          <FormItem label="文件发送邮件类型：">
            <Select v-model.trim="boardroomConfiguration.configValue" placeholder="请选择命令"
                  class="base-config-content">
              <Option value="1">开启</Option>
              <Option value="0">关闭</Option>
            </Select>
          </FormItem>
        </Form>
        <div slot="footer">
          <Button type="text" @click="openModal = false">取消</Button>
          <Button type="primary" @click="configurationDataSubmit">确定</Button>        
        </div>
    </Modal>
  </Card>
</template>

<script>
export default {
  name: "FileSendMailConfig",
  data() {
    return {
      openModal:false,
      boardroomConfiguration: {// 会议配置对象数据
        configId: "",// 会议配置对象id
        businessId: "",// 会议室id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.boardroom, //会议室类型
        configNo: "",// 配置编号
        configName: "文件发送邮件配置",// 配置名称
        configValue: "0",// 配置内容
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
    configurationDataSubmit() {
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
      // 配置数据
      this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
        // 判断获取数据是否成功
        if (res.data.code == 0) {
          // 判断数据值是否有值
          if (res.data.data && res.data.data.configValue) {
            // 有值则使用数据
            this.boardroomConfiguration = res.data.data;
          } else {
            // 否则使用默认的
            this.boardroomConfiguration.configValue = "0";
          }
          this.openModal = true;
        } else{
          this.$Message.error(res.data.msg);
        }
      });
    },
  },
  created() {
    this.boardroomConfiguration.businessId = this.$route.query.id;
    this.boardroomConfiguration.configNo = this.$store.state.configNos.boardroomConfigNos.enable_file_send_email;
  },
}
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
