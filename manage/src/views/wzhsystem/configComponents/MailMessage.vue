<template>
  <Card
    shadow=""
    class="base-config-card"
  >
    <div style="height: 34px">
      <span class="base-config-name" style="width: 130px" id="email_message_config"
        >邮件消息配置</span
      >
      <Button
        type="primary"
        style="width: 100px; float: right"
        @click="multipleHeaderEdit"
        icon="arrow-right-c"
        >编辑
      </Button>
    </div>
    <Modal
      v-model="openModal"
      title="邮件消息配置"
      :mask-closable="false"
      @on-cancel="openModal = false"
      width="550"
    >
      <div style="max-height: 500px; overflow: auto;">
        <Form label-position="top">
          <FormItem label="">
            <template slot="label">
              <div style="display: flex; align-items: center">
                <Icon
                  type="help-circled"
                  style="margin-right: 5px"
                  color="#2d8cf0"
                  size="20"
                ></Icon
                >邮箱服务器password：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入邮箱服务器password"
              v-model="defaultConfig.password"
            />
          </FormItem>
          <FormItem label="">
            <template slot="label">
              <div style="display: flex; align-items: center">
                <Icon
                  type="help-circled"
                  style="margin-right: 5px"
                  color="#2d8cf0"
                  size="20"
                ></Icon
                >邮箱服务器userName：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入邮箱服务器userName"
              v-model="defaultConfig.userName"
            />
          </FormItem>
          <FormItem label="">
            <template slot="label">
              <div style="display: flex; align-items: center">
                <Icon
                  type="help-circled"
                  style="margin-right: 5px"
                  color="#2d8cf0"
                  size="20"
                ></Icon
                >Smtp邮箱服务器host：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入Smtp邮箱服务器host"
              v-model="defaultConfig.serverHost"
            />
          </FormItem>
          <FormItem label="">
            <template slot="label">
              <div style="display: flex; align-items: center">
                <Icon
                  type="help-circled"
                  style="margin-right: 5px"
                  color="#2d8cf0"
                  size="20"
                ></Icon
                >邮箱协议：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入邮箱协议"
              v-model="defaultConfig.protocol"
            />
          </FormItem>
          <FormItem label="">
            <template slot="label">
              <div style="display: flex; align-items: center">
                <Icon
                  type="help-circled"
                  style="margin-right: 5px"
                  color="#2d8cf0"
                  size="20"
                ></Icon
                >邮箱服务器端口：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入邮箱协议"
              v-model="defaultConfig.port"
            />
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
  name: "MailMessage",
  data() {
    return {
      openModal: false,
      defaultConfig: {
        // 邮箱服务器password
        password: "",
        // 邮箱服务器userName
        userName: "",
        // Smtp邮箱服务器host
        serverHost: "",
        // 邮箱协议
        protocol: "",
        // 邮箱服务器端口
        port: "",
      },
    };
  },
  props: {},
  methods: {
    multipleHeaderEdit() {
      var param={}
      param.systemConfigList=[this.$store.state.configNos.systemConfigNos.email_message_config]
      this.$app
        .post("/config ", param)
        .then((res) => {
          // 判断获取数据是否成功
          if (res.data.code == 0) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                // 判断数据值是否有值
                if (item.configValue) {
                  // 有值则使用数据
                  this.defaultConfig = JSON.parse(item.configValue);
                }
                this.openModal = true;
              }
            }) 
          
          }
        });
    },

    guestHandleSubmit() {
      // 提交修改的数据
      this.$app
        .post("/paramSystem/updateConfig", {
          configNo:
            this.$store.state.configNos.systemConfigNos.email_message_config,
          configValue: JSON.stringify(this.defaultConfig),
          configName: $("#email_message_config").text(),
        })
        .then((res) => {
          // 判断获取数据是否成功
          if (res.data.code == 0) {
            // 提示
            this.$Message.success("保存成功");
          } else {
            // 提示
            this.$Message.error("保存失败");
          }
          this.openModal = false;
        });

    },
  },
  created() {},
};
</script>

<style scoped lang="less">
@import "config.less";
</style>
