<template>
  <div class="choosePeople">
    <div class="step-header-con">
      <!--<h2>选择人员</h2>-->
    </div>
    <div class="choosePeopleBox">
      <div class="treeBox">
        <!--<div  class="companyTree overY">-->
        <div class="ivu-transfer">
          <div class="ivu-transfer-list">
            <div class="ivu-transfer-list-header"
                 style="padding: 11px 16px; z-index: 999">
              组织架构
            </div>
            <div class="ivu-transfer-list-body overY"
                 style="margin-top:5px;padding-left:20px">
              <Tree :data="chooseTreeData"
                  @on-select-change="getId">
              </Tree>
            </div>
          </div>
        </div>
        <!--</div>-->
        <!-- 左边选择器 -->
        <div class="example-case">
          <div class="ivu-transfer">
            <div class="ivu-transfer-list"
                 style=" margin-left:50px">
              <div class="ivu-transfer-list-header transferHead">
                <Checkbox v-model="checkNotAll"
                           :indeterminate = "indeterminate"
                          @on-change="checkPeople('未选择')"
                          :disabled="this.uncheckedData.length==0">
                  <span class="ivu-transfer-list-header-title"
                        style="padding-left:10px">{{departmentName}}({{leftCheckedLen}}/{{ uncheckedAll }})</span>
                  <span class="ivu-transfer-list-header-count"></span>
                </Checkbox>
                <Input v-model="searchName" style="width:47%" size="small" placeholder="请输入人员名称" clearable @on-change="getSearchUser()"></Input>
              </div>
              <div class="ivu-transfer-list-body">
                <p v-if="noData" class="loadingDiv"> 加载中,请稍等...</p>
                <ul v-else class="ivu-transfer-list-content overY" @scroll="scrollLoadUser">
                  <li class="ivu-transfer-list-content-item"
                      v-show="item.isShow"
                      v-for="(item) in uncheckedData"
                      :key="item.key"
                      @click="checked(item,'未选择')">
                     
                        <Checkbox v-model="item.checked"
                                  class="treelableUser"
                                  :disabled="item.disabled">
                          <span @click="checked(item,'未选择')" class="lableUser"
                                style="padding-left: 10px">{{item.label}}</span>
                        </Checkbox>
                  
                  </li>
                 <!-- {{uncheckedData.length+':'+checkedData.length+':'+oldUser.length}} -->
                  <p v-show="uncheckedData.length+checkedData.length<oldUser.length" style="text-align: center; color: #aaa;">加载更多</p>
                </ul>
              </div>
            </div>
            <!-- 穿梭按钮 -->
            <div class="ivu-transfer-operation">
              <Button type="primary"
                      @click="toRight"
                      :disabled="isToRight">
                <Icon type="ios-arrow-right" />
              </Button>
            </div>
            <div class="ivu-transfer-list">
              <div class="ivu-transfer-list-header choose-list-header"
                   style="overflow: visible;">
                <Checkbox v-model="checkReadyAll"
                          :disabled="this.checkedData.length==0"
                          @on-change="checkPeople('已选择')"
                          style="height:24px; line-height:24px">
                  <span class="ivu-transfer-list-header-title"
                        style="padding-left:10px">已选择人员({{checkedData.length}})</span>
                  <span class="ivu-transfer-list-header-count"></span>
                </Checkbox>
                <Poptip confirm
                        title="确定全部删除吗?"
                        placement="left"
                        @on-ok="delAllChecked">
                  <Button size="small"
                          type="default">
                    <Icon type="trash-a"
                          color="#aaaaab" />
                  </Button>
                </Poptip>
              </div>
              <div class="ivu-transfer-list-body">
                <ul class="ivu-transfer-list-content  overY">
                  <li class="ivu-transfer-list-content-item checkedList"
                      v-for="(item,index) in checkedData"
                      :key="item.key"
                      @click="checked(item,'已选择')">
                    <Checkbox v-model="item.checked"
                              :disabled="item.disabled">
                      <span style="padding-left: 10px" class="lableConten">{{item.label}}</span>
                    </Checkbox>
                    <Button size="small"
                            type="default"
                            @click="delChecked(index,item)">
                      <Icon type="trash-a"
                            color="#aaaaab" />
                    </Button>
                  </li>
                </ul>
              </div>
            </div>
          </div>
        </div>
        <!-- </Col>
                </Row> -->
      </div>
    </div>
    <div class="wizardBottom">
      <Button @click="handleSubmit('prev')"
              type="primary">上一步</Button>
      <Button @click="handleSubmit('next')"
              style="float:right;"
              type="primary">下一步</Button>
    </div>
  </div>
</template>

<script>
export default {
  props: ["stepNum"],
  data () {
    return {
      deptId: 0,
      departmentId:0, //部门id
      userName: null,
      meetingId: null,
      checkNotAll: false, //未选中人员全选
      checkReadyAll: false, //已选择人员全选
      uncheckedData: [], //未选中人员数据
      checkedData: [], //已选中人员数据
      indeterminate:false, 
      leftCheckedLen:0,  //左侧选中个数
      chooseTreeData: [], //部门树形菜单
      record: true, //使已选择人员数据只在进入页面的时候请求一次
      deptName: "所有人员",//部门名称
      departmentName:"", //等同于deptName
      allLength:0,
      searchName:'',
      // 人员选择当前第几次加载
      pageNum:0,
      // 每次加载的数量
      pageListNum:100,
      // 加载滚动的刷新率
      timeout:null,
      // 当前部门下的源数据
      oldUser:[],
      noData:true,
      SelectedObj:{}, //右侧已选人员
      uncheckedAll:0,  //左侧未选中的所有人
    };
  },
  computed: {
    //当左侧没数据是穿梭按钮禁用
    isToRight () {
      return this.uncheckedData.length == 0 ? true : false;
    }
  },
  
  methods: {
    //选中人员
    toRight () {
      let isUbchecked = 0;
      let newData = [];
      this.checkReadyAll = false
      if(!this.checkReadyAll){
        for (let item of this.checkedData) {
        item.checked = false
       }
      }
      let checknum = 0;
      for (let item of this.uncheckedData) {
        if (item.checked) {
          checknum++;
          this.checkedData.push({
            key: item.key,
            label: item.label,
            checked: false
          });
          item.checked = false;
         
        } else {
          newData.push(item);
        }
       
      }
      this.uncheckedData = newData;
      this.checkedData = JSON.parse(JSON.stringify(this.checkedData));
      //console.log(checknum)
      this.uncheckedAll-=checknum;
      // 先判断是否选择了人员
      if( this.leftCheckedLen > 0){
        if(this.allLength > 0 && (this.allLength - this.checkedData.length) > 0){
          this.loadUserFun(); //加载剩余人员
        }
      }
      this.checkNotAll = false; //取消全选状态
       this.leftCheckedLen = 0
    },
    // 提取右侧已选人员
    getSelected(datas){
       datas.forEach( item => {
        this.SelectedObj["id" + item.key] = true
      })
    },
    checked (item, name) {
      if (!item.disabled) {
        item.checked = !item.checked;
        let length;
        let checkedLength = 0;
        if (name == '未选择') {
          length = this.uncheckedData.length;
          setTimeout(() => {
            for (let item of this.uncheckedData) {
              if (item.checked) {
                checkedLength++;
              }
            }
            this.leftCheckedLen = checkedLength
            this.checkNotAll = length === checkedLength;
          },0);
          
        } else {
          length = this.checkedData.length;
          setTimeout(() => {
            for (let item of this.checkedData) {
              if (item.checked) {
                checkedLength++;
              }
            }

            this.checkReadyAll = length == 0 ? false : length === checkedLength;
            
          },0);
        }
      }
    },
    //全选
    checkPeople (name) {
      if (name == '未选择') {
        for (let item of this.uncheckedData) {
          if (!item.disabled) {
            item.checked = this.checkNotAll;
          }
        }
      
      } else {
        for (let item of this.checkedData) {
          if (!item.disabled) {
            item.checked = this.checkReadyAll;
          }
        }
      }
      if(this.checkNotAll){
        this.leftCheckedLen = this.uncheckedData.length
       } else {
        this.leftCheckedLen = 0
       }
    },
    //删除人员
    delChecked (index, item) {
      this.checkedData.splice(index, 1);
      //删除与会人员
      this.deleteTopicUserIds(item.key);
      this.initPeopleData();
      this.checked(item,"已选择")
    },
    //全部删除
    delAllChecked () {
      let newData = [];
      let checkUserIds = [];
      for (let item of this.checkedData) {
        if (!item.checked) {
          //将未选中的人员数据储存
          newData.push(item);
        } else {
          //获取key userid编号
          checkUserIds.push(item.key)
        }
      }
      this.checkedData = newData;
      this.checkReadyAll = false;
      if (checkUserIds == null || checkUserIds == "") {
        this.$Message.warning("请选择需要删除项!");
      } else {
        this.checkReadyAll = false;
        this.deleteTopicUserIds(checkUserIds.join(","));
        this.initPeopleData();
      }
    },
    //选择部门显示对应的人员信息
    getId (params) {
      if (params != null && params != '') {
        this.deptName = params[0].text;
        this.deptId = params[0].id; //放选中部门节点编号
        this.initPeopleData();
      }
    },
    handleSubmit (num) {
      // 点击下一步执行 保存参会议题人员
      //console.log("点击下一步执行 保存参会议题人员")
      if (num == "prev") {
        // this.$store.commit("setNavigationMeetingId", null);
        //跳转
        this.jumpsToTheSpecifiedLocation(num);
      } else {
        this.nextTopicUserSave(num);
      }
    },
    /**页面初始化数据*/
    initDeptData () {
      this.$app.post('/dept/getDepartmentList?rand=' + Math.random(), {}).then(res => {
        if (res.data.code == 0) {
          this.chooseTreeData = res.data.data.data?res.data.data.data:[];
          let allPeople = [{
            text: '所有人员',
            title: '所有人员',
            selected: true,
            id: 0
          }, {
            text: '其他人员',
            title: '其他人员',
            selected: false,
            id: -1
          }]
          this.chooseTreeData = allPeople.concat(this.chooseTreeData);
        }
      });
    },
    /**页面默认初始化所有人员*/
    initPeopleData () {
      this.checkNotAll = false;
      this.$app.post('/navigation/topicuser/getTopicUserByDeptId?rand=' + Math.random(), {
        'deptId': this.deptId,//部门编号
        'meetingId': this.meetingId, //会议编号
      }).then(res => {
        if (res.data.code == 0) {

          let dataMap = res.data.data;
          
          //使已选择人员数据只加载一次
          if (this.record) {
            this.checkTopicUserData(dataMap.relatedUsers);
          }
          this.record = false;
          this.searchName = null
          //加载全部人员数据
          // this.allTopicUserData(dataMap.users);
         this.getSearchUser()

        }
      });
    },
    // 搜索人员
    getSearchUser(){
      this.checkNotAll = false
      this.leftCheckedLen = 0
      this.$app.post('user/getListByDept?rand=' + Math.random(),{
        'deptID': this.deptId,//部门编号
        'key':this.searchName,
        'meetingId': this.meetingId, //会议编号
      }).then(res=>{
        if(res.data.code == 0){
          this.noData = false
          let data = res.data.data[0]
          let userList = data.userList
          this.departmentName = data.deptName=="全部人员"?"所有人员":data.deptName;
          this.departmentId = data.deptId;
          this.allLength = userList.length
          let newData = userList.map(item => {
             return {
                nickname: item.userName,
                pkid: item.userID,
                disabled: item.disabled,
            }
          })
          this.allTopicUserData(newData);
        }
      })
    // }
      },
    
    /**点击下一步  添加参加会议人员**/
    nextTopicUserSave (num) {
      let userIds = [];
      //判断是否选中参会人员

      for (let item of this.checkedData) {
        userIds.push(item.key);
      }
      this.$store.commit('changeShowLoading', { status: true, text: "添加人员中" });
      //将会议下是否有与会人员赋值
      this.$app.post('/meeting-appoint/meeting-user/save',
        {
          'meetingId': this.meetingId, //会议编号
          'userIds': userIds.join(',') //人员编号逗号隔开
        }).then(res => {
          this.$store.commit('changeShowLoading', { status: false, text: "" });
          if (res.data.code == 0) {
            //添加成功 会议下人员赋为true
            this.$store.commit("setIsMeetingRelatedUserId", true);
            //跳转
            this.jumpsToTheSpecifiedLocation(num);
          } else {
            this.$Message.error(res.data.msg);
          }
        });

    },
    /**跳转到下一步*/
    jumpsToTheSpecifiedLocation (num) {
      //跳转到指定位置
      let stepTemp = this.$store.state.app.wizardStepNumTemp;
      //console.log(stepTemp,this.stepNum,num)
      if (stepTemp > this.stepNum) {
        //事件监听到父级执行
        this.$emit('submitFun', stepTemp);
      } else {
        //事件监听到父级执行
        this.$emit('submitFun', num);
      }
    },
    deleteTopicUserIds (userIds) {
      this.$app.post('/navigation/meetingRelatedUser/dels',
        {
          'meetingId': this.meetingId, //会议编号
          'userIds': userIds //人员编号逗号隔开
        }).then(res => {
          if (res.data.code == 0) {
            this.$Message.success('删除成功!');
            // 把删除的人员改变SelectedObj中的状态
             userIds = userIds +""
            if(userIds.indexOf(',')){
              let users = userIds.split(',')
              for(let item of users){
              this.SelectedObj["id" + item] = false
              }
            } else {
              this.SelectedObj["id" + item] = false
            }
            // for( item in userIds){
            //   console.log(item)
            //   this.SelectedObj["id" + item.key] = false
            // }
          } else {
            this.$Message.error('删除失败!');
          }
        });
    },
    /**选中topicUsers数据*/
    checkTopicUserData (checktopicUsers) {
      this.checkedData = [];
      for (let item of checktopicUsers) {
        this.checkedData.push({
          label: item.user.nickname,
          key: item.userId,
          checked: false,
          isShow: true,
          disabled: item.disabled
        });
      }
    },
    allTopicUserData (allTopicUsers) {
      this.uncheckedData = []; //未选中人员数组
      this.getSelected(this.checkedData) //已选人员对象
      // console.log(new Date().getTime())
      this.uncheckedAll = 0;
      for (let item of allTopicUsers) {
        let bool = true;
        bool = !(this.SelectedObj["id"+ item.pkid] == true)
        // for (let c_item of this.checkedData) {
        //   if (item.pkid == c_item.key) {
        //     bool = false;
        //     break;
        //   }
        // }
        if (bool) {
          this.uncheckedAll++;
          this.uncheckedData.push({
            label: item.nickname,
            key: item.pkid,
            checked: false,
            isShow: bool,
            disabled: item.disabled
          });
        }
      }
      // console.log(new Date().getTime())
      this.oldUser=this.uncheckedData;
      this.uncheckedData=[];
      this.pageNum=0;
      // 人员加载
      this.loadUserFun()
    },
    // 滚动更新
    scrollLoadUser(e){
      let ele = e.srcElement ? e.srcElement : e.target;
      //监听滚动到div底部
      if (ele.scrollTop + ele.offsetHeight > ele.scrollHeight - 100) {
        if(this.timeout){
            clearTimeout(this.timeout)
        }
        this.timeout = setTimeout(() => {
          this.loadUserFun();
        }, 2);
      }
      if(this.checkNotAll){
           for (let item of this.uncheckedData) {
              if(!item.checked){
                item.checked = true
              }
            }
            this.leftCheckedLen = this.uncheckedData.length
        }
    },
    // 加载人员数据
    loadUserFun(){
      var that=this;
      if(that.uncheckedData.length<that.oldUser.length){
        that.pageNum++
        that.uncheckedData=that.uncheckedData.concat(that.oldUser.filter(function(item,index){
          return index>that.pageListNum*(that.pageNum-1)-1 && index<that.pageListNum*that.pageNum;
        }));
      }
    },
  },
  created () {
    if (this.$store.state.app.navigationMeetingId != null && this.$store.state.app.navigationMeetingId != "") {
      this.meetingId = this.$store.state.app.navigationMeetingId;
    } else {
      this.meetingId = this.$route.query.meetingId;
    }
    //部门数据初始化加载
    this.initDeptData();
    //人员数据初始化加载
    this.initPeopleData();
    // 获取所有人员（包含临时人员）
  },
};
</script>


<style lang="less" scoped>
.treelableUser{
  width: 110%;
  :global(.ivu-checkbox-inner){
    vertical-align: -webkit-baseline-middle;
  }
  .lableUser{
    width: 85%;
    white-space:nowrap;
    overflow:hidden;
    text-overflow:ellipsis;
    vertical-align: middle;
    display:inline-block
  }
}
.choosePeopleBox /deep/ .ivu-tree-title {
  vertical-align: middle !important;
}
.transferHead{
  z-index: 999; display: flex;justify-content: space-between;align-items: center;
}
.choosePeople {
  .ivu-tree-title {
    line-height: 20px;
    text-align: center;
    margin-top: -2px;
  }
  .ivu-tree-title-selected {
    background-color: #d5e8fc !important;
  }
}
.ivu-transfer {
  height: 100%;
}

.ivu-transfer-list-body {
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
.ivu-tree ul li > span:nth-child(2) {
  border-bottom: 0 !important;
  padding: 1px 5px 1px 5px !important;
}
.checkedList {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
 /deep/.ivu-checkbox-wrapper{
    max-width: 185px;
    display: inline-block;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    .lableConten{
      max-width: 90%;
      // display: inline-block;
      white-space:nowrap;
      overflow:hidden;
      text-overflow:ellipsis;
      vertical-align: middle;
    }
  }
.choosePeopleBox {
  // overflow-x: auto;
  // overflow-y: hidden;
  height: calc(~'100% - 105px');
}

//更改穿梭框滚动条样式
.choosePeopleBox::-webkit-scrollbar {
  width: 5px;
  height: 10px;
}

/*定义滚动条轨道 内阴影+圆角*/
.choosePeopleBox::-webkit-scrollbar-track {
  border-radius: 4px;
  background-color: #ffffff;
}

/*定义滑块 内阴影+圆角*/
.choosePeopleBox::-webkit-scrollbar-thumb {
  border-radius: 4px;
  background-color: #d6d6d6;
}

.treeBox {
  // height: 83%;
  display: flex;
  justify-content: center;
  min-width: 1157px;
  height: 100%;
  // border-top: 1px solid #dbdddf;
  // margin-top: 10px;
  // padding-top: 20px;
  .companyTree {
    height: 518px;
    width: 25%;
    border: 1px solid #dddee1;
    border-radius: 6px;
    padding: 5px;
    padding-left: 20px;
  }
  .transfer {
    margin-left: 40px;
    height: 573px;
  }
  //更改穿梭框滚动条样式
  .ivu-transfer-list-content::-webkit-scrollbar {
    width: 5px;
    height: 5px;
    background-color: #2196f3;
  }
  /*定义滚动条轨道 内阴影+圆角*/
  .ivu-transfer-list-content::-webkit-scrollbar-track {
    border-radius: 4px;
    background-color: #ffffff;
  }
  /*定义滑块 内阴影+圆角*/
  .ivu-transfer-list-content::-webkit-scrollbar-thumb {
    border-radius: 4px;
    background-color: #d6d6d6;
  }
  .ivu-transfer-list {
    width: 17vw;
    height: 100%;
  }
}

.treeBox /deep/ .ivu-tree ul {
  font-size: 12px !important;
  &>li{
    max-width: 100%;
    &>.ivu-tree-title{
      display: inline-block;
      max-width: 85%;
      white-space:nowrap;
      overflow:hidden;
      text-overflow:ellipsis;
      vertical-align: middle;
    }
  }
}
.choose-list-header {
  display: flex;
  justify-content: space-between;
  overflow: inherit;
  z-index: 999;
}
.loadingDiv{
  width:100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>
