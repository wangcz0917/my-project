<template>
  <Card
    shadow=""
    class="base-config-card"
    :style="isHead ? 'margin-top:-10px;' : ''"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="api_param_explain"
        >接口参数说明</span
      >
      <Button
        type="primary"
        style="width: 100px; float: right"
        @click="getSystemList"
        icon="arrow-right-c"
        >编辑
      </Button>
    </div>
    <Modal
      v-model="openModal"
      title="接口参数说明"
      :mask-closable="false"
      @on-cancel="openModal = false"
      width="800"
    >
      <div style="max-height: 500px; overflow: auto">
        <Form ref="formValidate" :model="systemObj" :label-width="100">
          <div>
            <Form-item label="接口参数说明：">
              <Input v-model="systemObj.configValue" type="textarea" :rows="80" placeholder="请输入接口参数说明"></Input>
            </Form-item>
          </div>
        </Form>
      </div>
      <div slot="footer">
        <Button type="text" @click="openModal = false">取消</Button>
        <Button type="primary" @click="setSystemList">确定</Button>
      </div>
    </Modal>
  </Card>
</template>

<script>
export default {
  name: "ApiParamExplain",
  data() {
    return {
      openModal: false,
      systemObj: {
        configValue: ""
      },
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
    setSystemList() {
      this.$app
        .post("/paramSystem/updateConfig", {
          configNo:
            this.$store.state.configNos.systemConfigNos.api_param_explain,
          configValue: this.systemObj.configValue,
          configName: $("#api_param_explain").text(),
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error("保存失败");
          }
          this.openModal = false;
        });
    },

    //头部返回按钮
    getSystemList() {
      var param={}
      param.systemConfigList=[this.$store.state.configNos.systemConfigNos.api_param_explain]
      this.$app
        .post("/config ", param)
        .then((res) => {
          if (res.data.code == 0) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if (item.configValue != "") {
                  this.systemObj.configValue = item.configValue;
                }
              }
            }) 
            this.openModal = true;
          }
        });
    },
  },
  created() {
    if (this.configObject[this.$store.state.configNos.systemConfigNos.api_param_explain]) {
      this.systemObj.configValue = this.configObject[this.$store.state.configNos.systemConfigNos.api_param_explain].configValue;
    }
  },
};
</script>

<style scoped lang="less">
@import "config.less";
</style>
