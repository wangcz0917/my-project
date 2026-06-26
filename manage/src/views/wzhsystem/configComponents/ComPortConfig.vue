<template>
  <Card shadow="" class="base-config-card">
    <div style="height:34px;">
      <span class="base-config-name" id="com_port_config">COM口监听配置</span>
      <Select v-model.trim="comPort.enable" placeholder="请选择状态" class="base-config-content" :disabled="selectStatus" @on-change="change">
        <Option value="false">关闭</Option>
        <Option value="true">开启</Option>
      </Select>
      <div v-if="comPort.enable == 'true'" style="display: inline-block">
        <span style="text-align: center; display: inline-block; width: 80px;">端口名称</span>
        <Input v-model="comPort.comPort" :min="1" style="width: 100px;" :disabled="selectStatus"/>

        <span style="text-align: center; display: inline-block; width: 80px;">波特率</span>
        <Input v-model="comPort.baudRate" :min="1" style="width: 100px;" :disabled="selectStatus"/>
      </div>

      <Button v-if="header" @click="remoteHandleSubmit" style="width:100px; float:right;margin-left:20px;" type="primary">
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
    name: "comPortConfig",
    data() {
      return {
        selectStatus: true,
        header: false, //编辑/取消/保存状态
        comPort: {
          enable: "false",
          comPort: "com1",
          baudRate:"9600"
        },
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
      change() {

      },
      //头部返回按钮
      headerBack() {
        this.header = false;
        this.selectStatus = true;
        this.getConfig();
      },
      //头部编辑按钮
      headerEdit() {
        this.header = true;
        this.selectStatus = false;
      },
      remoteHandleSubmit() {
        this.$app
        .post("/paramSystem/updateConfig", {
          configNo: this.$store.state.configNos.systemConfigNos.com_port_config,
          configValue: this.comPort,
          configName: $("#com_port_config").text(),
        }).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功，请联系管理员重启服务");
          } else {
            this.$Message.error("保存失败");
          }
          this.headerBack();
        });
      },
      getConfig(){
        var param={}
        param.systemConfigList=[this.$store.state.configNos.systemConfigNos.com_port_config]
        this.$app
        .post("/config ", param)
        .then(res => {
          if(res.data.data){
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                this.comPort = JSON.parse(item.configValue);
                this.comPort.enable = this.comPort.enable + "";
              }
            }) 
      
          }
        });
      },
    },
    created() {
      if (this.configObject[this.$store.state.configNos.systemConfigNos.com_port_config]) {
        this.comPort =
          JSON.parse(this.configObject[
            this.$store.state.configNos.systemConfigNos.com_port_config
          ].configValue);
        this.comPort.enable = this.comPort.enable + "";
      }
    },
  }
</script>

<style scoped lang="less">
  @import "config.less";
  .red-num /deep/ input {
    color: red;
  }
</style>
