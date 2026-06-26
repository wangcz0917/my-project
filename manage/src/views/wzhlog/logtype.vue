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
            <Input
              v-model.trim="logSearch"
              placeholder="请输入事件类型名称"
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
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                title="是否删除所选类型？"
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
        <!--添加，修改事件提示框-->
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
              :label-width="120"
              label-position="right"
            >
              <FormItem label="事件类型名称：" prop="typeName">
                <Input
                  v-model.trim="step.typeName"
                  placeholder="请输入事件类型名称"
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
            <p>删除后类型将无法恢复</p>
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
      logSearch: "", //搜索
      modal1: false, //隐藏，显示添加,修改提示框
      title: "", //添加,修改提示框标题
      modal2: false, //隐藏，显示删除提示框
      delLoading: false, //是否开启删除按钮的加载中状态
      modal_editNoloading: false,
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
        },
        {
          title: "操作",
          key: "action",
          width: 100,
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
                        this.step.typeName =
                          this.tableData1[params.index].eventType;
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
      eventDialogList: [
        {
          value: "1",
          label: "查询",
        },
        {
          value: "2",
          label: "删除",
        },
        {
          value: "3",
          label: "修改",
        },
        {
          value: "4",
          label: "添加",
        },
      ],
      step: {
        typeName: "",
      },
      stepRules: {
        typeName: [
          { required: true, message: "请输入事件类型名称", trigger: "blur" },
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
          eventType: "搜索" + Math.floor(Math.random() * 100 + 1),
        });
      }
      return data;
    },
    //添加
    addEventLog() {
      this.modal1 = true;
      this.title = "添加事件";
    },
    //确定修改事件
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
    //取消修改事件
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
        eventType: this.logSearch,
      });
    },
    //翻页
    changePage() {
      this.tableData1 = this.dataList();
    },
  },
};
</script>
