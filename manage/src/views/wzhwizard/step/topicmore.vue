<template>
  <div class="step-div topic-more">
    <div class="step-header-con">
      <Button type="primary" icon="plus" @click="addTopic">普通议题</Button>
      <Button
        type="primary"
        icon="plus"
        @click="addUser"
        style="margin-left: 15px"
        v-if="identity && isTemplate"
        >任务议题</Button
      >
      <!--<h2>会议议题</h2>-->
      <!--搜索-->
      <Input
        v-model.trim="topicSearch"
        placeholder="请输入议题名称查询"
        style="width: 200px"
        @on-change="mockTableData"
        clearable
      />
    </div>
    <div class="wizardMain">
      <DragableTable
        ref="T1"
        v-model="tableData1"
        :columns-list="tableColumns"
        @on-end="changeList"
      ></DragableTable>

      <div class="wizardBottom">
        <Button @click="handleSubmit('prev')" type="primary">上一步</Button>
        <Button
          @click="handleSubmit('next')"
          style="float: right"
          type="primary"
          >下一步</Button
        >
      </div>

      <!--底部功能栏-->
      <Row class="mainFooter" type="flex" align="middle" justify="center">
        <Col span="7">
          <Row type="flex" justify="start" class="mainFooterL">
            <Poptip
              confirm
              placement="top-start"
              title="是否删除所选议题？"
              @on-ok="del"
              @on-cancel="cancel"
            >
              <Button type="error" icon="trash-a">删除</Button>
            </Poptip>
          </Row>
        </Col>
        <Col span="10">
          <Row type="flex" justify="center" class="mainFooterC">
            <!-- 文字描述 -->
          </Row>
        </Col>
        <Col span="7">
          <Row type="flex" justify="end" class="mainFooterR"> </Row>
        </Col>
      </Row>
      <!--编辑框-->
      <Modal
        :mask-closable="false"
        v-model.trim="modal1"
        width="600"
        @on-cancel="cancelModal"
      >
        <p slot="header" style="color: #2d8cf0">
          <span>{{ topicFromTitle }}</span>
        </p>
        <div style="text-align: center">
          <Form
            class="topic-form"
            ref="topic"
            :model="topic"
            :rules="topicRules"
            :label-width="100"
          >
            <FormItem label="议题名称：" prop="title">
              <Input
                v-model.trim="topic.title"
                @keydown.native.enter.prevent="searchHandle"
                type="text"
                placeholder="请输入议题名称"
                style="width: 450px"
              />
            </FormItem>

            <FormItem label="主讲人：" >
                <Input style="width: 450px" v-model.trim="topic.keySpeaker" type="text" placeholder="请输入主讲人" />
            </FormItem>

            <FormItem label="列席人员：" >
                <Input style="width: 450px" v-model.trim="topic.columnPeople" type="text" placeholder="请输入列席人员" />
            </FormItem>

            <FormItem label="议题内容：" prop="content">
              <Input
                v-model.trim="topic.content"
                type="textarea"
                :autosize="{ minRows: 4 , maxRows: 7}"
                placeholder="请输入议题内容"
                style="width: 450px"
              />
            </FormItem>

            <FormItem :label="item.name + '：'" v-for="item in extendPropertyInfos" :key="item.pkid">
              <Input v-model.trim="item.value"
                    style="width: 450px"
                    type="text"
                    :maxlength="100"
                    :placeholder="'请输入' + item.name" />
            </FormItem>
          </Form>
        </div>
        <div slot="footer">
          <Button
            type="primary"
            size="large"
            :loading="saveLoading"
            @click="saveTopic"
            >保存</Button
          >
        </div>
      </Modal>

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
            type="primary"
            size="large"
            :loading="modal_loading"
            @click="del"
            >删除</Button
          >
        </div>
      </Modal>

      <!--添加议题提示框-->
      <Modal
        :mask-closable="false"
        :width="1000"
        v-model.trim="userRefresh"
        title="添加议题"
        @on-cancel="cancelModal"
        footer-hide
        class-name="vertical-center-modal"
      >
        <Table
          ref="T1"
          :columns="addTableColumns"
          :data="addTableData"
          @on-selection-change="changeChose"
          stripe
        ></Table>
        <Row type="flex" justify="space-between" class="mainFooterP">
          <Col>
            <Button
              type="primary"
              icon="plus"
              @click="addIssue"
              :loading="loading"
              >添加议题</Button
            >
          </Col>
          <Col>
            <Page
              :total="dataTotal"
              :current="currentPage"
              :pageSize="pageSize"
              @on-change="changePage"
            ></Page>
          </Col>
        </Row>
      </Modal>
    </div>
  </div>
</template>

<script>
// 议题名称特殊字符验证
const topicNameVerify = (rule, value, callback) => {
  if (/["\\/'“”‘\\/<>]/im.test(value)) {
    return callback(new Error("包含特殊字符"));
  } else {
    return callback();
  }
};
import DragableTable from "@/components/dragable-table/dragable-table";
export default {
  components: {
    DragableTable,
  },
  props: ["stepNum", "meetingFormType","isTemplate"],
  data() {
    return {
      meetingId: null,
      topicSearch: "",
      modal1: false,
      modal2: false,
      saveLoading: false,
      modal_loading: false,
      tableData1: new Array(),
      delTopiceIds: new Array(),
      identity: true, //操作人的身份
      topicFromTitle: "",
      tableData: this.mockTableData(),
      loading: false, //防止多次点击
      addTableData: [], //添加议题数据
      userRefresh: false, // 添加议题弹框
      currentPage: 1, // 默认页码为1
      allCellSec1: false, // 表格全选
      allCellSec: false, // 表格全选
      selectedRecord: [], //记录已选的议题
      endSelectData: new Array(),
      pageSize: 12, //每页展示议题的条数
      pageNo: 1, //从第一页就开始
      dataTotal: 0, //总共有多少条数据

      //defaultCascader: new Array(),
      // 添加议题
      addTableColumns: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec1,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec1 = !this.allCellSec1;
                  this.endSelectData = [];
                  this.addTableData.forEach((item) => {
                    if (!value) {
                      item._checked = value;
                    }
                    if (!this.selectedRecord.includes(item.pkid)) {
                      if (value) {
                        item._checked = value;
                        this.endSelectData.push(item.pkid);
                      }
                    }
                  });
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
                  content: "已选过此议题",
                  placement: "right",
                  disabled: !this.selectedRecord.includes(params.row.pkid),
                },
              },
              [
                h("Checkbox", {
                  props: {
                    value: params.row._checked,
                    disabled: this.selectedRecord.includes(params.row.pkid),
                  },
                  on: {
                    "on-change": (value) => {
                      //与数据双向绑定
                      params.row._checked = value;
                      this.addTableData[params.index]._checked =
                        params.row._checked;
                      if (value) {
                        this.addChose(params.row);
                      } else {
                        this.removeChose(params.row);
                      }
                      let flag = true; //默认全部选中
                      //判断全选
                      this.addTableData.forEach((item) => {
                        if (!item._checked && !item.isPermission) {
                          flag = false;
                        }
                      });
                      this.allCellSec1 = flag;
                    },
                  },
                }),
              ]
            );
          },
        },
        {
          title: "议题名称",
          key: "topicName",
          minWidth: 400,
          ellipsis: true,
          render: (h, params) => {
            let texts = params.row.topicName; //这里的params.row.id  是  key值
            if (params.row.topicName != null) {
              if (params.row.topicName.length > 30) {
                texts = params.row.topicName.slice(0, 30) + "..."; //进行数字截取
              } else {
                texts = params.row.topicName;
              }
            }
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    placement: "top",
                    transfer: true,
                  },
                },
                [
                  texts,
                  h(
                    "span",
                    {
                      slot: "content",
                      style: {
                        whiteSpace: "normal",
                      },
                    },
                    params.row.topicName
                  ),
                ]
              ),
            ]);
          },
        },
        {
          title: "状态",
          key: "status",
          width: 100,
          ellipsis: true,
          render: (h, params) => {
            const row = params.row;
            let auditStatus = row.status; //状态
            let mStatus = "";
            if (auditStatus === 1) {
              mStatus = 1;
            } else if (auditStatus == 2) {
              mStatus = 2;
            } else if (auditStatus == 3) {
              mStatus = 3;
            } else if (auditStatus == 4) {
              mStatus = 4;
            } else if (auditStatus == 5) {
              mStatus = 5;
            } else if (auditStatus == 6) {
              mStatus = 6;
            } else {
              mStatus = 6;
            }

            let statusObj = {
              //s为自行添加的字母 后面数字为状态
              s1: { color: "#FFCC00", text: "编辑中" },
              s2: { color: "#f90", text: "审核中" },
              s3: { color: "#2d8cf0", text: "已采纳" },
              s4: { color: "#82af6f", text: "已组会" },
              s5: { color: "#ed3f14", text: "审核拒绝" },
              s6: { color: "#abbac3", text: "已完成" },
            };
            let showobj; //返回的数字对象集合
            if (statusObj["s" + mStatus]) {
              showobj = statusObj["s" + mStatus];
            } else {
              showobj = statusObj["s"];
            }
            return h(
              "Tag",
              {
                props: {
                  type: "border",
                  color: showobj.color,
                },
                style: {
                  cursor: "default",
                },
              },
              showobj.text
            );
          },
        },
        {
          title: "完成情况",
          key: "completedTaskNum",
          width: 100,
          ellipsis: true,
        },
        {
          title: "创建时间",
          key: "createTime",
          width: 150,
          ellipsis: true,
        },
        {
          title: "发起人",
          key: "originatorUserName",
          width: 120,
          ellipsis: true, // 超出宽度部分省略
        },
      ],
      tableColumns: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec,
                disabled:
                  this.tableData1.filter(
                    (item) => item.tStatus != 2 && this.tableData1.length !== 1
                  ).length == 0,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec = !this.allCellSec;
                  this.endSelectData = [];
                  this.tableData1.forEach((item) => {
                    //如果是禁用无法选择
                    if (item.tStatus != 2) {
                      // setTimeout(() => {
                      item._checked = value;
                      // }, 50);
                      if (value) {
                        this.endSelectData.push(item.pkid);
                      }
                    }
                  });
                  let filter = this.tableData1.filter(
                    (value1) => value1.tStatus == 2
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
                      //判断全选
                      this.tableData1.forEach((item) => {
                        if (
                          !item._checked &&
                          item.tStatus != 2 &&
                          this.tableData1.length !== 1
                        ) {
                          flag = false;
                        }
                      });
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
          sortable: false,
        },
        {
          title: "创建者",
          width: 120,
          key: "creatorName",
        },
        {
          title: "操作",
          key: "action",
          width: 180,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改议题",
              //       placement: "top",
              //       disabled: true,
              //     },
              //   },
              //   [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "edit",
                      size: "small",
                      // shape: "circle",
                      disabled: params.row.taskTopicId?true:false,
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.topicFromTitle = "编辑议题";
                        this.topic.pkid = params.row.pkid;
                        this.editTopic();
                      },
                    },
                  },'修改'),
              //   ]
              // ),
              /*h('Tooltip', {
                                    props: {
                                        content: '删除议题',
                                        placement: 'top'
                                    }
                                }, [
                                    h('Button', {
                                        props: {
                                            type: 'error',
                                            icon: 'trash-a',
                                            size: 'small',
                                            shape: 'circle'
                                        },
                                        style: {
                                            margin: '0 2px'
                                        },
                                        on: {
                                            click: () => {

                                                this.delTopiceIds.push(params.row.pkid.toString());
                                                this.modal2 = true;
                                            },
                                        }
                                    }),
                                ])*/
            ]);
          },
        },
      ],
      topic: {
        pkid: null,
        // tType: null,
        title: null,
        content: null,
        meetingId: null,
        status: 1,
        // sort: 1,
        columnPeople:"",
        keySpeaker:"",
        //topicTypeArray: [],
        extendPropertyInfos:[
          {
            "propertyId": "",      // 拓展字段id
            "value": ""            // 拓展字段内容
          }
        ]
      },
      extendPropertyInfos:[],     // 议题拓展字段
      topicRules: {
        title: [
          { required: true, trigger: "blur", message: "请输入议题名称" },
          { trigger: "blur", validator: this.$misc.validateHtmlInput },
          {trigger: "blur", validator: this.$misc.validateEmoji},
          { type: "string", max: 100, message: "最多100字", trigger: "blur" },
        ],
        company: [
          { type: "string", max: 100, message: "最多100字", trigger: "blur" },
        ],
        content: [
          { type: "string", max: 200, message: "最多200字", trigger: "blur" },
        ],
      },
    };
  },
  methods: {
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
          if (data.tStatus == 2) {
            return "该议题正在进行中";
          } else {
            if (filter[filter.length - 1].pkid === data.pkid) {
              this.tableData1[data._index]._checked = false;
              return "当前会议必须有一个议题";
            }
          }
        } else {
          if (data.tStatus == 2) {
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
          if (data.tStatus == 2) {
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
            return !(data.tStatus === 2 || this.tableData1.length === 1);
          }
        } else {
          if (data._index === 0) {
            this.tableData1[0]._checked = false;
            return !this.allCellSec;
          } else {
            // 否则其他的则判断是否选中
            return !(data.tStatus === 2 || this.tableData1.length === 1);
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
          return data.tStatus !== 2 && this.tableData1.length !== 1;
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
            return data.tStatus === 2 || this.tableData1.length === 1;
          }
        } else {
          if (data._index === 0) {
            this.tableData1[0]._checked = false;
            return this.allCellSec;
          } else {
            // 否则其他的则判断是否选中
            return data.tStatus === 2 || this.tableData1.length === 1;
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
          return data.tStatus === 2 || this.tableData1.length === 1;
        }
      }
    },
    addChose(data) {
      this.endSelectData.push(data.pkid);
    },
    //添加议题
    addIssue() {
      //获取数据库最大排序号
      this.getTopicMaxSort(this.topic.meetingId);
      this.topic.taskTopicIds = this.endSelectData.join(",");
      if (this.topic.taskTopicIds) {
        var temp = {};
        temp.taskTopicIds = this.topic.taskTopicIds;
        temp.meetingId = this.topic.meetingId;
        // temp.sort = this.topic.sort + 1;
        temp.tStatus = this.topic.status;
        this.loading = true;

        this.$app.post("/navigation/topic/addTaskList", temp).then((res) => {
          if (res.data.code == 0) {
            this.mockTableData();
            this.userRefresh = false;
            this.endSelectData = [];
            this.$Message.success("添加成功");
          }
        });
      } else {
        this.$Message.error("请选择需要添加的议题");
        this.loading = false;
      }
    },
    removeChose(data) {
      this.endSelectData.forEach((item, index) => {
        if (item == data.pkid) {
          this.endSelectData.splice(index, 1);
        }
      });
    },
    cancelModal() {
      this.modal1 = false;
      this.$refs["topic"].resetFields();
    },
    handleSubmit(num) {
      if (num == "next") {
        let meetingId = null;
        if (
          this.$store.state.app.navigationMeetingId != null &&
          this.$store.state.app.navigationMeetingId != ""
        ) {
          meetingId = this.$store.state.app.navigationMeetingId;
        } else {
          meetingId = this.$route.query.meetingId;
        }
        //获取选中的会议类型
        //this.topic.tType = this.topic.topicTypeArray[this.topic.topicTypeArray.length - 1];

        this.$app
          .post("/navigation/topic/addDefault", { meetingId: meetingId })
          .then((res) => {
            if (res.data.code == 0) {
              //跳转到指定位置
              this.goBack(num);
            } else {
              this.$Message.error(res.data.msg);
            }
          });

        this.$app
          .post("/navigation/meeting/createMeetingTopicWorkflow", { meetingId: meetingId })
          .then((res) => {
            if (res.data.code == 0) {
              
            }
          });
      } else {
        this.goBack(num);
      }
    },

    goBack(num) {
      //跳转到指定位置
      let stepTemp = this.$store.state.app.wizardStepNumTemp;
      if (stepTemp > this.stepNum) {
        //事件监听到父级执行
        this.$emit("submitFun", stepTemp);
      } else {
        //事件监听到父级执行
        this.$emit("submitFun", num);
      }
    },
    mockTableData() {
      if (
        this.$store.state.app.navigationMeetingId != null &&
        this.$store.state.app.navigationMeetingId != ""
      ) {
        this.meetingId = this.$store.state.app.navigationMeetingId;
      } else {
        this.meetingId = this.$route.query.meetingId;
      }
      this.$app
        .post("/meeting-appoint/topic-list", {
          meetingId: this.meetingId,
          title: this.topicSearch,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.selectedRecord = [];
            this.tableData1 = res.data.data;
            this.tableData1.forEach((item) => {
              this.$set(item, "_checked", false);
              this.selectedRecord.push(item.taskTopicId);
            });
            this.allCellSec = false;
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },

    //删除提示
    del(index) {
      this.modal_loading = true;

      if (this.endSelectData == null || this.endSelectData.length == 0) {
        this.$Message.warning("请选择需要删除项！");
        this.modal_loading = false;
        return;
      }

      this.$app
        .post("/meeting-appoint/topic-del", { topicIds: this.endSelectData })
        .then((res) => {
          this.modal_loading = false;
          this.modal2 = false;

          if (res.data.code == 0) {
            //重新加载列表
            this.mockTableData();

            this.$Message.success("删除成功");
            this.endSelectData = new Array();
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    //分页
    changePage(val) {
      this.pageNo = val;
      //重新申请数据
      this.addUser();
    },
    //添加任务议题
    addUser() {
      this.loading = false;
      this.allCellSec1 = false;
      this.userRefresh = true;
      this.$app
        .post("/meeting-appoint/task-topic-list", {
          meetingType: this.meetingFormType,
          pageNo: this.pageNo,
          pageSize: this.pageSize,
          meetingId: this.meetingId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.addTableData = res.data.data.taskTopics;
            this.dataTotal = res.data.data.total;
            this.addTableData.forEach((item) => {
              this.$set(item, "_checked", false);
            });
          }
        });
    },
    // 关闭模态框清空表单验证
    cancelModal() {
      this.userRefresh = false;
    },
    //删除取消
    cancel() {
      //this.$Message.info('取消操作');
    },
    //添加
    addTopic() {
      //获取数据库最大排序号
      this.getTopicMaxSort(this.topic.meetingId);
      this.topicFromTitle = "添加议题";
      this.topic.pkid = null;
      // this.topic.tType = null;
      this.topic.title = null;
      this.topic.keySpeaker = "";
      this.topic.columnPeople = "";
      this.topic.content = null;
      this.topic.status = 1;
      this.modal1 = true;
      this.saveLoading = false;

      this.getMeetingProperties();
    },
    searchHandle() {
      console.log("未刷新");
    },
    editTopic() {
      this.getMeetingProperties();
      this.$app
        .post("/meeting-appoint/topic-info/"+this.topic.pkid, {  })
        .then((res) => {
          if (res.data.code == 0) {
            this.topicFromTitle = "编辑议题";
            this.topic = {
              pkid: res.data.data.pkid,
              // tType: res.data.data.tType,
              status:res.data.data.status,
              title: res.data.data.title,
              keySpeaker: res.data.data.keySpeaker,
              columnPeople: res.data.data.columnPeople,
              content: res.data.data.content,
              meetingId: this.$store.state.app.navigationMeetingId,
            };
            this.modal1 = true;
            this.saveLoading = false;
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },

    //提交
    saveTopic() {
      this.$refs["topic"].validate((valid) => {
        if (valid) {
          this.topic.meetingId = this.meetingId;
          this.topic.extendPropertyInfos = [];
          this.extendPropertyInfos.map((item)=>{
            this.topic.extendPropertyInfos.push({
              propertyId: item.pkid,
              value: item.value? item.value: "",
            })
          })
          this.saveLoading = true;

          if(!this.topic.pkid){
            this.topic.status=null
          }


          this.$app
            .post("/meeting-appoint/topic-save",  this.topic)
            .then((res) => {
              if (res.data.code == 0) {
                //重新加载列表
                this.mockTableData();
                this.modal1 = false;
                this.$Message.success("保存成功");
              } else {
                this.$Message.error(res.data.msg);
              }
            });
        }
      });
    },
    //排序
    changeList(e) {
      var topicIds=[]
      e.value.map((item,index)=>{
        topicIds.push(item.pkid)
      })
      this.$app
        .post("/meeting-appoint/topic/update-sort", {
          // datumArr: e.value,
          topicIds:topicIds,
          pageNo: this.currentPage,
          pageSize:this.pageSize
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          }
        });
    },
    changeChose(data) {
      this.delTopiceIds = [];
      for (let i of data) {
        this.delTopiceIds.push(i.pkid);
      }
    },
    getTopicMaxSort(meetingId) {
      // this.$misc.getMaxSort(
      //   this,
      //   "/meetingTopic/findMeetingTopicMaxSort",
      //   { meetingId: meetingId },
      //   (res) => {
      //     this.topic.sort = res;
      //   }
      // );
    },

    // 获取议题拓展字段
    getMeetingProperties () {
      this.$app.post("/meeting-appoint/topic-properties", { "topicId": this.topic.pkid?this.topic.pkid:null, "meetingId":this.meetingId }).then(
        res => {
          if (res.data.code == 0) {
            this.extendPropertyInfos = res.data.data;
            this.extendPropertyInfos.map((item)=>{
              if (item.extendFieldValue.value) {
                item.value = item.extendFieldValue.value;
              }
            })
          } else {
            this.extendPropertyInfos = [];
            this.$Message.error(res.data.msg)
          }
        }
      )
    },
  },
  mounted() {
    if (
      this.$store.state.app.navigationMeetingId != null &&
      this.$store.state.app.navigationMeetingId != ""
    ) {
      this.meetingId = this.$store.state.app.navigationMeetingId;
      this.topic.meetingId = this.$store.state.app.navigationMeetingId;
    } else {
      this.meetingId = this.$route.query.meetingId;
      this.topic.meetingId = this.$route.query.meetingId;
    }
    // 是否是会务人员
    this.identity = this.$_isSpecialRole().CONFERENCE_COORDINATOR;
  },
};
</script>
<style lang="less">
.topic-form {
  .ivu-radio-group {
    text-align: left;
    margin-left: 10px;
  }
  .ivu-form-item-content {
    text-align: left;
    .ivu-radio-group {
      margin-left: 0;
    }
  }
}
.topic-more {
  .ivu-table-body {
    td {
      cursor: move !important;
    }
  }
}
.mainFooterP {
  margin-top: 14px;
}
</style>
