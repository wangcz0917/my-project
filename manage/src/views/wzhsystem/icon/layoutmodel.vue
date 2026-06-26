<style lang="less">
@import "../../wzhcontrol/center.css";
.ivu-table {
  .ivu-table-body {
    &::-webkit-scrollbar-track {
      background: #eee;
      border-radius: 5px;
    }
    &::-webkit-scrollbar {
      width: 10px;
      height: 10px;
      border-radius: 5px;
    }
    &::-webkit-scrollbar-thumb {
      background: #ccc;
      border-radius: 5px;
    }
  }
}
</style>

<template>
  <div>
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="24">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="openAddModal"
              >添加</Button
            >
          </Row>
        </Col>
      </Row>

      <!--<DragableTable v-model.trim="layoutModelList" :columns-list="tableColumns1" :tableLoading="tableLoading"></DragableTable>-->
      <Table
        ref="T1"
        :data="layoutModelList"
        :columns="tableColumns1"
        :loading="tableLoading"
        @on-selection-change="selectionChange"
        stripe
      ></Table>

      <!--底部功能栏-->
      <Row class="mainFooter" type="flex" align="middle" justify="center">
        <Col span="7">
          <Row type="flex" justify="start" class="mainFooterL">
            <Poptip
              confirm
              placement="top-start"
              title="是否删除所选图标？"
              @on-ok="confirmDel"
              @on-cancel="cancel()"
              :transfer="true"
            >
              <Button type="error" :disabled="selectedData.length==0" icon="trash-a">删除</Button>
            </Poptip>
          </Row>
        </Col>
        <Col span="10">
          <Row type="flex" justify="center" class="mainFooterC">
            <!-- 文字描述 -->
            维护中控及布局界面中显示的图标样式等
          </Row>
        </Col>
        <Col span="7">
          <Row type="flex" justify="end" class="mainFooterR">
            <Page
              :total="dataTotal"
              :current="currentPage"
              :page-size="pageSize"
              @on-change="changePage"
              show-sizer
              @on-page-size-change="changePageSize"
              :page-size-opts="pageSizeOpts"
            ></Page>
          </Row>
        </Col>
      </Row>
    </Card>

    <Modal :mask-closable="false" v-model="modelItemModal" width="470">
      <p slot="header" style="color: #2d8cf0">
        <Icon type="ios-list-outline"></Icon>
        <span>模型方案</span>
      </p>
      <Alert type="warning" v-if="modelItemList.length === 0"
        >请先添加模型项或重新添加模型！</Alert
      >
      <Table
        :data="modelItemList"
        :columns="tableColumns2"
        :height="500"
        border
      ></Table>
      <div slot="footer">
        <Button type="text" @click="modelItemModal = false">关闭</Button>
      </div>
    </Modal>
    <!--删除提示框-->
    <Modal :mask-closable="false" v-model.trim="confirmDelModal" width="360">
      <p slot="header" style="color: #f60; text-align: center">
        <Icon type="information-circled"></Icon>
        <span>确认删除</span>
      </p>
      <div style="text-align: center">
        <p>删除后图标将无法恢复</p>
      </div>
      <div slot="footer">
        <Button
          type="error"
          size="large"
          long
          :loading="delLoading"
          @click="delModel([layoutModelInfo.pkid])"
          >删除</Button
        >
      </div>
    </Modal>
    <!--添加图标模型框-->
    <Modal :mask-closable="false" v-model="addModelModal" width="300">
      <p slot="header" style="color: #2d8cf0">
        <Icon type="information-circled"></Icon>
        <span>模型信息</span>
      </p>
      <Form
        ref="modelInfoForm"
        :model="layoutModelInfo"
        :rules="modelValidate"
        :label-width="80"
      >
        <FormItem label="模型名称" prop="pName">
          <Input
            v-model="layoutModelInfo.pName"
            placeholder="请输入模型名称"
          ></Input>
        </FormItem>
        <FormItem label="模型类型" prop="pType">
          <Select v-model="layoutModelInfo.pType" placeholder="请选择模型类型">
            <Option :value="1">设备</Option>
            <Option :value="2">人员</Option>
            <Option :value="3">座位</Option>
          </Select>
        </FormItem>
        <FormItem label="初始样式" prop="initStyle">
          <Input
            v-model="layoutModelInfo.initStyle"
            placeholder="请输入初始样式"
          ></Input>
        </FormItem>
        <FormItem label="是否默认" prop="isDefault">
          <i-switch
            v-model="layoutModelInfo.isDefault"
            :true-value="1"
            :false-value="0"
          >
            <span slot="open">是</span>
            <span slot="close">否</span>
          </i-switch>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button type="text" @click="addModelModal = false">关闭</Button>
        <Button type="primary" @click="commitInfo">保存</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
import DragableTable from "../../main-components/dragableTable.vue";

export default {
  components: {
    DragableTable,
  },
  data() {
    return {
      currentPage: 1, // 当前页
      pageSize: 50, // 页面显示条数
      dataTotal: 0, // 数据总数
      pageSizeOpts:[10,20,30,40,50,200],
      iconSearch: "", //搜索图标
      confirmDelModal: false, //隐藏，显示删除提示框
      modelItemModal: false,
      addModelModal: false,
      delLoading: false, //是否开启删除按钮的加载中状态
      tableLoading: false,
      layoutModelList: [{}],
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "初始样式",
          key: "initStyle",
          width: 240,
          render: (h, params) => {
            const row = params.row;
            return h(
              "div",
              {
                style: {
                  display: "flex",
                  alignItems: "center",
                },
              },
              [
                h("div", {
                  style: {
                    width: "40px",
                    height: "40px",
                    backgroundSize: "contain",
                    marginRight: "10px",
                  },
                  class: [row.initStyle],
                }),
                row.initStyle,
              ]
            );
          },
        },
        {
          title: "模型名称",
          key: "pName",
        },
        {
          title: "模型类型",
          align: "center",
          width: 120,
          render: (h, params) => {
            const row = params.row;
            const color =
              row.pType === 1 ? "blue" : row.pType === 2 ? "green" : "yellow";
            const text =
              row.pType === 1 ? "设备" : row.pType === 2 ? "人员" : "座位";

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
          title: "是否默认",
          align: "center",
          width: 120,
          render: (h, params) => {
            const row = params.row;
            const color = row.isDefault === 1 ? "blue" : "red";
            const text = row.isDefault === 1 ? "是" : "否";

            return h(
              "Tag",
              {
                props: {
                  type: "dot",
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
          align: "center",
          width: 230,
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            let row = params.row;
            return h("div", [
                  // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改图标",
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
                      //  display:this.$_has("M_IconMould_UpdateScheme")?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        this.layoutModelInfo = $.extend(true, {}, row);
                        this.addModelModal = true;
                      },
                    },
                  },'修改'),
              //   ]
              // ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "设为默认",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "primary",
                      icon: "checkmark-round",
                      size: "small",
                      // shape: "circle",
                      disabled: row.isDefault === 1,
                    },
                    style: {
                      margin: "0 2px",
                      // display:this.$_has("M_IconMould_default")?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        this.layoutModelInfo = $.extend(true, {}, row);
                        this.layoutModelInfo.isDefault = 1;
                        this.saveLayoutModel();
                      },
                    },
                  },'默认'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "查看方案",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "navicon-round",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      //  display:this.$_has("M_IconMould_QueryScheme")?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        this.modelItemList = row.controlSelectedElements;
                        this.modelItemList.forEach((item) => {
                          this.$set(item, "isEdit", false);
                        });
                        this.layoutModelInfo = $.extend(true, {}, row);
                        this.modelItemModal = true;
                      },
                    },
                  },'方案'),
                ]
              ),
          
              /*h('Tooltip', {
                                    props: {
                                        content: "删除图标",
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
                                            margin: '0 2px',
                                            display:this.$_has("M_IconMould_Del")?'inline-block':'none'
                                        },
                                        on: {
                                            click: () => {
                                                this.confirmDelModal = true;
                                                this.layoutModelInfo = $.extend(true, {}, row);
                                            }
                                        }
                                    }),
                                ])*/
            ]);
          },
        },
      ],
      selectedData: [],
      modelItemList: [],
      tableColumns2: [
        {
          title: "方案项名称",
          render: (h, params) => {
            const item = params.row.controlElement;
            return h(
              "div",
              {
                class: "ivu-table-cell",
              },
              [h("span", {}, item.eName)]
            );
          },
        },
        {
          title: "方案样式",
          align: "center",
          width: 240,
          render: (h, params) => {
            let row = params.row;
            const initStyle = this.layoutModelInfo.initStyle;
            return h(
              "div",
              {
                style: {
                  padding: "5px 0",
                  display: "flex",
                  alignItems: "center",
                },
              },
              [
                h("div", {
                  style: {
                    width: "50px",
                    height: "50px",
                    backgroundSize: "contain",
                    marginRight: "10px",
                  },
                  class: [initStyle + " " + row.eleValue],
                }),
                [
                  h(
                    "Input",
                    {
                      props: {
                        value: row.eleValue,
                      },
                      style: {
                        width: "140px",
                        display: row.isEdit ? "table" : "none",
                      },
                      on: {
                        "on-change": (e) => {
                          row.eleValue = e.target.value;
                          // this.modelItemList[row._index].eleValue = val;
                        },
                        "on-blur": () => {
                          row.isEdit = false;
                          this.modelItemInfo = $.extend(true, {}, row);
                          this.saveItemInfo();
                        },
                      },
                    },
                    [
                      h("Button", {
                        slot: "append",
                        props: {
                          icon: "checkmark-round",
                        },
                        on: {
                          click: () => {
                            row.isEdit = false;
                            this.modelItemInfo = $.extend(true, {}, row);
                            this.saveItemInfo();
                          },
                        },
                      }),
                    ]
                  ),
                  h(
                    "span",
                    {
                      style: {
                        display: !row.isEdit ? "inline-block" : "none",
                      },
                    },
                    row.eleValue
                  ),
                ],
              ]
            );
          },
        },
        {
          title: "操作",
          align: "center",
          width: 80,
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            const row = params.row;
            return h("div", [
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改图标",
              //       placement: "top",
              //     },
              //   },
              //   [
                  h("Button", {
                    props: {
                      type: "primary",
                      icon: "edit",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        row.isEdit = !row.isEdit;
                        // this.modelItemList[row._index].isEdit = true;
                      },
                    },
                  },'修改'),
              //   ]
              // ),
              /* h('Tooltip', {
                                    props: {
                                        content: "删除图标",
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
                                            }
                                        }
                                    }),
                                ]) */
            ]);
          },
        },
      ],
      layoutModelInfo: {
        pName: "",
        pType: "",
        initStyle: "",
        isDefault: 0,
      },
      modelItemInfo: {},
      modelValidate: {
        pName: [
          { required: true, trigger: "blur", message: "模型名称不能为空" },
          { trigger: "blur", validator: this.$misc.validateInput },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
        pType: [
          {
            required: true,
            type: "number",
            message: "请选择模型类型",
            trigger: "change",
          },
        ],
        initStyle: [
          { required: true, message: "初始样式不能为空", trigger: "blur" },
        ],
      },
    };
  },
  mounted() {
    this.getLayoutModelList();
  },
  methods: {
    getLayoutModelList() {
      this.$app
        .post("/layout/getLayoutPatternAll", {
          pageSize: this.pageSize,
          pageNo: this.currentPage,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.layoutModelList = res.data.data.records;
            this.dataTotal = res.data.data.total;
            this.selectedData = [];
            this.layoutModelList.forEach((item) => {
              if (item.isDefault == 1) {
                this.$set(item, "_disabled", true);
              }
            });
          } else {
            this.$Message.error("服务端执行出错！");
            //console.log(res.data.msg);
          }
          this.tableLoading = false;
        });
    },
    //删除提示
    delModel(ids) {
      if (!ids) {
        ids = [this.layoutModelInfo.pkid];
      }
      this.delLoading = true;
      this.$app
        .post("/layout/delLayoutPattern", { layoutModelIds: ids })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("删除成功");
            this.confirmDelModal = false;
            this.getLayoutModelList();
          } else {
            this.$Message.error(res.data.msg);
          }
          this.delLoading = false;
        });
    }, //删除取消
    cancel() {
      this.endSelectData = null;
      this.SelectedDatas = [];
      this.$refs.T1.selectAll(false);
    },
    // 选中删除
    confirmDel() {
      if (this.selectedData.length > 0) {
        let delIDs = [];
        $.each(this.selectedData, (index, item) => {
          delIDs.push(item.pkid);
        });

        this.delModel(delIDs);
      } else {
        this.$Message.warning("请选择需要删除项！");
      }
    },
    search(data, argumentObj) {
      //console.log(data, argumentObj);
      let res = data;
      let dataClone = data;
      for (let argu in argumentObj) {
        if (argumentObj[argu].length > 0) {
          res = dataClone.filter((d) => {
            return d[argu].indexOf(argumentObj[argu]) > -1;
          });
          dataClone = res;
        }
      }
      return res;
    },
    //搜索
    searchList() {
      this.layoutModelList = this.search(this.layoutModelList, {
        pName: this.iconSearch,
      });
    },
    //翻页
    changePage(page) {
      this.currentPage = page;
      this.getLayoutModelList();
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.getLayoutModelList();
      }
    },
    // 多选
    selectionChange(selection) {
      this.selectedData = selection;
    },
    openAddModal() {
      this.$refs["modelInfoForm"].resetFields();
      delete this.layoutModelInfo.pkid;
      delete this.layoutModelInfo.pNo;
      delete this.layoutModelInfo.sort;

      this.addModelModal = true;
    },
    //添加
    commitInfo() {
      this.$refs["modelInfoForm"].validate((valid) => {
        if (valid) {
          this.saveLayoutModel();
        }
      });
    },
    saveLayoutModel() {
      this.$app
        .post("/layout/saveLayoutPattern", this.layoutModelInfo)
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功！");
            this.addModelModal = false;
            this.getLayoutModelList();
          } else {
            this.$Message.error("服务端执行出错！");
            //console.log(res.data.msg);
          }
        });
    },
    saveItemInfo() {
      this.$app
        .post("/layout/saveControlSelectedEle", this.modelItemInfo)
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功！");
            // this.getLayoutModelList();
          } else {
            this.$Message.error("服务端执行出错！");
            //console.log(res.data.msg);
          }
        });
    },
  },
};
</script>
