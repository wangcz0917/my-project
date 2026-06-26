<template>
  <div>
    <meet-select></meet-select>
    <Card shadow>
      <Row slot="title" class="mainHeader">
        <Col span="24">
          <Row type="flex" justify="end" class="mainHeaderR">
            <label>所属会议：</label>
            <Select
              v-model.trim="meetingID"
              filterable
              placeholder="请选择查看的会议"
              @on-change="dataList"
              style="width: 200px;"
            >
              <Option
                v-for="item in meetingList"
                :value="item.pkid"
                :key="item.pkid"
                >{{ item.meetingName }}</Option
              >
            </Select>
            <Input
              v-model.trim="shoutSearch"
              placeholder="请输入人员名称查询"
              style="width: 200px;"
              @on-change="searchList"
              clearable
            />
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <Table
          :data="shoutListData"
          :columns="tableColumns"
          @on-selection-change="selectedChange"
          @on-select-all="selectedChange"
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
              @on-ok="confirmDel"
              @on-cancel="cancel()"
            >
              <Button type="error" :disabled="selectedDatas.length==0" icon="trash-a">删除</Button>
            </Poptip>
            </Row>
          </Col>
          <Col span="7">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              可根据所属会议，查看会议中领导的需求内容，进行服务管理
            </Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="end" class="mainFooterR">
            <Page
              :total="dataTotal"
              :pageSize="pageSize"
              :current="currentPage"
              @on-change="changePage"
              show-sizer
              @on-page-size-change="changePageSize"
              :page-size-opts="pageSizeOpts"
            ></Page>
            </Row>
          </Col>
        </Row>
        <!--修改提示框-->
        <Modal :mask-closable="false" v-model.trim="editModal" width="360">
          <p slot="header" style="color: #57c5f7; text-align: center">
            <Icon type="information-circled"></Icon>
            <span>修改状态</span>
          </p>
          <div style="text-align: center">
            <RadioGroup v-model.trim="shoutStatus">
              <Radio :label="0">未处理</Radio>
              <Radio :label="1">已处理</Radio>
            </RadioGroup>
          </div>
          <div slot="footer">
            <Button
              type="info"
              size="large"
              long
              :loading="modal_loading"
              @click="updateStatus"
              >确认</Button
            >
          </div>
        </Modal>
        <!--删除提示框-->
        <Modal :mask-closable="false" v-model.trim="delModal" width="360">
          <p slot="header" style="color: #f60; text-align: center">
            <Icon type="information-circled"></Icon>
            <span>确认删除</span>
          </p>
          <div style="text-align: center">
            <p>删除后记录将无法恢复</p>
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

    <Modal :mask-closable="false" title="查看呼叫" v-model="showImg">
      <img :src="showImgPath" v-if="showImg" style="width: 100%" />
    </Modal>
  </div>
</template>
<script>
import MeetSelect from "@/components/meet-modelsel/meetModeSel";

export default {
  components: {
    MeetSelect,
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data: function () {
    return {
      meetingList: [],
      meetingID: "",
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      shoutSearch: "",
      editModal: false,
      delModal: false,
      showImg: false,
      showImgPath: "",
      selectedDatas: [],
      modal_loading: false,
      shoutStatus: "0",
      currShout: {}, // 当前正在操作的呼叫
      shoutListData: [],
      tableColumns: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "人员名称",
          minWidth: 180,
          key: "userName",
        },
        {
          title: "呼叫内容",
          minWidth: 300,
          key: "memo",
          render: (h, params) => {
            let type = params.row.type;

            //手写呼叫显示图片
            if (type == 3) {
              return h("div", [
                h("img", {
                  attrs: {
                    src: params.row.uploadUrl + params.row.memo,
                    width: 120,
                  },
                  on: {
                    click: () => {
                      this.showImg = true;
                      this.showImgPath = params.row.uploadUrl + params.row.memo;
                    },
                  },
                }),
              ]);
            } else {
              return h("div", params.row.memo);
            }
          },
        },
        {
          title: "操作时间",
          key: "cellTime",
          width: 160,
        },
        {
          title: "状态",
          key: "status",
          align: "center",
          width: 120,
          render: (h, params) => {
            const row = params.row;
            const color =
              row.status == 0
                ? "#82af6f"
                : row.status == 1
                ? "#abbac3"
                : "#d15b47";
            const text =
              row.status == 0
                ? "未处理"
                : row.status == 1
                ? "已处理"
                : "处理中";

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
          key: "action",
          width: 120,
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
                    },
                    on: {
                      click: () => {
                        this.shoutStatus = params.row.status;
                        this.currShout = params.row;
                        this.editModal = true;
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
                      margin: "0 2px"
                    },
                    on: {
                      click: () => {
                        this.currShout = params.row;
                        this.delModal = true;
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
  mounted() {
    this.$store.commit("setNowVue", this);
    // 获取当前会议室所有会议
    this.$app.post("/meeting/meetingList", { roomNo: this.getMeetingRoomNo }).then((response) => {
      if (response.data.code == 0) {
        this.meetingList = response.data.data;
        if (this.meetingList.length > 0) {
          this.meetingID = this.meetingList[0].pkid;
        }
        this.dataList();
      } else {
        this.$Message.warning(response.data.msg);
      }
    });
  },
  methods: {
    dataList() {
      if (this.meetingID) {
        this.$app
          .post("/shoutServer/getShoutList", {
            pageNo: this.currentPage,
            pageSize: this.pageSize,
            shoutSearch: this.shoutSearch,
            meetingId: this.meetingID,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.selectedDatas = [];
              this.dataTotal = res.data.data.total;
              this.shoutListData = res.data.data.records;
            }
          });
      } else {
        //this.$Message.warning("请确认会议数据有效性！");
      }
    },
    // 修改状态
    updateStatus() {
      this.modal_loading = true;

      this.$app
        .post("/shoutServer/updateShoutStatus?a=" + Math.random(), {
          shoutID: this.currShout.PKID,
          optStatus: this.shoutStatus,
        })
        .then((response) => {
          if (response.data.code == 0) {
            this.$Message.success("修改成功！");
            this.modal_loading = false;
            this.editModal = false;

            this.ShoutSeverResult([this.currShout.topicUserId]);

            this.currShout.status = this.shoutStatus;
          } else {
            this.$Message.warning("操作异常！");
            //console.log(response.data.msg);
          }
        });
    },
    //删除提示
    del() {
      this.modal_loading = true;
      this.$app
        .post("/shoutServer/delShouts?a" + Math.random(), {
          shoutIDs: this.currShout.PKID,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("删除成功");
            this.dataList();
            this.modal_loading = false;
            this.delModal = false;

            this.ShoutSeverResult(res.data.data);
          }
        });
    }, //删除取消
    cancel() {
      this.endSelectData = null;
      this.SelectedDatas = [];
      this.dataList();
    },
    //选择删除
    confirmDel() {
      if (this.selectedDatas.length > 0) {
        let delShoutIDs = [];
        $.each(this.selectedDatas, (index, item) => {
          delShoutIDs.push(item.PKID);
        });
        delShoutIDs = delShoutIDs.join(",");

        this.$app
          .post("/shoutServer/delShouts?a" + Math.random(), {
            shoutIDs: delShoutIDs,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.$Message.success("删除成功");
              this.dataList();

              this.ShoutSeverResult(res.data.data);
            } else{
              this.$Message.error(res.data.msg);
            }
          });
      } else {
        this.$Message.warning("请选择需要删除项！");
      }
    },
    // 全选或单选
    selectedChange(selection) {
      this.selectedDatas = selection;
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
    ShoutSeverResult(userIds) {
      this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
        "shoutDeal",
        "",
        null,
        [this.meetingID],
        null,
        userIds,
        null,
        "Allow"
      );
    },
  },
};
</script>
