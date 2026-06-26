<template>
  <div>
    <Card shadow="">
      <Row slot="title"
           class="mainHeader">
        <Col span="6">
          <Row type="flex"
              justify="start"
              class="mainHeaderL">
              <Button type="primary" icon="plus" @click="addTenant">添加租户</Button>
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex"
              justify="end"
              class="mainHeaderR">
            <template>
              <Input v-model.trim="tenantName"
                    placeholder="请输入租户名称查询"
                    @on-change="inputSearchList"
                    clearable
                    style="width: 200px" />
            </template>
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center"
           align="middle"
           class="advanced-router">
        <Table ref="T1"
               :data="tableData1"
               :columns="tableColumns1"
               stripe
               @on-selection-change="changeChose"
               ></Table>

        <!--底部功能栏-->
        <Row class="mainFooter"
             type="flex"
             align="middle"
             justify="center">
          <Col span="7">
            <Poptip confirm
                    title="是否删除所选租户？"
                    @on-ok="ok()"
                    @on-cancel="cancel()"
                    placement="top-start">
              <Button type="error"
                      :disabled="this.endSelectData.length==0"
                      class="meetingListDelete"
                      icon="trash-a">删除</Button>
            </Poptip>
          </Col>
          <Col span="7">
          <Row type="flex"
               justify="center"
               class="mainFooterC">
            <!-- 文字描述 -->

          </Row>
          </Col>
          <Col span="10">
          <Row type="flex"
               justify="end"
               class="mainFooterR">
            <Page :total="dataTotal"
                  :page-size="pageSize"
                  :current="currentPage"
                  @on-change="changePage"
                  show-sizer
                  @on-page-size-change="changePageSize"
                  :page-size-opts="pageSizeOpts"></Page>
          </Row>
          </Col>
        </Row>
      </Row>

      <Modal
          v-model="tenantMode"
          title="添加租户"
          :mask-closable="false"
          class="editTaskMode"
          width="400">
        <div class="modal-content">
          <Form ref="formItem"
                :label-width="100"
                :rules="stepRules"
                :model="step">
            <FormItem label="租户名称："
                      prop="name">
                      <Input type="text" placeholder="请输入租户名称" v-model="step.name"></Input>
            </FormItem>

          </Form>
        </div>
        <div slot="footer">
          <Button type="text" @click="tenantMode = false">取消</Button>
          <Button type="primary" @click="tenantConfirm">确定</Button>
        </div>
      </Modal>
    </Card>
  </div>
</template>
<script>
export default {
  components: {

  },
  computed: {

  },
  data () {
    return {
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      tenantName: "",
      endSelectData:[],
      tableData1: [],

      tableColumns1: [
        {
          type: 'selection',
          width: 60,
          align: 'center'
        },
        {
          title: "租户名称",
          key: "name",
          minWidth: 200,
        },
        {
          title: "创建时间",
          key: "createTime",
          minWidth: 100,
        },
        {
          title: "操作时间",
          key: "updateTime",
          minWidth: 120,
        },
        {
          title: "操作",
          key: "action",
          width: 220,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div",
              [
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
                      this.$refs.formItem.resetFields();
                      this.step.name = params.row.name;
                      this.step.id = params.row.pkid;
                      this.tenantMode = true;
                    }
                  },
                },"修改"),
                h("Button", {
                  props: {
                    type: "warning",
                    icon: "android-arrow-up",
                    size: "small",
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {
                      this.$router.push({
                        name:"tenantConfig",
                        query: {id: params.row.pkid, type:"tenant"},
                      })
                    }
                  },
                },"配置"),
              ]);
          },
        },
      ],

      tenantMode:false,
      step:{
        name:"",
        id:"",
      },
      stepRules: {
        name: [
          { required: true, message: "请输入租户名称", trigger: "blur" },
          { type: "string", max: 50, message: "最多50字", trigger: "blur" },
        ],
      },

    };
  },
  mounted () {
    this.dataList();
  },
  created () {

  },
  methods: {
    // 保存租户
    tenantConfirm(){
      this.$refs["formItem"].validate((valid) => {
        if (valid) {
          this.$app
          .post("/tenant/save", this.step)
          .then(res => {
            if (res.data.code == 0) {
              this.$Message.success("添加成功");
              this.tenantMode = false;
              this.dataList();
            } else{
              this.$Message.warning(res.data.msg);
            }
          });
        }
      })
    },
    // 点击添加租户
    addTenant(){
      this.tenantMode = true;
      this.step = {
        name:"",
        id:"",
      }
      this.$refs.formItem.resetFields();
    },
    changeChose(data){
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
    //选择删除任务子节点
    ok (index) {
      let delIds = [];

      if (this.endSelectData == null || this.endSelectData.length == 0) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
      for (let i = 0; i < this.endSelectData.length; i++) {
        delIds.push(this.endSelectData[i].pkid)
      }
      if (delIds.length > 0) {
        this.$app
          .post("/tenant/delete", { ids: delIds })
          .then(res => {
            if (res.data.code == 0) {
              let tenantId = localStorage.getItem("tenantId");
              if (delIds.indexOf(tenantId) != -1) {
                localStorage.setItem("tenantId","");
              }
              this.$Message.success("删除成功");
              this.dataList();
            } else{
              this.$Message.warning(res.data.msg);
            }
          });

      } else {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
    },
    //删除取消任务子节点
    cancel () {
      this.taskData[index].endSelectData = [];
      this.dataList();
    },
    dataList () {
      this.$app
        .post("/tenant/page", {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          tenantName: this.tenantName,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.dataTotal = res.data.data.total;
            res.data.data.records.map((item)=>{
              item._checked = false;
              if (item.pkid == 1) {
                item._disabled = true;
              }
            })
            this.tableData1 = res.data.data.records;
          }
        });
    },
    // 选择会议状态
    changeStatus(){
      this.currentPage = 1;
      // 获取会议列表数据
      this.dataList();
    },
    // 根据会议名查询
    inputSearchList(){
      this.currentPage = 1;
      this.$misc.debounce(this.dataList);
    },
    //搜索
    searchList () {
      this.currentPage = 1;
      // 获取会议列表数据
      this.dataList();
    },
    //翻页
    changePage (page) {
      this.currentPage = page;
      // 获取会议列表数据
      this.dataList();
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.dataList();
      }
    },
  },
};
</script>
<style lang="less" scoped>

.addressBox {
  :global(.ivu-icon) {
    line-height: 23px;
    text-align: center;
  }
  :global(.dropdownIcon) {
    width: 24px;
    height: 24px;
    border-radius: 100%;
    line-height: 20px;
    :global(.ivu-icon) {
      line-height: 16px;
      text-align: center;
    }
  }
  :global(.dropdownIcon2) {
    :global(button) {
      width: 85px;
      margin: 2px 0 !important;
    }
  }
}
.meetingListDelete{
  :global(.ivu-icon) {
    line-height: 16px !important;
  }
}
.mainHeaderR {
  :globle(div) {
    width: 200px;
  }
}
.mainHeaderL {
  .promitText {
    margin-left: 10px;
  }
  .goAuidtList {
    line-height: 22px;
  }
}
</style>
