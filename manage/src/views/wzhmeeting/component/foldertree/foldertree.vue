<template>
  <div class="h100" style="overflow: auto; ">
    <Card shadow="" class="folderBox">
      <p slot="title" style="height: 34px; line-height: 34px">
        <span style="font-weight: initial;">
          <slot name="header"></slot>
        </span>
        <!-- <Tooltip content="添加文件夹" placement="top-start" transfer v-if="meetingID">
          <Button
            type="primary"
            icon="plus"
            size="small"
            @click="() => addFolder()"
          >
          </Button>
        </Tooltip> -->
        <!-- <span> 文件夹 </span> -->
      </p>
      <div
        :style="height ? 'height:' + height + 'px;overflow: auto;padding-right: 5px;' : ''"
        class="folderOverflow"
      >
        <ele-tree
          accordion
          :load="loadNode"
          :data="folderData"
          lazy
          :props="defaultProps"
          ref="tree"
          empty-text="暂无文件夹数据"
          @node-click="getFileist"
          :expand-on-click-node="false"
          highlight-current
          node-key="id"
          draggable
          @node-drop="nodeDrop"
          :allow-drop="allowDrop"
          :default-expanded-keys="expandedkeys"
          :render-after-expand="false"
        >
          <span
            style="width: 100%"
            class="custom-tree-node"
            slot-scope="{ node, data }"
          >
            <span
              class="treeTitle"
              >{{ node.label }}</span
            >
            <span style="float: right;">
              <Tooltip content="添加子文件夹" placement="top-start" transfer>
                <Button
                  type="primary"
                  icon="plus"
                  size="small"
                  @click.stop="() => addFolder(data)"
                >
                </Button>
              </Tooltip>
              <Tooltip content="修改" placement="top-start" transfer>
                <Button
                  type="success"
                  icon="edit"
                  size="small"
                  class="iconStyle"
                  @click.stop="() => editFolder(data)"
                >
                </Button>
              </Tooltip>
              <Tooltip content="删除" placement="top-start" transfer>
                <Button
                  type="error"
                  icon="ios-trash"
                  size="small"
                  :disabled="data.creator && topicList.length == 1? true: false"
                  @click.stop="() => removeModal(node, data)"
                >
                </Button>
              </Tooltip>
              <!-- <Tooltip content="添加子文件" placement="top-start" transfer>
                <Button
                  type="success"
                  icon="document-text"
                  size="small"
                  @click.stop="() => addFile(node, data)"
                >
                </Button>
              </Tooltip> -->
            </span>
          </span>
        </ele-tree>
      </div>
    </Card>

    <Modal :mask-closable="false" v-model.trim="modal2" width="360">
      <p slot="header" style="color: #f60; text-align: center">
        <Icon type="information-circled"></Icon>
        <span>确认删除</span>
      </p>
      <div style="text-align: center">
        <p>删除后将无法恢复</p>
      </div>
      <div slot="footer">
        <Button
          type="error"
          size="large"
          long
          @click="removeFolder"
          >删除</Button
        >
      </div>
    </Modal>

    <Modal
      :mask-closable="false"
      v-model.trim="folderModal"
      width="360"
      @on-cancel="folderModal = false"
    >
      <p slot="header">
        <span>{{ folderTitle }}</span>
      </p>
      <div style="text-align: center">
        <Form
          ref="folderStep"
          :model="folderStep"
          :rules="folderStepRules"
          :label-width="100"
          label-position="right"
          @submit.prevent="submitForm"
        >
          <FormItem
            :label="topicData?'议题名称：':'文件夹名称：'"
            prop="title"
            style="margin-bottom: 5px"
          >
            <Input
              v-model.trim="folderStep.title"
              placeholder="请输入文件夹名称"
            ></Input>
          </FormItem>
        </Form>
      </div>
      <div slot="footer">
        <Button type="text" @click="folderModal = false">取消</Button>
        <Button type="primary" :loading="saveLoading" @click="saveFolder">确认</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
export default {
  name: "FolderTree",

  data() {
    return {
      saveLoading:false,
      modal2:false,
      delFolderId:"",
      folderId: 0,
      folderTitle: "添加文件夹",
      folderModal: false, // 文件夹弹框
      folderStep: {
        title: "",
      },
      folderStepRules: {
        title: [
          { required: true, trigger: "blur", message: "文件夹名称不能为空" },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
      },
      catalogueParentId: 0, // 上级目录id
      addParentId: 0,
      catalogueId:0,
      defaultProps: {
        children: "children",
        label: "title",
        id: "id",
      },
      folderData: [],
      topicName: "默认议题",
      expandedkeys:[],
      topicId:"",   // 议题id
      currentTopicData: null,  // 点击议题添加文件夹时的议题数据
      isInitClick:true,        // 初次点击是否执行请求子文件方法
      currentTopicId:"",      // 是否有当前子元素文件夹的议题id
      topicData:null,         // 议题数据
    };
  },

  props: {
    meetingID: {
      type: String,
      default: "",
    },
    topicID: {
      type: String,
      default: "",
    },
    height: {
      type: Number,
      default: 0,
    },
    titleWidth: {
      type: Number,
      default: 195,
    },
    isWizardFlag:{
      type: Boolean,
      default: false,
    },
    // 议题列表
    topicList:{
      type: Array,
      default: () => [],
    }
  },

  // 监听
  watch: {
    topicList: {
      handler(newVal, oldVal) {
        this.folderData = this.topicList;
        this.folderData.map((item)=>{
          if (!item.title || !item.pkid || !item.creator) {
            item.title = item.label;
            item.pkid = item.value;
            item.creator = true;
          }
          item.id = item.pkid;
        })
      },
      deep: true,
    },
    topicID: {
      handler(newVal, oldVal) {
        this.topicId = newVal;
      },
      deep: true,
    },
  },

  mounted() {},

  methods: {
    // 可以拖拽的位置
    allowDrop(draggingNode, dropNode, type) {
      if (dropNode.data.id == 0 || draggingNode.data.id == 0) {
        return false;
      }
      if ((type == "prev" || type == "next") && dropNode.data.id && draggingNode.level == dropNode.level) {
        return true;
      } else {
        return false;
      }
    },
    // 拖拽结束
    nodeDrop(nodeStart, nodeDrop, position) {
      let moveUp = false;
      if (nodeStart.data._index > nodeDrop.data._index) {
        moveUp = true;
      }
      let initTargetId = nodeDrop.data.id;
      // 向上方拖拽并在被拖拽方的下方插入时，给后端id为拖拽的下一个id
      if (position == "after" && moveUp) {
        var targetId = "";
        this.folderData.map((item, index) => {
          if (item.id == nodeStart.data.id) {
            if (this.folderData[index + 1]) {
              targetId = this.folderData[index + 1].id;
            }
          }
        });

        if (!targetId) {
          targetId = nodeDrop.data.id;
        }
      }

      // 向下方拖拽并在被拖拽方的上方插入时，给后端id为拖拽的上一个id
      if (position == "before" && !moveUp) {
        this.folderData.map((item, index) => {
          if (item.id == nodeStart.data.id) {
            if (this.folderData[index - 1]) {
              targetId = this.folderData[index - 1].id;
            }
          }
        });

        if (!targetId) {
          targetId = nodeDrop.data.id;
        }
      }
      if (targetId) {
        initTargetId = targetId;
      }
      this.$app
        .post("/datum/catalogue/dragSort", {
          id: nodeStart.data.id,
          targetId: initTargetId,
          moveUp: moveUp,
        })
        .then((res) => {
          if (res.data.code == 0) {
            // this.getFolderList();
          } else {
          }
        });
    },
    // 保存文件夹
    saveFolder() {
      this.$misc.firstTrigger(()=>{
        this.$refs.folderStep.validate((valid) => {
          if (valid) {
            this.saveLoading = true;
            if(this.topicData && this.topicData.operateTopic == "editTopic"){
              this.topicData.title = this.folderStep.title;
              this.$emit("operateTopic", this.topicData);
              this.folderModal = false;
              return
            }
            this.$app
              .post("/datum/catalogue/save", {
                meetingId: this.meetingID,
                topicId: this.topicId,
                catalogueParentId: this.addParentId == 0 ? '00000000000000000000000000000000': this.addParentId,
                catalogueId: this.catalogueId ? this.catalogueId : undefined,
                title: this.folderStep.title,
              })
              .then((res) => {
                if (res.data.code == 0) {
                  this.$Message.success(
                    this.catalogueId ? "修改成功" : "新增成功"
                  );
                  this.folderModal = false;
                  let delParentId = "";
                  
                  if (this.catalogueId) {
                    delParentId = this.findParentId(this.folderData, this.catalogueId);
                  }

                  if (this.currentTopicData) {
                    delParentId = this.currentTopicData.pkid;
                  }
                  
                  this.getFolderList(delParentId? delParentId: this.addParentId);
                } else {
                  this.$Message.error(res.data.msg);
                }
                this.saveLoading = false;
              });
          }
        });
      });
    },
    // 添加文件夹
    addFolder(data) {
      this.catalogueId = "";
      if (data && !data.creator) {
        this.addParentId = data.id;
        this.currentTopicData = null;
      } else{
        this.addParentId = 0;
        this.currentTopicData = data;
        this.topicId = data.pkid;
      }
      this.$refs["folderStep"].resetFields();
      this.folderTitle = "添加文件夹";
      this.folderModal = true;
    },
    // 修改文件夹名称
    editFolder(data) {
      // 修改文件夹
      this.$refs["folderStep"].resetFields();
      this.folderTitle = "编辑文件夹";
      this.catalogueId = data.id;
      this.folderStep.title = data.title;
      if (data.creator) {
        this.topicId = data.pkid;
      }
      this.folderModal = true;
      // 修改议题
      this.topicData = null;
      if (data.creator) {
        this.folderTitle = "编辑议题";
        data.operateTopic = "editTopic";
        this.topicData = data;
        return
      }
    },
    // 添加文件
    addFile(node,data){
      this.$emit("addFile",data);
    },
    removeModal(node, data){
      this.topicData = null;
      // 删除议题
      if (data.creator) {
        data.operateTopic = "removeTopic";
        this.topicData = data;
        this.modal2 = true;
        return
      }
      // 删除文件夹
      this.delFolderId = data.id;
      this.modal2 = true;
    },
    // 删除文件夹名称
    removeFolder() {
      this.$misc.firstTrigger(()=>{
        this.modal2 = false;
        this.$store.commit("changeShowLoading", {
          status: true,
          text: "删除中",
        });
        if(this.topicData && this.topicData.operateTopic == "removeTopic"){
          this.$emit("operateTopic", this.topicData);
          return
        }
        this.$app
          .post("/datum/catalogue/delete", {
            ids: [this.delFolderId],
          })
          .then((res) => {
            if (res.data.code == 0) {
              let delParentId = this.findParentId(this.folderData, this.delFolderId)
              this.$Message.success("删除成功");
              this.getFolderList(delParentId);
              this.$emit("getFileist", this.delFolderId);
            } else {
              this.$Message.error(res.data.msg);
            }
            this.$store.commit("changeShowLoading", {
              status: false,
              text: "",
            });
          });
      })
    },
    loadNode(data,resolve,isClick){
      // 有创建人是点击的议题
      if (data.data.creator) {
        this.topicId = data.data.pkid;
        data.data.id = 0;
      }
      if ((!this.meetingID || !this.topicId)) {
        return
      }
      this.$app
        .post("/meeting-appoint/datum/catalogue-list", {
          // meetingId: this.meetingID,
          topicId: this.topicId,
          parentId: data.data.id == 0 ? '00000000000000000000000000000000': data.data.id,
        })
        .then((res) => {
          if (res.data.code == 0) {
            res.data.data.map((item,index)=>{
              item._index = index;
              item.id=item.pkid,
              item.topicId = this.topicId;
            })
            let id = data.data.id;
            if (data.data.pkid) {
              id = data.data.pkid;
            }
            this.addChildIfContainsId(this.folderData, id, res.data.data);
            resolve(res.data.data);
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    expandNodeByKey(id){
      const targetNode = this.$refs.tree.getNode(id);
      this.$refs.tree.updateKeyChildren(id, []);
      this.loadNode(targetNode, (children) => {
        targetNode.doCreateChildren(children); // 使用内部方法重新创建子节点
      });
    },
    // 获取文件夹列表
    getFolderList(id) {
      if (!id && this.catalogueParentId == 0) {
        this.expandedkeys = [0];
      } else{
        this.expandNodeByKey(id? id: this.catalogueParentId);
      }
      // 设置高亮效果
      setTimeout(() => {
        this.isInitClick = true;
        this.$refs.tree.setCurrentKey(this.folderId);
      });
    },
  
    // 递归函数，用于查找并添加子元素
    addChildIfContainsId(nodes, targetId, newChild) {
      for (let node of nodes) {
        let id = node.pkid? node.pkid: node.id;
        // 检查当前节点的id是否匹配
        if (id == targetId) {
          
          node.children = newChild;
          // 添加子元素
          return true; // 找到并添加了子元素
        }
 
        // 如果当前节点有子节点，则递归查找
        if (node.children && node.children.length > 0) {
          const found = this.addChildIfContainsId(node.children, targetId, newChild);
          if (found) {
            return true; // 在子节点中找到了并添加了子元素
          }
        }
      }
      // 如果没有找到匹配的id
      return false;
    },
    // 查找父元素id
    findParentId(tree, targetId) {
      // 辅助函数，用于递归查找
      function recursiveSearch(nodes, targetId, parentId = null) {
        for (let node of nodes) {
          let id = node.pkid? node.pkid: node.id;
          if (id === targetId) {
            return parentId; // 找到目标ID，返回其父ID
          }
          if (node.children && node.children.length > 0) {
            const result = recursiveSearch(node.children, targetId, id); // 递归查找子节点
            if (result !== null) {
              return result; // 在子节点中找到目标ID，返回找到的父ID
            }
          }
        }
        return null; // 未找到目标ID
      }
  
      return recursiveSearch(tree, targetId);
    },

    getFileist(node,data) {
      if (!data.expanded && !data.isLeaf && this.isInitClick) {
        data.loadData();
      }
      
      this.folderId = node.pkid? node.pkid : node.id;
      this.currentTopicId = node.topicId? node.topicId : "";
      if (node.title) {
        this.folderName = node.title;
      }
      // 有创建人是点击的议题
      if (node.creator) {
        this.topicId = node.pkid;
      }
      this.$emit("getFileist", node.pkid? node.pkid : node.id);
    },
    initFolder(topicName,topicId) {
      this.isInitClick = false;
      try {
        this.topicList.map((item,index)=>{
          if (item.pkid == topicId) {
            $(".treeTitle")[index].click();
          }
        })
      } catch (error) {
        $(".treeTitle")[0].click();
      }
      this.folderName = topicName;
      this.catalogueParentId = 0;
      this.addParentId = 0;
      this.folderId = topicId;
      this.getFolderList(topicId);
    },
  },

};
</script>

<style lang="less" scoped>
.folderBox {
  display: flex;
  flex-direction: column;
  height: 100%;
  box-shadow: none;

  .ivu-card-body {
    flex: 1;
    overflow: auto;
  }

  .easyTree {
    overflow: auto;
    height: 100%;

    .vue-recycle-scroller__item-wrapper {
      overflow: visible;
    }
    .el-tree-node__content {
      display: flex;
      align-items: center;
    }
    .leftMenuTree {
      cursor: pointer;
      white-space: nowrap;
      margin-left: 5px;
    }
    .MenuTreeActive {
      color: #2d8cf0;
    }
  }

  /deep/.el-tree-node__content {
    margin-bottom: 13px;
    height: auto;
    min-height: 26px;
  }

  /deep/.ivu-card-body{
    overflow: auto;
    margin-right: 5px;
  }
}

.departmentTitle {
  display: inline-block;
  &:hover {
    cursor: pointer;
    color: #2097f3;
  }
}

.custom-tree-node {
  display: flex;
  align-items: center;
  white-space: normal;
}

.treeTitle {
  line-height: 1;
  width: auto;
  display: inline-block;
  padding-right: 5px;
  word-break: break-all;
  flex: 1;
}

.titleList {
  display: inline-block;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 145px;
}

.iconStyle{
  /deep/.ivu-icon-edit{
    font-size: 10px;
  }
}
</style>