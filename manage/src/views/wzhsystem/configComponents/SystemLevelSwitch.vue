<template>
  <Card
    shadow=""
    class="base-config-card"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="system_level_switch">{{ systemLevelConfigObj.levelConfigName }}开关</span>
      <Select v-model="systemObj.configValue" class="base-config-content" :disabled="mannerSelectStatus" @on-change="changeConfigValue">
        <Option value="true">开启</Option>
        <Option value="false">关闭</Option>
      </Select>
      &nbsp;
      <span v-if="$misc.getSecrecySystem() && systemObj.authorizedStatus != statusEnums.unauthorized.value" :style="'color:' + setStatusFun(systemObj).color">({{ setStatusFun(systemObj).text }})</span>
      <Tooltip v-if="$misc.getSecrecySystem() && systemObj.authorizedStatus == statusEnums.unauthorized.value" transfer placement="top" :content="systemObj.authorizedRemark">
        <span :style="'color:' + setStatusFun(systemObj).color">({{ setStatusFun(systemObj).text }})</span>
      </Tooltip>
      &nbsp;
      <span class="base-config-tips" v-if="initializedFlag === 'false'">非分保项目，禁止开启。</span>
      <div v-if="$_isSqAdmin()" style="display: inline">
        <Button
          v-if="isSystemLevelSwitch || systemObj.authorizedStatus == statusEnums.authorizing.value"
          @click="changeAuthorize"
          style="width: 100px; float: right; margin-left: 20px"
          type="warning"
          :disabled="systemObj.authorizedStatus != statusEnums.authorizing.value"
        >
          授权
        </Button>
      </div>
      <div v-else  style="display: inline">
        <Button
          v-if="mannerHeader"
          @click="guestHandleSubmit"
          style="width: 100px; float: right; margin-left: 20px"
          type="primary"
        >
          保存
        </Button>
        <Button
          v-if="mannerHeader"
          @click="mannerHeaderBack"
          style="width: 100px; float: right"
          >取消</Button
        >
        <Button
          v-else
          type="primary"
          style="width: 100px; float: right"
          @click="mannerHeaderEdit"
          icon="arrow-right-c"
          :disabled="systemObj.authorizedStatus == statusEnums.authorizing.value || initializedFlag === 'true'"
          >编辑
        </Button>
      </div>
    </div>
    <!-- 授权 -->
    <AuthorizeModal
      ref="authorizeModal"
      @handleStatusChange="handleStatusChange"
      :statusEnums="statusEnums"
      :systemObj="systemObj">
    </AuthorizeModal>
  </Card>
</template>

<script>
  import AuthorizeModal from "@/components/authorizeModal/authorizeModal";
  export default {
    name: "SystemLevelSwitch",
    components: {
      AuthorizeModal
    },
    data() {
      return {
        systemObj:{
          // 配置状态
          authorizedStatus: 1,  
          // 授权内容
          authorizedValue: "",
          // 当前配置值
          configValue: "false",
          // 授权备注
          authorizedRemark: "",
        },
        mannerSelectStatus: true,
        mannerHeader: false, //编辑/取消/保存状态
        initializedFlag:"",  //是否初始化
        systemLevelConfigObj:{},
      }
    },
    props: {
      configObject: {
        type: Object,
        default: () => ({}),
      },
      isSystemLevelSwitch: {
        type: Boolean,
        default: false,
      },
    },
    methods: {
      changeConfigValue(data){
        try {
          this.$emit("changeConfigValue",JSON.parse(data));
        } catch (error) {
          
        }
      },
      setStatusFun(item) {
        let statusObj = {
          color:"#19be6b",
          text:"正常",
        }
        switch (item.authorizedStatus) {
          case this.statusEnums.authorizing.value:
            statusObj.color = "#f90";
            statusObj.text = this.statusEnums.authorizing.name;
            break;

          case this.statusEnums.unauthorized.value:
            statusObj.color = "#ed3f14";
            statusObj.text = this.statusEnums.unauthorized.name;
            break;
      
          default:
            break;
        }

        return statusObj
      },
      // 点击授权按钮
      changeAuthorize(){
        this.$refs.authorizeModal.authModal = true;
      },
      // 改变参数配置授权状态
      handleStatusChange(formValidate){
        let params = {
          configNo: this.$store.state.configNos.systemConfigNos.system_level_switch,
          authorizedValue: this.systemObj.authorizedValue,
          authorizedStatus: formValidate.status,
          authorizedRemark: formValidate.authorizedRemark,
        }
        this.$app.post("/paramSystem/authorize", params).then(res =>{
          if (res.data.code == 0) {
            if (params.authorizedStatus == this.statusEnums.normal.value) {
              sessionStorage.setItem('isSecrecySystem',this.systemObj.authorizedValue);
            }
            this.$emit("isSecrecySystem");
            this.$Message.success("操作成功");
            this.getConfig();
          } else {
            this.$Message.error(res.data.msg);
          }
        })
      },
      //显示名称方式配置头部返回按钮
      mannerHeaderBack() {
        this.mannerHeader = false;
        this.mannerSelectStatus = true;
        this.getConfig();
      },
      //显示名称方式配置头部编辑按钮
      mannerHeaderEdit() {
        this.mannerHeader = true;
        this.mannerSelectStatus = false;
      },
      getConfig(){
        this.$app
        .post("/paramSystem/getConfigList ", {
          configNos: [ 
            // 系统密级
            this.$store.state.configNos.systemConfigNos.system_level_switch,
          ]
        }).then(res => {
          if (res.data.code == 0 && res.data.data) {
            this.systemObj = res.data.data[0];
            this.setSystemText();
          }
        });
      },
      guestHandleSubmit() {
        this.$app
        .post("/paramSystem/updateConfig", {
          configNo: this.$store.state.configNos.systemConfigNos.system_level_switch,
          configValue: this.systemObj.configValue,
          configName: $("#system_level_switch").text(),
        }).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error("保存失败");
          }

          this.$emit("approveLevelSwitch",this.systemObj.configValue);

          this.mannerHeaderBack();
        });
      },
      setSystemText(){
        this.systemObj.systemText = "关闭";
        this.systemObj.originallyText = "关闭";
        if (this.systemObj.configValue == "true") {
          this.systemObj.systemText = "开启";
        }
        if (this.systemObj.authorizedValue == "true") {
          this.systemObj.originallyText = "开启";
        }
      },
    },
    created() {
      this.statusEnums = JSON.parse(sessionStorage.getItem('emums')).systemConfigStatusEnums;
      if (this.configObject[this.$store.state.configNos.systemConfigNos.system_level_switch]) {
        this.systemObj = this.configObject[this.$store.state.configNos.systemConfigNos.system_level_switch];
        this.setSystemText();
      }

      if (this.configObject[this.$store.state.configNos.systemConfigNos.system_level_config]) {
        this.systemLevelConfigObj = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.system_level_config].configValue);
      }

      this.initializedFlag = localStorage.getItem('initializedFlag');
      
      if (!this.$_isSqAdmin() && this.initializedFlag === 'false' && this.systemObj.authorizedStatus != this.statusEnums.authorizing.value) {
        this.mannerHeaderEdit();
      }
    },
  }
</script>

<style scoped lang="less">
  @import "config.less";
  .base-config-name{
    width: 190px;
  }
  .base-config-tips{
    color: #ed3f14;
  }
</style>
