<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">大屏主题</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon> 编辑</div>
      </div>
      <p class="cardTitle">设置大屏主题</p>
    </Card>

    <Modal
        v-model="openModal"
        title="大屏主题"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="350">
        <Form ref="dataForm" :label-width="70">
          <FormItem label="大屏主题:">
            <Select v-model.trim="boardroomConfiguration.configValue"
                    placeholder="请选择状态"
                    class="base-config-content">
              <Option value="b">蓝色</Option>
              <Option value="r">红色</Option>
              <Option value="HUAWEI">华为</Option>
              <Option value="custom">自定义</Option>
            </Select>
          </FormItem>
        </Form>
        <div slot="footer">
          <Button type="text" @click="openModal = false">取消</Button>
          <Button type="primary" @click="handleSubmit">确定</Button>        
        </div>
    </Modal>
  </Card>
</template>
  
<script>
export default {
  name: "screenTheme",
  data () {
    return {
      openModal:false,
      boardroomConfiguration: {// 会议配置对象数据
        configId: "",// 会议配置对象id
        businessId: "",// 会议id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //业务类型
        configNo: "",// 配置编号
        configName: "大屏主题",// 配置名称
        configValue: "b",// 配置内容
        configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
      },
    }
  },
  props: {
    
  },
  methods: {
    changEdit(){
      this.getConfig();
    },
    getConfig () {
      this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
        if (res.data.code == 0) {
          if (res.data.data && res.data.data.configValue) {
            this.boardroomConfiguration = res.data.data;
          } else{
            this.boardroomConfiguration.configValue = "b";
          }
          this.openModal = true;
        }
      });
    },
    handleSubmit () {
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
  created () {
    this.boardroomConfiguration.businessId = this.$route.query.id;
    this.boardroomConfiguration.configNo = this.$store.state.configNos.meetingConfigNos.theme_bigscreen;
  },
}

</script>
  
<style scoped lang="less">
  @import "./configuration.less";
</style>
  