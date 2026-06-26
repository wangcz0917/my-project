<template>
  <Card shadow="" class="base-config-card" :style="isHead ? 'margin-top:-10px;': ''">
    <div style="height:34px;">
      <span class="base-config-name">终端领用资源</span>
      <Upload style="display:inline-block;"
              multiple
              action=""
              :before-upload="uploadPadPageFileBefor"
              accept=".zip"
              :max-size="2048"
      ><Button icon="ios-cloud-upload-outline" style="width:150px;">选择终端领用资源</Button>
      </Upload>
      <Button
        :disabled="pageFile==null"
        type="success"
        :loading="uploadLoading"
        @click="uploadPadPageFile(pageFile)"
        style="float:right;width:100px"
      >上传资源
      </Button>
    </div>
  </Card>
</template>

<script>
  export default {
    name: "BorrowConfig",
    data() {
      return {
        pageFile:null,
        uploadLoading:false,
      }
    },
    props: {
      isHead: {
        type: Boolean,
        default: false
      }
    },
    methods: {
      // 上传终端领用资源之前
      uploadPadPageFileBefor(file){
        this.pageFile = file;
        return false;
      },

      //上传终端领用资源
      uploadPadPageFile(file){
        if(file != null){
          this.uploadLoading = true
          let formData = new FormData();
          formData.append("file", file);
          this.$app.post("paraConfig/uploadBorrowReturnPageFile?r=" + Math.random(), formData)
            .then(res => {
              if (res.data.code == 0) {
                this.$Message.success("上传成功");
                this.pageFile = null;
              } else {
                // 提示失败信息
                this.$Message.error(res.data.msg);
                this.pageFile = null;
              }
              this.uploadLoading = false
            });
        }else {
          this.$Message.error("请先选择要上传的文件");
        }
      },

    },
    created() {

    },
  }
</script>

<style scoped lang="less">
  @import "config.less";
</style>
