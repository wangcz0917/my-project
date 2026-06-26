<template>
  <div>
    <Card shadow>
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addMeeting('add')"
              >添加</Button
            >
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">
            <Input
              v-model="searchRoom"
              placeholder="请输入设备名称"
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
          :data="tableData"
          :columns="tableColumns1"
          @on-selection-change="changeChose"
          stripe
          :disabled-hover="true"
        ></Table>

        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                placement="top-start"
                title="是否删除所选设备？"
                @on-ok="pubDelClick(true)"
                @on-cancel="cancel"
              >
                <Button type="error" icon="trash-a" :disabled="endSelectData.length==0"
                  >删除</Button
                >
              </Poptip>
            </Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              维护会议室中可能出现的设备内容
            </Row>
          </Col>
          <Col span="7">
            <Row type="flex" justify="end" class="mainFooterR">
              <Page
                :total="pubpage.dataTotal"
                :current="pubpage.currentPage"
                :pageSize="pubpage.pageSize"
                @on-change="changePage"
                show-sizer
                @on-page-size-change="changePageSize"
                :page-size-opts="pageSizeOpts"
              ></Page>
            </Row>
          </Col>
        </Row>
        <!--删除提示框-->
        <Modal :mask-closable="false" v-model="modal2" width="360">
          <p slot="header" style="color: #f60; text-align: center">
            <Icon type="information-circled"></Icon>
            <span>确认删除</span>
          </p>
          <div style="text-align: center">
            <p>删除后设备将无法恢复</p>
          </div>
          <div slot="footer">
            <Button
              type="error"
              size="large"
              long
              :loading="delLoading"
              @click="pubDelClick()"
              >删除</Button
            >
          </div>
        </Modal>
        <addEdit
          @onOk="onOk"
          :editObj="editObj"
          :titleText="titleText"
          v-model="addEditBol"
          v-if="addEditBol"
        />
      </Row>
    </Card>
  </div>
</template>
<script>
import addEdit from "./components/addEdit.vue";
export default {
  components: {
    addEdit,
  },
  data() {
    return {
      // yangbo
      pubpage: {
        //分页数局
        dataTotal: 0, // 总条数
        currentPage: 1, // 当前页
        pageSize: 50, // 页面显示条数
      },
      pageSizeOpts:[10,20,30,40,50,200],
      tableData: [], //表格数据
      searchRoom: "", //搜索会议室
      addEditBol: false, //添加修改弹窗是否显示
      editObj: {}, //列表编辑数据
      deleteId: null, //单个删除id
      titleText: "add", //区分添加修改
      disabledAll: true, //批量删除按钮是否使用
      allCellSec: false, //表格全选
      endSelectData: [], //选中数据
      modal2: false, //隐藏，显示删除提示框（单个）
      delLoading: false, //是否开启删除按钮的加载中状态
      //结束
      reservedCache: "true",
      //下拉选择会议
      test: "123",
      roomId: 0, // 当前选中会议室id
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "图标",
          width: 150,
          key: "img",
          align: "center",
          render: (h, params) => {
            let imgSrc = params.row.uploadUrl + params.row.img + "?" + (Math.random() * 10).toFixed(4);
            //console.log(imgSrc);
            return h("img", {
              attrs: {
                src: imgSrc,
                // alt:""
              },
              style: {
                width: "30px",
                height: "30px",
                cursor: "pointer",
                marginTop: "6px",
              },
            });
          },
        },
        {
          title: "设备名称",
          minWidth: 200,
          key: "nodeName",
        },
        {
          title: "操作",
          key: "pkid",
          align: "center",
          width: 140,
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改设备",
              //       placement: "top",
              //       disabled: this.delLoading,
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
                    },
                    on: {
                      click: () => {
                        this.addMeeting("edit", params.row);
                        this.addEditBol = true;
                      },
                    },
                  },'修改'),
              //   ]
              // )
            ]);
          },
        },
      ],
    };
  },
  watch: {
    endSelectData(newV, oldV) {
      this.disabledAll = newV.length > 0 ? false : true;
      if (newV.length != this.tableData.length || this.tableData.length == 0) {
        this.allCellSec = false;
      } else {
        this.allCellSec = true;
      }
    },
  },
  methods: {
    //yangbo
    tableDataList() {
      // 表格数据请求
      let self = this;
      this.endSelectData = [];
      //得到普通设备数据
      //   dataTotal: 0, // 总条数
      //   currentPage: 1, // 当前页
      //   pageSize: 20, // 页面显示条数
      this.$app
        .get("/admin/publicNode/page", {
          sysPage: self.pubpage.currentPage,
          sysRows: self.pubpage.pageSize,
          search: self.searchRoom,
        })
        .then((res) => {
          if (res.data.code == 0) {
            self.pubpage.dataTotal = res.data.data.total;
            self.tableData = res.data.data.records;
            self.loading = false;
          }
        });
    },
    //搜索
    searchList() {
      this.$misc.debounce(this.tableDataList);
    },
    //翻页
    changePage(page) {
      this.pubpage.currentPage = page;
      this.tableDataList();
    },
    // 切换分页数量
    changePageSize(size){
      this.pubpage.pageSize = size;
      if (this.pubpage.currentPage == 1) {
        this.tableDataList();
      }
    },
    //设备添加
    addMeeting(text, obj) {
      this.titleText = text;
      if (this.titleText === "edit") {
        this.editObj = obj;
      }
      this.addEditBol = true;
    },
    //添加修改
    onOk() {
      this.tableDataList();
      this.addEditBol = false;
    },
    //普通设备删除
    pubDelClick(type) {
      this.modal2 = false;
      let ids = [];
      let idsStr = "";
      if (type) {
        //批量
        this.endSelectData.forEach((el) => {
          ids.push(el.pkid);
        });
        idsStr = ids.join(",");
      } else {
        //单个
        idsStr = this.deleteId;
      }
      this.delLoading = true;
      this.$app
        .post("/admin/publicNode/dels", { ids: idsStr }, true)
        .then((res) => {
          this.delLoading = false;
          if (res.data.code === 0) {
            // this.loading = true;
            this.$Message.success("删除成功");
            this.tableDataList();
          }
        })
        .catch((ero) => {
          this.delLoading = false;
        });
    },
    //取消删除
    cancel() {
      this.endSelectData = [];
      this.SelectedDatas = null;
      this.$refs.T1.selectAll(false);
    },
    // 是否勾选（选中）事件
    addChose(data) {
      //选项发生变化的时候使用
      this.endSelectData.push(data);
    },
    // 是否勾选（取消）事件
    removeChose(data) {
      this.endSelectData.forEach((item, index) => {
        if (item.pkid == data.pkid) {
          this.endSelectData.splice(index, 1);
        }
      });
    },
    //选项发生变化的时候使用
    changeChose(data) {
      this.endSelectData = data;
    },
    //结束
  },
  created() {
    this.tableDataList();
  },
};
</script>
<style scoped lang="less">
.ivu-table-body {
  td {
    cursor: default !important;
  }
}
.ivu-table-tip {
  td {
    cursor: default !important;
  }
}
</style>
