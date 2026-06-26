<!-- 设备协议页面 -->
<template>
  <div class="equipment">
    <Card shadow>
      <Row slot="title" class="mainHeader">
        <Col span="24">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="handleAdd"
            >添加操作
            </Button
            >
          </Row>
        </Col>
      </Row>
      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <!--<DragableTable v-model.trim="tableData1" :columns-list="tableColumns1"></DragableTable>-->
        <!-- @on-selection-change="changeChose" -->
        <Table :data="tableData" :columns="tableColumns1" stripe></Table>

        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL"></Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              操作的管理，如设备开关等自定义操作
            </Row>
          </Col>
          <Col span="7">
            <Row type="flex" justify="end" class="mainFooterR">
              <Page
                :total="total"
                :page-size="pageSize"
                :current="currentPage"
                @on-change="handleCurrentChange"
              ></Page
              >
            </Row>
          </Col>
        </Row>
        <!-- 新增修改界面 -->
        <Modal
          width="40%"
          v-model="dialogVisible"
          :mask-closable="false"
          @on-visible-change="editFlagChange"
          :title="!isEditForm ? '添加操作' : '修改操作'"
        >
          <Form
            :label-width="120"
            ref="dataForm"
            :model="dataForm"
            :rules="dataRule"
          >
            <FormItem label="操作名称" prop="description">
              <Input
                type="text"
                v-model="dataForm.description"
                placeholder="请输入操作名称"
              />
            </FormItem>
          </Form>
          <div slot="footer">
            <Button type="text" @click="dialogVisible = false">取消</Button>
            <Button
              :loading="editLoading"
              type="primary"
              @click="submitEditForm"
            >确定
            </Button
            >
          </div>
        </Modal>
        <!-- 删除弹出层 -->
        <Modal
          v-model="delModelFlag"
          title="提示"
          @on-ok="ok"
          @on-cancel="cancel"
        >
          <p>此操作将删除设备操作, 是否继续?</p>
        </Modal>
      </Row>


    </Card>
  </div>
</template>

<script>
export default {
  data() {
    return {
      currentPage: 1, //分页控制数据
      pageSize: 12,
      total: 0, // 总数量
      deviceControlTypes: [], //编辑弹出层下拉选择数据
      deviceProtocolCodes: [], //编辑弹出层下拉选择数据
      dialogVisible: false, //新建编辑弹出层控制
      editLoading: false,
      delModelFlag: false, //删除弹出层控制
      delId: "", //删除项id
      isEditForm: false,//是否为编辑
      //编辑新建表单数据
      dataForm: {
        id:"",
        description: "",
      },
      // 表单校验
      dataRule: {
        description: [
          {required: true, message: "操作名称不能为空", trigger: "blur"},
        ],
      },

      // 表格数据
      tableData: [], //表格表头设置
      tableColumns1: [
        {
          title: "操作描述",
          key: "description"
        },
        {
          title: "操作",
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
                    content: "编辑",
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
                        //编辑数据清空
                        this.dataForm = {
                          description: "",
                        }
                        console.log(this.dataForm, 'this.dataForm')
                        //row 数据编辑
                        let row = JSON.parse(JSON.stringify(params.row))
                        this.isEditForm = true;
                        this.dialogVisible = true;

                        this.dataForm = row;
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
                      display: this.$_has("M_Notic_Delete")
                        ? "inline-block"
                        : "none",
                    },
                    on: {
                      click: () => {
                        this.delModelFlag = true;
                        this.delId = params.row.id;
                      },
                    },
                  }),
                ]
              )
            ]);
          }
        }
      ],

    };
  },
  methods: {
    // 删除确定
    ok() {
      let that = this;
      this.$app.post("/command-type/delete/" + this.delId).then((response) => {
        if (response.data.code === 200) {
          that.$Message.success("删除成功");
          that.delModelFlag = false;
          that.getCommandConfig();
        } else {
          that.$Message.error("删除失败");
        }
      });
    },
    // 删除取消
    cancel() {
      this.delModelFlag = false;
      this.$Message.info("已取消删除操作");
    },
    handleAdd() {
      //表单数据重置
      this.dataForm = {
        description: "",
      }
      this.isEditForm = false;
      // this.getOtherFormData();
      this.dialogVisible = true;
    },
    // 弹出层控制改变
    editFlagChange(flag) {
      if (!flag) {
        // this.editProject = {}

        this.$refs["dataForm"].resetFields();
      }
    },
    submitEditForm() {
      if (this.isEditForm) {
        this.$refs["dataForm"].validate((valid) => {
          if (valid) {
            this.$Modal.confirm({
              title: "提示",
              content: "确认提交吗？",
              onOk: async () => {
                this.editLoading = true;
                let res = await this.$app.post(
                  "/command-type/saveOrUpdateAction",
                  this.dataForm
                );
                if (res.data.code === 200) {
                  this.$Message.success("操作成功");
                } else {
                  this.$Message.error(res.data.msg);
                }
                this.editLoading = false;
                this.$refs["dataForm"].resetFields();
                this.dialogVisible = false;
                this.getCommandConfig();
              },
            });
          }
        });
      } else {
        this.$refs["dataForm"].validate((valid) => {
          if (valid) {
            this.$Modal.confirm({
              title: "提示",
              content: "确认提交吗？",
              onOk: async () => {
                this.editLoading = true;
                let res = await this.$app.post(
                  "/command-type/saveOrUpdateAction",
                  this.dataForm
                );
                if (res.data.code === 200) {
                  this.$Message.success("操作成功");
                } else {
                  this.$Message.error(res.data.msg);
                }
                this.editLoading = false;
                this.$refs["dataForm"].resetFields();
                this.dialogVisible = false;
                this.getCommandConfig();
              },
            });
          }
        });
      }
    },
    // 换页
    handleCurrentChange(val) {
      this.currentPage = val;
      this.getCommandConfig();
    },
    // 获取列表数据
    getCommandConfig() {
      const params = new URLSearchParams();
      params.append("current", this.currentPage);
      params.append("size", this.pageSize);
      // commandId 动作为1，设备为2
      params.append("commandId", 1);
      this.$app.get("/command-type/page", params).then(response => {
        this.tableData = response.data.data.records;
        this.total = response.data.data.total;
      });
    },
  },
  // 初始化数据请求表格数据
  created() {
    this.getCommandConfig();
    //this.getTenantList()
  }
};
</script>

<style lang="less" scoped>
.equipment {
  width: 100%;
  height: 100%;
}
</style>
