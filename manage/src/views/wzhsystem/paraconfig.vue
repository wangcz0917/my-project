<style lang="less">
// ::-webkit-scrollbar {
//   width: 5px;
//   height: 5px;
//   background: #f1f1f1;
// }
// ::-webkit-scrollbar-thumb {
//   background: #ccc;
// }
.configContainer{
  height: 100%;
  min-width: 1492px!important;
  overflow-x: hidden;
  overflow-y: hidden;
}
.configManage {
  height: 100%;

  &>.ivu-card{
    height: 100%;
  }

  .header {
    margin: 0;
    overflow: visible !important;
    margin-bottom: 8px;
    display: inline-block;
    font-size: 15px;
    color: #2097f3;
    span {
      position: relative;
      cursor: pointer;
      &:first-child {
        font-size: 18px;
        i {
          display: none;
        }
      }
      &:nth-child(2) {
        &:hover {
          .subHederTitle {
            display: block;
          }
        }
      }
      i {
        margin: 0 5px;
      }
      .subHederTitle {
        display: none;
        position: absolute;
        top: 16px;
        left: -25px;
        z-index: 1000;
        background: #fff;
        border: 1px solid #e9eaec;
        width: 100px;
        color: #666666;
        text-align: center;
        span {
          display: block;
          padding: 10px;
          &:hover {
            color: #2d8cf0;
            cursor: pointer;
          }
        }
      }
    }
  }
}
.tab {
  display: flex;
  p {
    margin-bottom: 0;
  }
  .tabsLeft {
    width: 200px;
    text-align: center;
    & > div {
      & > div {
        display: flex;
        align-items: center;
        padding: 10px;
        border: 1px solid #e9eaec;
        cursor: pointer;
        margin: 0 -1px -1px 0;
        background: #f9f9f9;
        &.tabMenuActive {
          background: #fff;
          color: #2d8cf0;
          border-left: 1px solid #2d8cf0;
          z-index: 999;
          position: relative;
          .ivu-icon-trash-a {
            display: none;
          }
        }
        .ivu-icon {
          margin-right: 6px;
        }
        p {
          min-width: 150px;
          text-align: left;
        }
      }
    }
    button {
      width: 100%;
      border-radius: 0;
      margin-top: 20px;
    }
  }
  .tabsRight {
    padding: 0 24px 0 24px;
    flex: 1;
    .tabsRightHeader {
      .ivu-card-head {
        line-height: 2;
      }
      button {
        margin: 0 2px;
      }
    }
    .tabsRightContent {
      position: relative;
      margin: 0 !important;
      height: 610px;
      overflow: auto;
      .tabsRightContentButton {
        .ivu-tooltip-rel {
          display: flex;
          align-items: center;
        }
      }
      .tabsRightContentCon {
        zoom: 1;
        &:after {
          display: block;
          clear: both;
          content: "";
          visibility: hidden;
          height: 0;
        }
      }
      button {
        margin: 0 2px;
      }
      .tabsRightContentCon {
        height: 500px;
        overflow: auto;
        .paraConfigList {
          border-top: 1px solid #e9eaec;
          .paraConfigListItem {
            .ivu-card-head {
              border: none;
              padding: 20px 16px 12px 16px;
            }
            .ivu-card-body {
              .ivu-form-item {
                margin-bottom: 0;
              }
            }
          }
          .paraConfigListItemLeft {
            display: flex;
            align-items: center;
            .paraConfigListItemLeftTitle {
              width: 82%;
              white-space: nowrap;
              text-overflow: ellipsis;
              overflow: hidden;
              display: inline-block;
              height: 18px;
              line-height: 1.2;
            }
            .ivu-icon {
              margin-right: 6px;
            }
            .ivu-tooltip-inner {
              white-space: normal;
            }
          }
          .labelSpan {
            display: inline-block;
            vertical-align: middle;
            min-width: 72px;
            max-width: 100px;
            text-overflow: ellipsis;
            overflow: hidden;
            white-space: nowrap;
          }
        }
      }
    }
  }
  .addgroupLayout {
    .ivu-layout-content,
    .ivu-layout-header {
      padding: 0 !important;
      background: #fff;
    }
    .addgroupLayoutMenu {
      display: flex;
      p {
        height: 60px;
        line-height: 60px;
        padding: 0 20px;
        cursor: pointer;
        transition: all 0.2s ease-in-out;
        font-size: 14px;
      }
      .addgroupLayoutMenuActive {
        color: #2d8cf0;
        border-bottom: 2px solid #2d8cf0;
      }
    }
    .ivu-menu-horizontal.ivu-menu-light:after {
      background: none;
    }
  }
}
.centerDiv {
  display: flex;
  justify-content: space-between;
}
/*添加参数配置项*/
.tabsDialog {
  .ivu-tabs-bar {
    margin-bottom: 0 !important;
    .ivu-tabs-tab {
      border-radius: 0 !important;
      background: #fff !important;
    }
    .ivu-tabs-tab-active {
      border-top: 1px solid #3399ff !important;
      position: relative;
      &:before {
        content: "";
        display: block;
        width: 100%;
        height: 1px;
        background: #3399ff;
        position: absolute;
        top: 0;
        left: 0;
      }
    }
  }
  .ivu-tabs-content {
    border: 1px solid #dddee1;
    border-top: none;
    padding-top: 24px;
  }
}
/*添加参数配置子组*/
.TabsDiv {
  height: 464px;
  position: relative;
  left: 0;
  overflow-y: scroll;
  &.TabsDivLast {
    .ivu-form-item {
      margin-bottom: 0;
      .ivu-form-item-content {
        text-align: justify;
        display: block;
        .ivu-checkbox-group {
          display: inline;
          .ivu-checkbox-group-item {
            margin: 0 1%;
            width: 30%;
            display: inline-block;
            text-overflow: ellipsis;
            white-space: nowrap;
            overflow: hidden;
          }
        }
      }
    }
  }
  .ItemPanlDiv {
    .ivu-form-item-content {
      .ivu-form-item {
        margin-right: 10px;
        .ivu-form-item-label {
          width: auto !important;
        }
      }
    }
  }
  .ivu-form-item-content {
    text-align: justify;
    display: flex;
    justify-content: flex-start;
    .ivu-checkbox-group {
      display: inline;
      .ivu-checkbox-group-item {
        margin: 0 1%;
        width: 30%;
        display: inline-block;
        text-overflow: ellipsis;
        white-space: nowrap;
        overflow: hidden;
      }
    }
  }
}
.TabsDiv::-webkit-scrollbar-track {
  border-radius: 20px;
}

.TabsDiv::-webkit-scrollbar {
  width: 6px;
}

.TabsDiv::-webkit-scrollbar-thumb {
  border-radius: 6px;
  background: #ccc;
  border-radius: 20px;
}

.slide-fade-enter-active {
  transition: all 0.3s ease;
}
.slide-fade-leave-active {
  transition: all 0.8s cubic-bezier(1, 0.5, 0.8, 1);
}
.slide-fade-enter,
.slide-fade-leave-to {
  transform: translateX(10px);
  opacity: 0;
}
</style>

<template>
  <div class="configContainer">
    <div class="configManage">
      <Card>
        <Tabs v-model="currentTab"  v-if="toLoad">
          <TabPane label="基础配置" name="base" v-if="$_haves('CONFIG_MANAGE_BASE')">
            <base-config v-if="currentTab == 'base'"></base-config>
          </TabPane>
          <TabPane label="WEBSOCKET配置" name="websocket"  v-if="$_haves('M_WebSocket')" :disabled="configDisbled.webSocket">
            <!-- <web-socket-config v-show="iswebSocketConfigedit"><web-socket-config/> -->
            <websocketlist v-if="iswebSocketConfigedit" v-on:changed="changed($event)" @prohibit="prohibit"></websocketlist>
            <edit v-else v-on:changed="changed($event)"></edit>
          </TabPane>
          <TabPane label="TCP配置" name="tcp" v-if="$_haves('M_TCP')" :disabled="configDisbled.TCP">
            <tcp v-if="istcp" v-on:changedtcp="changedtcp($event)" @prohibit="prohibit"></tcp>
            <addtcp v-else v-on:changedtcp="changedtcp($event)"></addtcp>
          </TabPane>

          <TabPane label="串口配置"  name="serialPort" v-if="$_haves('M_SerialPortsMan')" :disabled="configDisbled.serial">
            <serial v-if="isserial" v-on:changedserial="changedserial($event)" @prohibit="prohibit"></serial>
            <addserial v-else v-on:changedserial="changedserial($event)"></addserial>
          </TabPane>
          <TabPane label="消息配置" name="messageConfig" v-if="isSuperManager">
            <messageConfig v-if="currentTab == 'messageConfig'"></messageConfig>
          </TabPane>
          <!-- <TabPane label="网站浏览配置" name="webUrl">
            <web-url-config  v-if="currentTab == 'webUrl'"></web-url-config>
          </TabPane> -->
          <TabPane label="WiFi墨水屏基站配置" v-if="$_haves('CONFIG_MANAGE_WIFI_BASE_STATION')" name="baseStation" :disabled="configDisbled.WiFiEInkBaseStation">
            <wiFiEInkBaseStation v-on:changedtcp="changedtcp($event)" @prohibit="prohibit"></wiFiEInkBaseStation>
          </TabPane>

          <TabPane label="客户端配置" name="client" v-if="$_haves('CONFIG_MANAGE_CLIENT')">
            <clientConfig v-if="currentTab == 'client'"></clientConfig>
          </TabPane>
          <TabPane label="安全策略配置" name="securityPolicy" v-if="$_haves('M_Security')">
            <securityPolicyconfig v-if="currentTab == 'securityPolicy'"></securityPolicyconfig>
          </TabPane>
          <TabPane label="PAD配置" name="pad"  v-if="isSuperManager">
            <pad-config v-if="currentTab == 'pad'"></pad-config>
          </TabPane>
          <TabPane label="文件配置" name="file"  v-if="isSuperManager">
            <file-config v-if="currentTab == 'file'"></file-config>
          </TabPane>
          <TabPane label="高级配置" name="admin"  v-if="isSuperManager">
            <admin-config v-if="currentTab == 'admin'"></admin-config>
          </TabPane>
          <TabPane label="设备配置" name="hormonyOS"  v-if="isSuperManager">
            <harmony-config v-if="currentTab == 'hormonyOS'"></harmony-config>
          </TabPane>
        </Tabs>
      </Card>
    </div>
  </div>
</template>

<script>
import websocketlist from "@/views/wzhsystem/websocketConfig/list.vue"; //WEBSOCKET配置
import edit from "@/views/wzhsystem/websocketConfig/edit.vue"; //WEBSOCKET配置的子页面
import tcp from "@/views/wzhsystem/TCPconfig/TCP.vue"; //TCP
import addtcp from "@/views/wzhsystem/TCPconfig/addTCP.vue"; //TCP的子页面
import tablePlate from "@/views/wzhsystem/tablePlate/tablePlate.vue"; //TablePlate
import serial from "@/views/wzhsystem/serialconfig/serial.vue"; //串口配置
import addserial from "@/views/wzhsystem/serialconfig/addserial.vue";
import baseConfig from "@/views/wzhsystem/baseConfig.vue";
import wiFiEInkBaseStation from "@/views/wzhsystem/WiFiEInkBaseStationConfig/WiFiEInkBaseStation.vue"; //WiFi墨水屏基站配置
import clientConfig from "@/views/wzhsystem/clientConfig.vue";
import padConfig from "@/views/wzhsystem/padConfig.vue";
import fileConfig from "@/views/wzhsystem/fileConfig.vue";
import adminConfig from "@/views/wzhsystem/adminConfig.vue";
import harmonyConfig from "@/views/wzhsystem/harmonyConfig.vue";
import messageConfig from "@/views/wzhsystem/messageConfig/messageConfig.vue";      // 消息配置
import Cookies from 'js-cookie';
// import Item from "vue-virtual-scroller/docs-src/src/Item";
import securityPolicyconfig from "@/views/wzhsystem/securityPolicyconfig.vue";      // 安全策略配置

export default {
  // components: {Item},
  components: {
    websocketlist,
    tcp,
    addtcp,
    tablePlate,
    serial,
    addserial,
    edit,
    baseConfig,
    wiFiEInkBaseStation,
    clientConfig,
    padConfig,
    fileConfig,
    adminConfig,
    harmonyConfig,
    messageConfig,
    securityPolicyconfig,
  },
  data() {
    return {

      configDisbled:{//加载完成之前禁止点击
        WiFiEInkBaseStation:true,//墨水屏基站配置页面
        serial:true,//串口配置页面
        tablePlate:true,//桌牌配置页面
        TCP:true,//TCP配置页面
        webSocket:true,//webSocket配置页面
      },
      toLoad:false,
      baseStationList: [],//基站配置数据
      currentTab:"base", // 标签页名称
      user: "", // 当前登陆用户名称
      pkid: 0,
      iswebSocketConfigedit: true, //webSocket
      istcp: true, //tcp
      isserial: true, //serial
      isLogo: true,//logo
      isTablePlate: true, // 桌牌
      isTheme: true,//theme
      isSuperManager:false,   // 是否是超级管理员
    };
  },
  computed: {
    modelesArr() {
      return this.$store.state.app.modelesArr;
    },
    isShowConfig(){
      // 系统管理员显示客户端配置
      return this.$_isXtAdmin()
    },
  },
  watch:{
    modelesArr(val){
      this.loadingMethod()
    }
  },
  methods: {
    prohibit(type){
      switch(type){
        case "WiFiEInkBaseStation":
          this.configDisbled.WiFiEInkBaseStation=false
        break;
        case "serial":
          this.configDisbled.serial=false
        break;
        case "tablePlate":
          this.configDisbled.tablePlate=false
        break;
        case "webSocket":
          this.configDisbled.webSocket=false
        break;
        case "TCP":
          this.configDisbled.TCP=false
        break;
      }
    },
    changed(data) {
      this.iswebSocketConfigedit = data;
    },
    changedtcp(data) {
      this.istcp = data;
    },
    changedserial(data) {
      this.isserial = data;
    },
    loadingMethod(){
      if(this.modelesArr!=undefined){
        this.toLoad = false
        this.$nextTick(()=>{   // 必须使用nextTick，否则最新dom可能未更新，导致刷新失败
            this.toLoad = true
        })
      }else{
        this.toLoad = false
      }
    }
  },
  mounted: function() {

    setTimeout(() => {
      const PERMISSION_MAP = [
        { check: 'CONFIG_MANAGE_BASE', tab: 'base' },
        { check: 'M_WebSocket', tab: 'websocket' },
        { check: 'M_TCP', tab: 'tcp' },
        { check: 'M_SerialPortsMan', tab: 'serialPort' },
        { check: 'CONFIG_MANAGE_WIFI_BASE_STATION', tab: 'baseStation' },
        { check: 'CONFIG_MANAGE_CLIENT', tab: 'client' },
        { check: 'M_Security', tab: 'securityPolicy' }
      ];
  
      let found = PERMISSION_MAP.find(item => this.$_haves(item.check));
      
      this.currentTab = found ? found.tab : this.currentTab;
    }, 600);

    let emums = JSON.parse(sessionStorage.getItem('emums'));
    if (sessionStorage.getItem("userType") == emums.userType.superManager) {
      this.isSuperManager = true;
    }
    
    // this.user = Cookies.get('user');
    this.loadingMethod()
  },
  created() {

  },
};
</script>
