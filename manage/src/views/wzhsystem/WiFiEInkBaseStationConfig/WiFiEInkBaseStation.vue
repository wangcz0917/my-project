<template>
  <div>
    <Card :bordered="false" :dis-hover="true">
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" :loading="loading" @click="addData">搜索</Button>
          </Row>
        </Col>
      </Row>
      <!--表格-->
      <Row justify="center" align="middle">
        <Table
          :data="tableData"
          :columns="tableColumns"
          @on-selection-change="changeChose"
          @on-select-all="selectAll"
          stripe
        ></Table>
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                placement="top-start"
                title="是否删除所选配置？"
                @on-ok="ok"
                @on-cancel="cancel"
              >
                <Button type="error" :disabled="ids.length==0" icon="trash-a">删除</Button>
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
              <Page
                :total="dataTotal"
                :page-size="pageSize"
                :current="currentPage"
                @on-change="changePage"
                @on-page-size-change="handlePageSize"
                show-sizer
                :page-size-opts="pageSizeOpts"
              ></Page>
            </Row>
          </Col>
        </Row>
      </Row>
    </Card>
  </div>
</template>

<script>
export default {
  data() {
    return {
      loading: false,
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      ids: [],
      modal2: false, //隐藏，显示删除提示框
      delId: "", //当前删除id
      configEncodingList: "",
      configUseList: "",
      tableColumns: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },

        {
          title: "基站id",
          key: "routerId",
          width: 200,
        },
        {
          title: "基站ip",
          minWidth: 100,
          key: "routerIp",
        },
        {
          title: "基站状态",
          minWidth: 100,
          key: "state",
        },
        {
          title: "墨水屏数量",
          key: "tagQuanty",
          width: 120,
        },
        {
          title: "基站最后心跳时间",
          minWidth: 100,
          key: "lastHeartbeatTime",
        },
        {
          title: "基站频率",
          minWidth: 100,
          key: "freq",
        },
        {
          title: "软件版本号",
          minWidth: 100,
          key: "softwareVersion",
        },
        {
          title: "硬件版本号",
          minWidth: 100,
          key: "hardwareVersion",
        },
      ],
      tableData: [],
      search: "",
    };
  },
  methods: {
    //获取数据
    dataList() {
      this.$app.post("/apConfig/pageList", {
        pageNo: this.currentPage,
        pageSize: this.pageSize,
      }).then((res) => {
        this.$emit("prohibit", 'WiFiEInkBaseStation');
        if (res.data.code == 0) {
          this.dataTotal = res.data.data.total;
          this.tableData = res.data.data.records;
        }
      }).catch((err) =>{this.$emit("prohibit", 'WiFiEInkBaseStation');});
    },
    //更改页码回调
    changePage(val) {
      this.currentPage = val; //当前页数赋值
      this.dataList();
    },
    // 切换分页数量
    handlePageSize(val){
      this.pageSize = val;
      if (this.currentPage == 1) {
        this.dataList();
      }
    },
    searchList() {
      this.currentPage = 1;
      this.dataList();
    },
    // 搜索添加
    addData() {
      // 按钮加载
      this.loading = true;
      // 搜索添加
      this.$app.post("/apConfig/searchApConfigInfo").then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("搜索成功");
          this.dataList();
        } else {
          this.$Message.error("搜索失败，请检查配置");
        }
        // 按钮释放
        this.loading = false;
      });
    },
    //确认删除模板
    ok() {
      let idArr = [];
      for (let item of this.ids) {
        idArr.push({ pkid: item.pkid });
      }
      if (idArr.length != 0) {
        this.loadingD=true
        this.$app.post("/apConfig/delApConfigInfo", idArr).then((res) => {
          this.loadingD=false
          this.ids = [];
          if (res.data.code == 0) {
            this.$Message.success("删除成功");
            this.dataList();
          } else {
            this.$Message.error(res.data.msg);
          }
        });
      } else {
        this.$Message.warning("请选择需要删除项！");
      }
    },
    //取消删除
    cancel() {
      this.ids = [];
      this.dataList();
    },
    //选择表单删除事件
    changeChose(selection, row) {
      this.ids = selection;
    },
    selectAll(selection) {
      this.ids = selection;
    },
  },
  created() {
    this.dataList();
  },
};
</script>
