<template>
  <div>
    <Card :bordered="false" :dis-hover="true">
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addData">添加</Button>
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">
            <Input
              v-model.trim="search"
              placeholder="请输入名称查询"
              style="width: 200px"
              @on-change="searchList"
              clearable
            />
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
        <Modal :mask-closable="false" v-model.trim="modal2" width="360">
          <p slot="header" style="color: #f60; text-align: center">
            <Icon type="information-circled"></Icon>
            <span>确认删除</span>
          </p>
          <div style="text-align: center">
            <p>删除后图标将无法恢复</p>
          </div>
          <div slot="footer">
            <Button type="error" size="large" long @click="delClick"
            >删除
            </Button
            >
          </div>
        </Modal>
      </Row>
    </Card>
  </div>
</template>

<script>
export default {
  data() {
    return {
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
          title: "配置名称",
          key: "tName",
          width: 200,
        },
        /*{
          title: "编号",
          minWidth:100,
          key: "tNo"
        },*/
        {
          title: "用途",
          minWidth: 100,
          key: "tUse",
        },
        {
          title: "对象",
          minWidth: 100,
          key: "TType",
          render: (h, params) => {
            return h(
              "span",
              params.row.TType == -1
                ? "无"
                : params.row.TType == 1
                  ? "网转串"
                  : params.row.TType == 2
                    ? "服务"
                    : params.row.TType == 3
                      ? "其他"
                      : ""
            );
          },
        },
        {
          title: "编码格式",
          minWidth: 100,
          key: "wEncoding",
        },
        {
          title: "IP地址",
          key: "tip",
          width: 120,
        },
        {
          title: "端口号",
          minWidth: 100,
          key: "tPort",
        },
        {
          title: "是否默认",
          key: "isDefault",
          width: 110,
          render: (h, params) => {
            const row = params.row;
            const color = row.isDefault === 1 ? "#2db7f5" : "#d15b47";
            const text = row.isDefault === 1 ? "是" : "否";
            return h(
              "Tag",
              {
                props: {
                  type: "dot",
                  color: color,
                },
                style: {
                  cursor: "default",
                },
              },
              text
            );
          },
        },
        {
          title: "是否启用",
          key: "isEnable",
          width: 110,
          render: (h, params) => {
            const row = params.row;
            const color = row.isEnable === 1 ? "#2db7f5" : "#d15b47";
            const text = row.isEnable === 1 ? "是" : "否";
            return h(
              "Tag",
              {
                props: {
                  type: "dot",
                  color: color,
                },
                style: {
                  cursor: "default",
                },
              },
              text
            );
          },
        },
        {
          title: "操作",
          width: 100,
          key: "action",
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改",
              //       placement: "top",
              //     },
              //   },
              //   [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "edit",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      // display:this.$_has("M_TCP_Update")?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        this.$emit("changedtcp", false);
                        this.$store.state.tcpid = params.row.pkid;
                      },
                    },
                  },'修改'),
              //   ]
              // ),
            ]);
          },
        },
      ],
      tableData: [],
      search: "",
    };
  },
  methods: {
    //获取数据
    dataList() {
      this.$app
        .post("/tcpConfig/pageList", {
          tName: this.search,
          pageNo: this.currentPage,
          pageSize: this.pageSize,
        })
        .then((res) => {
          this.$emit("prohibit", 'TCP');
          if (res.data.code == 0) {
            this.dataTotal = res.data.data.tcpConfigIPage.total;
            this.tableData = res.data.data.tcpConfigIPage.records;
            this.configEncodingList = res.data.data.configEncoding;
            this.configUseList = res.data.data.configUse;
            for (let i = 0; i < this.configEncodingList.length; i++) {
              for (let j = 0; j < this.tableData.length; j++) {
                if (
                  this.tableData[j].wEncoding ==
                  this.configEncodingList[i].value
                ) {
                  this.tableData[j].wEncoding = this.configEncodingList[i].name;
                }
              }
            }
            for (let i = 0; i < this.configUseList.length; i++) {
              for (let j = 0; j < this.tableData.length; j++) {
                if (this.tableData[j].tUse == this.configUseList[i].value) {
                  this.tableData[j].tUse = this.configUseList[i].name;
                  // 判断是否是iot按键板配置
                  if (this.configUseList[i].value === 10) {
                    // 是则把不用的值设置为空
                    this.tableData[j].TType = -1;
                    this.tableData[j].wEncoding = "无";
                  }
                }
              }
            }
          }

          this.tableData.forEach((item) => {
            //进行中的会议不能勾选s
            if (item.isDefault == 1) {
              this.$set(item, "_disabled", true);
            }
          });
        }).catch((err) =>{this.$emit("prohibit", 'TCP');});;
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
    addData() {
      this.$emit("changedtcp", false);
      this.$store.state.tcpid = undefined;
    },
    delClick() {
      let idArr = [];
      idArr.push({pkid: this.delId});
      this.$app.post("/tcpConfig/del", idArr).then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("删除成功");
          this.modal2 = false;
          this.dataList();
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    //确认删除模板
    ok() {
      let idArr = [];
      for (let item of this.ids) {
        idArr.push({pkid: item.pkid});
      }
      if (idArr.length != 0) {
        this.$app.post("/tcpConfig/del", idArr).then((res) => {
          idArr = [];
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
      this.ids = []
      this.dataList()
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
