<template>
  <div>
    <meet-select></meet-select>
    <Card shadow>
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addNotice" v-if="meetingID">添加</Button>
            &nbsp;
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">
            <label>所属会议：</label>
            <Select
              v-model.trim="meetingID"
              @on-change="switchMeeting"
              filterable
              placeholder="请选择查看的会议"
              style="width: 200px"
            >
              <Option
                v-for="item in meetingList"
                :value="item.pkid"
                :key="item.pkid"
                >{{ item.meetingName }}</Option
              >
            </Select>
            <!--搜索-->
            <Input
              v-model.trim="noticeSearch"
              placeholder="请输入通知标题查询"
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
                title="是否删除所选通知？"
                @on-ok="ok"
                @on-cancel="cancel"
              >
                <Button type="error" :disabled="endSelectData.length==0" icon="trash-a">删除</Button>
              </Poptip>
            </Row>
          </Col>
          <Col span="7">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              向单位或多位领导发送消息，避免会中不必要的干扰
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
            <p>删除后通知将无法恢复</p>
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
        <Modal
          :mask-closable="false"
          :width="900"
          v-model.trim="showCurrentTableData"
          title="查看接收人员"
        >
          <Table :data="tableData2" :columns="tableColumns2" stripe></Table>
          <div style="overflow: hidden; margin-top: 10px">
            <div style="float: right">
              <Page
                :total="receiverTotal"
                :page-size="receiverPageSize"
                :current="receiverPageNum"
                @on-change="changeReceiverPage"
              ></Page>
            </div>
          </div>
        </Modal>
      </Row>
    </Card>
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
  data() {
    return {
      meetingList: [],
      showID: "",
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      meetingID: "",
      showCurrentTableData: false, //隐藏接收人员弹框
      meetingSearch: "",
      noticeSearch: "",
      deleteId: null,
      SelectedDatas: null,
      endSelectData: [],
      modal2: false,
      modal_loading: false,
      receiverPageSize: 12,
      receiverPageNum: 1,
      receiverSize: 0,
      receiverTotal: 0,
      tableData1: [],
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "通知标题",
          minWidth: 300,
          key: "nTitle",
          render:(h,params) => {
            return h("span",{
              attrs: {title: params.row.nTitle},
              style:{
                cursor:"pointer"
              }
            },params.row.nTitle)
          }
        },
        {
          title: "内容",
          minWidth: 200,
          key: "nContent",
          render:(h,params) => {
            return h("span",{
              attrs: {title: params.row.nContent},
              style:{
                cursor:"pointer"
              }
            },params.row.nContent)
          }
        },
        {
          title: "接收者",
          key: "user",
          width: 150,
          render: (h, params) => {
            const row = params.row;
            let text = "";
            switch (row.receiverType) {
              case 1:
                text = "全体会议人员";
                break;
              case 2:
                text = "自选参会人员";
                break;
              case 3:
                text = "候会室";
                break;
              case 5:
                text = "门牌";
                break;
              default:
                text = "全体会议人员";
                break;
            }
            return h("div", text);
          },
        },
        {
          title: "操作时间",
          key: "fillTime",
          width: 150,
          sortable: false,
        },
        {
          title: "操作",
          key: "action",
          width: 120,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content:
                      params.row.receiverType == 3
                        ? "侯会室无接收人员"
                        : "查看接收人员",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "person",
                      size: "small",
                      // shape: "circle",
                      disabled: params.row.receiverType == 3,
                    },
                    style: {
                      margin: "0 2px",
                      //  display:this.$_has("M_Notic_Reciver")?"inline-block":'none'
                    },
                    on: {
                      click: () => {
                        //this.show(params.index)
                        this.showID = params.row.pkid;
                        this.dataList2();
                      },
                    },
                  },'接收人员'),
                ]
              ),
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
                      display:this.$_has("M_Notic_Delete")?"inline-block":'none'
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
      tableData2: [],
      //投票结果格式
      tableColumns2: [
        {
          title: "人员",
          key: "username",
        },
        {
          title: "是否已读",
          key: "isRead",
          width: 120,
          sortable: false,
          render: (h, params) => {
            const row = params.row;
            const color = row.isRead == 1 ? "#82af6f" : "#abbac3";
            const text = row.isRead == 1 ? "已读" : "未读";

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
          title: "操作时间",
          width: 160,
          key: "fillTime",
          sortable: false,
        },
      ],
    };
  },
  methods: {
    dataList() {
      if (this.meetingID) {
        this.$app
          .post("/notice/page", {
            pageNo: this.currentPage,
            pageSize: this.pageSize,
            noticeSearch: this.noticeSearch,
            meetingId: this.meetingID,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.endSelectData = [];
              this.SelectedDatas = null;
              this.dataTotal = res.data.data.total;
              this.tableData1 = res.data.data.records;
            }
          });
      }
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
    mockTableData2() {
      return this.dataList2();
    },
    //投票结果数据
    dataList2() {
      this.modal_loading = true;
      this.$app
        .post("/notice/sendee/page", {
          noticeID: this.showID,
          pageSize: this.receiverPageSize,
          pageNum: this.receiverPageNum,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.tableData2 = res.data.data.array;
            this.receiverSize = res.data.data.size;
            this.receiverTotal = res.data.data.total;
          }
        });
      this.showCurrentTableData = true;
      this.modal_loading = false;
    },
    //删除提示
    del() {
      this.modal_loading = true;
      this.$app
        .post("/notice/delete", {
          deleteId: this.deleteId,
        })
        .then((res) => {
          this.modal_loading = false;
          this.modal2 = false;
          if (res.data.code == 0) {
            const clientType = this.$store.state.app.enums.clientType;
            // 通知客户端、PAD、候会室
            this.$_commSocket.sendTo_Rooms_Meeting_Nodes_Users_Client_Type(
              "noticeDel",
              { meetingId: this.meetingID },
              null,
              this.meetingID,
              null,
              null,
              [clientType.ELEVATOR, clientType.WAIT_ROOM, clientType.PAD],
              "Allow"
            );
            this.$Message.success("删除成功");
            this.changePage(1);
          } else {
            this.$Message.error("删除失败");
          }
        });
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
        this.$app
          .post("/notice/delete", {
            deleteId: delIds,
          })
          .then((res) => {
            if (res.data.code == 0) {
              const clientType = this.$store.state.app.enums.clientType;
              // 通知客户端、PAD、候会室
              this.$_commSocket.sendTo_Rooms_Meeting_Nodes_Users_Client_Type(
                "noticeDel",
                { meetingId: this.meetingID },
                null,
                this.meetingID,
                null,
                null,
                [clientType.ELEVATOR, clientType.WAIT_ROOM, clientType.PAD],
                "Allow"
              );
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
    //接收人员翻页
    changeReceiverPage(page) {
      this.receiverPageNum = page;
      this.dataList2();
    },
    //添加
    addNotice() {
      this.$router.push({
        name: "notice_edit",
        query: { meetingId: this.meetingID },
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
    switchMeeting(meetingID) {
      this.meetingID = meetingID;
      this.dataList();
    },
  },
  created() {
    
  },
  mounted() {
    this.$misc.manipulateMeetingId(
      this,
      this.$route.query.meetingId,
      (meetingId) => {
        this.meetingID = meetingId;
        this.$app.post("/meeting/meetingList", { roomNo: this.getMeetingRoomNo }).then((res) => {
          if (res.data.code == 0) {
            this.meetingList = res.data.data;
            if (!this.meetingID && res.data.data.length > 0) {
              this.meetingID = res.data.data[0].pkid;
            }
            this.switchMeeting(this.meetingID);
          }
        });
        //TODO 防止option重复加载 this.dataList();
      }
    );
  },
};
</script>
