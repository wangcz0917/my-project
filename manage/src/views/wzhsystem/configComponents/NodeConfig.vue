<template>
  <Card
    shadow=""
    class="base-config-card"
    :style="isHead ? 'margin-top:-10px;' : ''"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="node_number">终端数量配置</span>
      <Input 
        placeholder="请输入终端数量配置" 
        :disabled="mannerSelectStatus" 
        v-model="mannerValue"
        class="base-config-content"
      >
      </Input>
      <Button
        v-if="mannerHeader"
        @click="mannerHandleSubmit"
        style="width: 100px; float: right; margin-left: 20px"
        type="primary"
      >
        保存
      </Button>
      <Button
        v-if="mannerHeader"
        @click="mannerHeaderBack"
        style="width: 100px; float: right"
        >取消</Button
      >
      <Button
        v-else
        type="primary"
        style="width: 100px; float: right"
        @click="mannerHeaderEdit"
        icon="arrow-right-c"
        >编辑
      </Button>
    </div>
  </Card>
</template>

<script>
export default {
  name: "NodeConfig",
  data() {
    return {
      mannerValue: "", // 终端数量的值
      mannerSelectStatus: true, //是否禁用终端数量配置选项
      mannerHeader: false, //编辑/取消/保存状态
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
    //保存终端数量配置
    mannerHandleSubmit() {
      this.$app
        .post("/paramSystem/updateConfig", {
          configNo:
            this.$store.state.configNos.systemConfigNos.node_number,
          configValue: this.mannerValue,
          configName: $("#node_number").text(),
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error(res.data.msg);
          }
          this.mannerHeaderBack();
        });
    },
    //显示名称方式配置头部返回按钮
    mannerHeaderBack() {
      this.mannerHeader = false;
      this.mannerSelectStatus = true;
      this.getShowNameManner();
    },
    //显示名称方式配置头部编辑按钮
    mannerHeaderEdit() {
      this.mannerHeader = true;
      this.mannerSelectStatus = false;
    },

    //获取显示名称方式配置数据
    getShowNameManner() {
      this.$app
        .post("/paramSystem/getConfig", {
          configNo:
            this.$store.state.configNos.systemConfigNos.node_number,
        })
        .then((res) => {
          if (res.data.code == 0) {
            if (res.data.data.configValue != "") {
              this.mannerValue = res.data.data.configValue;
            } else {
              this.mannerValue = "";
            }
          }
        });
    },
  },
  created() {
    if (this.configObject[this.$store.state.configNos.systemConfigNos.node_number]) {
      this.mannerValue = this.configObject[this.$store.state.configNos.systemConfigNos.node_number].configValue;
    }
  },
};
</script>

<style scoped lang="less">
@import "config.less";
</style>
