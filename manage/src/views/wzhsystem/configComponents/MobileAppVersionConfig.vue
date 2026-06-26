<template>
  <Card shadow="" class="base-config-card" :style="isHead ? 'margin-left: -10px;' : ''">
    <div style="height:34px;">
      <span class="base-config-name">安卓手机客户端</span>
      <Upload style="display:inline-block;"
              multiple
              action=""
              :before-upload="uploadPadAndroidFileBefor"
              accept=".apk"
              :max-size="2048">
        <Button icon="ios-cloud-upload-outline" style="width:175px;">选择安卓手机客户端</Button>
      </Upload>
      <Input v-model="androidVersion" :disabled="androidVersionStatus" class="base-config-content"></Input>
      <Button
        :disabled="androidFile==null"
        type="success"
        @click="uploadPadAndroidFile(androidFile)"
        :loading="uploadLoading"
        style="float:right;width:100px;padding-left: 10px"
      >上传
      </Button>
      <Button
        :disabled="!apkPath"
        type="info"
        @click="downloadReport"
        :loading="downloadLoading"
        style="float:right;width:100px;margin-right: 10px;"
      >下载
      </Button>
    </div>
  </Card>
</template>

<script>
  export default {
    name: "MobileAppVersionConfig",
    data() {
      return {
        androidFile:null,
        androidVersion:"",
        androidVersionStatus:true,
        apkPath:"",
        uploadLoading:false,
        downloadLoading:false,
        uploadUrl:"",
      }
    },
    props: {
      isHead: {
        type: Boolean,
        default: false
      },
      configObject:{
        type: Object,
        default:() => ({}),
      },
    },
    methods: {
      // 下载文件
      async downloadReport() {
        let data = {
          filePath: this.uploadUrl + this.apkPath,
          name: "安卓手机客户端-" + this.androidVersion + ".apk"
        }
        try { 
          this.downloadLoading = true;
          // 发起网络请求获取数据  
          const response = await fetch(data.filePath);  

          // 检查响应状态码  
          if (!response.ok) {  
            this.downloadLoading = false;
            throw new Error(`HTTP error! status: ${response.status}`);  
          }  
            
          // 将响应数据转换为 Blob 对象  
          const blob = await response.blob();  
            
          // 创建一个指向 Blob 对象的 URL  
          const urlObject = URL.createObjectURL(blob);  
            
          // 创建一个 <a> 标签用于下载  
          const a = document.createElement('a');  
          a.href = urlObject;  
          a.download = data.name;  
          a.style.display = 'none'; // 隐藏 <a> 标签  
            
          document.body.appendChild(a);  
            
          // 触发点击事件以下载文件  
          a.click();  
            
          // 下载完成后移除 <a> 标签并释放 URL 对象  
          document.body.removeChild(a);  
          URL.revokeObjectURL(urlObject);  
          this.downloadLoading = false;
            
        } catch (error) {  
          this.downloadLoading = false;
          console.error('Error downloading file:', error);  
        }  
      },
//上传Pad Android文件之前
      uploadPadAndroidFileBefor(file){
        this.androidFile = file;
        this.androidVersionStatus = false;
        return false;
      },
      //上传安卓手机客户端
      uploadPadAndroidFile(file){
        if(file != null){
          let formData = new FormData();
          formData.append("configNo", this.$store.state.configNos.systemConfigNos.mobile_app_version);
          formData.append("fileVersion", this.androidVersion);
          formData.append("file", file);
          if (!this.androidVersion) {
            this.$Message.error("请输入版本号");
            return
          }
          this.uploadLoading = true;
          this.$app.post("/paramSystem/uploadConfigFileVersion", formData)
            .then(res => {
              if (res.data.code == 0) {
                this.$Message.success("上传成功");
                this.androidVersionStatus = true;
                this.androidFile = null;
              }

              this.uploadLoading = false;

              this.getConfigData();
            });
        }else {
          this.$Message.error("请先选择要上传的文件");
        }
      },
      // 获取配置数据
      getConfigData() {
        // 请求接口获取数据
        var param={}
        param.systemConfigList=[this.$store.state.configNos.systemConfigNos.mobile_app_version]
        this.$app
          .post("/config ", param).then(res => {
          // 判断获取数据是否成功
          if (res.data.code == 0) {

            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                // 判断数据值是否有值
                if (item.configValue) {
                  // 有值则使用数据
                  this.androidVersion = JSON.parse(item.configValue).version;
                  this.apkPath = JSON.parse(item.configValue).path;
                  this.uploadUrl = item.uploadUrl;
                }
              }
            }) 

          
          }
        });
      },
    },
    created() {
      if (this.configObject[this.$store.state.configNos.systemConfigNos.mobile_app_version]) {
        this.androidVersion = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.mobile_app_version].configValue).version;
        this.apkPath = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.mobile_app_version].configValue).path;
        this.uploadUrl = this.configObject[this.$store.state.configNos.systemConfigNos.mobile_app_version].uploadUrl;
      }
    },
  }
</script>

<style scoped lang="less">
  @import "config.less";
</style>
