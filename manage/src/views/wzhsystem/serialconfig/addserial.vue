<template>
  <div>
    <Card>
      <p slot="title">
        <Icon type="ios-list"></Icon> {{modelName}}
      </p>
      <Row>
        <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">
          <FormItem label="串口名称：" prop="sName">
            <Input v-model.trim="step.sName" spType="text" placeholder="请输入串口名称"></Input>
          </FormItem>
          <!--<FormItem label="编号：" prop="sNo">-->
            <!--<Input v-model.trim="step.sNo" spType="text" placeholder="请输入编号"></Input>-->
          <!--</FormItem>-->
          <FormItem label="类型：">
            <Select v-model="step.spType" style="width:200px" placeholder="请选择类型">
              <Option v-for="item in typeList" :value="item.value" :key="item.value">{{ item.label }}</Option>
            </Select>
          </FormItem>
          <FormItem label="用途：">
            <Select v-model="step.sUse" style="width:200px" placeholder="请选择用途">
              <Option v-for="item in useList" :value="item.value" :key="item.value">{{ item.name }}</Option>
            </Select>
          </FormItem>
          <FormItem label="串口号：">
            <InputNumber style="width: 100%;" v-model.trim="step.spCode" spType="text" placeholder="请输入串口号（纯数字）"></InputNumber>
            <!-- InputNumber -->
          </FormItem>
          <FormItem label="编码格式：">
            <Select v-model="step.wEncoding" style="width:200px" placeholder="请选择格式">
              <Option v-for="item in formatList" :value="item.value" :key="item.value">{{ item.name }}</Option>
            </Select>
          </FormItem>
          <FormItem label="自定义：">
            <Input v-model.trim="step.sCustom" spType="text" placeholder="请输入自定义"></Input>
          </FormItem>
          <FormItem label="是否默认：">
            <i-switch v-model.trim="step.isDefault" :true-value="1" :false-value="0">
              <span slot="open">是</span>
              <span slot="close">否</span>
            </i-switch>
          </FormItem>
          <FormItem label="是否启用：">
            <i-switch v-model.trim="step.isEnable" :true-value="1" :false-value="0">
              <span slot="open">是</span>
              <span slot="close">否</span>
            </i-switch>
          </FormItem>
        </Form>
        <div class="fr" style="float:right;">
          <Button @click="handleBack" style="width:100px;">返回</Button>
          <Button @click="handleSubmit" style="width:100px;margin-left:20px;" type="primary">保存</Button>
        </div>
      </Row>
    </Card>
  </div>
</template>

<script>
export default {
  data() {
    return {
      pkid: undefined,
      modelName:"添加串口",
      states:"add",
      step: {
        sName: "",//名称
        sNo: "",//编号
        spType: null,//串口类型
        sUse: null,//用途
        spCode: "",//串口号
        wEncoding: "",//编码格式
        isDefault: 0,//是否默认
        isEnable: 0,//是否启用
        sCustom:"",//自定义
      },
      typeList: [
        {
          value: 1,
          label: "RS485"
        },
        {
          value: 2,
          label: "RS232"
        }
      ],
      useList: [],
      formatList: [],
      stepRules: {
        sName: [
          {required: true, trigger: 'blur', message: '请输入名称'},
          {trigger: 'blur', validator: this.$misc.validateInput},
          {type: 'string', max: this.$misc.max, message: '最多' + this.$misc.max + '字', trigger: 'blur'}
        ],
       // sNo: [{ required: true, message: "请输入编号", trigger: "blur" }]
      }
    };
  },
  methods: {
    //枚举类型
    findDataList(){
      this.$app.post("/serialPort/findList").then(res => {
        if (res.data.code == 0) {
          this.useList = res.data.data.configUse;
          this.formatList = res.data.data.configEncoding
        }
      });
    },
    //渲染数据
    dataList(){
      this.$app.post("/serialPort/list",{
        pkid:this.pkid
      }).then(res => {
        if (res.data.code == 0) {
          this.step = res.data.data.serialPortConfig;
        }
      });
    },
    handleBack() {
      this.$emit("changedserial", true);
    },
    handleSubmit() {
      this.$refs["step"].validate(valid => {
        if (valid) {
          if(this.states=="add") {
            this.$app.post("/serialPort/save", this.step).then(res => {
              if (res.data.code == 0) {
                this.$Message.success('保存成功');
                this.$emit("changedserial", true);
              }
            });
          }else{
            this.$app.post("/serialPort/update", this.step).then(res => {
              if (res.data.code == 0) {
                this.$Message.success('修改成功');
                this.$emit("changedserial", true);
              }
            });
          }
        }
      });
    }
  },
  created() {
    this.findDataList();
    this.pkid=this.$store.state.serialid
    if(this.pkid!=undefined){
      this.dataList();
      this.states = "edit";
      this.modelName = "修改串口";
    }
  }
};
</script>
