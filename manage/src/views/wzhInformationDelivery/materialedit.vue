<template>
  <div>
    <Row>
      <Card>
        <p slot="title">
          <Icon type="ios-list"></Icon> {{ materialtitle }}
        </p>
        <Row>
          <Form ref="materialInfoForm" :model="materialInfo" :rules="materialInfoRules" :label-width="100">
            <FormItem label="素材名称：" prop="title">
              <Input v-model.trim="materialInfo.title" placeholder="请输入素材名称" />
            </FormItem>
            <FormItem label="素材类型：" prop="type">
              <Select v-model.trim="materialInfo.type" clearable placeholder="请选择素材类型">
                <Option :value="0">图片</Option>
                <Option :value="1">视频</Option>
                <Option :value="2">音频</Option>
              </Select>
            </FormItem>
            <FormItem label="素材类描述：" prop="description">
              <Input v-model.trim="materialInfo.description" placeholder="请输入描述" />
            </FormItem>
            <FormItem v-if="materialInfo.type == 0" label="图片：" prop="file">
              <Input v-model.trim="materialInfo.file" v-show="false"/>
              <Upload :before-upload="beforeUpload" action="#">
                <Button type="ghost" icon="ios-cloud-upload-outline">上传文件</Button>
              </Upload>
            </FormItem>
            <FormItem v-if="materialInfo.type == 2" label="音频：">
            </FormItem>
            <FormItem label="" class="last-item-btn">
              <Button @click="handleBack" style="width: 100px">返回</Button>
              <Button @click="handleSubmit" style="width: 100px; margin-left: 20px" type="primary">保存</Button>
            </FormItem>
          </Form>
        </Row>
      </Card>
    </Row>
  </div>
</template>

<script>
export default {
  data() {
    const setUploadRFile = (rule, value, callback) => {
      if (!this.materialInfo.file) {
        callback(new Error("请选择图片"));
      } else {
        callback();
      }
    };
    return {
      editData: {},
      editMData: {},
      uploadPFile: null,
      uploadMFile: null,
      materialtitle: "编辑素材",
      materialInfo: {
        id: "",
        title: "",
        type: 0,
        remark: ""
      },
      materialInfoRules: {
        title: [
          { required: true, trigger: "blur", message: "请输入名称" },
          { trigger: "blur", validator: this.$misc.validateInput },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
        type: [
          { required: true,  message: "请选择素材类型" },
        ],
        remark: [
          { required: true, trigger: "blur", message: "请输入素材描述" },
        ],
        file: [
          { required: true, trigger: "change", validator: setUploadRFile },
        ],
      },
    };
  },
  methods: {
    beforeUpload(file) {
      this.materialInfo.file = file
      console.log(file)
      return false
    },
    handleSubmit() {
      var that = this;
      this.$refs["materialInfoForm"].validate((valid) => {
        if (valid) {
          this.loading = true;
          let formData = new FormData();
          formData.append("title", that.materialInfo.title);
          formData.append("description", that.materialInfo.description);
          // formData.append("pkid", '');
          formData.append("files", that.materialInfo.file);
          this.$app
            .post("/programLayoutDatum/save?a=" + Math.random(), formData)
            .then((res) => {
              if (res.data.code == 0) {
                this.$Message.success("保存成功！");
                this.loading = false;
                this.$refs["materialInfoForm"].validate((valid) => {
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
    var data = this.$route.query.materialData;
    if (data != null && data != "") {
      this.materialInfo = JSON.parse(JSON.stringify(data))
      // this.$app.post("/shoutype/getinfobyid", { pkid: pkid }).then((res) => {
      //   if (res.data.code == 0) {
      //   } else {
      //     this.$Message.error(res.data.msg);
      //   }
      // });
    } else {
      this.materialtitle = "新增素材";
    }
  },
};
</script>
