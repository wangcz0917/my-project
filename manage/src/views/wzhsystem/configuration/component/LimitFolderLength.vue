<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">资料目录最大深度</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">设置资料目录最大深度，上传文件夹时可截取到的最大层级</p>
    </Card>

    <!-- 资料目录最大深度 -->
     <Modal
        v-model="openModal"
        title="修改资料目录最大深度"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="370">
        <Form :label-width="90">
          <FormItem label="最大深度：">
          <Input v-model="boardroomConfiguration.configValue" placeholder="请输入资料目录最大深度" class="base-config-content"></Input>
          </FormItem>
        </Form>
        <div slot="footer">
          <Button type="text" @click="openModal = false">取消</Button>
          <Button type="primary" @click="guestHandleSubmit">确定</Button>        
        </div>
    </Modal>
  </Card>
</template>

<script>
  export default {
    name: "NodeConfig",
    data() {
      return {
        openModal:false,
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 组织id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.tenant, //业务类型
          configNo: "",// 配置编号
          configName: "资料目录最大深度",// 配置名称
          configValue: 5,// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
      }
    },
    methods: {
      changEdit(){
        this.getConfig();
      },
      getConfig(){
        // 终端数量
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            if(res.data.data && res.data.data.configValue){
              this.boardroomConfiguration = res.data.data;
            } else{
              this.boardroomConfiguration.configValue = 5;
            }
            this.openModal = true;
          }
        });
      },
      guestHandleSubmit() {
        if(!/^\d+$/.test(Number(this.boardroomConfiguration.configValue))){
          this.$Message.error("请输入正整数");
          return;
        }
        this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error(res.data.msg);
          }
          this.openModal = false;
        });
      },
    },
    created() {
      this.boardroomConfiguration.businessId = this.$route.query.id;
      this.boardroomConfiguration.configNo = this.$store.state.configNos.tenantonfigNos.meeting_datum_catalogue_max_depth;
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
