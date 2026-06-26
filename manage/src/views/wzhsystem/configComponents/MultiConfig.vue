<template>
  <Card shadow="" class="base-config-card" :style="isHead ? 'margin-top:-10px;': ''">
    <div style="height:34px;">
      <span class="base-config-name" id="enable_multi_room">多会议室会议配置</span>
      <Select v-model.trim="multipleValue" placeholder="请选择状态" class="base-config-content" :disabled="multipleSelectStatus">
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
    name: "MultiConfig",
    data() {
      return {
        multipleHeader: false, //编辑/取消/保存状态
        multipleSelectStatus: true, // 多会议室状态
        multipleSource:[
          {
            name: "单会议室会议",
            value: "0"
          },
          {
            name: "多会议室会议",
            value: "1"
          },
        ], // 多会议室配置
        multipleValue:"", // 多会议室配置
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
        this.$app
        .post("/paramSystem/updateConfig", {
          configNo: this.$store.state.configNos.systemConfigNos.enable_multi_room,
          configValue: this.multipleValue,
          configName: $("#enable_multi_room").text(),
        }).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error("保存失败");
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
        var param={}
        param.systemConfigList=[this.$store.state.configNos.systemConfigNos.enable_multi_room]
        // 多会议室配置
        this.$app
        .post("/config ", param).then(res => {
          if (res.data.code == 0) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if(item.configValue!=""){
                  this.multipleValue = item.configValue;
                }else{
                  this.multipleValue = this.multipleSource[0].value;
                }
              }
            }) 
           
          }
          this.multipleHeaderBack();
        });
      },
    },
    created() {
      if (this.configObject[this.$store.state.configNos.systemConfigNos.enable_multi_room]) {
        this.multipleValue = this.configObject[this.$store.state.configNos.systemConfigNos.enable_multi_room].configValue;
      }
    }
  }
</script>

<style scoped lang="less">
  @import "config.less";
</style>
