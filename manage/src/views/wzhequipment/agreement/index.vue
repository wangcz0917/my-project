<!-- 设备协议页面 -->
<template>
  <div class="equipment">
    <Card shadow>
      <Row slot="title" class="mainHeader">
        <Col span="24">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="handleAdd"
            >添加协议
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
              协议的管理，如设备开关等自定义协议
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
          :title="!dataForm.id ? '添加协议' : '修改协议'"
        >
          <Form
            :label-width="120"
            ref="dataForm"
            :model="dataForm"
            :rules="dataRule"
          >
            <FormItem label="设备协议类型" prop="type">
              <Select
                v-model="dataForm.type"
                placeholder="请选择控制端类型：如串口，zigbee网关"
                style="width: 100%"
              >
                <Option
                  v-for="(item, index) in deviceControlTypes"
                  :key="index"
                  :value="item.value"
                  :label="item.name"
                ></Option>
              </Select>
            </FormItem>
            <FormItem label="描述用途" prop="description">
              <Input
                type="text"
                v-model="dataForm.description"
                placeholder="请输入ip属于哪台设备,中文描述,简短有效"
              />
            </FormItem>
            <FormItem label="IP" prop="ip">
              <Input
                type="text"
                v-model="dataForm.ip"
                placeholder="请输入ip地址 例如192.168.0.1的格式"
              />
            </FormItem>
            <FormItem label="端口号" prop="port">
              <Input
                type="text"
                v-model="dataForm.port"
                placeholder="请输入端口号 0~65535"
              />
            </FormItem>
            <FormItem label="Mac地址" prop="macAddress">
              <Input
                type="text"
                v-model="dataForm.macAddress"
                placeholder="请输入设备Mac地址"
              />
            </FormItem>
            <FormItem label="命令发送次数" prop="commandCount">
              <Input
                type="text"
                v-model="dataForm.commandCount"
                placeholder="请输入命令发送次数"
              />
            </FormItem>
            <FormItem label="延时(毫秒)" prop="millisecond">
              <Input
                type="text"
                v-model="dataForm.millisecond"
                placeholder="请输入延时(毫秒)时间"
              />
            </FormItem>

            <FormItem label="编码格式" prop="code">
              <Select
                v-model="dataForm.code"
                placeholder="请选择编码格式"
                style="width: 100%"
              >
                <Option
                  v-for="(item, index) in deviceProtocolCodes"
                  :key="index"
                  :value="item.value"
                  :label="item.name"
                ></Option>
              </Select>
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
          <p>此操作将删除设备协议, 是否继续?</p>
        </Modal>
      </Row>
    </Card>
  </div>
</template>

<script>
export default {
  data() {
    let validateIp = function (rule, value, callback) {
      let reg =
        /^((25[0-5]|2[0-4]\d|((1\d{2})|([1-9]?\d)))\.){3}(25[0-5]|2[0-4]\d|((1\d{2})|([1-9]?\d)))$/g;
      if (!reg.test(value)) {
        return callback(new Error("请输入正确ip地址"));
      } else {
        return callback();
      }
    };
    let validatePort = function (rule, value, callback) {
      if (
        !(
          /^([0]|([1-9]\d*))$/.test(value) &&
          0 <= 1 * value &&
          1 * value <= 65535
        )
      ) {
        return callback(new Error("请输入正确范围端口"));
      } else {
        return callback();
      }
    };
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
      isEditForm: false, //是否为编辑
      //编辑新建表单数据
      dataForm: {
        ip: "",
        type: "",
        description: "",
        createTime: "",
        tenantId: "",
        port: "",
        baudRate: "",
        serialPort: "",
        code: "",
        macAddress: "",
        commandCount: "",
        millisecond: "",
      },
      // 表单校验
      dataRule: {
        ip: [
          {required: true, message: "ip地址不能为空", trigger: "blur"},
          {validator: validateIp, trigger: "blur"},
        ],
        port: [
          {required: true, message: "请求端口不能为空"},
          {validator: validatePort, trigger: "blur"},
        ],
        description: [
          {required: true, message: "描述用途不能为空", trigger: "blur"},
        ],
        tenantId: [
          {required: true, message: "商户号不能为空", trigger: "blur"},
        ],
        type: [{required: true, message: "控制端类型不能为空"}],
        baudRate: [
          {required: true, message: "波特率不能为空", trigger: "blur"},
        ],
        serialPort: [
          {required: true, message: "串口号不能为空", trigger: "blur"},
        ],
        code: [{required: true, message: "命令编码格式不能为空"}],
      },
      // 表格数据
      tableData: [
        {
          ip: "192.168.21.1",
          port: "8080",
          description: "只是一条数据",
        },
      ], //表格表头设置
      tableColumns1: [
        // {
        //   type: "selection",
        //   width: 60,
        //   align: "center"
        // },
        {
          title: "协议",
          width: 200,
          key: "ip",
        },
        {
          title: "端口号",
          minWidth: 100,
          key: "port",
        },
        {
          title: "描述",
          minWidth: 200,
          key: "description",
        },
        {
          title: "操作",
          key: "action",
          width: 260,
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
                        let row = JSON.parse(JSON.stringify(params.row));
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
              ),
            ]);
          },
        },
      ],
    };
  },
  methods: {
    // 删除确定
    ok() {
      let that = this;
      this.$app.post("/device-protocol/" + this.delId).then((response) => {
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
    // 添加协议点击时间
    handleAdd() {
      //表单数据重置
      this.dataForm = {
        ip: "",
        type: "",
        description: "",
        createTime: "",
        tenantId: "",
        port: "",
        baudRate: "",
        serialPort: "",
        code: "",
        macAddress: "",
        commandCount: "",
        millisecond: ""
      }
      this.isEditForm = false;
      this.getOtherFormData();
      this.dialogVisible = true;
    },
    // 换页
    handleCurrentChange(val) {
      this.currentPage = val;
      this.getCommandConfig();
    },
    // 得到表单其它数据
    getOtherFormData() {
      this.$app.get("/device-protocol/get-other").then((response) => {
        this.deviceControlTypes = response.data.data.deviceControlTypes;
        this.deviceProtocolCodes = response.data.data.deviceProtocolCodes;
      });
    },
    // 获取列表数据
    getCommandConfig() {
      const params = new URLSearchParams();
      params.append("current", this.currentPage);
      params.append("size", this.pageSize);
      this.$app.get("/device-protocol/page-list", params).then((response) => {
        this.tableData = response.data.data.records;
        this.total = response.data.data.total;
      });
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
                  "/device-protocol/update",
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
                  "/device-protocol/save",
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
  },
  // 初始化数据请求表格数据
  created() {
    this.getCommandConfig();
    this.getOtherFormData();
    //this.getTenantList()
  },
};
</script>

<style lang="less" scoped>
.equipment {
  width: 100%;
  height: 100%;
}
</style>

