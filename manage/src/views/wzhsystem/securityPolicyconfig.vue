<template>
  <div class="base-config securityPolicyconfig" v-if="isShow">
    <!--启用系统等级开关-->
    <SystemLevelSwitch
      :isSystemLevelSwitch="isSystemLevelSwitch" 
      @isSecrecySystem="isSecrecySystem" 
      :configObject="configObject"
      @approveLevelSwitch="approveLevelSwitch"
      @changeConfigValue="changeConfigValue">
    </SystemLevelSwitch>
    <!--系统密级-->
    <SystemLeve 
      v-if="isShowSystemLeve || isSystemLevelSwitch" 
      :isSystemLevelSwitch="isSystemLevelSwitch" 
      :configObject="configObject">
    </SystemLeve>
    <!--用户登录失败次数-->
    <PasswordErrorTime :isSystemLevelSwitch="isSystemLevelSwitch" :configObject="configObject"></PasswordErrorTime>
    <!--用户登录失败锁定时间-->
    <UserLoginFailLockTime :isSystemLevelSwitch="isSystemLevelSwitch" :configObject="configObject"></UserLoginFailLockTime>
    <!--用户密码过期时间-->
    <PasswordExpire :isSystemLevelSwitch="isSystemLevelSwitch" :configObject="configObject"></PasswordExpire>
    <!--用户登陆超时时间-->
    <UserLoginExpire :isSystemLevelSwitch="isSystemLevelSwitch" :configObject="configObject"></UserLoginExpire>
    <!--日志备份路径-->
    <LogBackupPath :isSystemLevelSwitch="isSystemLevelSwitch" :configObject="configObject"></LogBackupPath>
    <!--日志备份大小-->
    <LogBackupSize :isSystemLevelSwitch="isSystemLevelSwitch" :configObject="configObject"></LogBackupSize>
    <!--日志转存路径-->
    <LogDumpPath :isSystemLevelSwitch="isSystemLevelSwitch" :configObject="configObject"></LogDumpPath>
    <!--系统管理员设备配置-->
    <XtadminLoginConfig v-if="isShowSystemLeve || isSystemLevelSwitch" :isSystemLevelSwitch="isSystemLevelSwitch" :configObject="configObject"></XtadminLoginConfig>
    <!--审计管理员设备配置-->
    <SjadminLoginConfig v-if="isShowSystemLeve || isSystemLevelSwitch" :isSystemLevelSwitch="isSystemLevelSwitch" :configObject="configObject"></SjadminLoginConfig>
    <!--授权管理员设备配置-->
    <SqadminLoginConfig v-if="isShowSystemLeve || isSystemLevelSwitch" :isSystemLevelSwitch="isSystemLevelSwitch" :configObject="configObject"></SqadminLoginConfig>
    <!--用户密码策略-->
    <UserPasswordStrategy v-if="isShowSystemLeve || isSystemLevelSwitch" :isSystemLevelSwitch="isSystemLevelSwitch" :configObject="configObject"></UserPasswordStrategy>
  </div>
</template>

<script>
import SystemLeve from "./configComponents/SystemLeve";
import PasswordExpire from "./configComponents/PasswordExpire";
import UserLoginExpire from "./configComponents/UserLoginExpire";
import PasswordErrorTime from "./configComponents/PasswordErrorTime";
import SystemLevelSwitch from "./configComponents/SystemLevelSwitch";
import LogBackupPath from "./configComponents/LogBackupPath";
import LogBackupSize from "./configComponents/LogBackupSize";
import LogDumpPath from "./configComponents/LogDumpPath";
import UserPasswordStrategy from "./configComponents/UserPasswordStrategy";
import XtadminLoginConfig from "./configComponents/XtadminLoginConfig";
import SjadminLoginConfig from "./configComponents/SjadminLoginConfig";
import SqadminLoginConfig from "./configComponents/SqadminLoginConfig";
import UserLoginFailLockTime from "./configComponents/UserLoginFailLockTime";
export default {
  components: {
    SystemLeve,
    PasswordExpire,
    UserLoginExpire,
    PasswordErrorTime,
    SystemLevelSwitch,
    LogBackupPath,
    LogBackupSize,
    LogDumpPath,
    UserPasswordStrategy,
    XtadminLoginConfig,
    SjadminLoginConfig,
    SqadminLoginConfig,
    UserLoginFailLockTime,
  },
  data() {
    return {
      configObject:{},
      isShow:false,
      // 是否启用系统等级开关
      isSystemLevelSwitch:false,
      // 是否显示系统密级
      isShowSystemLeve:true,
    };
  },
  methods: {
    // 修改系统等级配置，实事显示关闭系统密级
    changeConfigValue(data){
      this.isSystemLevelSwitch = data;
      this.isShowSystemLeve = data;
    },
    // 审核时启用系统等级开关
    approveLevelSwitch(data){
      data = JSON.parse(data);
      this.isSystemLevelSwitch = data;
    },
    isSecrecySystem(){
      this.isSystemLevelSwitch = this.$misc.getSecrecySystem();
    },
    getSystemConfig(){
      this.$app
        .post("/paramSystem/getConfigList", 
          {
            configNos: [ 
              // 系统密级配置
              this.$store.state.configNos.systemConfigNos.system_level_config,
              // 用户登录失败次数
              this.$store.state.configNos.systemConfigNos.user_login_fail_time,
              // 用户登录失败锁定时间
              this.$store.state.configNos.systemConfigNos.user_login_fail_lock_time,
              // 系统密级
              this.$store.state.configNos.systemConfigNos.system_level,
              // 用户密码过期时间
              this.$store.state.configNos.systemConfigNos.user_password_expire,
              // 用户登陆超时时间
              this.$store.state.configNos.systemConfigNos.user_login_expire,
              // 启用系统等级开关
              this.$store.state.configNos.systemConfigNos.system_level_switch,
              // 用户密码策略
              this.$store.state.configNos.systemConfigNos.user_password_strategy,
              // 用户等级配置
              this.$store.state.configNos.systemConfigNos.user_level_config,
              // 日志备份路径
              this.$store.state.configNos.systemConfigNos.log_backup_path,
              // 日志备份大小
              this.$store.state.configNos.systemConfigNos.log_backup_size,
              // 日志转存路径
              this.$store.state.configNos.systemConfigNos.log_dump_path,
              // 系统管理员设备配置
              this.$store.state.configNos.systemConfigNos.xtadmin_login_device_config,
              // 审计管理员设备配置
              this.$store.state.configNos.systemConfigNos.sjadmin_login_device_config,
              // 授权管理员设备配置
              this.$store.state.configNos.systemConfigNos.sqadmin_login_device_config,
              // 系统初始化完成标记
              this.$store.state.configNos.systemConfigNos.system_initialized_flag,
            ]
          }
        )
        .then(res => {
          if (res.data.code == 0) {
            this.configObject = res.data.data.reduce((acc, item) => {  
              switch (item.configNo) {
                case this.$store.state.configNos.systemConfigNos.system_initialized_flag:
                    localStorage.setItem('initializedFlag',item.configValue)
                  break;
              
                default:
                  break;
              }
              acc[item.configNo] = item;  
              return acc;  
            }, {});

            try {
              
              if (this.configObject[this.$store.state.configNos.systemConfigNos.system_level_switch]) {
                if (this.configObject[this.$store.state.configNos.systemConfigNos.system_level_switch].authorizedValue) {
                  this.isShowSystemLeve = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.system_level_switch].authorizedValue);
                } else{
                this.isShowSystemLeve = false;

                }
                
              }
            } catch (error) {
              
            }


            this.isShow = true;
          }
        })
    }
  },
  created() {
    this.getSystemConfig();
    this.isSystemLevelSwitch = this.$misc.getSecrecySystem();
  }
};
</script>
<style lang="less">
.base-config{
  .ivu-card{
    border-radius: 1px;
  }
}

.securityPolicyconfig{
  overflow: auto;
  height: 665px;
}
</style>
