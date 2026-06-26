<template>
  <div>
    <Row>
      <Card>
        <p slot="title">
          <Icon type="ios-list"></Icon> {{ materialtitle }}
        </p>
        <Row>
          <Form ref="programInfoForm" :model="programInfo" :rules="programInfoRules" :label-width="100">
            <FormItem label="模板名称：" prop="name">
              <Input v-model.trim="programInfo.name" placeholder="请输入模板名称" />
            </FormItem>
            <FormItem label="模板描述：" prop="remark">
              <Input v-model.trim="programInfo.remark" placeholder="请输入模板描述" />
            </FormItem>
            <FormItem label="模板布局：" prop="layoutPoint">
              <Button @click="openLayoutDialog()">编辑</Button>
            </FormItem>
            <FormItem label="" class="last-item-btn">
              <Button @click="handleBack" style="width: 100px">返回</Button>
              <Button @click="handleSubmit" style="width: 100px; margin-left: 20px" type="primary">保存</Button>
            </FormItem>
          </Form>
        </Row>
      </Card>
    </Row>
    <Modal v-model="layoutDialog" width="1400" title="普通的Modal对话框标题" @on-ok="ok" @on-cancel="cancel">
      <div class="model-content">
        <div id="layout-content"></div>
        <div id="layout-menu">
          <span @click="openCreatedDom('img')">图片</span>
        </div>
      </div>
    </Modal>
  </div>
</template>

<script>
import $ from "jquery";
import 'jquery-ui/ui/widgets/datepicker'; // 只引入 datepicker 组件
import 'jquery-ui/themes/base/all.css'; // 引入 jQuery UI 的样式
export default {
  data() {
    return {
      layoutDialog: false,
      programInfo: {},
      programInfoRules: {
        name: [
          { required: true, trigger: "blur", message: "请输入名称" },
          { trigger: "blur", validator: this.$misc.validateInput },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
      },
    };
  },
  methods: {
    openLayoutDialog() {
      this.layoutDialog = true
      // setTimeout(function(){
      //   $("#layout-content")
      // },2000)
    },
    openCreatedDom(type) {

    },
    ok() {

    },
    cancel() {

    },
    handleSubmit() {
      var that = this;
      this.$refs["programInfoForm"].validate((valid) => {
        if (valid) {
          this.loading = true;
          const data= {}
          this.$app
            .post("/programLayoutDatum/save?a=" + Math.random(), data)
            .then((res) => {
              if (res.data.code == 0) {
                this.$Message.success("保存成功！");
                this.loading = false;
                this.$refs["programInfoForm"].validate((valid) => {
                  if (valid) {
                    this.$router.push({
                      name: "material",
                    });
                  }
                });
              } else {
                this.$Message.warning(res.data.msg);
              }
            });
        }
      });
    },
    handleBack() {
      this.$router.push({
        name: "material",
      });
    },
  },
  created() {
    var data = this.$route.query.data;
    if (data != null && data != "") {
      // this.$app.post("/shoutype/getinfobyid", { pkid: pkid }).then((res) => {
      //   if (res.data.code == 0) {
      //   } else {
      //     this.$Message.error(res.data.msg);
      //   }
      // });
    } else {
      this.materialtitle = "新增布局";
    }
  },
};
</script>
<style lang="less" scoped>
.model-content {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: space-between;
}
/deep/.ivu-modal-body {
  padding: 0;
}
#layout-content {
  width: 960px;
  height: 540px;
}

#layout-menu {
  width: calc(100% - 960px);
  height: 540px;
  border-left: 1px solid #333;
}
</style>