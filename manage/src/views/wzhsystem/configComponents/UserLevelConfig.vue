<template>
  <Card
    shadow=""
    class="base-config-card"
    :style="isHead ? 'margin-top:-10px;' : ''"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="user_level_config"
        >{{ UserConfigTitle }}配置</span
      >
      <Button
        type="primary"
        style="width: 100px; float: right"
        @click="getSystemLevelList"
        icon="arrow-right-c"
        >编辑
      </Button>
    </div>
    <Modal
      v-model="openModal"
      :title="UserConfigTitle + '配置'"
      :mask-closable="false"
      @on-cancel="openModal = false"
      width="580"
    >
      <div style="max-height: 500px; overflow: auto">
        <Form ref="formValidate" :model="systemObj" :label-width="100">
          <div>
            <Form-item
              v-for="(item, index) in systemObj.levelConfigOptinosList"
              :key="index"
              :label="UserConfigTitle + (index + 1) + '.'"
            >
              <Row type="flex">
                <Col span="18">
                  <Form-item
                    :prop="'levelConfigOptinosList.' + index + '.optionName'"
                    :rules="{
                      required: true,
                      message: '请输入'+ UserConfigTitle +'名称',
                      trigger: 'blur',
                    }"
                  >
                    <Input
                      v-model="item.optionName"
                      :placeholder="'请输入' + UserConfigTitle + '名称'"
                    />
                  </Form-item>
                </Col>
                <Col span="4" offset="1">
                  <Button type="ghost" @click="handleRemove(index)"
                    >删除</Button
                  >
                </Col>
              </Row>
            </Form-item>
            <Form-item>
              <Row>
                <Col span="19">
                  <Button
                    type="dashed"
                    long
                    @click="handleAdd()"
                    icon="plus-round"
                    >新增</Button
                  >
                </Col>
              </Row>
            </Form-item>
          </div>
        </Form>
      </div>
      <div slot="footer">
        <Button type="text" @click="openModal = false">取消</Button>
        <Button type="primary" @click="setSystemLevelList">确定</Button>
      </div>
    </Modal>
  </Card>
</template>

<script>
export default {
  name: "UserLevelConfig",
  data() {
    return {
      UserConfigTitle: "系统等级配置",
      openModal: false,
      systemObj: {
        levelConfigName: "系统等级配置",
        levelConfigOptinosList: [
          {
            optionName: "非密",
            optionValue: 1,
          }
        ],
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
    // 删除
    handleRemove(index) {
      this.systemObj.levelConfigOptinosList.splice(index, 1);
    },
    handleAdd() {
      this.systemObj.levelConfigOptinosList.push({
        optionName: "",
        optionValue: this.systemObj.levelConfigOptinosList.length + 1,
      });
    },
    setSystemLevelList() {
      this.$app
        .post("/paramSystem/updateConfig", {
          configNo:
            this.$store.state.configNos.systemConfigNos.user_level_config,
          configValue: JSON.stringify(this.systemObj),
          configName: $("#user_level_config").text(),
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.UserConfigTitle = this.systemObj.levelConfigName;
            this.$store.dispatch("getMeetingConfig",{ vm: this})
            this.$Message.success("保存成功");
          } else {
            this.$Message.error("保存失败");
          }
          this.openModal = false;
        });
    },

    //头部返回按钮
    getSystemLevelList() {
      var param={}
      param.systemConfigList=[this.$store.state.configNos.systemConfigNos.user_level_config]
      this.$app
        .post("/config ", param)
        .then((res) => {
          if (res.data.code == 0) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if (item.configValue != "") {
                  this.systemObj = JSON.parse(
                    item.configValue
                  );
                }
                this.openModal = true;
              }
            }) 
            
          }
        });
    },
  },
  created() {
    if (this.configObject[this.$store.state.configNos.systemConfigNos.user_level_config]) {
      this.systemObj = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.user_level_config].configValue);
      this.UserConfigTitle = this.systemObj.levelConfigName;
    }
  },
};
</script>

<style scoped lang="less">
@import "config.less";
</style>
