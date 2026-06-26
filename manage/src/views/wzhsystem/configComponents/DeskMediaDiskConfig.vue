<template>
  <Card shadow="" class="base-config-card" :style="isHead ? 'margin-top:-10px;': ''">
    <div style="height:34px;">
      <span class="base-config-name" id="enabled_media_mobile_disk">席媒移动盘配置</span>
      <Select v-model.trim="deskMediaDiskEnabled" placeholder="请选择状态" :disabled="newlineSelectStatus"
              class="base-config-content">
        <Option value="1">开启</Option>
        <Option value="0">关闭</Option>
      </Select>
      <Button v-if="newlineHeader" @click="handleSubmit" style="width:100px; float:right;margin-left:20px;"
              type="primary">保存
      </Button>
      <Button v-if="newlineHeader" @click="guestHeaderBack" style="width:100px;float:right">取消</Button>
      <Button v-else type="primary" style="width:100px; float:right" @click="guestHeaderEdit"
              icon="arrow-right-c">编辑
      </Button>
    </div>
  </Card>
</template>

<script>
export default {
  name: "DeskMediaDiskConfig",
  data() {
    return {
      newlineHeader: false, // 编辑/取消/保存状态
      newlineSelectStatus: true,// 可编辑/禁止编辑
      deskMediaDiskEnabled: "0",// 填写的数据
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
    // 获取配置数据
    getConfigData() {
      var param={}
      param.systemConfigList=[this.$store.state.configNos.systemConfigNos.enabled_media_mobile_disk]
      // 请求接口获取数据
      this.$app
        .post("/config ", param).then(res => {
        // 判断获取数据是否成功
        if (res.data.code == 0) {
          var systemConfigList=res.data.data.systemConfigList
          systemConfigList.map(item=>{
            if(param.systemConfigList.indexOf(item.configNo)>-1){
              // 判断数据值是否有值
              if (item.configValue) {
                // 有值则使用数据
                this.deskMediaDiskEnabled = item.configValue;
              } else {
                // 否则使用默认的
                this.deskMediaDiskEnabled = "0";
              }
            }
          }) 
          
        }
      });
    },
    // 配置数据提交数据
    handleSubmit() {
      // 提交修改的数据
      this.$app
        .post("/paramSystem/updateConfig", {
          configNo: this.$store.state.configNos.systemConfigNos.enabled_media_mobile_disk,
          configValue: this.deskMediaDiskEnabled,
          configName: $("#enabled_media_mobile_disk").text(),
        }).then(res => {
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
      this.newlineHeader = false;
      this.newlineSelectStatus = true;
      this.getConfigData();
    },
    // 头部编辑按钮
    guestHeaderEdit() {
      this.newlineHeader = true;
      this.newlineSelectStatus = false;
    },
  },
  created() {
    if (this.configObject[this.$store.state.configNos.systemConfigNos.enabled_media_mobile_disk]) {
      this.deskMediaDiskEnabled = this.configObject[this.$store.state.configNos.systemConfigNos.enabled_media_mobile_disk].configValue;
    }
  },
}
</script>

<style scoped lang="less">
@import "config.less";
</style>
