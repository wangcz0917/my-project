<template>
  <div>
    <Row>
      <Card>
        <p slot="title"><Icon type="ios-list"></Icon> {{ typefaceTitle }}</p>
        <Row>
          <Form
            class="step-form"
            ref="step"
            :model="step"
            :rules="stepRules"
            :label-width="100"
          >
            <FormItem label="字体标题：" prop="title">
              <Input v-model.trim="step.title" placeholder="请输入字体标题" />
            </FormItem>

            <FormItem label="字体文件：" prop="uploadPFile">
              <upload-files
                ref="upload"
                :formatArr="[]"
                :accept="'image/*'"
                :multiple="false"
                @beforeUpload="beforeUpload"
                :boxHeight="145"
                :fileWidth="300"
                :fileHeight="78"
                @onRemove="removeFile"
                :formatData="formatData"
                :editData="editData"
                :isInitDefaultList="false"
              ></upload-files>
            </FormItem>

            <FormItem label="" class="last-item-btn">
              <Button @click="handleBack" style="width: 100px">返回</Button>
              <Button
                :loading="loading"
                @click="handleSubmit"
                style="width: 100px; margin-left: 20px"
                type="primary"
                >保存</Button
              >
            </FormItem>
          </Form>
        </Row>
      </Card>
    </Row>
  </div>
</template>

<script>
import UploadFiles from "@/components/upload-files/upload-files";

export default {
  components: {
    UploadFiles,
  },
  data() {
    const setUploadPFile = (rule, value, callback) => {
      if (!this.uploadPFile && !this.editData.src) {
        callback(new Error("请上传字体文件"));
      } else {
        callback();
      }
    };
    return {
      loading: false,
      formatData:{
        accept: ".ttf,.otf",
        format: "ttf,otf"
      },
      editData: {},
      uploadPFile: null,
      typefaceTitle: "编辑字体",
      step: {
        id: "",
        title: "",
      },
      stepRules: {
        title: [
          { required: true, trigger: "blur", message: "请输入标题" },
          { trigger: "blur", validator: this.$misc.validateInput },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
        uploadPFile: [
          { required: true, trigger: "change", validator: setUploadPFile },
        ],
      },
    };
  },
  methods: {
    handleSubmit() {
      var that = this;
      this.$refs["step"].validate((valid) => {
        if (valid) {
          this.loading = true;
          let formData = new FormData();
          if (!this.editData.src) {
            formData.append("file", this.uploadPFile);
          }
          formData.append("fontName", this.step.title);
          if (this.step.id) {
            formData.append("id", this.step.id);
          }

          this.$app
            .post("/systemFont/save?a=" + Math.random(), formData)
            .then((res) => {
              if (res.data.code == 0) {
                this.$Message.success("保存成功！");
                this.$refs["step"].validate((valid) => {
                  if (valid) {
                    this.$router.push({
                      name: "system-typeface",
                    });
                  }
                });
              } else {
                this.$Message.warning(res.data.msg);
              }
              this.loading = false;
            });
        }
      });
    },
    beforeUpload(file) {
      let that = this;
      that.uploadPFile = file;
      that.$refs.step.validateField("uploadPFile");
    },
    handleBack() {
      this.$router.push({
        name: "system-typeface",
      });
    },
    //移除图片
    removeFile(i) {
      this.uploadPFile = null;
      this.editData = {
        name:"",
        src:""
      }
    },
  },
  created() {
    this.editData = {
      name:"",
      src:""
    };
    if (this.$route.query.id) {
      this.step.id = this.$route.query.id;
      this.step.title = this.$route.query.fontName;
      let filePath = this.$route.query.fontPath;
      let lastDotIndex = filePath.lastIndexOf('.');
      let filePathSuffix = filePath.substr(lastDotIndex + 1);

      this.editData = {
        name: this.$route.query.fontFamilyName +"."+ filePathSuffix,
        src: this.$route.query.fontPath,
      };
    } else {
      this.typefaceTitle = "新增字体";
    }
  },
};
</script>
