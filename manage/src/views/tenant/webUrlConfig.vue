<template>
  <div style="padding-left: 30px;">
    <div style="font-weight: bold; margin-top: 10px;">
      <span style="display: inline-block;" class="web-url-key">网站名称</span>
      <span style="display: inline-block" class="web-url-value">网站地址</span>
      <span style="display: inline-block" class="web-url-select">打开方式</span>
    </div>
    <div v-for="(webUrl, index) in webUrlList" :key="index" style="margin-top: 20px;">
      <Input :disabled="editStatus"  :maxlength="38" v-model="webUrl.websiteName" class="web-url-key"/>
      <Input :disabled="editStatus" v-model="webUrl.websiteUrl" class="web-url-value"/>
      <Select :disabled="editStatus" v-model="webUrl.chrome" class="web-url-select" placeholder="请选择浏览器">
        <Option value="false">IE(windows)</Option>
        <Option value="true">Chrome(windows)</Option>
        <Option value="1">奇安信浏览器(国产)</Option>
        <Option value="2">360浏览器(国产)</Option>
        <Option value="3">龙芯浏览器(国产)</Option>
        <Option value="4">火狐浏览器(国产)</Option>
      </Select>
      <Button type="error" icon="minus" style="margin-left: 10px" :disabled="editStatus" @click="removeWebUrl(webUrl)"></Button>
    </div>
    <div style="margin-top: 30px;">
      <Button v-if="header" icon="plus" @click="addWebUrl"></Button>
      <div style="float: right;padding-right: 30px;">
        <Button v-if="header" style="margin-left: 10px; width: 100px;" @click="headerBack">取消</Button>
        <Button v-if="header" type="primary" style="margin-left: 10px; width: 100px;" @click="handleSubmit">保存</Button>
        <Button v-else type="primary" style="margin-left: 10px; width: 100px;" @click="headerEdit">编辑</Button>
      </div>
    </div>
  </div>
</template>

<script>
  export default {
    name: "webUrlConfig",
    data() {
      return {
        header: false,
        editStatus: true,
        webUrlList: [],
        boardroomConfiguration: {// 租户配置对象数据
          configId: "",// 租户配置对象id
          businessId: "",// 租户id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant, //业务类型
          configNo: "",// 配置编号
          configName: "网站浏览配置",// 配置名称
          configValue: "",// 配置内容
          configDataType: "",// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
      }
    },
    methods: {
      headerEdit() {
        this.editStatus = false;
        this.header = true;
      },
      handleSubmit() {
        let webUrlList = JSON.parse(JSON.stringify(this.webUrlList));
        webUrlList.map((item)=>{
          item.chrome = JSON.parse(item.chrome);
        })
        
        this.boardroomConfiguration.configValue = JSON.stringify(webUrlList);
        // 提交修改的数据
        this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
          // 判断获取数据是否成功
          if (res.data.code == 0) {
            // 提示
            this.$Message.success("保存成功");
          } else {
            // 提示
            this.$Message.error("保存失败");
          }
          this.headerBack();
        });
      },
      headerBack() {
        this.getConfig();
        this.header = false;
        this.editStatus = true;
      },
      getConfig() {
        // 登录方式
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          // 判断获取数据是否成功
          if (res.data.code == 0) {
            this.webUrlList = [];
            // 判断数据值是否有值
            if (res.data.data && res.data.data.configValue) {
              // 有值则使用数据
              this.boardroomConfiguration = res.data.data;
              this.webUrlList = JSON.parse(res.data.data.configValue);
              this.webUrlList.map((item)=>{
                item.chrome += ""
              })
            } else{
              this.webUrlList.push({
                websiteName: "",
                websiteUrl: "",
                chrome: "true"
              });
            }
          }
        });
      },
      addWebUrl() {
        this.webUrlList.push({
          websiteName: "",
          websiteUrl: "",
          chrome: "true"
        });
      },
      removeWebUrl(item) {
        let index = this.webUrlList.indexOf(item);
        this.webUrlList.splice(index, 1);
      }
    },
    created() {
      this.boardroomConfiguration.businessId = this.$route.query.id;
      this.boardroomConfiguration.configNo = this.$store.state.configNos.tenantonfigNos.website_browser_config;
      this.getConfig();
    }
  }
</script>

<style lang="less" scoped>
  .web-url-key {
    width: 200px;
  }
  .web-url-value {
    width: 300px;
    margin-left: 10px;
  }
  .web-url-select {
    width: 140px;
  }
</style>
