<template>
  <Card
    shadow=""
    class="base-config-card"
    :style="isHead ? 'margin-top:-10px;' : ''"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="node_theme_list_config"
        >终端主题列表配置</span
      >
      <Button
        type="primary"
        style="width: 100px; float: right"
        @click="getThemeList"
        icon="arrow-right-c"
        >编辑
      </Button>
    </div>
    <Modal
      v-model="openModal"
      title="终端主题列表配置"
      :mask-closable="false"
      @on-cancel="openModal = false"
      width="550"
    >
      <div style="max-height: 500px; overflow: auto">
        <Form ref="formValidate" :model="nodeThemeObj" :label-width="80">
          <div>
            <Form-item
              v-for="(item, index) in nodeThemeObj.nodeThemeList"
              :key="index"
              :label="'终端主题.' + (index + 1)"
            >
              <Row type="flex">
                <Col span="9">
                  <Form-item
                    :prop="'nodeThemeList.' + index + '.name'"
                    :rules="{
                      required: true,
                      message: '请输入终端主题名称',
                      trigger: 'blur',
                    }"
                  >
                    <Input
                      v-model="item.name"
                      placeholder="请输入终端主题名称"
                    />
                  </Form-item>
                </Col>
                <Col span="9" offset="1">
                  <Form-item
                    :prop="'nodeThemeList.' + index + '.value'"
                    :rules="{
                      required: true,
                      message: '请输入主题值（标识）',
                      trigger: 'blur',
                    }"
                  >
                    <Input
                      v-model="item.value"
                      placeholder="请输入主题值（标识）"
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
        <Button type="primary" @click="setThemeList">确定</Button>
      </div>
    </Modal>
  </Card>
</template>

<script>
export default {
  name: "NodeThemeList",
  data() {
    return {
      openModal: false,
      nodeThemeObj: {
        nodeThemeList: [
          {
            name: "蓝色",
            value: "b",
          }
          // {
          //   name: "红色",
          //   value: "a",
          // },
          // {
          //   name: "曜石黑",
          //   value: "black",
          // },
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
      this.nodeThemeObj.nodeThemeList.splice(index, 1);
    },
    handleAdd() {
      this.nodeThemeObj.nodeThemeList.push({
        name: "",
        value: "",
      });
    },
    setThemeList() {
      this.$app
        .post("/paramSystem/updateConfig", {
          configNo:
            this.$store.state.configNos.systemConfigNos.node_theme_list_config,
          configValue: JSON.stringify(this.nodeThemeObj.nodeThemeList),
          configName: $("#node_theme_list_config").text(),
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
    getThemeList() {
      var param={}
      param.systemConfigList=[this.$store.state.configNos.systemConfigNos.node_theme_list_config]
      this.$app
        .post("/config ", param)
        .then((res) => {
          if (res.data.code == 0) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if (item.configValue != "") {
                  this.nodeThemeObj.nodeThemeList = JSON.parse(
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
  created() {},
};
</script>

<style scoped lang="less">
@import "config.less";
</style>
