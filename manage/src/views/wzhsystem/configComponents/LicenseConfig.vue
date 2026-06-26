<template>
<div>
  <Card shadow="" class="base-config-card" :style="isHead ? 'margin-top:-10px;': ''">
    <div style="height:34px;">
      <span class="base-config-name">公钥文件</span>
      <Upload style="display:inline;width:400px;"
              multiple
              action=""
              :before-upload="handleUpload"
              accept=".keystore"
              :format=keystore
              :max-size="2048"
      ><Button icon="ios-cloud-upload-outline" style="width:150px;">选择公钥文件</Button>
      </Upload>
      <Button
        :disabled="licenseFile==null"
        type="success"
        @click="saveLicenseFile(licenseFile)"
        style="float:right;width:100px;margin-top:-38px"
      >上传公钥文件
      </Button>
    </div>
  </Card>

  <Card shadow="" class="base-config-card">
    <div style="height:34px;">
      <span class="base-config-name">授权文件</span>
      <Upload style="display:inline;width:400px;"
              multiple
              action=""
              :before-upload="cliUpload"
              accept=".lic"
              :format=cli
              :max-size="2048"
      ><Button icon="ios-cloud-upload-outline" style="width:150px;">选择授权文件</Button>
      </Upload>
      <Button
        :disabled="cliFile==null"
        type="success"
        @click="saveLicenseFile(cliFile)"
        style="float:right;width:100px;margin-top:-38px"
      >上传授权文件
      </Button>
    </div>
  </Card>
</div>
</template>

<script>
  export default {
    name: "LicenseConfig",
    data() {
      return {
        cliFile:null,// 证书文件
        keystore:[".keystore"],// 公钥文件格式
        cli:[".lic"],// 证书文件格式
        licenseFile:null,
      }
    },
    props: {
      isHead: {
        type: Boolean,
        default: false
      }
    },
    methods: {
      // 上传密钥前
      handleUpload(file){
        this.licenseFile = file;
        return false;
      },
      cliUpload(file){
        this.cliFile = file;
        return false;
      },
      // 授权密钥
      saveLicenseFile(file){
        if(file != null){
          let formData = new FormData();
          formData.append("file", file);
          this.$app.post("system/uploadLicense?r=" + Math.random(), formData)
            .then(res => {
              if (res.data.code == 0) {
                this.$Message.success("上传成功");
                this.licenseFile = null;
                this.cliFile = null;
              }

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
