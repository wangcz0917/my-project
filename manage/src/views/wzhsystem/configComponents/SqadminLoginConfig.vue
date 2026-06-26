<template>
  <Card
    shadow=""
    class="base-config-card"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="sqadmin_login_device_config">授权管理员设备配置</span>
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

    <Modal
      v-model="openModal"
      title="授权管理员设备配置"
      :mask-closable="false"
      @on-cancel="openModal = false"
      width="580"
    >
      <div style="max-height: 500px; overflow: auto">
        <Form ref="formValidate" :model="systemObj" :label-width="130">
          <div>
            <Form-item
              label="授权管理员设备："
            >
              <Input
                v-model="systemObj.configValue.deviceMac"
                placeholder="请输入授权管理员设备"
              />
            </Form-item>
            <Form-item
              label="授权管理员设备IP："
            >
              <Input
                v-model="systemObj.configValue.deviceIp"
                placeholder="请输入授权管理员设备IP"
              />
            </Form-item>
          </div>
        </Form>
      </div>
      <div slot="footer">
        <Button type="text" @click="openModal = false">取消</Button>
        <Button type="primary" @click="guestHandleSubmit">确定</Button>
      </div>
    </Modal>
  </Card>
</template>


<script>
  import AuthorizeModal from "@/components/authorizeModal/authorizeModal";
  export default {
    name: "SqadminLoginConfig",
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
        openModal: false,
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
          configNo: this.$store.state.configNos.systemConfigNos.sqadmin_login_device_config,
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
        // this.mannerHeader = false;
        // this.mannerSelectStatus = true;
        // this.getConfig();
      },
      //显示名称方式配置头部编辑按钮
      mannerHeaderEdit() {
        // this.mannerHeader = true;
        // this.mannerSelectStatus = false;
        this.getConfig()
        this.openModal = true;
      },
      getConfig(){
        this.$app
        .post("/paramSystem/getConfigList ", {
          configNos: [ 
            this.$store.state.configNos.systemConfigNos.sqadmin_login_device_config,
          ]
        }).then(res => {
          if (res.data.code == 0 && res.data.data) {
            this.systemObj = res.data.data[0];
            this.systemObj.configValue = JSON.parse(res.data.data[0].configValue);
          }
        });
      },
      guestHandleSubmit() {
        this.$app
        .post("/paramSystem/updateConfig", {
          configNo: this.$store.state.configNos.systemConfigNos.sqadmin_login_device_config,
          configValue: JSON.stringify(this.systemObj.configValue),
          configName: $("#sqadmin_login_device_config").text(),
        }).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
            this.getConfig();
          } else {
            this.$Message.error("保存失败");
          }
          // this.mannerHeaderBack();
          this.openModal = false;
        });
      },
      setSystemText(){
        this.systemObj.systemText = "";
        this.systemObj.originallyText = "";
        for (const key in this.systemObj.configValue) {
          if (key.includes("deviceMac")) {
            this.systemObj.systemText += "授权管理员设备：" + (this.systemObj.configValue[key]?this.systemObj.configValue[key]:"无") + "\n";
          } else if (key.includes("deviceIp")) {
            this.systemObj.systemText += "授权管理员设备IP：" + (this.systemObj.configValue[key]?this.systemObj.configValue[key]:"无") + "\n";
          }
        }

        for (const key in this.systemObj.authorizedValue) {
          if (key.includes("deviceMac")) {
            this.systemObj.originallyText += "授权管理员设备：" + (this.systemObj.authorizedValue[key]?this.systemObj.authorizedValue[key]:"无") + "\n";
          }  else if (key.includes("deviceIp")) {
            this.systemObj.originallyText += "授权管理员设备IP：" + (this.systemObj.authorizedValue[key]?this.systemObj.authorizedValue[key]:"无") + "\n";
          }
        }
      },
    },
    created() {
      this.statusEnums = JSON.parse(sessionStorage.getItem('emums')).systemConfigStatusEnums;
      if (this.configObject[this.$store.state.configNos.systemConfigNos.sqadmin_login_device_config]) {
        this.systemObj = this.configObject[this.$store.state.configNos.systemConfigNos.sqadmin_login_device_config];
        this.systemObj.configValue = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.sqadmin_login_device_config].configValue);

        try {
          this.systemObj.authorizedValue = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.sqadmin_login_device_config].authorizedValue);
          this.setSystemText();
        } catch (error) {
          
        }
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
