<template>
  <div class="base-config styleChanges" v-if="isShow">
    <!--通知方式配置-->
    <NoticeMannerConfig :configObject="configObject"></NoticeMannerConfig>
    <!--TCP次数延迟配置-->
    <TcpTimesConfig :configObject="configObject"></TcpTimesConfig>
    <!--特殊字符配置，标准版不显示-->
    <SpecialCharacterConfig v-if="!isStandard" :configObject="configObject"></SpecialCharacterConfig>
    <!--WiFI墨水屏服务IP配置-->
    <WiFiEInkServiceIpConfig :configObject="configObject"></WiFiEInkServiceIpConfig>
    <!-- 图形验证码设置 -->
    <verificationode @verificationChange="verificationChange" :configObject="configObject"></verificationode>
    <!-- 密码强校验开关 -->
    <strongCipher v-if="isStrongCipher=='true'" :configObject="configObject"></strongCipher>
    <!-- com监听配置 -->
    <ComPortConfig :configObject="configObject"></ComPortConfig>
    <!--com口命令次数延迟配置-->
    <ComTimesConfig :configObject="configObject"></ComTimesConfig>
    <!--手机端网址配置-->
    <MobileUrl :configObject="configObject"></MobileUrl>
    <!--可立控白名单-->
    <ControlWhiteList :configObject="configObject"></ControlWhiteList>
    <!--席媒移动盘配置-->
    <DeskMediaDiskConfig :configObject="configObject"></DeskMediaDiskConfig>
    <!--终端主题列表配置-->
    <NodeThemeList></NodeThemeList>
    <!-- 系统等级配置 -->
    <SystemLevelConfig :configObject="configObject"></SystemLevelConfig>
    <!-- 人员等级配置 -->
    <UserLevelConfig :configObject="configObject"></UserLevelConfig>
    <!-- 会议等级配置 -->
    <MeetingLevelConfig :configObject="configObject"></MeetingLevelConfig>
    <!-- 接口参数说明 -->
    <ApiParamExplain :configObject="configObject"></ApiParamExplain>
  </div>
</template>

<script>
import NoticeMannerConfig from "./configComponents/NoticeMannerConfig";
import TcpTimesConfig from "./configComponents/TcpTimesConfig";
import ComTimesConfig from "./configComponents/ComTimesConfig";
import ComPortConfig from "./configComponents/ComPortConfig";
import SpecialCharacterConfig from "./configComponents/SpecialCharacterConfig";
import WiFiEInkServiceIpConfig from "./configComponents/WiFiEInkServiceIpConfig";
import verificationode from "./configComponents/verificationode";
import strongCipher from "./configComponents/strongCipher";
import MobileUrl from "./configComponents/MobileUrl";
import ControlWhiteList from "./configComponents/ControlWhiteList";
import NodeThemeList from "./configComponents/NodeThemeList";
import SystemLevelConfig from "./configComponents/SystemLevelConfig";
import UserLevelConfig from "./configComponents/UserLevelConfig";
import MeetingLevelConfig from "./configComponents/MeetingLevelConfig";
import ApiParamExplain from "./configComponents/ApiParamExplain";
import DeskMediaDiskConfig from "./configComponents/DeskMediaDiskConfig";

export default {
  components: {
    NoticeMannerConfig,
    TcpTimesConfig,
    ComPortConfig,
    SpecialCharacterConfig,
    WiFiEInkServiceIpConfig,
    strongCipher,
    verificationode,
    ComTimesConfig,
    MobileUrl,
    ControlWhiteList,
    NodeThemeList,
    SystemLevelConfig,
    UserLevelConfig,
    MeetingLevelConfig,
    ApiParamExplain,
    DeskMediaDiskConfig,
  },
  data() {
    return {
      // 是否是标准版的
      isStandard: this.$misc.isStandard,
      // 是否显示验证码强校验
      isStrongCipher:'false',
      configObject:{},
      isShow:false,
    };
  },
  mounted(){
  },
  methods: {
    verificationChange(val){
      this.isStrongCipher=val
    },
    getSystemConfig(){
      this.$app
        .post("/paramSystem/getConfigList", 
          {
            configNos: [ 
              // 启用席媒移动盘
              this.$store.state.configNos.systemConfigNos.enabled_media_mobile_disk,
              // 通知方式
              this.$store.state.configNos.systemConfigNos.meeting_notification_method,
              // TCP次数延迟配置
              this.$store.state.configNos.systemConfigNos.tcp_times_config,
              // 特殊字符开关
              this.$store.state.configNos.systemConfigNos.special_character_switch,
              // WiFi墨水屏服务IP配置
              this.$store.state.configNos.systemConfigNos.wifi_eink_service_ip,
              // 登录验证码开关
              this.$store.state.configNos.systemConfigNos.verification_code,
              // COM口监听配置
              this.$store.state.configNos.systemConfigNos.com_port_config,
              // COM命令延迟配置
              this.$store.state.configNos.systemConfigNos.com_times_config,
              // 手机端首页地址
              this.$store.state.configNos.systemConfigNos.mobile_application_index,
              // 可立控白名单
              this.$store.state.configNos.systemConfigNos.klk_white_borrow_node,
              // 系统等级配置
              this.$store.state.configNos.systemConfigNos.system_level_config,
              // 用户等级配置
              this.$store.state.configNos.systemConfigNos.user_level_config,
              // 会议等级配置
              this.$store.state.configNos.systemConfigNos.meeting_level_config,
            ]
          }
        )
        .then(res => {
          if (res.data.code == 0) {
            this.configObject = res.data.data.reduce((acc, item) => {  
              acc[item.configNo] = item;  
              return acc;  
            }, {});
            this.isShow = true;
          }
        })
    }
  },
  created() {
  },
  mounted(){
    this.getSystemConfig();
  },
};
</script>
<style lang="less">
.base-config.styleChanges {
  display: flex;
  flex-shrink: 0;
  flex-wrap: wrap;

  & > div {
    margin-top: 0px !important;
    display: flex;
    width: 50%;
    align-items: center;
    justify-content: space-evenly;
    margin: 5px 0;

    & > div {
      width: 100%;
    }

    & .ivu-card-body>div{
      min-height: 34px !important;
      height: auto !important;
    }
  }

  .alone {
    width: 100%;
    display: block;
  }

  .ivu-card {
    border-radius: 1px;
  }
}

</style>
