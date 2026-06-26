<style lang="less" scoped>
.userName {
  border: 1px solid #dcdee2;
  border-radius: 4px;
  display: inline-block;
  width: 80%;
  padding: 0 0 0 7px;
}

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
.overY{
  display: flex;
  flex-direction: column;

  /deep/.ivu-card-body{
    flex: 1;
    height: calc(100% - 65px);
  }
}
</style>

<template>
  <div class="h100">
    <Row Row type="flex" justify="center" class="advanced-router h100">
      <!-- <Col span="4" style="height:100%">
        <Card shadow="" class="overY" >
          <p slot="title" style="height: 34px; line-height: 34px">组织架构</p>

          <iviewScroll
              height="650"
              ref="iviewScroll"
              :isShowBtn=false
              :isBtnType=true
              @getItemId="getUsersByDept"
          ></iviewScroll>


        </Card>
      </Col> -->
      <Col span="24">
        <Card shadow="" style="margin-left: 10px;">
          <Row slot="title" class="mainHeader">
            <Col span="6">
              <Row type="flex" justify="start" class="mainHeaderL">
                <Button type="primary" icon="plus" @click="addEventLog"
                  >添加</Button
                >
              </Row>
            </Col>
            <Col span="18">
              <Row type="flex" justify="end" class="mainHeaderR">
                <div v-if="isXtAdmin">
                  <label for>当前租户：</label>
                  <Select v-model="choseValue" style="width:200px" @on-change="changeCompany">
                    <Option v-for="item in companyList" :value="item.pkid" :key="item.pkid">{{ item.name }}</Option>
                  </Select>
                </div>
                <!--搜索-->
                <Input
                  v-model.trim="userSearch"
                  placeholder="请输入用户/账户查询"
                  style="width: 200px"
                  @on-change="searchList"
                  clearable
                />
              </Row>
            </Col>
          </Row>

          <!-- <DragableTable v-model.trim="tableData1" :columns-list="tableColumns1"></DragableTable>-->
          <Table
            ref="selection"
            :data="tableData1"
            :columns="tableColumns1"
            @on-selection-change="changeChose"
            @on-select-all="selectAll"
            @on-select-all-cancel="handleSelectAll()"
            @on-select="getTableChosedValue"
            stripe
          ></Table>

          <!--底部功能栏-->
          <Row class="mainFooter" type="flex" align="middle" justify="center">
            <Col span="7">
             <Row type="flex" justify="start" class="mainFooterL">
               <Poptip
                 confirm
                 placement="top-start"
                 title="是否删除所选管理员？"
                 @on-ok="ok"
                 @on-cancel="cancel"
               >
                 <Button type="error" icon="trash-a">删除</Button>
               </Poptip>
             </Row>
            </Col>
            <Col span="10">
              <Row type="flex" justify="center" class="mainFooterC">
                <!-- 文字描述 -->
                管理用户权限、密码、绑定等操作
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
        </Card>
      </Col>
    </Row>
    <!--删除提示框-->
    <Modal :mask-closable="false" v-model.trim="modal2" width="360">
      <p slot="header" style="color: #f60; text-align: center">
        <Icon type="information-circled"></Icon>
        <span>确认删除</span>
      </p>
      <div style="text-align: center">
        <p>删除后管理员将无法恢复</p>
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
    <!--重置密码提示框-->
    <Modal
      :mask-closable="false"
      :width="500"
      v-model.trim="userRefash"
      title="重置密码"
    >
      <Form ref="formInline" :model="formInline" :rules="ruleInline" :label-width="100">
        <FormItem prop="user" label="当前用户">
          <Input
            type="text"
            v-model.trim="formInline.user"
            placeholder="当前用户"
            disabled
          >
          </Input>
        </FormItem>
        <FormItem prop="password" label="新密码">
          <Input
            type="password"
            v-model.trim="formInline.password"
            :maxlength="255"
            placeholder="请输入新密码"
          >
          </Input>
        </FormItem>
        <FormItem prop="password2" label="确认新密码">
          <Input
            type="password"
            v-model.trim="formInline.password2"
            :maxlength="255"
            placeholder="请确认新密码"
          >
          </Input>
        </FormItem>

        <FormItem style="display: none">
          <Button id="passwordBtn" type="primary">Signin</Button>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button type="text" @click="userRefash = false">取消</Button>
        <Button type="primary" size="large" @click="passwordOK">保存</Button>
      </div>
    </Modal>
    <!--修改角色提示框-->
    <Modal
      :mask-closable="false"
      :width="900"
      v-model.trim="userIsAdmin"
      title="修改角色"
    >
      <Form ref="roleSelect" :model="roleSelect" :rules="roleSelectRules">
        <FormItem label="人员名称：">
          <!--<p class="userName">{{roleSelect.userName}}</p>-->
          <p class="">{{ roleSelect.userName }}</p>
        </FormItem>
        <FormItem label="选择角色：">
          <CheckboxGroup v-model.trim="roleSelect.roleName">
            <Checkbox
              v-for="(it, i) in roleList"
              :label="it.pkid"
              :key="it.pkid"
              >{{ it.rName }}
            </Checkbox>
          </CheckboxGroup>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button type="primary" size="large" @click="roleOK">保存</Button>
      </div>
    </Modal>
  </div>
</template>
<script>
import DragableTable from "../../main-components/dragableTable.vue";
import VueEasyTree from "@/components/vue-easy-tree";
import iviewScroll from "@/components/iviewScroll/iviewScroll";
export default {
  components: {
    DragableTable,
    VueEasyTree,
    iviewScroll
  },
  data() {
    return {
      isXtAdmin:false,
      companyList:[],   // 租户列表
      choseValue:"",    // 当前租户id
      props:{                // 部门数据格式
        children: 'children',
        label: 'title'
      },
      userId: "",

      deptId: null,
      roleList: [],
      loading: true,
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      userRefash: false, //隐藏，显示重置密码弹框
      userIsAdmin: false, //隐藏，显示修改角色弹框
      roleSelect: {
        userName: "用户名",
        roleName: [],
      },
      roleSelectRules: {},
      setId: null,
      deleteId: null,
      SelectedDatas: null,
      endSelectData: null,
      userSearch: "", //搜索人员
      modal2: false, //隐藏，显示删除提示框
      delLoading: false, //是否开启删除按钮的加载中状态
      tableData1: [],
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "用户名称",
          minWidth: 150,
          key: "userName",
        },
        {
          title: "账户信息",
          minWidth: 150,
          key: "userCode",
        },
        {
          title: "联系信息",
          minWidth: 150,
          key: "contactInfo",
          width: 120,
        },
        {
          title: "人员类型",
          key: "userType",
          width: 120,

          render: (h, params) => {
            const row = params.row;
            let text = "";
            switch (row.userType) {
              case 1:
                text = "超级管理员";
                break;
              case 2:
                text = "系统管理员";
                break;
            }
            return h("div", text);
          },
        },
        {
          title: "职位信息",
          key: "userRank",
          width: 120,
        },
        {
          title: "操作",
          key: "action",
          width: 230,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "修改管理员信息",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "edit",
                      size: "small",
                    },
                    style: {
                      margin: "0 2px",
                      //  display:this.$_has("M_Sys_Admin_Update")?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        let query = { id: params.row.pkid };
                        this.$router.push({
                          name: "edit_administrator",
                          query: query,
                        });
                      },
                    },
                  },"修改"),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "重置密码",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "warning",
                      icon: "refresh",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      // display:this.$_has("M_Sys_Admin_RestPass")?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        this.setId = params.row.pkid;
                        this.getAdminPassword();
                      },
                    },
                  },'密码'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "修改角色",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "person",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      //  display:this.$_has("M_Sys_Admin_UpdateRole")?'inline-block':'none'
                    },
                    on: {
                      click: () => {
                        this.setId = params.row.pkid;
                        this.getAdminRole();
                      },
                    },
                  },'角色'),
                ]
              ),
              /*h('Tooltip', {
                props: {
                    content: "删除管理员",
                    placement: 'top'
                }
            }, [
                h('Button', {
                    props: {
                        type: 'error',
                        icon:'trash-a',
                        size: 'small',
                        shape:'circle'
                    },
                    style: {
                        margin: '0 2px',
                        display:this.$_has("M_Sys_Admin_Delete")?'inline-block':'none'
                    },
                    on: {
                        click: () => {
                            this.deleteId = params.row.pkid;
                            this.modal2 = true;
                        }
                    }
                }),
            ])*/
            ]);
          },
        },
      ],
      eventDialogList: [
        {
          value: "1",
          label: "查询",
        },
        {
          value: "2",
          label: "删除",
        },
        {
          value: "3",
          label: "修改",
        },
        {
          value: "4",
          label: "添加",
        },
      ],
      step: {
        meetingname: "",
        title: "查询议题",
      },
      stepRules: {
        meetingname: [
          { required: true, message: "请选择会议", trigger: "blur" },
        ],
      },
      formInline: {
        user: "用户名",
        password: "",
        password2: "",
      },
      ruleInline: {
        password: [
          { required: true, message: "请输入密码.", trigger: "blur" },
          { type: "string", min: 6, message: "至少6位", trigger: "blur" },
          { trigger: "blur", validator: this.validateInput },
        ],
        password2: [
          { required: true, message: "请输入确认密码.", trigger: "blur" },
          { type: "string", min: 6, message: "至少6位", trigger: "blur" },
          { trigger: "blur", validator: this.validateInput },
        ],
      },
    };
  },
  methods: {
    //获取所属租户列表
    getCompanyList(){
      this.$app
        .post("/tenant/list", {})
        .then((res) => {
          if (res.data.code == 0) {
            this.companyList = res.data.data;
            let tenantId = localStorage.getItem("tenantId");
            if (tenantId) {
              this.choseValue = tenantId;
            } else{
              this.choseValue = this.companyList[0].pkid;
            }
          }
        });
    },
    //选择租户确定
    changeCompany(){
      this.$app.post("/tenant/editCurrentTenant", {tenantId: this.choseValue}).then((res) => {
        if (res.data.code == 0) {
          localStorage.setItem("tenantId", res.data.data.pkid);
          let that = this;
          this.$misc.findBoardRoomAll(this, (res) => {
            if (res.data.length == 0) {
              this.$store.commit("toggleReload",{vm:that,fn:()=>{
                //如果是在终端切换会议室 也要刷新数据，强制将id改为0
                if(that.$route.query.id){
                  that.$route.query.id = 0;
                }
              }});
              that.$store.commit('setMeetingRoomList', res.data);
              return
            }
            let roomId = res.data[0].id;
            let roomNo = res.data[0].roomNo;

            that.$store.commit('setMeetingRoomList', res.data);

            //修改当前操作的会议室
            that.$misc.editCurrBoardRoom(that, roomId, roomNo, (res) => {
              if (res.code == 0) {
                localStorage.setItem("currentMeetingId", "");
                localStorage.setItem("currentRoom", JSON.stringify(res.data));
                this.$store.commit("setMeetingRoomId", res.data.pkid);
                this.$store.commit("setMeetingRoomNo", res.data.roomNo);
                this.$store.commit("setMeetingRoomName", res.data.roomName);
                //重新获取websocket地址
                this.$misc.getSocketInfo(that, res => {

                    if(res.code == 0){
                        this.$store.commit("setServicePath", {address:res.data.wAddress,vm:this});
                    }
                    else{
                        // this.$store.commit("setServicePath", "") ;
                            this.$store.commit("setServicePath", {address:"",vm:this});
                    }
                    this.$store.commit("toggleReload",{vm:that,fn:()=>{
                        //如果是在终端切换会议室 也要刷新数据，强制将id改为0
                        if(that.$route.query.id){
                            that.$route.query.id = 0;
                        }
                    }});

                });
              }
              else {
                console.error("修改当前会议室失败");
              }
            });
          })
        } else{
          this.$Message.error(res.data.msg);
        }
      });
    },
    // 根据部门ID获取人员集合
    getUsersByDept(data) {
      if (data) {
        this.deptId = data.id;
        this.dataList();
      }
    },
    validateInput(rule, value, callback) {
      var regEn = /[`~!@#$%^&*()_+<>?:"{},.\/;'[\]]/im,
        regCn = /[·！#￥（——）：；“”‘、，|《。》？、【】[\]]/im;
      if (regEn.test(value) || regCn.test(value)) {
        return callback(new Error("包含特殊字符"));
      } else {
        return callback();
      }
    },
    dataList() {
      this.$app
        .post("/user/adminListByDept", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          userSearch: this.userSearch,
          deptId: this.deptId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.endSelectData = null;
            this.SelectedDatas = null;
            this.dataTotal = res.data.data.total;
            this.tableData1 = res.data.data.records;
          }
        });
    },
    //删除提示
    del() {
      this.delLoading = true;
      this.$app
        .post("/user/delete", {
          deleteIds: [this.deleteId],
        })
        .then((res) => {
          if (res.data.code == 0) {
            setTimeout(() => {
              this.delLoading = false;
              this.modal2 = false;
              if (res.data.msg != "") {
                this.$Message.success("删除成功!");
              } else {
                this.$Message.success("删除成功!");
              }
              this.changePage(1);
            }, 1000);
          } else {
            setTimeout(() => {
              this.delLoading = false;
              this.modal2 = false;
              this.$Message.error("删除失败");
            }, 1000);
          }
        });
    },
    //单个删除操作
    remove(index) {
      this.tableData1.splice(index, 1);
    },
    //选择删除
    ok() {
      if (this.endSelectData == null || this.endSelectData.length == 0) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }

      let delUserIds = [];

      this.endSelectData.forEach((item) => {
        delUserIds.push(item.pkid);
      });

      this.$app
        .post("/user/delete", {
          deleteIds: delUserIds,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.changePage(1);
          } else {
            this.$Message.error("删除失败");
          }
        });
    },
    //删除取消
    cancel() {
      this.endSelectData = null;
      this.SelectedDatas = null;
      this.$refs.selection.selectAll(false);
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
    addEventLog() {
      this.$router.push({
        name: "add_administrator",
      });
    },
    //修改密码
    passwordOK() {
      this.$refs["formInline"].validate((valid) => {
        if (valid) {
          if (this.formInline.password !== this.formInline.password2) {
            this.$Message.error("两次密码不一样");
          } else {
            this.$app
              .post("/user/changPwd", {
                userId: this.setId,
                pwd: this.formInline.password,
              })
              .then((res) => {
                if (res.data.code == 0) {
                  this.$Message.success("设置成功");
                } else {
                  this.$Message.error("设置失败");
                }
                this.userRefash = false;
              });
          }
        }
      });
    },
    //修改密码
    roleOK() {
      this.$app
        .post("/user/setRole", {
          userId: this.setId,
          roleIds: this.roleSelect.roleName,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("设置成功");
          } else {
            this.$Message.error("设置失败");
          }
          this.userIsAdmin = false;
        });
    },
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
    getTableChosedValue(selection, row) {
      //当多选的时候有变化的时候调用该方法
      this.selectall = false;
      this.SelectedDatas = selection;
    },
    selectAll(selection) {
      //全选
      this.selectall = true;
      this.SelectedDatas = selection;
    },
    handleSelectAll() {
      //全选
      this.selectall = false;
      this.SelectedDatas = false;
    },
    getAdminPassword() {
      this.$refs["formInline"].resetFields();
      this.$app
        .post("/user/get", {
          userId: this.setId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.userRefash = true;
            this.formInline.user = res.data.data.userCode;
            this.formInline.password = null;
            this.formInline.password2 = null;
          }
        });
    },
    getAdminRole() {
      this.roleSelect.roleName = [];
      this.roleSelect.userName = "";
      this.$app
        .post("/user/get", {
          userId: this.setId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.userIsAdmin = true;
            this.roleSelect.userName = res.data.data.userName;
          }
        });
      this.$app
        .post("/user/getUserRoleList", {
          userId: this.setId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.roleSelect.roleName = res.data.data;
          }
        });
    },
  },
  mounted() {
    this.dataList();
    if (this.$_isXtAdmin() || this.$_isSqAdmin() || this.$_isSjAdmin() || this.$_isAdmin()) {
      this.isXtAdmin = true;
      this.getCompanyList();
    }
  },
  created() {
    this.$app.post("/user/getCommonRoleList").then((res) => {
      if (res.data.code == 0) {
        this.roleList = res.data.data;
      }
    });
  },
};
</script>
