<template>
  <Card shadow="" class="base-config-card" :style="isHead ? 'margin-top:-10px;': ''">
    <div style="height:34px;">
      <span class="base-config-name" id="klk_white_borrow_node">可立控别名白名单</span>
      <Input style="width: 300px" v-model.trim="controlWhite"  :disabled="selectStatus"></Input>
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
    name: "ControlWhiteList",
    data() {
      return {
        controlWhite:"",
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
          configNo: this.$store.state.configNos.systemConfigNos.klk_white_borrow_node,
          configValue: this.controlWhite,
          configName: $("#klk_white_borrow_node").text(),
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
        param.systemConfigList=[this.$store.state.configNos.systemConfigNos.klk_white_borrow_node]
        this.$app
        .post("/config ", param).then(res => {
          if (res.data.code == 0 && res.data.data) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                this.controlWhite = item.configValue;
              }
            }) 
      
          }
        });
      },
    },
    created() {
      if (this.configObject[this.$store.state.configNos.systemConfigNos.klk_white_borrow_node]) {
        this.controlWhite =
          this.configObject[
            this.$store.state.configNos.systemConfigNos.klk_white_borrow_node
          ].configValue;
      }
    },
  }
</script>

<style scoped lang="less">
  @import "config.less";
</style>
