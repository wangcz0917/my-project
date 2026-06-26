<template>
  <div>
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addEventLog"
              >添加</Button
            >
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">
            <Select
              v-model.trim="logEvent"
              filterable
              placeholder="请选择事件类型"
              style="width: 200px"
            >
              <Option
                v-for="item in eventList"
                :value="item.value"
                :key="item.value"
                >{{ item.label }}</Option
              >
            </Select>
            <Input
              v-model.trim="logSearch"
              placeholder="请输入事件名称查询"
              style="width: 200px"
              @on-change="searchList"
              clearable
            />
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <DragableTable
          v-model.trim="tableData1"
          :columns-list="tableColumns1"
        ></DragableTable>
        <!-- <Table :data="tableData1" :columns="tableColumns1" stripe></Table> -->

        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                title="是否删除所选事件？"
                @on-ok="ok"
                @on-cancel="cancel"
              >
                <Button type="error" icon="trash-a">删除</Button>
              </Poptip>
            </Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
            </Row>
          </Col>
          <Col span="7">
            <Row type="flex" justify="end" class="mainFooterR">
              <Page :total="100" :current="1" @on-change="changePage"></Page>
            </Row>
          </Col>
        </Row>
        <!--添加,修改事件提示框-->
        <Modal :mask-closable="false" v-model.trim="modal1" width="360">
          <p slot="header" style="color: #57c5f7; text-align: center">
            <Icon type="information-circled"></Icon>
            <span>{{ title }}</span>
          </p>
          <div style="text-align: center">
            <Form
              class="step-form"
              ref="step"
              :model="step"
              :rules="stepRules"
              :label-width="90"
              label-position="right"
            >
              <FormItem label="事件类型：" prop="editType">
                <Select
                  v-model.trim="step.editType"
                  placeholder="请选择类型"
                  filterable
                >
                  <Option
                    v-for="item in eventDialogList"
                    :value="item.value"
                    :key="item.value"
                    >{{ item.label }}</Option
                  >
                </Select>
              </FormItem>
              <FormItem label="事件名称：" prop="editName">
                <Input
                  v-model.trim="step.editName"
                  placeholder="请输入事件类型名称"
                ></Input>
              </FormItem>

              <FormItem label="事件描述：" prop="editInfo">
                <Input
                  v-model.trim="step.editInfo"
                  placeholder="请输入事件描述"
                ></Input>
              </FormItem>
            </Form>
          </div>
          <div slot="footer">
            <Button type="text" size="large" @click="cancelModal('step')"
              >取消</Button
            >
            <Button
              type="info"
              size="large"
              :loading="confirmLoading"
              @click="confirmModal('step')"
              >确认</Button
            >
          </div>
        </Modal>
        <!--删除提示框-->
        <Modal :mask-closable="false" v-model.trim="modal2" width="360">
          <p slot="header" style="color: #f60; text-align: center">
            <Icon type="information-circled"></Icon>
            <span>确认删除</span>
          </p>
          <div style="text-align: center">
            <p>删除后事件将无法恢复</p>
          </div>
          <div slot="footer">
            <Button
              type="error"
              size="large"
              long
              :loading="delLoading"
              @click="del"
              >删除</Button
            >
          </div>
        </Modal>
      </Row>
    </Card>
  </div>
</template>
<script>
import DragableTable from "../main-components/dragableTable.vue";
export default {
  components: {
    DragableTable,
  },
  data() {
    return {
      //选择事件类型列表
      eventList: [
        {
          value: "0",
          label: "查询",
        },
        {
          value: "1",
          label: "删除",
        },
        {
          value: "2",
          label: "修改",
        },
        {
          value: "3",
          label: "搜索",
        },
      ],
      logEvent: "", //绑定选择事件类型变量
      logSearch: "", //搜索
      title: "", //添加,修改提示框标题
      modal1: false, //隐藏，显示添加,修改提示框
      modal2: false, //隐藏，显示删除提示框
      delLoading: false, //是否开启删除按钮的加载中状态
      confirmLoading: false, //是否开启添加,修改提示框确认按钮的加载中状态
      tableData1: this.mockTableData1(),
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "事件类型名称",
          key: "eventType",
          render: (h, params) => {
            const row = params.row;
            const text =
              row.eventType === 0
                ? "查询"
                : row.eventType === 1
                ? "删除"
                : row.eventType === 2
                ? "修改"
                : "搜索";

            return h(
              "div",
              {
                props: {},
              },
              text
            );
          },
        },
        {
          title: "事件名称",
          key: "eventName",
        },
        {
          title: "事件描述",
          key: "eventInfo",
        },
        {
          title: "操作",
          width: 100,
          key: "action",
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "修改",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "edit",
                      size: "small",
                      shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.modal1 = true;
                        this.title = "修改事件";
                        this.step.editType =
                          this.eventDialogList[
                            this.tableData1[params.index].eventType
                          ].value;
                        this.step.editName =
                          this.tableData1[params.index].eventName;
                        this.step.editInfo =
                          this.tableData1[params.index].eventInfo;
                      },
                    },
                  }),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "删除",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "error",
                      icon: "trash-a",
                      size: "small",
                      shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.modal2 = true;
                      },
                    },
                  }),
                ]
              ),
            ]);
          },
        },
      ],
      //事件类型列表
      eventDialogList: [
        {
          value: "0",
          label: "查询",
        },
        {
          value: "1",
          label: "删除",
        },
        {
          value: "2",
          label: "修改",
        },
        {
          value: "3",
          label: "搜索",
        },
      ],
      step: {
        editType: "",
        editName: "",
        editInfo: "",
      },
      stepRules: {
        editName: [
          { required: true, message: "请选输入事件类型名称", trigger: "blur" },
        ],
      },
    };
  },
  methods: {
    mockTableData1() {
      return this.dataList();
    },
    dataList() {
      let data = [];
      for (let i = 0; i < 13; i++) {
        data.push({
          pkid: i,
          eventType: Math.floor(Math.random() * 4),
          eventName: "删除议题" + Math.floor(Math.random() * 100 + 1),
          eventInfo: "超级管理员2018-6-6删除了无纸化会议",
        });
      }
      return data;
    },
    //添加提示框
    addEventLog() {
      this.modal1 = true;
      this.title = "添加事件";
    },
    //确定事件
    confirmModal(formName) {
      this.$refs[formName].validate((valid) => {
        if (valid) {
          this.confirmLoading = true;
          setTimeout(() => {
            this.confirmLoading = false;
            this.modal1 = false;
            this.$refs[formName].resetFields();
            if (this.title == "添加事件") {
              this.$Message.success("添加成功");
            } else {
              this.$Message.success("修改成功");
            }
          }, 2000);
        }
      });
    },
    //取消事件
    cancelModal(formName) {
      this.modal1 = false;
      this.$refs[formName].resetFields();
    },
    //删除提示
    del(index) {
      this.delLoading = true;
      setTimeout(() => {
        this.delLoading = false;
        this.modal2 = false;
        this.$Message.success("删除成功");
        this.remove(index);
      }, 2000);
    },
    //单个删除操作
    remove(index) {
      this.tableData1.splice(index, 1);
    },
    //选择删除
    ok() {
      this.$Message.info("删除操作");
    },
    //取消删除
    cancel() {
      //this.$Message.info('取消操作');
    },
    search(data, argumentObj) {
      //console.log(data, argumentObj);
      let res = data;
      let dataClone = data;
      for (let argu in argumentObj) {
        if (argumentObj[argu].length > 0) {
          res = dataClone.filter((d) => {
            return d[argu].indexOf(argumentObj[argu]) > -1;
          });
          dataClone = res;
        }
      }
      return res;
    },
    //搜索
    searchList() {
      this.tableData1 = this.search(this.tableData1, {
        eventType: this.logEvent,
        eventName: this.logSearch,
      });
    },
    //翻页
    changePage() {
      this.tableData1 = this.dataList();
    },
  },
};
</script>
