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
              管理日常会中可能需要的会议服务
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
          title: "图片",
          key: "imgUrl",
          align: "center",
          width: 120,
          render: (h, params) => {
            return h("div", [
              h("Avatar", {
                props: {
                  src: params.row.uploadUrl + params.row.imgUrl,
                  shape: "square",
                  size: "large",
                },
                style: {
                  backgroundColor: "rgba(255, 0, 0, 0)",
                },
                on: {
                  click: () => {},
                },
              }),
            ]);
          },
        },
        {
          title: "服务名称",
          key: "dName",
          /*sortable: true*/
        },
        {
          title: "音频",
          key: "broadcastName",
          align: "center",
          width: 120,
          render: (h, params) => {
            var img = "android-volume-off";
            if (
              params.row.broadcastName != "" &&
              params.row.broadcastName != null
            ) {
              img = "android-volume-up";
            }
            return h("div", [
              h("Icon", {
                props: {
                  type: img,
                },
              }),
            ]);
          },
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          width: 120,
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
                      // display:this.$_has('M_ShoutServTypeM_Update')?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        let query = { id: params.row.pkid };
                        this.$router.push({
                          name: "service_type_edit",
                          query: query,
                        });
                      },
                    },
                  },'修改'),
              //   ]
              // ),
              /*h(
                "Tooltip",
                {
                  props: {
                    content: "删除",
                    placement: "top"
                  }
                },
                [
                  h("Button", {
                    props: {
                      type: "error",
                      icon: "trash-a",
                      size: "small",
                      shape: "circle"
                    },
                    style: {
                      margin: "0 2px",
                      display:this.$_has('M_ShoutServTypeM_Delete')?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        this.deleteId = params.row.pkid;
                        this.modal2 = true;
                      }
                    }
                  })
                ]
              )*/
            ]);
          },
        },
      ],
    };
  },
  methods: {
    dataList() {
      let scTTxt = "";
      if (this.typeSearch) scTTxt = this.typeSearch;
      let data = [];

      var that = this;
      this.$app
        .post("/shoutype/getShoutTypeList", {
          dName: that.typeSearch,
          pageSize: that.pageSize,
          pageNo: parseInt(that.currentPage),
        })
        .then((response) => {
          if (response.data.code == 0) {
            this.endSelectData = []
            //console.log(response.data.data.result);
            this.tableData1 = response.data.data.records;
            this.dataTotal = response.data.data.total;
          }
        })
        .catch((response) => {
          //console.log(response);
        });
    },
    //时间格式化
    formatDate(date) {
      const y = date.getFullYear();
      let m = date.getMonth() + 1;
      m = m < 10 ? "0" + m : m;
      let d = date.getDate();
      d = d < 10 ? "0" + d : d;
      let h = date.getHours();
      h = h < 10 ? "0" + h : h;
      let mi = date.getMinutes();
      mi = mi < 10 ? "0" + mi : mi;

      return y + "-" + m + "-" + d + " " + h + ":" + m;
    },
    //删除提示
    del(index) {
      this.modal_loading = true;
      this.$app
        .post("/shoutype/delShoutType", {
          IDs: this.deleteId,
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
    ok() {
      let delIds = "";
      if (this.endSelectData == null) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
      for (let i = 0; i < this.endSelectData.length; i++) {
        delIds += this.endSelectData[i].pkid + ",";
      }
      if (delIds.length > 0) {
        delIds = delIds.substring(0, delIds.length - 1);
        this.modal_loading = true;
        this.$app
          .post("/shoutype/delShoutType", { IDs: delIds })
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
        name: "service_type_edit",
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
