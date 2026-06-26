<template>
  <div>
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="12">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addFormat">添加</Button>
          </Row>
        </Col>
        <Col span="12">
          <Row type="flex" justify="end" class="mainHeaderR">
            <Input
              v-model.trim="fileFormatSearch"
              placeholder="请输入格式名称查询"
              style="width: 200px"
              @on-change="searchList"
              clearable
            />
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <!-- <DragableTable v-model.trim="tableData1" :columns-list="tableColumns1"></DragableTable> -->
        <Table
          ref="T1"
          :data="tableData1"
          :columns="tableColumns1"
          @on-selection-change="changeChose"
          @on-select-all="selectAll"
          @on-select="getTableChosedValue"
          stripe
        ></Table>

        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                placement="top-start"
                title="是否删除所选文件格式？"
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
              可支持常规office、图片、视频等格式
            </Row>
          </Col>
          <Col span="7">
            <Row type="flex" justify="end" class="mainFooterR">
              <Page
                :total="dataTotal"
                :page-size="pageSize"
                :current="currentPage"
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
            <p>删除后文件格式将无法恢复</p>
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
export default {
  data() {
    return {
      iconSearch: "", //搜索图标
      modal2: false, //隐藏，显示删除提示框
      delLoading: false, //是否开启删除按钮的加载中状态
      dataTotal: 0,
      currentPage: 1,
      fileFormatSearch: "",
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      deleteId: null,
      SelectedDatas: null,
      endSelectData: [],
      tableData1: [],
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "图标",
          width: 100,
          key: "bigIcon",
          render: (h, params) => {
            const row = params.row;
            let bigIcon = row.bigIcon;
            let src = "src/images/tempdefault.png";
            if (bigIcon != "") {
              src = row.uploadUrl + bigIcon;
            }
            return h("img", {
              attrs: {
                src: src,
              },
              style: {
                width: "50%",
                marginTop: "6px",
              },
              on: {
                error: (e) => {
                  e.target.src = require("../../../images/errorImg1.png");
                },
              },
            });
          },
        },
        {
          title: "格式名称",
          minWidth: 200,
          key: "name",
        },
        {
          title: "扩展名",
          width: 120,
          key: "extension",
        },
        {
          title: "格式类型",
          width: 120,
          key: "model",
          align: "center",
          render: (h, params) => {
            const row = params.row;
            let text = "";
            switch (row.model) {
              case 1:
                text = "办公";
                break;
              case 2:
                text = "视频";
                break;
              case 3:
                text = "音频";
                break;
              case 4:
                text = "图片";
                break;
              case 5:
                text = "其他";
                break;
              default:
                text = "其他";
                break;
            }
            return h("div", text);
          },
        },
        {
          title: "限制大小",
          width: 120,
          key: "maxSizeStr",
        },
        {
          title: "状态",
          width: 110,
          key: "status",
          render: (h, params) => {
            const row = params.row;
            let color = "";
            let text = "";
            switch (row.status) {
              case 1:
                color = "#82af6f";
                text = "启用";
                break;
              case 2:
                color = "#d15b47";
                text = "禁用";
                break;
              case 0:
                color = "#abbac3";
                text = "未使用";
                break;
              default:
                color = "#82af6f";
                text = "启用";
                break;
            }
            return h(
              "Tag",
              {
                props: {
                  type: "border",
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
          width: 120,
          key: "action",
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改图标",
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
                      //  display:this.$_has("M_FileFormat_Update")?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        let query = { id: params.row.pkid };
                        this.$router.push({
                          name: "edit_format",
                          query: query,
                        });
                      },
                    },
                  },'修改'),
              //   ]
              // ),
              /*h('Tooltip', {
                                    props: {
                                        content: "删除图标",
                                        placement: 'top'
                                    }
                                }, [
                                    h('Button', {
                                        props: {
                                            type: 'error',
                                            icon:'trash-a',
                                            size: 'small',
                                            shape:'circle'
                                        },
                                        style: {
                                            margin: '0 2px',
                                             display:this.$_has("M_FileFormat_Delete")?'inline-block':'none'
                                        },
                                        on: {
                                            click: () =>{
                                                this.deleteId = params.row.pkid;
                                                this.modal2 = true;
                                            }
                                        }
                                    }),
                                ])*/
            ]);
          },
        },
      ],
    };
  },
  methods: {
    dataList() {
      this.$app
        .post("/format/list", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          fileFormatSearch: this.fileFormatSearch,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.endSelectData = [];
            this.SelectedDatas = null;
            this.dataTotal = res.data.data.total;
            this.tableData1 = res.data.data.records;
          }
        });
    },
    //删除提示
    del() {
      this.$app
        .post("/format/delete", {
          deleteId: this.deleteId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.modal2 = false;
            this.$Message.success("删除成功");
            this.changePage(1);
          } else {
            this.modal2 = false;
            this.$Message.error("删除失败");
          }
        });
    },
    //选择删除
    ok() {
      if (this.endSelectData == null || this.endSelectData.length == 0) {
        this.$Message.warning("请选择需要删除项！");
        return;
      }

      let delIds = "";
      for (let i = 0; i < this.endSelectData.length; i++) {
        delIds += this.endSelectData[i].pkid + ",";
      }
      if (delIds.length > 0) {
        delIds = delIds.substring(0, delIds.length - 1);
        this.$app
          .post("/format/delete", {
            deleteId: delIds,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.$Message.success("删除成功");
              this.changePage(1);
            } else {
              this.$Message.error("删除失败");
            }
          });
      }
    },
    //删除取消
    cancel() {
      this.endSelectData = [];
      this.SelectedDatas = null;
      this.$refs.T1.selectAll(false);
    },
    //搜索
    searchList() {
      this.currentPage = 1;
      this.$misc.debounce(this.dataList);
    },
    //翻页
    changePage(page) {
      this.currentPage = page;
      this.dataList();
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.dataList();
      }
    },
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
    getTableChosedValue(selection, row) {
      //当多选的时候有变化的时候调用该方法
      this.selectall = false;
      this.SelectedDatas = selection;
    },
    selectAll(selection) {
      //全选
      this.selectall = true;
      this.SelectedDatas = selection;
    },
    //添加
    addFormat() {
      this.$router.push({
        name: "edit_format",
      });
    },
  },
  mounted() {
    this.dataList();
  },
};
</script>
