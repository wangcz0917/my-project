<template>
  <Card shadow="" class="base-config-card" :style="isHead ? 'margin-top:-10px;': ''">
    <div style="height:34px;">
      <span class="base-config-name" id="special_character_switch">特殊字符开关</span>
      <Select v-model.trim="value" placeholder="请选择状态" class="base-config-content" :disabled="selectStatus">
        <Option value="1">开启</Option>
        <Option value="0">关闭</Option>
      </Select>

      <Button v-if="header" @click="handleSubmit" style="width:100px; float:right;margin-left:20px;" type="primary">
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
    name: "SpecialCharacterConfig",
    data() {
      return {
        header: false, //编辑/取消/保存状态
        selectStatus: true,
        value: "0", // 开关状态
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
      getConfig(){
        var param={}
        param.systemConfigList=[this.$store.state.configNos.systemConfigNos.special_character_switch]
        this.$app
        .post("/config ", param).then(res => {
          if (res.data.code == 0) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if(item.configValue!=""){
                  this.value = item.configValue;
                }else{
                  this.value = "0";
                }
              }
            }) 
            
          }
        });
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
      handleSubmit() {
        this.$app
          .post("/paramSystem/updateConfig", {
            configNo: this.$store.state.configNos.systemConfigNos.special_character_switch,
            configValue: this.value,
            configName: $("#special_character_switch").text(),
          }).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
            this.$store.commit("setSpecialCharacterConfig", this.value && this.value == "1");
          } else {
            this.$Message.error("保存失败");
          }
          this.headerBack();
        });
      },
    },
    created() {
      if (
        this.configObject[
          this.$store.state.configNos.systemConfigNos.special_character_switch
        ]
      ) {
        this.value =
          this.configObject[
            this.$store.state.configNos.systemConfigNos.special_character_switch
          ].configValue;
      }
    },
  }
</script>

<style scoped lang="less">
  @import "config.less";
</style>
