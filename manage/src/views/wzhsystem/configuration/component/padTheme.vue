<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">pad主题</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">设置pad主题</p>
    </Card>

    <Modal
        v-model="openModal"
        title="pad主题"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="350">
        <Form ref="dataForm" :label-width="60">
          <FormItem label="pad主题:">
             <Select v-model.trim="boardroomConfiguration.configValue"
                    placeholder="请选择状态"
                    class="base-config-content">
              <Option value="b">蓝色</Option>
              <Option value="r">红色</Option>
              <Option value="HUAWEI">华为</Option>
            </Select>
            <!-- <Select v-model.trim="boardroomConfiguration.configValue" placeholder="请选择主题" class="base-config-content">
              <Option v-for="theme in themeList" :value="theme.value" :key="theme.value">{{theme.name}}</Option>
            </Select> -->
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
  name: "padTheme",
  data () {
    return {
      themeList:[],
      openModal:false,
      boardroomConfiguration: {// 会议配置对象数据
        configId: "",// 会议配置对象id
        businessId: "",// 会议id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //业务类型
        configNo: "",// 配置编号
        configName: "pad主题",// 配置名称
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
    getTheme(){
      var param={}
      param.systemConfigList=[ this.$store.state.configNos.systemConfigNos.node_theme_list_config]
      this.$app
        .post("/config ", param)
        .then((res) => {
          if (res.data.code == 0) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if (item.configValue != "") {
                  this.themeList = JSON.parse(
                    item.configValue
                  );
                }
              }
            }) 
            
          }
        });
    },
    getConfig () {
      // this.getTheme();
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
    this.boardroomConfiguration.configNo = this.$store.state.configNos.meetingConfigNos.theme_pad;
  },
}

</script>
  
<style scoped lang="less">
  @import "./configuration.less";
</style>
  