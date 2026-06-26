<template>
  <Card
    shadow=""
    class="base-config-card"
    :style="isHead ? 'margin-top:-10px;' : ''"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="meeting_notification_method">通知方式配置</span>
      <Select
        v-model.trim="noticeMannerList.isOpen"
        placeholder="请选择状态"
        :disabled="noticeMannerSelectStatus"
        class="base-config-content"
      >
        <Option value="true">开启</Option>
        <Option value="false">关闭</Option>
      </Select>
      <CheckboxGroup
        style="display: inline-block"
        v-model="noticeMannerList.value"
      >
        <Checkbox
          size="large"
          :disabled="
            noticeMannerSelectStatus || noticeMannerList.isOpen == 'false'
          "
          :label="item.code"
          v-for="(item, index) in remindWay"
          :key="`remind${index}`"
        >
          <span>{{ item.message }}</span>
        </Checkbox>
      </CheckboxGroup>
      <Button
        v-if="noticeMannerHeader"
        @click="noticeMannerHandleSubmit"
        style="width: 100px; float: right; margin-left: 20px"
        type="primary"
        >保存
      </Button>
      <Button
        v-if="noticeMannerHeader"
        @click="guestHeaderBack"
        style="width: 100px; float: right"
        >取消</Button
      >
      <Button
        v-else
        type="primary"
        style="width: 100px; float: right"
        @click="guestHeaderEdit"
        icon="arrow-right-c"
        >编辑
      </Button>
    </div>
  </Card>
</template>

<script>
export default {
  name: "NoticeMannerConfig",
  data() {
    return {
      remindWay: [], // 通知方式内容
      noticeMannerHeader: false, // 编辑/取消/保存状态
      noticeMannerSelectStatus: true, // 可编辑/禁止编辑
      noticeMannerList: { isOpen: "false", value: [] }, // 填写的数据
    };
  },
  props: {
    isHead: {
      type: Boolean,
      default: false,
    },
    configObject: {
      type: Object,
      default: () => ({}),
    },
  },
  methods: {
    // 获取通知方式配置数据
    getNoticeManner() {
      var param={}
      param.systemConfigList=[this.$store.state.configNos.systemConfigNos
      .meeting_notification_method]
      // 通知方式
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
                  this.noticeMannerList = JSON.parse(item.configValue);
                } else {
                  // 否则使用默认的
                  this.noticeMannerList = { isOpen: "false", value: [] };
                }
              }
            }) 
            
          }
        });
    },
    // 通知方式数据提交数据
    noticeMannerHandleSubmit() {
      // 提交修改的数据
      this.$app
        .post("/paramSystem/updateConfig", {
          configNo:
            this.$store.state.configNos.systemConfigNos
              .meeting_notification_method,
          configValue: this.noticeMannerList,
          configName: $("#meeting_notification_method").text(),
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
          // 刷新数据
          this.guestHeaderBack();
        });
    },
    // 头部返回按钮
    guestHeaderBack() {
      this.noticeMannerHeader = false;
      this.noticeMannerSelectStatus = true;
      this.getNoticeManner();
    },
    // 头部编辑按钮
    guestHeaderEdit() {
      this.noticeMannerHeader = true;
      this.noticeMannerSelectStatus = false;
    },
  },
  created() {
    // 加载数据
    if (
      this.configObject[
        this.$store.state.configNos.systemConfigNos.meeting_notification_method
      ]
    ) {
      this.noticeMannerList =
        JSON.parse(this.configObject[
          this.$store.state.configNos.systemConfigNos.meeting_notification_method
        ].configValue);

      if (this.noticeMannerList.isOpen == undefined) {
        this.noticeMannerList = { isOpen: "false", value: [] };
      }
    }
    // 通知方式赋值
    let enums = JSON.parse(sessionStorage.getItem("emums"));
    //微信通知功能暂时不需要
    // delete enums.remindType["wechat"];
    for (let key in enums.remindType) {
      let name = "";
      switch (key) {
        case "email":
          name = "邮箱";
          this.remindWay.push({
            code: enums.remindType[key],
            message: name,
          });
          break;
        case "phone":
          name = "电话";
          this.remindWay.push({
            code: enums.remindType[key],
            message: name,
          });
          break;
        case "sms":
          name = "短信";
          this.remindWay.push({
            code: enums.remindType[key],
            message: name,
          });
          break;
        case "wechat":
          name = "微信";
          this.remindWay.push({
            code: enums.remindType[key],
            message: name,
          });
          break;
        case "dingding":
          name = "钉钉";
          this.remindWay.push({
            code: enums.remindType[key],
            message: name,
          });
          break;
      }
    }
  },
};
</script>

<style scoped lang="less">
@import "config.less";
</style>
