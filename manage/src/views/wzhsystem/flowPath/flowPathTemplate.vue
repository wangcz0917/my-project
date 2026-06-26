<template>
  <div class="file-list">
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addFlowPath">添加</Button>
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">
            
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <Table :data="tableData1" @on-selection-change="selectionChange" :columns="tableColumns1" stripe></Table>
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                placement="top-start"
                title="是否删除所选模板？"
                @on-ok="delWorkflow"
                @on-cancel="cancel"
              >
                <Button :loading="loading" type="error" :disabled="endSelectData.length==0" icon="trash-a">删除</Button>
              </Poptip>
            </Row>
          </Col>
          <Col span="7">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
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
    </Card>

    <Modal
      :mask-closable="false"
      v-model.trim="flowPathMode"
      :width="450"
    >
      <p slot="header" style="color: #2d8cf0">
        <Icon type="information-circled"></Icon>
        <span>{{ workfTitle }}</span>
      </p>

        <Form :model="step" :label-width="95" :rules="stepValidate" ref="step">
          <FormItem label="工作流名称：" prop="workflowName">
            <Input v-model.trim="step.workflowName" placeholder="请输入工作流名称"></Input>
          </FormItem>
          <FormItem label="工作流类型：" prop="workflowType">
            <Select v-model="step.workflowType">
              <Option v-for="item in workflowTypeList" :value="item.id" :key="item.id">{{ item.label }}</Option>
            </Select>
          </FormItem>
          <FormItem label="审批密级：" prop="workflowNodeEncryptLevel" v-if="$misc.getSecrecySystem() && step.workflowType == 0">
            <CheckboxGroup v-model="workflowNodeEncryptLevel">
              <Checkbox 
                v-for="item,index in encryptLevelList" 
                :key="index" 
                :label="item.optionValue + ''">
                {{ item.optionName }}
              </Checkbox>
            </CheckboxGroup>
          </FormItem>
          <!-- <FormItem label="工作流状态：" prop="workflowStatus">
            <Select v-model="step.workflowStatus">
              <Option v-for="item in statusList" :value="item.id" :key="item.id">{{ item.label }}</Option>
            </Select>
          </FormItem>
          <FormItem label="是否为工作流模板：" prop="isWorkflowTemplate">
            <RadioGroup v-model.trim="isWorkflowTemplate">
              <Radio :label="1">是</Radio>
              <Radio :label="0">否</Radio>
            </RadioGroup>
          </FormItem> -->
        </Form>
      
      <div slot="footer">
        <Button type="text" @click="flowPathMode = false">关闭</Button>
        <Button type="primary" :loading="addLoading" @click="addConfirm">确定</Button>
      </div>
    </Modal>
  </div>
</template>
<script>

export default {
  components: {
  },
  data() {
    return {
      workfTitle:"新增流程",
      encryptLevelList:[],
      workflowTypeList:[
        {
          id:0,
          label:"会议流程"
        },
        // {
        //   id:1,
        //   label:"会议纪要流程"
        // },
        {
          id:2,
          label:"议题任务流程"
        },
        {
          id:3,
          label:"议题审核流程"
        },
        
      ],
      statusList:[
        {
          id:0,
          label:"未开始"
        },
        {
          id:1,
          label:"进行中"
        },
        {
          id:2,
          label:"已结束"
        },
        {
          id:3,
          label:"已终止"
        },
      ],
      flowPathMode:false,
      loading:false,
      addLoading:false,
      endSelectData:[],
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      workflowNodeEncryptLevel:[],
      step:{
        workflowName:"",
        workflowType:0,
        workflowStatus:0,
        isWorkflowTemplate:true,
        workflowNodeEncryptLevel:"",
      },
      isWorkflowTemplate:1,
      tableData1: [],
      tableColumns1: [
        {
          type: 'selection',
          width: 60,
          align: 'center'
        },
        {
          title: "流程名称",
          key: "workflowName",
          sortable: false,
        },
        {
          title: "流程类型",
          key: "size",
          render: (h, params) => {
            const row = params.row;
            let str = "";
            switch(row.workflowType){
              case 0:
                str = "会议流程"
              break;
              case 1:
                str = "会议纪要流程"
              break;
              case 2:
                str = "议题任务流程"
              break;
              case 3:
                str = "议题审核流程"
              break;
            }
            return h("div", str);
            
          }
        },
        
        {
          title: "操作时间",
          key: "updateTime",
          sortable: false
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {

            return h("div", [
              h("Button", {
                class: {
                  addressBox: true
                },
                props: {
                  type: "success",
                  icon: "edit",
                  size: "small",
                },
                style: {
                  margin: "0 2px"
                },
                on: {
                  click: () => {
                    this.modifyFlowPath(params.row)
                  }
                }
              },'修改'),

              h("Button", {
                class: {
                  addressBox: true
                },
                props: {
                  type: "info",
                  icon: "ios-compose-outline",
                  size: "small",
                },
                style: {
                  margin: "0 2px"
                },
                on: {
                  click: () => {
                    this.$router.push({
                      name: "editProcessNodes",
                      query:{
                        id: params.row.pkid,
                        isMeeting: params.row.workflowType == 0 ? 1 : params.row.workflowType,
                        workflowNodeEncryptLevel: this.$misc.getSecrecySystem()? params.row.workflowNodeEncryptLevel: "",
                      } 
                    });
                  }
                }
              },'编辑节点'),
            ])  
          }
        }
      ],
      stepValidate: {
        workflowName: [
          { required: true, trigger: 'blur', message: '请输入工作流名称' },
          {trigger: "blur", validator: this.$misc.validateEmoji},
          { type: 'string', max: 30, message: '最多30字', trigger: 'blur' }
        ],
      },
    };
  },
  computed: {
    
  },
  watch: {
   
  },
  methods: {
    addConfirm(){
      this.$refs['step'].validate((valid) => {
        if (valid) {
          if (this.step.workflowType == 0 && this.workflowNodeEncryptLevel.length == 1) {
            this.$Message.error("审批密级最少选择两个！");
            return
          }
          this.addLoading = true;
          this.step.isWorkflowTemplate = this.isWorkflowTemplate == 1;
          this.step.workflowNodeEncryptLevel = this.workflowNodeEncryptLevel.join(",");
          if (this.step.workflowId) {
            this.$app
              .post("/workflow/modifyWorkflow", this.step)
              .then(res => {
                if (res.data.code == 0) {
                  this.endSelectData = [];
                  this.dataTotal = res.data.data.total;
                  this.tableData1 = res.data.data.records;
                  this.flowPathMode = false;
                  this.$Message.success("修改成功");
                  this.dataList();
                } else{
                  this.$Message.warning(res.data.msg);
                }
                // 防止弹框未关闭时还可以点击按钮
                setTimeout(() => {
                  this.addLoading = false;
                }, 200);
              });
          } else{
            this.$app
              .post("/workflow/addWorkflow", this.step)
              .then(res => {
                if (res.data.code == 0) {
                  this.endSelectData = [];
                  this.dataTotal = res.data.data.total;
                  this.tableData1 = res.data.data.records;
                  this.flowPathMode = false;
                  this.$Message.success("新增成功");
                  this.changePage(1);
                } else{
                  this.$Message.warning(res.data.msg);
                }
                setTimeout(() => {
                  this.addLoading = false;
                }, 200);
              });
          }
        }
      })
    },
    dataList() {
      this.$app
        .post("/workflow/getWorkflowModelList", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
        })
        .then(res => {
          if (res.data.code == 0) {
            this.endSelectData = [];
            this.dataTotal = res.data.data.total;
            this.tableData1 = res.data.data.records;
          }
        });
    },
    // 点击修改
    modifyFlowPath(data){
      this.$refs["step"].resetFields();
      this.step = {
        workflowName: data.workflowName,
        workflowType: data.workflowType,
        workflowStatus: data.workflowStatus,
        isWorkflowTemplate: data.isWorkflowTemplate,
        workflowId: data.pkid,
        workflowNodeEncryptLevel: data.workflowNodeEncryptLevel,
      }
      
      this.workflowNodeEncryptLevel = this.step.workflowNodeEncryptLevel? this.step.workflowNodeEncryptLevel.split(","): [];
      this.isWorkflowTemplate = data.isWorkflowTemplate? 1: 0
      this.workfTitle = "修改流程";
      this.flowPathMode = true;
    },
    //选择删除
    delWorkflow() {
      this.loading = true;

      if (this.endSelectData.length > 0) {
        let delIDs = [];
        $.each(this.endSelectData, (index, item) => {
          delIDs.push(item.pkid);
        });

        // 删除流程模板
        this.$app
          .post("/workflow/deleteAllWorkflow", {
            workflowIds: delIDs
          })
          .then(res => {
            if (res.data.code == 0) {
              this.endSelectData = [];
              this.$Message.success("删除成功");
              this.changePage(1);
            } else {
              this.$Message.error(res.data.msg);
            }
            this.loading = false;
          });
      } else {
        this.loading = false;
        this.$Message.warning("请选择需要删除项！");
      }
      
    },
    //删除取消
    cancel() {
      this.endSelectData = [];
    },
    selectionChange(selection) {
      this.endSelectData = selection;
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
    //添加
    addFlowPath() {
      this.step = {
        workflowName:"",
        workflowType:0,
        workflowStatus:0,
        isWorkflowTemplate:true,
      },
      this.isWorkflowTemplate = 1;
      this.$refs["step"].resetFields();
      this.workfTitle = "新增流程";
      this.flowPathMode = true;
    },
  },

  created() {
    },
  mounted() {
    this.encryptLevelList=JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelList))
    this.dataList();
  }
};
</script>
<style lang="less">

</style>
