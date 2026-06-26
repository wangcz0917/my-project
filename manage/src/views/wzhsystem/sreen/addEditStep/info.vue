<template>
  <div class="step-div">
    <Form
      class="step-form systemMain"
      ref="step"
      @submit.native.prevent
      :model="step"
      :rules="stepRules"
      :label-width="120"
    >
      <FormItem label="模板名称：" prop="tempname">
        <Input v-model.trim="step.tempname" type="text" placeholder="请输入模板名称"></Input>
      </FormItem>

      <FormItem label="模板类型：">
        <RadioGroup v-model.trim="step.temptype" @on-change="radioCheck">
          <Radio :label="1" :disabled="pkID!=0?true:false">前屏布局</Radio>
          <Radio :label="16" :disabled="pkID!=0?true:false">新款前屏布局</Radio>
          <Radio :label="2" :disabled="pkID!=0?true:false">后屏布局</Radio>
          <Radio :label="3" :disabled="pkID!=0?true:false">大屏布局</Radio>
          <Radio :label="4" :disabled="pkID!=0?true:false">墨水屏布局</Radio>
          <Radio :label="5" :disabled="pkID!=0?true:false">桌牌布局</Radio>
          <Radio :label="13" :disabled="pkID!=0?true:false">老款墨水屏布局</Radio>
          <Radio :label="14" :disabled="pkID!=0?true:false">新款墨水屏布局</Radio>
        </RadioGroup>
      </FormItem>

      <FormItem label="展示元素：" prop="showelementcolll">
        <CheckboxGroup v-model.trim="step.showelementcolll" @on-change="changeShowele">
          <Checkbox :label="2" v-show="tempShow.frontScreen" :disabled="tempShow.disabled">会议名</Checkbox>
          <Checkbox :label="4" v-show="tempShow.bigScreen">参会人名</Checkbox>
          <Checkbox :label="8" v-show="tempShow.bigScreen">参会人职务</Checkbox>
          <Checkbox :label="16" v-show="tempShow.bigScreen">参会人单位</Checkbox>
          <Checkbox :label="1" v-show="tempShow.backScreen">进入系统</Checkbox>
          <Checkbox :label="64" v-show="tempShow.backScreen">退出登录</Checkbox>
        </CheckboxGroup>
      </FormItem>

      <FormItem label="是否为默认模板：">
        <RadioGroup v-model.trim="step.LTisdefault">
          <Radio :label="1">是</Radio>
          <Radio :label="0">否</Radio>
        </RadioGroup>
      </FormItem>

      <div class="systemBottom">
        <Button @click="pageBack">返回</Button>
        <Button @click="handleSubmit('next')" style="float:right;" type="primary">下一步</Button>
      </div>
    </Form>
  </div>
</template>

<script>
export default {
  props: {
    stepNum: Number,
    layoutID: Number,
    pkID: String,
    editStep: Object
  },
  data() {
    return {
      tempShow: {
        frontScreen: true,
        backScreen: true,
        bigScreen: true,
        disabled: false
      },
      step: {
        pkid: "",
        tempname: "",
        temptype: 1,
        showelementcolll: [],
        LTisdefault: 0,
        createtype: 1,
        dpiType: 2
      },

      stepRules: {
        tempname: [
          {required: true, trigger: 'blur', message: '请填写模板名称'},
          {trigger: 'blur', validator: this.$misc.validateInput},
          {type: 'string', max: this.$misc.max, message: '最多' + this.$misc.max + '字', trigger: 'blur'}
        ],
        showelementcolll: [
          {
            required: true,
            type: "array",
            min: 1,
            message: "请先选择元素",
            trigger: "change"
          }
        ]
      }
    };
  },
  methods: {
    pageBack() {
      this.$router.push({
        name: "system-sreen"
      });
    },
    changeShowele(val) {
      this.$emit("removeKey");
    },
    handleSubmit(num) {
      var that = this;
      this.$refs["step"].validate(valid => {
        if (valid) {
          this.$emit("childByValue", this.step, "info");
          let stepTemp = that.$store.state.systemStepNumTemp;
          if (stepTemp > that.stepNum) {
            //事件监听到父级执行
            that.$emit("submitFun", stepTemp);
          } else {
            //事件监听到父级执行
            that.$emit("submitFun", num);
          }
        }
      });
    },
    radioCheck() {
      // 选择模板类型时清除选中的元素
      this.$emit("removeKey");
      this.step.showelementcolll = new Array(); //初始化展示元素
      this.tempShowF(this.step.temptype);
    },
    tempShowF(val) {
      if (val == 1 || val == 5 || val == 16) {
        this.tempShow.frontScreen = false;
        this.tempShow.backScreen = false;
        this.tempShow.bigScreen = true;
      } else if (val == 2) {
        this.tempShow.frontScreen = true;
        this.tempShow.backScreen = true;
        this.tempShow.bigScreen = true;
        this.tempShow.disabled = false;
      } else if (val == 3) {
        if(this.step.showelementcolll.length == 0){
          this.step.showelementcolll.push(2);
        }
        this.tempShow.frontScreen = true;
        this.tempShow.backScreen = false;
        this.tempShow.bigScreen = false;
        this.tempShow.disabled = true;
      }else if (val == 4) {
        this.tempShow.frontScreen = false;
        this.tempShow.backScreen = false;
        this.tempShow.bigScreen = true;
      } else if (val == 13) {
        var judgeArr = [];
        this.tempShow.backScreen = false;
        this.tempShow.bigScreen = true;
        this.tempShow.frontScreen = false;
        this.tempShow.issueName = false;
        this.step.showelementcolll.forEach(el => {
          if (el != 2 && el != 32) {
            judgeArr.push(el);
          }
        });
        this.step.showelementcolll = judgeArr;
      }else if (val == 14) {
        var judgeArr = [];
        this.tempShow.backScreen = false;
        this.tempShow.bigScreen = true;
        this.tempShow.frontScreen = false;
        this.tempShow.issueName = false;
        this.tempShow.type=false;
        this.step.showelementcolll.forEach(el => {
          if (el != 2 && el != 32) {
            judgeArr.push(el);
          }
        });
        this.step.showelementcolll = judgeArr;
        this.tempShow.nodeElement = true;
      }
    }
  },
  mounted() {
    let arr = Object.getOwnPropertyNames(this.editStep);
    if (this.pkID !== "") {
      this.$app
        .post("/sreen/getLayoutTempAllByTempId", {
          layoutID: this.pkID
        })
        .then(res => {
          if (res.data.code == 0) {
            this.step = this.$misc.getTargetObject(res.data.data, [
              "pkid",
              "tempname",
              "temptype",
              "showelementcolll",
              "LTisdefault",
              "createtype",
              "uploadUrl",
              "dpiType",
              "width",
              "height"
            ]);
            if (arr.length > 1) {
              this.step.showelementcolll = this.editStep.showelementcolll;
            }
            this.tempShowF(this.step.temptype);
          } else {
            this.$Message.error("请求失败，请联系管理员");
          }
        });
    } else {
      //证明编辑时有值
      //console.log(this.editStep);

      //console.log(arr);
      if (arr.length > 1) {
        this.step = this.$misc.getTargetObject(this.editStep, [
          "tempname",
          "temptype",
          "LTisdefault",
          "showelementcolll",
          "createtype",
          "uploadUrl",
          "dpiType"
        ]);
      }
      this.tempShowF(this.step.temptype);
    }
  }
};
</script>
