<template>
  <Card
    shadow=""
    class="base-config-card"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="ali_yun_call_config" style="width: 130px"
        >阿里云语音消息配置</span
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
      title="阿里云语音消息配置"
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
                >语音accessKeyId：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入语音accessKeyId"
              v-model="defaultConfig.aliyunCallAccessKeyId"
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
                >语音accessSecret：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入语音accessSecret"
              v-model="defaultConfig.aliyunCallAccessSecret"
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
  name: "AlibabaCloudVoice",
  data() {
    return {
      openModal: false,
      defaultConfig: {
        // 语音accessKeyId
        aliyunCallAccessKeyId: "",
        // 语音accessSecret
        aliyunCallAccessSecret: "",
      },
    };
  },
  props: {},
  methods: {
    multipleHeaderEdit() {
      var param={}
      param.systemConfigList=[this.$store.state.configNos.systemConfigNos.ali_yun_call_config]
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
            this.$store.state.configNos.systemConfigNos.ali_yun_call_config,
          configValue: JSON.stringify(this.defaultConfig),
          configName: $("#ali_yun_call_config").text(),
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
