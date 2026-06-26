<template>
  <Card
    shadow=""
    class="base-config-card"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="user_login_fail_lock_time">用户登录失败锁定时间（分）</span>
      <Input 
        placeholder="请输入用户登录失败锁定时间" 
        :disabled="mannerSelectStatus" 
        v-model="systemObj.configValue"
        class="base-config-content"
      >
      </Input>
      &nbsp;
      <span v-if="$misc.getSecrecySystem() && systemObj.authorizedStatus != statusEnums.unauthorized.value" :style="'color:' + setStatusFun(systemObj).color">({{ setStatusFun(systemObj).text }})</span>
      <Tooltip v-if="$misc.getSecrecySystem() && systemObj.authorizedStatus == statusEnums.unauthorized.value" transfer placement="top" :content="systemObj.authorizedRemark">
        <span :style="'color:' + setStatusFun(systemObj).color">({{ setStatusFun(systemObj).text }})</span>
      </Tooltip>
      <div v-if="$_isSqAdmin()" style="display: inline">
        <Button
          v-if="isSystemLevelSwitch"
          @click="changeAuthorize"
          style="width: 100px; float: right; margin-left: 20px"
          type="warning"
          :disabled="systemObj.authorizedStatus != statusEnums.authorizing.value"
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
          @click="mannerHeaderEdit"
          icon="arrow-right-c"
          :disabled="systemObj.authorizedStatus == statusEnums.authorizing.value"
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
    name: "UserLoginFailLockTime",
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
          configValue: "",
          // 授权备注
          authorizedRemark: "",
        },
        mannerSelectStatus: true,
        mannerHeader: false, //编辑/取消/保存状态
        statusEnums: {}, // 参数配置授权状态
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
      // 点击授权按钮
      changeAuthorize(){
        this.$refs.authorizeModal.authModal = true;
      },
      // 改变参数配置授权状态
      handleStatusChange(formValidate){
        let params = {
          configNo: this.$store.state.configNos.systemConfigNos.user_login_fail_lock_time,
          authorizedValue: this.systemObj.authorizedValue,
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
            this.$store.state.configNos.systemConfigNos.user_login_fail_lock_time,
          ]
        }).then(res => {
          if (res.data.code == 0 && res.data.data) {
            this.systemObj = res.data.data[0];
          }
        });
      },
      guestHandleSubmit() {
        this.$app
        .post("/paramSystem/updateConfig", {
          configNo: this.$store.state.configNos.systemConfigNos.user_login_fail_lock_time,
          configValue: this.systemObj.configValue,
          configName: $("#user_login_fail_lock_time").text(),
        }).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error("保存失败");
          }
          this.mannerHeaderBack();
        });
      },
    },
    created() {
      this.statusEnums = JSON.parse(sessionStorage.getItem('emums')).systemConfigStatusEnums;
      if (this.configObject[this.$store.state.configNos.systemConfigNos.user_login_fail_lock_time]) {
        this.systemObj = this.configObject[this.$store.state.configNos.systemConfigNos.user_login_fail_lock_time];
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
