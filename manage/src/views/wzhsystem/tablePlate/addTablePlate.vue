<template>
  <div>
    <Card>
      <p slot="title">
        <Icon type="ios-list"></Icon> {{modelName}}
      </p>
      <Row>
        <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">
          <FormItem label="名称：" prop="tName">
            <Input v-model.trim="step.tName" type="text" placeholder="请输入桌牌名称"></Input>
          </FormItem>
          <FormItem label="桌牌网段：" prop="tip">
            <Input v-model.trim="step.tip" type="text" placeholder="请输入桌牌网段，格式：192.168.87.*"></Input>
          </FormItem>
          <FormItem label="端口号：">
            <InputNumber v-model.trim="step.tPort"></InputNumber>
          </FormItem>
          <FormItem label="刷图类型：" prop="tCustom">
            <Select v-model="step.tCustom" placeholder="请选择类型" @on-change="chageMode">
              <Option v-for="item in tablePlateType" :key="item.id" :value="item.id" :label="item.name"></Option>
            </Select>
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
      pkid:undefined,
      modelName:"添加桌牌配置",
      states:"add",
      step: {
        tName: "",//名称
        tNo: "",//编号
        tUse: 8,//用途
        tType: null,//对象
        tip: "",//IP地址
        tPort: 8088,//端口号
        wEncoding: 1,//编码格式
        isDefault: 0,//是否默认
        isEnable: 1,//是否启用
        tCustom: 6,//自定义
      },
      useList: [],
      formatList: [],
      tablePlateType: [
        {
          id: 6,
          name: "图片刷图",
        },
        {
          id: 10,
          name: "数据刷图",
        }
      ],
      stepRules: {
        tName: [
          {required: true, trigger: 'blur', message: '请输入名称'},
          {trigger: 'blur', validator: this.$misc.validateInput},
          {type: 'string', max: this.$misc.max, message: '最多' + this.$misc.max + '字', trigger: 'blur'}
        ],
        tip: [
          {required: true, trigger: 'blur', message: '请输入桌牌网段'},
          {trigger: 'blur', validator: this.validateIp},
        ],
        /*tCustom: [
          {trigger: 'blur', validator: this.validateLayoutTemp},
        ],*/
      }
    };
  },
  methods: {
    // 刷图类型选择
    chageMode(value) {
      // 根据选择类型默认端口号
      switch (value) {
        // 图片刷图
        case 6:{
          this.step.tPort = 8088;
          break;
        }
        // 数据刷图
        case 10:{
          this.step.tPort = 8089;
          break;
        }
        default:
          break;
      }
    },
    validateIp(rule, value, callback) {
      let splits = value.split(".");
      if(splits.length != 4 || splits[3] != "*") {
        return callback(new Error("桌牌网段错误"));
      }else{
        return callback();
      }
    },
    validateLayoutTemp(rule, value, callback) {
      if(!value) {
        return callback(new Error("请选择前屏模板"));
      }else{
        return callback();
      }
    },
    findLayoutTemp() {
      this.$app.post("/sreen/beforeScreenTemplate").then(res => {
        if (res.data.code == 0) {
          this.layoutTempList = res.data.data;
        }
      });
    },
    //渲染数据
    dataList(){
      this.$app.post("/tcpConfig/list",{
        pkid:this.pkid
        }).then(res => {
          if (res.data.code == 0) {
            const tcpConfig = res.data.data.tcpConfig;
            this.step.pkid = tcpConfig.pkid;
            this.step.tName = tcpConfig.tName;
            this.step.tPort = tcpConfig.tPort;
            this.step.tip = tcpConfig.tip;
            this.step.isDefault = tcpConfig.isDefault;
            this.step.isEnable = tcpConfig.isEnable;
            this.step.tCustom = parseInt(tcpConfig.tCustom);
          }
      });
    },
    handleBack() {
      this.$emit("changedTablePlate", true);
    },
    handleSubmit() {
      this.$refs["step"].validate(valid => {
        if (valid) {
          if(typeof (this.step.tPort) == "string") {
            this.step.tPort = null;
          }
          if(this.states=="add") {
            this.$app.post("/tcpConfig/save", this.step).then(res => {
              if (res.data.code == 0) {
                this.$Message.success('保存成功');
                this.$emit("changedTablePlate", true);
              }
            });
          }else{
            this.$app.post("/tcpConfig/update", this.step).then(res => {
              if (res.data.code == 0) {
                this.$Message.success('修改成功');
                this.$emit("changedTablePlate", true);
              }
            });
          }
        }
      });
    }
  },
  created() {
    this.pkid=this.$store.state.tablePlateId
    this.findLayoutTemp();
    if(this.pkid!=undefined){
      this.dataList();
      this.states = "edit";
      this.modelName = "修改桌牌配置";
    }
  }
};
</script>
