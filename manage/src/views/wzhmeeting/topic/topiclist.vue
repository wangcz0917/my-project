<style lang="less">
.topic-list {
  .ivu-table-body {
    td {
      cursor: move !important;
    }
  }
}
</style>

<template>
  <div class="topic-list">
    <meet-select></meet-select>
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addTopic" v-if="meetingID">添加</Button>
            &nbsp;
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">
            <label style="font-weight:500">所属会议：</label>
            <Select
              v-model.trim="meetingID"
              @on-change="switchMeeting"
              filterable
              placeholder="请选择查看的会议"
              style="width: 200px"
              clearable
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
              v-model.trim="topicSearch"
              placeholder="请输入议题名称查询"
              clearable
              style="width: 200px"
              @on-change="searchList"
            />
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <DragableTable
          ref="T1"
          v-model="tableData1"
          :columns-list="tableColumns1"
          @on-end="changeList"
        ></DragableTable>
        <!-- <Table :data="tableData1" :columns="tableColumns1" stripe></Table> -->
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                placement="top-start"
                title="是否删除所选议题？"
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
              可通过拖动列表行进行上下排序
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
      </Row>

      <!--删除提示框-->
      <Modal :mask-closable="false" v-model.trim="modal2" width="360">
        <p slot="header" style="color: #f60; text-align: center">
          <Icon type="information-circled"></Icon>
          <span>确认删除</span>
        </p>
        <div style="text-align: center">
          <p>删除后议题将无法恢复</p>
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

    </Card>

    <addTaskMode
      ref="addTaskMode"
      :taskMode="taskMode"
      :approveUserData="approveUser"
      :isApprovalUsers="isApprovalUsers"
      @closeTaskMode="taskMode = false"
      @taskModalConfirm="taskModalConfirm"
      :relationId="relationId"
      >
    </addTaskMode>
  </div>
</template>
<script>
import MeetSelect from "@/components/meet-modelsel/meetModeSel";
import DragableTable from "@/components/dragable-table/dragable-table";
import addTaskMode from "../../issue/component/addTaskMode.vue"
export default {
  components: {
    DragableTable,
    MeetSelect,
    addTaskMode
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data() {
    return {
      leastUnit: "meeting",    // 会议最小单位
      taskMode:false,
      meetingList: [],
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      meetingID: "",
      meetingSearch: "",
      topicSearch: "",
      modal2: false,
      modal_loading: false,
      deleteId: null,
      SelectedDatas: null,
      endSelectData: [],
      allCellSec: false, // 表格全选
      tableData1: [],
      tableColumns1: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec,
                disabled: !this.tableData1 || this.tableData1.filter(
                    (item) => item.status != 2 && this.tableData1.length !== 1
                  ).length == 0,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec = !this.allCellSec;
                  this.endSelectData = [];
                  // 判断数据值有效
                  if (this.tableData1) {
                    this.tableData1.forEach((item) => {
                      //如果是禁用无法选择
                      if (item.status != 2) {
                        // setTimeout(() => {
                        item._checked = value;
                        // }, 50);
                        if (value) {
                          this.endSelectData.push(item);
                        }
                      }
                    });
                  }
                  let filter = this.tableData1.filter(
                    (value1) => value1.status == 2
                  );
                  if (filter.length === 0) {
                    if (this.tableData1.length >= 2) {
                      this.tableData1[0]._checked = false;
                      this.endSelectData.shift();
                      this.tableData1[0]._disabled = false;
                    }
                  }
                },
              },
            });
          },
          width: 60,
          align: "center",
          render: (h, params) => {
            return h(
              "Tooltip",
              {
                props: {
                  transfer: true,
                  content: this.isPrompt(params.row),
                  placement: "right",
                  disabled: this.isHint(params.row),
                },
              },
              [
                h("Checkbox", {
                  props: {
                    value: params.row._checked,
                    disabled: this.isDisable(params.row),
                  },
                  on: {
                    "on-change": (value) => {
                      //与数据双向绑定
                      params.row._checked = value;
                      this.tableData1[params.index]._checked =
                        params.row._checked;
                      if (value) {
                        this.addChose(params.row);
                      } else {
                        this.removeChose(params.row);
                      }
                      let flag = true; //默认全部选中
                      // 判断数据值有效
                      if (this.tableData1) {
                        //判断全选
                        this.tableData1.forEach((item) => {
                          if (
                            !item._checked &&
                            item.status != 2 &&
                            this.tableData1.length !== 1
                          ) {
                            flag = false;
                          }
                        });
                      }
                      this.allCellSec = flag;
                    },
                  },
                }),
              ]
            );
          },
        },
        {
          title: "议题名称",
          key: "title",
          minWidth: 240,
          render:(h,params) => {
            return h("span",{
              attrs: {title: params.row.title},
              style:{
                cursor:"pointer"
              }
            },params.row.title)
          }
        },
        {
          title: "资料数量",
          sortable: false,
          width: 90,

          render: (h, params) => {
            return h(
              "div",
              {
                on: {
                  click: () => {
                    let query = {
                      meetingId: this.meetingID,
                      topicId: params.row.pkid,
                    };
                    this.$router.push({
                      name: "files-list",
                      query: query,
                    });
                  },
                },
              },
              params.row.datumNum + "个"
            );
          },
        },
        {
          title: "状态",
          key: "status",
          sortable: false,
          width: 100,
          render: (h, params) => {
            const row = params.row;
            let color = "";
            let text = "";
            switch (row.status) {
              case 1:
                color = "#82af6f";
                text = "未开始";
                break;
              case 2:
                color = "#2d8cf0";
                text = "进行中";
                break;
              case 0:
                color = "#abbac3";
                text = "已结束";
                break;
              case 3:
                color = "#82af6f";
                if (this.leastUnit == "topic") {
                  text = "未开始";
                } else{
                  text = "正常";
                }
                break;
              default:
                color = "#82af6f";
                if (this.leastUnit == "topic") {
                  text = "未开始";
                } else{
                  text = "正常";
                }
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
          title: "创建者",
          sortable: false,
          width: 120,
          render: (h, params) => {
            return h("div", params.row.createUser.nickname);
          },
        },
        {
          title: "操作",
          key: "action",
          width: 350,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            let viewDatumTitle;

            if (params.row.datumNum > 0) {
              viewDatumTitle = "资料数量：" + params.row.datumNum;
            } else {
              viewDatumTitle = "暂无资料";
            }

            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "议题详情",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "document-text",
                      size: "small",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.$router.push({
                          name: "issueDetails",
                          query: { 
                            meetingTopicId: params.row.pkid, 
                            isTopics:true, 
                            meetingId: this.meetingId
                          },
                        });
                      },
                    },
                  },'详情'),
                ]
              ),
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
                    let query = {
                      id: this.meetingID,
                      topicID: params.row.pkid,
                    };
                    this.$router.push({
                      name: "topic_edit",
                      query: query,
                    });
                  },
                },
              },'修改'),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: viewDatumTitle,
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "clipboard",
                      size: "small",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        let query = {
                          meetingId: this.meetingID,
                          topicId: params.row.pkid,
                        };
                        this.$router.push({
                          name: "files-list",
                          query: query,
                        });
                      },
                    },
                  },'资料'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "添加任务",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "plus-round",
                      size: "small",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        const row = params.row;

                        this.$app
                          .post("/meetingTopic/getTopicUserList", { topicId: row.pkid })
                          .then(res => {
                            if (res.data.code == 0) {
                              this.approveUser = [];
                              res.data.data.map((item)=>{
                                this.approveUser.push({
                                  userID:item.user.pkid,
                                  userName:item.user.nickname
                                })
                              })
                              this.$app
                                .post("/workflow/getIsApprovalUser", { topicId: row.pkid })
                                .then(res => {
                                  if (res.data.code == 0) {
                                    
                                    this.isApprovalUsers = res.data.data;
                                    this.relationId = params.row.pkid;
                                    this.taskMode = true;
                                  } else{
                                    this.$Message.warning(res.data.msg);
                                  }
                                });
                            }
                          })

                        
                        
                      },
                    },
                  },'任务'),
                ]
              ),
              
            ]);
          },
        },
      ],

      relationId:"",
      approveModal:false,
      approveUser:[],       // 要选择的审批人
      isApprovalUsers:false,
    };
  },
  methods: {
    // 保存议题任务
    taskModalConfirm(data,callBack){
      data.relationId = this.relationId;

      this.$app
        .post("/assignment/addAssignment", data)
        .then(res => {
          if (res.data.code == 0) {
            this.taskMode = false;
            this.$Message.success("新增成功");
            this.dataList();
            if (callBack) {
              callBack();
            }
          } else{
            this.$Message.warning(res.data.msg);
          }

          this.taskLoading = false;
        });
    },
    // 提示语
    isPrompt(data) {
      // 判断当前是否是全选的状态
      if (this.allCellSec) {
        // 筛选没有选中的数据值
        let filter = this.tableData1.filter((value) => {
          return !value._checked;
        });
        if (filter.length > 0) {
          // 是则当一列是则默认不选中
          if (data.status == 2) {
            return "该议题正在进行中";
          } else {
            if (filter[filter.length - 1].pkid === data.pkid) {
              this.tableData1[data._index]._checked = false;
              return "当前会议必须有一个议题";
            }
          }
        } else {
          if (data.status == 2) {
            return "该议题正在进行中";
          } else {
            if (data._index === 0) {
              this.tableData1[0]._checked = false;
              return "当前会议必须有一个议题";
            }
          }
        }
      } else {
        if (this.tableData1.length === 1) {
          if (data.status == 2) {
            return "该议题正在进行中";
          }
          return "当前会议必须有一个议题";
        } else {
          // 筛选没有选中的数据值
          let filter = this.tableData1.filter((value) => {
            return !value._checked;
          });
          if (filter.length === 1 && filter[0].pkid === data.pkid) {
            return "当前会议必须有一个议题";
          } else {
            return "该议题正在进行中";
          }
        }
      }
    },

    // 是否显示提示
    isHint(data) {
      // 判断当前是否是全选的状态
      if (this.allCellSec) {
        // 筛选没有选中的数据值
        let filter = this.tableData1.filter((value) => {
          return !value._checked;
        });
        if (filter.length > 0) {
          // 是则当一列是则默认不选中
          if (filter[filter.length - 1].pkid === data.pkid) {
            this.tableData1[data._index]._checked = false;
            return !this.allCellSec;
          } else {
            // 否则其他的则判断是否选中
            return !(data.status === 2 || this.tableData1.length === 1);
          }
        } else {
          if (data._index === 0) {
            this.tableData1[0]._checked = false;
            return !this.allCellSec;
          } else {
            // 否则其他的则判断是否选中
            return !(data.status === 2 || this.tableData1.length === 1);
          }
        }
      } else {
        // 筛选没有选中的数据值
        let filter = this.tableData1.filter((value) => {
          return !value._checked;
        });
        if (filter.length === 1 && filter[0].pkid === data.pkid) {
          if (this.tableData1.length !== 1) {
            this.allCellSec = true;
          }
          return false;
        } else {
          return data.status !== 2 && this.tableData1.length !== 1;
        }
      }
    },
    // 是否禁用
    isDisable(data) {
      // 判断当前是否是全选的状态
      if (this.allCellSec) {
        // 筛选没有选中的数据值
        let filter = this.tableData1.filter((value) => {
          return !value._checked;
        });
        if (filter.length > 0) {
          // 是则当一列是则默认不选中
          if (filter[filter.length - 1].pkid === data.pkid) {
            this.tableData1[data._index]._checked = false;
            return this.allCellSec;
          } else {
            // 否则其他的则判断是否选中
            return data.status === 2 || this.tableData1.length === 1;
          }
        } else {
          if (data._index === 0) {
            this.tableData1[0]._checked = false;
            return this.allCellSec;
          } else {
            // 否则其他的则判断是否选中
            return data.status === 2 || this.tableData1.length === 1;
          }
        }
      } else {
        // 筛选没有选中的数据值
        let filter = this.tableData1.filter((value) => {
          return !value._checked;
        });
        if (filter.length === 1 && filter[0].pkid === data.pkid) {
          return true;
        } else {
          return data.status === 2 || this.tableData1.length === 1;
        }
      }
    },

    addChose(data) {
      //选项发生变化的时候使用
      this.endSelectData.push(data);
    },
    removeChose(data) {
      // if(data.pkid == this.endSelectDatad)
      this.endSelectData.forEach((item, index) => {
        if (item.pkid == data.pkid) {
          this.endSelectData.splice(index, 1);
        }
      });
    },

    dataList() {
      this.$app
        .post("/meetingTopic/topicPage", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          meetingTopicSearch: this.topicSearch,
          meetingID: this.meetingID,
          // roomNo: this.getMeetingRoomNo,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.endSelectData = [];
            this.SelectedDatas = null;
            this.dataTotal = res.data.data.total;
            this.tableData1 = res.data.data.records;

            // 判断数据值有效
            if (this.tableData1) {
              this.tableData1.forEach((item) => {
                //if(item.status==2){
                this.$set(item, "_checked", false);
                //  }
              });
            }

            this.allCellSec = false;
          }
        });
    },

    //删除提示
    del() {
      this.modal_loading = true;
      this.$app
        .post("/meetingTopic/deleteTopic", {
          deleteId: this.deleteId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            setTimeout(() => {
              this.modal_loading = false;
              this.modal2 = false;
              this.$Message.success("删除成功");
              this.clientReloadFile(res.data.data);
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
          .post("/meetingTopic/deleteTopic", {
            deleteId: delIds,
          })
          .then((res) => {
            if (res.data.code == 0) {
              setTimeout(() => {
                this.$Message.success(res.data.msg);
                this.clientReloadFile(delIds.split(","));
                this.changePage(1);
              }, 1000);
            } else {
              setTimeout(() => {
                this.$Message.error(res.data.msg);
              }, 1000);
            }
          });
      } else {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
    },
    //删除取消
    cancel() {
      this.endSelectData = [];
      this.SelectedDatas = null;
      this.dataList();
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
    // 切换页数
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.dataList();
      }
    },
    //添加
    addTopic() {
      let query = { id: this.meetingID };
      this.$router.push({
        name: "topic_edit",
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

    clientReloadFile(delTopicDatumIds) {
      const clientType = this.$store.state.app.enums.clientType;
      // 通知客户端、PAD、PAD大屏、候会室
      this.$_commSocket.sendTo_Meeting_Client(
        "topicReload",
        {delTopicDatumIds: delTopicDatumIds,meetingId:this.meetingID},
        this.meetingID,
        [
          clientType.ELEVATOR,
          clientType.ELEVATOR_BIG_SCREEN,
          clientType.PAD,
          clientType.PAD_BIG_SCREEN,
          clientType.WAIT_ROOM,
          clientType.DOORPLATE,
          clientType.WAIT_SCREEN
        ]
      );
    },
    switchMeeting(meetingID) {
      this.meetingID = meetingID;
      this.getLeastUnit((()=>{
        this.dataList();
      }))
    },
    // 获取系统最小单位
    getLeastUnit(callback) {
      var param={}
      param.businessConfigList=[{ 
        businessId:this.meetingID, 
        configNos: [
          this.$store.state.configNos.meetingConfigNos.meeting_unit,
        ] 
      }]
      this.$app.post("/config",param ).then(res => {
        var businessConfigList=res.data.data.businessConfigList 
        if (res.data.code == 0 && businessConfigList.length>0) {
          businessConfigList.map((item)=>{
            switch (item.configNo) {
              // 会议最小单位
              case this.$store.state.configNos.meetingConfigNos.meeting_unit:
                  this.leastUnit = item.configValue;
                break;
            
              default:
                break;
            }
          })
        }

        if (callback) {
          callback();
        }
      })
    },
    changeList(e) {
      const clientType = this.$store.state.app.enums.clientType;
      var topicIds=[]
      e.value.map((item,index)=>{
        topicIds.push(item.pkid)
      })



      this.$app
        .post("/meetingTopic/updateSort", {
          // datumArr: e.value,
          topicIds:topicIds,
          pageNo: this.currentPage,
          pageSize:this.pageSize
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
            // 通知客户端、PAD、PAD大屏
            this.$_commSocket.sendTo_Meeting_Client(
              "topicReloadNotDownLoad",
              null,
              this.meetingID,
              [
                clientType.ELEVATOR,
                clientType.PAD,
                clientType.PAD_BIG_SCREEN,
                clientType.WAIT_ROOM,
                clientType.WAIT_SCREEN
              ]
            );
          }
        });
    },
  },
  created() {
    this.$app.post("/meeting/meetingList" , { roomNo: this.getMeetingRoomNo }).then((res) => {
      if (res.data.code == 0) {
        this.meetingList = res.data.data;

        this.$misc.manipulateMeetingId(
          this,
          this.$route.query.meetingId,
          (meetingId) => {
            if (!meetingId && this.meetingList.length > 0) {
              meetingId = this.meetingList[0].pkid;
            }
            
            this.meetingID = meetingId;
            this.switchMeeting(meetingId);
            //TODO 防止option重复加载 this.dataList();

            let isBol = true;
            this.meetingList.forEach(item => {
              if (this.meetingID && item.pkid == this.meetingID) {
                isBol = false;
              }
            })
            if (isBol) {
              this.meetingID = this.meetingList.length>0?this.meetingList[0].pkid:'';
            }
          }
        );
        
      }
    });
  },
  mounted() {
    
  },
};
</script>
