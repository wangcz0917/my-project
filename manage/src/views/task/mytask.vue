<style lang="less" scoped>
.vertical-center-modal {
  display: flex;
  align-items: center;
  justify-content: center;

  .ivu-modal {
    top: 0;
  }
}
/deep/ .ivu-modal-body{
  padding: 26px 26px 2px 0px;
}
textarea::-webkit-input-placeholder {
  color: #ccc;
}
.mainHeaderR {
  color: #666;
}
/deep/ .ivu-table-cell-ellipsis {
  white-space: pre-line;
  word-break: break-all;
}
/deep/ textarea.ivu-input {
  resize: none !important;
}
</style>

<template>
  <div>
    <Row type="flex" justify="center" align="middle" class="advanced-router">
      <Col span="24">
        <Card shadow="">
          <Row slot="title" class="mainHeader">
            <Col span="24">
              <Row type="flex" justify="end" class="mainHeaderR">
                <!--搜索-->
                <div style="font-size: 12px">任务搜索：</div>
                <Input
                  v-model.trim="userSearch"
                  placeholder="请输入任务名称查询"
                  style="width: 200px"
                  @on-change="searchList"
                  clearable
                />
              </Row>
            </Col>
          </Row>
          <Table
            ref="T1"
            :columns="tableColumns1"
            :data="tableData1"
            @on-selection-change="changeChose"
            stripe
          ></Table>
          <Row class="mainFooter" type="flex" align="middle" justify="center">
            <Col span="7">
              <Row type="flex" justify="start" class="mainFooterL">
                <Poptip
                  confirm
                  placement="top-start"
                  title="是否删除所选任务？"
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
                在截至时间前完成指派的任务，加快任务进度
              </Row>
            </Col>
            <Col span="10">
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
        </Card>
      </Col>
    </Row>
    <!--任务详情提示框-->
    <mytaskDetails
      :approved="approvedMemo"
      :taskDetailsList="taskDetailsList"
      @module-colse="moduleColse"
    ></mytaskDetails>
    <!--完成情况完成情况-->
    <Modal
      :mask-closable="false"
      :width="520"
      v-model.trim="modifyDetails"
      title="填写完成情况"
      @on-cancel="modifyDetails = false"
    >
      <Form ref="step" :model="step" :label-width="100" :rules="stepRules">
        <FormItem
          label="完成情况："
          prop="completeScheduleDescription"
        >
          <Input
            v-model.trim="step.completeScheduleDescription"
            type="textarea"
            :autosize="{ minRows: 6, maxRows: 6 }"
            placeholder="请输入完成情况"
          ></Input>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button size="large" @click="modifyDetails = false">取消</Button>
        <Button
          :loading="loading"
          type="primary"
          size="large"
          @click="handleSubmit"
          >保存</Button
        >
      </div>
    </Modal>
  </div>
</template>
<script>
import mytaskDetails from "./components/mytaskDetails";
export default {
  components: {
    mytaskDetails,
  },
  data() {
    return {
      approvedMemo: false, //任务详情弹框控制
      allCellSec: false, // 表格全选
      dataTotal: 0, // 总条数
      currentPage: 1, // 当前页
      pageSize: 50, // 页面显示条数
      pageSizeOpts:[10,20,30,40,50,200],
      taskDetails: false, // 任务详情弹框
      userSearch: "", //任务搜索
      endSelectData: [], //选中的任务
      tableData1: [], // 任务列表数据
      taskDetailsList: {}, //任务详情数据
      modifyDetails: false, //完成情况框控制
      completeTaskId: "", //完成任务的id
      loading: false, //防止多点
      step: { completeScheduleDescription: "" }, //完成情况
      stepRules: {
        completeScheduleDescription: [
          {
            required: true,
            message: "请输入完成情况",
            trigger: "blur",
          },
        ],
      },
      //议题列表
      tableColumns1: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec,
                disabled:
                  this.tableData1.filter((item) => !item.isPermission).length ==
                  0,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec = !this.allCellSec;
                  this.endSelectData = [];
                  this.tableData1.forEach((item) => {
                    if (!item.isPermission) {
                      item._checked = value;
                      if (value) {
                        this.endSelectData.push(item);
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
                  content: "",
                  placement: "right",
                  disabled: true,
                },
              },
              [
                h("Checkbox", {
                  props: {
                    value: params.row._checked,
                    disabled: params.row.isPermission,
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
                        if (!item._checked && !item.isPermission) {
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
          title: "任务名称",
          key: "taskDetailsName",
          minWidth: 150,
          // ellipsis: true,
          render: (h, params) => {
            let texts = params.row.taskDetailsName; //这里的params.row.id  是  key值
            return h("span",{
              attrs: {title: texts},
              style:{
                cursor:"pointer"
              }
            },texts)
            // if (params.row.taskDetailsName != null) {
            //   if (params.row.taskDetailsName.length > 50) {
            //     texts = params.row.taskDetailsName.slice(0, 50) + "..."; //进行数字截取
            //   } else {
            //     texts = params.row.taskDetailsName;
            //   }
            // }
            // return h("div", [
            //   h(
            //     "Tooltip",
            //     {
            //       props: {
            //         placement: "top",
            //         transfer: true,
            //       },
            //     },
            //     [
            //       texts,
            //       h(
            //         "span",
            //         {
            //           slot: "content",
            //           style: {
            //             whiteSpace: "normal",
            //           },
            //         },
            //         params.row.taskDetailsName
            //       ),
            //     ]
            //   ),
            // ]);
          },
        },
        {
          title: "截至时间",
          key: "taskAbortTime",
          width: 140,
          ellipsis: true,
        },
        {
          title: "状态",
          key: "status",
          width: 100,
          ellipsis: true,
          render: (h, params) => {
            const row = params.row;
            let auditStatus = row.status; //完成情况
            let mStatus = "";
            if (auditStatus == 1) {
              mStatus = 1;
            } else if (auditStatus == 2) {
              mStatus = 2;
            } else {
              mStatus = 2;
            }

            let statusObj = {
              //s为自行添加的字母 后面数字为状态
              s1: { color: "#abbac3", text: "已完成" },
              s2: { color: "#2d8cf0", text: "未完成" },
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
              //       content: "任务详情",
              //       placement: "top",
              //     },
              //   },
              //   [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "document-text",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.approvedMemo = true;
                        this.$app
                          .post("/taskTopic/gettaskByTaskId", {
                            taskId: params.row.pkid,
                          })
                          .then((res) => {
                            if (res.data.code == 0) {
                              this.taskDetailsList = res.data.data;
                            }
                          });
                      },
                    },
                  },'详情'),
              //   ]
              // ),
              // h(
                // "Tooltip",
                // {
                //   props: {
                //     content: "完成情况",
                //     placement: "top",
                //   },
                // },
                // [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "compose",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      display: params.row.status==1 ? "none" : "",
                    },
                    on: {
                      click: () => {
                        this.$refs["step"].resetFields();
                        this.modifyDetails = true;
                        this.completeTaskId = params.row.pkid;
                        this.getTaskDetail()
                      },
                    },
                  },'完成情况'),
              //   ]
              // ),
            ]);
          },
        },
      ],
    };
  },
  methods: {
    // 选择删除
    ok() {
      this.allCellSec = false;
      if (this.endSelectData.length === 0) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
      var str = "";
      this.endSelectData.map((item) => {
        str += item.pkid + ",";
      });
      str = str.slice(0, str.length - 1);
      this.$app
        .post("/taskTopic/deleteTask", {
          deleteId: str,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("删除成功");
            this.accessIssues();
          }
        });
    },
    // 删除取消
    cancel() {
      this.endSelectData = [];
      this.dataList();
    },
    //获取我的任务列表
    accessIssues(value) {
      this.$app
        .post("/taskTopic/taskList", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          taskDetailsName: value,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.tableData1 = res.data.data.tasks.list;
            this.tableData1.forEach((item) => {
              this.$set(item, "_checked", false);
            });
            this.dataTotal = res.data.data.total;
          }
        });
    },
    dataList(value) {
      this.accessIssues(value);
    },
    //获取任务的信息
    getTaskDetail() {
      this.$app
        .post("/taskTopic/gettaskByTaskId", {taskId:this.completeTaskId})
        .then((res) => {
          if (res.data.code == 0) {
            this.step = res.data.data
          }
        });
    },
    //完成情况填写
    handleSubmit() {
      this.$refs["step"].validate((valid) => {
        if (valid) {
          //防止多次点击
          this.loading = true;
          this.step.taskTopicDetailsId = this.completeTaskId
          this.$app
            .post("/taskTopic/saveOrEditTaskTopicDetail", this.step)
            .then((res) => {
              if (res.data.code == 0) {
                this.modifyDetails = false;
                this.$Message.success("保存成功")
                this.loading = false;
              }
            });
        }
      });
    },
    // 搜索
    searchList() {
      this.currentPage = 1;
      this.dataList(this.userSearch);
    },
    //关闭任务详情组件
    moduleColse() {
      this.approvedMemo = false;
    },
    // 翻页
    changePage(pageNo) {
      this.allCellSec = false;
      this.currentPage = pageNo; // 更改当前页
      this.dataList(); // 重新获取数据
    },
    // 切换分页数量
    changePageSize(size){
      this.allCellSec = false;
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.dataList();
      }
    },
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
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
  },
  created() {
    this.accessIssues();
  },
};
</script>
