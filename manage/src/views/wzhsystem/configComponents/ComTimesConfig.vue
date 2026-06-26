<template>
  <Card shadow="" class="base-config-card" :style="isHead ? 'margin-top:-10px;': ''">
    <div style="height:34px;">
      <span class="base-config-name" id="com_times_config">COM命令延迟配置</span>
      <InputNumber style="width: 100px" v-model.trim="comTimesConfig" :min="0" :disabled="selectStatus"></InputNumber>
      <span style="text-align: center; display: inline-block; width: 50px">秒</span>
      <Button v-if="header" @click="fileHandleSubmit" style="width:100px; float:right;margin-left:20px;" type="primary">
        保存
      </Button>
      <Button v-if="header" @click="headerBack" style="width:100px;float:right">取消</Button>
      <Button v-else type="primary" style="width:100px; float:right" @click="headerEdit"
              icon="arrow-right-c">编辑
      </Button>
    </div>
  </Card>
</template>

<script>
  export default {
    name: "ComTimesConfig",
    data() {
      return {
        comTimesConfig:2,
        header: false, //编辑/取消/保存状态
        selectStatus: true,
      }
    },
    props: {
      isHead: {
        type: Boolean,
        default: false
      },
      configObject: {
        type: Object,
        default: () => ({}),
      },
    },
    methods: {
      //头部返回按钮
      headerBack() {
        this.header = false;
        this.selectStatus = true;
        this.getValue();
      },
      //头部编辑按钮
      headerEdit() {
        this.header = true;
        this.selectStatus = false;
      },
      fileHandleSubmit() {
        this.$app
        .post("/paramSystem/updateConfig", {
          configNo: this.$store.state.configNos.systemConfigNos.com_times_config,
          configValue: this.comTimesConfig,
          configName: $("#com_times_config").text(),
        }).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error("保存失败");
          }
          this.headerBack();
        });
      },
      getValue() {
        var param={}
        param.systemConfigList=[this.$store.state.configNos.systemConfigNos.com_times_config]
        this.$app
        .post("/config ", param)
        .then(res => {
          if (res.data.code == 0) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                this.comTimesConfig  = Number(item.configValue);
              }
            }) 
    
          }
        });
      },
    },
    created() {
      if (this.configObject[this.$store.state.configNos.systemConfigNos.com_times_config]) {
        this.comTimesConfig =
          Number(this.configObject[
            this.$store.state.configNos.systemConfigNos.com_times_config
          ].configValue);
      }
    },
  }
</script>

<style scoped lang="less">
  @import "config.less";
</style>
