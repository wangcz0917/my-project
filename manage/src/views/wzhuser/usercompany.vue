<style lang="less">
.usercompany {
  .ivu-card-head p {
    height: 31px;
    line-height: 31px;
  }

  .fl {
    float: left;
  }
  .fr {
    float: right;
  }
  .m4 {
    margin: 0 4px;
  }
  .mr25 {
    margin-right: 25px;
  }
  .w12 {
    width: 12px;
  }
  .w16 {
    width: 16px;
  }

  .db {
    display: block;
  }
  .ml-16 {
    margin-left: -16px;
  }

  /*树一*/
  .ivu-tree {
    min-width: 50%;
    max-width: 100%;
    display: inline-block;
  }
  .ivu-tree ul {
    font-size: 16px;
  }

  .ivu-tree ul li > span:nth-child(2) {
    border-bottom: 1px #eee solid;
    padding: 5px 0;
  }
  /*树二*/
  .he-tree {
    padding: 0px 20px;
    min-width: 300px;
  }

  .tree-node-inner {
    padding: 0 0 10px 0;
    border-bottom: 1px solid #eee;
    line-height: 27px;
    cursor: auto;
  }
  .tree-node-inner:hover {
    background-color: #f8f8f9;
  }

  .draggable-placeholder-inner {
    border: 1px dashed #0088f8;
    box-sizing: border-box;
    background: rgba(0, 136, 249, 0.09);
    color: #0088f9;
    text-align: center;
    padding: 0;
    display: flex;
    align-items: center;
  }
  .ivu-btn>.ivu-icon{
    line-height: 23px;
  }
}

#addUserModal {
  .ivu-row {
    border: 1px solid #dddee1;
    margin: 0 !important;
    height: 600px;
    overflow: hidden;

    & > div:nth-child(1) {
      height: 100%;
      overflow-y: auto;
      border-right: 1px solid #dddee1;
      padding: 12px;

      &::-webkit-scrollbar-track {
        background: #eee;
        border-radius: 5px;
      }

      &::-webkit-scrollbar {
        width: 10px;
        height: 10px;
        border-radius: 5px;
      }

      &::-webkit-scrollbar-thumb {
        background: #ccc;
        border-radius: 5px;
      }
    }

    & > div:nth-child(2) {
      padding: 0 !important;
      height: 90%;

      #userList {
        height: 100%;
        overflow-y: auto;

        &::-webkit-scrollbar-track {
          background: #eee;
          border-radius: 5px;
        }

        &::-webkit-scrollbar {
          width: 10px;
          height: 10px;
          border-radius: 5px;
        }

        &::-webkit-scrollbar-thumb {
          background: #ccc;
          border-radius: 5px;
        }
      }

      .ivu-card-head {
        border-top: 1px solid #e9eaec;
        background: #f3f3f3;
        border-bottom: none;
      }

      .ivu-card-body {
        label {
          width: 8.5em;
          margin: 1em 3.4em 1em 0;

          &:nth-child(4n) {
            margin: 1.5em 0;
          }
        }
      }
    }

    .ivu-tree {
      width: 100%;
      display: inline-block;

      &.leftMenuTree {
        & > .ivu-tree-children {
          color: #495060 !important;
        }
      }

      ul {
        font-size: 14px;

        li {
          margin: 0;

          & > span:nth-child(2) {
            border-bottom: 1px #eee solid;
          }
        }
      }

      .ivu-tree-title:hover {
        color: #2d8cf0;
        background-color: #f2f2f2 !important;
      }

      .ivu-tree-title-selected {
        color: #2d8cf0;
        background-color: transparent !important;
      }

      .ivu-tree-title {
        line-height: 40px;
        vertical-align: middle;
        width: 90%;
      }
    }
  }
}
.header {
  font-weight: bold;
  span {
    display: inline-block;
  }
  .dpt {
    width: 70%;
    padding-left: 10px;
  }
  .name {
    // margin-right: 25px;
    font-size: 14px;
  }
  .btn {
    width: 220px;
    text-align: center;
  }
}

// 修改部门的样式
#easyTreeDepartment{
  .el-tree-node.is-focusable{
    height: 36px !important;
    border-bottom: 1px solid #eee;
    padding-right: 20px;
  }

  .el-tree-node__content{
    height: 36px !important;
    line-height: 36px;
  }

  .el-checkbox{
    margin-right: 6px;
  }

  .el-tree-node__content:hover{
    background: #f8f8f9;
  }
}
</style>
<template>
  <div class="usercompany">
    <Row>
      <Col span="24">
        <Card shadow>
          <p slot="title">
            <span>部门目录</span>
              <Button
                icon="ios-plus-empty"
                type="primary"
                @click="openAddModal()"
                size="small"
                class="fr"
                style="margin-right: 6px;"
                v-if="!$_isSqAdmin()"
              >增加到当前部门</Button>

              <Button type="warning" 
                @click="okAuthorize" 
                v-if="$_isSqAdmin() && $misc.getSecrecySystem()" 
                size="small"
                icon="android-checkbox-outline"
                class="fr"
                style="margin-right: 6px;"
                :loading="authorizeLoading"
              >
                一键授权
              </Button>
          </p>
          <!--<div class="header">
            <span class="dpt">部门</span>
            <span class="fr btn">操作</span>
            <span class="fr name" style="margin-right: 25px; font-size: 14px">主管</span>
          </div>-->

          <iviewScroll
            height="594"
            ref="iviewScroll"
            @amendBtn="openEditModal"
            @addBtn="openAddNodeModal"
            @deleteBtn="delconfig"
            @authorizeBtn="authorizeBtn"
            :isShowBtn=true
            :isBtnType=false
          ></iviewScroll>

          <Row class="mainFooter" type="flex" align="middle" justify="center">
            <Col span="6">
              <Row type="flex" justify="start" class="mainFooterL">
              </Row>
            </Col>
            <Col span="24">
              <Row type="flex" justify="center" class="mainFooterC">
                <!-- 文字描述 -->

              </Row>
            </Col>
            <Col span="6">
              <Row type="flex" justify="end" class="mainFooterR">
              </Row>
            </Col>
          </Row>
          <!--删除提示框-->
          <Modal :mask-closable="false" v-model.trim="modal2" width="360">
            <p slot="header" style="color:#f60;text-align:center">
              <Icon type="information-circled"></Icon>
              <span>确认删除</span>
            </p>
            <div style="text-align:center">
              <p>删除后将无法恢复</p>
            </div>
            <div slot="footer">
              <Button
                type="error"
                size="large"
                long
                :loading="modal_loading"
                @click="delNodeTree()"
                >删除</Button
              >
            </div>
          </Modal>
        </Card>
      </Col>
    </Row>

    <Modal
      :mask-closable="false"
      v-model.trim="deptModal"
      width="360"
      @on-cancel="removeValidate"
    >
      <p slot="header">
        <span>{{ title }}</span>
      </p>
      <div style="text-align:center">
        <Form
          ref="deptStep"
          :model="deptStep"
          :rules="deptStepRules"
          :label-width="90"
          label-position="right"
        >
          <FormItem label="部门名称：" prop="deptName">
            <Input
              v-model.trim="deptStep.deptName"
              placeholder="请输入部门名称"
            ></Input>
          </FormItem>
          <FormItem label="部门序号：" prop="sort">
            <Input
              v-model.trim="deptStep.sort"
              placeholder="请输入部门序号"
              :maxlength="4"
            ></Input>
          </FormItem>
          <FormItem label="部门领导：">
            <Button type="primary" style="float: left;" @click="perPeopleModal = true">{{ selectRadioUser.nickname?selectRadioUser.nickname:"选择部门领导" }}</Button>
            <userSeletModal
              :peopleModal="perPeopleModal"
              @module-colse="perPeopleModal = false"
              @radio-end="addUserConfirm"
              componentType="radio"
              :modelUserData="modelUserData"
              @getUserData="getUsersByDept1"
              :selectRadioUser="selectRadioUser"
              :isShowStyle="true">
            </userSeletModal>
          </FormItem>
        </Form>
      </div>
      <div slot="footer">
        <Button type="text" @click="removeValidate">取消</Button>
        <Button type="primary" :loading="confirm_loading" @click="saveDept">确认</Button>
      </div>
    </Modal>

    <!-- 授权 -->
    <AuthorizeModal
      ref="authorizeModal"
      @handleStatusChange="handleStatusChange"
      :statusEnums="statusEnums"
      :systemObj="systemObj">
    </AuthorizeModal>
  </div>
</template>
<script>
import VueEasyTree from "@/components/vue-easy-tree";
import userSeletModal from "@/components/userSelet-modal/userSeletModal";
import AuthorizeModal from "@/components/authorizeModal/authorizeModal";
import iviewScroll from "@/components/iviewScroll/iviewScroll";
export default {
  components: {
    VueEasyTree,
    iviewScroll,
    userSeletModal,
    AuthorizeModal
  },
  data() {
    var that = this;
    // 验证部门序号
    const checkDeptSort = (rule, value, callback) => {
      if (isNaN(value)) {
        callback(new Error("请输入数字"));
      } else  if (value>=0){
        callback();
      }else{
        callback(new Error("部门序号不能小于0！"));
      }
    };
    return {
      props:{                // 部门数据格式
        children: 'children',
        label: 'title'
      },
      editNodeSort:[],//修改树的排序
      editNodeCount:0,
      addUserModal: false,
      searchUserVal: "", //人员搜索内容
      deptUserList: [],
      choosePerson: '', //当前选中的人员
      nowClickDpt: '', //当前用户点击的部门id

      title: "增加部门",
      deptModal: false,
      deptStep: {
        id: 0,
        parentDpt: 0,
        deptName: "",
        sort:"",
        directorId:"",
      },
      deptStepRules: {
        deptName: [
          { required: true, trigger: "blur", message: "部门名称不能为空" },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur"
          }
        ],
        sort: [
          { required: true, trigger: "blur", message: "部门序号不能为空" },
          { trigger: 'blur', validator: checkDeptSort },
        ]
      },
      thisChild: "", //子部门
      tree1data: [
        /*{
          title: "根节点",
          text: "根节点",
          id: "根节点",
          loading: false,
          children: []
        }*/
      ],
      rootTemp: [],
      nodeTemp: [],
      dataTemp: [],
      modal2: false,
      confirm_loading: false,// 确认loading点击多次限制
      modal_loading: false,
      datamain: [
        {
          title: "parent 1",
          expand: true,
          render: (h, { root, node, data }) => {
            return h(
              "span",
              {
                style: {
                  display: "inline-block",
                  width: "100%"
                }
              },
              [
                h("span", [
                  h("Icon", {
                    props: {
                      type: "ios-folder-outline"
                    },
                    style: {
                      marginRight: "8px"
                    }
                  }),
                  h("span", data.title)
                ]),
                h(
                  "span",
                  {
                    style: {
                      display: "inline-block",
                      float: "right",
                      marginRight: "32px"
                    }
                  },
                  [
                    h(
                      "Tooltip",
                      {
                        props: {
                          transfer: true,
                          content: "修改",
                          placement: "top"
                        }
                      },
                      [
                        h("Button", {
                          props: Object.assign({}, this.buttonProps, {
                            icon: "ios-compose-outline",
                            type: "primary"
                          }),
                          style: {
                            marginRight: "8px"
                          },
                          on: {
                            click: () => {
                              this.edit(root, node, data)
                            }
                          }
                        })
                      ]
                    ),
                    h(
                      "Tooltip",
                      {
                        props: {
                          transfer: true,
                          content: "添加",
                          placement: "top"
                        }
                      },
                      [
                        h("Button", {
                          props: Object.assign({}, this.buttonProps, {
                            icon: "ios-plus-empty",
                            type: "primary"
                          }),
                          style: {
                            width: "52px"
                          },
                          on: {
                            click: () => {
                              this.add(root, node, data)
                            }
                          }
                        })
                      ]
                    )
                  ]
                )
              ]
            )
          },
          children: [
            {
              title: "child 1-1",
              expand: true,
              children: [
                {
                  title: "leaf 1-1-1",
                  expand: true
                },
                {
                  title: "leaf 1-1-2",
                  expand: true
                }
              ]
            },
            {
              title: "child 1-2",
              expand: true,
              children: [
                {
                  title: "leaf 1-2-1",
                  expand: true
                },
                {
                  title: "leaf 1-2-1",
                  expand: true
                }
              ]
            }
          ]
        }
      ],

      count:20,
      pageNo:1,
      pageSize:40,
      depId:null,
      total:0,

      buttonProps: {
        type: "ghost",
        size: "small"
      },

      perPeopleModal:false,   // 人员弹框
      modelUserData:[],       // 人员数组
      selectRadioUser:{},       // 已选择人员
      pageNo:1,
      pageSize:200,
      // 点击要授权的数据
      authorizeData:{},
      // 部门状态枚举
      statusEnums:{},
      // 一键授权状态
      authorizeLoading: false,
      // 授权内容
      systemObj:{},
    }
  },
  methods: {
    // 点击一键授权
    okAuthorize(){
      this.authorizeData = {};
      this.systemObj.originallyText = "";
      this.$refs.authorizeModal.authModal = true;
    },
    // 点击授权
    async authorizeBtn(item){
      item.authorizedContent = item.authorizedContent;
      try {
        item.authorizedContent = JSON.parse(item.authorizedContent);
      } catch (error) {
        
      }
      this.systemObj.originallyText = "";
      if (item.authorizedContent.isCreate) {
        this.systemObj.originallyText = "添加部门";
      } else{
        item.sort = (Array(4).join(0) + item.sort).slice(-4);
        item.authorizedContent.sort = (Array(4).join(0) + item.authorizedContent.sort).slice(-4);
        this.systemObj.originallyText += "部门名称由：“" + item.title +"”" + "修改为“" + item.authorizedContent.name +"”\n";
        this.systemObj.originallyText += "部门序号由：“" + item.sort +"”" + "修改为“" + item.authorizedContent.sort +"”\n";

        //  是否有领导人员
        if (item.directorName || item.authorizedContent.directorId) {
          this.systemObj.originallyText += "部门领导由：“" + (item.directorName?item.directorName:"无") +"”";
          // 有要授权的领导人员进行查询人员名称
          if (item.authorizedContent.directorId) {
            await this.$app
              .post("/user/get", {
                userId: item.authorizedContent.directorId,
              })
              .then((res) => {
                if (res.data.code == 0) {
                  this.systemObj.originallyText += "修改为“" + res.data.data.nickname +"”\n";
                }
              });
          } else{
            this.systemObj.originallyText += "修改为“无”\n";
          }
        }
      }
      this.authorizeData = item;
      this.$refs.authorizeModal.authModal = true;
    },
    // 改变部门状态
    handleStatusChange(formValidate){
      // 一键授权
      let params = {
        ids:[],
        status: formValidate.status, 
        authorizedRemark: formValidate.authorizedRemark
      }
      // 单个授权
      if (this.authorizeData.id) {
        params = {
          ids: [this.authorizeData.id],
          status: formValidate.status,
          authorizedRemark: formValidate.authorizedRemark,
        }
      } else{
        this.authorizeLoading = true;
      }
      // 授权
      this.$app
      .post("/dept/authorize", params)
      .then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("授权成功");
          this.$refs.iviewScroll.changesDataCon(this.deptStep,2)
        } else {
          this.$Message.error(res.data.msg);
        }
        this.authorizeLoading = false;
      });
    },
    addUserConfirm(choosePerson,choosePersonRecordData){
      this.selectRadioUser = choosePersonRecordData;
      this.deptStep.directorId = choosePerson;
      this.perPeopleModal = false;
    },
    getUsersByDept1 (data, searchVal) {
      if(data[0].type){
        this.pageNo++
      }else if(data[0].type==undefined){
        this.pageNo=1
        this.modelUserData=[]
      }
      let userData = [];
      let userType = JSON.parse(sessionStorage.getItem("emums")).userType;
      this.$app
        .post("/meeting-appoint/selector-users?a=" + Math.random(), {
          "departmentId": data[0].id,
          "search": searchVal,
          "pageNo":this.pageNo,
          "pageSize":this.pageSize,
          "onlyMeetingServiceUser":false,     // 查询会务人员
          "userTypes": [userType.normal, userType.work, userType.clerk],   // 查询人员类型
        },false,true)
        .then((response) => {
          if (response.data.code == 0) {
            var data={}
            data.total=response.data.data.total
            data.userList=[]
            response.data.data.records.map((item,index)=>{
              data.userList.push({
                nickname:item.nickname,
                id:item.pkid,
                pkid:item.pkid,
                encryptLevel:item.encryptLevel,
                encryptLevelText:item.encryptLevelText
              })
            })

            // response.data.data.userList=response.data.data.records
            userData.push(data);
            if(this.modelUserData.length>0){
              var userList=JSON.parse(JSON.stringify(this.modelUserData[0]))
              var newUserList =  JSON.parse(JSON.stringify(userData[0]));
              for(var i=0;i<newUserList.userList.length;i++){
                userList.userList.push(newUserList.userList[i])
              }

              userData[0].userList= userList.userList

              this.modelUserData = JSON.parse(JSON.stringify(userData));

            }else{
              this.modelUserData = userData;
            }

          }
        });
    },
    // getPersonData: function (userID) {
    //   var self = this;
    //   var person = $.grep(self.persons, function (pItem) {
    //     return pItem.userID == userID;
    //   });

    //   return person.length > 0 ? person[0] : null;
    // },
    // checkUserIsExist (userID) {
    //   let isExist = false;
    //   let user = this.ControlCenter.getPersonData(userID);
    //   if (user) {
    //     isExist = true;
    //   }
    //   return isExist;
    // },
    showTree(){

    },
    // 根据部门ID获取人员集合
    getUsersByDept(data, searchVal) {
      this.data = data
      if (data.length > 0) {
        if (!(searchVal && searchVal != "")) {
          searchVal = ""
        }
        this.$app
          .post("/user/getListByDept?a=" + Math.random(), {
            deptID: data[0].id,
            key: searchVal,
          })
          .then(response => {
            if (response.data.code == 0) {
              $.each(response.data.data, (i, deptEn) => {
                deptEn.indeterminate = false
                deptEn.checked = false
                deptEn.disabled = false
                deptEn.isExistList = []

                let disabledList = deptEn.userList.filter(item => item.disabled)
                if (disabledList.length == deptEn.userList.length) {
                  deptEn.disabled = true
                }

                deptEn.multiChecked = $.extend([], deptEn.isExistList)

                if (deptEn.isExistList.length == deptEn.userList.length) {
                  deptEn.checked = true
                  deptEn.disabled = true
                } else if (deptEn.isExistList.length > 0) {
                  deptEn.indeterminate = true
                }
              })
              this.deptUserList = response.data.data
            }
          })
        $("#btnSearchUser")
          .off("click")
          .on("click", () => {
            this.getUsersByDept(data, this.searchUserVal)
            /*if (this.searchUserVal != '') {
                                this.getUsersByDept(data, this.searchUserVal);
                            } else {
                                this.ControlCenter.message('请输入人员名称！');
                            }*/
          })
      }
    },
    searchUser() {
      this.getUsersByDept(this.data, this.searchUserVal)
    },
    addTopicUsers() {
      this.$app.post("/dept/edit/director", {
        departmentId: this.nowClickDpt,
        userId: this.choosePerson
      }).then(response => {
        if (response.data.code == 0) {
          this.$Message.success('人员修改成功')
          this.addUserModal = false
        } else {
          this.$Message.error(response.data.msg)
        }
      })
    },
    // 修改主管
    personClick(data) {
      this.nowClickDpt = data.id
      this.choosePerson = data.directorId
      this.addUserModal = true
    },

    // 清空表单验证关闭模态框
    removeValidate() {
      this.deptModal = false
      this.$refs["deptStep"].resetFields()
    },
    openAddModal() {
      this.selectRadioUser = {};
      this.title = "增加到当前部门"
      this.deptModal = true
      var parentDpt=this.$refs.iviewScroll.depId
      this.deptStep = { id: 0, parentDpt: parentDpt, deptName: "",sort: "" }
    },
    openAddNodeModal(data) {
      this.title = "增加子部门"
      this.deptModal = true
      this.deptStep = { id: 0, parentDpt: data.id, deptName: "" ,sort: ""}
    },
    openEditModal(data) {
      this.title = "编辑部门"
      this.deptModal = true
      this.deptStep.id = data.id
      this.deptStep.deptName = data.title
      this.deptStep.directorId = data.directorId;
      this.selectRadioUser = {
        "nickname": data.directorName,
        "id": data.directorId
      };
      //若部门序号未到四位自动补全
      this.deptStep.sort = (Array(4).join(0) + data.sort).slice(-4);
    },

    // 函数防抖
    debounce(handle, delay) {
      let timer = null;
      return function () {
        let _self = this,
          _args = arguments;
        clearTimeout(timer);
        timer = setTimeout(function () {
          handle.apply(_self, _args)
        }, delay)
      }
    },

    saveDept() {
      this.$refs.deptStep.validate(valid => {
        if (valid) {
          // 增加确认添加按钮的加载
          this.confirm_loading = true;
          if (this.title == "增加部门") {
            this.$app
              .post("/dept/addDepartment", {
                dptName: this.deptStep.deptName,
                sort:this.deptStep.sort,
                directorId: this.deptStep.directorId,
              })
              .then(res => {
                if (res.data.code == 0) {

                  this.$Message.success("保存成功")
                  this.$refs.iviewScroll.changesDataCon(this.deptStep,2)
                }
              })
          } else if (this.title == "编辑部门") {
            let dept = {}
            dept.pkid = this.deptStep.id
            dept.dptName = this.deptStep.deptName
            dept.sort = this.deptStep.sort
            dept.directorId = this.deptStep.directorId
            this.$app.post("/dept/editDepartment", dept ).then(res => {
              if (res.data.code == 0) {
                this.$Message.success("保存成功")
                this.$refs.iviewScroll.changesDataCon(this.deptStep,1)
              }
            })
          } else {
            this.$app
              .post("/dept/addDepartment", {
                parentDpt: this.deptStep.parentDpt==0?'':this.deptStep.parentDpt,
                dptName: this.deptStep.deptName,
                sort: this.deptStep.sort,
                directorId: this.deptStep.directorId,
              })
              .then(res => {
                if (res.data.code == 0) {
                  this.$Message.success("保存成功")
                  this.$refs.iviewScroll.changesDataCon(this.deptStep,2)
                }
              })
          }
          this.deptModal = false;
          // 当前指向
          var that = this;
          // 延迟取消确认添加按钮的加载
          setTimeout(function () {
            that.confirm_loading = false;
          }, 1000);


        }
      })
    },

    delconfig(data) {
      this.modal2 = true
      this.dataTemp = data
      //console.log(data)
      this.thisChild = data.children
    },
    //删除
    delNodeTree() {
      // 增加确认添加按钮的加载
      this.modal_loading = true;
      if (this.thisChild.length > 0) {
        this.$Message.error("该部门下有子部门请先删除子部门")
        this.modal2 = false
        this.dataTemp = []
      } else {
        this.$app
          .post("/dept/delDepartment", { pkid: this.dataTemp.id })
          .then(res => {
            if (res.data.code == 0) {
              this.$Message.success("删除成功")
              this.$refs.iviewScroll.changesDataCon(this.dataTemp,3)
              this.modal2 = false
              this.dataTemp = []
            }
          })
      }
      // 当前指向
      var that = this;
      // 延迟取消确认添加按钮的加载
      setTimeout(function () {
        that.modal_loading = false;
      }, 1000);
    },
    //树二拖动
    drop(node, nodeVm, store) {
      //
      //console.log("拖动开始",arguments)
    },
    //树二结束
    change(node, nodeVm, store) {
      let depts = []
      setTimeout(() => {
        let children = node.parent.children
        // 获取排序
        children.forEach((child, index) => {
          let dept = {}
          dept.pkid = child.id
          if (dept.pkid == node.id) {
            dept.ParentDpt = node.parent.id == undefined ? 0 : node.parent.id
            dept.path = this.calcPath(node.parent)
          }
          dept.sort = index
          depts.push(dept)
        })

        this.$app
          .post("/dept/editDepartment", {
            depts: depts
          })
          .then(res => {
            if (res.data.code == 0) {
              this.$Message.success("保存成功")
            }
          })
      }, 20)
    },
    calcPath(node) {
      if (node == undefined || node.id == undefined || node.id == 0) {
        return "/"
      } else {
        let path = this.calcPath(node.parent)
        return path + node.id + "/"
      }
    }
    /* drapStart() {
      //console.log("拖动开始", arguments);
    },
    dropEnd() {
      //console.log("拖动结束", arguments);
    },
    drapChange() {
      //console.log("位置改变", arguments);
    } */
  },
  mounted() {},
  created() {
    this.statusEnums = JSON.parse(sessionStorage.getItem('emums')).departmentStatusEnums;
    this.tree1data = []

    var that=this

  }
}
</script>
