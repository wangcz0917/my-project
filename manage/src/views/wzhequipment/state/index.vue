<!-- 设备协议页面 -->
<template>
  <div class="equipment">
    <Card shadow>
      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <!--<DragableTable v-model.trim="tableData1" :columns-list="tableColumns1"></DragableTable>-->
        <!-- @on-selection-change="changeChose" -->
        <Table :data="tableData" :columns="tableColumns1" stripe></Table>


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
      },
      // 表单校验
      dataRule: {
        ip: [{required: true, message: "ip地址不能为空", trigger: "blur"}],
        port: [
          {required: true, message: "请求端口不能为空",}
        ],
        description: [
          {required: true, message: "是否启用不能为空", trigger: "blur"}
        ],
        tenantId: [
          {required: true, message: "商户号不能为空", trigger: "blur"}
        ],
        type: [
          {required: true, message: "控制端类型不能为空"}
        ],
        baudRate: [
          {required: true, message: "波特率不能为空", trigger: "blur"}
        ],
        serialPort: [
          {required: true, message: "串口号不能为空", trigger: "blur"}
        ],
        code: [
          {required: true, message: "命令编码格式不能为空"}
        ]
      },
      // 表格数据
      tableData: [], //表格表头设置
      tableColumns1: [
        {
          title: "Mac地址",
          width: 200,
          key: "macId"
        },
        {
          title: "心跳状态",
          minWidth: 200,
          render: (h, params) => {
            return h('div', [
              h('p', {
                style: {
                  color: params.row.state == 1 ? 'green' : 'red'
                }
              }, params.row.state == 1 ? "正常" : "停止")
            ]);
          }
        },
        {
          title: "最后一次心跳时间",
          width: 200,
          key: "fillTime"
        },
      ],

    };
  },
  methods: {
    // 换页
    handleCurrentChange(val) {
      this.currentPage = val;
      this.getCommandConfig();
    },
    // 获取列表数据
    getCommandConfig() {
      this.$app.get("/system/list").then(response => {
        this.tableData = response.data.data;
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
