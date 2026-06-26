<template>
  <div class="base-config" v-if="isShow">
    <!--系统名称配置-->
    <SystemName :configObject="configObject"></SystemName>
    <!--系统版本配置-->
    <SystemVersion :configObject="configObject"></SystemVersion>
    <!--显示名称方式-->
    <MannerConfig :configObject="configObject"></MannerConfig>
    <!--多会议室配置-->
    <MultiConfig :configObject="configObject"></MultiConfig>
    <!--启用日志记录-->
    <!-- <LogEnable :configObject="configObject"></LogEnable> -->
    <!--授权配置-->
    <LicenseConfig></LicenseConfig>
    <!--终端数量配置-->
    <NodeConfig :configObject="configObject"></NodeConfig>
    <!--大屏换行符配置-->
    <BigScreenNewlineConfig :configObject="configObject"></BigScreenNewlineConfig>
  </div>
</template>

<script>
  import MannerConfig from "./configComponents/MannerConfig";
  import MultiConfig from "./configComponents/MultiConfig";
  import LicenseConfig from "./configComponents/LicenseConfig";
  import LogEnable from "./configComponents/LogEnable";
  import NodeConfig from "./configComponents/NodeConfig";
  import SystemName from "./configComponents/SystemName";
  import SystemVersion from "./configComponents/SystemVersion";
  import BigScreenNewlineConfig from "./configComponents/BigScreenNewlineConfig";

  
  export default {
    components: {
      LicenseConfig,
      MultiConfig,
      MannerConfig,
      LogEnable,
      NodeConfig,
      SystemName,
      SystemVersion,
      BigScreenNewlineConfig,
    },
    props:{
      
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
                // 显示名称
                this.$store.state.configNos.systemConfigNos.show_name_method,
                // 启用多会议室功能
                this.$store.state.configNos.systemConfigNos.enable_multi_room,
                // 启用日志记录
                this.$store.state.configNos.systemConfigNos.enable_log_record,
                // 终端数量配置
                this.$store.state.configNos.systemConfigNos.node_number,
                // 系统名称配置
                this.$store.state.configNos.systemConfigNos.system_name,
                // 系统版本配置
                this.$store.state.configNos.systemConfigNos.system_version,
                // 大屏换行符
                this.$store.state.configNos.systemConfigNos.bigscreen_linebreak,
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
  .base-config{
    .ivu-card{
      border-radius: 1px;
    }
  }
</style>
