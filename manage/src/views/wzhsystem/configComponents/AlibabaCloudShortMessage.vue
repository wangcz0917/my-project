<template>
  <Card
    shadow=""
    class="base-config-card"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="ali_yun_sms_config" style="width: 130px"
        >阿里云短消息配置</span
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
      title="阿里云短消息配置"
      :mask-closable="false"
      @on-cancel="openModal = false"
      width="550"
    >
      <div style="max-height: 500px; overflow: auto;padding-right: 10px;">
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
                >短信accessKeyId：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入短信accessKeyId"
              v-model="defaultConfig.aliYunSmsAccessKeyId"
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
                >短信accessSecret：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入短信accessSecret"
              v-model="defaultConfig.aliYunSmsAccessSecret"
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
                >用户登录：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入用户登录"
              v-model="defaultConfig.aliYunSmsUserLoginCode"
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
                >会议开始确认参会链接：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入会议开始确认参会链接"
              v-model="defaultConfig.aliYunSmsMeetingLinkCode"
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
                >会议审核通知CODE：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入会议审核通知CODE"
              v-model="defaultConfig.aliYunSmsMeetingAuditCode"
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
                >修改手机号模板CODE：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入手机号模板CODE"
              v-model="defaultConfig.aliYunSmsModifyPhoneCode"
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
                >取消会议模板CODE：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入取消会议模板CODE"
              v-model="defaultConfig.aliYunSmsMeetingCancelCode"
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
                >会议开始提醒模板：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入会议开始提醒模板"
              v-model="defaultConfig.aliYunSmsMeetingStartCode"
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
                >短信模板开头名称：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入短信模板开头名称"
              v-model="defaultConfig.aliYunSmsSignName"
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
                >会议审核通过通知CODE：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入会议审核通过通知CODE"
              v-model="defaultConfig.aliYunSmsMeetingAuditOkCode"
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
                >会议审核不通过通知CODE：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入会议审核不通过通知CODE"
              v-model="defaultConfig.aliYunSmsMeetingAuditFailCode"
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
                >修改会议模板CODE：
              </div>
            </template>
            <Input
              type="text"
              placeholder="请输入修改会议模板CODE"
              v-model="defaultConfig.aliYunSmsMeetingChangeCode"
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
  name: "AlibabaCloudShortMessage",
  data() {
    return {
      openModal: false,
      defaultConfig: {
        // 短信accessKeyId
        aliYunSmsAccessKeyId: "",
        // 短信accessSecret
        aliYunSmsAccessSecret: "",
        // 用户登录
        aliYunSmsUserLoginCode: "",
        // 会议开始确认参会链接
        aliYunSmsMeetingLinkCode: "",
        // 会议审核通知CODE
        aliYunSmsMeetingAuditCode: "",
        // 修改手机号模板CODE
        aliYunSmsModifyPhoneCode: "",
        // 取消会议模板CODE
        aliYunSmsMeetingCancelCode: "",
        // 会议开始提醒模板
        aliYunSmsMeetingStartCode: "",
        // 短信模板开头名称
        aliYunSmsSignName: "",
        // 会议审核通过通知CODE
        aliYunSmsMeetingAuditOkCode: "",
        // 会议审核不通过通知CODE
        aliYunSmsMeetingAuditFailCode: "",
        // 修改会议模板CODE
        aliYunSmsMeetingChangeCode: "",
      },
    };
  },
  props: {},
  methods: {
    multipleHeaderEdit() {
      var param={}
      param.systemConfigList=[this.$store.state.configNos.systemConfigNos.ali_yun_sms_config]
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
            this.$store.state.configNos.systemConfigNos.ali_yun_sms_config,
          configValue: JSON.stringify(this.defaultConfig),
          configName: $("#ali_yun_sms_config").text(),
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
