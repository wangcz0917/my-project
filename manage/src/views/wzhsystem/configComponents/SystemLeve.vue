<template>
  <Card
    shadow=""
    class="base-config-card"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="system_level">{{ systemLevelConfigObj.levelConfigName }}</span>
      <Select v-model="systemLevelObj.configValue" class="base-config-content" :disabled="mannerSelectStatus">
        <Option v-for="item in systemLevelConfigObj.levelConfigOptinosList" :value="item.optionValue" :key="item.optionValue">{{ item.optionName }}</Option>
      </Select>
      &nbsp;
      <span v-if="$misc.getSecrecySystem() && systemLevelObj.authorizedStatus != statusEnums.unauthorized.value" :style="'color:' + setStatusFun(systemLevelObj).color">({{ setStatusFun(systemLevelObj).text }})</span>
      <Tooltip v-if="$misc.getSecrecySystem() && systemLevelObj.authorizedStatus == statusEnums.unauthorized.value" transfer placement="top" :content="systemLevelObj.authorizedRemark">
        <span :style="'color:' + setStatusFun(systemLevelObj).color">({{ setStatusFun(systemLevelObj).text }})</span>
      </Tooltip>
      <div v-if="$_isSqAdmin()" style="display: inline">
        <Button
          v-if="isSystemLevelSwitch"
          @click="changeAuthorize"
          style="width: 100px; float: right; margin-left: 20px"
          type="warning"
          :disabled="systemLevelObj.authorizedStatus != statusEnums.authorizing.value"
        >
          授权
        </Button>
      </div>
      <div v-else style="display: inline">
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
          :disabled="systemLevelObj.authorizedStatus == statusEnums.authorizing.value || initializedFlag === 'true'"
          @click="mannerHeaderEdit"
          icon="arrow-right-c"
          >编辑
        </Button>
      </div>
    </div>
    <!-- 授权 -->
    <AuthorizeModal
      ref="authorizeModal"
      @handleStatusChange="handleStatusChange"
      :statusEnums="statusEnums"
      :systemObj="systemLevelObj">
    </AuthorizeModal>
  </Card>
</template>

<script>
  import AuthorizeModal from "@/components/authorizeModal/authorizeModal";
  export default {
    components: {
      AuthorizeModal
    },
    name: "SystemLeve",
    data() {
      return {
        systemLevelObj:{
          // 配置状态
          authorizedStatus: 1,  
          // 授权内容
          authorizedValue: "",
          // 当前配置值
          configValue: "",
          // 授权备注
          authorizedRemark: "",
        },
        systemLevelConfigObj: {
          levelConfigName: "系统等级配置",
          levelConfigOptinosList: [
            {
              optionName: "非密",
              optionValue: 1,
            }
          ],
        },
        mannerSelectStatus: true,
        mannerHeader: false, //编辑/取消/保存状态
        statusEnums:{},     // 参数配置授权状态
        initializedFlag:"",   // 是否初始化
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
      // 改变参数配置授权状态
      handleStatusChange(formValidate){
        let params = {
          configNo: this.$store.state.configNos.systemConfigNos.system_level,
          authorizedValue: this.systemLevelObj.authorizedValue,
          authorizedStatus: formValidate.status,
          authorizedRemark: formValidate.authorizedRemark,
        }
        this.$app.post("/paramSystem/authorize", params).then(res =>{
          if (res.data.code == 0) {
            this.$Message.success("操作成功");
            this.getConfig();
          } else {
            this.$Message.error(res.data.msg);
          }
        })
      },
      // 点击授权按钮
      changeAuthorize(){
        this.$refs.authorizeModal.authModal = true;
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
            this.$store.state.configNos.systemConfigNos.system_level,
          ]
        }).then(res => {
          if (res.data.code == 0 && res.data.data) {
            this.systemLevelObj = res.data.data[0];
            this.systemLevelObj.configValue = this.systemLevelObj.configValue? Number(this.systemLevelObj.configValue): this.systemLevelConfigObj.levelConfigOptinosList[this.systemLevelConfigObj.levelConfigOptinosList.length-1].optionValue
          }
        });
      },
      guestHandleSubmit() {
        this.$app
        .post("/paramSystem/updateConfig", {
          configNo: this.$store.state.configNos.systemConfigNos.system_level,
          configValue: this.systemLevelObj.configValue,
          configName: $("#system_level").text(),
        }).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error("保存失败");
          }
          this.mannerHeaderBack();
        });
      },
      setSystemText(){
        this.systemLevelConfigObj.levelConfigOptinosList.map((item)=>{
          if (item.optionValue == this.systemLevelObj.configValue) {
            this.systemLevelObj.systemText = item.optionName;
          }

          if (item.optionValue == this.systemLevelObj.authorizedValue) {
            this.systemLevelObj.originallyText = item.optionName;
          }
        })
      },
    },
    created() {
      this.statusEnums = JSON.parse(sessionStorage.getItem('emums')).systemConfigStatusEnums;

      if (this.configObject[this.$store.state.configNos.systemConfigNos.system_level_config]) {
        this.systemLevelConfigObj = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.system_level_config].configValue);
      }

      if (this.configObject[this.$store.state.configNos.systemConfigNos.system_level]) {
        this.systemLevelObj = this.configObject[this.$store.state.configNos.systemConfigNos.system_level];

        this.systemLevelObj.configValue = this.systemLevelObj.configValue? Number(this.systemLevelObj.configValue): this.systemLevelConfigObj.levelConfigOptinosList[this.systemLevelConfigObj.levelConfigOptinosList.length-1].optionValue;

        this.setSystemText();
      }

      this.initializedFlag = localStorage.getItem('initializedFlag');

      if (!this.$_isSqAdmin() && this.initializedFlag === 'false' && this.systemLevelObj.authorizedStatus != this.statusEnums.authorizing.value) {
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
</style>
