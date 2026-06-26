<template>
  <div>
    <Card :bordered="false" :dis-hover="true">
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addConfig">添加</Button>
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
      <Row justify="center" align="middle">
        <Table
          stripe
          :columns="column"
          :data="data"
          @on-selection-change="changeChose"
          @on-select-all="selectAll"
        ></Table>
        <div style="margin: 10px 0; overflow: hidden">
          <div style="float: left">
            <Poptip
              confirm
              placement="top-start"
              title="是否删除所选配置？"
              @on-ok="confirmDel"
              @on-cancel="cancel"
            >
              <Button type="error" :disabled="ids.length==0" icon="trash-a">删除</Button>
            </Poptip>
          </div>
          <div style="float: right">
            <Page
              :total="dataTotal"
              :pageSize="pageSize"
              :current="currentPage"
              @on-change="changePage"
              show-sizer
              @on-page-size-change="handlePageSize"
              :page-size-opts="pageSizeOpts"
            ></Page>
          </div>
        </div>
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
      search: "", //模糊查询
      dataTotal: 0, //数据总数
      pageSize: 50, //一页多少数据
      currentPage: 1, //当前页码
      pageSizeOpts:[10,20,30,40,50,200],
      ids: [],
      configEncodingList: "",
      modal2: false, //隐藏，显示删除提示框
      delId: "",
      column: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "配置名称",
          minWidth: 200,
          key: "wName",
        },
        {
          title: "用途",
          key: "wUse",
          width: 100,
          render: (h, params) => {
            return h(
              "span",
              params.row.wUse == 0
                ? "业务通"
                : params.row.wUse == 1
                ? "其它"
                : ""
            );
          },
        },
        {
          title: "IP地址",
          minWidth: 200,
          key: "wAddress",
        },
        {
          title: "内部IP地址",
          minWidth: 200,
          key: "internalAddress",
          render: (h, params) => {
            return h("span", params.row.isOpenInternalAddress === 1 ? params.row.internalAddress : "");
          },
        },
        {
          title: "编码格式",
          key: "wEncoding",
          width: 100,
          /*render: (h, params) => {
                return h(
                    "span",
                    params.row.wEncoding == 0
                    ? "DEFAULT"
                    : params.row.wEncoding == 1
                    ? "HEX"
                    : params.row.wEncoding == 2
                    ? "UTF8"
                    : params.row.wEncoding == 3
                    ? "GB3212"
                    :params.row.wEncoding == 4
                    ? "GBK" :""
                );
            }*/
        },
        {
          title: "开启内部ip地址",
          key: "isOpenInternalAddress",
          width: 120,
          render: (h, params) => {
            const row = params.row;
            const color = row.isOpenInternalAddress === 1 ? "#2db7f5" : "#d15b47";
            const text = row.isOpenInternalAddress === 1 ? "是" : "否";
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
            return h("div", [
              h(
                "Tag",
                {
                  props: {
                    type: "dot",
                    color: params.row.isEnable === 1 ? "#2db7f5" : "#d15b47",
                  },
                  style: {
                    cursor: "default",
                    marginRight: "5px",
                  },
                  on: {
                    click: () => {},
                  },
                },
                params.row.isEnable == 0 ? "否" : "是"
              ),
            ]);
          },
        },
        {
          title: "操作",
          key: "action",
          width: 100,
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
                      // display:this.$_has("M_WebSocket_Update")?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        this.$emit("changed", false);
                        this.$store.state.webSocketid = params.row.pkid;
                      },
                    },
                  },'修改'),
              //   ]
              // ),
            ]);
          },
        },
      ],
      //后台返回数据后此数据可清空
      data: [],
    };
  },
  methods: {
    //渲染数据
    dataList() {
      this.$app
        .post("/webSocket/pageList", {
          wName: this.search,
          pageNo: this.currentPage,
          pageSize: this.pageSize,
        })
        .then((res) => {
          this.$emit("prohibit", 'webSocket');
          if (res.data.code == 0) {
            this.dataTotal = res.data.data.webSocketConfigIPage.total;
            this.data = res.data.data.webSocketConfigIPage.records;
            this.configEncodingList = res.data.data.configEncoding;
            for (let i = 0; i < this.configEncodingList.length; i++) {
              for (let j = 0; j < this.data.length; j++) {
                if (
                  this.data[j].wEncoding == this.configEncodingList[i].value
                ) {
                  this.data[j].wEncoding = this.configEncodingList[i].name;
                }
              }
            }
            this.data.forEach((item) => {
              //进行中的会议不能勾选
              if (item.isDefault == 1) {
                this.$set(item, "_disabled", true);
              }
            });
          }
        }).catch((err) =>{this.$emit("prohibit", 'webSocket');});
    },
    //添加
    addConfig() {
      this.$emit("changed", false);
      this.$store.state.webSocketid = undefined;
    },
    //搜索框点击回调
    searchList() {
      this.currentPage = 1;
      this.dataList();
    },
    //更改页码回调
    changePage(val) {
      //console.log(val);
      this.currentPage = val; //当前页数赋值
      this.dataList();
    },
    //切换分页数量
    handlePageSize(val) {
      this.pageSize = val;
      if (this.currentPage == 1) {
        this.dataList();
      }
    },
    //text 是按钮的数字，row是当前行的数据
    delClick() {
      let idArr = [];
      idArr.push({ pkid: this.delId });
      this.$app.post("/webSocket/del", idArr).then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("删除成功");
          this.modal2 = false;
          this.dataList();
        } else {
          this.$Message.error(res.data.msg);
          this.modal2 = false;
        }
      });
    },
    //点击表格下的删除
    confirmDel() {
      let idArr = [];
      for (let item of this.ids) {
        idArr.push({ pkid: item.pkid });
      }
      //console.log(idArr);
      if (idArr.length != 0) {
        this.$app.post("/webSocket/del", idArr).then((res) => {
          idArr = [];
          this.ids = []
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
    // 取消删除
    cancel(){
      this.ids = []
      this.dataList()
    },
    //选择表单删除事件
    changeChose(selection, row) {
      this.ids = selection;
      //console.log(this.ids);
    },
    selectAll(selection) {
      this.ids = selection;
      //console.log(this.ids);
    },
  },
  created() {
    this.dataList();
  },
};
</script>
