<style lang="less" scoped>
.mainHeaderL {
  color: #999;
  padding-right: 12px;
}
/deep/ .vertical-center-modal .ivu-card-head {
  border: none;
}
.mainHeader {
  height: auto;
  word-break: break-all;
}
.mainHeaderR{
  word-break: break-all;
}
</style>
<template>
  <div>
    <!-- 任务详情弹框 -->
    <Modal
      :mask-closable="false"
      :width="1000"
      v-model.trim="approvedMemo"
      title="任务内容"
      class-name="vertical-center-modal"
      footer-hide
      @on-cancel="closeUser"
    >
      <Row type="flex" justify="center" align="middle" class="advanced-router">
        <Col span="24">
          <Card shadow="" style="box-shadow: none">
            <Row slot="title" class="mainHeader">
              <Col span="24">
                <h2 style="margin: 0 8px 10px;word-break: break-all;">
                  {{ taskDetailsList.taskDetailsName }}
                </h2>
              </Col>
            </Row>
            <Row slot="title" class="mainHeader">
              <Col span="2">
                <Row type="flex" justify="end" class="mainHeaderL"
                  >议题名称:</Row
                >
              </Col>
              <Col span="22">
                <Row type="flex" justify="start" class="mainHeaderR">{{
                  taskDetailsList.taskTopicName
                    ? taskDetailsList.taskTopicName
                    : "无"
                }}</Row>
              </Col>
            </Row>
            <Row slot="title" class="mainHeader">
              <Col span="2">
                <Row type="flex" justify="end" class="mainHeaderL"
                  >任务状态:</Row
                >
              </Col>
              <Col span="22">
                <Row type="flex" justify="start" class="mainHeaderR">{{
                  taskDetailsList.status === 2 ? "未完成" : "已完成"
                }}</Row>
              </Col>
            </Row>
            <Row slot="title" class="mainHeader">
              <Col span="2">
                <Row type="flex" justify="end" class="mainHeaderL">执行人:</Row>
              </Col>
              <Col span="22">
                <Row type="flex" justify="start" class="mainHeaderR">{{
                  taskDetailsList.executorUserName
                }}</Row>
              </Col>
            </Row>
            <Row slot="title" class="mainHeader">
              <Col span="2">
                <Row type="flex" justify="end" class="mainHeaderL"
                  >创建时间:</Row
                >
              </Col>
              <Col span="22">
                <Row type="flex" justify="start" class="mainHeaderR">{{
                  taskDetailsList.createTime
                }}</Row>
              </Col>
            </Row>
            <Row slot="title" class="mainHeader">
              <Col span="2">
                <Row type="flex" justify="end" class="mainHeaderL"
                  >截止时间:</Row
                >
              </Col>
              <Col span="22">
                <Row type="flex" justify="start" class="mainHeaderR">{{
                  taskDetailsList.taskAbortTime
                }}</Row>
              </Col>
            </Row>
            <Row slot="title" class="mainHeader">
              <Col span="2">
                <Row type="flex" justify="end" class="mainHeaderL"
                  >任务内容:</Row
                >
              </Col>
              <Col span="22">
                <Row type="flex" justify="start" class="mainHeaderR"
                  >{{
                    taskDetailsList.taskMemo ? taskDetailsList.taskMemo : "无"
                  }}
                </Row>
              </Col>
            </Row>
            <Row slot="title" class="mainHeader">
              <Col span="2">
                <Row type="flex" justify="end" class="mainHeaderL"
                  >完成情况:</Row
                >
              </Col>
              <Col span="22">
                <Row type="flex" justify="start" class="mainHeaderR"
                  >{{
                    taskDetailsList.completeScheduleDescription ? taskDetailsList.completeScheduleDescription : "无"
                  }}
                </Row>
              </Col>
            </Row>
          </Card>
        </Col>
      </Row>
    </Modal>
  </div>
</template>
<script>
export default {
  name: "mytaskDetails",
  data() {
    return {
      approvedMemo: false, //任务详情弹框控制
    };
  },
  props: {
    taskDetailsList: {
      type: Object,
      default: {},
    },
    approved: {
      type: Boolean,
      default: false,
    },
  },
  methods: {
    closeUser() {
      this.$emit("module-colse");
    },
  },
  watch: {
    approved: function (val) {
      this.approvedMemo = val;
    },
  },
};
</script>
