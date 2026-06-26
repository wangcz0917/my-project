<template>
  <Modal v-model="authModal" title="授权" :width="modalWidth" :mask-closable="false">
    <div class="modal-content">
      <Form
        ref="formValidate"
        :model="formValidate"
        :rules="ruleValidate"
        :label-width="90"
      > 
        <FormItem label="原配置参数：" v-if="systemObj.authorizedStatus">
          <div style="white-space: pre-wrap; word-break: break-all;">{{ systemObj.systemText || systemObj.configValue }}</div>
        </FormItem>
        <FormItem label="授权内容：" v-if="systemObj.authorizedStatus || systemObj.originallyText">
          <div style="white-space: pre-wrap; word-break: break-all;">{{ systemObj.originallyText || systemObj.authorizedValue }}</div>
        </FormItem>
        <FormItem label="授权结果：" prop="status">
          <RadioGroup v-model="formValidate.status" @on-change="changeUserStatus">
            <Radio :label="statusEnums.normal.value">通过</Radio>
            <Radio :label="statusEnums.unauthorized.value">不通过</Radio>
          </RadioGroup>
        </FormItem>
        <FormItem label="备注：" prop="authorizedRemark">
          <Input
            v-model="formValidate.authorizedRemark"
            type="textarea"
            :autosize="{ minRows: 5 }"
            placeholder="请输入授权备注"
          ></Input>
        </FormItem>
      </Form>
    </div>
    <div slot="footer">
      <Button type="text" @click="cancelAuth">取消</Button>
      <Button type="primary" :disabled="systemObj.authorizedStatus && systemObj.authorizedStatus != statusEnums.authorizing.value" @click="handleStatusChange"
        >确定</Button
      >
    </div>
  </Modal>
</template>

<script>
export default {
  props: {
    statusEnums: {
      type: Object,
      default: () => ({}),
    },
    systemObj: {
      type: Object,
      default: () => ({}),
    },
    modalWidth: {
      type: String,
      default: "520",
    },
  },
  data () {
    const validateReason = (rule, value, callback) => {
      if (this.formValidate.status == 7 && !value.trim()) {
        callback(new Error('请输入授权备注'));
      } else {
        callback();
      }
    };
    return {
      // 授权弹框
      authModal:false,
      // 授权表单数据
      formValidate:{
        status: 1,
        authorizedRemark:'',
      },
      // 授权表单验证规则
      ruleValidate: {
        authorizedRemark: [
          { validator: validateReason, trigger: 'blur' } // 组合触发验证
        ]
      },
    }
  },
  methods: {
    changeUserStatus() {
      // 状态变更时立即触发备注校验
      this.$refs.formValidate.validateField('authorizedRemark');
    },
    // 改变授权状态
    handleStatusChange(){
      this.$refs["formValidate"].validate(valid => {
        if (valid) {
          this.$emit('handleStatusChange',this.formValidate);
          this.cancelAuth();
        }
      })
    },
    cancelAuth () {
      this.authModal = false;
      this.$refs.formValidate.resetFields();
    },
  },
}
</script>

<style lang="less" scoped>

</style>