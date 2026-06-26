<template>
  <div>
    <!-- <meet-select></meet-select> -->
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addMeetingTemplate"
              >添加</Button
            >
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" class="mainHeaderR">
            <Input
              v-model.trim="templateName"
              placeholder="请输入名称查询"
              style="width: 200px"
              @on-change="searchList"
              clearable
            />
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
        ></Table>

        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
              <Poptip
                confirm
                placement="top-start"
                title="是否删除所选配置？"
                @on-ok="openDelModal"
                @on-cancel="cancelDel"
              >
                <Button type="error" :disabled="endSelectData.length==0" icon="trash-a">删除</Button>
              </Poptip>
            </Row>
          </Col>
          <Col span="10">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              用于创建会议时使用的模板方案
            </Row>
          </Col>
          <Col span="7">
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
        <!--删除提示框-->
        <Modal :mask-closable="false" v-model.trim="modal2" width="360">
          <p slot="header" style="color: #f60; text-align: center">
            <Icon type="information-circled"></Icon>
            <span>确认删除</span>
          </p>
          <div style="text-align: center">
            <p>删除后模板将无法恢复</p>
          </div>
          <div slot="footer">
            <Button
              type="error"
              size="large"
              long
              :loading="modal_loading"
              @click="del"
              >删除</Button
            >
          </div>
        </Modal>
      </Row>
    </Card>
  </div>
</template>
<script>
import MeetSelect from "@/components/meet-modelsel/meetModeSel";
export default {
  components: {
    MeetSelect,
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data() {
    return {
      modal_loading: false,
      modal2: false,
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      templateName: "",
      openTime: "",
      closeTime: "",
      allCellSec: false, //表格全选
      tableData1: [],
      endSelectData: [],
      tableColumns1: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec,
                disabled: this.tableData1.length === 0,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec = !this.allCellSec;
                  this.endSelectData = [];
                  this.tableData1.forEach((item) => {
                    //如果是禁用无法选择
                    if (!item.isDefault) {
                      //setTimeout(() => {
                      item._checked = value;
                      //}, 50);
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
            return h(
              "Tooltip",
              {
                props: {
                  transfer: true,
                  content: "该模板是默认模板",
                  placement: "right",
                  disabled: !params.row.isDefault,
                },
              },
              [
                h("Checkbox", {
                  props: {
                    value: params.row._checked,
                    disabled: params.row.isDefault,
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
                        if (!item._checked && !item.isDefault) {
                          flag = false;
                        }
                      });
                      this.allCellSec = flag;
                    },
                  },
                }),
              ]
            );
          },
        },
        {
          title: "图标",
          key: "iconPath",
          width: 100,
          render: (h, params) => {
            return h("div", [
              h("img", {
                attrs: {
                  src: this.getImgSrc(params.row.uploadUrl, params.row.iconPath),
                },
                style: {
                  width: "auto",
                  height: "36px",
                  marginTop: "6px",
                },
                on: {
                  click: () => {},
                  error: (e) => {},
                },
              }),
            ]);
          },
        },
        {
          title: "模板名称",
          key: "mName",
          minWidth: 300,
          sortable: false,
        },
        {
          title: "是否默认",
          key: "isDefault",
          width: 150,
          sortable: false,
          render: (h, params) => {

            return h("div", params.row.isDefault?"默认模板":"普通模板");
          },
        },
        {
          title: "操作",
          key: "action",
          width: 180,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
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
                      // display:this.$_has("M_MeetingTemplate_update")?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        let navigationItemId = 1;
                        this.$store.commit("setNavigationMeetingId", null);
                        this.$store.commit("setMeetingTemplateId", null);
                        this.$app
                          .post("/meeting-appoint/find-navigation-item", {
                            meetingId: params.row.relMeetingId,
                          })
                          .then((res) => {
                            if (res.data.code == 0) {
                              //重新加载列表
                              let navigationItemId = res.data.data;
                              let query = {
                                meetingTemplateId: params.row.pkid,
                                navigationId: params.row.meeting.navigationId,
                                meetingId: params.row.meeting.pkid,
                                navigationItemId: navigationItemId,
                              };
                              localStorage.setItem("encryptLevel", ""); 
                              this.$router.push({
                                name: "wizard-navigation",
                                query: query,
                              });
                            } else{
                              this.$Message.error(res.data.msg);
                            }
                          });
                      },
                    },
                  },'修改'),
                  h("Button", {
                    props: {
                      type: "warning",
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
                        this.$router.push({
                          name:"meetingConfig_edit",
                          query: {id: params.row.meeting.pkid, type:"isMeetingtemplate"},
                        })
                      },
                    },
                  },'配置'),
              //   ]
              // ),
            ]);
          },
        },
      ],
    };
  },
  mounted() {
    this.dataList();
  },
  methods: {
    getImgSrc(uploadUrl,path) {
      try {
        if (path != null && path != "") {
          return uploadUrl + path;
        } else {
          return require("../../../images/errorImg1.png");
        }
      } catch (e) {
        return require("../../../images/errorImg1.png");
      }
    },
    addChose(data) {
      //选项发生变化的时候使用
      this.endSelectData.push(data);
    },
    removeChose(data) {
      // if(data.pkid == this.endSelectDatad)
      this.endSelectData.forEach((item, index) => {
        if (item.pkid == data.pkid) {
          this.endSelectData.splice(index, 1);
        }
      });
    },
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
    dataList() {
      this.$app
        .post("/meeting/template/page", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          templateName: this.templateName
        })
        .then((res) => {
          //console.log(res);
          if (res.data.code == 0) {
            this.dataTotal = res.data.data.total;
            this.tableData1 = res.data.data.records;
            this.tableData1.forEach((item) => {
              this.$set(item, "_checked", false);
            });
            /*this.tableData1.forEach(item=>{
                        //进行中的会议不能勾选
                        if(item.isDefault == 1){
                          this.$set(item,"_disabled",true)
                        }
                      });*/
            this.allCellSec = false;
          }
        });
    },
    openDelModal() {
      if (this.endSelectData == null || this.endSelectData.length < 1) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }

      this.modal2 = true;
    },
    // 取消删除
    cancelDel() {
      this.endSelectData = [];
      this.SelectedDatas = null;
      this.dataList();
    },
    //删除提示
    del() {
      let delIds = [];

      if (this.endSelectData == null) {
        this.$Message.warning("请选择需要删除项!");
        this.modal2 = false;
        return false;
      }

      for (let i = 0; i < this.endSelectData.length; i++) {
        delIds.push(this.endSelectData[i].pkid);
      }
      this.$app
        .post("/meeting/template/del", { meetingTemplateIds: delIds })
        .then((res) => {
          this.modal_loading = false;
          this.modal2 = false;

          if (res.data.code == 0) {
            this.currentPage = 1;
            //重新加载列表
            this.dataList();

            this.$Message.success("删除成功");
            this.endSelectData = [];
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    //搜索
    searchList() {
      this.currentPage = 1;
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
    addMeetingTemplate() {
      localStorage.setItem("encryptLevel", ""); 
      this.$router.push({
        name: "wizard-navigation-start",
      });
    },
  },
};
</script>
