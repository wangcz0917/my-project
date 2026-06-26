<style lang="less" scoped>

</style>

<template>
  <div>
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addRelease">添加</Button>
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">
            <!--搜索-->
            <Input
              v-model.trim="title"
              placeholder="请输入信息标题"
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

        <!-- <DragableTable
          v-model="tableData1"
          :columns-list="tableColumns1"
          @on-selection-change="changeChose"
          @on-end="handleOnend"
        >
        </DragableTable> -->

        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                placement="top-start"
                title="是否删除所选信息？"
                @on-ok="ok"
                @on-cancel="cancel"
              >
                <Button type="error" :disabled="endSelectData.length==0" icon="trash-a">删除</Button>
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
                :current="pageNo"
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
  </div>
</template>
<script>
//信息发布状态
const informationState = {
  //停止
  stop:1,
  //发布
  publish:2
};
import DragableTable from "@/components/dragable-table/dragable-table";
export default {
  votelist: this,
  components: {
    DragableTable
  },
  computed: {

  },
  data() {
    return{
      title:"",    // 搜索
      dataTotal: 0,
      pageNo: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      endSelectData:[],
      tableData1:[],

      stateObj:informationState.publish,
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "标题",
          minWidth: 550,
          key: "title",
          render: (h, params) => {

            let title = params.row.title

            return h(
              "Tag",
              {
                style: {
                  cursor: "default",
                },
              },
              title
            );
          },
        },
        {
          title: "类型",
          width: 80,
          key: "title",
          render: (h, params) => {

            let type = params.row.type;
            let typeText = "";
            switch (type) {
              case 1:
                typeText = "文案";
                break;

              case 2:
                typeText = "图片";
                break;

              case 3:
                typeText = "视频";
                break;
            
              default:
                break;
            }

            return h(
              "span",
              typeText
            );
          },
        },
        {
          title: "状态",
          key: "state",
          align: "center",
          minWidth: 120,
          render: (h, params) => {
            const that = this;
            const row = params.row;
            let color;
            let text;
            switch (row.state) {
              case informationState.publish:
                color = "#2d8cf0";
                text = "发布";
                break;
              case informationState.stop:
                color = "#f90";
                text = "停止";
                break;
              default:
                color = "#abbac3";
                text = "其他";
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
          title: "创建时间",
          key: "createTime",
          minWidth: 150,
          sortable: false,
        },
        {
          title: "修改时间",
          key: "updateTime",
          minWidth: 150,
          sortable: false,
        },
        {
          title: "修改人",
          minWidth: 120,
          key: "updaterUserName",
        },
        {
          title: "操作",
          key: "action",
          width: 240,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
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
                      this.$router.push({
                        name: 'editRelease',
                        query: {
                          pkid: params.row.pkid
                        }
                      });
                    },
                  },
                },'修改'),
              ],
              [
                h("Button", {
                  props: {
                    type: "primary",
                    icon: "navigate",
                    size: "small",
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {

                      this.updateState(params.row.pkid, informationState.publish);
                    },
                  },
                },'发布'),
              ],
              [
                h("Button", {
                  props: {
                    type: "warning",
                    icon: "arrow-graph-down-right",
                    size: "small",
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {
                      this.updateState(params.row.pkid, informationState.stop);
                    },
                  },
                },'停止'),
              ]
            ]);
          },
        },
      ],
    }
  },
  methods:{
    // 点击添加
    addRelease(){
      this.$router.push({
        name: 'editRelease',
      });
    },
    // 搜索
    searchList(value){
      // this.title=value
      // console.log(value)
      this.pageNo = 1;
      this.$misc.debounce(this.getDataList);
    },
    // 分页
    changePage(page){
      this.pageNo = page;
      this.getDataList();
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.pageNo == 1) {
        this.getDataList();
      }
    },
    changeChose(data,var2,var3) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
    // 排序
    handleOnend(data){

      console.log(data.to > data.from ? "下移":"上移", data.from - data.to);

      let params = {
        sourceId:"",    // 要排序的id
        targetId:"",    // 被更换排序的id
      };
      this.tableData1.forEach((item,index)=>{

        if (data.to == index) {
          params.sourceId = item.pkid;

        }

        if (data.from == index) {
          params.targetId = item.pkid;
        }
      })

      console.log("params",params)

      return;
      this.$app.post(
        "/information/swapSort",
        params
      ).then(res=>{
        if (res.data.code == 0) {
          this.getDataList();
          this.$Message.success("排序成功");
        } else{
          this.$Message.error(res.data.msg);
        }
      })

    },
    // 确认删除
    ok() {
      let ids = [];
      if (this.endSelectData.length == 0 || this.endSelectData == null) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }

      this.endSelectData.map((item,index)=>{
        ids.push(item.pkid)
      })
      this.$app.post(
        "/information/delete",
        {ids: ids}
      ).then(res=>{
        if (res.data.code == 0) {
          this.$Message.success("删除成功");
          this.pageNo = 1;
          this.getDataList();
          const clientType = this.$store.state.app.enums.clientType;
          //通知门牌
          this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("informationReload", null, null, null, null, null, [clientType.DOORPLATE], "Allow");

        } else{
          this.$Message.error(res.data.msg);
        }
      })
    },
    //删除取消
    cancel() {
      this.endSelectData = [];
      this.$refs.T1.selectAll(false);
    },
    // 获取列表数据
    getDataList(){
      var params={}
      params.pageNo=this.pageNo
      params.pageSize=this.pageSize
      params.title=this.title

      this.$app.post(
        "/information/page",
        params
      ).then(res=>{
        if (res.data.code == 0) {
          this.endSelectData = [];
          let that = this;
          that.tableData1 = res.data.data.records;
          that.tableData1.map((item)=>{
            item.updaterUserName = item.updaterUser.userName;
          })
          this.dataTotal = res.data.data.total;
        } else{
          this.$Message.error(res.data.msg);
        }
      })

    },
    //修改信息类型
    updateState(id, state){

      if(!id){
        this.$Message.warning("请选择需要发布项！");
      }

      if(!state){
        this.$Message.warning("参数错误！");
      }

      this.$app.post(
        "/information/update/state", {id: id, state:state}
      ).then(res=>{
        if (res.data.code == 0) {
          this.pageNo = 1;
          this.getDataList();

          if (state == informationState.stop) {
            this.$Message.warning('已停止发布');
          }

          if (state == informationState.publish) {
            this.$Message.success('发布成功');
          }

          const clientType = this.$store.state.app.enums.clientType;
          //通知门牌
          this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("informationReload", null, null, null, null, null, [clientType.DOORPLATE], "Allow");
        } else{
          this.$Message.error(res.data.msg);
        }
      })

    },
  },
  mounted() {
    this.getDataList();
  },
};
</script>
