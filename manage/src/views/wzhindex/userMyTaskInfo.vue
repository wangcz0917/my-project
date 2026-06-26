<!--  -->
<template>
  <div class="detalBox">
    <Menu
      active-name="1"
      class="detailMenu"
      @on-select="henderSelect"
      v-if="$route.query.approvalId"
      >
        <MenuItem name="1">
          <Icon type="document-text"></Icon>
          任务内容
        </MenuItem>
        <MenuItem name="2" v-if="$route.query.approvalId">
            <Icon type="ios-list-outline"></Icon>
            审核记录
        </MenuItem>
    </Menu>
    <div class="detailCotent">
      <div class="textBox">
        <div v-if="detailIndex==1">
          <taskInfo></taskInfo>
        </div>
        <!-- 审核记录 -->
        <div v-if="detailIndex==2">
          <approvalRecords></approvalRecords>
        </div>
      </div>
    </div>
    <div class="btnList">
      <Button class="goBack" @click="goBackPage()">返回</Button>
    </div>
  </div>
</template>

<script>
import approvalRecords from "@/components/approval-records/approvalRecords.vue"
import echarts from 'echarts';
import taskInfo from "../issue/component/taskInfo.vue"
export default {
  name:"codeUserMyTaskInfo",
  components: {
    approvalRecords,
    taskInfo
  },
  props:{
    
  },
  data() {
    //这里存放数据
    return {
      detiilTitle:'会议信息',
      // 切换索引
      detailIndex:1,
      //头部icon
      titleIcon:'document-text',
      editTaskMode:false,
      nodeExecuteMode:false,
      // 修改任务节点
      taskName:"",
      executeUserName:"",
      // 任务节点
      step:{
        assignmentNodeId: 0,              // 任务节点id
        executeUserId: "",                // 任务节点执行人id
        completeStatus:2,                // 完成状态 0：待确认，1：已完成，2：未完成，3：已转交
        complateRate:0,                  // 完成进度
        completeRemark:"",                // 完成备注
        pkid:"",
      },
      endSelectData:[],
      tableData2:[],
      tableColumns2: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec = value;
                  this.endSelectData = [];
                  let setUserId = sessionStorage.getItem("setUserId");
                  this.tableData2.forEach((item) => {
                    // 发起人不是自己不可选择
                    if (item.creator == setUserId) {
                      item._checked = value;
                      if (value) {
                        this.endSelectData.push(item);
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
            let setUserId = sessionStorage.getItem("setUserId");
            return h("Checkbox", {
              props: {
                value: params.row._checked,
                disabled:
                  params.row.creator != setUserId,
              },
              on: {
                "on-change": (value) => {
                  //与数据双向绑定
                  params.row._checked = value;
                  this.tableData2[params.index]._checked =
                    params.row._checked;
                  if (value) {
                    this.addChose(params.row);
                  } else {
                    this.removeChose(params.row);
                  }
                  let flag = true; //默认全部选中
                  //判断全选
                  this.tableData2.forEach((item) => {
                    if (!item._checked && item.creator == setUserId) {
                      flag = false;
                    }
                  });
                  this.allCellSec = flag;
                },
              },
            })
          },
        },
        {
          title: "执行人",
          key: "executeUserName",
          sortable: false,
        },
        {
          title: "执行进度",
          key: "complateRate",
          sortable: false,
          render: (h, params) => {
            let scheduleWidth = 0;
            scheduleWidth = params.row.complateRate / 2;
            return h("div",
              {
                class: {
                  scheduleAll: true
                }
              },
              [
                h("div", {
                  style: {
                    width: scheduleWidth + 'px'
                  },
                  class: {
                    schedule: true
                  },
                }),
              ]
            );
          }
        },
        {
          title: "操作时间",
          key: "updateTime",
          sortable: false
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            let setUserId = sessionStorage.getItem("setUserId");
            return h("div", [
              h("Button", {
                class: {
                  addressBox: true
                },
                props: {
                  type: "success",
                  icon: "edit",
                  size: "small",
                  disabled: params.row.executeUserId != setUserId
                },
                style: {
                  margin: "0 2px"
                },
                on: {
                  click: () => {
                    const row = params.row;
                    this.taskName = row.taskName;
                    this.executeUserName = row.executeUserName;
                    this.step.assignmentNodeId = row.assignmentNodeId;
                    this.step.executeUserId = row.executeUserId;
                    this.step.completeStatus = row.completeStatus?row.completeStatus:2;
                    this.step.pkid = row.pkid;
                    this.step.complateRate = row.complateRate?row.complateRate:0;
                    this.editTaskMode = true;
                  }
                }
              },'修改'),
              h("Button", {
                class: {
                  addressBox: true
                },
                props: {
                  type: "info",
                  icon: "document-text",
                  size: "small",
                },
                style: {
                  margin: "0 2px"
                },
                on: {
                  click: () => {
                    this.$app
                      .post("/assignment/getAssignmentNodeExecute", { assignmentNodeExecuteId: params.row.pkid })
                      .then(res => {
                        if (res.data.code == 0) {
                          this.setNodeExecuteRecord(res.data.data.tblAssignmentNodeExecuteRecordList)
                          // this.tableData3 = res.data.data.tblAssignmentNodeExecuteRecordList;
                          // this.tableData3.map((item)=>{
                          //   item.executeUserName = params.row.executeUserName;
                          // })
                          this.nodeExecuteMode = true;
                        } else{
                          this.$Message.warning(res.data.msg);
                        }
                      });
                  }
                }
              },'详情'),
            ]);
          }
        }
      ],

      tableData3:[],
      tableColumns3:[
        {
          title: "执行人",
          key: "executeUserName",
          sortable: false,
        },
        {
          title: "执行进度",
          key: "complateRate",
          sortable: false,
          render: (h, params) => {
            let scheduleWidth = 0;
            scheduleWidth = params.row.recordRate / 2;
            return h("div",
              {
                class: {
                  scheduleExecuteAll: true
                }
              },
              [
                h("div", {
                  style: {
                    width: scheduleWidth + 'px'
                  },
                  class: {
                    schedule: true
                  },
                }),
              ]
            );
          }
        },
        {
          title: "备注",
          key: "remark",
          sortable: false,
        },
        {
          title: "操作时间",
          key: "updateTime",
          sortable: false
        },
      ],
    };
  },
  //方法集合
  methods: {
    // 菜单选择事件
    henderSelect(val){
      this.detailIndex=val
      if(this.detailIndex==2){
        this.detiilTitle='审核记录'
        this.titleIcon='document-text'
      }
    },
    // 返回上一页面数据
    goBackPage() {
      let value = this.$route.query.value;
      // 判断标识是否有效
      if(value){
        this.$router.push({
          name: "home_index",
          query: {
            value: value,
          },
        });
      } else {
        // 无效则返回上一页面数据
        this.$router.go(-1);
      }
    },
  },
  created() {},
  mounted() {},
}
</script>
<style lang='less' scoped>
.detalBox{
  box-sizing: border-box;
  border: 1px solid #E5E5E5;
  border-radius: 4px;
  padding: 40px 20px;
  width: 100%;
  background: #fff;
  overflow: hidden;
  vertical-align: top;
  position: relative;
  display: flex;
  height: 100%;

  .detailMenu{
    flex-grow:0;
    vertical-align: top;
    height: 100%;
    color: #999999;
    :global(.ivu-icon){
      width: 15px;
    }
    :global(.ivu-menu-item){
      font-size: 16px;
    }
  }

  .detailCotent{
    height: 100%;
    flex-grow:1;
    height:  calc(100% - 10px);
    width: 100%;
    padding-left: 40px;
    overflow: auto;

    .detailTitle{
      display: flex;
      justify-content: space-between;

      .detailTitleBefore{
        &::before{
          content:"";
          width:2px;
          height: 12px;
          background:#2097F3;
          display: inline-block;
          vertical-align: middle;
          margin-right: 10px;
        }
      }
      &>span{
        font-size: 14px;
        color: #2097F3;
        vertical-align: middle;
        font-weight: bold;
        &>span{
          color:#999;
          text-shadow: none;
          font-weight: 100;
        }
      }
    }
  }

  .btnList{
    position: absolute;
    bottom: 16px;
    right: 18px;
    padding: 0;
    width: 100%;
    text-align: right;
  }

  /deep/.scheduleAll{
    width: 50px;
    background-color: #ccc;
    height: 10px;
    position: relative;

    .schedule{
      position: absolute;
      left: 0;
      top: 0;
      height: 10px;
      width: 10px;
      background-color: #2097F3;
    }
  }
}
/deep/.scheduleExecuteAll{
  width: 50px;
  background-color: #ccc;
  height: 10px;
  position: relative;

  .schedule{
    position: absolute;
    left: 0;
    top: 0;
    height: 10px;
    width: 10px;
    background-color: #2097F3;
  }
}
</style>
