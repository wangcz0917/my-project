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
              会议可进行会前准备、会后导出等功能操作，如要进行人员排位请前往会议中控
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
              >删除</Button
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
      nodeTypeList: [],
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
        {
          title: "桌牌网段",
          key: "tip",
        },
        {
          title: "端口号",
          width: 120,
          key: "tPort",
        },
        {
          title: "刷图类型",
          width: 120,
          key: "tCustom",
          render: (h, params) => {
            const row = params.row;
            var number = parseInt(row.tCustom);
            var text = "";
            // 根据类型数据获取对应的名词
            switch (number) {
              // 图片刷图
              case 6:{
                text = "图片刷图";
                break;
              }
              // 数据刷图
              case 10:{
                text = "数据刷图";
                break;
              }
              default:
                break;
            }
            return h("div", text);
          },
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
                        this.$emit("changedTablePlate", false);
                        this.$store.state.tablePlateId = params.row.pkid;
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
        .post("/tcpConfig/tablePlateList", {
          tName: this.search,
          pageNo: this.currentPage,
          pageSize: this.pageSize,
        })
        .then((res) => {
          this.$emit("prohibit", 'tablePlate');
          if (res.data.code == 0) {
            this.dataTotal = res.data.data.total;
            this.tableData = res.data.data.records;
          }

          this.tableData.forEach((item) => {
            //进行中的会议不能勾选s
            if (item.isDefault == 1) {
              this.$set(item, "_disabled", true);
            }
          });
        }).catch((err) =>{this.$emit("prohibit", 'tablePlate');});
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
      this.$emit("changedTablePlate", false);
      this.$store.state.tablePlateId = undefined;
    },
    delClick() {
      let idArr = [];
      idArr.push({ pkid: this.delId });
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
        idArr.push({ pkid: item.pkid });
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
    showNodeType(type) {
      let text = "桌牌";
      for (let node of this.nodeTypeList) {
        if (node.id == type) {
          text = node.name;
          break;
        }
      }
      return text;
    },
    getNodeTypeList() {
      this.$app
        .post("/node/typeList?a=" + Math.random(), {})
        .then((response) => {
          if (response.data.code == 0) {
            this.nodeTypeList = response.data.data;
          }
        });
    },
  },
  created() {
    this.dataList();
    this.getNodeTypeList();
  },
};
</script>
