<template>
  <div :style="css">

    <Tag v-for="item in userNames" :key="item.id" :name="item.name" closable @on-close="handleClose2(item.id)">{{ item.name }}</Tag>
    <Button icon="ios-plus-empty" type="dashed" size="small" @click="openChooseModal">选择人员</Button>

    <!--选择人员弹框-->
    <Modal :mask-closable="false" v-model.trim="choosePeopleModal" width="800" id="choosePeopleModal" @on-cancel="closeModal">
      <p slot="header" style="color:#2d8cf0;">
        <Icon type="checkmark-round"></Icon>
        <span>选择人员</span>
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
          <Input v-model.trim="searchUserVal" style="margin:14px 3%;width:94%;" :maxlength="255" @on-change="searchUser"
                 placeholder="请输入人员名称查询"  clearable />
          <div id="userList" @scroll="scrollLoadUser">

            <template v-for="(dept, i) in deptUserList">
              <Card dis-hover :bordered="false" :key="i" v-if="i==0">
                <p
                  slot="title" class="textTit"
                >{{dept.deptName}}({{dept.multiChecked.length}}/{{oldUser.length}})</p>
                <a href="#" slot="extra" v-show="dept.userList.length != 0">
                  <Checkbox
                    v-model.trim="dept.checked"
                    :indeterminate="dept.indeterminate"
                    @on-change="checkAllUser(i)">
                    全选
                  </Checkbox>
                </a>
                <CheckboxGroup v-model.trim="dept.multiChecked"  @on-change="v=>{ change(v, i) }">
                  <Checkbox
                    v-for="(user) in dept.userList"
                    :key="user.userID"
                    :label="user.userID"
                    :disabled="user.disabled"
                    style="display: inline-flex;align-items: center;"
                  >
                    <span style="word-wrap:break-word;width:8em;margin-left:.5em;">{{user.userName}}</span>
                  </Checkbox>
                </CheckboxGroup>
                <div v-if="dept.userList.length == 0" style="text-align: center; color: #aaa;">该部门无人员</div>
                <p v-else v-show="dept.userList.length!=oldUser.length" style="text-align: center; color: #aaa;">加载更多</p>
              </Card>
            </template>
          </div>
        </Col>
      </Row>
      <div slot="footer">
        <Button type="text" @click="closeModal">关闭</Button>
        <Button type="primary" @click="saveTopicUsers(true)">确定</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
  export default {
    data() {
      return {
        anchorS:[],//第一次打开获取回显值字段（人员选择框）
        userNames:[],//回显名字
        userData:[],//所有人员的信息
        data:[],
        deptTreeData: [],
        searchUserVal: "",
        deptUserList: [],
        endSelectData: new Set(),
        choosePeopleModal: false,
        Ndbclick:true,//是否禁止多次保存
        // 人员选择当前第几次加载
        pageNum:0,
        // 每次加载的数量
        pageListNum:68,
        // 加载滚动的刷新率
        timeout:null,
        // 当前部门下的源数据
        oldUser:[]
      }
    },
    props: {

      topicId: {
        type: Number,
        default: 0
      },
      checkedUsers: {
        type: Array,
        default: () => []
      },
      userTotal: {
        type: Array,
        default: () => []
      },
      // 指定查询人员id集合数据
      userIdList:{
        type: Array,
        default: () => []
      },
      // 按钮内容
      placeholder: {
        type: String,
        default: ""
      },
      css: {
        type: String,
        default: ""
      }
    },
    watch: {
      checkedUsers(nV,oV){
        this.upShoeName(this.checkedUsers)
        // if(this.Ndbclick){
          this.$emit("ok",this.checkedUsers);
        // }
      }
    },
    methods: {
      // 处理显示的选中人员数据
      upShoeName(Arry){
        this.userNames=[]
        let that=this
        let newChecked=[]
        this.userData.forEach(obj =>{
          Arry.forEach(item =>{
            if(obj.userID==item){
              newChecked.push(obj.userID)
              that.userNames.push({name:obj.userName,id:obj.userID})
            }
          })
        })
      },
      // 点击人员删除
      handleClose2(id){
        this.$emit('handleClose2',id)
        this.upShoeName(Array.from(this.checkedUsers))
        // this.checkedUsers=this.checkedUsers.filter((item) =>item!=id)
      },
      openChooseModal(){
        this.endSelectData = new Set(this.checkedUsers);
        // 点击时刷新其他部门的人员
        this.refreshSelectUsers();
        this.initDeptList();
        this.getUsersByDept([{id: 0}], '');
        this.choosePeopleModal = true;
      },
      closeModal(){
        this.choosePeopleModal = false;
        this.searchUserVal = ''
      },
      //初始化部门列表
      initDeptList () {
        // return
        this.$app.post('/dept/getList?a=' + Math.random(), {}).then(response => {
          if (response.data.code == 0) {
            let treeData = response.data.data.data;
            treeData.unshift({title: '全部人员', selected: true, id: 0},{title: '其他人员', selected: false, id: -1});
            this.deptTreeData = response.data.data.data;
          } else {
          }
        });
      },
      searchUser() {
        this.getUsersByDept(this.data, this.searchUserVal);
      },
      getUsersByDept(data, searchVal) {
        this.data = data;
        var that=this
        if (data.length > 0) {
          if (!(searchVal && searchVal != '')) {
            searchVal = '';
            this.searchUserVal = ""
          }
          this.$app
            .post('/user/getTopicUserListByDept?a=' + Math.random(), {
              deptID: data[0].id,
              key: this.searchUserVal,
              // 指定查询人员id集合数据
              userIds:this.userIdList,
              topicId: this.topicId
            })
            .then(response => {

              if (response.data.code == 0) {
                if(data[0].id==0){
                  this.userData=response.data.data[0].userList
                  this.upShoeName(this.checkedUsers)
                }
                $.each(response.data.data, (i, deptEn) => {
                  deptEn.indeterminate = false;
                  deptEn.checked = false;
                  deptEn.isExistList = [];

                  if(this.endSelectData.size > 0){
                    $.each(deptEn.userList, (j, userEn) => {
                      if (this.checkUserIsExist(userEn.userID)) {
                        deptEn.isExistList.push(userEn.userID);
                      }
                    });
                  }
                  deptEn.multiChecked = $.extend([], deptEn.isExistList);

                  if (deptEn.isExistList.length == deptEn.userList.length) {
                    deptEn.checked = true;
                  }else if(deptEn.isExistList.length > 0){
                    deptEn.indeterminate = true;
                  }
                });

                this.deptUserList = response.data.data;
                if(this.checkedUsers.length>0&&this.deptUserList[0].multiChecked.length==0){
                  that.anchorS=this.checkedUsers.map(x =>x)
                  this.deptUserList[0].multiChecked=that.anchorS
                }
                this.oldUser=response.data.data[0].userList;
                this.deptUserList[0].userList=[];

                this.pageNum=0;
                // 人员加载
                this.loadUserFun()
              }
            });
        }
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
          }, 250);
        }
      },
      // 加载人员数据
      loadUserFun(){
        var that=this;
        if(that.deptUserList[0].userList.length<that.oldUser.length){
          that.pageNum++
          that.deptUserList[0].userList=that.deptUserList[0].userList.concat(that.oldUser.filter(function(item,index){
            return index>that.pageListNum*(that.pageNum-1)-1 && index<that.pageListNum*that.pageNum;
          }));
        }
      },
      //全选、反选
      checkAllUser(i) {
        let currDept = this.deptUserList[i];
        if (currDept.checked) {
          currDept.userList.forEach(item => {
            this.endSelectData.add(item.userID);
          })
          for (let j = 0; j < currDept.userList.length; j++) {
            if (currDept.multiChecked.indexOf(currDept.userList[j].userID) == -1) {
              currDept.multiChecked.push(currDept.userList[j].userID);
            }
          }
          currDept.indeterminate = false;
        } else {
          currDept.userList.forEach(item => {
            this.endSelectData.delete(item.userID);
          })
          currDept.isExistList = [];
          currDept.multiChecked = $.extend([], currDept.isExistList);

        }
        // 全选时刷新其他部门的人员
        this.refreshSelectUsers();

      },
      // 选中单个复选框
      change (data, i) {
        //循环每个部门下的相同人员
          let currDept = this.deptUserList[i];
          currDept.userList.forEach(item => {
            this.endSelectData.delete(item.userID);
          })
          data.forEach(item => {
            this.endSelectData.add(item);
          })

          if (data.length == currDept.userList.length) {
            currDept.indeterminate = false;
            currDept.checked = true;
          } else if (data.length > 0) {
            currDept.indeterminate = true;
            currDept.checked = false;
          } else {
            currDept.indeterminate = false;
            currDept.checked = false;
          }
        // 点击时刷新其他部门的人员
        this.refreshSelectUsers();
      },
      // 刷新选择人员
      refreshSelectUsers(){
        $.each(this.deptUserList, (i, deptEn) => {
          deptEn.indeterminate = false;
          deptEn.checked = false;
          deptEn.isExistList = [];

          if(this.endSelectData.size > 0){
            $.each(deptEn.userList, (j, userEn) => {
              if (this.checkUserIsExist(userEn.userID)) {
                deptEn.isExistList.push(userEn.userID);
              }
            });
          }

          deptEn.multiChecked = $.extend([], deptEn.isExistList);

          if (deptEn.isExistList.length == deptEn.userList.length) {
            deptEn.checked = true;
          }else if(deptEn.isExistList.length > 0){
            deptEn.indeterminate = true;
          }
        });
      },

      checkUserIsExist (userID) {
        let isExist = false;
        this.endSelectData.forEach(item => {
          if(item == userID){
            isExist = true;
          }
        })
        return isExist;
      },
      saveTopicUsers(fang) {
        this.upShoeName(Array.from(this.endSelectData))
        this.$emit("ok", Array.from(this.endSelectData), fang);
        // this.Ndbclick=false
        // setTimeout(()=>{
        //   this.Ndbclick=true
        // },500)
        this.choosePeopleModal = false;
      },
    },
    created(){
      this.initDeptList();
      this.getUsersByDept([{id: 0}], '');
    }

  }
</script>

<style lang="less">
  #choosePeopleModal {
     .textTit{
    width: 88%;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
  }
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
</style>
