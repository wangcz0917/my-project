
<template>
  <div id="userrankPage">
    <Row>
      <Col span="24">
      <Card shadow>
        <p slot="title">
          <span>职位目录</span>
          <!-- <Tooltip content="添加职位"
                   placement="bottom"
                   class="fr mr25"> -->
            <Button icon="ios-plus-empty"
                    type="primary"
                    size="small"
                    @click="openAddModal()"
                    v-if="!$_isSqAdmin()"
                    class="fr mr25">添加职位</Button>

            <Button type="warning" 
              @click="okAuthorize" 
              v-if="$_isSqAdmin() && $misc.getSecrecySystem()" 
              icon="android-checkbox-outline"
              class="fr mr25"
              size="small"
              :loading="authorizeLoading"
            >
              一键授权
            </Button>
          <!-- </Tooltip> -->
        </p>
        <draggable-tree ref="tree"
                        :data="tree1data"
                        :draggable="false"
                        cross-tree="cross-tree"
                        :ondragstart="drop"
                        :ondragend="change"
                        :load-data="initData">
          <div slot-scope="{ data, store }"
               @click="store.toggleOpen(data)">
            <template v-if="!data.isDragPlaceHolder">
              <b v-if="data.children &amp;&amp; data.children.length"
                 class="fl w16 db ml-16">
                <Icon v-show="!data.open"
                      type="arrow-right-b"></Icon>
                <Icon v-show="data.open"
                      type="arrow-down-b"></Icon>
                &nbsp;
              </b>
              <span style="width: 78%; display: inline-block">
                <Icon type="ios-folder-outline"
                      class="w12 m4"></Icon>
                <span>{{ data.text }}</span>
                &nbsp;
                <span 
                  v-if="$misc.getSecrecySystem() && data.status != statusEnums.unauthorized.value" 
                  :style="'color:' + setStatusFun(data).color"
                  >({{ setStatusFun(data).text }})
                </span>

                <Tooltip 
                  v-if="$misc.getSecrecySystem() && data.status == statusEnums.unauthorized.value" 
                  transfer 
                  placement="top" 
                  :content="data.authorizedRemark">
                  <span :style="'color:' + setStatusFun(data).color">({{ setStatusFun(data).text }})</span>
                </Tooltip>
              </span>
              <span class="fr">
                <Button
                  v-if="$_isSqAdmin() && $misc.getSecrecySystem()"
                  type="warning"
                  icon="android-checkbox-outline"
                  size="small"
                  :disabled="data.status != statusEnums.authorizing.value"
                  @click.stop="authorizeBtn(data)"
                  >授权</Button>
                <!-- <Tooltip content="修改"
                         placement="top"> -->
                  <Button icon="ios-compose-outline"
                          type="success"
                          size="small"
                          v-if="!$_isSqAdmin()"
                          :disabled="data.status == statusEnums.authorizing.value"
                          @click.stop="openEditModal(data)"
                          >修改</Button>
                <!-- </Tooltip> -->
                <!-- <Tooltip content="添加"
                         placement="top"> -->
                  <!-- <Button icon="ios-plus-empty"
                          type="primary"
                          size="small"
                          @click.stop="openAddNodeModal(data)"
                          v-if="!$_isSqAdmin()"
                          >添加</Button> -->
                <!-- </Tooltip> -->
                <!-- <Tooltip content="删除"
                         placement="top"> -->
                  <Button icon="ios-minus-empty"
                          type="error"
                          size="small"
                          @click.stop="delNodeTree(data)"
                          v-if="!$_isSqAdmin()"
                          >删除</Button>
                <!-- </Tooltip> -->
              </span>
            </template>
          </div>
        </draggable-tree>
        <Row class="mainFooter"
             type="flex"
             align="middle"
             justify="center">
          <Col span="6">
          <Row type="flex"
               justify="start"
               class="mainFooterL"> </Row>
          </Col>
          <Col span="24">
          <Row type="flex"
               justify="center"
               class="mainFooterC">
            <!-- 文字描述 -->

          </Row>
          </Col>
          <Col span="6">
          <Row type="flex"
               justify="end"
               class="mainFooterR"> </Row>
          </Col>
        </Row>
        <!-- <Tree :data="datamain" :render="renderContent" style="width: 100%;"></Tree> -->
        <!--删除提示框-->
        <Modal :mask-closable="false"
               v-model.trim="modal2"
               width="360">
          <p slot="header"
             style="color: #f60; text-align: center">
            <Icon type="information-circled"></Icon>
            <span>确认删除</span>
          </p>
          <div style="text-align: center">
            <p>删除后将无法恢复</p>
          </div>
          <div slot="footer">
            <Button type="error"
                    size="large"
                    long
                    :loading="modal_loading"
                    @click="delitem">删除</Button>
          </div>
        </Modal>
      </Card>
      </Col>
    </Row>
    <Modal :mask-closable="false"
           v-model.trim="deptModal"
           width="360"
           @on-cancel="removeValidate">
      <p slot="header">
        <span>{{ title }}</span>
      </p>
      <div style="text-align: center">
        <Form ref="deptStep"
              :model="deptStep"
              :rules="deptStepRules"
              :label-width="90"
              label-position="right">
          <FormItem label="职位名称："
                    prop="deptName">
            <Input v-model.trim="deptStep.deptName"
                   placeholder="请输入职位名称"></Input>
          </FormItem>
          <FormItem label="职位序号：" prop="sort">
            <Input
              v-model.trim="deptStep.sort"
              placeholder="请输入职位序号"
              :maxlength="4"
            ></Input>
          </FormItem>
        </Form>
      </div>
      <div slot="footer">
        <Button type="text"
                @click="removeValidate">取消</Button>
        <Button type="primary"
                :loading="confirm_loading"
                @click="saveDept">确认</Button>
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
import { DraggableTree } from "vue-draggable-nested-tree";
import AuthorizeModal from "@/components/authorizeModal/authorizeModal";
export default {
  components: {
    DraggableTree,
    AuthorizeModal,
  },
  data () {
    var that = this;
    // 验证职位序号
    const checkPosiSort = (rule, value, callback) => {
      if (isNaN(value)) {
        callback(new Error("请输入数字"));
      } else if (value>=0){
        callback();
      }else{
        callback(new Error("职位序号不能小于0！"));
      }
    };
    return {
      title: "增加职位",
      deptModal: false,
      deptStep: {
        id: 0,
        parentDpt: 0,
        deptName: "",
        sort:""
      },
      deptStepRules: {
        deptName: [
          { required: true, trigger: "blur", message: "职位名称不能为空" },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
        sort: [
          { required: true, trigger: "blur", message: "职位序号不能为空" },
          { trigger: 'blur', validator: checkPosiSort },
        ]
      },
      thisChild: "", // 子部门
      tree1data: [],
      treeStatus: true, //是否显示树二，为了更新刷新
      rootTemp: [],
      nodeTemp: [],
      dataTemp: [],
      modal2: false,
      modal_loading: false,
      confirm_loading: false,// 确认loading点击多次限制
      datamain: [],
      buttonProps: {
        type: "ghost",
        size: "small",
      },
      // 职位状态枚举
      statusEnums:{},
      // 一键授权状态
      authorizeLoading: false,
      // 授权内容
      systemObj:{},
    };
  },
  methods: {
    // 点击一键授权
    okAuthorize(){
      this.authorizeData = {};
      this.systemObj.originallyText = "";
      this.$refs.authorizeModal.authModal = true;
    },
    // 点击授权
    authorizeBtn(item){
      item.authorizedContent = item.authorizedContent;
      try {
        item.authorizedContent = JSON.parse(item.authorizedContent);
      } catch (error) {
      }
      this.systemObj.originallyText = "";
      if (item.authorizedContent.isCreate) {
        this.systemObj.originallyText = "添加职位";
      } else{
        item.sort = (Array(4).join(0) + item.sort).slice(-4);
        item.authorizedContent.sort = (Array(4).join(0) + item.authorizedContent.sort).slice(-4);
        this.systemObj.originallyText += "职位名称由：“" + item.title +"”" + "修改为“" + item.authorizedContent.name +"”\n";
        this.systemObj.originallyText += "职位序号由：“" + item.sort +"”" + "修改为“" + item.authorizedContent.sort +"”\n";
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
      .post("/position/authorize", params)
      .then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("授权成功");
          this.initData();
        } else {
          this.$Message.error(res.data.msg);
        }
        this.authorizeLoading = false;
      });
    },
    setStatusFun(item) {
      let statusObj = {
        color:"#19be6b",
        text:"正常",
      }
      switch (item.status) {
        case this.statusEnums.authorizing.value:
          statusObj.color = "#f90";
          statusObj.text = this.statusEnums.authorizing.name;
          break;

        case this.statusEnums.unauthorized.value:
          statusObj.color = "#ed3f14";
          statusObj.text = this.statusEnums.unauthorized.name;
          break;
    
        default:
          break;
      }

      return statusObj
    },
    // 清空表单验证，关闭模态框
    removeValidate () {
      this.deptModal = false;
      this.$refs["deptStep"].resetFields();
    },
    openAddModal () {
      this.title = "增加职位";
      this.deptModal = true;
      this.deptStep = { id: 0, parentDpt: 0, deptName: "",sort:"" };
    },
    openAddNodeModal (data) {
      this.title = "增加子职位";
      this.deptModal = true;
      this.deptStep = { id: 0, parentDpt: data.id, deptName: "",sort: "" };
    },
    openEditModal (data) {
      this.title = "编辑职位";
      this.deptStep.id = data.id;
      this.deptStep.deptName = data.text;
      this.deptStep.sort = (Array(4).join(0) + data.sort).slice(-4);
      this.deptModal = true;
    },
    //树一
    renderContent (h, { root, node, data }) {
      return h(
        "span",
        {
          style: {
            display: "inline-block",
            width: "100%",
          },
          on: {
            click: () => {
              data.expand = !data.expand;
            },
          },
        },
        [
          h("span", [
            h("Icon", {
              props: {
                type: "ios-paper-outline",
              },
              style: {
                marginRight: "8px",
              },
            }),
            h("span", data.title),
          ]),
          h(
            "span",
            {
              style: {
                display: "inline-block",
                float: "right",
                marginRight: "16px",
              },
            },
            [
              h(
                "Tooltip",
                {
                  props: {
                    content: "修改",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: Object.assign({}, this.buttonProps, {
                      icon: "ios-compose-outline",
                      type: "primary",
                    }),
                    style: {
                      marginRight: "8px",
                      width: "38px",
                    },
                    on: {
                      click: (e) => {
                        e.stopPropagation();
                        this.edit(root, node, data);
                      },
                    },
                  }),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    content: "添加",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: Object.assign({}, this.buttonProps, {
                      icon: "ios-plus-empty",
                      type: "primary",
                    }),
                    style: {
                      marginRight: "8px",
                      width: "38px",
                    },
                    on: {
                      click: (e) => {
                        e.stopPropagation();
                        this.add(root, node, data);
                      },
                    },
                  }),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    content: "删除",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: Object.assign({}, this.buttonProps, {
                      icon: "ios-minus-empty",
                      type: "primary",
                    }),
                    style: {
                      width: "38px",
                    },
                    on: {
                      click: (e) => {
                        e.stopPropagation();
                        this.modal2 = true;
                        this.rootTemp = root;
                        this.nodeTemp = node;
                        this.dataTemp = data;
                      },
                    },
                  }),
                ]
              ),
            ]
          ),
        ]
      );
    },
    add (root, node, data) { },
    append (data, txt) {
      const children = data.children || [];
      children.push({
        title: txt,
        expand: true,
      });
      this.$set(data, "children", children);
      this.$Message.success("添加成功");
    },
    edit (root, node, data) {
      this.$Modal.confirm({
        render: (h) => {
          return h("Input", {
            props: {
              value: data.title,
              autofocus: true,
              placeholder: "请输入项名称",
            },
            on: {
              input: (val) => {
                this.value = val;
              },
            },
          });
        },
        onOk: () => {
          if (this.value != undefined && this.value.trim() != "") {
            this.$app
              .post("/position/editPosition", { pkid: data.id, PstName: this.value })
              .then((res) => {
                if (res.data.code == 0) {
                  data.title = this.value;
                  data.text = this.value;
                  this.$Message.success("修改成功");
                }
              });
          } else {
            this.$Message.error("请输入项名称");
          }
        },
      });
    },
    //删除提示
    delitem (index) {
      // 增加确认添加按钮的加载
      this.modal_loading = true;
      if (this.thisChild.length > 0) {
        this.$Message.error("该职位下有子职位，请先删除子职位");
        this.modal2 = false;
      } else {
        this.$app
          .post("/position/delPosition", { pkid: this.dataTemp.id })
          .then((res) => {
            if (res.data.code == 0) {
              this.modal2 = false;
              this.$Message.success("删除成功");
              this.initData();
              // this.remove(this.rootTemp, this.nodeTemp, this.dataTemp)
            }
          });
      }
      // 当前指向
      var that = this;
      // 延迟取消确认添加按钮的加载
      setTimeout(function () {
        that.modal_loading = false;
      }, 1000);
    },
    remove (root, node, data) {
      const parentKey = root.find((el) => el === node).parent;
      const parent = root.find((el) => el.nodeKey === parentKey).node;
      const index = parent.children.indexOf(data);
      parent.children.splice(index, 1);
    },

    saveDept () {
      this.$refs.deptStep.validate((valid) => {
        if (valid) {
          // 增加确认添加按钮的加载
          this.confirm_loading = true;
          if (this.title == "增加职位") {
            this.$app
              .post("/position/addPosition", { pstName: this.deptStep.deptName,sort:this.deptStep.sort })
              .then((res) => {
                if (res.data.code == 0) {
                  this.$Message.success("保存成功");
                  this.initData();
                }
              });
          } else if (this.title == "编辑职位") {
            let rank = {};
            rank.pkid = this.deptStep.id;
            rank.pstName = this.deptStep.deptName;
            rank.sort = this.deptStep.sort
            this.$app
              .post("/position/editPosition", rank)
              .then((res) => {
                if (res.data.code == 0) {
                  this.$Message.success("保存成功");
                  this.initData();
                }
              });
          } else {
            this.$app
              .post("/position/addPosition", {
                parentPst: this.deptStep.parentDpt,
                pstName: this.deptStep.deptName,
                sort: this.deptStep.sort
              })
              .then((res) => {
                if (res.data.code == 0) {
                  this.$Message.success("保存成功");
                  this.initData();
                }
              });
          }
          this.deptModal = false;
          // 当前指向
          var that = this;
          // 延迟取消确认添加按钮的加载
          setTimeout(function () {
            that.confirm_loading = false;
          }, 1000);
        }
      });
    },

    //树二相关
    addTree (data) {
      this.value = "";
      this.$Modal.confirm({
        render: (h) => {
          return h("Input", {
            props: {
              value: "",
              autofocus: true,
              placeholder: "请输入职位名称",
            },
            on: {
              input: (val) => {
                this.value = val;
              },
            },
          });
        },
        onOk: () => {
          var parentPst = 0;
          if (data == null || data == undefined) {
            parentPst = "";
          } else {
            parentPst = data.id;
          }
          if (this.value != undefined && this.value.trim() != "") {
            this.$app
              .post("/position/addPosition", {
                parentPst: parentPst,
                pstName: this.value,
              })
              .then((res) => {
                if (res.data.code == 0) {
                  this.$Message.success("添加成功");
                  this.initData();
                }
              });
          } else {
            this.$Message.error("请输入职位名称");
          }
        },
      });
    },
    //修改
    editNodeTree (data) {
      this.value = data.text;
      this.$Modal.confirm({
        render: (h) => {
          return h("Input", {
            props: {
              value: data.text,
              autofocus: true,
              placeholder: "请输入职位名称",
            },
            on: {
              input: (val) => {
                this.value = val;
              },
            },
          });
        },
        onOk: () => {
          if (this.value != undefined && this.value.trim() != "") {
            this.$app
              .post("/position/editPosition", { pkid: data.id, PstName: this.value })
              .then((res) => {
                if (res.data.code == 0) {
                  data.title = this.value;
                  data.text = this.value;
                  this.$Message.success("修改成功");
                }
              });
          } else {
            this.$Message.error("请输入职位名称");
          }
        },
      });
    },
    //添加
    addNodeTree (data) {
      this.$Modal.confirm({
        render: (h) => {
          return h("Input", {
            props: {
              value: "",
              autofocus: true,
              placeholder: "请输入项名称",
            },
            on: {
              input: (val) => {
                this.value = val;
              },
            },
          });
        },
        onOk: () => {
          data.children.push({ text: this.value });
          //组件刷新处理
          this.treeStatus = false;
          var that = this;
          setTimeout(function () {
            that.treeStatus = true;
          });
        },
      });
    },
    //删除
    delNodeTree (data) {
      this.modal2 = true;
      this.dataTemp = data;
      this.thisChild = data.children;
      // if (data.parent.level == 0) {
      //   this.tree1data = $.grep(this.tree1data, function(n, i) {
      //     return n._id != data._id;
      //   });
      // } else {
      //   data.parent.children = $.grep(data.parent.children, function(n, i) {
      //     return n._id != data._id;
      //   });
      // }
    },
    //树二拖动
    drop (node, nodeVm, store) {
      //
    },
    //树二结束
    change (node, nodeVm, store) {
      let ranks = [];
      setTimeout(() => {
        let children = node.parent.children;
        // 获取排序
        children.forEach((child, index) => {
          let rank = {};
          rank.pkid = child.id;
          if (rank.pkid == node.id) {
            rank.ParentPst = node.parent.id == undefined ? 0 : node.parent.id;
            rank.path = this.calcPath(node.parent);
          }
          rank.sort = index;
          ranks.push(rank);
        });

        this.$app
          .post("/position/editPosition", {
            ranks: ranks,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.$Message.success("保存成功");
              this.initData();
            }
          });
      }, 10);
      //
    },
    calcPath (node) {
      if (node == undefined || node.id == undefined || node.id == 0) {
        return "/";
      } else {
        let path = this.calcPath(node.parent);
        return path + node.id + "/";
      }
    },
    //加载数据
    initData (item, callback) {
      this.$app
        .post("/position/getUserRankList", {
          pageSize: this.pageSize,
          pageNo: parseInt(this.currentPage),
        })
        .then((response) => {
          if (response.data.code == 0 && response.data.data != "") {
            this.tree1data = response.data.data;
          } else {
            this.tree1data = [];
          }
        })
        .catch((response) => {
          //console.log(response);
        });
    },
  },
  mounted () {
    this.initData();
  },
  created() {
    this.statusEnums = JSON.parse(sessionStorage.getItem('emums')).positionStatusEnums;
  }
};
</script>
<style lang="less">
#userrankPage {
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
    cursor: pointer;
    border-bottom: 1px #eee solid;
    padding: 5px 0;
  }
  .ivu-tree ul li > span:nth-child(2):hover {
    background-color: #f5f6f8;
  }
  /*树二*/
  .he-tree {
    padding: 0 20px;
    min-width: 300px;
  }
  .tree-node-inner {
    padding: 0 0 10px 0;
    border-bottom: 1px solid #eee;
    line-height: 27px;
    cursor: auto;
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
</style>
