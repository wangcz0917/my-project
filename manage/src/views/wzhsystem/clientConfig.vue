<template>
  <div class="base-config styleChanges" v-if="isShow">
    <!--PAD资源文件，标准版不显示-->
    <!-- <PadPageConfig v-if="!isStandard"></PadPageConfig> -->
    <!-- PAD和升降器资源文件 -->
    <ClientPageConfig v-if="!isStandard" :configObject="configObject"></ClientPageConfig>
    <!-- 大屏资源文件 -->
    <ScreenPageConfig v-if="!isStandard" :configObject="configObject"></ScreenPageConfig>
    <!-- 门牌资源文件 -->
    <DoorplatePageConfig v-if="!isStandard" :configObject="configObject"></DoorplatePageConfig>
    <!-- 侯会屏资源文件 -->
    <WaitscreenPageConfig v-if="!isStandard" :configObject="configObject"></WaitscreenPageConfig>
    <!-- 手机端资源文件 -->
    <MobilePageConfig v-if="!isStandard" :configObject="configObject"></MobilePageConfig>
    <!--安卓客户端-->
    <AndroidVersionConfig :configObject="configObject"></AndroidVersionConfig>
    <!--Windows客户端-->
    <WindwosVersionConfig :configObject="configObject"></WindwosVersionConfig>
    <!--linux客户端-->
    <LinuxVersionConfig :configObject="configObject"></LinuxVersionConfig>
    <!--大屏客户端-->
    <!-- <LargeScreenVersionConfig :configObject="configObject"></LargeScreenVersionConfig> -->
    <!--门牌客户端-->
    <DoorplateVersionConfig :configObject="configObject"></DoorplateVersionConfig>
    <!--电子白板，标准版不显示-->
    <!-- <WhiteBoardConfig class="alone" v-if="!isStandard"></WhiteBoardConfig> -->
    <!--安卓手机客户端-->
    <MobileAppVersionConfig :configObject="configObject"></MobileAppVersionConfig>
    <!--Windows客户端(QT)-->
    <WindwosQTVersionConfig :configObject="configObject"></WindwosQTVersionConfig>
  </div>
</template>

<script>
import AndroidVersionConfig from "./configComponents/AndroidVersionConfig";
import WhiteBoardConfig from "./configComponents/WhiteBoardConfig";
import PadPageConfig from "./configComponents/PadPageConfig";
import ClientPageConfig from "./configComponents/ClientPageConfig";
import ScreenPageConfig from "./configComponents/ScreenPageConfig";
import DoorplatePageConfig from "./configComponents/DoorplatePageConfig";
import WindwosVersionConfig from "./configComponents/WindwosVersionConfig";
import LinuxVersionConfig from "./configComponents/LinuxVersionConfig";
import LargeScreenVersionConfig from "./configComponents/LargeScreenVersionConfig";
import DoorplateVersionConfig from "./configComponents/DoorplateVersionConfig";
import WaitscreenPageConfig from "./configComponents/WaitscreenPageConfig";
import MobilePageConfig from "./configComponents/MobilePageConfig";
import MobileAppVersionConfig from "./configComponents/MobileAppVersionConfig";
import WindwosQTVersionConfig from "./configComponents/WindwosQTVersionConfig";

export default {
  components: {
    AndroidVersionConfig,
    WhiteBoardConfig,
    PadPageConfig,
    ClientPageConfig,
    ScreenPageConfig,
    DoorplatePageConfig,
    WindwosVersionConfig,
    LinuxVersionConfig,
    LargeScreenVersionConfig,
    DoorplateVersionConfig,
    WaitscreenPageConfig,
    MobilePageConfig,
    MobileAppVersionConfig,
    WindwosQTVersionConfig,
  },
  data() {
    return {
      // 是否是标准版的
      isStandard: this.$misc.isStandard,
      configObject:{},
      isShow:false,
    };
  },
  methods: {
    getSystemConfig(){
        this.$app
          .post("/paramSystem/getConfigList", 
            {
              configNos: [ 
                // 终端资源文件
                this.$store.state.configNos.systemConfigNos.offline_node_page_version,
                // 大屏资源文件
                this.$store.state.configNos.systemConfigNos.offline_bigscreen_page_version,
                // 门牌资源文件
                this.$store.state.configNos.systemConfigNos.offline_doorplate_page_version,
                // 侯会屏资源文件
                this.$store.state.configNos.systemConfigNos.waitscreen_page_version,
                // 手机端资源文件
                this.$store.state.configNos.systemConfigNos.mobile_page_version,
                // 安卓客户端版本
                this.$store.state.configNos.systemConfigNos.android_app_version,
                // 安卓手机客户端版本
                this.$store.state.configNos.systemConfigNos.mobile_app_version,
                // windows客户端版本
                this.$store.state.configNos.systemConfigNos.windows_app_version,
                // windows客户端（QT）
                this.$store.state.configNos.systemConfigNos.windows_qt_app_version,
                // linux客户端版本
                this.$store.state.configNos.systemConfigNos.linux_app_version,
                // 大屏客户端版本
                this.$store.state.configNos.systemConfigNos.bigscreen_app_version,
                // 门牌客户端版本
                this.$store.state.configNos.systemConfigNos.doorplate_app_version,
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

    & > div {
      width: 100%;
    }
  }

  .alone {
    width: 100%;
    display: block;
  }

  .ivu-card {
    border-radius: 1px;
    border-bottom: 1px solid rgba(0, 0, 0, .1);
    box-shadow: none;
  }
}

</style>
