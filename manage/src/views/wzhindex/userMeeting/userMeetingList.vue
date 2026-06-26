<template>
  <div>
    <Card :padding="0" :shadow="false" :dis-hover="true" :bordered="false">
      <Row slot="title">
        <Col span="8">
          <Row type="flex" justify="start" align="middle" class="mainHeaderL">
            <Icon type="ios-book-outline"></Icon>
            <span class="approvalText">会议数量：</span>
            <span class="approvalNum">{{ allTotal }}场</span>
          </Row>
        </Col>
        <Col span="16">
          <Row type="flex" justify="end" align="middle" class="mainHeaderL">
            <template>
              <Select v-model.trim="status"
                      @on-change="changeStatus"
                      placeholder="请选择会议状态"
                      style="width: 200px"
                      clearable>
                <Option v-for="item of statusList"
                        :key="item.value"
                        :value="item.value">{{ item.label }}</Option>
              </Select>
              <DatePicker type="daterange"
                          placeholder="请选择起止时间"
                          format="yyyy-MM-dd"
                          @on-change="setOpenTime"
                          style="width: 200px"
                          :editable="false"></DatePicker>
              <Input v-model.trim="meetingSearch"
                    placeholder="请输入会议名称查询"
                    @on-change="inputSearchList"
                    clearable
                    style="width: 200px" />
            </template>
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <Table :data="tableData1" :columns="tableColumns1" stripe></Table>
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            
          </Col>
          <Col span="7">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              查看我参与的会议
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
  </div>
</template>
<script>
export default {
  components: {

  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data () {
    return {
      statusList:[
        {
          label:"未开始",
          value:0
        },
        {
          label:"进行中",
          value:1
        },
        {
          label:"已结束",
          value:2
        },
      ],
      status:-1,
      rooms: "",
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      meetingSearch: "",
      openTime: "",
      closeTime: "",
      tableData1: [],

      tableColumns1: [
        {
          title: "会议名称",
          key: "meetingName",
          minWidth: 200,
        },
        {
          title: "会议人数",
          key: "meetingNum",
          minWidth: 100,
        },
        {
          title: "创建人",
          key: "originatorName",
          minWidth: 120,
        },
        {
          title: "会议室",
          key: "roomNames",
          ellipsis: true,
          minWidth: 120,
          render: (h, params) =>{
            let text = params.row.roomNames.join(",");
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
                    text.length > 20 ? text.substring(0, 20) + "..." : text
                  ),
                ]
              ),
            ]);
          }
        },
        {
          title: "状态",
          key: "mStatus",
          sortable: false,
          width: 150,
          render: (h, params) => {
            const row = params.row;
            let color = "";
            let text = "";
            let mStatus = row.mStatus //会议状态
            let auditStatus = row.auditStatus //审核状态
            let appointStatus = row.appointStatus //预约状态
            // case 0: "审批中"  case 1: "已通过"  case 2: "未通过"  case 3: "已取消"  case '': "无审核"   status = "无"; 审核
            // case 1: "审批中"  case 2: "已通过"  case 3: "未通过"  case 4: "已取消"  case '': "无审核"   status = "无"; 预约
            if (auditStatus === 0 || auditStatus === '0' || appointStatus == 1) { //预约和审核有一个是审批中 会议状态为审批
              mStatus = 9
            }
            if (auditStatus == 2 || appointStatus == 3) { //预约和审核有一个是未通过 会议状态已驳回
              mStatus = 10
            }
            if (auditStatus == 3 || appointStatus == 4) { //预约和审核有一个是已取消 会议状态已取消
              mStatus = 3
            }

            let statusObj = { //s为自行添加的字母 后面数字为状态
              s0: { color: "#82af6f", text: "未开始" },
              s1: { color: "#2d8cf0", text: "进行中" },
              s2: { color: "#abbac3", text: "已结束" },
              s3: { color: "#abbac3", text: "已取消" },
              s4: { color: "#abbac3", text: "禁用" },
              s5: { color: "#FFCC00", text: "预开始" },
              s8: { color: "#abbac3", text: "未启用" },
              s9: { color: "#f90", text: "审批中" },
              s: { color: "#ed3f14", text: "审核拒绝" }
            }
            let showobj;//返回的数字对象集合
            if (statusObj['s' + mStatus]) {
              showobj = statusObj['s' + mStatus]
            } else {
              showobj = statusObj['s']
            }
            return h(
              "Tag",
              {
                props: {
                  type: "border",
                  color: showobj.color,
                },
                style: {
                  cursor: "default",
                },
              },
              showobj.text
            );
          },
        },
        {
          title: "会议时间",
          key: "openTime",
          width: 200,
          render: (h, params) => {
            let timeText = params.row.openTime //合并预约会议开始时间及预约会议结束时间
            let closeTime = params.row.closeTime.split(' ')[1]
            return h(
              "div",
              timeText + '~' + closeTime
            );
          }
        },
        {
          title: "操作",
          key: "action",
          width: 200,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {

            return h("div",
              [
              h("Button", {
                  props: {
                    type: "warning",
                    icon: "android-document",
                    size: "small",
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {
                      this.meetingMinutes(params.row.pkid)
                    },
                  },
                },"会议纪要"),
                h("Button", {
                  props: {
                    type: "info",
                    icon: "document-text",
                    size: "small",
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {
                      let closeMeeting = this.determineColumn('closeMeeting', params)
                      let resendMeeting = this.determineColumn('resendMeeting', params)
                      let appointId = params.row.appointId
                      let meetingTemplateId = params.row.meetingTemplateId
                      let navigationId = params.row.navigationId
                      let rType = this.setRType()
                      // 是否可以下载文件
                      let downloadFile = true;
                      let value = "name2";
                      this.$router.push({
                        name: "meeting_detail",
                        query: { value:value, meetingId: params.row.pkid, closeMeeting, resendMeeting, appointId, rType, meetingTemplateId, navigationId ,downloadFile,isPower:true},
                      });
                    },
                  },
                },"详情"),
              ]);
          },
        },
      ],
      // 会议数量
      allTotal:0,
    };
  },
  mounted () {
    this.dataList();
  },
  created () {
    // 跳转页面标识
    let jump = this.$route.query.jump;
    // 判断标识有效
    if (jump) {
      // 设置会议列表中选择的项目
      this.meetingOptions = 0;
      // 重新获取数据
      this.dataList();
    }
    // 是否开启密级
    if (this.$misc.getSecrecySystem()) {
      var data = {
        title: "会议密级",
        key: "encryptLevel",
        minWidth: 80,
        sortable: false,
        render: (h, params) => {

          var encryptLevel = params.row.encryptLevel;
          var encryptLevelName=''
          this.$store.commit("judgeMeetLevel", {vm:this,encryptLevel:encryptLevel,callback:(name)=>{
            encryptLevelName=name
          }} );
          return h("div", encryptLevelName);

        },
      };
      this.tableColumns1.splice(2, 0, data);
    }
 },
  methods: {
    // 进入会议纪要
    meetingMinutes(id){
      let query = {
        "meetingId":id,
        "router":"home_index"
      }
      this.$router.push({
        name: "meeting_minutes",
        query: query,
      });
    },
    dataList () {
      let statusArr = [0,1,2];
      if (this.status != -1 && this.status != undefined) {
        statusArr = [];
        statusArr.push(this.status);
      }
      this.$app
        .post("/home/getMyMeetingList", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          meetingSearch: this.meetingSearch,
          openTime: this.openTime,
          endTime: this.closeTime,
          status:statusArr,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.dataTotal = res.data.data.total;
            this.tableData1 = [];

            res.data.data.records.map((item)=>{
              item.roomNames = [];
              this.tableData1.push(item);
            })

            this.getMeetingRoom()

            if (statusArr.length == 3) {
              this.allTotal = res.data.data.total;
            }
          }
        });
    },
    // 根据会议id获取所属会议室
    getMeetingRoom(){
      let ids = [];
      this.tableData1.map((item)=>{
        ids.push(item.pkid);
      })
      if (ids.length > 0) {
        this.$app
          .post("/meeting/meetingRoomRels", { meetingIds:ids })
          .then((res)=>{
            if (res.data.code == 0) {
              res.data.data.map((item)=>{
                if (ids.indexOf(item.meetingId) != -1) {
                  this.tableData1[ids.indexOf(item.meetingId)].roomNames.push(item.roomName);
                }
              })

            } else{
              this.$Message.error(res.data.msg);
            }
          })
      }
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
      this.dataList();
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
    //清空日期
    clearAndSearch () {
      this.openTime = "";
      this.searchList();
    },


    // 所有表头操作按钮根据权限显示函数
    determineColumn (key, params) {
      //  0: "未开始（审核通过）1:  "进行中" 2: "已结束" 3: "已取消" 4: "禁用" 5: "预开始" 8: "未启用" 9: "审批中" 10: "已驳回"
      var isSelfT = false //判断审核人或发起人或创建人是否是本人
      let setUserId = sessionStorage.getItem("setUserId");
      let isAdmin = this.$_isAdmin() //是否是超级管理员
      if (params.row.originator == setUserId || params.row.creator == setUserId || params.row.auditUserId == setUserId || isAdmin) {
        isSelfT = true
      }

      // 目前只通过会议状态及是否是审核人判断
      const enumerateColumn = {
        // 取消会议 （审核审批中）只能是创建人或发起人或审核人
        'closeMeeting': params.row.mStatus == 9 && isSelfT ? false : true,
        // 重新发起 （已取消、拒绝）只能是创建人或发起人或审核人
        'resendMeeting': (params.row.mStatus == 3 || params.row.mStatus == 10) && isSelfT ? false : true,
      }
      return enumerateColumn[key]
    },


    // 取会议室状态函数 rType
    setRType () {
      let rType = ""
      let roomList = this.$store.state.app.meetingRoomList
      let thisRoomNo = this.$store.state.app.meetingRoomNo
      roomList.forEach(item => {
        if (item.roomNo == thisRoomNo) {
          rType = item.rType
        }
      })
      return rType
    },
  },
};
</script>
<style lang="less" scoped>

/deep/.ivu-card-head{
  margin-bottom: 15px;
  padding: 15px 0;
  padding-top: 0;
}

.mainHeaderL{
  height: 32px;

  &>div{
    margin-left: 10px;
  }

  .approvalNum{
    color: #2d8cf0;
  }

  .approvalText{
    margin-left: 5px;
  }
}
</style>
