<template>
  <Card shadow="" class="base-config-card" :style="isHead ? 'margin-left: -10px;' : ''">
    <div style="height:34px;">
      <span class="base-config-name">门牌客户端</span>
      <Upload style="display:inline-block;"
              multiple
              action=""
              :before-upload="uploadFileBefor"
              accept=".apk"
              :max-size="2048">
        <Button icon="ios-cloud-upload-outline" style="width:175px;">选择门牌客户端</Button>
      </Upload>
      <Input v-model="doorplateVersion" :disabled="doorplateVersionStatus" class="base-config-content"></Input>
      <Button
        :disabled="doorplateFile==null"
        type="success"
        @click="uploadFile(doorplateFile)"
        style="float:right;width:100px;padding-left: 10px"
        :loading="uploadLoading"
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
    name: "WindwosVersionConfig",
    data() {
      return {
        doorplateFile:null,
        doorplateVersion:"",
        doorplateVersionStatus:true,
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
          filePath: this.apkPath,
          name: "门牌客户端-" + this.doorplateVersion + ".apk"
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
      //上传文件之前
      uploadFileBefor(file){
        this.doorplateFile = file;
        this.doorplateVersionStatus = false;
        return false;
      },
      //上传门牌客户端
      uploadFile(file){
        if(file != null){
          let formData = new FormData();
          formData.append("configNo", this.$store.state.configNos.systemConfigNos.doorplate_app_version);
          formData.append("fileVersion", this.doorplateVersion);
          formData.append("file", file);
          if (!this.doorplateVersion) {
            this.$Message.error("请输入版本号");
            return
          }
          this.uploadLoading = true;
          this.$app.post("/paramSystem/uploadConfigFileVersion", formData)
            .then(res => {
              if (res.data.code == 0) {
                this.$Message.success("上传成功");
                this.doorplateVersionStatus = true;
                this.doorplateFile = null;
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
        var param={}
        param.systemConfigList=[this.$store.state.configNos.systemConfigNos.doorplate_app_version]
        // 请求接口获取数据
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
                  this.version = JSON.parse(item.configValue).version;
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
      if (this.configObject[this.$store.state.configNos.systemConfigNos.doorplate_app_version]) {
        this.doorplateVersion = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.doorplate_app_version].configValue).version;
        this.apkPath = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.doorplate_app_version].configValue).path;
        this.uploadUrl = this.configObject[this.$store.state.configNos.systemConfigNos.doorplate_app_version].uploadUrl;
      }
    },
  }
</script>

<style scoped lang="less">
  @import "config.less";
</style>
