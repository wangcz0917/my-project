<style lang="less" scoped>
// @import "./home.less";

// 总体布局
// #indexMain {
//   height: 100%;
//   // margin-left: 1.4rem;
//   background-color: #fff;
//   background-clip: content-box;
//   box-shadow: 0 1px 3px 0 rgba(50, 51, 51, 0.1);
//   border-radius: 4px;
// }

// 点击改变颜色
// .mainLeftTable /deep/ .table-select-row td {
//   color: #fff !important;
//   background-color: #2097F3 !important;
// }

.mainRightTable /deep/  tr {
  overflow-x: hidden;
}

// 头部栏
.mainHeader {
  // padding: .75rem 2.2rem 0 1.25rem;
  // border-bottom: 1px solid #EEEEEE;

  .headerCol {
    span {
      display: inline-block;
      height: 1.125rem;
      padding-left: .5rem;
      font-size: 1rem;
      line-height: 1rem;
      font-weight: 400;
      font-family: MicrosoftYaHei;
      color: #323333;
      border-left: 4px solid #2097F3;
    }
  }
}
// 下方的表格
.mainTable {
  display: flex;
  flex-direction: row;
  width: 100%;
  // height: 45rem;
  // padding: 1.25rem 1.25rem;

  .mainLeftTable {
    width: 600px;
    // width: 36.6%;
    font-size: .875rem;
    color: #323333;
  }

  .mainRightTable {
    flex: 1;
    width: calc(100% - 620px);
    // font-size: .875rem;
    margin-left: 20px;


  }
 // 按钮样式
 .buttonBar {
    .buttonCol {
      padding: 1.05rem 0 0 0;
      display: flex;
      justify-content: flex-end;
      .downButton {
        width: 4.5rem;
        height: 2rem;
        font-size: .75rem;

        i {
          font-size: 1.06rem;
        }
      }
    }
  }
}
</style>

<template>
  <div>
    <meeting-details :meetingDetail="meetingDetail" @upModal="obtainModal" :modal="modal"></meeting-details>

    <!-- <meet-select></meet-select> -->

    <Card shadow class="overview h100">

      <!-- 头部横栏 -->
      <Row slot="title" type="flex" align="middle"  justify="space-between">
        <Col span="5">
          <p>会议概况</p>
        </Col>
        <!-- <Col span="15">&nbsp;</Col> -->
        <Col span="5">
          <Row type="flex" justify="end" class="mainHeaderR">
          <Date-picker :value="yearIndex" type="year" style="width: 150px" :clearable='false' :editable='false' @on-change="dateChange"></Date-picker>
          </Row>
        </Col>
      </Row>

      <!-- 下方的表格内容 -->
      <div class="mainTable">

        <!-- 左边表格 -->
        <div class="mainLeftTable">

          <Table ref="leftTable" height="617" highlight-row :row-class-name="rowClassName" @on-row-click="onRowClick" @on-selection-change="selectMonth" :columns="columns1" :data="data1"></Table>

          <!-- 按钮的栏 -->
          <Row class="buttonBar">
            <div class="buttonCol">
              <Button icon="share" class="downButton" type="primary" @click="sendLeftData">导出</Button>
            </div>
          </Row>
        </div>

        <!-- 右边表格 -->
        <div class="mainRightTable">

          <Table ref="rightTable" height="617" :columns="columns2" :data="data2"></Table>

          <!-- 按钮的栏 -->
          <Row class="buttonBar">
            <div class="buttonCol" >
              <Button icon="share" class="downButton" type="primary" @click="sendRightData">导出</Button>
            </div>
          </Row>
        </div>

      </div>

    </Card>
  </div>
</template>

<script>

import MeetSelect from "@/components/meet-modelsel/meetModeSel";
import MeetingDetails from './component/meetingdetails.vue'
export default {
  components: {
    MeetSelect,
    MeetingDetails
  },
  data() {
    return {
      //下载数据
      downloadData:null,
      pageList: this.list(),
      // 年份
      yearIndex: '',
      // 年份对应的数据
      yearData: [],
      // 月份
      monthIndex: '2022-01',
      // 月份对应的数据
      monthData: [],
      // 总月份存储——2021-08
      totalMonth: [],
      // 会议详细的弹框显示
      modal: false,
      // 存储全部会议但进行了分页
      pageData: [],
      // 补全会议下标
      repairTotalData: [],
      // 补全会议全部信息
      repairTotalContent: [
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"1月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"2月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"3月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"4月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"5月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"6月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"7月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"8月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"9月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"10月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"11月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"12月",total:"0次",usertotal: 0},
      ],
      // 刷新年份的时候
      repairContent: [
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"1月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"2月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"3月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"4月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"5月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"6月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"7月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"8月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"9月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"10月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"11月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"12月",total:"0次",usertotal: 0},
      ],
      // 文件名称
      fileName: "",
      // 导出文件的标头
      sheetTitle: "",
      // 监听页面滚动条问题
      scrollTap: {
        left: false,
        right: false
      },
      // 监听是否被点击表格
      rowClick: false,
      // 当前页面
      pageNow: 1,
      // 总页面
      pageIndex: 0,
      // 被点击的对应会议的ID
      meetingId: '',
      // 被点击会议的下标
      meetingIndex: 0,
      // 单个会议的详细存储
      meetingDetail: [],
      // 获得点击的行
      selectId: 0,
      // 左边表格的数据
      columns1: [{
        type: 'selection',
        width: 35,
        align: 'center'
      },
        {
          title: '时间',
          key: 'month',
          minWidth: 130,
        },
        {
          title: '会议次数',
          key: 'total',
          width: 100,
        },
        {
          title: '出席人次',
          key: 'attend',
          width: 110,
        },
        {
          title: '缺席人次',
          key: 'absent',
          width: 110,
        },
        {
          title: '请假人次',
          key: 'leaveNum',
          width: 99,
        },],
      // 左边表格显示的数据
      data1: [],
      columns2: [{
        title: ' ',
        width: 25,
      },
        {
          title: '会议名称',
          key: 'meetingName',
          minWidth: 310,
        },
        {
          title: '会议日期',
          key: 'OpenTime',
          width: 170,
        },
        {
          title: '出席人数',
          key: 'attend',
          width: 90,
        },
        {
          title: '缺席人数',
          key: 'absent',
          width: 90,
        },
        {
          title: '请假人数',
          key: 'leaveNum',
          width: 90,
        },
        {
          title: ' ',
          width: 92,
          render: (h, params) => {
            return h("a",{
              on: {
                click: () => {
                  this.meetingId = this.monthData[params.index].PKID;
                  this.meetingIndex = params.index;
                  this.meetingDetail = params.row;
                  this.modal = true;
                }
              }
            },'详情');
          }
        }],
      // 右边表格显示的数据
      data2: [],
    };
  },
  methods: {
    list() {
      let data = [];
      data.push({ item: "meeting-list" });
      data.push({ item: "control-page" });
      data.push({ item: "user-list" });
      data.push({ item: "services-list" });
      data.push({ item: "vote-list" });
      data.push({ item: "notice-list" });
      return data;
    },
    pageFun(e) {
      this.$router.push({
        name: this.pageList[e].item
      });
    },
    // 获得弹框是否关闭
    obtainModal(val) {
      this.modal = val;
    },
    // 点击选中的高亮
    rowClassName(row,index) {
      if(index==this.selectId) {
        return 'table-select-row';
      }
      return '';
    },
    // 获得点击行
    onRowClick(row,index) {
      this.selectId = index;
      this.rowClick = true;
      if(index <9) {
        this.monthIndex = this.yearIndex + '-' + '0' + (index+1);
      } else {
        this.monthIndex = this.yearIndex + '-' + (index+1);
      }
      this.obtainMonthData();
    },
    selectMonth(row,index){
      this.downloadData = row
    },
    // 右上角年份选择
    dateChange(date) {
      this.yearIndex = date;
      this.selectId = 0;
      this.initData();
    },
    // 处理对应月份的数据
    dealMonthData() {
      this.pageIndex = Math.ceil(this.monthData.length/13);
      for(let i=0; i<this.pageIndex; i++) {
        if(i==(this.pageIndex-1)) {
          this.pageData[i] = this.monthData.slice(i*13,this.monthData.length);
        } else {
          this.pageData[i] = this.monthData.slice(i*13,i*13+13);
        }
      }
      this.data2 = this.pageData[0]

    },
    // 加载全年的会议数据
    initData() {
      this.$app.post('/meetingStatistics/attendance/year',{
        year: this.yearIndex
      }).then(res => {
        if(res.data.code == 0) {
          this.yearData = res.data.data;
          this.initYear();
          let that = this;
          res.data.data.forEach(function(item,index) {
            that.yearData[index].month = parseInt(item.month);
          });
          this.bubbleSorting(this.yearData);
          if(res.data.data.length) {
            that.yearData.forEach(function(item,index) {
              let num = that.repairTotalData[index];
              that.yearData[index].month = that.yearIndex + '年' + item.month + '月';
              that.yearData[index].total = item.meetingCount + '次';
              that.yearData[index].attend = item.signInCount + '人次';
              that.yearData[index].leaveNum = item.askOffCount+'人次';
              if(that.yearData[index].absent !== '无缺席') {
                that.yearData[index].absent = item.absentCount + '人次';
              }
              that.$set(that.repairTotalContent,num,that.yearData[index])
              // that.repairTotalContent[num] = that.yearData[index];
            });
          } else {
            // 将数据添加年份 月份写死
            for(let j=0; j<this.repairTotalContent.length; j++) {
              this.repairTotalContent[j].month = this.yearIndex + '年' + this.repairContent[j].month;
              this.repairTotalContent[j].absent = "0人次";
              this.repairTotalContent[j].attend = "0人次";
              this.repairTotalContent[j].leaveNum = "0人次";
              this.repairTotalContent[j].total = "0次";
              this.repairTotalContent[j].usertotal = "0";
            }
          }
          // 存储表格数据
          this.data1= this.repairTotalContent;
          let currentMonth = new Date().getMonth();  //初始化当前月份
          this.monthIndex = this.yearIndex + "-" + (currentMonth + 1 > 10 ? currentMonth + 1 : "0" + (currentMonth + 1));
          if (this.monthIndex) {
            this.$set(this.data1[currentMonth], '_highlight', true);
            // 获得右边表格内的数据
            this.obtainMonthData();
          }
          // 获得初始月份的值
          if(res.data.data.length !==0) {
            // this.monthIndex = this.totalMonth[0];
            // if (this.monthIndex) {
            //   // 获得右边表格内的数据
            //   this.obtainMonthData();
            // }
          } else if(res.data.data.length == 0) {
            // 会议信息置空
            this.monthData = [];
            this.data2 = [];
          }
          // 在滚动条出现的时候修改大小
          this.obtainTableWidth();
        }
      })
    },
    //初始化年份数据
    initYear(){
      // 补全会议全部信息
      this.repairTotalContent= [
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"1月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"2月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"3月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"4月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"5月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"6月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"7月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"8月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"9月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"10月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"11月",total:"0次",usertotal: 0},
        {absent:"0人次",attend:"0人次",leaveNum:"0人次",month:"12月",total:"0次",usertotal: 0},
      ]
    },
    // 加载指定月份的会议数据
    obtainMonthData() {
      this.$app.post('/meetingStatistics/attendance/month',{
        year: this.yearIndex,
        month: this.monthIndex.split("-")[1],
        pageNo: 1,
        pageSize: -1,
      }).then(res => {
        if(res.data.code == 0) {
          if(!res.data.data.records.length) {
            this.monthData = [];
            this.data2 = [];
            return;
          }
          this.monthData = res.data.data.records;
          this.pageNow = 1
          let that = this;
          res.data.data.records.forEach(function(item,index) {
            item.openTimeStamp = item.meetingOpenDate.replace('年', '-').replace('月', '-').replace('日', '');
            item.openTimeStamp = new Date(item.openTimeStamp).getTime();
            that.monthData[index].OpenTime = item.meetingOpenDate.split(" ")[0];
            that.monthData[index].attend = item.signInUserList.length + '人';
            that.monthData[index].leaveNum = item.askOffUserList.length + '人';
            if(that.monthData[index].absent !== '无缺席') {
              that.monthData[index].absent = item.absentUserList.length + '人';
            }
          });
          res.data.data.records.sort((a,b)=>{
            return a.openTimeStamp - b.openTimeStamp;
          })
          // 处理数据
          this.dealMonthData();
          // 在滚动条出现的时候修改大小
          this.obtainTableWidth();
        }
      })
    },
    // 发送左边数据
    sendLeftData() {
      this.sheetTitle = this.yearIndex + "年会议信息";
      if (this.downloadData==null || this.downloadData.size==0){
        this.downloadData = this.data1;
      }
      let fileName = this.yearIndex + "年会议概况";
      let obj = {
        year: this.yearIndex
      }
      this.$app.postFiles("/meetingStatistics/attendance/year/export", obj , fileName + '.xls');
    },
    // 发送右边数据
    sendRightData() {
      if(!this.rowClick) {
        this.onRowClick('',0);
      }
      let fileName = this.yearIndex + "年" + this.monthIndex.split("-")[1] + "月" + "会议概况单月信息";
      
      let obj = {
        year: this.yearIndex,
        month: this.monthIndex.split("-")[1]
      }
      this.$app.postFiles("/meetingStatistics/attendance/month/export", obj , fileName + ".xls");
    },
    // 滚动条出现时的处理
    obtainTableWidth() {
      // 判断滚动条出现时表格出现多余的底部滚动
      if(this.data1 !== undefined || scrollTap.left) {
        if(this.data1.length > 12) {
          this.columns2[5].width = 82;
        } else {
          this.columns2[5].width = 92;
        }
      }
      if(this.data2 !== undefined || scrollTap.right) {
        if(this.data2.length > 12) {
          this.columns1[4].width = 110;
        } else {
          this.columns1[4].width = 120;
        }
      }

    },
    // initData冒泡排序
    bubbleSorting(obj) {
      if(obj.length==1) {
        var count = obj.length;
        for(let k=0; k<count; k++) {
          for(let i=0; i<obj.length-1; i++) {
            var j = i+1;
            if(obj[i].month > obj[j].month) {
              var tmp = obj[j].month;
              obj[j].month = obj[i].month;
              obj[i].month = tmp;
            }
          }
        }
      }

      // 将数据添加年份 月份写死
      for(let j=0; j<this.repairTotalContent.length; j++) {
        this.repairTotalContent[j].month = this.yearIndex + '年' + this.repairContent[j].month;
      }

      // 将月份存储到下标数组里，后面通过下标数组替换假数据
      for(let k=0; k<obj.length; k++) {
        this.repairTotalData[k] = obj[k].month-1;
      }

    },
    // 获得滚动条的位置
    obtainScroll() {
      let scrollTop = document.getElementsByClassName('scrollClass')[0].scrollTop;
      let clientHeight = document.getElementsByClassName('scrollClass')[0].clientHeight;
      let scrollHeight = document.getElementsByClassName('scrollClass')[0].scrollHeight;

      if (scrollTop + clientHeight >= scrollHeight - 10) {//判断滚动条是否滚动到底部
        if(this.pageNow<this.pageIndex) {
          let tmpData = this.data2.concat(this.pageData[this.pageNow]);
          this.data2 = tmpData;
          this.pageNow = this.pageNow + 1;
        }
      }

      // 监听右侧表格滚动条出现
      if(document.getElementsByClassName('scrollClass')[0].scrollHeight) {
        this.scrollTap.right = true
      } else {
        this.scrollTap.right = false
      }
    },
    // 监听左侧表格滚动条出现
    changeTable() {
      if(document.getElementsByClassName('leftClass')[0].scrollHeight) {
        this.scrollTap.left = true
      } else {
        this.scrollTap.left = false
      }
    }
  },
  mounted() {
    this.yearIndex = new Date().getFullYear() +""
    this.initData();
    // 给左右两个表，分别添加滚动
    $("div.mainRightTable>div.ivu-table-wrapper>div.ivu-table>div.ivu-table-body").addClass("scrollClass");
    $("div.mainLeftTable>div.ivu-table-wrapper>div.ivu-table>div.ivu-table-body").addClass("leftClass");
    document.getElementsByClassName('scrollClass')[0].addEventListener("scroll", this.obtainScroll, true);
    document.getElementsByClassName('leftClass')[0].addEventListener("scroll", this.changeTable, true);
  },
  created() {
    // this.$app.post("/identity");
  }

};
</script>
