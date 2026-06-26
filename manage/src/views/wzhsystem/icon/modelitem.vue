<template>
  <div>
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="24">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="openModal">添加</Button>
          </Row>
        </Col>
      </Row>
      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <Table
          ref="T1"
          :data="modelItemList"
          :columns="tableColumns"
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
                @on-cancel="cancel"
              >
                <Button type="error" :disabled="selectedData.length==0" icon="trash-a">删除</Button>
              </Poptip>
            </Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              维护布局元素的相关参数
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
        <!--删除提示框-->
        <Modal
          :mask-closable="false"
          v-model.trim="confirmDelModal"
          width="360"
        >
          <p slot="header" style="color: #f60; text-align: center">
            <Icon type="information-circled"></Icon>
            <span>确认删除</span>
          </p>
          <div style="text-align: center">
            <p>删除后模型项将无法恢复</p>
          </div>
          <div slot="footer">
            <Button
              type="error"
              size="large"
              long
              :loading="delLoading"
              @click="delModelItem([modelItemInfo.pkid])"
              >删除</Button
            >
          </div>
        </Modal>
      </Row>
    </Card>

    <!--添加图标模型框-->
    <Modal :mask-closable="false" v-model="addItemModal" width="300">
      <p slot="header" style="color: #2d8cf0">
        <Icon type="information-circled"></Icon>
        <span>模型项信息</span>
      </p>
      <Form
        ref="itemInfoForm"
        :model="modelItemInfo"
        :rules="itemValidate"
        :label-width="80"
      >
        <FormItem label="项名称" prop="eName">
          <Input
            v-model="modelItemInfo.eName"
            placeholder="请输入项名称"
          ></Input>
        </FormItem>
        <FormItem label="项编号" prop="eNo">
          <Input v-model="modelItemInfo.eNo" placeholder="请输入项编号"></Input>
        </FormItem>
        <FormItem label="项类型" prop="EType">
          <Select v-model="modelItemInfo.EType" placeholder="请选择项类型">
            <Option :value="1">设备</Option>
            <Option :value="2">人员</Option>
          </Select>
        </FormItem>
        <FormItem label="默认样式" prop="styleName">
          <Input
            v-model="modelItemInfo.styleName"
            placeholder="请输入默认样式"
          ></Input>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button type="text" @click="addItemModal = false">关闭</Button>
        <Button type="primary" @click="saveModelItem">保存</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
export default {
  data() {
    return {
      currentPage: 1, // 当前页
      pageSize: 50, // 页面显示条数
      dataTotal: 0, // 数据总数
      pageSizeOpts:[10,20,30,40,50,200],
      tableLoading: false,
      delLoading: false,
      confirmDelModal: false,
      addItemModal: false,
      modelItemList: [],
      selectedData: [],
      tableColumns: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "方案项名称",
          key: "eName",
        },
        {
          title: "项类型",
          align: "center",
          width: 120,
          render: (h, params) => {
            const row = params.row;
            const color =
              row.EType === 1 ? "blue" : row.EType === 2 ? "green" : "yellow";
            const text =
              row.EType === 1 ? "设备" : row.EType === 2 ? "人员" : "座位";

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
          title: "编号",
          key: "eNo",
          width: 120,
        },
        {
          title: "默认样式名",
          key: "styleName",
          width: 120,
        },
        {
          title: "操作",
          align: "center",
          width: 120,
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
                      type: "success",
                      icon: "edit",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      // display:this.$_has("M_LayoutScheme_Update")?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        this.modelItemInfo = $.extend(true, {}, row);
                        this.addItemModal = true;
                      },
                    },
                  },'修改'),
              //   ]
              // ),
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
                                            display:this.$_has("M_LayoutScheme_Del")?'inline-block':'none'
                                        },
                                        on: {
                                            click: () => {
                                                this.confirmDelModal = true;
                                                this.modelItemInfo = $.extend(true, {}, row);
                                            }
                                        }
                                    }),
                                ])*/
            ]);
          },
        },
      ],
      modelItemInfo: {},
      itemValidate: {
        eName: [
          { required: true, trigger: "blur", message: "项名称不能为空" },
          { trigger: "blur", validator: this.$misc.validateInput },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
        eNo: [{ required: true, message: "项编号不能为空", trigger: "blur" }],
        EType: [
          {
            required: true,
            type: "number",
            message: "请选择项类型",
            trigger: "change",
          },
        ],
        styleName: [
          { required: true, message: "默认样式不能为空", trigger: "blur" },
        ],
      },
    };
  },
  mounted() {
    this.getTableData();
  },
  methods: {
    getTableData() {
      this.tableLoading = true;
      this.$app
        .post("/layout/getControlElementAll", {
          pageSize: this.pageSize,
          pageNo: this.currentPage,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.modelItemList = res.data.data.records;
            this.dataTotal = res.data.data.total;
            this.selectedData = [];
          }
          this.tableLoading = false;
        });
    },
    //删除提示
    delModelItem(ids) {
      if (!ids) {
        ids = [this.modelItemInfo.pkid];
      }
      this.delLoading = true;
      this.$app
        .post("/layout/delControlElement", { controlElementIds: ids })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("删除成功！");
            this.confirmDelModal = false;
            this.getTableData();
          } else {
            this.$Message.error("服务端执行出错！");
            //console.log(res.data.msg);
          }
          this.delLoading = false;
        });
    },
    // 取消删除
    cancel() {
      this.selectedData = null;
      this.$refs.T1.selectAll(false);
    },
    // 选中删除
    confirmDel() {
      if (this.selectedData.length > 0) {
        let delIDs = [];
        $.each(this.selectedData, (index, item) => {
          delIDs.push(item.pkid);
        });

        this.delModelItem(delIDs);
      } else {
        this.$Message.warning("请选择需要删除项！");
      }
    },
    //翻页
    changePage(page) {
      this.currentPage = page;
      this.getTableData();
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.getTableData();
      }
    },
    selectionChange(selection) {
      this.selectedData = selection;
    },
    openModal() {
      this.$refs["itemInfoForm"].resetFields();
      delete this.modelItemInfo.pkid;
      delete this.modelItemInfo.sourceType;
      delete this.modelItemInfo.sort;

      this.addItemModal = true;
    },
    // 提交表单
    saveModelItem() {
      this.$refs["itemInfoForm"].validate((valid) => {
        if (valid) {
          this.$app
            .post("/layout/saveControlElement", this.modelItemInfo)
            .then((res) => {
              if (res.data.code == 0) {
                this.$Message.success("保存成功！");
                this.addItemModal = false;
                this.getTableData();
              } else {
                this.$Message.error("服务端执行出错！");
                //console.log(res.data.msg);
              }
            });
        }
      });
    },
  },
};
</script>

<style scoped>
</style>
