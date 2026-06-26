<template>
  <div class="mainPage">
    <Card dis-hover class="mainPageCard">
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button
              v-has="'addPer'"
              type="primary"
              icon="plus"
              @click="addAiClick"
              class="mr10"
              >添加</Button
            >
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">
            <Input
              v-model.trim="outSearchStr"
              search
              placeholder="请输入名称查询"
              @on-change="outSearchList"
              @on-clear="outSearchList"
              clearable
              style="width: 200px"
            />
          </Row>
        </Col>
      </Row>
      <Row justify="center" align="middle" class="advanced-router">
        <Table
          ref="table"
          stripe
          :columns="outColumns"
          :data="outTableData"
          @on-selection-change="outHandleRowChange"
        >
          <!-- <template slot-scope="{ row, index }" slot="isShow">
                <span :style="{color: row.isShow == 1 ? '#19be6b' : '#b4b4b4'}">{{row.isShow == 1 ? '已应用' : '未应用'}}</span>
              </template>
              <template slot-scope="{ row, index }" slot="action">
                <Tooltip v-has="'loadPer'" content="编辑" transfer>
                  <Button type="success" @click="aiEditClick(row)" style="margin-right:5px;" size="small" icon="md-create" shape="circle"></Button>
                </Tooltip>
                <Tooltip v-has="'delPer'" content="删除" transfer>
                  <Poptip confirm title="是否删除？" placement="left" transfer @on-ok="outDelRows([row.id]);">
                    <Button shape="circle" icon="md-trash" style="margin-right:5px;" type="error" size="small"></Button>
                  </Poptip>
                </Tooltip>
              </template>

              <template slot-scope="{ row, index }" slot="status">
                <i-switch v-has="'statusOpenClose'"  size="large" v-model="row.status === 1" @on-change="v=>statusChange(v,row)">
                  <span slot="open">启用</span>
                  <span slot="close">禁用</span>
                </i-switch>
              </template>
              <template slot-scope="{ row, index }" slot="taskType">
                <span v-if="row.taskType==1" style="color:green;">开机</span>
                <span v-if="row.taskType==2" style="color:red;">关机</span>
              </template>
              <template slot-scope="{ row, index }" slot="taskTime">
                <span v-if="row.isCycle==0">{{row.taskTime}}</span>
                <span v-if="row.taskType==1">{{row.taskTime}}</span>
              </template> -->
        </Table>
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                title="是否删除选中的任务？"
                placement="top"
                transfer
                @on-ok="outDeletechecked"
                @on-cancel="cancel"
              >
                <Button
                  type="error"
                  icon="ios-trash"
                  :disabled="outSelectData.length==0" 
                  >删除</Button
                >
              </Poptip>
            </Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              维护设备开关机等日常任务
            </Row>
          </Col>
          <Col span="7">
            <Row type="flex" justify="end" class="mainFooterR">
              <Page
                :total="outPage.pageTotal"
                :current="outPage.sysPage"
                :page-size="outPage.sysRows"
                :page-size-opts="pageSizeOpts"
                @on-change="outHandlePage"
                @on-page-size-change="outPageSizeChange"
                show-sizer
              ></Page>
            </Row>
          </Col>
        </Row>
      </Row>
    </Card>
    <!-- </TabPane> -->
    <!-- </Tabs> -->

    <!-- 弹框 -->
    <Modal
      :title="isAiEdit ? '编辑' : '添加'"
      v-model="isAiModal"
      :mask-closable="false"
      width="900"
    >
      <Form
        ref="formDataRef"
        :model="formData"
        :rules="formDataRules"
        :label-width="100"
      >
        <FormItem label="任务名称：" prop="taskName">
          <Input
            v-model="formData.taskName"
            placeholder="请输入任务名称"
          ></Input>
        </FormItem>
        <FormItem label="是否周期：">
          <i-switch v-model="formData.isCycle" size="large">
            <span slot="open">是</span>
            <span slot="close">否</span>
          </i-switch>
        </FormItem>
        <FormItem label="日期：" prop="taskTime">
          <TimePicker
            format="HH:mm"
            placeholder="请选择时间"
            v-if="formData.isCycle"
            :value="formData.taskTime"
            @on-change="changeDate"
            :editable="false"
          ></TimePicker>
          <DatePicker
            type="datetime"
            :options="options3"
            format="yyyy-MM-dd HH:mm"
            placeholder="请选择日期"
            v-else
            :value="taskDate"
            @on-change="changeDate"
            :editable="false"
          ></DatePicker>
        </FormItem>
        <FormItem label="周期：" v-if="formData.isCycle">
          <CheckboxGroup v-model="taskNum">
            <Checkbox label="1">周一</Checkbox>
            <Checkbox label="2">周二</Checkbox>
            <Checkbox label="3">周三</Checkbox>
            <Checkbox label="4">周四</Checkbox>
            <Checkbox label="5">周五</Checkbox>
            <Checkbox label="6">周六</Checkbox>
            <Checkbox label="7">周日</Checkbox>
          </CheckboxGroup>
        </FormItem>
        <FormItem label="任务类型">
          <RadioGroup v-model="formData.taskType">
            <Radio label="1">开机</Radio>
            <Radio label="2">关机</Radio>
          </RadioGroup>
        </FormItem>
        <FormItem label="设备：">
          <div class="imitateIpt" @click="addPublicClick">
            <div
              class="tag"
              @click.stop
              v-for="(item, index) of chooseRoomNodeList"
              :key="index"
            >
              <!--增加选择的门牌设备会议室信息-->
              <span class="tag-txt">{{ item.roomNo }}</span>
              <!--查询对象数据更变，获取对象中的数据-->
              <span class="tag-centre">{{ item.node.nodeName }}</span>
              <!--查询对象数据更变，获取对象中的数据-->
              <span class="tag-number">{{ item.node.mac }}</span>
              <Icon
                type="close"
                size="12"
                class="tag-close"
                @click="delNodeList(index)"
              ></Icon>
            </div>

            <div class="add-public footer-txt-btn" @click="addPublicClick">
              <div class="add-public-content">
                <Icon type="md-add-circle" color="#039BE4" :size="16" /><span
                  >添加设备</span
                >
              </div>
            </div>

            <div
              class="clear-btn footer-txt-btn"
              @click.stop="clearPublicClick"
            >
              <div class="add-public-content">
                <Icon type="ios-close-circle" :size="16" />
                <span>清空</span>
              </div>
            </div>
          </div>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button type="text" @click="aiModalCancel">取消</Button>
        <Button type="primary" @click="aiModalOk">确定</Button>
      </div>
    </Modal>

    <Modal
      class="public-modal"
      v-model="publicModal"
      title="选择设备"
      width="900"
      @on-ok="publicOk"
    >
      <Row class="public-modal-head">
        <Col span="18" style="height: 45px">
          <!-- <Select
                v-model="nodeType"
                clearable
                placeholder="请选择设备种类"
                @on-change="getAiPublic"
                style="width:150px; float: left; margin-right: 10px">
                <Option
                  v-for="item in nodeTypeList"
                  :value="item.type"
                  :key="item.type"
                >{{ item.typeName }}</Option>
              </Select> -->
          <roomreaCascader @change="roomChange"></roomreaCascader>
        </Col>
        <Col span="6">
          <Input
            search
            enter-button="搜索"
            v-model="nodeTypeSearch"
            @on-change="getAiPublic"
            placeholder="请输入搜索内容"
          />
        </Col>
      </Row>

      <div class="public-modal-body">
        <template v-for="(item, index) of roomAiNodeList">
          <div
            :key="index"
            :class="{
              tag: true,
              'public-modal-tag': true,
              active: item.isSelect == 1 ? true : false,
            }"
            @click="nodelistClick(index)"
          >
            <!--增加选择的门牌设备会议室信息-->
            <span class="tag-txt">{{ item.roomNo }}</span>
            <!--查询对象数据更变，获取对象中的数据-->
            <span class="tag-centre">{{ item.node.nodeName }}</span>
            <!--查询对象数据更变，获取对象中的数据-->
            <span class="tag-number">{{ item.node.mac }}</span>
          </div>
        </template>
      </div>
    </Modal>
  </div>
</template>
<script>
import roomreaCascader from "./components/roomreaCascader.vue";
export default {
  components: {
    roomreaCascader,
  },
  data() {
    const taskTimeValidate = (rule, value, callback) => {
      if (this.formData.isCycle) {
        if (!this.formData.taskTime) {
          callback(new Error("请选择时间"));
        }
      } else {
        console.log(this.taskDate);
        if (new Date(this.taskDate).getTime() < new Date().getTime()) {
          callback(new Error("时间不能小于当前时间"));
        }
        if (!this.taskDate) {
          callback(new Error("请选择时间"));
        }
      }
      callback();
    };
    return {
      roomAiNodeList: [], //智能设备渲染数据
      nodeTypeSearch: "", //设备搜索内容
      nodeTypeList: [
        // {
        //   label: "会控",
        //   value: 1
        // },
        // {
        //   label: "门牌",
        //   value: 2
        // },
        // {
        //   label: "预约屏",
        //   value: 3
        // },
        // {
        //   label: "导览屏",
        //   value: 4
        // }
      ],
      nodeType: null,
      publicModal: false,
      chooseRoomNodeList: [], //已选中智能设备
      tableMaxHeight: 710, //表格最大高度

      isAiModal: false, //语录编辑添加模态框
      isAiEdit: false, //语录是否为编辑状态还是添加状态

      outSearchStr: "", //查询输入框内容
      outTableData: [], //表格数据
      outSelectData: [], //选择的表格
      outPage: {
        pageTotal: 0, //总体数
        sysPage: 1, //当前页
        sysRows: 50, //每页数
      },
      pageSizeOpts:[10,20,30,40,50,200],
      taskNum: [],
      taskDate: "",

      //语录表单data数据
      formData: {
        id: "",
        isCycle: false,
        taskName: "",
        taskTime: "",
        taskDate: "",
        taskType: "1",
        taskCycles: [],
      },
      formDataRules: {
        taskName: [
          { required: true, message: "请输入任务名称", trigger: "blur" },
        ],
        taskTime: [{ validator: taskTimeValidate, trigger: "change" }],
      },

      outColumns: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "任务名称",
          key: "taskName",
          ellipsis: true, // 超出宽度部分省略
          align: "center",
        },
        {
          title: "时间",
          slot: "taskTime",
          width: 150,
          align: "center",
          render: (h, params) => {
            var arr = params.row; //数据数组
            console.log(arr);
            if (arr.isCycle == 1) {
              var taskCycle = arr.taskCycle.split(",");
              var newArr = [];
              console.log(taskCycle);
              if (taskCycle.length == 7 || taskCycle == 0) {
                newArr.push("每天");
              } else {
                taskCycle.forEach((a) => {
                  console.log(a);
                  if (a == "1") {
                    newArr.push("周一");
                  } else if (a == "2") {
                    newArr.push("周二");
                  } else if (a == "3") {
                    newArr.push("周三");
                  } else if (a == "4") {
                    newArr.push("周四");
                  } else if (a == "5") {
                    newArr.push("周五");
                  } else if (a == "6") {
                    newArr.push("周六");
                  } else {
                    newArr.push("周日");
                  }
                });
              }

              // return h('div',arr.taskTime);
              console.log(+" " + newArr.join(","));
              return h("div", [
                h("div", arr.taskTime.split(" ")[1]),
                h("div", newArr.join(",")),
              ]);
            } else {
              return h("div", arr.taskTime);
            }
          },
        },
        {
          title: "CRON",
          key: "taskCron",
          align: "center",
        },
        {
          title: "任务",
          ellipsis: true, // 超出宽度部分省略
          width: 100,
          render: (h, params) => {
            let that = this;
            const row = params.row;
            let color = "";
            let text = "";
            switch (row.taskType) {
              case 1:
                color = "green";
                text = "开机";
                break;
              case 2:
                color = "red";
                text = "关机";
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
          title: "状态",
          width: 100,
          render: (h, params) => {
            let that = this;
            return h(
              "i-switch",
              {
                props: {
                  value: params.row.status == 1 ? true : false,
                  size: "large",
                },
                on: {
                  input: (value) => {
                    params.status = value;
                  },
                  "on-change": (v) => that.statusChange(v, params.row),
                  // change:(sta)=>{
                  //   that.statusChange(sta,params)
                  // }
                },
                vHas: "statusOpenClose",
              },
              [
                h(
                  "span",
                  {
                    slot: "open",
                    props: {
                      size: "large",
                    },
                  },
                  "启用"
                ),
                h(
                  "span",
                  {
                    slot: "close",
                    props: {
                      size: "large",
                    },
                  },
                  "禁用"
                ),
              ]
            );
          },
        },
        {
          title: "操作",
          slot: "action",
          width: 140,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            let that = this;
            return h("div", [
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改",
              //       placement: "top",
              //     },
              //   },
              //   [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "edit",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        that.aiEditClick(params.row);
                      },
                    },
                  },'修改'),
              //   ]
              // )
            ]);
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
  methods: {
    // 获取设备类型
    // getNodeType(){
    //   this.$app.post('/node/getNodeTypeList',{}).then(res=>{
    //     if(res.data.code==0){
    //        this.nodeTypeList=res.data.data
    //     }
    //   })
    // },
    //修改状态
    statusChange(status, row) {
      row.status = status ? 1 : 0;
      this.$app
        .post("/admin/timingTask/updateStatus", {
          id: row.pkid,
          status: status ? 1 : 0,
        })
        .then((res) => {
          if (res.data.code === 100) {
          }
        });
    },
    changeDate(val) {
      if (this.formData.isCycle) {
        this.formData.taskTime = val;
      } else {
        this.taskDate = val;
      }
    },
    nodelistClick(index) {
      this.$set(
        this.roomAiNodeList[index],
        "isSelect",
        this.roomAiNodeList[index].isSelect === 1 ? 0 : 1
      );
      this.$forceUpdate();
      // this.$nextTick(()=>{
      //   this.$set(item,'isSelect',item.isSelect === 1 ? 0 : 1)
      // })

      // item.isSelect = ;
      // console.log(item.isSelect,'etet')
    },
    roomChange(val) {
      this.boardroomIds = val;
      this.getAiPublic();
    },
    getAiPublic() {

      if(!this.$store.state.app.enums.nodeTypeName){
        setTimeout(()=>{
          this.getAiPublic()
        },500)
      }else{
        let typeNamelist = this.$store.state.app.enums.nodeTypeName
        // 更改查询的接口，根据会议室编号集合与查询的设备mac地址获取门牌集合数据
        this.$app.post("/node/selectAllDoorplateList", {
          nodeCategory: this.nodeType,
          search: this.nodeTypeSearch,
          roomNo: this.boardroomIds,
          areaId: this.areaId,
        }).then((res) => {
          if (res.data.code === 0) {
            this.roomAiNodeList = res.data.data;
            this.roomAiNodeList.forEach(item => {
              typeNamelist.forEach(fitem => {
                // 判断类型名称匹配的
                if (item.node.nodeType == fitem.val) {
                  // 替换终端名称信息
                  item.node.nodeName = fitem.name
                }
              })
            })
          }
        });
      }
    },
    publicOk() {
      this.publicModal = false;
      this.chooseRoomNodeList = this.roomAiNodeList.filter(
        (item) => item.isSelect === 1
      );
    },
    addPublicClick() {
      //将已选择默认选中
      this.roomAiNodeList = this.roomAiNodeList.map((item) => {
        item.isSelect = 0;
        this.chooseRoomNodeList.map(({ pkid }) => {
          if (pkid === item.pkid) {
            item.isSelect = 1;
          }
        });
        return item;
      });
      this.publicModal = true;
    },
    //删除智能设备
    delNodeList(index) {
      // this.roomAiNodeList.forEach(obj =>{
      //   if(obj.pkid===this.chooseRoomNodeList[index]){
      //     obj.isSelect=0
      //   }
      // })
      if (this.typeid != 2) {
        this.chooseRoomNodeList.splice(index, 1);
      } else {
      }
    },
    //清空设备
    clearPublicClick() {
      this.chooseRoomNodeList = [];
      this.roomAiNodeList.forEach((obj) => {
        obj.isSelect = 0;
      });
    },

    show(index) {
      this.$router.push({
        name: "noticeInfor",
        query: { noticeId: this.tableData[index].id },
      });
    },

    //语录查询
    outGetDataList() {
      this.$app
        .get("/admin/timingTask/list", {
          search: this.outSearchStr,
          sysPage: this.outPage.sysPage,
          sysRows: this.outPage.sysRows,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.outSelectData = []
            this.outTableData = res.data.data.records;
            this.outPage.pageTotal = res.data.data.total;
          }
        });
    },
    outHandleRowChange(selection, row) {
      this.outSelectData = selection.map((item) => item.pkid);
    },
    //语录条件查询
    outSearchList() {
      (this.outPage.pageNum = 1), this.outGetDataList();
    },
    //添加语录,点击事件
    addAiClick() {
      this.formData.id = null;
      this.$refs["formDataRef"].resetFields();
      this.isAiModal = true;
      this.isAiEdit = false;
      console.log(this.$options.data().formData);
      this.formData = this.$options.data().formData;
      this.chooseRoomNodeList = this.$options.data().chooseRoomNodeList;
      this.taskNum = this.$options.data().taskNum;
      this.taskDate = this.$options.data().taskDate;
    },
    //编辑语录,点击事件
    aiEditClick(row) {
      this.chooseRoomNodeList = [];
      this.$app
        .get("/admin/timingTask/getNodes", {
          id: row.pkid,
        })
        .then((res) => {
          if (res.data.code == 0) {
            console.log(this.roomAiNodeList);
            res.data.data.forEach((item) => {
              this.roomAiNodeList.forEach((en) => {
                if (item.nodeId == en.pkid) {
                  this.chooseRoomNodeList.push(en);
                }
                // console.log(item.nodeId+" "+en.id);
              });
            });
          }
        });

      this.isAiModal = true;
      this.isAiEdit = true;
      this.formData = JSON.parse(JSON.stringify(row));
      this.formData.isCycle = row.isCycle == 1 ? true : false;
      // this.formData.taskCycles=row.taskCycle.split(",")

      if (row.taskCycle) {
        this.taskNum = row.taskCycle.split(",");
      } else {
        this.taskNum = [];
      }
      console.log(row.isCycle);
      if (row.isCycle != 1) {
        this.taskDate = this.formData.taskTime;
        this.formData.taskTime = "";
      } else {
        console.log(this.formData.taskTime.split(" "));
        this.formData.taskTime = this.formData.taskTime.split(" ")[1];
      }
      this.formData.taskType = this.formData.taskType.toString();
      // console.log(this.taskType)
      // console.log(this.formData)
    },

    //添加语录取消
    aiModalCancel() {
      //初始化数据
      this.$refs["formDataRef"].resetFields();
      this.isAiModal = false;
    },
    //语录模态框确认
    aiModalOk() {
      let that = this;
      that.$refs["formDataRef"].validate((valid) => {
        if (valid) {
          let timingNodeList = that.chooseRoomNodeList.map((item) => {
            let json = {};
            json.nodeId = item.pkid;
            return json;
          });
          if (timingNodeList.length == 0) {
            that.$Message.error("请选择设备");
            return;
          }
          // if(this.formData)

          let nowDate = new Date();
          let date = {
            year: nowDate.getFullYear(),
            month: nowDate.getMonth() + 1,
            date: nowDate.getDate(),
          };
          // console.log(date.year + '-' + (date.month>10 ? date.month: "0"+date.month) + '-' + (date.date>10? date.date : "0"+date.date ) +" "+this.formData.taskTime)
          // console.log(this.taskNum)

          if (that.formData.isCycle) {
            //是否周期
            var formDatas = {
              pkid: that.formData.pkid,
              taskName: that.formData.taskName,
              isCycle: that.formData.isCycle ? 1 : 0,
              taskTime:
                date.year +
                "-" +
                (date.month > 10 ? date.month : "0" + date.month) +
                "-" +
                (date.date > 10 ? date.date : "0" + date.date) +
                " " +
                that.formData.taskTime,
              taskCycle: that.taskNum.join(","),
              taskType: parseInt(that.formData.taskType),
              status: that.formData.status,
              timingNodeList: timingNodeList,
            };
          } else {
            var formDatas = {
              pkid: that.formData.pkid,
              taskName: that.formData.taskName,
              isCycle: that.formData.isCycle ? 1 : 0,
              taskTime: that.taskDate,
              taskType: parseInt(that.formData.taskType),
              status: that.formData.status,
              timingNodeList: timingNodeList,
            };
          }
          // console.log(this.formData)
          // console.log(formDatas)
          let url = that.isAiEdit
            ? "/admin/timingTask/update"
            : "/admin/timingTask/add";

          that.$app.post(url, formDatas).then((res) => {
            if (res.data.code == 0) {
              that.$Message.success("保存成功");
              that.isAiModal = false;
              that.outGetDataList();
            } else {
              that.$Message.error(res.data.msg);
            }
          });
        }
      });
    },
    //删除语录信息
    outDeletechecked() {
      if (this.outSelectData.length > 0) {
        this.outDelRows(this.outSelectData);
      } else {
        this.$Message.warning("请选择删除项");
      }
    },
    cancel(){
      this.outSelectData = [];
      this.outGetDataList();
    },
    outDelRows(ids) {
      this.$app.post("/admin/timingTask/dels", ids).then((res) => {
        if (res.data.code == 0) {
          this.outGetDataList();
          this.$Message.success("删除成功");
        }
      });
    },
    outPageSizeChange(val) {
      this.outPage.sysRows = val;
      if (this.outPage.sysPage == 1) {
        this.outGetDataList();
      }
    },
    outHandlePage(num) {
      this.outPage.sysPage = num;
      this.outGetDataList();
    },
  },
  computed: {
    pageHeight() {
      return this.$store.state.app.screenHeight;
    },
  },
  watch: {
    pageHeight(val) {
      // this.tableMaxHeight = this.$misc.tableHeight(this.$refs.table, 0);
    },
  },
  created() {
    this.outGetDataList();
    // this.getNodeType()
    this.$nextTick(() => {
      // this.tableMaxHeight = this.$misc.tableHeight(this.$refs.table, 0);
    });
    //得到智能设备数据
    this.getAiPublic();
  },
};
</script>
<style lang="less" scoped src="./TimingList.less">
</style>
