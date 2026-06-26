<template>
  <div class="roomConfig">
    <Card class="configContent" :bordered="false" :dis-hover="true" :padding="isRoom?0:16">
      <!-- --------------------会议类型和会议列表配置参数---------------------------- -->
      <!-- 传入的isMeeting是会议列表参数配置没有的，但是要在会议列表中看到会议类型配置的参数，根据isMeeting来禁用配置 -->
      <!-- 会议最小单位配置 -->
      <LeastUnitConfig v-if="isMeeting || isMeetingtemplate" :isMeeting="isMeeting"></LeastUnitConfig>
      <!-- 设备主题配置 -->
      <!-- <DeviceTheme v-if="isMeeting|| isMeetingtemplate"></DeviceTheme> -->
      <!-- pad主题配置 -->
      <!-- <PadTheme v-if="isMeeting|| isMeetingtemplate"></PadTheme> -->
      <!-- 大屏主题 -->
      <!-- <ScreenTheme v-if="isMeeting|| isMeetingtemplate"></ScreenTheme> -->
      <!-- 主题配置 -->
      <ThemeConfig v-if="isMeeting|| isMeetingtemplate"></ThemeConfig>
      <!-- 会议预开始配置 -->
      <PrepareConfig v-if="isMeeting || isMeetingtemplate" :isMeeting="isMeeting" :configObject="configObject"></PrepareConfig>
      <!-- 计时器配置 -->
      <!-- <CountDownConfig v-if="isMeeting || isMeetingtemplate"></CountDownConfig> -->
      <!-- 文件水印配置 -->
      <FileWatermarkConfig v-if="isMeeting || isMeetingtemplate" :configObject="configObject"></FileWatermarkConfig>
      <!-- 开启资料查看权限 -->
      <IsOpenFile v-if="isMeeting || isMeetingtemplate" :configObject="configObject"></IsOpenFile>
      <!-- 启动会议自动开关 -->
      <!-- <IsAutomaticMeeting v-if="isMeeting || isMeetingtemplate" :configObject="configObject"></IsAutomaticMeeting> -->
      <!-- 删除离线文件开关 -->
      <!-- <IsDelFile v-if="isMeeting || isMeetingtemplate" :configObject="configObject"></IsDelFile> -->
      <!-- 禁止文件下载开关 -->
      <!-- <IsNoFileDownload v-if="isMeeting || isMeetingtemplate" :configObject="configObject"></IsNoFileDownload> -->
      <!-- 离线文件是否加密开关 -->
      <!-- <IsEncryptionFlie v-if="isMeeting || isMeetingtemplate" :isMeeting="isMeeting" :configObject="configObject"></IsEncryptionFlie> -->
      <!-- 资料加密存储 -->
      <!-- <FlieEncryptedStorage v-if="isMeeting || isMeetingtemplate" :isMeeting="isMeeting" :configObject="configObject"></FlieEncryptedStorage> -->
      <!-- 电子围栏开关 -->
      <IsElectronicFence v-if="isMeeting || isMeetingtemplate" :configObject="configObject"></IsElectronicFence>
      <!-- 来宾名称配置 -->
      <GuestConfig v-if="isMeeting || isMeetingtemplate"></GuestConfig>
      <!-- pad二级验证 -->
      <SecondaryValidationConfig v-if="isMeeting || isMeetingtemplate" :configObject="configObject"></SecondaryValidationConfig>
      <!-- 参会密码 -->
      <!-- <AttendingPassword v-if="isMeeting || isMeetingtemplate"></AttendingPassword> -->
      <!-- 文件保存方式 -->
      <FileSaveConfig v-if="isMeeting || isMeetingtemplate"></FileSaveConfig>
      <!-- 登录方式配置，标准版不显示  -->
      <!-- <LoginMannerConfig v-if="(isMeeting || isMeetingtemplate) && !isStandard"></LoginMannerConfig> -->
      <!-- 是否启用高等级会议  -->
      <IsSecrecyMeeting v-if="isMeeting || isMeetingtemplate" :configObject="configObject"></IsSecrecyMeeting>
      <!-- 文件加密配置 -->
      <FileEncryptionConfig v-if="isMeeting || isMeetingtemplate" :isMeeting="isMeeting"></FileEncryptionConfig>
      

      <!-- ------------------租户配置参数--------------------- -->
      <!-- logo配置 -->
      <LogoConfig v-if="isOrganization"></LogoConfig>
      <!-- 微信公共号配置 -->
      <WeChatOfficial v-if="isOrganization"></WeChatOfficial>
      <!-- 微信小程序配置 -->
      <WeChatApplet v-if="isOrganization"></WeChatApplet>
      <!-- 企业微信配置 -->
      <EnterpriseWeCha v-if="isOrganization"></EnterpriseWeCha>
      <!-- 钉钉应用配置 -->
      <DingTalkApplication v-if="isOrganization"></DingTalkApplication>
      <!-- 语音识别配置 -->
      <VoiceMeetingSwitchConfig v-if="isOrganization"></VoiceMeetingSwitchConfig>
      <!-- 离线功能配置 -->
      <IsOffline v-if="isOrganization" :configObject="configObject"></IsOffline>
      <!-- 电子围栏配置 -->
      <!-- <TenantIsElectronicFence v-if="isOrganization"></TenantIsElectronicFence> -->
      <!-- 会议室WiFi管理配置 -->
      <IsOpenWifi v-if="isOrganization" :configObject="configObject"></IsOpenWifi>
      <!-- 电子白板背景图，标准版不显示 -->
      <WhiteboardBg v-if="isOrganization && !isStandard"></WhiteboardBg>
      <!-- 密级开关 -->
      <!-- <EncryptLevelConfig v-if="isOrganization" :configObject="configObject"></EncryptLevelConfig> -->
      <!-- 资料目录最大深度 -->
      <LimitFolderLength v-if="isOrganization"></LimitFolderLength>
      <!-- 微信公众号消息配置 -->
      <WeChatMessages v-if="isOrganization"></WeChatMessages>
      <!-- 人脸识别相似度 -->
      <UserFaceSimilarity v-if="isOrganization"></UserFaceSimilarity>
      <!-- 门牌登录方式配置 -->
      <DoorPlateLoginMethod v-if="isOrganization"></DoorPlateLoginMethod>

      <!-- -------------------会议室配置参数---------------------- -->
      <!-- 条形码配置 -->
      <!-- <BarCodeConfig v-if="isRoom" :configObject="configObject"></BarCodeConfig> -->
      <!-- 远程信号配置 -->
      <RemoteSignalConfig v-if="isRoom"></RemoteSignalConfig>
      <!-- 推流配置 -->
      <RtmpPushFlowConfig v-if="isRoom"></RtmpPushFlowConfig>
      <!-- WiFi配置 -->
      <WiFiConfig v-if="isRoom"></WiFiConfig>
      <!-- 升降命令配置 -->
      <RiseFallCommandConfig v-if="isRoom"></RiseFallCommandConfig>
      <!-- 文件发送邮件配置 -->
      <FileSendMailConfig v-if="isRoom"></FileSendMailConfig>
      <!-- 桌牌线程数配置，标准版不显示 -->
      <ThreadNumberConfig v-if="isRoom && !isStandard"></ThreadNumberConfig>
      <!-- 中控控制开关 -->
      <ControlConfig v-if="isRoom" :configObject="configObject"></ControlConfig>
       <!-- 水印配置 -->
      <!-- <WatermarkConfig v-if="isRoom" :configObject="configObject"></WatermarkConfig> -->
      <!-- 升降终端子网掩码配置 -->
      <SubnetMask v-if="isRoom"></SubnetMask>
    </Card>
    <!--底部功能栏-->
    <div style="position:absolute;bottom:30px;right: 20px;">
      <Row class="mainFooter" type="flex" align="middle" justify="space-between">
        <Button style="width: 100px;" @click="back">返回</Button>
      </Row>
    </div>
  </div>
</template>

<script>
import BarCodeConfig from "./component/BarCodeConfig.vue"
import LeastUnitConfig from "./component/LeastUnitConfig.vue"
import PadTheme from "./component/padTheme.vue"
import ScreenTheme from "./component/screenTheme.vue"
import ThemeConfig from "./component/ThemeConfig.vue"
import PrepareConfig from "./component/PrepareConfig.vue"
import CountDownConfig from "./component/CountDownConfig.vue"
import WatermarkConfig from "./component/WatermarkConfig.vue"
import IsOpenFile from "./component/IsOpenFile.vue"
import IsAutomaticMeeting from "./component/IsAutomaticMeeting"
import IsDelFile from "./component/IsDelFile.vue"
import IsNoFileDownload from "./component/IsNoFileDownload.vue"
import IsEncryptionFlie from "./component/IsEncryptionFlie.vue"
import IsElectronicFence from "./component/isElectronicFence.vue"
import GuestConfig from "./component/GuestConfig.vue"
import SecondaryValidationConfig from "./component/SecondaryValidationConfig.vue"
import AttendingPassword from "./component/AttendingPassword.vue"
import LogoConfig from "./component/LogoConfig.vue"
import WeChatOfficial from "./component/WeChatOfficial.vue"
import WeChatApplet from "./component/WeChatApplet.vue"
import EnterpriseWeCha from "./component/EnterpriseWeCha.vue"
import DingTalkApplication from "./component/DingTalkApplication.vue"
import RemoteSignalConfig from "./component/RemoteSignalConfig.vue"
import RtmpPushFlowConfig from "./component/RtmpPushFlowConfig.vue"
import WiFiConfig from "./component/WiFiConfig.vue"
import RiseFallCommandConfig from "./component/RiseFallCommandConfig.vue"
import FileSendMailConfig from "./component/FileSendMailConfig.vue"
import FileSaveConfig from "./component/FileSaveConfig.vue"
import EncryptLevelConfig from "./component/EncryptLevelConfig.vue"
import ThreadNumberConfig from "./component/ThreadNumberConfig.vue"
import VoiceMeetingSwitchConfig from "./component/VoiceMeetingSwitchConfig.vue"
import ControlConfig from "./component/ControlConfig.vue"
import FileWatermarkConfig from "./component/FileWatermarkConfig.vue"
// import LoginMannerConfig from "./component/LoginMannerConfig.vue"
import FlieEncryptedStorage from "./component/FlieEncryptedStorage.vue"
import IsSecrecyMeeting from "./component/IsSecrecyMeeting"
import IsOffline from "./component/IsOffline"
import TenantIsElectronicFence from "./component/TenantIsElectronicFence"
import IsOpenWifi from "./component/IsOpenWifi"
import WhiteboardBg from "./component/WhiteboardBg"
import DeviceTheme from "./component/DeviceTheme"
import TableCardConfig from "./component/TableCardConfig"
import SubnetMask from "./component/SubnetMask"
import LimitFolderLength from "./component/LimitFolderLength"
import WeChatMessages from "./component/WeChatMessages"
import UserFaceSimilarity from "./component/UserFaceSimilarity"
import DoorPlateLoginMethod from "./component/DoorPlateLoginMethod"
import FileEncryptionConfig from "./component/FileEncryptionConfig"

export default {
  components: {
    BarCodeConfig,
    LeastUnitConfig,
    PadTheme,
    ScreenTheme,
    ThemeConfig,
    PrepareConfig,
    CountDownConfig,
    WatermarkConfig,
    IsOpenFile,
    IsAutomaticMeeting,
    IsDelFile,
    IsNoFileDownload,
    IsEncryptionFlie,
    IsElectronicFence,
    GuestConfig,
    SecondaryValidationConfig,
    AttendingPassword,
    LogoConfig,
    WeChatOfficial,
    WeChatApplet,
    EnterpriseWeCha,
    DingTalkApplication,
    RemoteSignalConfig,
    RtmpPushFlowConfig,
    WiFiConfig,
    RiseFallCommandConfig,
    FileSendMailConfig,
    FileSaveConfig,
    EncryptLevelConfig,
    ThreadNumberConfig,
    VoiceMeetingSwitchConfig,
    ControlConfig,
    FileWatermarkConfig,
    // LoginMannerConfig,
    FlieEncryptedStorage,
    IsSecrecyMeeting,
    IsOffline,
    TenantIsElectronicFence,
    IsOpenWifi,
    WhiteboardBg,
    DeviceTheme,
    TableCardConfig,
    SubnetMask,
    LimitFolderLength,
    WeChatMessages,
    UserFaceSimilarity,
    DoorPlateLoginMethod,
    FileEncryptionConfig,
  },
  data() {
    return {
      // 是否是标准版的
      isStandard: this.$misc.isStandard,
      ifWatermark:true,        
      isMeetingtemplate:false,      // 会议类型配置
      isOrganization:false,         // 公司租户配置
      isMeeting:false,              // 会议配置
      isRoom:false,                 // 会议室配置
      configObject:{},              // 需要直接渲染到页面上的所有配置对象
    };
  },
  props:{
    
  },
  computed: {
    
  },
  methods: {
    // 返回
    back() {
      this.$router.go(-1);
    },
    // 把要渲染到页面上的配置，合并请求数据
    async getConfigList(){
      let response  = {};
      // 会议，会议类型中需要直接渲染上页面的数据
      if (this.$route.query.type == "isMeetingtemplate" || this.$route.query.type == "meeting") {
        var param={}
        param.businessConfigList=[{ 
          businessId:this.$route.query.id, 
          configNos: [
            // 会议预开始开关
            this.$store.state.configNos.meetingConfigNos.enable_meeting_prep_start,
            // 文件水印配置
            this.$store.state.configNos.meetingConfigNos.enable_file_watermark,
            // 启用资料查看权限
            this.$store.state.configNos.meetingConfigNos.enable_file_authority,
            // 启动会议自动开关
            this.$store.state.configNos.meetingConfigNos.enable_auto_open_close,
            // 启动自动删除离线文件开关
            this.$store.state.configNos.meetingConfigNos.enable_clear_offline_file,
            // 禁止文件下载开关
            this.$store.state.configNos.meetingConfigNos.disable_file_download,
            // 离线文件是否加密开关
            // this.$store.state.configNos.meetingConfigNos.encrypt_offline_file,
            // 资料进行加密存储
            // this.$store.state.configNos.meetingConfigNos.file_encrypt_storage,
            // 电子围栏监控
            this.$store.state.configNos.meetingConfigNos.enable_electronic_fence,
            // 启用二级密码验证
            this.$store.state.configNos.meetingConfigNos.enable_second_level_pass,
            // 启用安全等级会议
            this.$store.state.configNos.meetingConfigNos.enable_secrecy_meeting,
          ] 
        }]
        response = await this.$app.post("/config", param)
      }

      // 会议室配置类型中需要直接渲染上页面的数据
      if (this.$route.query.type == "room") {
        var param={}
        param.businessConfigList=[{ 
          businessId:this.$route.query.id, 
          configNos: [
            // 启用条形码配置
            this.$store.state.configNos.boardroomConfigNos.enable_bar_coding,
            // 中控控制开关
            this.$store.state.configNos.boardroomConfigNos.center_control_switch,
            // 文件水印配置
            this.$store.state.configNos.boardroomConfigNos.file_watermark,
            // 桌牌配置
            this.$store.state.configNos.boardroomConfigNos.enable_node_table_automatic_bind,
          ] 
        }]
        response = await this.$app.post("/config", param)
      }

      // 租户配置类型中需要直接渲染上页面的数据
      if (this.$route.query.type == "tenant") {
        var param={}
        param.businessConfigList=[{ 
          businessId:this.$route.query.id, 
          configNos: [
            // 离线功能
            this.$store.state.configNos.tenantonfigNos.off_line,
            // 启用会议室WiFi管理
            this.$store.state.configNos.tenantonfigNos.enable_wifi_white_list,
          ] 
        }]
        response = await this.$app.post("/config", param)
      }

      this.configObject = response.data.data.businessConfigList.reduce((acc, item) => {  
        acc[item.configNo] = item;  
        return acc;  
      }, {});  
      
      // 会议类型配置
      this.isMeetingtemplate = this.$route.query.type == "isMeetingtemplate";  
      // 会议配置
      this.isMeeting = this.$route.query.type == "meeting";  
      // 租户配置
      this.isOrganization = this.$route.query.type == "tenant";  
      // 会议室配置
      this.isRoom = this.$route.query.type == "room";
    },
  },
  created() {
    this.getConfigList();
  },
  mounted(){
    
  }
};
</script>

<style lang="less" scoped>
.roomConfig {
  // min-width: 1492px!important;
  height: 100%;
  overflow-x: hidden;
  overflow-y: hidden;

  /deep/.ivu-card-body {
    height: 100%;
  }
}


.configContent {
  padding-left: 0;
  margin-bottom: 14px;
  min-height: 100%;

  /deep/.ivu-card-extra {
    color: #3399ff;
    top: 12px;
    cursor: pointer;
  }

  /deep/.cardCon {
    width: 250px;
    margin-right: -5px;
  }

  /deep/.ivu-card-head {
    display: flex;
    align-items: center;
    justify-content: center;

    p {
      font-size: 16px;
    }
  }

  /deep/.cardTitle {
    height: 3rem;
    display: flex;
    align-items: center;
    line-height: 1.2rem;
    color: #9ea7b4;
  }

  /deep/.ivu-card-body{
    display: flex;
    flex-wrap: wrap;
  }

}
</style>