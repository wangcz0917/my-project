<template>
  <Card
    shadow=""
    class="base-config-card"
    :style="isHead ? 'margin-top:-10px;' : ''"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="show_name_method">显示名称方式</span>
      <Select
        v-model.trim="mannerValue"
        placeholder="请选择显示方式"
        class="base-config-content"
        :disabled="mannerSelectStatus"
      >
        <Option
          v-for="item in mannerSource"
          :value="item.value"
          :key="item.value"
          >{{ item.name }}</Option
        >
      </Select>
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
  name: "MannerConfig",
  data() {
    return {
      mannerValue: "", // 显示名称方式的值
      mannerSelectStatus: true, //是否禁用名称方式配置选项
      mannerSource: [
        {
          value: "showName",
          name: "显示名称",
        },
        {
          value: "showNickname",
          name: "显示昵称",
        }
      ], // 显示名称方式配置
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
    //保存显示名称方式配置
    mannerHandleSubmit() {
      this.$app
        .post("/paramSystem/updateConfig", {
          configNo:
            this.$store.state.configNos.systemConfigNos.show_name_method,
          configValue: this.mannerValue,
          configName: $("#show_name_method").text(),
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error("保存失败");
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
      var param={}
      param.systemConfigList=[this.$store.state.configNos.systemConfigNos.show_name_method]
      this.$app
        .post("/config ", param)
        .then((res) => {
          if (res.data.code == 0) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if (item.configValue != "") {
                  this.mannerValue = item.configValue;
                } else {
                  this.mannerValue = this.meetingSource[0].value;
                }
              }
            }) 
            
          }
        });
    },
  },
  created() {
    if (this.configObject[this.$store.state.configNos.systemConfigNos.show_name_method]) {
      this.mannerValue = this.configObject[this.$store.state.configNos.systemConfigNos.show_name_method].configValue;
    }
  },
};
</script>

<style scoped lang="less">
@import "config.less";
</style>
