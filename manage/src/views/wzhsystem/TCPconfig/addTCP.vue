<template>
  <div>
    <Card>
      <p slot="title">
        <Icon type="ios-list"></Icon>
        {{ modelName }}
      </p>
      <Row>
        <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">
          <FormItem label="名称：" prop="tName">
            <Input v-model.trim="step.tName" type="text" placeholder="请输入TCPConfig名称"></Input>
          </FormItem>
          <!--<FormItem label="编号：" prop="tNo">-->
          <!--<Input v-model.trim="step.tNo" type="text" placeholder="请输入TCPConfig编号"></Input>-->
          <!--</FormItem>-->
          <FormItem label="用途：">
            <Select v-model="step.tUse" style="width:200px" placeholder="请选择用途">
              <Option v-for="item in useList" :value="item.value" :key="item.value">{{ item.name }}</Option>
            </Select>
          </FormItem>

          <div v-if="step.tUse===10">
            <template v-for="(item, index) in step.configData">
              <FormItem v-if="item"
                        :key="item.index"
                        :label="'控制按钮id：'"
                        :required="true"
                        :prop="'configData.' + index"
                        :rules="voteNameRule"
              >
                <Row>
                  <div style="display:flex;">
                    <Col style="margin-right: 20px;min-width:150px">
                      <div>
                        <Input v-model.trim="item.controlId" placeholder="请输入控制按钮id"></Input>
                      </div>
                    </Col>
                    <Col>
                      <div style="display:flex;flex-wrap: wrap;">
                        <div v-for="(items,indexs) in item.button" :key="indexs"
                             style="
                              border:1px solid #dddee1;
                              border-radius: 4px;
                              margin-right: 20px;
                              padding-left: 8px;
                              height:33px;
                              display:flex;
                              flex-wrap: wrap;
                              margin-bottom: 10px;
                            ">
                          <span>{{ items.label }}：</span>
                          <RadioGroup
                            v-for="(list,lists) in item.operate"
                            :key="lists"
                            v-model="items.model">
                            <div @click.stop.prevent="handleRadioClick(index, indexs,list.value)">
                              <Radio :label="list.value">
                                {{ list.label }}
                              </Radio>
                            </div>

                          </RadioGroup>
                        </div>
                      </div>
                    </Col>
                    <Col span="2" v-show="isDelete">
                      <Button type="ghost"
                              @click="controlRemove(index)"
                      >删除
                      </Button>
                    </Col>
                  </div>
                </Row>
              </FormItem>
            </template>
            <FormItem>
              <Row>
                <Col span="8">
                  <Button type="dashed"
                          long
                          @click="handleAdd"
                          icon="plus-round">添加选项
                  </Button>
                </Col>
              </Row>
            </FormItem>
          </div>

          <FormItem label="对象：" v-show="step.tUse!==10">
            <Select v-model="step.TType" style="width:200px" placeholder="请选择对象">
              <Option v-for="item in objectList" :value="item.value" :key="item.value">{{ item.label }}</Option>
            </Select>
          </FormItem>
          <FormItem label="编码格式：" v-show="step.tUse!==10">
            <Select v-model="step.wEncoding" style="width:200px" placeholder="请选择格式">
              <Option v-for="item in formatList" :value="item.value" :key="item.value">{{ item.name }}</Option>
            </Select>
          </FormItem>
          <FormItem label="IP地址：">
            <Input v-model.trim="step.tip" type="text" placeholder="请输入IP地址"></Input>
          </FormItem>
          <FormItem label="端口号：">
            <InputNumber style="width: 100%;"  v-model.trim="step.tPort" placeholder="请输入端口号（纯数字）"></InputNumber>
          </FormItem>
          <FormItem label="自定义：" v-show="step.tUse!==10">
            <Input v-model.trim="step.tCustom" type="text" placeholder="请输入自定义内容"></Input>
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
          <Button @click="handleSubmit" style="width:100px;margin-left:20px;" :loading="loading" type="primary">保存
          </Button>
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
      modelName: "添加TCP",
      states: "add",
      loading: false,
      step: {
        tName: "",//名称
        tNo: "",//编号
        tUse: null,//用途
        TType: null,//对象
        tip: "",//IP地址
        tPort: null,//端口号
        wEncoding: 1,//编码格式
        isDefault: 0,//是否默认
        isEnable: 0,//是否启用
        tCustom: "",//自定义
        configData: [{
          controlId: "",// 控制id
          button: [
            {
              value: 0,
              label: "单击",
              model: ''
            },
            {
              value: 1,
              label: "双击",
              model: ''
            },
            {
              value: 2,
              label: "长按",
              model: ''
            },
          ],// 按钮控制，单机、双击、长按
          operate: [
            {
              value: 0,
              label: "全升",
              model: ''
            },
            {
              value: 1,
              label: "全降",
              model: ''
            },
            {
              value: 2,
              label: "全开",
              model: ''
            },
            {
              value: 3,
              label: "全关",
              model: ''
            },
          ],// 按钮操作，升、降、开、关
          index: 1,// 下标
        }],//配置中的项数据，用于储存字符串数据
      },
      useList: [],
      isDelete: false,//是否还能删除控制按钮
      configDataIndex: 1,//用作控制按钮的key值
      objectList: [
        {
          value: 1,
          label: "网转串"
        },
        {
          value: 2,
          label: "服务"
        },
        {
          value: 3,
          label: "其他"
        }
      ],
      formatList: [],
      stepRules: {
        tName: [
          {required: true, trigger: 'blur', message: '请输入名称'},
          {trigger: 'blur', validator: this.$misc.validateInput},
          {type: 'string', max: this.$misc.max, message: '最多' + this.$misc.max + '字', trigger: 'blur'}
        ],
        // tNo: [{ required: true, message: "请输入编号", trigger: "blur" }]
      },
      voteNameRule: {
        validator: (rule, value, callback) => {
          let controlId = value.controlId
          if (controlId === "") {
            callback(new Error("控制按钮id不能为空"));
          } else if (isNaN(controlId)) {
            callback(new Error("控制按钮id为数字"));
          } else {
            let ident = 0;
            this.step.configData.map((item, index) => {
              if (item.controlId == controlId) {
                ident++;
              }
            });
            if (ident != 1) {
              callback(new Error(`当前选项名称重复`));
            } else {
              callback();
            }
          }
        },
        trigger: "blur",
      },
    };
  },
  methods: {
    // 双击取消单选的选中状态
    handleRadioClick(index, lists, value) {
      var that = this
      if (this.step.configData[index].button[lists].model + '' == "" || this.step.configData[index].button[lists].model + '' != value) {
        this.step.configData[index].button[lists].model = value
        return
      }

      if (this.step.configData[index].button[lists].model + '' == value) {
        setTimeout(() => {
          that.step.configData[index].button[lists].model = ""
          this.$forceUpdate()
        });
        return
      }
    },
    //删除控制按钮
    controlRemove(index) {
      this.step.configData.splice(index, 1)
      if (this.step.configData.length == 1) {
        this.isDelete = false
      }
    },
    //添加控制按钮
    handleAdd() {
      let button = []
      let operate = []
      this.step.configData[0].button.forEach((item, index) => {
        button.push(
          {
            value: item.value,
            label: item.label,
            model: ''
          }
        )
      })
      this.step.configData[0].operate.forEach((item, index) => {
        operate.push(item)
      })
      this.step.configData.push({
        controlId: "",// 控制id
        button,// 按钮控制，单机、双击、长按
        operate,// 按钮操作，升、降、开、关
        index: ++this.configDataIndex,// 下标
      })
      this.isDelete = true
    },
    //枚举类型
    findDataList() {
      this.$app.post("/tcpConfig/findList").then(res => {
        if (res.data.code == 0) {
          this.useList = res.data.data.configUse;
          this.formatList = res.data.data.configEncoding
          //console.log(res.data.data.configEncoding)
        }
      });
    },
    //渲染数据
    dataList() {
      this.$app.post("/tcpConfig/list", {
        pkid: this.pkid
      }).then(res => {
        if (res.data.code == 0) {
          // 判断数据不为空
          if (res.data.data.tcpConfig.configData) {
            // 不为空则数据对象化
            res.data.data.tcpConfig.configData = JSON.parse(res.data.data.tcpConfig.configData);
            // 判断数据是否大于1,是则显示删除按钮
            res.data.data.tcpConfig.configData.length > 1 ? this.isDelete = true : this.isDelete = false;
            // 用作数据循环的key值
            this.configDataIndex = res.data.data.tcpConfig.configData.length;
          } else {
            // 为空则取默认值
            res.data.data.tcpConfig.configData = [{
              controlId: "",// 控制id
              button: [
                {
                  value: 0,
                  label: "单击",
                  model: ''
                },
                {
                  value: 1,
                  label: "双击",
                  model: ''
                },
                {
                  value: 2,
                  label: "长按",
                  model: ''
                },
              ],// 按钮控制，单机、双击、长按
              operate: [
                {
                  value: 0,
                  label: "全升",
                  model: ''
                },
                {
                  value: 1,
                  label: "全降",
                  model: ''
                },
                {
                  value: 2,
                  label: "全开",
                  model: ''
                },
                {
                  value: 3,
                  label: "全关",
                  model: ''
                },
              ],// 按钮操作，升、降、开、关
              index: 1,// 下标
            }];//配置中的项数据，用于储存字符串数据
          }

          this.step = res.data.data.tcpConfig;
        }
      });
    },
    handleBack() {
      this.$emit("changedtcp", true);
    },
    handleSubmit() {
      this.$refs["step"].validate(valid => {
        if (valid) {
          // 设置开启loading
          this.loading = true;
          if (this.states == "add") {
            this.$app.post("/tcpConfig/save", this.step).then(res => {
              if (res.data.code == 0) {
                this.$Message.success('保存成功');
                this.$emit("changedtcp", true);
              }
              // 设置取消loading
              this.loading = false;
            });
          } else {
            this.$app.post("/tcpConfig/update", this.step).then(res => {
              if (res.data.code == 0) {
                this.$Message.success('修改成功');
                this.$emit("changedtcp", true);
              }
              // 设置取消loading
              this.loading = false;
            });
          }
        }
      });
    }
  },
  created() {
    this.pkid = this.$store.state.tcpid
    this.findDataList();
    if (this.pkid != undefined) {
      this.dataList();
      this.states = "edit";
      this.modelName = "修改TCP";
    }
  }
};
</script>
