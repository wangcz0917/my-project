<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">桌牌配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon> 编辑</div>
      </div>
      <p class="cardTitle">设置桌牌相关配置</p>
    </Card>

    <Modal
      v-model="openModal"
      title="桌牌配置"
      :mask-closable="false"
      @on-cancel="openModal = false"
      width="370">
      <Form 
        ref="dataForm" 
        :label-width="90" 
        :model="boardroomConfiguration.configValue"
        :rules="stepRules"
      >
        <FormItem label="桌牌线程数:" prop="threadNumber">
          <InputNumber :min="1" v-model="boardroomConfiguration.configValue.threadNumber"></InputNumber>
        </FormItem>
        <FormItem label="桌牌默认端口:" prop="tableDefaultPort">
          <InputNumber :min="1" v-model="boardroomConfiguration.configValue.tableDefaultPort"></InputNumber>
        </FormItem>
        <FormItem label="桌牌网段:" prop="tableNetworkSegment">
          <Input type="text" v-model="boardroomConfiguration.configValue.tableNetworkSegment" placeholder="请输入桌牌网段，格式：192.168.87.*"></Input>
        </FormItem>
        <FormItem label="终端自动绑定:" prop="nodeAutomaticBind">
          <Radio-group v-model="boardroomConfiguration.configValue.nodeAutomaticBind">
            <Radio label="0">关闭</Radio>
            <Radio label="1">开启</Radio>
          </Radio-group>
        </FormItem>
        <FormItem label="桌牌类型:">
          <Select v-model="boardroomConfiguration.configValue.tableNodeType">
            <Option v-for="item in tableCardList" :value="item.value" :key="item.value">{{ item.label }}</Option>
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
    name: "ThreadNumberConfig",
    data() {
      return {
        openModal:false,
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 会议室id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.boardroom, //业务类型
          configNo: "",// 配置编号
          configName: "桌牌配置",// 配置名称
          configValue: {
            threadNumber:3,           // 桌牌线程数
            tableNetworkSegment:"",   // 桌牌网段
            tableDefaultPort:0,       // 桌牌默认端口
            nodeAutomaticBind:"0",     // 终端自动绑定
            tableNodeType:"6",        // 桌牌类型
          },// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
        stepRules: {
          tableNetworkSegment: [
            {trigger: 'blur', validator: this.validateIp},
          ],
        },
        tableCardList:[
          {
            label:"桌牌",
            value:"6" 
          },
          {
            label:"新款桌牌",
            value:"18" 
          },
        ],
      }
    },
    props: {},
    methods: {
      validateIp(rule, value, callback) {
        let splits = value.split(".");
        if(value && (splits.length != 4 || splits[3] != "*")) {
          return callback(new Error("桌牌网段错误"));
        }else{
          return callback();
        }
      },
      changEdit(){
        this.getConfig();
      },
      getConfig () {
        this.$refs.dataForm.resetFields();
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            if (res.data.data && res.data.data.configValue) {
              this.boardroomConfiguration = res.data.data;
              this.boardroomConfiguration.configValue = JSON.parse(res.data.data.configValue);
            } else{
              this.boardroomConfiguration.configValue = {
                threadNumber:3,           // 桌牌线程数
                tableNetworkSegment:"",   // 桌牌网段
                tableDefaultPort:0,       // 桌牌默认端口
                nodeAutomaticBind:"0",     // 终端自动绑定
                tableNodeType:"6",        // 桌牌类型
              }
            }
            this.openModal = true;
          }
        });
      },
      handleSubmit () {
        this.$refs["dataForm"].validate(valid => {
          if (valid) {
            this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
              if (res.data.code == 0) {
                this.$Message.success("保存成功");
              } else {
                this.$Message.error(res.data.msg);
              }
              this.openModal = false;
            });
          }
        })
      },
     
    },
    created() {
      this.boardroomConfiguration.businessId = this.$route.query.id;
      this.boardroomConfiguration.configNo = this.$store.state.configNos.boardroomConfigNos.table_config;
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
