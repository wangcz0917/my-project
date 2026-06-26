<template>
  <div>
    <Card shadow>
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addType">添加</Button>
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">
            <Input
              v-model.trim="typeSearch"
              placeholder="请输入名称查询"
              style="width: 200px"
              @on-change="searchList"
              clearable
            />
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <Table
          ref="T1"
          :data="tableData1"
          :columns="tableColumns1"
          @on-selection-change="changeChose"
          stripe
        ></Table>

        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                placement="top-start"
                title="是否删除所选记录？"
                @on-ok="ok"
                @on-cancel="cancel"
              >
                <Button type="error"  :disabled="endSelectData.length==0" icon="trash-a">删除</Button>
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
                :current="currentPage"
                :pageSize="pageSize"
                @on-change="changePage"
                show-sizer
                @on-page-size-change="changePageSize"
                :page-size-opts="pageSizeOpts"
              ></Page>
            </Row>
          </Col>
        </Row>

        <!--删除提示框-->
        <Modal :mask-closable="false" v-model.trim="modal2" width="360">
          <p slot="header" style="color: #f60; text-align: center">
            <Icon type="information-circled"></Icon>
            <span>确认删除</span>
          </p>
          <div style="text-align: center">
            <p>删除后将无法恢复</p>
          </div>
          <div slot="footer">
            <Button
              type="error"
              size="large"
              long
              :loading="modal_loading"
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
export default {
  data() {
    return {
      dataTotal: 0, // 总条数
      currentPage: 1, // 当前页
      pageSize: 50, // 页面显示条数
      pageSizeOpts:[10,20,30,40,50,200],
      deleteId: null,
      typeSearch: "",
      endSelectData: [],
      modal2: false,
      modal_loading: false,
      tableLoading: true,
      tableData1: [],
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "字体标题",
          key: "fontName",
        },
        {
          title: "字体名称",
          key: "fontFamilyName",
        },
        {
          title: "创建人",
          key: "creatorName",
        },
        {
          title: "创建时间",
          key: "createTime",
          render: (h, params) => {
            return h('div', this.$misc.formatDate(new Date(params.row.createTime)))
          }
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          width: 240,
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h("Button", {
                props: {
                  type: "success",
                  icon: "edit",
                  size: "small",
                },
                style: {
                  margin: "0 2px",
                },
                on: {
                  click: () => {
                    let query = { fontName: params.row.fontName, fontFamilyName: params.row.fontFamilyName, id: params.row.id, fontPath: params.row.fontPath};
                    this.$router.push({
                      name: "editTypeface",
                      query: query,
                    });
                  },
                },
              },'修改'),

              h("Button", {
                props: {
                  type: "info",
                  icon: "ios-cloud-download-outline",
                  size: "small",
                },
                style: {
                  margin: "0 2px",
                },
                on: {
                  click: () => {
                    let fontPath = params.row.fontPath.split(".");
                    let a = document.createElement('a');  // 创建a标签下载
                    a.href = params.row.fontPath; // 赋值下载路径
                    a.download = params.row.fontFamilyName + "." + fontPath[fontPath.length-1];
                    document.body.appendChild(a);  // 插入dom树里
                    a.click();
                    document.body.removeChild(a); // 删除a标签
                  }
                }
              },"下载"),
              
              h("Button", {
                props: {
                  type: "error",
                  icon: "trash-a",
                  size: "small",
                },
                style: {
                  margin: "0 2px",
                },
                on: {
                  click: () => {
                    this.deleteId = params.row.id;
                    this.modal2 = true;
                  }
                }
              },"删除"),
                
            ]);
          },
        },
      ],
    };
  },
  methods: {
    dataList() {
      var that = this;
      this.$app
        .post("/systemFont/page", {
          search: that.typeSearch,
          pageSize: that.pageSize,
          pageNo: parseInt(that.currentPage),
        })
        .then((response) => {
          if (response.data.code == 0) {
            this.endSelectData = []
            this.tableData1 = response.data.data.records;
            this.dataTotal = response.data.data.total;
          }
        })
        .catch((response) => {
          //console.log(response);
        });
    },
    //删除提示
    del() {
      this.modal_loading = true;
      this.$app
        .post("/systemFont/delete", {
          ids: [this.deleteId],
        })
        .then((response) => {
          this.deleteId = null;
          this.modal_loading = false;
          this.modal2 = false;
          this.$Message.success("删除成功");
          this.dataList();
        })
        .catch((response) => {
          //console.log(response);
        });
    },
    //单个删除操作
    remove(index) {
      this.tableData1.splice(index, 1);
    }, //删除取消
    cancel() {
      this.endSelectData = [];
      this.SelectedDatas = null;
      this.dataList();
    },
    //选择删除
    ok(ids) {
      let delIds = [];
      if (this.endSelectData == null) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
      for (let i = 0; i < this.endSelectData.length; i++) {
        delIds.push(this.endSelectData[i].id);
      }
      if (delIds.length > 0) {
        this.$app
          .post("/systemFont/delete", { ids: delIds })
          .then((res) => {
            if (res.data.code == 0) {
              this.$Message.success("删除成功");
              this.dataList();
            } else {
              this.$Message.error(res.data.msg);
            }
          });
      }
    },
    //搜索
    searchList() {
      this.currentPage = 1;
      this.$misc.debounce((()=>{
        this.tableData1 = this.dataList();
      }));
    },
    //翻页
    changePage(pageNo) {
      this.currentPage = pageNo; // 更改当前页
      this.tableData1 = this.dataList();
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.tableData1 = this.dataList();
      }
    },
    //添加
    addType() {
      this.$router.push({
        name: "editTypeface",
      });
    },
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
  },
  created() {
    this.dataList();
  },
};
</script>
