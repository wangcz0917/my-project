<style lang="less">
.sysloglist {
  .ivu-tooltip-inner {
    white-space: normal;
  }
}
</style>

<template>
  <div class="sysloglist">
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="24">
          <Row type="flex" justify="start" class="mainHeaderL">
            <DatePicker
              type="datetimerange"
              placeholder="请选择操作时间段"
              format="yyyy-MM-dd HH:mm"
              @on-change="setOpenTime"
              style="width: 250px;margin-right: 20px;"
            ></DatePicker>
            <!--搜索-->
            <Input
              v-model.trim="logSearch"
              placeholder="请输入操作用户查询"
              style="width: 200px;"
              @on-change="searchList"
              clearable
            />
            <!--<Select v-model.trim="logRank" filterable clearable placeholder="请选择日志等级" @on-change="searchList" style=" float:right; width:200px; margin-right:10px">
            <Option v-for="item in rankList" :value="item.value" :key="item.value">{{ item.label }}</Option>
        </Select>
        <Select v-model.trim="logEvent" filterable clearable placeholder="请选择事件名称" @on-change="searchList" style=" float:right; width:200px; margin-right:10px">
            <Option v-for="item in eventList" :value="item.value" :key="item.value">{{ item.label }}</Option>
        </Select>
        <Select v-model.trim="logModule" filterable clearable placeholder="请选择来源模块" @on-change="searchList" style=" float:right; width:200px; margin-right:10px">
            <Option v-for="item in moduleList" :value="item.value" :key="item.value">{{ item.label }}</Option>
        </Select>-->
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <!--<DragableTable v-model.trim="tableData1" :columns-list="tableColumns1"></DragableTable>-->
        <Table
          :data="tableData1"
          :columns="tableColumns1"
          @on-selection-change="changeChose"
          stripe
        ></Table>

        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
            </Row>
          </Col>
          <Col span="7">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              可通过用户、时间等方式查询日志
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
            <p>删除后日志将无法恢复</p>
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

        <Modal v-model.trim="detailModal" width="1000px">
          <p slot="header">详细信息</p>
          <div class="overY" style="height: 500px">
            {{ logData }}
          </div>
        </Modal>

          <!-- 日志详情提示框 -->
          <Modal :mask-closable="false" v-model.trim="showViewDetails" width="1000">
          
          <p slot="header" style="color:#2d8cf0;">
            <Icon type="information-circled"></Icon>
            <span>日志详情</span>
          </p>
          <div style="height: 500px;overflow-y: auto;" >
            <Form :model="formLeft" :label-width="100"  style="padding: 0 20px;" v-if="showViewDetails">
              <FormItem label="来源模块：">
                  <div class="forItem">{{ formLeft.moudlerName }}</div>
              </FormItem>
              <FormItem label="日志等级：">
                  <div class="forItem"> {{ logLevelText(formLeft) }}</div>
              </FormItem>
              <FormItem label="操作人：">
                  <div class="forItem">{{ formLeft.userName }}</div>
              </FormItem>
              <FormItem label="操作时间：">
                  <div class="forItem">{{ formLeft.createTime }}</div>
              </FormItem>
              <FormItem label="操作类型：">
                  <div class="forItem">{{ formLeft.eventName }}</div>
              </FormItem>
              <FormItem label="日志标题：">
                  <div class="forItem">{{ formLeft.logTitle }}</div>
              </FormItem>
              <FormItem label="操作内容：">
                  <div class="forItem">{{ formLeft.logMemo }}</div>
              </FormItem>
              <!-- <FormItem label="操作结果：">
                  <div>{{ '进行了询问' }}</div>
              </FormItem> -->
              <FormItem label="IP地址：">
                  <div class="forItem">{{ formLeft.hostIp }}</div>
              </FormItem>
              <!-- <FormItem label="MAC地址：">
                  <div>{{ '192-168-21-199' }}</div>
              </FormItem> -->
            </Form>
          </div>
        
          <div slot="footer">
            <Button  type="ghost"  @click="showViewDetails=false">关闭</Button>
          </div>
        </Modal>
      </Row>
    </Card>
  </div>
</template>
<script>
import DragableTable from "../main-components/dragableTable.vue";
export default {
  components: {
    DragableTable,
  },
  computed: {
    logLevelText() {
      return (data)=>{
        switch (data.logLevel) {
          case 1:
            return "信息";
            break;
          case 2:
            return "警告";
            break;
          case 3:
            return "报错";
            break;
          case 4:
            return "致使错误";
            break;
          case 5:
            return "调试";
            break;
        }
      }
    }
  },
  data() {
    return {
      showViewDetails: false, // 日志详情提示框
      formLeft:{
        userName: "", //操作人
        createTime: "", //操作时间
        eventName: "", //操作类型
        logTitle: "", //操作内容
        hostIp: "", //IP地址
        macAddress: "", //MAC地址
      },
      logData: "",
      detailModal: false,
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      deleteId: null,
      endSelectData: null,
      openTime: "",
      closeTime: "",
      //选择模块列表
      moduleList: [
        {
          value: "1",
          label: "参数配置管理",
        },
        {
          value: "2",
          label: "系统菜单配置",
        },
        {
          value: "3",
          label: "向导配置管理",
        },
      ],
      logModule: "", //绑定选择模块变量
      //选择事件列表
      eventList: [
        {
          value: "1",
          label: "登录",
        },
        {
          value: "2",
          label: "修改",
        },
        {
          value: "3",
          label: "添加",
        },
        {
          value: "4",
          label: "删除",
        },
        {
          value: "5",
          label: "搜索",
        },
        {
          value: "6",
          label: "其他",
        },

        {
          value: "7",
          label: "保存",
        },

        {
          value: "8",
          label: "文件",
        },
        {
          value: "9",
          label: "报错",
        },
      ],
      logEvent: "", //绑定选择事件变量
      //选择等级列表
      rankList: [
        {
          value: "1",
          label: "信息",
        },
        {
          value: "2",
          label: "警告",
        },
        {
          value: "3",
          label: "报错",
        },
      ],
      logRank: "", //绑定选择等级变量
      logSearch: "", //搜索框
      modal2: false, //隐藏，显示删除提示框
      delLoading: false, //是否开启删除按钮的加载中状态
      tableData1: [],
      tableColumns1: [
        // {
        //     type: 'selection',
        //     width: 60,
        //     align: 'center'
        // },
        {
          title: "来源模块",
          key: "moudlerName",
        },
        {
          title: "事件名称",
          key: "logEvent",
          render: (h, params) => {
            const row = params.row;
            let text = "";
            switch (row.logEvent) {
              case 1:
                text = "登录";
                break;
              case 2:
                text = "修改";
                break;
              case 3:
                text = "添加";
                break;
              case 4:
                text = "删除";
                break;
              case 5:
                text = "搜索";
                break;
              case 6:
                text = "其他";
                break;
              case 7:
                text = "保存";
                break;
              case 8:
                text = "文件";
                break;
              case 9:
                text = "报错";
                break;
            }
            return h("div", text);
          },
        },
        {
          title: "日志等级",
          key: "logLevel",
          render: (h, params) => {
            const row = params.row;
            let text = "";
            switch (row.logLevel) {
              case 1:
                text = "信息";
                break;
              case 2:
                text = "警告";
                break;
              case 3:
                text = "报错";
                break;
              case 4:
                text = "致使错误";
                break;
              case 5:
                text = "调试";
                break;
            }
            return h("div", text);
          },
        },
        {
          title: "日志标题",
          key: "logTitle",
          render: (h, params) => {
            let text = params.row.logTitle;
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: text,
                    placement: "top",
                  },
                },
                [
                  h(
                    "div",
                    text.length > 25 ? text.substring(0, 25) + "..." : text
                  ),
                ]
              ),
            ]);
          },
        },
        {
          title: "操作用户",
          key: "userName",
        },
        {
          title: "操作时间",
          key: "createTime",
        },
        {
          title: "操作内容",
          key: "logMemo",
           render: (h, params) => {
            return h("Tooltip",
              {
                props: {
                  transfer: true,
                  content:params.row.logMemo?params.row.logMemo:'操作失败',
                  placement: "top",
           
                },
              },
              [
                h('span', {
                  style: {
                    display: '-webkit-box',
                    maxWidth: '130px',
                    overflow: 'hidden',
                    textOverflow: 'ellipsis',
                    webkitLineClamp: 2,
                    webkitBoxOrient: 'vertical',
                  },
                },
                params.row.logMemo?params.row.logMemo:'操作失败',
              )]
            );
          },
        },
        {
          title: "日志状态",
          key: "createTime",
          render: (h, params) => {
            const row = params.row;
            let text = "";
            var color=''
            if(row.logData){
              text = "失败";
              color = 'red';
            }else{
              text = "成功";
              color = 'green';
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
          title: "操作",
          key: "action",
          width: 150,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", 
            [
              /*h('Tooltip', {
                                    props: {
                                        content: "删除",
                                        placement: 'top'
                                    }
                                }, [
                                    h('Button', {
                                        props: {
                                            type: 'error',
                                            icon:'trash-a',
                                            size: 'small',
                                            shape:'circle'
                                        },
                                        style: {
                                            margin: '0 2px',
                                            display:this.$_has("M_LogCenter_Delete")?'inline-block':'none'
                                        },
                                        on: {
                                            click: () => {
                                                this.deleteId = params.row.pkid;
                                                this.modal2 = true;
                                            }
                                        }
                                    }),
                                ])*/
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       transfer: true,
              //       content: "查看详细信息",
              //       placement: "top",
              //     },
              //   },
              //   [
              //     h("Button", {
              //       props: {
              //         type: "error",
              //         icon: "ios-eye-outline",
              //         size: "small",
              //         shape: "circle",
              //         disabled: params.row.logData == "",
              //       },
              //       style: {
              //         margin: "0 2px",
              //       },
              //       on: {
              //         click: () => {
              //           this.logData = params.row.logData;
              //           this.detailModal = true;
              //         },
              //       },
              //     }),
              //   ]
              // ),

              h('Tooltip', {
                  props: {
                      transfer: true,
                      content: "查看详情",
                      placement: 'top'
                  }
              }, [
                  h('Button', {
                      props: {
                          type:'primary',
                          icon:'ios-paper',
                          size:'small',
                          shape:'circle'
                      },
                      style: {
                          margin: '0 2px',
  
                      },
                      on: {
                          click: () => {
                              this.ViewDetails(params);
                              this.getUploadLog(params.row.pkid);
                          }
                      }
                  }),
              ])
            ],
            
          
          );
            
          },
        },
      ],
    };
  },
  methods: {
    getUploadLog(pkid){
      this.$app
        .post("/log/uploadLog", {
          pkid:pkid,
        }).then((res) => {});
    },
    ViewDetails(data){
      this.formLeft=data.row;
      this.showViewDetails = true;
    },
    dataList() {
      this.$app
        .post("/log/getLogList", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          logModule: this.logModule,
          logEvent: this.logEvent,
          logRank: this.logRank,
          logSearch: this.logSearch,
          beginTime: this.openTime,
          endTime: this.closeTime,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.endSelectData = null;
            this.dataTotal = res.data.data.total;
            this.tableData1 = res.data.data.records;
          }
        });
    },
    //删除提示
    del() {
      this.$app
        .post("/log/delete", {
          deleteId: this.deleteId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.modal2 = false;
            this.$Message.success("删除成功");
            this.changePage(1);
          } else {
            this.modal2 = false;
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
          .post("/log/delete", {
            deleteId: delIds,
          })
          .then((res) => {
            if (res.data.code == 0) {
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
      this.endSelectData = null;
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
  },
  mounted() {
    this.$app.post("/log/moduleList").then((res) => {
      if (res.data.code == 0) {
        let data = res.data.data;
        if (data.length > 0) {
          this.moduleList = data.slice(1);
        }
      }
    });
    // this.$app.post("/log/logEventList").then(res => {
    //     if(res.data.code == 0) {
    //         this.eventList=res.data.data;
    //     }
    // });
    this.dataList();
  },
};
</script>

<style>
  .forItem{
    word-break: break-all;
  }
</style>
