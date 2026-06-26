<style lang="less">
.ivu-table-body {
  td {
    cursor: default !important;
  }
}
.ivu-table-tip {
  td {
    cursor: default !important;
  }
}
</style>
<style lang="less" scoped>
.advanced-router{
  /deep/.ivu-table-column-center{
    .ivu-table-cell{
      &>span{
        display: block !important;
      }
    }
  }
}
</style>
<template>
  <div>
    <Card shadow>
      <Row slot="title" class="mainHeader">
        <Col span="12">
          <Row type="flex" justify="start" class="mainHeaderL">
            <!--我先把这个控制权限的标签去掉，不然控制台总是报错，以后用到再加上  v-has="M_MeetingRoom_Insert"-->
            <Button type="primary" icon="plus" @click="addMeeting">添加</Button>
          </Row>
        </Col>
        <Col span="12">
          <Row type="flex" justify="end" class="mainHeaderR">
            <Input
              v-model="searchRoom"
              placeholder="请输入会议室名称查询"
              style="width: 200px"
              @on-change="searchList"
              clearable
            />
            <!--<Select v-model="selsectMeeting" filterable placeholder="请选择会议" style=" float:right; width:200px;">-->
            <!--<Option v-for="item in meetingList" :value="item.value" :key="item.value">{{ item.label }}</Option>-->
            <!--</Select>-->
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
          :disabled-hover="true"
        ></Table>
        <!-- <Table :data="tableData1" :columns="tableColumns1" stripe></Table> -->

        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                placement="top-start"
                title="是否删除所选会议室？"
                @on-ok="ok"
                @on-cancel="cancel"
              >
                <!--我先把这个控制权限的标签去掉，不然控制台总是报错，以后用到再加上  v-has="M_MeetingRoom_delete"-->
                <Button type="error" :disabled="endSelectData.length==0"  icon="trash-a">删除</Button>
              </Poptip>
            </Row>
          </Col>
          <Col span="7">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              管理多个会议室，可在多会议室中同时开同一个会或同时开不同的会
            </Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="end" class="mainFooterR">
              <Page
                :total="dataTotal"
                :current="currentPage"
                :pageSize="pageSize"
                @on-change="changePage"
                show-sizer
                @on-page-size-change="changePageSize"
                :page-size-opts="pageSizeOpts"
              ></Page>
            </Row>
          </Col>
        </Row>
        <!--删除提示框-->
        <Modal :mask-closable="false" v-model="modal2" width="360">
          <p slot="header" style="color: #f60; text-align: center">
            <Icon type="information-circled"></Icon>
            <span>确认删除</span>
          </p>
          <div style="text-align: center">
            <p>删除后会议室将无法恢复</p>
          </div>
          <div slot="footer">
            <Button
              type="error"
              size="large"
              long
              :loading="delLoading"
              @click="del"
              >删除</Button
            >
          </div>
        </Modal>

        <Modal v-model="liftConfigModal">
          <p slot="header">升降配置（全控可选项）</p>
          <div style="text-align: center">
            <CheckboxGroup
              v-model="liftConfig"
              style="width: 250px; display: inline-block"
            >
              <Checkbox
                v-for="item in liftingConfigOptions"
                :label="item.value"
                :value="item.value"
                :key="item.value"
                >{{ item.name }}</Checkbox
              >
            </CheckboxGroup>
          </div>
          <div slot="footer">
            <Button type="text" @click="liftConfigModal = false">关闭</Button>
            <Button type="primary" @click="saveLiftConfig">保存</Button>
          </div>
        </Modal>
      </Row>
    </Card>
  </div>
</template>
<script>
import DragableTable from "../../main-components/dragableTable.vue";
export default {
  components: {
    DragableTable,
  },
  data() {
    return {
      reservedCache: "true",
      //下拉选择会议
      test: "123",
      meetingList: [
        {
          value: "0",
          label: "会议名称一",
        },
        {
          value: "1",
          label: "会议名称二",
        },
        {
          value: "2",
          label: "会议名称三",
        },
      ],
      allCellSec: false, //表格全选
      dataTotal: 0, // 总条数
      currentPage: 1, // 当前页
      pageSize: 50, // 页面显示条数
      pageSizeOpts:[10,20,30,40,50,200],
      deleteId: null,
      endSelectData: [],
      selsectMeeting: "", //下拉选择会议
      searchRoom: "", //搜索会议室
      modal2: false, //隐藏，显示删除提示框
      delLoading: false, //是否开启删除按钮的加载中状态
      roomId: 0, // 当前选中会议室id
      liftConfigModal: false, // 升降配置模态框
      liftConfig: [], // 升降配置选项
      liftingConfigOptions: [
        {
          name: "升降机",
          value: "1",
        },
        {
          name: "麦秆",
          value: "2",
        },
        {
          name: "桌牌",
          value: "3",
        },
        {
          name: "全部设备",
          value: "0",
        },
      ],
      tableData1: [],
      tableColumns1: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec = !this.allCellSec;
                  this.endSelectData = [];
                  this.tableData1.forEach((item) => {
                    // setTimeout(() => {
                    item._checked = value;
                    // }, 50);
                    if (value) {
                      //console.log(item);
                      this.endSelectData.push(item);
                    }
                  });
                },
              },
            });
          },
          width: 60,
          align: "center",
          render: (h, params) => {
            return h("Checkbox", {
              props: {
                value: params.row._checked,
              },
              on: {
                "on-change": (value) => {
                  //与数据双向绑定
                  params.row._checked = value;
                  this.tableData1[params.index]._checked =
                    params.row._checked;
                  if (value) {
                    this.addChose(params.row);
                  } else {
                    this.removeChose(params.row);
                  }
                  let flag = true; //默认全部选中
                  //判断全选
                  this.tableData1.forEach((item) => {
                    if (!item._checked) {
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
          title: "会议室名称",
          minWidth: 200,
          key: "roomName",
        },
        {
          title: "会议室编号",
          minWidth: 130,
          key: "roomNo",
        },
        {
          title: "是否审核",
          key: "canAudit",
          align: "center",
          width: 90,
          render: (h, params) => {
            // 参数数据
            const row = params.row;
            // 获取对应的颜色
            const color = row.canAudit === true ? "#82af6f" : "#ed3f14";
            // 获取对应的数据
            const text = row.canAudit === true ? "是" : "否";
            // 打印渲染数据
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
          key: "status",
          align: "center",
          width: 110,
          render: (h, params) => {
            const row = params.row;
            const color =
              row.status === 1
                ? "#82af6f"
                : row.status === 2
                ? "#abbac3"
                : row.status === 3
                ? "#d15b47"
                : "#ed3f14";
            const text =
              row.status === 1
                ? "启用中"
                : row.status === 2
                ? "使用中"
                : row.status === 3
                ? "禁用"
                : "未启用";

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
          title: "操作时间",
          key: "updateTime",
          align: "center",
          width: 180,
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          width: 360,
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            // let isDisabled = params.row.status == 1 ? true : false
            // if(params.row.status == 1) {
            //     this.$set(this.tableData1[params.index],"_disabled",true)
            // }
            return h("div", [
              h("Button", {
                props: {
                  type: "primary",
                  icon: "android-options",
                  size: "small",
                },
                style: {
                  margin: "0 2px",
                },
                on: {
                  click: () => {
                    //修改当前操作的会议室
                    this.$misc.editCurrBoardRoom(this, params.row.id, params.row.roomNo, (res) => {
                      if (res.code == 0) {
                        localStorage.setItem("currentMeetingId", "");
                        localStorage.setItem("currentRoom", JSON.stringify(res.data));
                        this.$store.commit("setMeetingRoomId", res.data.pkid);
                        this.$store.commit("setMeetingRoomNo", res.data.roomNo);
                        this.$store.commit("setMeetingRoomName", res.data.roomName);
                        //重新获取websocket地址
                        this.$misc.getSocketInfo(this, res => {
                            if(res.code == 0){
                              this.$store.commit("setServicePath", {address:res.data.wAddress,vm:this});
                            }
                            else{
                              this.$store.commit("setServicePath", {address:"",vm:this});
                            }
                            // this.$store.commit("toggleReload",{vm:this,fn:()=>{
                                
                            // }});
                            this.$router.push({
                              name: "system-control",
                              query: { id: params.row.id,roomNo:params.row.roomNo},
                            });

                        });
                      }
                      else {
                        console.error("修改当前会议室失败");
                      }
                    });
                    
                  },
                },
              },'终端布局'),
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改会议室",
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
                      // display: this.$_has("M_MeetingRoom_Update")
                      //   ? "inline-block"
                      //   : "none"
                    },
                    on: {
                      click: () => {
                        let query = { id: params.row.id };
                        this.$router.push({
                          name: "edit_room",
                          query: query,
                        });
                      },
                    },
                  },'修改'),
              //   ]
              // ),

              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改升降配置",
              //       placement: "top",
              //     },
              //   },
              //   [
                  h("Button", {
                    props: {
                      type: "primary",
                      icon: "android-arrow-up",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      // display: this.$_has("M_MeetingRoom_Update")
                      //   ? "inline-block"
                      //   : "none"
                    },
                    on: {
                      click: () => {
                        this.roomId = params.row.id;
                        this.liftConfig = params.row.ext1;
                        this.liftConfigModal = true;
                      },
                    },
                  },'升降配置'),
              //   ]
              // ),

              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改参数配置",
              //       placement: "top",
              //     },
              //   },
              //   [
                  h("Button", {
                    props: {
                      type: "warning",
                      icon: "gear-b",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      // display: this.$_has("M_MeetingRoom_UpdateParam")
                      //   ? "inline-block"
                      //   : "none"
                    },
                    on: {
                      click: () => {
                        this.$router.push({
                          name: "edit_params",
                          query: { id: params.row.id,roomNo:params.row.roomNo,runningPadVersion:params.row.runningPadVersion !='' ? true : false,type:"room"},
                        });
                      },
                    },
                  },'参数配置'),
              //   ]
              // ),
              /*h('Tooltip', {
                                    props: {
                                        content: isDisabled ? "会议正在进行无法删除会议室":"删除会议室",
                                        placement: 'top'
                                    }
                                }, [
                                    h('Button', {
                                        props: {
                                            type: 'error',
                                            icon:'trash-a',
                                            size: 'small',
                                            shape:'circle',
                                            disabled:isDisabled
                                        },
                                        style: {
                                            margin: '0 2px',
                                            display:this.$_has("M_MeetingRoom_delete")?'inline-block':'none'
                                        },
                                        on: {
                                            click: () => {
                                                this.deleteId = params.row.pkid;
                                                this.modal2 = true
                                            }
                                        }
                                    }),
                                ])*/
            ]);
          },
        },
      ],
    };
  },
  methods: {
    dataList() {
      let scTTxt = "";
      var that = this;
      if (this.searchRoom) scTTxt = this.searchRoom;
      this.$app
        .post("/boardroom/page", {
          search: scTTxt,
          pageSize: that.pageSize,
          pageNo: parseInt(that.currentPage),
        }).then((response)=>{
          if (response.data.code == 0) {
            this.tableData1 = response.data.data.records;
            this.tableData1.forEach((item) => {
              this.$set(item, "_checked", false);

              item.updateTime = this.$misc.formatDate(new Date(item.updateTime));

              if (item.ext1) {
                item.ext1 = item.ext1.split(",");
              } else {
                item.ext1 = ["1"];
              }

            });
            this.dataTotal = response.data.data.total;
            this.allCellSec = false;
          } else{
            this.$Message.error(res.data.msg);
          }
        })
    },

    //时间格式化
    formatDate(date) {
      const y = date.getFullYear();
      let m = date.getMonth() + 1;
      m = m < 10 ? "0" + m : m;
      let d = date.getDate();
      d = d < 10 ? "0" + d : d;
      let h = date.getHours();
      h = h < 10 ? "0" + h : h;
      let mi = date.getMinutes();
      mi = mi < 10 ? "0" + mi : mi;

      return y + "-" + m + "-" + d + " " + h + ":" + m;
    },
    //删除提示
    del(index) {
      this.modal_loading = true;
      this.$app
        .post("/boardroom/delroom", {
          IDs: this.deleteId,
        })
        .then((response) => {
          if (response.data.code == 0) {
            this.deleteId = null;
            this.modal_loading = false;
            this.modal2 = false;
            if (response.data.code == 0) {
              this.$Message.success("删除成功");
            } else {
              this.$Message.error(response.data.msg);
            }
            //重新加载会议室列表
            this.$store.dispatch("getMeetingRoomList", this);
  
            this.dataList();
          } else{
            this.$Message.error(response.data.msg);
          }
        })
        .catch((response) => {
          //console.log(response);
        });
    },
    //单个删除操作
    remove(index) {
      this.tableData1.splice(index, 1);
    },
    //选择删除
    ok() {
      let delIds = "";
      if (this.endSelectData == null || this.endSelectData.length < 1) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
      for (let i = 0; i < this.endSelectData.length; i++) {
        delIds += this.endSelectData[i].id + ",";
      }
      if (delIds.length > 0) {
        delIds = delIds.substring(0, delIds.length - 1);
        this.modal_loading = true;
        this.$app.post("/boardroom/delroom", { IDs: delIds }).then((res) => {
          if (res.data.code == 0) {
            this.dataList();
            this.endSelectData = [];
            this.$Message.success("删除成功");
            //重新加载会议室列表
            this.$store.dispatch("getMeetingRoomList", this);
          } else {
            this.$Message.error(res.data.msg);
          }
        });
      }
    },
    //取消删除
    cancel() {
      this.endSelectData = [];
      this.SelectedDatas = null;
      this.dataList();
    },
    search(data, argumentObj) {
      //console.log(data, argumentObj);
      let res = data;
      let dataClone = data;
      for (let argu in argumentObj) {
        if (argumentObj[argu].length > 0) {
          res = dataClone.filter((d) => {
            return d[argu].indexOf(argumentObj[argu]) > -1;
          });
          dataClone = res;
        }
      }
      return res;
    },
    //搜索
    searchList() {
      this.$misc.debounce(this.dataList);
    },
    //翻页
    changePage(page) {
      this.currentPage = page;
      this.dataList();
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.dataList();
      }
    },
    //添加
    addMeeting() {
      this.$router.push({
        name: "add_room",
      });
    },
    addChose(data) {
      //选项发生变化的时候使用
      this.endSelectData.push(data);
      //console.log(this.endSelectData);
    },
    removeChose(data) {
      // if(data.pkid == this.endSelectDatad)
      this.endSelectData.forEach((item, index) => {
        if (item.id == data.id) {
          this.endSelectData.splice(index, 1);
        }
      });
      //console.log(this.endSelectData);
    },
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
    saveLiftConfig() {
      this.$app
        .post("/boardroom/saveLiftConfig", {
          pkid: this.roomId,
          ext1: this.liftConfig.join(","),
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
            this.dataList();
          } else {
            this.$Message.error("保存失败");
          }
          this.liftConfigModal = false;
        });
    },
  },
  created() {
    this.dataList();
  },
};
</script>
