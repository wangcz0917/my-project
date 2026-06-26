<template>
  <div>
    <Card shadow>
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addTemplet">添加</Button>
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">
            <Input
              v-model.trim="templetSearch"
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
        <!--  <DragableTable v-model.trim="tableData1" :columns-list="tableColumns1"></DragableTable>-->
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
                title="是否删除所选模板？"
                @on-ok="ok"
                @on-cancel="cancel"
              >
                <Button type="error" :disabled="endSelectData.length==0" icon="trash-a">删除</Button>
              </Poptip>
            </Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              用于自定义终端屏显示的布局模板，铭牌及终端等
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
            <p>删除后模板将无法恢复</p>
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
        <Modal
          :mask-closable="false"
          title="查看大图"
          v-model="visible"
          width="600"
        >
          <img
            :src="this.previewImg"
            v-if="visible"
            :onerror="errorImg"
            style="width: 100%; height: 340px"
          />
        </Modal>
      </Row>
    </Card>
  </div>
</template>
<script>
import DragableTable from "../../main-components/dragableTable.vue";
export default {
  components: {
    DragableTable,
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data() {
    return {
      errorImg: 'this.src="' + require("../../../images/errorImg.png") + '"',
      previewImg: "", // 预览图地址
      visible: false, //预览图模态框
      templetSearch: "", //搜索
      modal2: false, //隐藏，显示删除提示框
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      deleteId: null,
      SelectedDatas: null,
      endSelectData: [],
      delLoading: false, //是否开启删除按钮的加载中状态
      tableData1: [],
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "模板名称",
          key: "tempName",
        },
        {
          title: "预览图",
          key: "previewImg",
          width: 80,
          render: (h, params) => {
            let imgSrc = params.row.uploadUrl + params.row.previewImg + "?" + (Math.random() * 10).toFixed(4);
            //console.log(imgSrc);
            return h("img", {
              attrs: {
                src: imgSrc,
                // alt:""
              },
              style: {
                "max-width": "100%",
                cursor: "pointer",
                marginTop: "6px",
              },
              on: {
                click: () => {
                  this.visible = true;
                  this.previewImg = imgSrc;
                },
                error: (e) => {
                  e.target.src = require("../../../images/errorImg1.png");
                },
              },
            });
          },
        },
        {
          title: "展现元素",
          key: "showElementColll",
          // width: 350,
          render: (h, params) => {
            const row = params.row;
            let text = this.showElementColll(row.showElementColll);
            return h("span", text);
          },
        },

        {
          title: "布局类型",
          key: "tempType",
          width: 120,
          render: (h, params) => {
            const row = params.row;
            let text = "";
            switch (row.tempType) {
              case 1:
                text = "前屏布局";
                break;
              case 2:
                text = "后屏布局";
                break;
              case 3:
                text = "大屏布局";
                break;
              case 4:
                text = "墨水屏布局";
                break;
              case 5:
                text = "桌牌布局";
                break;
              case 13:
                text = "老款墨水屏布局";
                break;
              case 14:
                text = "新款墨水屏布局";
                break;
              case 16:
                text = "新款前屏布局";
                break;
              default:
                text = "前屏布局";
                break;
            }
            return h("span", text);
          },
        },
        /*{
          title: "创建类型",
          width: 110,
          key: "createType",
          render: (h, params) => {
            const row = params.row;
            const text = row.createType === 1 ? "管理员创建" : "临时模板";
            return h("span", text);
          }
        },*/
        {
          title: "是否默认",
          key: "isDefault",
          width: 110,
          render: (h, params) => {
            const row = params.row;
            const color = row.isDefault == 1 ? "#2db7f5" : "#d15b47";
            const text = row.isDefault == 1 ? "是" : "否";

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
        // {
        //   title: "操作时间",
        //   width: 160,
        //   key: "fillTime"
        // },
        {
          title: "操作",
          width: 210,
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
                      // display: this.$_has("M_LayoutTemplate_Update")
                      //   ? "inline-block"
                      //   : "none"
                    },
                    on: {
                      click: () => {
                        let query = { id: params.row.pkid };
                        this.$router.push({
                          name: "addEdit_screen",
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
                      display: this.$_has("M_LayoutTemplate_Delete")
                        ? "inline-block"
                        : "none"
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
      this.$app
        .post("/sreen/list", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          search: this.templetSearch,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.endSelectData = [];
            this.SelectedDatas = null;
            this.dataTotal = res.data.data.total;
            this.tableData1 = res.data.data.records;

            this.tableData1.forEach((item) => {
              if (item.isDefault == 1) {
                this.$set(item, "_disabled", true);
              }
            });
          }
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
    del() {
      this.$app
        .post("/sreen/delete", {
          deleteId: this.deleteId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.modal2 = false;
            this.$Message.success("删除成功");
            this.changePage(1);
          } else {
            this.modal2 = false;
            this.$Message.error(res.data.msg);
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
          .post("/sreen/delete", {
            deleteId: delIds,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.$Message.success("删除成功");
              this.changePage(1);
            } else {
              this.$Message.error(res.data.msg);
            }
          });
      }
    },
    //取消删除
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
    addTemplet() {
      this.$router.push({
        name: "addEdit_screen",
      });
    },
    showElementColll(val) {
      var result = "";
      var listNum = new Array(1, 2, 4, 8, 16, 32);
      var listStr = new Array(
        "签到按钮",
        "会议名",
        "参会人名",
        "参会人职务",
        "参会人单位",
        "自定义"
      );
      for (var i = 0; i < listNum.length; i++) {
        if ((val & listNum[i]) == listNum[i]) {
          result += listStr[i] + ",";
        }
      }
      if (result.length > 0) {
        result = result.substr(0, result.length - 1);
      }
      return result;
    },
    sendBackground(pkid) {
      this.$app.post("/sreen/sendBackground", { pkid: pkid, roomNo: this.getMeetingRoomNo }).then((res) => {
        if (res.data.code == 0) {
          this.$Message.info("命令发送成功");
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
  },
  mounted() {
    this.dataList();
  },
};
</script>
