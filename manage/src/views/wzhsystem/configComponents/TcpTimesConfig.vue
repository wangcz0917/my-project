<template>
  <Card shadow="" class="base-config-card" :style="isHead ? 'margin-top:-10px;': ''">
    <div style="height:34px;">
      <span class="base-config-name" id="tcp_times_config">TCP次数延迟配置</span>
      <span>升</span>
      <InputNumber style="width: 50px" v-model.trim="tcpTimesConfig.riseTimes" :min="1" :disabled="selectStatus"></InputNumber>
      <span>次</span>
      <span style="margin-left: 10px">降</span>
      <InputNumber style="width: 50px" v-model.trim="tcpTimesConfig.declineTimes" :min="1" :disabled="selectStatus"></InputNumber>
      <span>次</span>
      <span style="margin-left: 10px">停</span>
      <InputNumber style="width: 50px" v-model.trim="tcpTimesConfig.stopTimes" :min="1" :disabled="selectStatus"></InputNumber>
      <span>次</span>
      <InputNumber style="margin-left: 10px; width: 100px" v-model.trim="tcpTimesConfig.latency" :min="0" :disabled="selectStatus"></InputNumber>
      <span style="text-align: center; display: inline-block; width: 50px">毫秒</span>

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
    name: "tcpTimesConfig",
    data() {
      return {
        tcpTimesConfig: {
          riseTimes: 3,
          stopTimes: 3,
          declineTimes: 1,
          latency: 800
        },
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
            configNo: this.$store.state.configNos.systemConfigNos.tcp_times_config,
            configValue: this.tcpTimesConfig,
            configName: $("#tcp_times_config").text(),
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
        param.systemConfigList=[this.$store.state.configNos.systemConfigNos.tcp_times_config]
        this.$app
        .post("/config ", param).then(res => {
          if (res.data.code == 0) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                let value = JSON.parse(item.configValue);
                if (typeof value === "object") {
                  this.tcpTimesConfig = value;
                }
              }
            }) 
            
          }
        });
      },
    },
    created() {
      if (
        this.configObject[
          this.$store.state.configNos.systemConfigNos.tcp_times_config
        ]
      ) {
        this.tcpTimesConfig =
          JSON.parse(this.configObject[
            this.$store.state.configNos.systemConfigNos.tcp_times_config
          ].configValue);
      }
    },
  }
</script>

<style scoped lang="less">
  @import "config.less";
</style>
