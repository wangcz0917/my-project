<style lang="less">
#tableFooter {
  text-align: center;
  cursor: pointer;

  i {
    vertical-align: middle;
  }

  span {
    vertical-align: middle;
    color: #2292fc;
  }
}

.table-tr-hide {
  display: none;
}

.vote-list {
  .ivu-table-body {
    td {
      cursor: move !important;
    }
  }
}
.ivu-tabs-bar {
  margin-bottom: 10px;
  background: #fff;
}
</style>

<template>
  <div class="material-list">
    <Tabs :value="tabName">
      <Tab-pane label="节目模板" name="model"></Tab-pane>
      <Tab-pane label="素材文件" name="file"></Tab-pane>
    </Tabs>
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="4">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addItem">添加</Button>
          </Row>
        </Col>
        <Col span="20">
          <Row type="flex" justify="end" class="mainHeaderR">
            <label>素材名称：</label>
            <Input
              v-model.trim="title"
              placeholder="请输入素材名称查询"
              style="width: 200px"
              @on-change="searchList"
              clearable
            />
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <DragableTable
          ref="T1"
          v-model="tableData"
          :columns-list="tableColumns"
          @on-selection-change="changeChose"
          @on-select-all="selectAll"
          @on-end="handleSort"
          @on-select="getTableChosedValue"
        >
        </DragableTable>

        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                placement="top-start"
                title="是否删除所选投票？"
                @on-ok="ok"
                @on-cancel="cancel"
              >
                <Button
                  type="error"
                  :disabled="endSelectData.length == 0"
                  icon="trash-a"
                  >删除</Button
                >
              </Poptip>
            </Row>
          </Col>
          <Col span="7">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              可通过拖动列表行进行上下排序，也可以在此控制投票的开始、结束
            </Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="end" class="mainFooterR">
              <Page
                :total="dataTotal"
                :page-size="pageSize"
                :current="currentPage"
                @on-change="changePage"
                show-sizer
                @on-page-size-change="changePageSize"
                :page-size-opts="pageSizeOpts"
              >
              </Page>
            </Row>
          </Col>
        </Row>
      </Row>
    </Card>
  </div>
</template>
<script>
import DragableTable from "@/components/dragable-table/dragable-table";
import MeetSelect from "@/components/meet-modelsel/meetModeSel";

export default {
  votelist: this,
  components: {
    DragableTable,
    MeetSelect,
  },
  computed: {
    userImgUrl() {
      return this.$store.state.app.userImgUrl;
    },
  },
  data() {
    return {
      currentPage: 1,
      pageSize: 12,
      dataTotal: 0,
      pageSizeOpts: [12, 24, 36, 48],
      tableData: [],
      endSelectData: [],
      voteSearch: "",
      meetingID: "",
      meetingList: [],
      dataTotal: 0,
      tabName: "",
      title: '',
      tableColumns: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: " ",
          key: "fileIcon",
          width: 50,
          sortable: false,
          render: (h, params) => {
            return h("div", [
              h("img", {
                attrs: {
                  //   src: this.userImgUrl + params.row.datum.fileFormatThumb,
                },
                style: {
                  width: "auto",
                  height: "30px",
                  marginTop: "6px",
                },
                on: {
                  error: (e) => {
                    e.target.src = require("../../images/errorImg1.png");
                  },
                },
              }),
            ]);
          },
        },
        {
          title: "素材名称",
          key: "title",
          minWidth: 300,
          render: (h, params) => {
            return h(
              "span",
              {
                attrs: { title: params.row.title },
                style: {
                  cursor: "pointer",
                },
              },
              params.row.title
            );
          },
        },
        {
          title: "大小",
          key: "fileSize",
          sortable: false,
        },
        {
          title: "类型",
          width: 90,
          key: "fileExt",
          render: (h, params) => {
            const row = params.row;
            return h("div", "." + row.fileExt);
          },
        },
        {
          title: "创建者",
          key: "creator",
          sortable: false,
        },
        {
          title: "上传时间",
          key: "updateTime",
          sortable: false,
        },
        {
          title: "操作",
          key: "action",
          width: 430,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            let emums = JSON.parse(sessionStorage.getItem("emums"));
            //访问限制
            // let limitOpt = parseInt(params.row.datum.limitOpt);
            let limitOpt = 1;
            //判断是否不能下载
            let isDownload = !(
              (emums.fileFormatLimitOpt.DOWNLOAD & limitOpt) ==
              emums.fileFormatLimitOpt.DOWNLOAD
            );
            //切图状态
            let processStatus = params.row.processStatus;
            //是否切图失败
            let cropStatusSuccess = [2, 3, 9].indexOf(processStatus) === -1;
            return h("div", [
              h(
                "Button",
                {
                  class: {
                    addressBox: true,
                  },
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
                      let query = {
                        materialData: params.row
                      };
                      this.$router.push({
                        name: "material_edit",
                        query: query,
                      });
                    },
                  },
                },
                "修改"
              ),

              h(
                "Button",
                {
                  class: {
                    addressBox: true,
                  },
                  props: {
                    type: "info",
                    icon: "android-download",
                    size: "small",
                    // disabled: isDownload,
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {
                      this.downloadReport(params.index);
                    },
                  },
                },
                "下载"
              ),

              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    // 判断是否不能预览  processStatus切图状态   limitOpt文件格式操作限制，在文件格式管理中修改操作
                    content: !(
                      ((emums.fileFormatLimitOpt.PREVIEW & limitOpt) ==
                        emums.fileFormatLimitOpt.PREVIEW &&
                        params.row.processStatus == emums.cropStatus.decline) ||
                      params.row.processStatus == emums.cropStatus.already
                    )
                      ? "不支持预览"
                      : "预览文件",
                    placement: "top",
                  },
                },
                [
                  h(
                    "Button",
                    {
                      props: {
                        type: "primary",
                        icon: "eye",
                        size: "small",
                        // 判断是否不能预览  processStatus切图状态   limitOpt文件格式操作限制，在文件格式管理中修改操作
                        disabled: !(
                          ((emums.fileFormatLimitOpt.PREVIEW & limitOpt) ==
                            emums.fileFormatLimitOpt.PREVIEW &&
                            params.row.processStatus ==
                              emums.cropStatus.decline) ||
                          params.row.processStatus == emums.cropStatus.already
                        ),
                      },
                      style: {
                        margin: "0 2px",
                      },
                      on: {
                        click: () => {
                          this.imgsList = [];
                          let rowData = params.row.datum;
                          let type = rowData.fileExt.toLowerCase();
                          this.modalHeight = window.innerHeight - 100;
                          this.viewModal = true;
                          if (
                            type == "jpg" ||
                            type == "png" ||
                            type == "gif" ||
                            type == "bmp" ||
                            type == "dwg"
                          ) {
                            var dwgUrl = "";
                            if (type == "dwg") {
                              dwgUrl = rowData.realPath.split(".")[0] + ".jpg";
                            }
                            this.imgsList.push({
                              imgPath:
                                rowData.uploadUrl +
                                (dwgUrl ? dwgUrl : rowData.realPath),
                            });
                          } else {
                            this.previewFile(params.row.pkid);
                          }
                        },
                      },
                    },
                    "预览"
                  ),
                ]
              ),
            ]);
          },
        },
      ],
    };
  },
  methods: {
    handleSort(e) {},
    switchMeeting(meetingID) {},
    ok() {},
    //删除取消
    cancel() {
      this.endSelectData = [];
      this.SelectedDatas = null;
      this.dataList();
    },
    //搜索
    searchList() {
      this.currentPage = 1;
      this.dataList();
    },
    //翻页
    changePage(page) {
      this.currentPage = page;
      this.dataList();
    },
    // 切换分页数量
    changePageSize(size) {
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.dataList();
      }
    },
    dataList() {
      const params = {
        title: this.title,
        pageNo: this.currentPage,
        pageSize: this.pageSize
      }
      this.$app.post("/programLayoutDatum/page?a=" + Math.random(), params).then((res) => {
        if (res.data.code == 0) {
          this.tableData = res.data.data.records
        } else {
          this.$Message.warning(res.data.msg);
        }
      });
    },
    //添加
    addItem() {
      this.tabName
      let query = { id: this.meetingID };
      this.$router.push({
        name: "layout_edit",
        query: query,
      });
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
    handleSubmit() {
      if (this.type == 2) {
        this.startVote(2);
      } else {
        this.startVote(3);
      }
    },
  },
  mounted() {
    this.dataList();
  },
};
</script>
