<style lang="less" scoped>
.ivu-card-head p {
  height: 31px;
  line-height: 31px;
  display: flex;
  & > span {
    display: inline-block;
    width: 150px;
    flex-grow: 0;
  }
  & > div {
    flex-grow: 1;
    text-align: right;
  }
}

.fl {
  float: left;
}
.fr {
  // float: right;
}
.m4 {
  margin: 0 10px 0 15px;
}
.mr6 {
  margin-right: 6px;
}

.w12 {
  width: 12px;
}
.w16 {
  width: 16px;
}

.db {
  display: block;
  margin-left: 2px;
}
.ml-16 {
  margin-left: -5px;
}
.ivu-card-body {
  height: 100%;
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
  /* padding: 30px 20px; */
  min-width: 300px;
  // font-size: 0.14rem;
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

.userrank {
  .ivu-card-head p {
    height: 31px;
    line-height: 31px;
  }
  .fl {
    float: left;
  }
  .fr {
    // float: right;
  }
  .m4 {
    margin: 0 4px;
  }
  .mr25 {
    margin-right: 25px;
  }
  .lh1 {
    line-height: 1 !important;
  }
  .w12 {
    width: 12px;
  }
  .w16 {
    width: 16px;
  }
  .h24 {
    height: 24px;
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
    padding: 0px 20px;
    min-width: 300px;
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
  .tree-node-inner {
    /*padding: 0 0 10px 0;*/
    height: 36px;
    line-height: 27px;
  }
  /deep/ .ivu-btn>.ivu-icon{
    line-height: 23px;
  }
}
.tree-node-inner {
  & > div {
    display: flex;
    padding: 0 0 10px 0;
    border-bottom: 1px solid #eee;
    line-height: 27px;
    cursor: auto;
    .fl,
    .fr {
      flex-grow: 0;
    }

  }
}
</style>
<template>
  <div class="userrank">
    <Row>
      <Col span="24">
      <Card shadow>
        <p slot="title">
          <span>楼层目录</span>
          <Tooltip content="添加楼层"
                   placement="bottom"
                   class="fr mr6">
            <Button icon="ios-plus-empty"
                    type="primary"
                    size="small"
                    @click="addNodeTree('add')">添加楼层</Button>
          </Tooltip>
        </p>

        <iviewScroll
          height="594"
          ref="iviewScroll"
          @amendBtn="editNodeTree"
          @addBtn="addNodeTree"
          @deleteBtn="delconfig"
          :isShowBtn="true"
          :isBtnType="false"
          :isFloor="true"
        ></iviewScroll>

        <!-- <draggable-tree :data="treeData"
                        :draggable="false"
                        cross-tree="cross-tree"
                        :ondragstart="drop"
                        :ondragend="change"
                        :load-data="getTreeData">
          <div slot-scope="{data, store}"
               @click="store.toggleOpen(data)">
            <template v-if="!data.isDragPlaceHolder">
              <b v-if="data.children &amp;&amp; data.children.length"
                 class="fl w16 db ml-16">
                <Icon v-show="!data.open"
                      type="ios-arrow-up"
                      :size="18"></Icon>
                <Icon v-show="data.open"
                      type="ios-arrow-down"
                      :size="18"></Icon>
              </b>
              <span style="display:inline-block;flex-grow:1;line-height:30px">
                <Icon :size="16"
                      type="ios-folder-outline"
                      class="w12 m4"></Icon>
                <span>{{data.text}}</span>
              </span>
              <span class="fr">
                  <Button icon="ios-compose-outline"
                          type="success"
                          size="small"
                          @click.stop="editNodeTree(data)"
                          >修改</Button>
                  <Button icon="ios-plus-empty"
                          type="primary"
                          size="small"
                          @click.stop="addNodeTree(data)"
                          >添加</Button>
                  <Button icon="ios-minus-empty"
                          type="error"
                          size="small"
                          @click.stop="delconfig(data)"
                          >删除</Button>
              </span>
            </template>
          </div>
        </draggable-tree> -->

        <!--底部功能栏-->
        <Row class="mainFooter"
             type="flex"
             align="middle"
             justify="center">
          <Col span="7">
          <Row type="flex"
               justify="start"
               class="mainFooterL">
          </Row>
          </Col>
          <Col span="10">
          <Row type="flex"
               justify="center"
               class="mainFooterC">
            <!-- 文字描述 -->
            维护公司所有楼层的关系
          </Row>
          </Col>
          <Col span="7">
          <Row type="flex"
               justify="end"
               class="mainFooterR">
          </Row>
          </Col>
        </Row>
        <!--删除提示框-->
        <Modal :mask-closable="false"
               v-model.trim="modal2"
               width="360">
          <p slot="header"
             style="color:#f60;text-align:center">
            <Icon type="information-circled"></Icon>
            <span>确认删除</span>
          </p>
          <div style="text-align:center">
            <p>删除后将无法恢复</p>
          </div>
          <div slot="footer">
            <Button type="error"
                    size="large"
                    long
                    :loading="modal_loading"
                    @click="delNodeTree()">删除</Button>
          </div>
        </Modal>

        <!-- 新增修改弹窗 -->
        <Modal :mask-closable="false"
               v-model.trim="addEditBol"
               width="360"
               @on-cancel="removeValidate">
          <p slot="header">
            <span>{{ addEditTitle }}</span>
          </p>
          <div style="text-align: center">
            <Input v-model.trim="value" placeholder="请输入名称"></Input>
          </div>
          <div slot="footer">
            <Button type="text"
                    @click="removeValidate">取消</Button>
            <Button type="primary" :loading="saveLoading" @click="saveFloor">确认</Button>
          </div>
        </Modal>
      </Card>
      </Col>
    </Row>
  </div>
</template>
<script>
import iviewScroll from "@/components/iviewScroll/iviewScroll";
export default {
  components: {
    iviewScroll
  },
  data () {
    return {
      saveLoading:false,
      // 新增部门弹窗所需参数
      addEditBol: false,//是否显示弹窗
      // thisDloorVal:'',//部门名称
      addEditTitle:'添加',//
      value:"",
      floorData:{},
      parentTop: 0,//根节点的id
      treeData: [],
      rootTemp: [],
      nodeTemp: [],
      dataId: [],
      modal2: false,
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
                            icon: "md-create",
                            type: "primary"
                          }),
                          style: {
                            marginRight: "8px",
                            color: "#fff",
                            fontSize: '18px'
                          },
                          on: {
                            click: () => {
                              this.edit(root, node, data);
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
                              this.add(root, node, data);
                            }
                          }
                        })
                      ]
                    )
                  ]
                )
              ]
            );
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
      },
      //防止快速点击
      speedinessClick:true,
    };
  },
  methods: {
    // 打开新增修改弹窗
    // openDeptlayer(type){
    //   this.addEditBol = true;

    // },
    // // 关闭新增编辑弹窗{
    removeValidate(){
      this.addEditBol = false;
      this.speedinessClick = true;
      this.value =""
    },
    // 新增修改楼层
    saveFloor(){
      // this.addEditBol = false;
      var that =this
      if (this.value != undefined && this.value.trim() != "") {
        this.$misc.firstTrigger(()=>{
          this.saveLoading = true;
          if(this.addEditTitle=="修改"){
            this.$app.post("/admin/area/update", {
                areaName: this.value,
                pkid: this.floorData.id,
              }).then(res => {
                if (res.data.code == 0) {
                  this.addEditBol = false;
                  this.$Message.success("保存成功");
                  this.$refs.iviewScroll.changesDataCon(this.deptStep,1)
                }
                this.saveLoading = false;
              });
          } else {
            if (this.floorData.parent == undefined) {
            //如果是最外层添加
            this.parentTop = 0
            } else {
              this.parentTop = this.getRootId(this.floorData);
            }
            let areaParent = this.floorData.id ? this.floorData.id : "00000000000000000000000000000000";
            this.$app.post("/admin/area/add", {
              areaName: this.value,
              areaParentId:areaParent,
            }).then(res => {
              if (res.data.code == 0) {

                this.addEditBol = false;
                this.$Message.success("保存成功");
                // this.getTreeData();
                this.$refs.iviewScroll.changesDataCon(this.deptStep,2)
              }
              this.saveLoading = false;
            });
          }
        })
          // alert(this.parentTop);
      } else {
        this.$Message.error("请输入名称");
      }
    },
    //加载数据
    getTreeData () {
      this.$app.get("/admin/area/list")
        .then(response => {
          if (response.data.code == 0) {
            this.treeData = response.data.data;
          }
        })
        .catch(response => {
          this.$Message.error('response')
        });
    },
    //修改
    editNodeTree (data) {
      this.addEditBol = true
      this.value = data.text;
      this.addEditTitle = '修改'
      this.floorData = data
      // this.$Modal.confirm({
      //   title: "修改",
      //   render: h => {
      //     return h("Input", {
      //       style: {
      //         marginTop: '20px',
      //       },
      //       props: {
      //         value: data.text,
      //         autofocus: true,
      //         placeholder: "请输入项名称"
      //       },
      //       on: {
      //         input: val => {
      //           this.value = val;
      //         }
      //       }
      //     });
      //   },
      //   onOk: () => {
      //     if (this.value != undefined && this.value.trim() != "") {
      //       this.$app.post("/admin/area/update", {
      //         areaName: this.value,
      //         areaParent: data.parent.id,
      //         pkid: data.id,
      //       }).then(res => {
      //         if (res.data.code == 0) {
      //           this.$Message.success("保存成功");
      //           this.getTreeData();
      //         }
      //       });
      //     } else {
      //       this.$Message.error("请输入项名称");
      //     }
      //   }
      // });
    },
    //添加
    addNodeTree (data) {
      this.addEditBol = true
      this.addEditTitle = '添加';
      let tree1data = this.$refs.iviewScroll.tree1data;
      this.floorData.id = tree1data[tree1data.length-1].depId?tree1data[tree1data.length-1].depId:0
      // this.floorData = data
      this.value =""
      // this.$Modal.confirm({
      //   title: "添加",
      //   render: h => {
      //     return h("Input", {
      //       style: {
      //         marginTop: '20px',
      //       },
      //       props: {
      //         value: "",
      //         autofocus: true,
      //         placeholder: "请输入名称"
      //       },
      //       on: {
      //         input: val => {
      //           this.value = val;
      //         }
      //       }
      //     });
      //   },
      //   onOk: () => {

      //     if (this.value != undefined && this.value.trim() != "") {
      //       console.log(data);
      //       if (data.parent == undefined) {
      //         //如果是最外层添加
      //         this.parentTop = 0
      //       } else {
      //         this.parentTop = this.getRootId(data);
      //       }
      //       // alert(this.parentTop);

      //       let areaParent = data.id ? data.id : 0;
      //       this.$app.post("/admin/area/add", {
      //         areaName: this.value,
      //         areaParent,
      //         parentTop: this.parentTop,
      //       }).then(res => {
      //         if (res.data.code == 0) {
      //           this.$Message.success("保存成功");
      //           this.getTreeData();
      //         }
      //       });
      //     } else {
      //       this.$Message.error("请输入名称");
      //     }
      //   }
      // });
    },
    delconfig (data) {
      this.modal2 = true;
      this.dataId = data.id;
    },
    //删除
    delNodeTree () {
      this.$app.post("/admin/area/del", { pkid: this.dataId }).then(res => {
        if (res.data.code == 0) {
          this.$Message.success("删除成功");
          // this.getTreeData();
          this.$refs.iviewScroll.changesDataCon(this.dataTemp,3)
          this.modal2 = false;
        } else {
          this.modal2 = false;
          this.$Message.error(res.data.msg);
        }
      });
    },
    //树二拖动
    drop (node, nodeVm, store) {
      //
      // console.log("拖动开始",arguments)
    },
    //获取根节点的id
    getRootId (node) {
      if (node.parent.isRoot) {
        return node.id
      } else {
        // console.log(node.parent);
        return this.getRootId(node.parent)
      }
    },
    //树二结束
    change (area, nodeVm, store) {
      setTimeout(() => {
        // console.log(node);

        if (area.parent.id == undefined) {
          area.parent.id = 0;
        }

        if (area.parent.isRoot) {
          //如果拖到最外层
          this.parentTop = area.parent.id
        } else {
          this.parentTop = this.getRootId(area);
        }
        // alert(this.parentTop);

        //获取所有同级id
        var brotherNodeIds = [];
        area.parent.children.forEach(e => {
          brotherNodeIds.push(e.id);
        })
        this.$app.post('/admin/area/updateSort', {
          areaId: area.id,
          brotherNodeIds: brotherNodeIds,
        }).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
            this.getTreeData();
          } else {
            this.$Message.error(res.data.msg);
          }
        })
      }, 10);
    },
  },
  created () {
    // this.getTreeData();
  }
};
</script>
