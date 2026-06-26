<style lang="less" scoped>
// @import "./meetuserstatist.less";
.meetStatist {
    // display: flex;
    // width: 100%;
    // height: 100%;

    .meetCategory {
        width: 17%;
        background-color: #fff;
        height: 100%;

        .categoryTitle {
            padding: 14px 16px;
            font-size: .93rem;
            font-weight: 600;
            border-bottom: 1px solid #f0f0f0;
        }

        .categoryTree {
            // height: 96%;
            background-color: #fff;
            // overflow: auto;
            .treecontent {
                height: 100%;
                padding: 16px;
                padding-left: 1.2rem;
                line-height: 1.5rem;

                .easyTree{
                    overflow: auto;
                    height: 100%;

                    /deep/.vue-recycle-scroller__item-wrapper{
                    overflow: visible;
                    }
                    /deep/.el-tree-node__content{
                    display: flex;
                    align-items: center;
                    }
                    .leftMenuTree{
                    cursor: pointer;
                    white-space: nowrap;
                    margin-left: 5px;
                    }
                    .MenuTreeActive{
                    color: #2d8cf0;
                    }
                }
            }
        }
    }

    .meetPersonal {
        margin-left: .8%;

        .personalTitle {
            display: flex;
            justify-content: space-between;
            padding: 9px 16px;
            border-bottom: 1px solid #f0f0f0;
            background-color: #fff;

            div {
                Button {
                    width: 2.6rem;
                    height: 2rem;
                    //margin-right: -.2rem;
                }
                .buttonPrimary {
                    border-top-right-radius: 0;
                    border-bottom-right-radius: 0;
                    margin-right: -.22rem;
                    box-shadow: none;
                }
                .buttonGhost {
                    border-left: none;
                    border-radius: 0;
                    margin-right: -.22rem;
                    box-shadow: none;
                }
                .dataPicker {
                    width: 126px;
                    margin-left: 10px;
                }
            }
        }

        .personalTable {
            padding: 15px;
            // height: 93%;
            background-color: #fff;

            .downButton {
                margin-top: 1.2rem;
                //margin-left: 1.5rem;
            }
        }
    }
}
</style>

<template>
    <!-- 会议统计 -->
    <div class="meetStatist">
        <attend-details :modal="modal" :detailIndex="detailIndex" :detailInfo="detailInfo"
        @upModal="obtainModal"></attend-details>
        <Row type="flex" justify="center" class="advanced-router h100">
            <Col span="4">
                <Card shadow="" class="overY" >
                <p slot="title" style="height: 34px; line-height: 34px">组织架构</p>
                <!-- <Tree
                    class="leftMenuTree"
                    :data="deptTreeData"
                    @on-select-change="getUsersByDept"
                    empty-text="请先添加部门！"
                ></Tree> -->

                <iviewScroll
                    height="610"
                    ref="iviewScroll"
                    :isShowBtn=false
                    :isBtnType=true
                    @getItemId="returnSelect"
                ></iviewScroll>

                </Card>
            </Col>
            <Col span="20">
                <div class="meetPersonal">
                    <div class="personalTitle">
                        <div>
                            <Button :type="buttonType.year" class="buttonPrimary" @click="changeDate('year')">年</Button>
                            <Button :type="buttonType.month" class="buttonGhost" @click="changeDate('month')">月</Button>
                            <Date-picker :value="datatime" ref="detePicker" :type="buttonType.type" :placeholder="buttonType.placeholder"  :clearable='false' :editable='false' class="dataPicker" @on-change="dataChange"></Date-picker>
                        </div>
                        <Input v-model="userSearch" placeholder="人员昵称/人员名称" @keyup.native="personalSearch"
                        style="width: 200px; height: 32px;">
                            <!-- <Button slot="append" icon="ios-search" @click="personalSearch"></Button> -->
                        </Input>
                    </div>
                    <div class="personalTable">
                        <Table id="personalTable" :height="tableHeight" stripe :columns="columns1" :data="data1"></Table>
                        <Row>
                        <Col class="buttonCol" span="3">
                            <Button icon="share" class="downButton" type="primary" @click="sendPersonalData">导出</Button>
                        </Col>
                            <Col span="21">&nbsp;
                            <Row type="flex" justify="end" class="mainFooterR" style="margin-left: 15px;">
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
                            &nbsp;
                            </Col>
                        </Row>
                    </div>
                </div>
            </Col>
        </Row>
    </div>
</template>

<script>
import AttendDetails from './component/attenddetails.vue'
import VueEasyTree from "@/components/vue-easy-tree";
import iviewScroll from "@/components/iviewScroll/iviewScroll";
export default {
    components: {
        AttendDetails,
        VueEasyTree,
        iviewScroll
    },
    data() {
        return {
            tableHeight: window.tableHeight,
            props:{                // 部门数据格式
                children: 'children',
                label: 'title'
            },
            // 年月切换
            buttonType: {
                year: 'primary',
                month: 'ghost',
                type: 'year',
                placeholder: '选择年'
            },
            // 当前被点击的详细
            detailIndex: 0,
            // 组织架构
            deptStructure: [],
            // 获得全部人员信息
            totalInfo: [],
            // 文件名称
            filename: "",
            sheetTitle: "",
            // 当前页数
            pageNo: 1,
            dataTotal: 0,
            currentPage: 1,
            // 每页数量
            pageSize: 50,
            pageSizeOpts:[10,20,30,40,50,200],
            // 用户名称
            userSearch: "",
            // 日期
            datatime: '',
            // 部门id
            deptId: null,
            // 弹出框显示
            modal: false,
            // 数据刷新判断
            dataRefresh: false,
            // 当前详情的userId
            detailUserId: '',
            // 弹框详情信息
            detailInfo: [{}],
            // 表格显示数据
            columns1: [
                // {
                //     title: ' ',
                //     width: 50,
                // },
                {
                    title: '人员名称',
                    key: 'nickname',
                    minWidth: 205,
                },
                {
                    title: '隶属公司',
                    key: 'company',
                    minWidth: 240,
                },
                {
                    title: '人员职位',
                    key: 'userRank',
                    minWidth: 150,
                },
                {
                    title: '出席次数',
                    key: 'attend',
                    width: 90,
                },
                {
                    title: '缺席次数',
                    key: 'absent',
                    width: 90,
                },
                {
                  title: '请假次数',
                  key: 'leave',
                  width: 90,
                },
                {
                    title: '出席率',
                    key: 'attendanceRate',
                    width: 90,
                    render: (h, params) => {
                        return h('div',params.row.attendanceRate + "%")
                    }
                },
                // {
                //     title: '操作',
                //     minWidth: 95,
                //     align: 'center',
                //     render: (h, params) => {
                //         return h('Button',

                //             {
                //                 // h("Button", {
                //                 props: {
                //                     type: "info",
                //                     icon: "document-text",
                //                     size: "small",
                //                     // shape: "circle",
                //                 },
                //                 style: {
                //                     margin: "0 2px",
                //                 },
                //                 on: {
                //                     click: () => {
                //                         this.detailIndex = params.index;
                //                         this.detailUserId = this.data1[params.index].userId;
                //                         this.obtainTotalMeeting();
                //                         this.modal = true;
                //                     }
                //                 },


                //             },'详情')
                //     }
                // }
            ],
            data1: [],
        }
    },
    methods: {
      //翻页
      changePage(page) {
        this.currentPage = page;
        this.obtainTotalInfo();
      },
        // 切换分页数量
        changePageSize(size){
            this.pageSize = size;
            if (this.currentPage == 1) {
                this.obtainTotalInfo();
            }
        },
        // 日期选择器
        changeDate(value) {
            // 点击后获取新的数据
            if(value=='year') {
                this.buttonType.year = 'primary';
                this.buttonType.month = 'ghost';
                this.buttonType.type = 'year';
                this.buttonType.placeholder = '选择年';
                let arr = this.datatime.split('-');
                this.datatime = arr[0];
                this.dataRefresh = true;
                this.obtainTotalInfo();
            } else if(value=='month') {
                this.buttonType.year = 'ghost';
                this.buttonType.month = 'primary';
                this.buttonType.type = 'month';
                this.buttonType.placeholder = '选择月';
                // 重置之前的日期重新选择，防止出现样式问题
                this.$refs.detePicker.focusedDate = new Date(this.datatime + '-01');
                this.datatime = this.datatime + '-01';
                this.dataRefresh = true;
                this.obtainTotalInfo();
            }
        },
        // 获得弹框关闭消息
        obtainModal(val) {
            this.modal = val;
        },
        // 滚动条出现时的处理
        obtainTableWidth() {
            // if(this.data1.length > 10) {
            //     this.columns1[7].width = 85;
            // } else {
            //     this.columns1[7].width = 95;
            // }
        },
        // 日期选择器改变数据
        dataChange(date) {
            this.datatime = date;
            this.dataRefresh = true;
            this.obtainTotalInfo();
        },
        // 输入框检索人员
        personalSearch() {
            this.dataRefresh = true;
            this.$misc.debounce((()=>{
                this.obtainTotalInfo('search');
            }));
        },
        // 点击树节点
        returnSelect(data) {
            this.deptId = data.id;
            this.dataRefresh = true;
            this.obtainTotalInfo();
        },
        // 其他人员的筛选
        personalSelected() {
            let arr = [];
            this.totalInfo.forEach((item,index) => {
                if(item.dptId == '') {
                    arr.push(this.totalInfo[index]);
                }
            })
            this.data1=arr;
        },
        // 获得全部人员信息——分页查询
        obtainTotalInfo(val) {
            var that = this
            let obj = {};
            // 判断数据是否需要刷新
            if(this.dataRefresh) {
                this.pageNo = 1;
            }
            let datatime = this.datatime.split("-");
            let year = this.datatime;
            let startMonth = 1;
            let endMonth = 12;
            if (datatime.length > 1) {
                year = datatime[0];
                startMonth = datatime[1];
                endMonth = datatime[1];
            }
            obj = {
                "search": this.userSearch,
                "year": year,
                "startMonth": startMonth,
                "endMonth": endMonth,
                "pageNo": this.currentPage,
                "pageSize": this.pageSize,
                "departmentId": this.deptId
            }

            this.$app.post('/meetingStatistics/userAttendance',obj)
            .then(res => {
                if(res.data.code == 0) {
                    // lastPage 比对最后一页，判断数据是否加载完毕
                    this.totalInfo = res.data.data.records;
                    this.totalInfo.forEach((item,index) => {
                        this.dataIntegration(item,index);
                        this.totalInfo[index].attend = item.signInCount + '次';
                        this.totalInfo[index].absent = item.absentCount + '次';
                        this.totalInfo[index].leave = item.askOffCount + '次';

                    })
                    this.lastPage = res.data.data.current;
                    this.data1 = this.totalInfo;
                    this.dataTotal = res.data.data.total;
                        // 在滚动条出现的时候修改大小
                    this.obtainTableWidth();
                }

            })
        },
        // 获得个人的所有会议信息
        obtainTotalMeeting() {
            this.$app.post('/meetingUserStatistics/getUserAttendInfoByUserId',{
                'userId': this.detailUserId,
                'datatime': this.datatime
            }).then(res => {
                this.detailInfo = res.data.data;
                res.data.data.forEach((item,index) => {
                    item.dueTime = new Date(item.openTime).getTime();
                    let arr = item.openTime.split("-");
                    let arr2 = arr[2].split(' ');
                    let str = arr[0] + '年' + parseInt(arr[1]) + '月' + parseInt(arr2[0]) + '日' + ' ' + arr2[1];
                    this.detailInfo[index].openTime = str;
                    if(item.lev != undefined && item.lev != 0) {
                        this.detailInfo[index].attend = '请假';
                    } else if(item.attend == undefined || item.attend == 0) {
                        this.detailInfo[index].attend = '缺席';
                    }else{
                      this.detailInfo[index].attend = '出席';
                    }
                });
                res.data.data.sort(function (a, b) {
                    return a.dueTime - b.dueTime;
                });
            })
        },
        // 发送员工数据
        sendPersonalData() {
            let datatime = this.datatime.split("-");
            let fileName = this.datatime + "会议统计人员信息";
            let year = this.datatime;
            let startMonth = 1;
            let endMonth = 12;
            if (datatime.length > 1) {
                year = datatime[0];
                startMonth = datatime[1];
                endMonth = datatime[1];
                fileName = year + "年" + datatime[1] + "月" + "会议统计人员单月信息";
            }
      
            let obj = {
                "year": year,
                "startMonth": startMonth,
                "endMonth": endMonth,
                "departmentId": this.deptId,
                "search": this.userSearch,
            }
            this.$app.postFiles("/meetingStatistics/userAttendance/export", obj , fileName + ".xls");
        },
        // 将数据进行整合（注：出席率 = 出席次数/（请假次数+缺席次数+出席次数））
        dataIntegration(item,index) {
            if(item.leave == ''){
              this.totalInfo[index].leave = 0;
            }
            if (item.attend == ''){
              this.totalInfo[index].absent = 0;
            }
            if(item.attend == '') {
                this.totalInfo[index].attend = 0;
                this.totalInfo[index].attendRate = '0.00%'
            }else {
              if (item.leave==0 && item.attend==0){
                this.totalInfo[index].attendRate = '100.00%'
              }else{
                this.totalInfo[index].attendRate = ((item.attend/(item.attend+item.leave+item.absent))*100).toFixed(2)+"%";
              }
            }
        },
        // 获得滚动条的位置
        handleScroll() {
            let scrollTop = document.getElementsByClassName('ivu-table-body')[0].scrollTop;
            let clientHeight = document.getElementsByClassName('ivu-table-body')[0].clientHeight;
            let scrollHeight = document.getElementsByClassName('ivu-table-body')[0].scrollHeight;
            if (scrollTop + clientHeight === scrollHeight) {//判断滚动条是否滚动到底部
                // 重新获取人员信息
                if(this.dataRefresh) {
                    this.pageNo = 1;
                }
                if(this.pageNo < this.lastPage) {
                    this.pageNo = this.pageNo + 1;
                    this.dataRefresh = false;
                    this.obtainTotalInfo();
                }
            }
        }
    },
    mounted() {
        this.datatime = new Date().getFullYear() + "";  //初始化当前年份
        this.obtainTotalInfo();
        // 给员工表添加滚动
        document.getElementsByClassName('ivu-table-body')[0].addEventListener('scroll', this.handleScroll);
    },
}
</script>

