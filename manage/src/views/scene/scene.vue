<template>
  <div>
    <meet-select></meet-select>
    <Card>
      <Row slot="title" class="mainHeader">
        <Col span="5">
        <Row type="flex" justify="start" class="mainHeaderL">
          <Button type="primary" icon="plus" @click="addScene">添加</Button>
        </Row>
        </Col>
        <Col span="19">
        <Row type="flex" justify="end" class="mainHeaderR">
          <Select v-model.trim="controlSwitch" transfer style="width: 150px" @on-change="searchList" clearable
            placeholder="请选择状态">
            <Option value="0">未启用</Option>
            <Option value="1">已启用</Option>
            <Option value="-1">已过期</Option>
          </Select>
          <Input placeholder="请输入标题查询" v-model="situationName" @on-change="searchList" style="width: 200px" clearable />
        </Row>
        </Col>
      </Row>
      <Table ref="T1" :columns="tableColumns" :data="tableData" @on-selection-change="changeChose"
        @on-select-all="selectAll"></Table>
      <!--底部功能栏-->
      <Row class="mainFooter" type="flex" align="middle" justify="center">
        <Col span="7">
        <Row type="flex" justify="start" class="mainFooterL">
          <Poptip confirm placement="top-start" title="是否删除所选场景？" @on-ok="ok" @on-cancel="cancel">
            <Button type="error" :disabled="endSelectData.length == 0" icon="trash-a">删除</Button>
          </Poptip>
        </Row>
        </Col>
        <Col span="10">
        <Row type="flex" justify="center" class="mainFooterC">
          <!-- 文字描述 -->
          设备在多个进行中场景下，只生效开始时间最近的场景
        </Row>
        </Col>
        <Col span="7">
        <Row type="flex" justify="end" class="mainFooterR">
          <Page :total="dataTotal" :page-size="pageSize" :current="pageNo" @on-change="changePage">
          </Page>
        </Row>
        </Col>
      </Row>
    </Card>
     <!-- 开关确认弹窗 -->
     <!-- <Modal
          v-model="visibleModal"
          class-name="vertical-center-modal"
          title="状态开关"
          @on-ok="handleSwitch"
          @on-cancel="visibleModal = false">
          <div class="textStyle">
            <p style="margin-bottom:10px"><Icon type="information-circled" color="#ff9900" size="40"></Icon></p>
              <p style="font-size:16px"> 您确定{{openSwitch == 1?'关闭':'开启'}}此场景吗?</p>
          </div>
      </Modal> -->
  </div>
</template>
<script>
import MeetSelect from "@/components/current-organization/organizationModeSel";
export default {
  components: { MeetSelect },
  data() {
    return {
      pageNo: 1,
      pageSize: 12,
      controlSwitch: null,
      pkid:null,
      openSwitch:null,
      visibleModal:false,
      situationName: '',
      dataTotal: 0,
      tableData: [],
      endSelectData: [],
      tableColumns: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "状态",
          width: 120,
          key: "controlSwitch",
          render: (h, params) => {
            let controlSwitch = params.row.controlSwitch
            let color = ''
            let switchText = ''
            switch(controlSwitch){
              case 1:{
                color = '#2d8cf0';
                switchText = '已开启';
                break;
              }
              case 0:{
                color = '#ff9900';
                switchText = '未开启';
                break;
              }
              case -1:{
                color = '#9ea7b4';
                switchText = '已过期';
                break;
              }
                
            }
            return h("div", [
              h('Icon', {
                props: {
                  type: 'record',
                  color: color
                },
                style: {
                  margin: '0 5px 0 0'
                },
              }),
              h("span", switchText)
            ])
          }

        },
        {
          title: "场景名称",
          minWidth: 200,
          key: "situationName",
        },
        {
          title: "时间段",
          minWidth: 200,
          key: "openTime",
          render: (h, params) => {
            return h("div", params.row.openTime + ' 至 ' + params.row.closeTime)
          }
        },
        {
          title: "创建人",
          width: 130,
          key: "creatorName",
        },
        // {
        //   title: "开关",
        //   width: 130,
        //   key: "action",
        //   render: (h, params) => {
        //     let rowData = params.row
        //     return h("i-switch", {
        //       props: {
        //         type: "primary",
        //         size: "large",
        //         value: rowData.controlSwitch == 1 ? true : false
        //       },
        //       on: {
        //         'on-change': (value) => {
        //           console.log(value)
        //             this.changeSwitch(rowData.pkid, value ? 1 : 0)
        //             this.$app.post("mqtt/controlByCommandEnum", { param: 'SystemSituationReload' }).then(res => {
        //               if (res.data.code == 0) {
        //                 console.log("已通知客户端应用场景")
        //               }
        //             })
        //         }
        //       }
        //     },
        //       [
        //         h(
        //           "span",
        //           {
        //             slot: "open",
        //           },
        //           "开启"
        //         ),
        //         h(
        //           "span",
        //           {
        //             slot: "close",
        //           },
        //           "关闭"
        //         ),
        //       ]
        //     )
        //   }
        // },
        {
          title: "完成状态",
          width: 130,
          key: "sStatus",
          render: (h, params) => {
            let sStatus = params.row.sStatus
            return h("Tag", {
              props: {
                type: 'border',
                color: sStatus == 1 ? 'green' : '#c3cbd6'
              }
            }, sStatus == 1 ? '已完成' : '未完成')
          }

        },

        {
          title: "创建时间",
          width: 150,
          key: "fillTime",
        },
        {
          title: "操作",
          width: 200,
          key: "action",
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h("Button", {
                props: {
                  type: "success",
                  icon: "edit",
                  size: "small",
                },
                style: {
                  margin: "0 2px",
                },
                on: {
                  click: () => {
                    let query = { id: params.row.pkid };
                    sessionStorage.setItem("pkid", params.row.pkid)
                    this.$router.push({
                      name: "addEditScene",
                      query: query,
                    });
                  },
                },
              }, '修改'),
              // h("Button", {
              //   props: {
              //     type: "warning",
              //     icon: "power",
              //     size: "small",
              //   },
              //   style: {
              //     margin: "0 2px",
              //   },
              //   on: {
              //     click: () => {
              //       let rowData = params.row
              //       this.visibleModal = true
              //       this.pkid = rowData.pkid
              //       this.openSwitch = rowData.controlSwitch
              //     },
              //   },
              // }, '开关'),
              h("Button", {
                props: {
                  type: "info",
                  icon: "briefcase",
                  size: "small",
                },
                style: {
                  margin: "0 2px",
                },
                on: {
                  click: () => {
                    let query = {id: params.row.pkid, name: params.row.situationName };
                    this.$router.push({
                      name: "other-manage",
                      query: query,
                    });
                  },
                },
              }, '设备控制'),
            ])
          },
        }
      ]
    }
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  mounted() {
    this.getList()
  },
  methods: {
    getList() {
      const params = {
        pageNo: this.pageNo,
        pageSize: this.pageSize,
        roomNo: this.getMeetingRoomNo,
        situationName: this.situationName,
        controlSwitch: this.controlSwitch
      }
      this.$app.post("klk/imqttABSituationList", params).then(res => {
        if (res.data.code == 0) {
          this.tableData = res.data.data.records
          this.tableData.forEach(item => {
            if(item.controlSwitch == 1){
              this.$set(item,"_disabled",true)
            } else {
              this.$set(item,"_disabled",false)
            }
          })
          this.dataTotal = res.data.data.total;
        }
      })
    },
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
    selectAll(selection) {
      //全选
      this.selectall = true;
      this.SelectedDatas = selection;
    },
    searchList(){
      this.changePage(1)
    },
    //翻页
    changePage(page) {
      this.pageNo = page;
      this.getList();
    },
    //删除取消
    cancel() {
      this.endSelectData = [];
      this.$refs.T1.selectAll(false);
    },
    //选择删除
    ok() {
      if (this.endSelectData == null || this.endSelectData.length == 0) {
        this.$Message.warning("请选择需要删除项！");
        return;
      }

      let delIds = "";
      for (let i = 0; i < this.endSelectData.length; i++) {
        delIds += this.endSelectData[i].pkid + ",";
      }
      if (delIds.length > 0) {
        delIds = delIds.substring(0, delIds.length - 1);
        this.$app
          .post("/klk/deleteSituation", {
            deletes: delIds,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.$Message.success("删除成功");
              this.changePage(1);
            } else {
              this.$Message.error("删除失败");
            }
          });
      }
    },
    addScene() {
      this.$store.commit("setKlksituationId", null);
      this.$router.push({
        name: 'addEditScene',
      })
     
    },
    handleSwitch(){
      this.changeSwitch()
      this.$app.post("mqtt/controlByCommandEnum",{param:'SystemSituationReload',situationId: this.pkid}).then(res=>{
          if(res.data.code == 0){
            console.log("已通知客户端应用场景")
          } 
        })
    },
    // 切换状态开关
    changeSwitch() {
      this.$app.post("/klk/editSituation", { pkid: this.pkid, controlSwitch: this.openSwitch ==1 ? 0 : 1}).then(res => {
        if (res.data.code == 0) {
          this.$Message.success("操作成功");
          this.getList()
        }
      })
    }
  }
}
</script>
<style lang="less">
    .vertical-center-modal{
        display: flex;
        align-items: center;
        justify-content: center;

        .ivu-modal{
            top: 0;
        }
    }
    .textStyle{
      text-align: center;
      margin: 20px auto;
    }
</style>