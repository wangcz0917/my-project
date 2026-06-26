<template>
  <div>
     <meet-select></meet-select>
    <Card shadow="">
      <p slot="title">
        <span>门牌管理</span>
      </p>

      <!--表格-->
      <Row justify="center"
           align="middle"
           class="advanced-router">
        <Table ref="T1"
               :data="tableData1"
               :columns="tableColumns1"
               @on-selection-change="outHandleRowChange"
               stripe></Table>

        <!--底部功能栏-->
        <Row class="mainFooter"
             type="flex"
             align="middle"
             justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Button
                type="warning"
                @click="batchTimeShutdown"
              >批量关机</Button
              >
              <Button
                type="info"
                @click="batchUpdateTime"
                style="margin-left: 10px"
              >批量定时设置</Button>
            </Row>
          </Col>
          <Col span="10">
          <Row type="flex"
               justify="center"
               class="mainFooterC">
            <!-- 文字描述 -->
            设置门牌定时开关机时间
          </Row>
          </Col>
          <Col span="7">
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
    </Card>


    <Modal :closable="false"
           :title="'设置门牌定时时间'"
           :mask-closable="false"
           v-model="tipsModal"
           width="400">
      <Form
        ref="formDataRef"
        :model="formData"
        :rules="formDataRules"
        :label-width="100"
      >

        <FormItem label="定时开机时间：" prop="openTime" :label-width="120">
          <TimePicker
            format="HH:mm"
            placeholder="请选择时间"
            v-if="true"
            :value="formData.openTime"
            @on-change="changeOpenDate"
            :editable="false"
          ></TimePicker>
        </FormItem>

        <FormItem label="定时关机时间：" prop="closeTime" :label-width="120">
          <TimePicker
            format="HH:mm"
            placeholder="请选择时间"
            v-if="true"
            :value="formData.closeTime"
            @on-change="changeCloseDate"
            :editable="false"
          ></TimePicker>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button type="text" @click="aiModalCancel">取消</Button>
        <Button type="primary" @click="aiModalOk">确定</Button>
      </div>
    </Modal>

    <Modal :closable="false"
           :mask-closable="false"
           v-model="istips"
           width="400"
           @on-ok="tips"
           @on-cancel="tipsModal = false">
      <p slot="header" style="display: flex;align-items: center;">
        <Icon type="help-circled" color="#ff9900" size="20" style="margin-right: 5px;"></Icon>
        <span>提示</span>
      </p>
      <p>
        您确定要关闭门牌吗？
      </p>
    </Modal>
  </div>
</template>
<script>
import MeetSelect from "@/components/meet-modelsel/meetModeSel";
import { MeetingControl } from "@/views/wzhcontrol/js/MeetingControl";
export default {
  components: {
    MeetSelect
  },
  computed:{
    meetingRoomList() {
      return this.$store.state.app.meetingRoomList;
    }
  },
  data () {
    const openTimeValidate = (rule, value, callback) => {
      if (!this.formData.openTime) {
        callback(new Error("请选择时间"));
      }
      if (this.formData.openTime == this.formData.closeTime){
        callback(new Error("门牌开机时间不能等于关机时间"));
      }
      callback();
    };
    const closeTimeValidate = (rule, value, callback) => {
      if (!this.formData.closeTime) {
        callback(new Error("请选择时间"));
      }
      if (this.formData.openTime == this.formData.closeTime){
        callback(new Error("门牌关机时间不能等于开机时间"));
      }
      callback();
    };
    return {
      isBacth:false,//是否是批量修改，fasle是单独修改，true是批量修改
      nodeIds:[],
      istips:false,
      nodeId:0,
      tipsModal:false,  // 取消会议的弹框
      roomNo:"", // 会议室id
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      openTime: "",
      taskDate:"",
      closeTime: "",
      meetingstatus:[], // 会议状态
      delmeetingStatus:"",  // 要取消的会议状态
      delRoomNo:"",         // 取消会议的会议室编号
      tableData1: [],
      //表单data数据
      formData: {
        openTime:"",
        closeTime:"",
      },
      formDataRules: {
        openTime: [{required: true, validator: openTimeValidate, trigger: "change" }],
        closeTime: [{required: true, validator: closeTimeValidate, trigger: "change" }],
      },
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "终端编号",
          key: "nodeNo",
          minWidth: 70,
          sortable: false,
          render: (h, params) => {
            return h("div",
              [
                h(
                  "Icon",
                  {
                    props: {
                      type: "bookmark",
                      size: "14"
                    },
                    style: {
                      marginRight: "5px",
                      marginTop: "2px",
                      verticalAlign: "middle",
                    },
                  },

                ),params.row.nodeNo
              ],
            );
          }
        },
        {
          title: "会议室名称",
          key: "address",
          minWidth: 250,
          sortable: false,
          align: "center",
          render: (h, params) => {
            return h("div",
              params.row.boardroomList[0].roomName
            );
          }
        },
        {
          title: "所在位置",
          key: "address",
          minWidth: 120,
          sortable: false,
          align: "center",
          render: (h, params) => {
            return h("div",
              params.row.boardroomList[0].address
            );
          }
        },
        // {
        //   title: "会议人数",
        //   key: "meetingNum",
        //   minWidth: 120,
        //   sortable: false,
        //   align: "center",
        // },
        {
          title: "开机时间（时/分）",
          key: "mac",
          minWidth: 170,
          sortable: false,
          align: "center",
          render: (h, params) => {
            return h("div",
              params.row.startRegularly
            );
          }
        },
        {
          title: "关机时间（时/分）",
          key: "mac",
          minWidth: 170,
          sortable: false,
          align: "center",
          render: (h, params) => {
            return h("div",
              params.row.stopRegularly
            );
          }
        },
        {
          title: "操作",
          sortable: false,
          width: 200,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div",[
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "实时关机",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "warning",
                      icon: "power",
                      size: "small",
                    },
                    style: {
                      lineHeight: "23px",
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.nodeId = params.row.pkid
                        this.istips = true
                        this.isBacth = false
                      },
                    },
                  },"关机"),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "定时设置",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "android-alarm-clock",
                      size: "small",
                    },
                    style: {
                      lineHeight: "23px",
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.nodeId = params.row.pkid
                        this.tipsModal = true;
                        this.isBacth = false;
                        this.formData.openTime = params.row.startRegularly
                        this.formData.closeTime = params.row.stopRegularly
                      },
                    },
                  },"定时设置"),
                ]
              ),
            ])
          },
        },
      ],
      options3: {
        disabledDate(date) {
          return date && date.valueOf() < Date.now() - 86400000;
        },
      },
    };
  },
  mounted () {
    this.dataList();
  },
  created () {

  },
  methods: {
    batchUpdateTime(){
      if (this.nodeIds.length>0){
        this.tipsModal = true;
        this.isBacth = true;
      }else{
        this.$Message.warning("请选择设置定时的门牌设备");
      }
    },
    batchTimeShutdown(){
      if (this.nodeIds.length > 0) {
       this.istips = true
        this.isBacth = true
      } else {
        this.$Message.warning("请选择需要关机的门牌设备");
      }
    },
    outHandleRowChange(selection, row) {
      this.nodeIds = selection.map((item) => item.pkid);
      console.log(this.nodeIds)
    },
    tips(){
      this.istips = false
      if (this.isBacth){
        const clientType = this.$store.state.app.enums.clientType;
        // 通知门牌实时关机
        this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("batchTimeShutdown", {nodeIds:this.nodeIds}, null, null, null, null, [clientType.DOORPLATE],'Allow');
        this.$Message.success("命令发送成功");
        this.dataList();
        this.nodeIds=[]
      }else{
        this.timeShutdown()
      }
    },
    aiModalOk() {
      this.$refs.formDataRef.validate(valid => {
        if (valid) {
          this.tipsModal = false;
          const clientType = this.$store.state.app.enums.clientType;
          if (!this.isBacth) {
            this.nodeIds.push(this.nodeId)
          }
          if (this.formData.openTime == ""){
            this.$Message.warning("请选择门牌开机时间");
            return
          }
          if (this.formData.closeTime == ""){
            this.$Message.warning("请选择门牌关机时间");
            return
          }
          this.$app
            .post("/node/updateNodeRegularlyTime", {
              nodeIds:this.nodeIds.join(","),
              openTime:this.formData.openTime,
              closeTime:this.formData.closeTime,
            })
            .then((res) => {
              if (res.data.code == 0) {
                this.$Message.success("保存成功");
                this.dataList();
                // 通知门牌修改定时时间
                this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("startRegularly", {nodeIds:this.nodeIds,noTime:this.formData.closeTime, offTime:this.formData.openTime}, null, null, null, null, [clientType.DOORPLATE],'Allow');
                //初始化页面和数据
                this.dataList();
                this.nodeIds=[]
              }else{
                this.$Message.error("保存失败");
              }
            });
        }
      })
    },
    changeOpenDate(val) {
      this.formData.openTime = val;
      console.log(this.openTime)
    },
    changeCloseDate(val) {
      this.formData.closeTime = val;
      console.log(this.closeTime)
    },
    //取消
    aiModalCancel() {
      //初始化数据
      this.$refs["formDataRef"].resetFields();
      this.tipsModal = false;
    },
    // 选择会议室
    chageMode(){
      this.currentPage = 1;
      // 获取会议列表数据
      this.dataList();
    },
    // 选择不同的会议列表
    selectMeetingOptions (value) {
      if (value == undefined) {
        this.meetingstatus = [];
      }
      this.dataTotal = 0;
      this.currentPage = 1;
      this.pageSize = 10;

      // 获取会议列表数据
      this.dataList();
    },

    dataList () {
      let that = this;
      this.$app
        .post("/node/getDoorplateList", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          roomNo: that.$store.state.app.meetingRoomNo
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.dataTotal = res.data.data.total;
            this.tableData1 = res.data.data.records;
          }
        });
    },
    //搜索
    searchList () {
      this.currentPage = 1;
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
    setOpenTime: function (openTime) {
      this.openTime = openTime[0];
      this.closeTime = openTime[1];
      this.searchList();
    },
    //实时关机
    timeShutdown: function () {
      const clientType = this.$store.state.app.enums.clientType;
      // 通知门牌实时关机
      this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("timeShutdown", {nodeId:this.nodeId}, null, null, null, null, [clientType.DOORPLATE],'Allow');
      this.$Message.success("命令发送成功");
    },
  },
};
</script>
<style lang="less" scoped>

.advanced-router,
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
