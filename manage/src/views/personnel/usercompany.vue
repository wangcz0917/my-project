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
</style>
<template>
  <div class="usercompany">
    <Row>
      <Col span="24">
        <Card shadow>
          <p slot="title">
            <span>部门目录</span>
            <!-- <Tooltip content="添加部门" placement="bottom" class="fr mr25"> -->
              <Button
                icon="ios-plus-empty"
                type="primary"
                @click="openAddModal()"
                size="small"
                class=" fr mr25"
              >添加部门</Button>
            <!-- </Tooltip> -->
          </p>
          <!--<div class="header">
            <span class="dpt">部门</span>
            <span class="fr btn">操作</span>
            <span class="fr name" style="margin-right: 25px; font-size: 14px">主管</span>
          </div>-->
          <draggable-tree
            :data="tree1data"
            :draggable="false"
            cross-tree="cross-tree"
            :ondragstart="drop"
            :ondragend="change"
            :load-data="loadData"
          >
            <div slot-scope="{ data, store }" @click="store.toggleOpen(data)">
              <template v-if="!data.isDragPlaceHolder">
                <b
                  v-if="data.children &amp;&amp; data.children.length"
                  class="fl w16 db ml-16"
                >
                  <Icon v-show="!data.open" type="arrow-right-b"></Icon>
                  <Icon v-show="data.open" type="arrow-down-b"></Icon>&nbsp;
                </b>
                <span style="width:70%;display:inline-block;">
                  <Icon type="ios-folder-outline" class="w12 m4"></Icon>
                  <span>{{ data.text }}</span>
                </span>
                <span class="fr" style="width: 220px; text-align: right">
                  <!-- <Tooltip content="修改" placement="top"> -->
                    <Button
                      icon="ios-compose-outline"
                      type="success"
                      size="small"
                      @click.stop="openEditModal(data)"
                    >修改</Button>
                  <!-- </Tooltip>
                  <Tooltip content="添加" placement="top"> -->
                    <Button
                      icon="ios-plus-empty"
                      type="primary"
                      size="small"
                      @click.stop="openAddNodeModal(data)"
                    >添加</Button>
                  <!-- </Tooltip>
                  <Tooltip content="删除" placement="top"> -->
                    <Button
                      icon="ios-minus-empty"
                      type="error"
                      size="small"
                      @click.stop="delconfig(data)"
                    >删除</Button>
                  <!-- </Tooltip> -->
                  <!--<Tooltip content="主管" placement="top">
                    <Button
                      icon="person"
                      type="primary"
                      @click.stop="personClick(data)"
                      class="db fr lh1"
                    ></Button>
                  </Tooltip>-->
                </span>
                <span class="fr" style="font-size: 14px">{{ data.directorName }}</span>
              </template>
            </div>
          </draggable-tree>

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
        </Form>
      </div>
      <div slot="footer">
        <Button type="text" @click="removeValidate">取消</Button>
        <Button type="primary" :loading="confirm_loading" @click="saveDept">确认</Button>
      </div>
    </Modal>

    <Modal
      :mask-closable="false"
      v-model.trim="addUserModal"
      width="800"
      id="addUserModal"
    >
      <p slot="header" style="color:#2d8cf0;">
        <Icon type="checkmark-round"></Icon>
        <span>添加人员</span>
      </p>
      <Row :gutter="24">
        <Col span="6">
          <Tree
            class="leftMenuTree"
            :data="deptTreeData"
            @on-select-change="getUsersByDept"
            empty-text="请先添加部门！"
          ></Tree>
        </Col>
        <Col span="18">
          <Input
            v-model.trim="searchUserVal"
            style="padding:14px 16px;"
            :maxlength="255"
            @on-change="searchUser"
            placeholder="请输入人员名称"
          >
            <Button slot="append" icon="ios-search" id="btnSearchUser"></Button>
          </Input>
          <div id="userList">
            <Card
              dis-hover
              :bordered="false"
              v-for="(dept, i) in deptUserList"
              :key="i"
            >
              <p slot="title">
                {{ dept.deptName }} ({{
                  dept.userList.length
                }})
              </p>
              <RadioGroup
                v-model.trim="choosePerson"
              >
                <Radio
                  v-for="(user) in dept.userList"
                  :key="user.userID"
                  :label="user.userID"
                  :disabled="user.disabled"
                  style="display: inline-flex;align-items: center;"
                >
                  <span
                    style="word-wrap:break-word;width:8em;margin-left:.5em;"
                    >{{ user.userName }}</span
                  >
                </Radio>
              </RadioGroup>
              <div
                v-if="dept.userList.length == 0"
                style="text-align: center; color: #aaa;"
              >
                该部门无人员
              </div>
            </Card>
          </div>
        </Col>
      </Row>
      <div slot="footer">
        <Button type="text" @click="addUserModal = false">关闭</Button>
        <Button type="primary" @click="addTopicUsers">确定</Button>
      </div>
    </Modal>
  </div>
</template>
<script>
// import { DraggableTree } from "vue-draggable-nested-tree";
export default {
  components: {
    DraggableTree: vueDraggableNestedTree.DraggableTree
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
      editNodeSort:[],//修改树的排序
      editNodeCount:0,
      addUserModal: false,
      // 部门树结构
      deptTreeData: [],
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
        sort:""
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
      buttonProps: {
        type: "ghost",
        size: "small"
      }
    }
  },
  methods: {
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
          this.initData()
        } else {
          this.$Message.error(response.data.msg)
        }
      })
    },
    //初始化部门列表
    initDeptList() {
      this.$app.post("/dept/getList?a=" + Math.random(), {}).then(response => {
        if (response.data.code == 0) {
          let treeData = response.data.data.data;
          treeData.unshift(
            { title: "全部人员", selected: true, id: 0 },
            { title: "其他人员", selected: false, id: -1 }
          )

          this.deptTreeData = response.data.data.data;
        } else {
          //console.log(response.data.msg);
        }
      })
    },
    // 修改主管
    personClick(data) {
      this.nowClickDpt = data.id
      this.choosePerson = data.directorId
      this.addUserModal = true
    },

    // 清空表单验证，关闭模态框
    removeValidate() {
      this.deptModal = false
      this.$refs["deptStep"].resetFields()
    },
    openAddModal() {
      this.title = "增加部门"
      this.deptModal = true
      this.deptStep = { id: 0, parentDpt: 0, deptName: "",sort: "" }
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
      this.deptStep.deptName = data.text
      //若部门序号未到四位自动补全
      this.deptStep.sort = (Array(4).join(0) + data.sort).slice(-4);
    },
    //加载数据
    loadData(item, callback) {
      this.$app
        .post("/dept/getDepartmentList", {
          // "userSearch": this.userSearch,
          pageSize: this.pageSize,
          pageNo: parseInt(this.currentPage)
        })
        .then(response => {
          if (response.data.code == 0) {
            this.tree1data = response.data.data.data?response.data.data.data:[];
          }
        })
        .catch(response => {
          //console.log(response);
        })

      // this.tree1data = [
      // 	{
      // 		title: 'children',
      // 		loading: false,
      // 		children: [],
      // 	},
      // 	{
      // 		title: 'children',
      // 		loading: false,
      // 		children: [],
      // 	},
      // ];

      // callback(data);
    },

    initData() {
      this.$app
        .post("/dept/getDepartmentList", {
          pageSize: this.pageSize,
          pageNo: parseInt(this.currentPage)
        })
        .then(res => {
          if (res.data.code == 0 && res.data.data != "") {
            this.tree1data = res.data.data.data?res.data.data.data:[];
            //console.log(this.tree1data, 'this.tree1data')

          } else {
            this.tree1data = []
          }
        })
    },
    saveDept() {
      this.$refs.deptStep.validate(valid => {
        if (valid) {
          // 增加确认添加按钮的加载
          this.confirm_loading = true;
          if (this.title == "增加部门") {
            this.$app
              .post("/dept/addDepartment", { dptName: this.deptStep.deptName,sort:this.deptStep.sort})
              .then(res => {
                if (res.data.code == 0) {
                  this.$Message.success("保存成功")
                  this.initData()
                }
              })
          } else if (this.title == "编辑部门") {
            let depts = []
            let dept = {}
            dept.pkid = this.deptStep.id
            dept.dptName = this.deptStep.deptName
            dept.sort = this.deptStep.sort
            depts.push(dept)
            this.$app.post("/dept/editDepartment", { depts: depts }).then(res => {
              if (res.data.code == 0) {
                this.$Message.success("保存成功")
                this.initData()
              }
            })
          } else {
            this.$app
              .post("/dept/addDepartment", {
                parentDpt: this.deptStep.parentDpt==0?'':this.deptStep.parentDpt,
                dptName: this.deptStep.deptName,
                sort: this.deptStep.sort
              })
              .then(res => {
                if (res.data.code == 0) {
                  this.$Message.success("保存成功")
                  this.initData()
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
        this.$Message.error("该部门下有子部门，请先删除子部门")
        this.modal2 = false
        this.dataTemp = []
      } else {
        this.$app
          .post("/dept/delDepartment", { pkid: this.dataTemp.id })
          .then(res => {
            if (res.data.code == 0) {
              this.initData()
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
              this.initData()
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
    this.initData();
    this.initDeptList();
    // this.getUsersByDept([{ id: 0 }], "");
  }
}
</script>
