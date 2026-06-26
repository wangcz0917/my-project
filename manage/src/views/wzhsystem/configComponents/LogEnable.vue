<template>
  <Card shadow="" class="base-config-card" :style="isHead ? 'margin-top:-10px;': ''">
    <div style="height:34px;">
      <span class="base-config-name" id="enable_log_record">启用日志记录</span>
      <Select v-model.trim="multipleValue" multiple placeholder="请选择状态" class="base-config-content" :disabled="multipleSelectStatus">
        <Option v-for="item in multipleSource" :value="item.value" :key="item.value">{{item.name}}</Option>
      </Select>
      <Button v-if="multipleHeader" @click="multipleHandleSubmit" style="width:100px; float:right;margin-left:20px;" type="primary">
        保存
      </Button>
      <Button v-if="multipleHeader" @click="multipleHeaderBack" style="width:100px;float:right">取消</Button>
      <Button v-else type="primary" style="width:100px; float:right" @click="multipleHeaderEdit"
              icon="arrow-right-c">编辑
      </Button>
    </div>
  </Card>
</template>

<script>
  export default {
    name: "LogEnable",
    data() {
      return {
        multipleHeader: false, //编辑/取消/保存状态
        multipleSelectStatus: true, // 启用日志记录状态
        multipleSource:[
          {
            name: "管理系统端",
            value: "1"
          },
          {
            name: "参会端",
            value: "2"
          },
          {
            name: "门牌端",
            value: "4"
          },
          {
            name: "大屏端",
            value: "8"
          },
        ], // 启用日志记录配置
        multipleValue:[], // 启用日志记录
        configValue:0,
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
      multipleHandleSubmit() {
        this.configValue = 0;
        this.multipleValue.map((item)=>{
          this.configValue += item;
        })
        
        this.$app
        .post("/paramSystem/updateConfig", {
          configNo: this.$store.state.configNos.systemConfigNos.enable_log_record,
          configValue: this.configValue,
          configName: $("#enable_log_record").text(),
        }).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error(res.data.msg);
          }
          this.multipleHeaderBack();
        });
      },

      //头部返回按钮
      multipleHeaderBack() {
        this.multipleHeader = false;
        this.multipleSelectStatus = true;
      },
      //头部编辑按钮
      multipleHeaderEdit() {
        this.multipleHeader = true;
        this.multipleSelectStatus = false;
      },
      getMultiple(){
        // 启用日志记录配置
        this.$app
        .post("/paramSystem/getConfig", { configNo: this.$store.state.configNos.systemConfigNos.enable_log_record }).then(res => {
          if (res.data.code == 0) {
            if(res.data.data.configValue!=""){
              this.multipleValue = [];
              this.multipleSource.map((item)=>{
                this.multipleValue.push(item.value & res.data.data.configValue);
              })
            }else{
              this.multipleValue = [];
            }
          }
          this.multipleHeaderBack();
        });
      },
    },
    created() {
      if (this.configObject[this.$store.state.configNos.systemConfigNos.enable_log_record]) {
        this.multipleValue = [];
        this.multipleSource.map((item)=>{
          this.multipleValue.push(item.value & this.configObject[this.$store.state.configNos.systemConfigNos.enable_log_record].configValue);
        })
      }
    }
  }
</script>

<style scoped lang="less">
  @import "config.less";

  .base-config-content{
    min-width: 150px;
    width: auto;
  }
</style>
