<style lang="less" scoped>
/deep/ textarea.ivu-input {
  resize: none !important;
}
.formInput {
    width: 100%;
    :global(.inline) {
      // width: 100%;
      max-width: 200px;
      background-color: #fff;
      box-sizing: border-box;
      border-radius: 4px;
      box-shadow: 0 1px 6px #999 !important;
      z-index: 900;
      border-radius: 3px;
      :global(.ivu-cascader-menu) {
        width: 200px;
        :global(.ivu-cascader-menu-item) {
          width: 100%;
          :global(.w-full) {
            overflow: hidden;
            white-space: nowrap;
            text-overflow: ellipsis;
          }
        }
      }
    }
  }
</style>
<template>
  <div>
    <!--修改任务分配提示框-->
    <Modal
      :mask-closable="false"
      :width="1000"
      v-model.trim="modifyDetails"
      :title="isTopicShow ? '修改任务' : '添加任务'"
      @on-cancel="cancelModal"
      class-name="vertical-center-modal"
    >
      <Form
        v-if="modifyDetails"
        ref="step"
        :model="step"
        :label-width="100"
        :rules="stepRules"
      >
        <FormItem label="任务名称：" prop="taskDetailsName">
          <Input
            v-model.trim="step.taskDetailsName"
            type="text"
            placeholder="请输入任务名称"
          />
        </FormItem>
        <FormItem
          label="执行人："
          prop="executorUserName"
          class="lineupPeople"
        >
          <Button
            style="min-width: 100px; width: auto"
            @click="showPerPeople($event, 4)"
            :type="'primary'"
            :icon="step.executorUserName ? 'checkmark-round' : ''"
            >{{ step.executorUserName ? step.executorUserName : "选择执行人" }}
          </Button>
        </FormItem>
        <FormItem label="截止时间：" prop="taskAbortTime">
          <DatePicker
            id="datePicker"
            type="datetime"
            placeholder="请输入截止时间"
            style="width: 200px"
            v-model.trim="step.taskAbortTime"
            format="yyyy-MM-dd HH:mm"
            :editable="false"
            :options="startTimeOptions"
            :disabled-hours="disAbleHour"
            @on-change="step.taskAbortTime = $event"
          ></DatePicker>
        </FormItem>
        <FormItem label="完成情况：" v-if="isTopicShow" prop="completeScheduleDescription">
          <Input
            v-model.trim="step.completeScheduleDescription"
            type="textarea"
            :autosize="{ minRows: 3,maxRows: 3}"
            placeholder="请输入完成情况（完成任务后输入）"
          ></Input>
        </FormItem>
        <FormItem label="任务内容：" prop="taskMemo">
          <Input
            v-model.trim="step.taskMemo"
            type="textarea"
            :autosize="{ minRows: 3,maxRows: 3 }"
            placeholder="请输入任务内容"
          ></Input>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button size="large" @click="cancelModal">取消</Button>
        <Button
          :loading="loading"
          type="primary"
          size="large"
          @click="handleSubmit"
          >保存</Button
        >
      </div>
    </Modal>
  </div>
</template>
<script>
export default {
  name: "modifyTaskLocation",
  data() {
    const validateLine = (rule, value, callback) => {
      if (value == "" || value == undefined) {
        callback(new Error("请选择截止时间"));
      } else{
        let currentDate = new Date().getTime();
        let selectedData = new Date(value).getTime();
        if(selectedData < currentDate){
          callback(new Error("截止时间不能早于当前时间"));
        } else {
          callback();
        }
      }
    };
    return {
      modifyDetails: false, //控制任务详情弹窗
      disAbleHour:[],
      stepRules: {
        taskDetailsName: [
          {
            required: true,
            message: "请输入任务名称",
            trigger: "blur"
          },
          { type: "string", max: 150, message: "最多150字", trigger: "blur" }
        ],
        executorUserName: [
          {
            required: true,
            type: "string",
            max: 100,
            message: "请选择执行人",
            trigger: "change"
          }
        ],
        taskAbortTime: [
          { required: true, validator: validateLine, trigger: "change" }
        ],
        completeScheduleDescription: [
          { type: "string", max: 255, message: "最多255字", trigger: "blur" }
        ],
        taskMemo: [
          { type: "string", max: 255, message: "最多255字", trigger: "blur" }
        ],
        title: [
          {
            required: true,
            type: "string",
            max: 100,
            message: "最多100字",
            trigger: "blur"
          }
        ]
      },
      startTimeOptions: {
        disabledDate (date) {
          return date.valueOf() < Date.now() - 86400000;
        }
        // shortcuts(){

        // }
      } //禁止选择今天之前的日期
    };
  },
  props: {
    step: {
      type: Object,
      default: {}
    },
    modify: {
      type: Boolean,
      default: false
    },
    isTopicShow: {
      type: Boolean,
      default: false
    },
    loading: {
      type: Boolean,
      default: false
    },
    executorUserName: {
      type: String,
      default: ""
    }
  },
  methods: {
    cancelModal() {
      this.$emit("task-colse");
      this.$refs.step.resetFields();
    },
    showPerPeople(e, value) {
      this.$emit("showPerPeople", e, value);
    },
    handleSubmit() {
      this.$refs["step"].validate(valid => {
        this.$emit("task-submit", valid, this.step);
      });
    },
    },

  watch: {
    modify: function (val) {
      this.modifyDetails = val;
    },
    executorUserName: function (val) {
      this.step.executorUserName = val;
        this.$refs.step.validateField("executorUserName", val => {});
    }
  },
  created() {
    
  }
};
</script>
