<template>
  <div>
    <Card>
      <Row slot="title" class="mainHeader">
        <Col span="5">
         在线设备：<span style="color: #00cc66;">{{ onlineDev }}</span>/{{ total }}
        </Col>
        <Col span="19">
          <Row type="flex" justify="end" class="mainHeaderR">
            <Select
              v-model="roomNo"
              placeholder="请选择会议室"
              clearable
              style="width: 200px"
              filterable
              @on-change="searchChange"
            >
              <Option
                v-for="item in meetingRoomList"
                :value="item.roomNo"
                :key="item.roomNo"
                >{{ item.roomName }}</Option
              >
            </Select>
            <Select
              style="width: 150px"
              placeholder="请选择状态"
              clearable
              v-model="status"
              @on-change="searchChange"
            >
              <Option value="0">离线</Option>
              <Option value="1">在线</Option>
            </Select>
            <Select
              style="width: 150px"
              placeholder="请选择类型"
              clearable
              v-model="nodeType"
              @on-change="selectnodeType"
            >
              <Option
                v-for="(item, index) in nodeTypeList"
                :value="item.id"
                :key="index"
                >{{ item.name }}</Option
              >
            </Select>
            <Input
              search
              placeholder="请输入终端编号"
              v-model="nodeNo"
              @on-change="searchChange"
              style="width: 150px"
              clearable
            />
            <Button type="info" @click="refreshModal = true">刷新状态</Button>
            <!-- <Button type="warning"  style="margin-left:15px">清理数据</Button> -->
          </Row>
        </Col>
      </Row>
      <Table
        stripe
        class="padMonitoring"
        :columns="columns1"
        :loading="loading"
        :data="list"
        @on-sort-change="changeSort"
      ></Table>
      <Row class="mainFooter" type="flex" align="middle" justify="center">
        <Col span="24">
          <Row type="flex" justify="end" class="mainFooterR">
            <Page
              :total="total"
              :current="pageNo"
              :pageSize="pageSize"
              @on-change="pageChange"
              @on-page-size-change="sizeChange"
              show-sizer
              :page-size-opts="pageSizeOpts"
            ></Page>
          </Row>
        </Col>
      </Row>
    </Card>
    <Modal
      v-model="refreshModal"
      class-name="vertical-center-modal"
      title="刷新状态"
      @on-ok="refreshStatus"
      @on-cancel="applyModal = false"
    >
      <div class="textStyle">
        <p style="margin-bottom: 10px">
          <Icon type="information-circled" color="#ff9900" size="40"></Icon>
        </p>
        <p style="font-size: 16px">
          您确定刷新当前会议室下设备所有信息平板最新状态?
        </p>
      </div>
    </Modal>
    <!-- <Modal
        v-model="clearModal"
        class-name="vertical-center-modal"
        title="清理数据"
        @on-ok="refreshStatus"
        @on-cancel="clearModal = false">
        <div class="textStyle">
        <p style="margin-bottom:10px"><Icon type="information-circled" color="#ff9900" size="40"></Icon></p>
            <p style="font-size:16px"> 您确定清理数据吗?</p>
        </div>
    </Modal> -->
    <Modal v-model="detailsModal" title="详情" width="800">
      <div class="detailCotentwo">
         <p>基础信息</p>
         <Row>
          <Col span="12" >
            <dl>
            <dt>序列号：</dt>
            <dd>{{ details.serialId && details.serialId!='unknown' ? details.serialId : "--" }}</dd>
          </dl>
          <dl>
            <dt>终端地址：</dt>
            <dd>{{ details.nodeMac ? details.nodeMac : "--" }}</dd>
          </dl>
          <dl>
            <dt>终端编号：</dt>
            <dd>{{ details.nodeNo ? details.nodeNo : "--" }}</dd>
          </dl>
          <dl>
            <dt>系统版本：</dt>
            <dd>
              {{ details.releaseVersion ? details.releaseVersion : "--" }}
            </dd>
          </dl>
          </Col>
          <Col span="12" >
          <dl>
            <dt>型号：</dt>
            <dd>{{ moreInformation.model ? moreInformation.model : "--" }}</dd>
          </dl>
          <dl>
            <dt>生产厂商：</dt>
            <dd>
              {{
                moreInformation.manufacturer
                  ? moreInformation.manufacturer
                  : "--"
              }}
            </dd>
          </dl>
         
          <dl>
            <dt>系统SDK版本：</dt>
            <dd>
              {{
                moreInformation.sdkVersion ? moreInformation.sdkVersion : "--"
              }}
            </dd>
          </dl>
          <dl>
            <dt>CPU信息：</dt>
            <dd>{{ details.cpuInfo ? details.cpuInfo : "--" }}</dd>
          </dl>
          </Col>
         </Row>
       
        <p>设备信息</p>
        <Row>
          <Col span="12">
            <dl>
            <dt>设备类型：</dt>
            <dd>
              {{
                details.nodeType == 1
                  ? "升降机"
                  : details.nodeType == 2
                  ? "大屏"
                  : details.nodeType == 3
                  ? "PAD"
                  : details.nodeType == 4
                  ? "门牌"
                  : "--"
              }}
            </dd>
          </dl>
            <dl>
              <dt>设备Ip：</dt>
              <dd>{{ moreInformation.IP ? moreInformation.IP : "--" }}</dd>
            </dl>
              <dl>
                <dt>设备分辨率：</dt>
                <dd>
                  {{ details.displayMetrics ? details.displayMetrics : "--" }}
                </dd>
              </dl>
              <dl>
                <dt>设备时间信息：</dt>
                <dd>
                  {{ details.timeStampString ? details.timeStampString : "--" }}
                </dd>
              </dl>
              <dl>
                <dt>设备语言：</dt>
                <dd>{{ details.language ? details.language : "--" }}</dd>
              </dl>
              <dl>
                <dt>设备状态：</dt>
                <dd>
                  {{
                    details.nodeStatus == 1
                      ? "正常"
                      : details.nodeStatus == 2
                      ? "使用中"
                      : details.nodeStatus == 3
                      ? "故障"
                      : details.nodeStatus == 4
                      ? "禁用"
                      : "--"
                  }}
                </dd>
              </dl>
              <dl>
                <dt>最后更新时间：</dt>
                <dd>
                  {{ details.lastOperateTimeStr ? details.lastOperateTimeStr : "--" }}
                </dd>
              </dl>
          </Col>
          <Col span="12">
          <dl>
            <dt>电量：</dt>
            <dd :class="{ red: details.currentBattery < 20 }">
              {{ details.currentBattery ? details.currentBattery + "%" : "--" }}
            </dd>
          </dl>
          <dl>
            <dt>延时时间：</dt>
            <dd :class="details.status == 1 && Number(details.network) > 0 && Number(details.network) <= 100 ? 'greenColor':details.status == 1 && Number(details.network) > 200 ? 'redColor':'orangeColor'">{{ (details.network && details.status == 1) ? details.network + "ms" : "--" }}</dd>
          </dl>
          <dl>
            <dt>Wifi名称：</dt>
            <dd>{{ details.wifissid && details.status == 1 ? details.wifissid : "--" }}</dd>
          </dl>
          <dl>
            <dt>网络状态：</dt>
            <dd :class="details.status == 1 ? 'greenColor':'redColor'">{{ details.status == 1 ? "在线" : "离线" }}</dd>
          </dl>
          <!-- <dl>
            <dt>内存大小：</dt>
            <dd>{{ details.totalMem ? details.totalMem : "--" }}</dd>
          </dl> -->
          <dl>
            <dt>内存剩余大小：</dt>
            <dd>{{ details.availMem ? details.availMem : "--" }}/{{ details.totalMem ? details.totalMem : "--" }}</dd>
          </dl>
          <!-- <dl>
            <dt>存储大小：</dt>
            <dd>{{ details.totalSpace ? details.totalSpace : "--" }}</dd>
          </dl> -->
          <dl>
            <dt>剩余存储空间：</dt>
            <dd>
              {{ details.availableSpace ? details.availableSpace : "--" }}/{{ details.totalSpace ? details.totalSpace : "--" }}
            </dd>
          </dl>
        </Col>
        </Row>
        
      </div>
      <div slot="footer"></div>
    </Modal>
    <Modal
      v-model="recordsModal"
      title="历史记录"
      width="800"
    >
    <div slot="close">
          <Icon type="ios-close-empty" @click="cancel"></Icon>
      </div>
      <div class="searchBox">
        <DatePicker
          type="datetime"
          v-model="beginTime"
          placeholder="请选择时间"
          format="yyyy-MM-dd HH:mm"
          @on-change="datepickerChange"
          @on-clear="clearAndSearch"
          style="width: 240px"
        ></DatePicker>
      </div>
      <Table stripe  height="570" class="padMonitoring" :columns="columns2" :data="recordData" size="small"></Table>
      <Row class="mainFooter">
        <Col span="24">
          <Row type="flex" justify="end" class="mainFooterR">
            <Page
              :total="recordTotal"
              :current="currentPage"
              :pageSize="recordSize"
              @on-change="recordChange"
              show-sizer
              @on-page-size-change="changePageSize"
              :page-size-opts="recordSizeOpts"
            ></Page>
          </Row>
        </Col>
      </Row>
      <div slot="footer"></div>
    </Modal>
  </div>
</template>
<script>
export default {
  data() {
    return {
      // 监控列表分页
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      pageNo: 1,
      total: 1,
      // 历史记录分页
      recordSize: 50,
      recordSizeOpts:[10,20,30,40,50,200],
      currentPage: 1,
      equmonitoringID: "", //设备pkid
      recordTotal: 1,
      beginTime: "",
      endTime: "",
      sort: "", //字段排序
      rule: "", //升序降序
      roomNo: "",
      status: "",
      nodeNo: "",
      nodeType: "",
      nodeTypeList: [],
      loading: false,
      refreshModal: false,
      detailsModal: false,
      recordsModal: false,
      clearModal: false,
      details: {},
      dateSearch:[],
      moreInformation: {},
      columns1: [
       {
          title: "网络状态",
          key: "status",
          width:110,
          align:"center",
          sortable: true,
          sortMethod: (a, b, type) => {
            // 解决网络状态乱动的问题，其他列都好的
          },
          render: (h, params) => {
            let status = params.row.status;
            return h("Icon",{
                props: {
                        type: "android-radio-button-on",
                        size:16,
                        color: status==1?"#00cc66":"#ff3300",
                      },

            });
          },
        },
        {
          title: "终端编号",
          key: "nodeNo",
          width:110,
        },
        {
          title: "使用人员",
          key: "userName",
          width:110,
        },
        // {
        //   title: "设备Ip",
        //   key: "nodeIp",
        //   width:120,
        // },
        {
          title: "设备类型",
          key: "nodeType",
          width:110,
          render: (h, params) => {
            const row = params.row;
            let text = "";
            switch (row.nodeType) {
              case 1:
                text = "升降机";
                break;
              case 2:
                text = "大屏";
                break;
              case 3:
                text = "PAD";
                break;
              // case 4:
              //   text = "门牌";
              //   break;
              // case 5:
              //   text = "电视机";
              //   break;
              // case 6:
              //   text = "桌牌";
              //   break;
              // case 8:
              //   text = "升降麦杆";
              //   break;
              // case 9:
              //   text = "墨水屏";
              //   break;
              // case 10:
              //   text = "linux桌牌";
              //   break;
              // case 13:
              //   text = "WiFi墨水屏";
              //   break;
              // case 888:
              //   text = "固件";
              //   break;
              // default:
              //   text = "无";
              //   break;
            }
            return h("span", text);
          },
        },
        {
          title: "终端地址",
          key: "nodeMac",
          minWidth:150,
        },


        {
          title: "电量",
          key: "currentBattery",
          width:80,
          sortable: true,
          sortMethod: (a, b, type) => {
          },
          render: (h, params) => {
            let currentBattery = params.row.currentBattery;
            if (currentBattery != "") {
              return h("span", [
                currentBattery < 20 ? h(
                      "span",
                      { style: { color: "#ff3300" } },
                      currentBattery + "%"
                    )
                  : h("span", {}, currentBattery + "%"),
              ]);
            }
          },
        },
        {
          title: "延时时间",
          key: "network",
          width:130,
          sortable: true,
          sortMethod: (a, b, type) => {
          },
          render: (h, params) => {
            let network = params.row.network;
            let status = params.row.status;
            if (network != "") {
              if(status==0){
                return h(
                  "span", "--"
                );
              }else if (Number(network) > 0 && Number(network) <= 100) {
                return h(
                  "span",
                  { style: { color: "#00cc66" } },
                  network + "ms"
                );
              } else if (Number(network) > 100 && Number(network) <= 200) {
                return h(
                  "span",
                  { style: { color: "#ff9900" } },
                  network + "ms"
                );
              } else {
                return h(
                  "span",
                  { style: { color: "#ff3300" } },
                  network + "ms"
                );
              }
            } else {
              return h(
                  "span", "--"
                );
            }
          },
        },
        // {
        //     title:'内存剩余可用大小',
        //     key:'availMem',
        //     sortable: true,
        //     render:(h,params) => {
        //         let value = params.row.availMem
        //         if(value!=""){
        //             let Megabyte =  this.byteConversion(value)
        //             return h("span",{},Megabyte + 'G')
        //         }
        //     }
        // },
        {
          title: "剩余存储空间",
          key: "availableSpace",
          minWidth:140,
          sortable: true,
          sortMethod: (a, b, type) => {
          },
          render: (h, params) => {
            let rowData = params.row;
            if (rowData != "") {
              // let Megabyte = this.byteConversion(rowData.availableSpace);
              // let totalSpace = this.byteConversion(rowData.totalSpace)
              return h("span", rowData.availableSpace+ "/" + rowData.totalSpace);
            }
          },
        },
        {
          title: "Wifi名称",
          key: "wifissid",
          minWidth:110,
          render:(h,params) =>{
            let wifissid = params.row.wifissid;
            let status = params.row.status;
            if(status==0){
                return h(
                  "span", "--"
                )} else {

                  return h("span",wifissid=='<unknown ssid>'|| wifissid==''?'--' :wifissid )
                }
          }
        },
        {
          title: "最后更新时间",
          key: "lastOperateTimeStr",
          sortable: true,
          minWidth: 150,

        },
        {
          title: "操作",
          key: "action",
          align: "center",
          width: 215,
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
           
            return h("div", [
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
                        this.details = params.row;
                        this.detailsModal = true;
                        let moreInformation = params.row.moreInformation;
                        if (moreInformation != "") {
                          this.moreInformation = JSON.parse(moreInformation);
                        }
                       
                        if(this.details.wifissid == "<unknown ssid>"){
                          this.details.wifissid = '--'
                        }
                      
                      
                      },
                    },
                  },'详情'),
              //   ]
              // ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "历史记录",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "ios-list-outline",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.recordsModal = true;
                        this.equmonitoringID = params.row.pkid;
                        this.getHistoryList();
                      },
                    },
                  },'记录'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: JSON.parse(params.row.moreInformation).manufacturer == 'LENOVO' ? '不支持此功能' : params.row.ext1==''?'暂无数据': "MDM状态",
                    placement: "top",
                  },
                },
                // [
                //   h("Button", {
                //     props: {
                //       type: "warning",
                //       icon: "ios-gear-outline",
                //       size: "small",
                //       disabled: params.row.ext1==''
                //       // shape: "circle",
                //     },
                //     style: {
                //       margin: "0 2px",
                //     },
                //     on: {
                //       click: () => {
                //         let datas = params.row.ext1;
                //         if(datas!=''){
                //           this.$router.push({
                //             name: "monitoringState",
                //              // 传递的参数集合
                //           params: {
                //             configData: datas
                //           }
                //           });
                //         }

                //       },
                //     },
                //   },'状态'),
                // ]
              ),
            ]);
          },
        },
      ],
      list: [],
      columns2: [
        {
          title: "设备状态",
          key: "status",
          render: (h, params) => {
            let status = params.row.status;
            return h("span", [
              status == 1
                ? h(
                    "Tag",
                    {
                      props: {
                        type: "border",
                        color: "green",
                      },
                    },
                    "在线"
                  )
                : h(
                    "Tag",
                    {
                      props: {
                        type: "border",
                        color: "red",
                      },
                    },
                    "离线"
                  ),
            ]);
          },
        },
        {
          title: "延时时间",
          key: "network",
          sortable: true,
          render: (h, params) => {
            let network = params.row.network;
            let status = params.row.status;
            if (network != "") {
              if(status==0) {
                return h(
                  "span", "--"
                );
              } else if (Number(network) > 0 && Number(network) <= 100) {
                return h(
                  "span",
                  { style: { color: "#00cc66" } },
                  network + "ms"
                );
              } else if (Number(network) > 100 && Number(network) <= 200) {
                return h(
                  "span",
                  { style: { color: "#ff9900" } },
                  network + "ms"
                );
              } else {
                return h(
                  "span",
                  { style: { color: "#ff3300" } },
                  network + "ms"
                );
              }
            } else {
              return h(
                  "span", "--"
                );
            }
          },
        },
        {
          title: "Wifi名称",
          key: "wifissid",
        },
        {
          title: "更新时间",
          key: "fillTimeStr",
        },
      ],
      recordData: [],
      timer:null,
      onlineDev:0,
    };
  },
  created(){
    this.getLists();
  },
  mounted() {
   this.timer = setInterval(() => {
      this.getLists();
    }, 30000);
    this.getnodeType(); //终端类型
  },
  beforeDestroy(){
    clearInterval(this.timer)
    this.timer = null
  },
  computed: {
    meetingRoomList() {
      return this.$store.state.app.meetingRoomList;
    },
  },
  methods: {
    // 获取列表
    getLists() {
      const params = {
        pageSize: this.pageSize,
        pageNo: this.pageNo,
        sort: this.sort,
        rule: this.rule,
        nodeNo: this.nodeNo,
        status: this.status,
        roomNo: this.roomNo,
        nodeType: this.nodeType + "",
      };
      this.$app.post("/node/equMonitoringList", params).then((res) => {
        if (res.data.code == 0) {
          this.onlineDev = 0
          this.list = res.data.data.records;
          this.list.forEach((item) => {
            item.nodeNo = item.node.nodeNo;
            item.nodeStatus = item.node.nodeStatus; 
            item.eqNo = item.node.eqNo;
            item.nodeType = item.node.nodeType;
            if(item.status == 1){
              this.onlineDev++ 
            }
            if (item.moreInformation != "") {
              item.nodeIp = JSON.parse(item.moreInformation).IP;
            } else {
              item.nodeIp = ""
            }
            // 单位格式化 
            // console.log(item.availMem,item.totalMem,item.totalSpace,item.availableSpace)
            item.availMem = this.byteConversion(Number(item.availMem));
            item.totalMem = this.byteConversion(Number(item.totalMem));
            item.totalSpace = this.byteConversion(Number(item.totalSpace));
            item.availableSpace = this.byteConversion(Number(item.availableSpace));
            item.timeStampString = this.timestampToTime(Number(item.timeStampString));
          });
          this.total = res.data.data.total;
        } else {
          this.$Message.error(res.data.msg);
        }
        this.loading = false;
      });
    },
    getnodeType() {
      this.$app
        .post("/node/typeList?a=" + Math.random(), {})
        .then((response) => {
          if (response.data.code == 0) {
            this.nodeTypeList = response.data.data;
          } else {
          }
        });
    },

    searchChange() {
      this.$misc.debounce(this.getLists);
    },
    selectnodeType(val) {
      this.nodeType = val ? val : ""
      this.getLists();
    },
    // 计算单位换算 b转M或G
    byteConversion(fileSize) {
      let sizes = ["B", "KB", "MB", "GB", "TB"];
      let i = 0;
      if (fileSize < 1024) {
        return fileSize.toFixed(2) + sizes[0];
      }
      while (fileSize / 1024 > 1) {
        fileSize = fileSize / 1024;
        i++;
      }
      return fileSize.toFixed(2) + sizes[i];
    },
    // 升降排序
    changeSort(item) {
      // 排除order == normal
      if (item.order === "asc" || item.order === "desc") {
        // 修改lastOperateTimeStr排序字段
        if (item.key == "lastOperateTimeStr") {
          item.key = "last_operate_time";
        } else{
          // 其余排序字段由驼峰改为下划线
          item.key = item.key.replace(/[A-Z]/g, (match) => '_' + match.toLowerCase());
        }
        this.sort = item.key;
        this.rule = item.order;
        this.getLists();
      }
    },
    //监控列表分页
    pageChange(page) {
      this.loading = true;
      this.checkedData = []; //分页点击时清空选择的行
      this.pageNo = page;
      this.getLists();
    },
    //改变每页数
    sizeChange(size) {
      this.loading = true;
      this.pageSize = size;
      if (this.pageNo == 1) {
        this.getLists();
      }
    },
    // 更新记录
    getHistoryList() {
      const params = {
        pageSize: this.recordSize,
        pageNo: this.currentPage,
        equmonitoringID: this.equmonitoringID,
        beginTime: this.beginTime,
        // endTime: this.endTime,
      };
      this.$app.post("node/equMonitoringHistoryList", params).then((res) => {
        if (res.data.code == 0) {
          var list=res.data.data.records

          list.forEach(function(item){
            if(item.wifissid=="<unknown ssid>" || item.wifissid==""){
              item.wifissid="--"
            }
          })

          this.recordData = list;
          this.recordTotal = res.data.data.total;
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    datepickerChange(openTime) {
      this.beginTime = openTime;
      // if (openTime.length == 2) {
      //   this.beginTime = openTime[0];
      //   if (typeof openTime[1] == "undefined") {
      //     this.endTime = "";
      //   } else {
      //     this.endTime = openTime[1];
      //   }
      // }
      this.currentPage = 1
      this.getHistoryList();
    },
    //清空日期
    clearAndSearch() {
      this.beginTime = "";
      this.getHistoryList();
    },
    // 更新记录分页
    recordChange(val) {
      this.currentPage = val;
      this.getHistoryList();
    },
    // 切换分页数量
    changePageSize(size){
      this.recordSize = size;
      if (this.currentPage == 1) {
        this.getHistoryList();
      }
    },
    cancel() {
      this.beginTime = ""
      this.endTime = ""
      this.recordsModal = false;
      this.currentPage = 1;
      this.getHistoryList();
    },
    timestampToTime(timestamp) {
      var date = new Date(timestamp); //时间戳为13位的话不需乘1000
      const y = date.getFullYear();
      let m = date.getMonth() + 1;
      m = m < 10 ? "0" + m : m;
      let d = date.getDate();
      d = d < 10 ? "0" + d : d;
      let h = date.getHours();
      h = h < 10 ? "0" + h : h;
      let mi = date.getMinutes();
      mi = mi < 10 ? "0" + mi : mi;
      let se = date.getSeconds();
      se = se < 10 ? "0" + se : se;

      return y + "-" + m + "-" + d + " " + h + ":" + m +":" + se;
    },
    // 清理数据
    clearData() {
      this.$app.post("node/deleteEquMonitoringHistory").then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("清除成功");
          this.getHistoryList();
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    // 刷新状态
    refreshStatus() {
      const clientType = this.$store.state.app.enums.clientType;
      this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
        "getDeviceInfo",
        null,
        this.roomNo,
        null,
        null,
        null,
        [clientType.ELEVATOR, clientType.PAD],
        "Allow"
      );
      setTimeout(() => {
        this.getLists();
      }, 2000);
    },
  },
};
</script>
<style lang="less">
.padMonitoring {
  :global(.ivu-table-cell) {
    & > span {
      display: inline-block !important;
      overflow: initial;
    }
  }
}
.vertical-center-modal {
  display: flex;
  align-items: center;
  justify-content: center;

  .ivu-modal {
    top: 0;
  }
}
.textStyle {
  text-align: center;
  margin: 20px auto;
}
.searchBox {
  display: flex;
  justify-content: end;
  padding-bottom: 14px;
}
.detailCotentwo {
  p{
    display: block;
    color: #333;
    font-size: 15px;
    &::before{
      content: "";
      width: 2px;
      height: 14px;
      background: #2097F3;
      display: inline-block;
      vertical-align: middle;
      margin-right: 10px;
    }
  }
  dl {
    display: flex;
    padding: 14px 0;
    dt {
      flex-grow: 0;
      color: #999;
      font-size: 14px;
      min-width: 100px;
      text-align: right;
      padding-right: 5px;
    }
    dd {
      flex-grow: 1;
      color: #666;
      font-size: 14px;
      letter-spacing: 1px;
      word-break: break-all;
      & > .fileList {
        padding: 5px 0;
        display: flex;
        .fileTitle {
          width: 400px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
          flex-grow: 1;
          flex-shrink: 1;
        }
      }
    }
    .greenColor{
      color: #00cc66;
    }
    .redColor{
      color: #ff3300;
    }
    .orangeColor{
      color: #ff9900;
    }
  }
}
</style>
