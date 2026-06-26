<template>
  <div>
    <Card>
      <p slot="title">
        <Icon type="ios-list"></Icon>
        {{modelName}}
      </p>
      <Row>
        <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="120">
          <FormItem label="名称：" prop="wName">
            <Input v-model.trim="step.wName" type="text" placeholder="请输入WebSocket名称"/>
          </FormItem>
          <!--<FormItem label="编号：" prop="wNo">-->
            <!--<Input v-model.trim="step.wNo" type="text" placeholder="请输入WebSocket编号"/>-->
          <!--</FormItem>-->
          <FormItem label="IP地址：" prop="wAddress">
            <Input v-model.trim="step.wAddress" type="text" placeholder="请输入格式如:  ws://192.168.88.3:8070/socket/init"/>
          </FormItem>
          <FormItem label="开启内部ip地址：" prop="isOpenInternalAddress">
            <i-switch size="large" v-model="step.isOpenInternalAddress" :true-value="1" :false-value="0">
              <span slot="1">是</span>
              <span slot="0">否</span>
            </i-switch>
          </FormItem>
          <FormItem label="内部IP地址：" prop="internalAddress" v-if="step.isOpenInternalAddress==1">
            <Input v-model.trim="step.internalAddress" type="text"
                    placeholder="请输入格式如:  ws://192.168.88.3:8070/socket/init"/>
          </FormItem>

          <FormItem label="开启https地址：">
            <i-switch size="large" v-model="step.isOpenHttpsAddress" :true-value="1" :false-value="0">
              <span slot="1">是</span>
              <span slot="0">否</span>
            </i-switch>
          </FormItem>

          <FormItem label=" https地址：" prop="httpsAddress" v-if="step.isOpenHttpsAddress==1">
            <Input v-model.trim="step.httpsAddress" type="text"
                    placeholder="请输入格式如:  https://192.168.88.3"/>
          </FormItem>

          <FormItem label="用途：" prop="use">
            <Select v-model="step.wUse" placeholder="请选择用途">
              <Option v-for="item in useList" :value="item.value" :key="item.value">{{ item.label }}</Option>
            </Select>
          </FormItem>
          <FormItem label="编码格式：" prop="format">
            <Select v-model="step.wEncoding" placeholder="请选择格式">
              <Option
                v-for="item in formatList"
                :value="item.value"
                :key="item.value"
              >{{ item.name }}</Option>
            </Select>
          </FormItem>
          <FormItem label="是否默认：" prop="isDefault">
            <i-switch size="large" v-model="step.isDefault" :true-value="1" :false-value="0">
              <span slot="1">是</span>
              <span slot="0">否</span>
            </i-switch>
          </FormItem>
          <FormItem label="是否启用：" prop="status">
            <i-switch size="large" v-model="step.isEnable" :true-value="1" :false-value="0">
              <span slot="1">是</span>
              <span slot="0">否</span>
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
      states: "add",
      modelName: "添加WebSocket",
      step: {
        wName: "", //名称
        wNo: "", //编号
        wUse: "", //用途
        wAddress: "", //服务端地址
        internalAddress: "",// 内部IP地址，用于代码中切图之后回调请求
        isOpenInternalAddress: 0,// 是否开启内部IP地址
        wEncoding: null, //编码格式
        isDefault: 0, //是否默认
        isEnable: 0, //是否启用,
        httpsAddress: "",// https地址，用于代码中切图之后回调请求
        isOpenHttpsAddress: 0,// 是否开启https地址
      },
      useList: [{ value: 0, label: "业务通" }, { value: 1, label: "其他" }],
      formatList: [],
      stepRules: {
        wName: [
          {required: true, trigger: 'blur', message: '请输入WebSocket名称'},
          {trigger: 'blur', validator: this.$misc.validateInput},
          {type: 'string', max: this.$misc.max, message: '最多' + this.$misc.max + '字', trigger: 'blur'}
        ],
        // wNo: [{ required: true, message: "请输入编号", trigger: "blur" }],
        wAddress: [
          { required: true, message: "请输入IP地址", trigger: "blur" }
        ],
        internalAddress: [
          { required: true, message: "请输入内部IP地址", trigger: "blur" }
        ],
        httpsAddress: [
          { required: true, message: "请输入https地址", trigger: "blur" }
        ]
      }
    };
  },
  methods: {
    // 返回按钮
    handleBack() {
      this.$emit("changed", true);
    },
    //枚举类型
    findDataList() {
      this.$app.post("/webSocket/findList").then(res => {
        if (res.data.code == 0) {
          this.formatList = res.data.data.configEncoding;
        }
      });
    },
    //渲染数据
    dataList() {
      this.$app
        .post("/webSocket/list", {
          // pkid:this.$route.query.id
          pkid: this.pkid
        })
        .then(res => {
          if (res.data.code == 0) {
            this.step = res.data.data.webSocketConfig;
            this.step.isOpenHttpsAddress = this.step.isOpenHttpsAddress == 1? 1 :0;
            this.step.isOpenInternalAddress = this.step.isOpenInternalAddress == 1? 1 :0;

            this.formatList = res.data.data.configEncoding;
          }
        });
    },
    //确定按钮
    handleSubmit() {
      this.$refs["step"].validate(valid => {
        if (valid) {
          if (this.states == "add") {
            this.$app.post("/webSocket/save", this.step).then(res => {
              if (res.data.code == 0) {
                this.$Message.success("保存成功");
                this.$emit("changed", true);
              }
            });
          } else {
            this.$app.post("/webSocket/update", this.step).then(res => {
              if (res.data.code == 0) {
                this.$Message.success("修改成功");
                this.$emit("changed", true);
              }
            });
          }
        }
      });
    }
  },
  created() {
    this.pkid=this.$store.state.webSocketid
    if(this.pkid!=undefined){
      this.dataList();
      this.states = "edit";
      this.modelName = "修改WebSocket";
    }

    this.findDataList();
  }
};
</script>
