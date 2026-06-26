<!--  -->
<template>
  <div>
    <Card shadow="">
      <Row slot="title"
           class="mainHeader">
        <Col span="24">
        <Row type="flex"
             justify="end"
             class="mainHeaderR">
          <DatePicker type="daterange"
                      placeholder="请选择领用日期"
                      format="yyyy-MM-dd"
                      @on-change="terminalTime"
                      @on-clear="clearAndSearch"
                      style="width: 200px;margin-right:15px"></DatePicker>
          <Select
              style="width: 200px"
              placeholder="请选择状态"
              clearable
              v-model="status"
              @on-change="searchList"
            >
              <Option :value="1">借出</Option>
              <Option :value="2">归还</Option>
            </Select>
          <Input v-model.trim="userName"
                 placeholder="请输入人员名称"
                 @on-change="searchList"
                 clearable
                 style="width: 200px" />
        <Input v-model.trim="cardNo"
            placeholder="请输入卡号"
            @on-change="searchList"
            clearable
            style="width: 200px" />
        <Input v-model.trim="nodeNo"
        placeholder="请输入终端编号"
        @on-change="searchList"
        clearable
        style="width: 200px" />    
        </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center"
           align="middle"
           class="advanced-router">
        <Table ref="T1"
               :data="tableData"
               :columns="tableColumns"
               @on-selection-change="changeChose"
               @on-select="getTableChosedValue"
               stripe></Table>
      </Row>

      <!--底部功能栏-->
      <Row class="mainFooter"
           type="flex"
           align="middle"
           justify="center">
        <Col span="8">
        <Row type="flex"
             justify="start"
             class="mainFooterL">
             <Poptip
                confirm
                placement="top-start"
                title="是否确认批量归还？"
                @on-ok="ok"
                @on-cancel="cancel"
              >
          <Button type="warning"
                  class="meetingListDelete"
                  :disabled="selectedData.length==0"
                  icon="ios-people">批量归还</Button>
          </Poptip>

        </Row>
        </Col>
        <Col span="8">

        <Row type="flex"
             justify="center"
             class="mainFooterC">
          <!-- 文字描述 -->
          <!-- 当前为所有设备状态，未领用可在此批量归还 -->
        </Row>
        </Col>
        <Col span="8">
        <Row type="flex"
             justify="end"
             class="mainFooterR">
          <Page :total="dataTotal"
                :page-size="pageSize"
                :current="pageNo"
                @on-change="changePage"
                show-sizer
                @on-page-size-change="changePageSize"
                :page-size-opts="pageSizeOpts"></Page>
        </Row>
        </Col>
      </Row>
    </Card>
  </div>
</template>

<script>
//这里可以导入其他文件（比如：组件，工具js，第三方插件js，json文件，图片文件等等）
//例如：import 《组件名称》 from '《组件路径》';

export default { //import引入的组件需要注入到对象中才能使用
  components: {},
  data () { //这里存放数据
    return {
      // 页码区
      dataTotal: 0,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      pageNo: 1, //页码
      openTime:'',
      endTime:"",
      status:null,
      userName: '',//人员或设备的编号
      cardNo:'',
      nodeNo:'', //终端编号
      tableData: [],
      allCellSec: false, // 表格全选
      tableColumns: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec,
                disabled:
                  this.tableData.filter((item, index) => { return item.status==1;}).length == 0,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec = !this.allCellSec;
                  this.selectedData = [];
                  this.tableData.forEach((item) => {
                    if (item.status != 2) {
                      item._checked = value;
                      if (value) {
                        this.selectedData.push(item);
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
                  content: "已归还",
                  placement: "right",
                  disabled: params.row.status==1,
                },
              },
              [
                h("Checkbox", {
                  props: {
                    value: params.row._checked,
                    disabled: params.row.status==2,
                  },
                  on: {
                    "on-change": (value) => {
                      // debugger
                      //与数据双向绑定
                      params.row._checked = value;
                      this.tableData[params.index]._checked = params.row._checked;
                      if (value) {
                        this.addChose(params.row);
                      } else {
                        this.removeChose(params.row);
                      }
                      let flag = true; //默认选中
                      //判断全选
                      this.tableData.forEach((item) => {
                        if (!item._checked && item.status !=2) {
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
          title: "人员名称",
          key: "nickname",
        },
        {
          title: "人员卡号",
          key: "brUserCardNo",
        },
        {
          title: "终端编号",
          key: "nodeNo",
        },
        {
          title: "终端卡号",
          key: "brEquCardNo",
          minWidth:180
        },
        {
          title: "终端mac",
          key: "mac",
        },
        {
          title: "状态",
          key: "status",
          width:90,
          render:(h,params) => {
            let status = params.row.status
            return h("Tag",{
              props: {
                        type: "border",
                        color: status==1?"blue":"green",
                      },

            }, status==1?"借出":status==2?"归还":'--');
          }
        },
        {
          title: "借出时间",
          key: "borrowTime",
        },
        {
          title: "归还时间",
          key: "returnTime",
        },
      ],
      selectedData:[]
    };
  },
  //这里存放父组件传递数据
  props: {},
  //监听属性 类似于data概念
  computed: {},
  //监控data中的数据变化
  watch: {},
  //方法集合
  methods: {
    // 列表
    getList(){
      const params = {
        pageNo:this.pageNo,
        pageSize:this.pageSize,
        userName:this.userName,
        openTime:this.openTime,
        endTime:this.endTime,
        status:this.status,
        cardNo:this.cardNo,
        nodeNo:this.nodeNo
     }
      this.$app.post("/borrowReturn/list",params).then(res => {
        if (res.data.code == 0) {
          this.tableData = res.data.data.records;
          this.tableData.forEach((item) => {
            item.nickname = item.user.nickname;
            item.brUserCardNo = item.user.brUserCardNo
            item.mac = item.node.mac;
            item.nodeNo = item.node.nodeNo
            item.brEquCardNo = item.node.brEquCardNo
            this.$set(item, "_checked", false);
          });
          this.dataTotal = res.data.data.total;
        } else {
          this.$Message.error(res.data.msg);
        }
      })
    },
    addChose (data) {
      //选项发生变化的时候使用
      this.selectedData.push(data);
    },
    removeChose (data) {
      // if(data.pkid == this.endSelectDatad)
      this.selectedData.forEach((item, index) => {
        if (item.pkid == data.pkid) {
          this.selectedData.splice(index, 1);
        }
      });
    },
    changePage (page) { //列表切换页
      this.pageNo = page;
      this.getList()
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.pageNo == 1) {
        this.getList();
      }
    },
    // 批量归还
    ok(){
      let nodeIDs = "";
      for (let i = 0; i < this.selectedData.length; i++) {
        nodeIDs += this.selectedData[i].nodeID + ",";
      }
      if (nodeIDs.length > 0) {
        nodeIDs = nodeIDs.substring(0, nodeIDs.length - 1);
      }
      this.$app.post("/borrowReturn/inborrow/return",{nodeIDs:nodeIDs}).then(res =>{
        if (res.data.code == 0) {
            this.getList();
            this.selectedData = [];
            this.$Message.success('操作成功');
          } else {
            this.$Message.error(res.data.msg);
          }
      })
    },
    //取消删除
    cancel() {
      this.selectedData = [];
      this.getList();
    },
    terminalTime (value) {//设备领用日期
      this.openTime = value[0]
      this.endTime = value[1]
      this.getList()
    },
    clearAndSearch () {//领用日期清除方法

    },
    searchList () {//人员或编号查询方法
      this.pageNo = 1
      this.$misc.debounce(this.getList);
    },
    // //选项发生变化的时候使用
    changeChose (data) {
      this.selectedData.push(data);
     },
    getTableChosedValue () { },
  },
  //生命周期 - 创建完成（可以访问当前this实例）
  created () {

  },
  //生命周期 - 挂载完成（可以访问DOM元素）
  mounted () {
    this.getList()
    
  },
}
</script>
<style lang='less' scoped>
//@import url(); 引入公共css类
</style>