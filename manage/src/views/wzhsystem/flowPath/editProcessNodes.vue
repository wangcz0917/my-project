<template>
  <Card shadow="" style="min-height:100%">
    <div class="scale">
      <Button icon="android-remove" size="small" @click="scale -= 10" :disabled="scale <= 40" circle></Button>
      <span>{{ scale }}%</span>
      <Button icon="android-add" size="small" @click="scale += 10" :disabled="scale >= 100" circle></Button>
    </div>
    <div class="design" :style="'transform: scale('+ scale / 100 +');'">
      <process-tree ref="process-tree" @selectedNode="nodeSelected"/>
    </div>

    <Button class="goBack" @click="goBack">返回</Button>
    <Button class="saveNode" type="primary" @click="saveNode">保存</Button>

    <userSeletModal
      :peopleModal="perPeopleModal"
      @module-colse="perPeopleModal = false"
      @multiple-end="saveTopicUsers"
      componentType="multiple"
      :modelUserData="modelUserData"
      :selectDelUser="selectDelUser"
      @getUserData="getUsersByDept"
      :isClearSearchVal="isClearSearchVal"
      :isLevelDisabled="isLevelDisabled">

    </userSeletModal>

    <Modal
      :mask-closable="false"
      v-model.trim="selectApproveModal"
      :width="450"
    >
      <p slot="header" style="color: #2d8cf0">
        <Icon type="information-circled"></Icon>
        <span>选择审批类型</span>
      </p>
        <Radio-group v-model="workflowNodeType" vertical>
          <Radio :label="item.type" v-for="item in approveNodeList" :key="item.type">
            <span>{{ item.lable }}</span>
          </Radio>
      </Radio-group>
        
      <div slot="footer">
        <Button type="text" @click="selectApproveModal = false">关闭</Button>
        <Button type="primary" @click="addConfirm">确定</Button>
      </div>
    </Modal>
  </Card>
</template>

<script>
import ProcessTree from './components/ProcessTree.vue'
import userSeletModal from "@/components/userSelet-modal/userSeletModal";

export default {
  name: "CodeEditApproval",
  components: {ProcessTree,userSeletModal},
  data() {
    return {
      scale: 100,
      selected: {},
      showInput: false,
      showConfig: false,
      isLevelDisabled: false,

      selectApproveModal:false,   // 选择审批类型的弹框
      approveNodeList:[
        {
          type:0,
          lable:"指定人员审批"
        },
        {
          type:1,
          lable:"议题任务指定人员审批"
        },
        {
          type:2,
          lable:"发起人部门领导审批"
        },
        {
          type:3,
          lable:"会议秘书审批"
        },
        {
          type:4,
          lable:"上级部门审批"
        },
        {
          type:5,
          lable:"会议室管理员审批"
        },
        {
          type:6,
          lable:"会议类型负责人审批"
        },
      ],

      perPeopleModal:false,   // 人员弹框
      modelUserData:[],       // 人员数组
      selectDelUser:[],       // 已选择人员
      isClearSearchVal:false,  // 是否清空搜索栏
      pageNo:1,
      pageSize:200,
      nodeObj:"",

      step:{
        workflowId:"",                  //流程模板id
        workflowNodeList:[{
          workflowNodeAction: 0,        // 类型
          workflowNodeUser: "",         // 人员ids
          workflowNodeName: "",         // 节点名称  
          workflowId: 0,                // 流程模板id
          workflowNodeSequence: 0,      // 节点顺序
          workflowNodeStatus: 0,        // 节点状态
          workflowNodeType:0,           // 审批类型
        }]
      },
      workflowNodeType: 0,      // 审批类型

      CONDITION_PROPS: {
        groupsType:"OR", //条件组逻辑关系 OR、AND
        groups:[
          {
            groupType:"AND", //条件组内条件关系 OR、AND
            cids:[], //条件ID集合
            conditions:[] //组内子条件
          }
        ],
        expression: "" //自定义表达式，灵活构建逻辑关系
      },
    }
  },
  computed:{
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  mounted() {
    
    this.approveNodeList.map((item,index)=>{
      if (item.type == 1 && this.$route.query.isMeeting != 2) {
        this.approveNodeList.splice(index,1);
      }
    })
    this.step.workflowId = this.$route.query.id;
    this.getEncryptLevelSwitch((isShowBranch)=>{
      this.$app
        .post("/workflow/getWorkNodeList", {workflowId: this.step.workflowId})
        .then(res => {
          if (res.data.code == 0) {
            if (res.data.data &&  res.data.data.length > 0) {
              this.$refs["process-tree"].dom = this.arrayToNestedObject(res.data.data);
            } else{
              // 密级开启，增加渲染分支
              if (isShowBranch) {
                this.$refs["process-tree"].insertNode("CONDITIONS",this.$refs["process-tree"].dom);
              }
            }
          } else{
            this.$Message.warning(res.data.msg);
          }
        });
    });
  },
  methods: {
    // 获取密级开关
    getEncryptLevelSwitch(callBack) {
      if (this.$route.query.isMeeting == 1) {
        localStorage.setItem("isShowBranch",this.$misc.getSecrecySystem());
        let isShowBranch = this.$misc.getSecrecySystem();
        if (!this.$route.query.workflowNodeEncryptLevel) {
          isShowBranch = false;
        }
        callBack(isShowBranch);
      } else{
        localStorage.setItem("isShowBranch","");
        this.isLevelDisabled = false;
        callBack()
      }
    },
    getRandomId(){
      return `node_${new Date().getTime().toString().substring(5)}${Math.round(Math.random()*9000+1000)}`
    },
    // 处理数组为渲染对象数据
    findOrCreateNodeFinal(nodes, id ,item, array, index) {
      if (!nodes || !nodes.children) {
        let tempObject = {};
        tempObject['id'] = item.pkid;
        tempObject['name'] = item.workflowNodeName;
        tempObject['workflowNodeStatus'] = item.workflowNodeStatus;
        if (array[index - 1]) {
          tempObject['parentId'] = id? id: array[index - 1].pkid;
        } else{
          tempObject['parentId'] = id? id: null;
        }
        
        tempObject['props'] = JSON.parse(item.workflowNodeUser);
        switch(item.workflowNodeAction){
          case 0:
            // 节点类型为发起
            tempObject['type'] = "ROOT";
          break;
          case 1:
            // 节点类型为审批
            tempObject['type'] = "APPROVAL";
            tempObject['workflowNodeType'] = item.workflowNodeType;
          break;
          case 2:
            // 节点类型为只会
            tempObject['type'] = "CC";
          break;
        }

        // 等待节点渲染后再赋值人员展示
        setTimeout(() => {
          if (tempObject['type'] != "APPROVAL") {
            this.$refs["process-tree"].setNodeName(tempObject,tempObject.props);
            return
          }
          let typeData = [];
          switch (item.workflowNodeType) {
            case 0:
              this.$refs["process-tree"].setNodeName(tempObject,tempObject.props);
              break;

            case 1:
              typeData = {
                text:"议题任务指定人员审批",
                workflowNodeType:1
              }
              this.$refs["process-tree"].setNodeName(tempObject,null,typeData);
              break;

            case 2:
              typeData = {
                text:"发起人部门领导审批",
                workflowNodeType:2
              }
              this.$refs["process-tree"].setNodeName(tempObject,null,typeData);
              break;

            case 3:
              typeData = {
                text:"会议秘书审批",
                workflowNodeType:3
              }
              this.$refs["process-tree"].setNodeName(tempObject,null,typeData);
              break;
            
            case 4:
              typeData = {
                text:"上级部门审批",
                workflowNodeType:4
              }
              this.$refs["process-tree"].setNodeName(tempObject,null,typeData);
              break;

            case 5:
              typeData = {
                text:"会议室管理员审批",
                workflowNodeType:5
              }
              this.$refs["process-tree"].setNodeName(tempObject,null,typeData);
              break;

            case 6:
              typeData = {
                text:"会议类型负责人审批",
                workflowNodeType:6
              }
              this.$refs["process-tree"].setNodeName(tempObject,null,typeData);
              break;
          
            default:
              break;
          }
        }, 500);

        nodes.children = tempObject;
      }else{
        this.findOrCreateNodeFinal(nodes.children, null, item, array, index);
      }
    },
    // 数组排序
    sortWorkflowData(array) {
      // 首先我们创建一个空对象来保存分组的结果
      const grouped = array.reduce((acc, currentItem) => {
        if (!acc[currentItem.workflowNodeBranch]) {
          acc[currentItem.workflowNodeBranch] = [];
        }
        acc[currentItem.workflowNodeBranch].push(currentItem);
        return acc;
      }, {});

      // 然后我们将每个分组中的项目按 workflowNodeSequence 排序，并且保持 branch 的顺序
      const sortedGroups = Object.keys(grouped).sort().map(branch => ({
        branch,
        items: grouped[branch].sort((a, b) => a.workflowNodeSequence - b.workflowNodeSequence)
      }));

      // 将所有分组内的项目合并成一个数组
      return sortedGroups.flatMap(group => group.items);
    },
    // 后端数组数据处理，进行渲染
    arrayToNestedObject(array) {
      let nestedObject = {};
      let isShowBranch = localStorage.getItem("isShowBranch");
      // 开启密级时处理分支节点数据
      if (isShowBranch && this.$route.query.workflowNodeEncryptLevel) {
        array = this.sortWorkflowData(array);
        let branchs = [];
        let workflowNodeEncryptLevel = this.$route.query.workflowNodeEncryptLevel.split(",");
        workflowNodeEncryptLevel.map((item,index)=>{
          branchs.push(
            {
              id: this.getRandomId(),
              parentId: array[0].pkid,
              type: "CONDITION",
              props: this.$deepCopy(this.CONDITION_PROPS),
              name: "条件"+ index +"",
              level: item,
            },
          )
        })
        let nestedObject1 = {
          id: this.getRandomId(),
          name: "并行分支",
          parentId: array[0].pkid,
          type: "CONDITIONS",
          children: {
            "id": this.getRandomId(),
            "parentId": this.getRandomId(),
            "type": "EMPTY"
          },
          branchs: branchs
        }
        // 把后端数组处理成渲染的组件对象
        array.map((item,index)=>{
          if (item.workflowNodeAction == 0) {
            let tempObject = {};
            tempObject['id'] = item.pkid;
            tempObject['name'] = item.workflowNodeName;
            tempObject['workflowNodeStatus'] = item.workflowNodeStatus;
            if (array[index + 1]) {
              tempObject['parentId'] = array[index + 1].pkid;
            } else{
              tempObject['parentId'] = null;
            }
            tempObject['type'] = "ROOT";
            tempObject['props'] = JSON.parse(item.workflowNodeUser);
            setTimeout(() => {
              this.$refs["process-tree"].setNodeName(tempObject,tempObject.props);
            }, 500);
            nestedObject = tempObject;
          }
          if (item.workflowNodeName && item.workflowNodeAction != 0 && item.workflowNodeAction != 3) {
            nestedObject1.branchs.forEach((_item)=>{
              if (_item.level == item.workflowNodeBranch) {
                this.findOrCreateNodeFinal(_item, _item.id, item, array, index);
              }
            })
          }
        })
        nestedObject['children'] = { ...nestedObject1 };
      } else{
        array = array.sort((a,b)=>{
          return b.workflowNodeSequence - a.workflowNodeSequence
        })
        // 把后端数组处理成渲染的组件对象
        array.map((item,index)=>{
          if (item.workflowNodeName && item.workflowNodeAction != 3) {
            const tempObject = {};
            tempObject['id'] = item.pkid;
            tempObject['name'] = item.workflowNodeName;
            tempObject['workflowNodeStatus'] = item.workflowNodeStatus;
            if (array[index + 1]) {
              tempObject['parentId'] = array[index + 1].pkid;
            } else{
              tempObject['parentId'] = null;
            }
            
            tempObject['props'] = JSON.parse(item.workflowNodeUser);


            switch(item.workflowNodeAction){
              case 0:
                // 节点类型为发起
                tempObject['type'] = "ROOT";
              break;
              case 1:
                // 节点类型为审批
                tempObject['type'] = "APPROVAL";
                tempObject['workflowNodeType'] = item.workflowNodeType;
              break;
              case 2:
                // 节点类型为只会
                tempObject['type'] = "CC";
              break;
            }

            // 等待节点渲染后再赋值人员展示
            setTimeout(() => {
              if (tempObject['type'] != "APPROVAL") {
                this.$refs["process-tree"].setNodeName(tempObject,tempObject.props);
                return
              }

              let typeData = [];
              switch (item.workflowNodeType) {
                case 0:
                  this.$refs["process-tree"].setNodeName(tempObject,tempObject.props);
                  break;

                case 1:
                  typeData = {
                    text:"议题任务指定人员审批",
                    workflowNodeType:1
                  }
                  this.$refs["process-tree"].setNodeName(tempObject,null,typeData);
                  break;

                case 2:
                  typeData = {
                    text:"发起人部门领导审批",
                    workflowNodeType:2
                  }
                  this.$refs["process-tree"].setNodeName(tempObject,null,typeData);
                  break;

                case 3:
                  typeData = {
                    text:"会议秘书审批",
                    workflowNodeType:3
                  }
                  this.$refs["process-tree"].setNodeName(tempObject,null,typeData);
                  break;
                
                case 4:
                  typeData = {
                    text:"上级部门审批",
                    workflowNodeType:4
                  }
                  this.$refs["process-tree"].setNodeName(tempObject,null,typeData);
                  break;

                case 5:
                  typeData = {
                    text:"会议室管理员审批",
                    workflowNodeType:5
                  }
                  this.$refs["process-tree"].setNodeName(tempObject,null,typeData);
                  break;

                case 6:
                  typeData = {
                    text:"会议类型负责人审批",
                    workflowNodeType:6
                  }
                  this.$refs["process-tree"].setNodeName(tempObject,null,typeData);
                  break;
              
                default:
                  break;
              }
            }, 500);

            if (nestedObject.children) {
              tempObject['children'] = { ...nestedObject };
            } else {
              tempObject['children'] = {};
            }
            nestedObject = { ...tempObject };
          }
        })
      }

      
      return nestedObject;
    },
    flattenNestedObject(obj) {
      let that = this;
      let result = [];
      let index = 0;
      function traverse(node, parent) {
        let newNode = { ...node }; // 复制节点对象以保持原始对象不受影响
        // 删除子节点信息
        if (newNode.children && newNode.children.childre) {
          delete newNode.children.children;
        }

        if (newNode) {
          newNode.index = index;
          index++;
          switch(newNode.type){
            case "ROOT":
              // 节点类型为发起
              newNode.workflowNodeAction = 0;
            break;
            case "APPROVAL":
              // 节点类型为审批
              newNode.workflowNodeAction = 1;
            break;
            case "CONDITIONS":
              // 并行分支节点
              newNode.workflowNodeAction = 1;
            break;
            case "CC":
              // 节点类型为只会
              newNode.workflowNodeAction = 2;
            break;
          }
          result.push(newNode); // 将节点添加到结果数组中
        }

        if (node.children) {
          traverse(node.children, node);
        }
      }

      traverse(obj);

      return result;
    },
    goBack(){
      this.$router.push({
        name: "system-flowPath",
      });
    },
    // 把分支节点中的对象处理成数组
    flattenObjectWithChildren(obj, result = [], level, isWorkflowNodeBranch) {
      // 创建一个新对象来存储当前节点的信息，但不包括'children'
      const node = { ...obj };
      if (isWorkflowNodeBranch) {
        if (node.id) {
          node.workflowNodeBranch = level;
        }
        if (obj && obj.children && Object.keys(obj.children).length > 0) {
          this.flattenObjectWithChildren(obj.children, result, level, isWorkflowNodeBranch); // 递归调用，但只传递'children'的值
        }
        return
      }
      delete node.children; // 删除'children'属性，因为我们将在数组中单独处理它们
      if (node.id) {
        node.workflowNodeBranch = level;
        switch(node.type){
          case "APPROVAL":
            // 节点类型为审批
            node.workflowNodeAction = 1;
          break;
          case "CC":
            // 节点类型为只会
            node.workflowNodeAction = 2;
          break;
        }
      }
      // 将当前节点添加到结果数组中
      result.push(node);
  
      // 如果'children'属性存在且不为空对象，则递归处理
      if (obj && obj.children && Object.keys(obj.children).length > 0) {
        this.flattenObjectWithChildren(obj.children, result, level); // 递归调用，但只传递'children'的值
      }
  
      return result;
    },
    // 保存节点
    saveNode(){
      let nodeList = this.flattenNestedObject(this.$refs["process-tree"].dom);

      this.step.workflowNodeList = [];
      nodeList.map((item)=>{
        // 分支类型
        if (item.type == "CONDITIONS") {
          item.branchs.forEach((_item)=>{
            // 把分支下的对象转为数组
            let list = this.flattenObjectWithChildren(_item.children, [] , _item.level);
            list.map((list,index)=>{
              let workflowNodeUser = [];
              if (list.type && list.props && list.props.length > 0) {
                list.props.forEach((item) => {
                  workflowNodeUser.push({
                    userID: item.userID? item.userID: item.id,
                    userName: item.userName?item.userName:item.nickname,
                    nickname: item.userName?item.userName:item.nickname,
                  })
                });
              }
              // 审批类型，并且选择的审批元素不为指定审批人
              if (list.workflowNodeStatus == 1 && list.workflowNodeType != 0) {
                workflowNodeUser = [];
              }
      
              if (list.name) {
                this.step.workflowNodeList.push({
                  workflowNodeBranch: list.workflowNodeBranch,    // 审批密级
                  workflowNodeAction: list.workflowNodeAction,   // 类型
                  workflowNodeUser: workflowNodeUser,            // 人员ids
                  workflowNodeName: list.name,                   // 节点名称  
                  workflowId: this.step.workflowId,              // 流程模板id
                  workflowNodeSequence: index+1,               // 节点顺序
                  workflowNodeStatus: 0,                          // 节点状态
                  workflowNodeType: list.workflowNodeAction == 1 ? list.workflowNodeType : undefined,        // 节点状态
                })
              }
            })
          })
        } else{

          let workflowNodeUser = [];
          if (item.type && item.props && item.props.length > 0) {
            item.props.forEach((item) => {
              workflowNodeUser.push({
                userID: item.userID? item.userID: item.id,
                userName: item.userName?item.userName:item.nickname,
                nickname: item.userName?item.userName:item.nickname,
              })
            });
          }
          // 审批类型，并且选择的审批元素不为指定审批人
          if (item.workflowNodeStatus == 1 && item.workflowNodeType != 0) {
            workflowNodeUser = [];
          }
  
          if (item.name) {
            this.step.workflowNodeList.push({
              workflowNodeBranch: 5,                         // 审批密级
              workflowNodeAction: item.workflowNodeAction,   // 类型
              workflowNodeUser: workflowNodeUser,            // 人员ids
              workflowNodeName: item.name,                   // 节点名称  
              workflowId: this.step.workflowId,              // 流程模板id
              workflowNodeSequence: item.index,               // 节点顺序
              workflowNodeStatus: 0,                          // 节点状态
              workflowNodeType: item.workflowNodeAction == 1 ? item.workflowNodeType : undefined,        // 节点状态
            })
          }
        }
      })

      // 结束流程类型
      this.step.workflowNodeList.push({
        workflowNodeAction: 3,
        workflowNodeUser: [],
        workflowNodeName: "结束流程",
        workflowId: this.step.workflowId,              // 流程模板id
        workflowNodeSequence: nodeList.length,     // 节点顺序
        workflowNodeStatus: 0,                         // 节点状态
      })
      this.$app
        .post("/workflow/modifyAllWorkflowNodeList", this.step)
        .then(res => {
          if (res.data.code == 0) {
            this.$router.push({
              name: "system-flowPath",
            });
          } else{
            this.$Message.warning(res.data.msg);
          }
        });
      
    },
    saveTopicUsers(endSelectData, endSelectData2){
      let data = [];
      endSelectData2.map((item)=>{
        data.push({
          userID: item.id,
          nickname: item.nickname,
        })
      })
      this.$refs["process-tree"].setNodeName(this.nodeObj,data);
      this.perPeopleModal = false;
    },
    getUsersByDept (data, searchVal) {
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
        })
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
    validate(){
      return this.$refs["process-tree"].validateProcess()
    },
    nodeSelected(node,dom){
      this.nodeObj = node;
      let levelText = $(dom[0].elm).parent().prev().find(".level").text();
      let encryptLevelList = JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelList));
      encryptLevelList.map((item)=>{
        if (item.optionName == levelText) {
          localStorage.setItem("encryptLevel",item.optionValue);
        }
      })
      // localStorage.setItem("encryptLevel", params.row.encryptLevel);
      if (this.nodeObj.props.length > 0) {
        this.nodeObj.props.map((item)=>{
          item.id = item.userID,
          item.userName = item.userName,
          item.nickname = item.nickname
        })
        this.selectDelUser = this.nodeObj.props;
      } else{
        this.selectDelUser = [];
      }
      if (node.type == "APPROVAL") {
        this.selectApproveModal = true;
        if (node.workflowNodeType != undefined) {
          this.workflowNodeType = node.workflowNodeType;
          if (this.workflowNodeType != 0) {
            this.selectDelUser = [];
          }
        }
      } else{
        this.isLevelDisabled = false;
        this.perPeopleModal = true;
      }
      
    },
    addConfirm(){
      let typeData = {
        text:"",      // 展示的文字
        workflowNodeType:0    // 选择的审批类型
      }
      this.isLevelDisabled = false;
      switch (this.workflowNodeType) {
        case 0:
          // localStorage.setItem("encryptLevel", params.row.encryptLevel);
          if (this.$route.query.isMeeting == 1) {
            this.isLevelDisabled = true;
          }
          this.perPeopleModal = true;
          this.$refs["process-tree"].setNodeName(this.nodeObj, null, typeData, 0);
          break;

        case 1:
          typeData = {
            text:"议题任务指定人员审批",
            workflowNodeType:1
          }
          this.$refs["process-tree"].setNodeName(this.nodeObj,null,  typeData);
          break;

        case 2:
          typeData = {
            text:"发起人部门领导审批",
            workflowNodeType:2
          }
          this.$refs["process-tree"].setNodeName(this.nodeObj,null,typeData);
          break;

        case 3:
          typeData = {
            text:"会议秘书审批",
            workflowNodeType:3
          }
          this.$refs["process-tree"].setNodeName(this.nodeObj,null,typeData);
          break;

        case 4:
          typeData = {
            text:"上级部门审批",
            workflowNodeType:4
          }
          this.$refs["process-tree"].setNodeName(this.nodeObj,null,typeData);
          break;

        case 5:
          typeData = {
            text:"会议室管理员审批",
            workflowNodeType:5
          }
          this.$refs["process-tree"].setNodeName(this.nodeObj,null,typeData);
          break;

        case 6:
          typeData = {
            text:"会议类型负责人审批",
            workflowNodeType:6
          }
          this.$refs["process-tree"].setNodeName(this.nodeObj,null,typeData);
          break;
      
        default:
          break;
      }

      this.selectApproveModal = false;
    },
  },
  watch:{
    /*selectedNode:{
      deep: true,
      handler(node){
        console.log("更新")
        this.$refs["process-tree"].nodeDomUpdate(node)
      }
    }*/
  }
}
</script>

<style lang="less" scoped>

.saveNode{
  position: fixed;
  bottom: 30px;
  right: 40px;
}

.goBack{
  position: fixed;
  bottom: 30px;
  right: 120px;
}
.design {
  margin-top: 100px;
  display: flex;
  transform-origin: 50% 0px 0px;
}

.scale {
  z-index: 999;
  position: fixed;
  top: 170px;
  right: 40px;

  span {
    margin: 0 10px;
    font-size: 15px;
    color: #7a7a7a;
    width: 50px;
  }
}

.node-config-content{
  padding: 0 20px 20px;
}

/deep/ .el-drawer__body{
  overflow-y: auto;
}
</style>
