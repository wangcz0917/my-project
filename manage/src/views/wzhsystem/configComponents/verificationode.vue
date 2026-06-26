<template>
  <Card shadow="" class="base-config-card" :style="isHead ? 'margin-top:-10px;': ''">
    <div style="height:34px;">
      <span class="base-config-name" id="verification_code1">图形码开关</span>
      <Select v-model.trim="passwordObj.isOpenDrawing" @on-change="verificationChange" placeholder="请选择状态" class="base-config-content" :disabled="selectStatus">
        <Option value="true">开启</Option>
        <Option value="false">关闭</Option>
      </Select>

      <Button v-if="header" @click="handleSubmit" style="width:100px; float:right;margin-left:20px;" type="primary">
        保存
      </Button>
      <Button v-if="header" @click="headerBack" style="width:100px;float:right">取消</Button>
      <Button v-else type="primary" style="width:100px; float:right" @click="headerEdit"
              icon="arrow-right-c">编辑
      </Button>
    </div>
  </Card>
</template>

<script>
  export default {
    name: "strongCipher",
    data() {
      return {
        header: false, //编辑/取消/保存状态
        selectStatus: true,
        value: "false", // 开关状态
        passwordObj:{
          isOpenDrawing:"false",
          isOpenStrongCheck:"false",
          pName:'验证码配置'
        }
      }
    },
    props: {
      isHead: {
        type: Boolean,
        default: false
      },
      configObject: {
        type: Object,
        default: () => ({}),
      },
    },
    methods: {
      verificationChange(val){
        this.$emit('verificationChange',val)
      },
      getConfig(){
        var param={}
        param.systemConfigList=[ this.$store.state.configNos.systemConfigNos.verification_code]
        this.$app
        .post("/config ", param)
          .then(res => {
          if (res.data.code == 0) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if(item.configValue!=""){
                  var newBol=JSON.parse(item.configValue);
                  this.passwordObj.isOpenDrawing=newBol.isOpenDrawing + ""
                  this.$emit('verificationChange',this.passwordObj.isOpenDrawing + "")
                  this.passwordObj.isOpenStrongCheck=newBol.isOpenStrongCheck + "";
                }
              }
            }) 
            
          }
        });
      },
      //头部返回按钮
      headerBack() {
        this.header = false;
        this.selectStatus = true;
        this.getConfig()
      },
      //头部编辑按钮
      headerEdit() {
        this.header = true;
        this.selectStatus = false;
      },
      handleSubmit() {
        this.$app
        .post("/paramSystem/updateConfig", {
          configNo: this.$store.state.configNos.systemConfigNos.verification_code,
          configValue: JSON.stringify(this.passwordObj),
          configName: $("#verification_code1").text(),
        }).then(res => {
          if (res.data.code == 0) {
            // this.$emit('saveOk',this.thisPasswordObj)
            this.$Message.success("保存成功");
          } else {
            this.$Message.error("保存失败");
          }
          this.headerBack();
        });
      },
    },
    created() {
      if (
        this.configObject[
          this.$store.state.configNos.systemConfigNos.verification_code
        ]
      ) {
        
        var newBol =
          JSON.parse(this.configObject[
            this.$store.state.configNos.systemConfigNos.verification_code
          ].configValue);
        this.passwordObj.isOpenDrawing=newBol.isOpenDrawing + "";
        this.$emit('verificationChange',this.passwordObj.isOpenDrawing + "");
        this.passwordObj.isOpenStrongCheck=newBol.isOpenStrongCheck + "";
      }
    },
  }
</script>

<style scoped lang="less">
  @import "config.less";
</style>
