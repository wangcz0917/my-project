<template>
  <div>
    <Card shadow>
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addType">添加</Button>
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">
            <Input
              v-model.trim="typeSearch"
              placeholder="请输入关键词查询"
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
                title="是否删除所选记录？"
                @on-ok="ok"
                @on-cancel="cancel"
              >
                <Button type="error" :disabled="multipleCon.length==0" icon="trash-a">删除</Button>
              </Poptip>
            </Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              用户语音转写时，精确使用的热词(中文逗号分隔，最多128词,每个词最长10个字）
            </Row>
          </Col>
          <Col span="7">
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
        <!--删除提示框-->
        <Modal
          :mask-closable="false"
          title="添加内容"
          v-model.trim="modal2"
          width="550"
        >
          <Form
            ref="formValidate"
            :model="formItem"
            :rules="ruleValidate"
            :label-width="80"
          >
            <FormItem label="热词标题" prop="hotWordsTitle">
              <Input
                v-model="formItem.hotWordsTitle"
                placeholder="请输入热词标题"
              ></Input>
            </FormItem>

            <FormItem label="热词内容" prop="hotWordsCon">
              <Input
                type="textarea"
                :rows="6"
                v-model="formItem.hotWordsCon"
                placeholder="请输入热词，最多设置100个词汇，每个词汇之间用中文逗号隔开"
              ></Input>
            </FormItem>

            <FormItem label="热词类型" prop="hotWordsType">
              <Select v-model="formItem.hotWordsType" placeholder="请选择类型">
                <Option
                  v-for="item in voiceHotWordType"
                  :value="item.value"
                  :key="item.value"
                  >{{ item.label }}</Option
                >
              </Select>
            </FormItem>

            <FormItem label="热词状态" prop="hotWordsStatus">
              <Select
                v-model="formItem.hotWordsStatus"
                placeholder="请选择状态"
              >
                <Option
                  v-for="item in voiceHotWordStatus"
                  :value="item.value"
                  :key="item.value"
                  >{{ item.label }}</Option
                >
              </Select>
            </FormItem>
          </Form>

          <div slot="footer">
            <Button type="text" @click="modelClose">取消</Button>
            <Button type="primary" @click="modelOk" :loading="loading">确定</Button>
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
      loading: false,
      modal2: false, // 添加 效果内容框的显示隐藏
      dataTotal: 0, // 总条数
      currentPage: 1, // 当前页
      pageSize: 50, // 页面显示条数
      pageSizeOpts:[10,20,30,40,50,200],
      typeSearch: "", // 搜索框输入的内容

      // currentChanges:"",      //编辑的id
      formItem: {
        //弹框表单中的数据内容
        id: "",
        hotWordsTitle: "",
        hotWordsCon: "",
        hotWordsType: "1",
        hotWordsStatus: "0",
      },

      //原热词状态
      oldHotWordsStatus: -1,

      // 热词类型
      voiceHotWordType: [
        {
          value: "1",
          label: "通用热词",
        },
        {
          value: "2",
          label: "类热词",
        },
      ],
      // 热词状态
      voiceHotWordStatus: [
        {
          value: "0",
          label: "禁用",
        },
        {
          value: "1",
          label: "启用",
        },
      ],

      ruleValidate: {
        hotWordsTitle: [
          { required: true, message: "请输入热词标题", trigger: "blur" },
        ],
        hotWordsCon: [
          { required: true, message: "请输入热词内容", trigger: "blur" },
        ],
        hotWordsType: [
          { required: true, message: "请选择类型", trigger: "change" },
        ],
        hotWordsStatus: [
          { required: true, message: "请选择类型", trigger: "change" },
        ],
      },

      tableData1: [
        {
          name: "John Brown",
          age: "London No. 1 Lake Park,London No. 1 Lake Park,London No. 1 Lake Park",
          address: "New York No. 1 Lake Park",
          date: "2016-10-03",
        },
        {
          name: "Jim Green",
          age: "London No. 1 Lake Park,London No. 1 Lake Park,London No. 1 Lake Park",
          address: "London No. 1 Lake Park",
          date: "2016-10-01",
        },
        {
          name: "Joe Black",
          age: "London No. 1 Lake Park,London No. 1 Lake Park,London No. 1 Lake Park",
          address: "Sydney No. 1 Lake Park",
          date: "2016-10-02",
        },
        {
          name: "Jon Snow",
          age: "London No. 1 Lake Park,London No. 1 Lake Park,London No. 1 Lake Park",
          address: "Ottawa No. 2 Lake Park",
          date: "2016-10-04",
        },
      ],
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "热词标题",
          key: "title",
        },
        {
          title: "热词内容",
          key: "text",
          minWidth: 200,
          render: (h, params) => {
            return h(
              "div",
              {
                style: {
                  // whiteSpace:"nowrap",
                  // textOverflow: "ellipsis",
                  // overflow: "hidden",
                  textOverflow: "-o-ellipsis-lastline",
                  overflow: "hidden",
                  textOverflow: "ellipsis",
                  display: "-webkit-box",
                  webkitLineclamp: "2",
                  lineClamp: "2",
                  webkitBoxOrient: "vertical",
                },
              },
              params.row.text
            );
          },
        },
        {
          title: "类型",
          key: "type",
          render: (h, params) => {
            var con;
            if (params.row.type == "1") {
              con = "通用热词";
            } else {
              con = "类热词";
            }

            return h(
              "Tag",
              {
                props: {
                  type: "border",
                  color: "#2d8cf0",
                },
                style: {
                  cursor: "default",
                },
              },
              con
            );
          },
        },
        {
          title: "状态",
          key: "status",
          render: (h, params) => {
            var con;
            var color;
            if (params.row.status == "1") {
              con = "启用";
              color = "#82af6f";
            } else {
              con = "禁用";
              color = "#d15b47";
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
              con
            );
          },
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          width: 240,
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "编辑",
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
                      // display:this.$_has('M_ShoutServTypeM_Update')?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        this.redactCon(params.row.pkid);
                      },
                    },
                  },'修改'),
              //   ]
              // ),

              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "启用",
              //       placement: "top",
              //     },
              //   },
              //   [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "play",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      display: params.row.status == 1 ? "none" : "inline-block",
                      margin: "0 2px",
                      // display:this.$_has('M_ShoutServTypeM_Update')?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        this.openClose(params.row.pkid, false);
                      },
                    },
                  },'启用'),
              //   ]
              // ),

              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "关闭",
              //       placement: "top",
              //     },
              //   },
              //   [
                  h("Button", {
                    props: {
                      type: "error",
                      icon: "disc",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      display: params.row.status == 1 ? "inline-block" : "none",
                      margin: "0 2px",
                      // display:this.$_has('M_ShoutServTypeM_Update')?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        this.openClose(params.row.pkid, true);
                      },
                    },
                  },'关闭'),
              //   ]
              // ),
            ]);
          },
        },
      ],

      multipleCon: [], // 表格多选内容
    };
  },
  created() {
    this.getData();
  },
  methods: {
    // 获取编辑人员的数据
    redactCon(id) {
      this.$app
        .post("/hotword/info", {
          id: id,
        })
        .then((res) => {
          if (res.data.code == 0) {
            // this.tableData1=res.data.data.records;
            this.formItem.id = res.data.data.pkid;
            this.formItem.hotWordsTitle = res.data.data.title;
            this.formItem.hotWordsCon = res.data.data.text;
            this.formItem.hotWordsType = String(res.data.data.type);
            this.formItem.hotWordsStatus = String(res.data.data.status);
            this.oldHotWordsStatus = String(res.data.data.status);

            this.modal2 = true;
          }
        });
    },
    // 根据type来判断是打开还是关闭
    openClose(id, type) {
      let that = this;
      var status;
      if (type) {
        status = 0;
      } else {
        status = 1;
      }

      const clientTypeEnum = that.$store.state.app.enums.clientType;

      that.$app
        .post("/hotword/switching", {
          id: id,
          status: status,
        })
        .then((res) => {
          if (res.data.code == 0) {
            that.getData();

            //通知语音服务
            that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
              "asrHotWordEnable",
              null,
              null,
              null,
              null,
              null,
              [clientTypeEnum.ASR_SERVICE],
              "Allow"
            );
          }
        });
    },
    // 获取表格的数据
    getData() {
      this.$app
        .post("/hotword/list", {
          search: this.typeSearch,
          pageNo: this.currentPage,
          pageSize: this.pageSize,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.tableData1 = res.data.data.records;
            this.dataTotal = res.data.data.total;
          }
        });
    },
    // 点击添加内容
    addType() {
      this.modal2 = true;
      // 清空form表单
      this.formItem = {
        id: "",
        hotWordsTitle: "",
        hotWordsCon: "",
        hotWordsType: "1",
        hotWordsStatus: "0",
      };
    },

    // 输入文字后搜索框中获取数据调用方法
    searchList() {
      this.$misc.debounce(this.getData);
    },

    // 表格多选获取的数据
    changeChose(val) {
      this.multipleCon = val;
    },

    // 弹框点击确定
    ok() {
      var num = [];
      for (var i = 0; i < this.multipleCon.length; i++) {
        num.push(this.multipleCon[i].pkid);
      }

      this.$app
        .post("/hotword/delete", {
          hotWordIds: num.join(","),
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("删除成功");
            this.getData();
          }else{
            this.$Message.error(res.data.msg);
          }
        });
    },

    // 弹框点击删除
    cancel() {
      this.multipleCon = [];
      this.$refs.T1.selectAll(false);
    },

    //翻页
    changePage(pageNo) {
      this.currentPage = pageNo; // 更改当前页
      this.getData();
    },

    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.getData();
      }
    },

    // 弹框点击确定
    modelOk() {
      let that = this;
      const voiceHotWordStatusEnum =
        that.$store.state.app.enums.voiceHotWordStatus;
      const clientTypeEnum = that.$store.state.app.enums.clientType;

      that.$refs["formValidate"].validate((valid) => {
        if (valid) {
          that.$misc.firstTrigger(()=>{
            that.loading = true;
            that.$app
              .post("/hotword/save", {
                id: that.formItem.id,
                title: that.formItem.hotWordsTitle,
                text: that.formItem.hotWordsCon,
                type: that.formItem.hotWordsType,
                status: that.formItem.hotWordsStatus,
              })
              .then((res) => {
                if (res.data.code == 0) {
                  that.$Message.success("保存成功");
                  that.getData();
                  that.modal2 = false;
                  // 清空form表单
                  that.formItem = {
                    id: "",
                    hotWordsTitle: "",
                    hotWordsCon: "",
                    hotWordsType: "1",
                    hotWordsStatus: "0",
                  };
  
                  //通知语音服务
                  //当前状态为启用
                  //原始状态为启用
                  if (
                    voiceHotWordStatusEnum.enable ==
                      that.formItem.hotWordsStatus ||
                    that.oldHotWordsStatus == voiceHotWordStatusEnum.enable
                  ) {
                    this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                      "asrHotWordEnable",
                      null,
                      null,
                      null,
                      null,
                      null,
                      [clientTypeEnum.ASR_SERVICE],
                      "Allow"
                    );
                  }
                } else {
                  that.$Message.error(res.data.msg);
                }
  
                that.loading = false;
              });
          })
        }
      });
    },

    modelClose() {
      this.modal2 = false;
      // 清空form表单
      this.$refs["formValidate"].resetFields();
    },
  },
};
</script>

<style scoped>
.ivu-table-cell span {
  white-space: nowrap;
  text-overflow: ellipsis;
  overflow: hidden;
}
</style>
