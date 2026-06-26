<template>
  <div>
    <meet-select></meet-select>
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="24">
          <Row type="flex" justify="end" class="mainHeaderR">
            <DatePicker
              type="daterange"
              placeholder="请选择起止日期"
              format="yyyy-MM-dd"
              @on-change="setOpenTime"
              style="width: 200px"
            ></DatePicker>
            <!--搜索-->
            <Input
              v-model.trim="meetingSearch"
              placeholder="请选择会议名称查询"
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
                title="是否删除所选会议？"
                @on-ok="ok"
                @on-cancel="cancel"
              >
                <Button type="error" :disabled="delMeetingIds.length==0" icon="trash-a">删除</Button>
              </Poptip>
            </Row>
          </Col>
          <Col span="7">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              可完善历史会议创建过程中未完成的会议编辑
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
            <p>删除后会议将无法恢复</p>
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
      modal_loading: false,
      modal2: false,
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      meetingSearch: "",
      openTime: "",
      closeTime: "",
      tableData1: [],
      delMeetingIds: [],
      SelectedDatas: null,
      endSelectData: null,
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },

        {
          title: "会议名称",
          key: "meetingName",
          minWidth: 300,
          sortable: false,
          render:(h,params) => {
            return h("span",{
              attrs: {title: params.row.meetingName},
              style:{
                cursor:"pointer"
              }
            },params.row.meetingName)
          }
        },
        {
          title: "会议状态",
          key: "mStatus",
          width: 140,
          sortable: false,
          render: (h, params) => {
            const row = params.row;
            let color = "#ff7b00";
            let text = "未完成";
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
          title: "创建者",
          key: "user",
          width: 120,
          sortable: false,
          render: (h, params) => {
            return h("div", params.row.creatorName);
          },
        },
        {
          title: "开会时间",
          key: "openTime",
          width: 140,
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
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "完善会议",
              //       placement: "top",
              //     },
              //   },
                // [
                  h("Button", {
                    props: {
                      type: "primary",
                      icon: "shuffle",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      // display: this.$_has('M_MeetingCompelete_finish') ? 'inline-block' : 'none'
                    },
                    on: {
                      click: () => {
                        //跳转到上一次记录的向导选项
                        let navigationItemId = 1;
                        this.$store.commit("setNavigationMeetingId", null);
                        this.$store.commit("setMeetingTemplateId", null);
                        this.$app
                          .post("/meeting-appoint/find-navigation-item", {
                            meetingId: params.row.pkid,
                          })
                          .then((res) => {
                            if (res.data.code == 0) {
                              //重新加载列表
                              let navigationItemId = res.data.data;
                              let goBackUrl = this.$route.name;
                              //判断会议下是否有与会人员
                              let query = {
                                meetingId: params.row.pkid,
                                navigationId: params.row.navigationId,
                                navigationItemId: navigationItemId,
                                goBackUrl,
                              };
                              // 存储会议密级,在添加参会人员页面中使用
                              localStorage.setItem("encryptLevel", params.row.encryptLevel);
                              this.$router.push({
                                name: "wizard-template",
                                query: query,
                              });
                            }else{
                              this.$Message.error(res.data.msg);
                            }
                          });
                      },
                    },
                  },'完善'),
              //   ]
              // ),
            ]);
          },
        },
      ],
    };
  },
  mounted() {
    this.dataList();
  },
  methods: {
    dataList() {
      this.$app
        .post("/perfect/meeting/list", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          meetingSearch: this.meetingSearch,
          openTime: this.openTime == "" ? "" : this.openTime+" 00:00:00" ,
          endTime: this.closeTime == "" ? "" : this.closeTime+" 23:59:59" ,
          roomNo: this.getMeetingRoomNo,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.endSelectData = null;
            this.SelectedDatas = null;
            this.dataTotal = res.data.data.total;
            this.tableData1 = res.data.data.records;
          }
        });
    },
    //删除提示
    del() {
      this.modal_loading = true;
      this.$app
        .post("/meeting/delete", {
          deleteId: this.deleteId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            setTimeout(() => {
              this.modal_loading = false;
              this.modal2 = false;
              this.$Message.success("删除成功");
              this.changePage(1);
            }, 1000);
          } else {
            setTimeout(() => {
              this.modal_loading = false;
              this.modal2 = false;
              this.$Message.error("删除失败");
            }, 1000);
          }
        });
    },
    //选择删除
    ok() {
      if (this.delMeetingIds == null) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
      this.$app
        .post("/meeting/delete", { deleteId: this.delMeetingIds.join(",") })
        .then((res) => {
          if (res.data.code == 0) {
            //重新加载列表
            this.currentPage = 1;
            this.dataList();

            this.$Message.success("删除成功");
            this.delMeetingIds = new Array();
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    //删除取消
    cancel() {
      this.endSelectData = null;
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
    setOpenTime: function (openTime) {
      if (openTime.length == 2) {
        this.openTime = openTime[0];
        if (typeof openTime[1] == "undefined") {
          this.closeTime = "";
        } else {
          this.closeTime = openTime[1];
        }
      }
      this.searchList();
    },
    changeChose(data) {
      this.delMeetingIds = [];

      for (let i of data) {
        this.delMeetingIds.push(i.pkid);
      }
    },
  },
};
</script>
