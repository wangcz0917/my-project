<template>
  <div>
    <meet-select></meet-select>
    <Card shadow="">
      <Row slot="title"
           class="mainHeader">
        <Col span="6">
        <Row type="flex"
             justify="start"
             class="mainHeaderL">
        </Row>
        </Col>
        <Col>
        <Row type="flex"
             justify="end"
             class="mainHeaderR">
          <!-- 所有会议筛选条件 -->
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
                        @on-clear="clearAndSearch"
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
      <Row justify="center"
           align="middle"
           class="advanced-router">
        <Table ref="T1"
               :data="tableData1"
               :columns="tableColumns1"
               stripe></Table>

        <!--底部功能栏-->
        <Row class="mainFooter"
             type="flex"
             align="middle"
             justify="center">
          <Col span="7">
          </Col>
          <Col span="7">
          <Row type="flex"
               justify="center"
               class="mainFooterC">
            <!-- 文字描述 -->
            待参加和进行中的会议，可以提前准备会议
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
    </Card>
  </div>
</template>
<script>
import MeetSelect from "@/components/meet-modelsel/meetModeSel";
export default {
  components: {
    MeetSelect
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
      ],
      status:-1,
      isEncrypt: false,// 是否开启密级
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
          title: "申请人",
          key: "createName",
          minWidth: 120,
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
          width: 120,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div",
              [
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
                      this.$router.push({
                        name: "meeting_detail",
                        query: { meetingId: params.row.pkid, closeMeeting, resendMeeting, appointId, rType, meetingTemplateId, navigationId ,downloadFile,isPower:true},
                      });
                    },
                  },
                },"详情"),
              ]);
          },
        },
      ],
    };
  },
  mounted () {
    this.dataList();
  },
  created () {
    if(this.$route.query.serchMeetingPkid){
      this.serchMeetingPkid=this.$route.query.serchMeetingPkid;
    }
    // 跳转页面标识
    let jump = this.$route.query.jump;
    // 判断标识有效
    if (jump) {
      // 设置会议列表中选择的项目
      this.meetingOptions = 0;
      // 重新获取数据
      this.dataList();
    }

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
    dataList () {
      let statusArr = [0,1];
      if (this.status != -1 && this.status != undefined) {
        statusArr = [];
        statusArr.push(this.status);
      }
      this.$app
        .post("/meeting/attendMeeting/list", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          meetingSearch: this.meetingSearch,
          openTime: this.openTime,
          endTime: this.closeTime,
          status:statusArr,
          roomNo:this.getMeetingRoomNo,
          meetingId: this.serchMeetingPkid,    // 根据会议id查询某条会议
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.dataTotal = res.data.data.total;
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
