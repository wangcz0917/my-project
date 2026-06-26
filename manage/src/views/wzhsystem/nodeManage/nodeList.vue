<template>
  <div>
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start">
            <Button type="primary" @click="internalNodeInfoModal = true;">添加终端</Button>
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">

            <Select
              v-model.trim="selectStatus"
              style="width: 200px"
              @on-change="selectChange"
              placeholder="请选择授权状态"
            >
              <Option value="-1">全部</Option>
              <Option value="1">已授权</Option>
              <Option value="0">未授权</Option>
            </Select>
            <Select
              v-model.trim="nodeType"
              style="width: 200px"
              @on-change="nodeTypeChange"
              placeholder="请选择终端类型"
              clearable
            >
              <Option v-for="item in nodeTypeList" :key="item.id" :value="item.id">{{ item.name }}</Option>
            </Select>
            <Input
              v-model.trim="fileFormatSearch"
              placeholder="请終端IP或MAC地址"
              style="width: 200px"
              @on-change="searchList"
              clearable
            />
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <!-- <DragableTable v-model.trim="tableData1" :columns-list="tableColumns1"></DragableTable> -->
        <Table
          ref="T1"
          :data="tableData1"
          :columns="tableColumns1"
          @on-selection-change="changeChose"
          @on-select-all="selectAll"
          @on-select="getTableChosedValue"
          stripe
        ></Table>

        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                placement="top-start"
                title="是否删除所选终端？"
                @on-ok="ok"
                @on-cancel="cancel"
              >
                <Button type="error"  :disabled="endSelectData.length==0" icon="trash-a">删除</Button>
              </Poptip>
            </Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
            </Row>
          </Col>
          <Col span="7">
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

      <Modal
        v-model="tenantModal"
        title="租户列表"
        @on-ok="tenantModal = false"
        @on-cancel="tenantModal = false"
        width="800"
        >
        <!--搜索-->
        <div style="margin-bottom: 15px;">
          <Select
            v-model.trim="nodeSelectStatus"
            style="width: 200px"
            @on-change="nodeSelectChange"
            placeholder="请选择授权状态"
          >
            <Option value="-1">全部</Option>
            <Option value="1">已授权</Option>
            <Option value="0">未授权</Option>
          </Select>
          <Input
            v-model.trim="tenantSearch"
            placeholder="请输入租户名称"
            clearable
            style="width: 250px"
            @on-change="searchTenantList"
          />
        </div>
        <Table
          stripe
          border
          :columns="tableColumns"
          :data="tenantListData"
          :loading="loading"
        ></Table>
        <div style="margin: 10px 10px 0; overflow: hidden">
          <div style="float: right">
            <Page
              :total="tenantDataTotal"
              :current="pageNo"
              :pageSize="tenantPageSize"
              @on-change="changeTenantPage"
            ></Page>
          </div>
        </div>
        <div slot="footer"></div>
      </Modal>


      <Modal v-model="delModal" width="360">
        <p slot="header" style="color:#f60;text-align:center">
            <Icon type="information-circled"></Icon>
            <span>删除确认</span>
        </p>
        <div style="text-align:center">
            <p>终端删除后，需重新进行授权</p>
            <p>是否继续删除？</p>
        </div>
        <div slot="footer">
            <Button type="error" size="large" long  @click="delNode">删除</Button>
        </div>
      </Modal>

      <NodeInfoModal
        ref="nodeInfoModal"
        :internalNodeInfoModal="internalNodeInfoModal"
        @closeNodeInfo="closeNodeInfo"
        :nodeIconList="[]"
        :chairIconList="[]"
        @addOrUpdateNode="addOrUpdateNode"
        :isRoomNode="false"
        :nodeTypeList="nodeTypeList">
      </NodeInfoModal>
    </Card>
  </div>
</template>
<script>
import NodeInfoModal from "../control/component/NodeInfoModal.vue"
export default {
  components:{
    NodeInfoModal
  },
  data() {
    return {
      nodeTypeList:[],              // 终端类型
      internalNodeInfoModal:false,  // 修改终端信息弹框
      nodeSelectStatus:"-1",// 终端授权筛选条件
      tenantModal:false,    // 租户列表弹框
      pageNo:1,             // 租户页数
      tenantPageSize:5,     // 租户每页条数
      tenantDataTotal:0,    // 租户总条数
      loading:false,        // 租户loading
      tenantListData:[],    // 租户数据
      tenantSearch:"",      // 租户搜索名称
      permitStatus:0,       // 终端授权状态
      nodeId:"",            // 终端授权id
      tableColumns:[
        {
          title: "租户名称",
          key: "name",
          align: "center",
        },
        {
          title: "修改时间",
          key: "updateTime",
          align: "center",
        },
        {
          title: "操作",
          key: "action",
          width: 160,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h('i-switch', {
							props: {
								size: 'large',
								value: params.row.tenantNode.permitStatus
							},
							scopedSlots: {
								open: () => h('span', '已授权'),
								close: () => h('span', '未授权')
							},
              style: {
                margin: "0 2px",
              },
              on: {
                "on-change": (value) => {
                  let permitStatus = value==true?1:0;
                  this.changeStatus(permitStatus,this.nodeId);
                },
              },
						})
          },
        },
      ],      // 租户表格
      delId:"",       // 操作所选删除id
      delModal:false,
      iconSearch: "", //搜索图标
      dataTotal: 0,
      currentPage: 1,
      fileFormatSearch: "",
      selectStatus:'-1',
      nodeType:"",      // 终端类型
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      SelectedDatas: null,
      endSelectData: [],
      tableData1: [],
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "終端IP",
          key: "nodeIp",
        },
        {
          title: "mac地址",
          key: "mac",
        },
        {
          title: "終端类型",
          key: "nodeTypeText",
        },
        {
          title: "操作系统",
          key: "systemTypeText",
        },
        {
          title: "所属会议室",
          key: "roomNames",
          width:250,
          render: (h, params)=>{
            return h('div', [
              h('Tooltip', {
                props: {
                  transfer: true,
                  content: params.row.roomNames? params.row.roomNames.join(","):"",
                  placement: "top",
                }
              }, 
              [
                h('span', {
                  style: {
                    display: 'block',
                    overflow: 'hidden',
                    textOverflow: 'ellipsis',
                    whiteSpace: 'nowrap',
                    'max-width': '230px',
                  }
                }, params.row.roomNames? params.row.roomNames.join(","):"")
              ])
            ]);
          }
        },
        {
          title: "授权状态",
          width:110,
          render: (h, params) => {

            return h('i-switch', {
							props: {
								size: 'large',
								value: params.row.permitStatus,
                disabled: !params.row.needPermit,
							},
							scopedSlots: {
								open: () => h('span', '已授权'),
								close: () => h('span', '未授权')
							},
              style: {
                margin: "0 2px",
              },
              on: {
                "on-change": (value) => {
                  let status = value==true?1:0;
                  let id = params.row.id;
                  this.changeStatus(status,id);
                },
              },
						})
          },
        },
        {
          title: "操作",
          width: 280,
          key: "action",
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
						return h("div", [
              // [
              //   h("Button", {
              //     props: {
              //       type: "primary",
              //       icon: "toggle-filled",
              //       size: "small",
              //     },
              //     style: {
              //       margin: "0 2px",
              //     },
              //     on: {
              //       click: () => {
              //         // 终端授权状态
              //         this.permitStatus = params.row.permitStatus;
              //         // 终端id
              //         this.nodeId = params.row.id;
              //         this.tenantModal = true;
              //         this.getTenantList();
              //       },
              //     },
              //   },'授权'),
              // ],
              [
                h("Button", {
                  props: {
                    type: "success",
                    icon: "edit",
                    size: "small",
                    disabled: !params.row.permitStatus,
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {
                      this.getNodeInfo(params.row.id,true);
                    },
                  },
                },'修改'),
              ],
              // [
              //   h("Button", {
              //     props: {
              //       type: "error",
              //       icon: "trash-a",
              //       size: "small",
              //     },
              //     style: {
              //       margin: "0 2px",
              //     },
              //     on: {
              //       click: () => {
              //         this.delModal = true;
              //         this.delId = params.row.id;
              //       },
              //     },
              //   },'删除'),
              // ],
            ]);
          },
        },
      ],
    };
  },
  methods: {
    // 获取终端类型
    getNodeTypeList(){
      this.$app
        .post("/node/typeList?a=" + Math.random(), {})
        .then((response) => {
          if (response.data.code == 0) {
            this.nodeTypeList = response.data.data;

            this.dataList();
          } else {
          }
        });
    },
    // 发送终端取消授权状态
    sendNodeCancelAuth(data,nodeIds){
      const clientType = this.$store.state.app.enums.clientType;
      data.isRefresh = true;
      this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
        "nodeCancelAuth",
        data,
        [
          {
            rooms: null,
            meetings: null,
            nodes: nodeIds,
            users: null,
            clients: null,
            type: "Allow"
          },
        ],
      );
    },
    // 发送终端授权状态
    sendNodeAuth(data,nodeIds){
      const clientType = this.$store.state.app.enums.clientType;
      
      this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
        "nodeAuth",
        data,
        [
          {
            rooms: null,
            meetings: null,
            nodes: nodeIds,
            users: null,
            clients: null,
            type: "Allow"
          },
        ],
      );

    },
    // 获取终端信息
    getNodeInfo(nodeID, isAuthorize,params) {
      this.$refs.nodeInfoModal.getNodeInfo(nodeID, isAuthorize,params);
    },
    addOrUpdateNode(nodeId) {
      let data = { nodeIds: [nodeId]};
      this.sendNodeAuth(data,[nodeId])
      this.dataList();
      this.internalNodeInfoModal = false;
    },
    // 关闭终端信息弹框
    closeNodeInfo() {
      this.internalNodeInfoModal = false;
    },
    // 租户进行搜索
    searchTenantList(){
      this.currentPage = 1;
      this.getTenantList();
    },
    // 终端筛选授权状态
    nodeSelectChange(){
      this.currentPage = 1;
      this.getTenantList();
    },
    getTenantList(){
      this.loading = true;
      this.$app
        .post("/node/tenant/permitList", {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          search:this.tenantSearch,
          nodeId:this.nodeId,
          searchStatus:this.nodeSelectStatus,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.tenantDataTotal = res.data.data.total;
            this.tenantListData = res.data.data.records;
          } else{
            this.tenantDataTotal = 0;
            this.tenantListData = [];
            this.$Message.error(res.data.msg);
          }
          this.loading = false;
        });
    },
    changeTenantPage(val){
      this.currentPage = val;
      this.getTenantList();
    },
    dataList() {
      this.$app
        .post("/node/page", {
          pageNum: this.currentPage,
          pageSize: this.pageSize,
          search:this.fileFormatSearch,
          permitStatus:this.selectStatus,
          nodeType:this.nodeType,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.endSelectData = [];
            this.SelectedDatas = null;
            this.dataTotal = res.data.data.total;

            res.data.data.records.map((item)=>{
              let nodeInfo = this.nodeTypeList.find(list => list.id == item.nodeType);
              item.needPermit = nodeInfo.needPermit;
            })

            this.tableData1 = res.data.data.records;
          } else{
            this.$Message.error(res.data.msg);
          }
        });
    },
    //修改终端启用状态
    changeStatus(status,id){
      this.$store.commit('changeShowLoading', { status: true, text: "加载中" });
      let tenantId = localStorage.getItem("tenantId");
      this.$app
        .post("/node/updatePermit", {
          nodeId: id,
          tenantId: tenantId,
          permitStatus:status
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("修改成功");

            let data = { nodeIds: [id]};
            if (status) {
              this.sendNodeAuth(data,[id]);
            } else{
              this.sendNodeCancelAuth(data,[id]);
            }
          } else{
            // this.getTenantList();

            this.$Message.error({
              content: res.data.msg,
              duration: 3
            });
          }
          this.dataList();
          this.$store.commit('changeShowLoading', { status: false, text: "" });
        });
    },
    // 操作中点击删除终端
    delNode(){
      this.ok(this.delId);
    },
    //选择删除
    ok(id) {
      let delIds = [];
      if (id) {
        delIds = [id];
      } else{
        if (this.endSelectData == null || this.endSelectData.length == 0) {
          this.$Message.warning("请选择需要删除项！");
          return;
        }

        for (let i = 0; i < this.endSelectData.length; i++) {
          delIds.push(this.endSelectData[i].id)
        }
      }
      if (delIds) {
        this.$app
          .post("/node/delete", {
            nodeIds: delIds,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.$Message.success("删除成功");
              this.dataList();
            } else {
              this.$Message.error({
                content: res.data.msg,
                duration: 3,
              });
            }

            if (id) {
              this.delModal = false;
            }
          });
      }
    },
    //删除取消
    cancel() {
      this.endSelectData = [];
      this.SelectedDatas = null;
      this.$refs.T1.selectAll(false);
    },
    //搜索
    searchList() {
      this.currentPage = 1;
      this.$misc.debounce(this.dataList);
    },
    //筛选授权状态
    selectChange(){
      this.dataList();
    },
    // 筛选终端类型
    nodeTypeChange(){
      if (this.nodeType === undefined) {
        this.nodeType = "";
      }
      this.dataList();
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
  },
  mounted() {
    this.getNodeTypeList();
  },
};
</script>

<style lang="less" scoped>
  /deep/.ivu-switch-large{
    width: 70px;
  }
  /deep/.ivu-switch-large.ivu-switch-checked:after{
    left: 47px;
  }

  /deep/.ivu-tooltip-inner{
    word-break: break-all;
    white-space: normal;
  }
</style>
