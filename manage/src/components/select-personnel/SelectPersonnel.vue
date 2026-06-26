<style lang="less" scoped>
#choosePeopleModal {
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
        .ivu-radio-wrapper {
          white-space: normal;
        }
        label {
          width: 8.5em;
          margin: 1em 3.4em 1em 0;

          &:nth-child(4n) {
            margin: 1.5em 0;
          }
        }
      }
    }
    // 选择人员组件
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
<template>
  <div>
    <!-- 选择人员弹框组件 -->
    <Modal
      :mask-closable="false"
      v-model.trim="perPeopleModal"
      width="800"
      id="choosePeopleModal"
      @on-cancel="closeUser"
    >
      <p slot="header" style="color: #2d8cf0">
        <Icon type="checkmark-round"></Icon>
        <span>选择人员</span>
      </p>
      <Row :gutter="24"  v-if="perPeopleModal" >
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
            style="margin: 14px 3%; width: 94%"
            :maxlength="255"
            @on-change="searchUser"
            placeholder="请输入人员名称查询"
            clearable
          />
          <div
            id="userList"
            @scroll="scrollLoadUser"
            v-show="componentType === 'multiple'"
          >
            <template v-for="(dept, i) in deptUserList">
              <Card dis-hover :bordered="false" :key="i" v-if="i == 0">
                <p slot="title" class="textTit">
                  {{ dept.deptName }}({{ dept.multiChecked.length }}/{{
                    oldUser.length
                  }})
                </p>
                <a href="#" slot="extra" v-show="dept.userList.length != 0">
                  <Checkbox
                    v-model.trim="dept.checked"
                    :indeterminate="dept.indeterminate"
                    @on-change="checkAllUser(i)"
                  >
                    全选
                  </Checkbox>
                </a>
                <CheckboxGroup
                  v-model.trim="dept.multiChecked"
                  @on-change="
                    (v) => {
                      change(v, i);
                    }
                  "
                >
                  <Checkbox
                    v-for="user in dept.userList"
                    :key="user.userID"
                    :label="user.userID"
                    :disabled="user.disabled"
                    style="display: inline-flex; align-items: center"
                  >
                    <span
                      style="
                        word-wrap: break-word;
                        width: 8em;
                        margin-left: 0.5em;
                      "
                      >{{ user.userName }}</span
                    >
                  </Checkbox>
                </CheckboxGroup>
                <div
                  v-if="dept.userList.length == 0"
                  style="text-align: center; color: #aaa"
                >
                  该部门无人员
                </div>
                <p
                  v-else
                  v-show="dept.userList.length != oldUser.length"
                  style="text-align: center; color: #aaa"
                >
                  加载更多
                </p>
              </Card>
            </template>
          </div>
          <div
            id="userList"
            @scroll="scrollLoadUser"
            v-show="componentType === 'radio'"
          >
            <template v-for="(dept, i) in deptUserList">
              <Card dis-hover :bordered="false" :key="i" v-if="i == 0">
                <p slot="title">{{ dept.deptName }} ({{ oldUser.length }})</p>
                <RadioGroup
                  v-model.trim="choosePerson"
                  @on-change="
                    (v) => {
                      changeRadio(v, i);
                    }
                  "
                >
                  <Radio
                    v-for="user in dept.userList"
                    :key="user.userID"
                    :label="user.userID"
                    :disabled="user.disabled"
                    style="display: inline-flex; align-items: center"
                  >
                    <span
                      style="
                        word-wrap: break-word;
                        width: 8em;
                        margin-left: 0.5em;
                        white-space: normal;
                      "
                      >{{ user.userName }}</span
                    >
                  </Radio>
                </RadioGroup>
                <div
                  v-if="dept.userList.length == 0"
                  style="text-align: center; color: #aaa"
                >
                  该部门无人员
                </div>
                <p
                  v-else
                  v-show="dept.userList.length != oldUser.length"
                  style="text-align: center; color: #aaa"
                >
                  加载更多
                </p>
              </Card>
            </template>
          </div>
        </Col>
      </Row>
      <div slot="footer">
        <Button type="text" @click="closeUser">关闭</Button>
        <Button type="primary" @click="addUserConfirm">确定</Button>
      </div>
    </Modal>
  </div>
</template>
<script>
export default {
  name: "SelectPersonnel",
  data() {
    return {
      perPeopleModal: false, //控制人员选择框开启关闭
      deptTreeData: [], //选择人员组件的数据
      searchUserVal: "", //人员搜索内容
      deptUserList: [], //记录人员数据
      choosePersonRecord: 0, //当前选中的人员(单选)
      choosePersonRecordData:null, // 当前选中的人员信息(单选)
      choosePersonRecord2: [], //当前选中的人员(多选)
      choosePerson: "", //当前选中的人员
      endSelectData: new Set(), //记录选择的姓名
      endSelectData2: new Set(), //记录选择的userid
      timeout: null, // 加载滚动的刷新率
      data: [], //记录组件人员
      presentData: [], //呈现的总数据
      pageListNum: 68, // 每次加载的数量
      pageNum: 0, // 人员选择当前第几次加载
      oldUser: [], // 当前部门下的源数据
      isComponentType:'',// 是否要清空查询的内容
    };
  },
  props: {
    peopleModal: {
      type: Boolean,
      default: false,
    },
    componentType: {
      type: String,
      default: "radio",
    },
    chooseChance: {
      type: Number,
      default: 0,
    },
    chooseChanceMore: {
      type: Number,
      default: 0,
    },
    attendRecord: {
      type: Array,
      default: () => [],
    },
    checkAllRecord: {
      type: Object,
      default: () => {},
    },
  },
  methods: {
    //初始化部门列表
    initDeptList() {
      let self = this;
      this.$app
        .post("/dept/getList?a=" + Math.random(), {})
        .then((response) => {
          if (response.data.code == 0) {
            let treeData = response.data.data.data;
            self.onLoadId = treeData[0].id;
            self.getUsersByDept([{ id: 0 }], "");
            treeData.unshift(
              { title: "全部人员", selected: true, id: 0 },
              { title: "其他人员", selected: false, id: -1 }
            );
            this.deptTreeData = response.data.data.data;
          }
        });
    },
    // 滚动更新
    scrollLoadUser(e) {
      let ele = e.srcElement ? e.srcElement : e.target;
      //监听滚动到div底部
      if (ele.scrollTop + ele.offsetHeight > ele.scrollHeight - 100) {
        if (this.timeout) {
          clearTimeout(this.timeout);
        }
        this.timeout = setTimeout(() => {
          this.loadUserFun();
        }, 250);
      }
    },
    // 加载人员数据
    loadUserFun() {
      var that = this;
      if (that.deptUserList[0].userList.length < that.oldUser.length) {
        that.pageNum++;
        that.deptUserList[0].userList = that.deptUserList[0].userList.concat(
          that.oldUser.filter(function (item, index) {
            return (
              index > that.pageListNum * (that.pageNum - 1) - 1 &&
              index < that.pageListNum * that.pageNum
            );
          })
        );
      }
    },
    searchUser() {
      this.getUsersByDept(this.data, this.searchUserVal);
    },
    getUsersByDept(data, searchVal) {
      this.data = data;
      if (data.length > 0) {
        if (!(searchVal && searchVal != "")) {
          searchVal = "";
          this.searchUserVal = ""
        }
        this.$app
          .post("/user/getListByDept?a=" + Math.random(), {
            deptID: data[0].id,
            key: searchVal,
            // 是否不查询临时人员
            isNoTemporary: true,
          })
          .then((response) => {
            if (response.data.code == 0) {
              this.presentData = response.data.data[0].userList;
              $.each(response.data.data, (i, deptEn) => {
                deptEn.indeterminate = false;
                deptEn.checked = false;
                deptEn.disabled = false;
                deptEn.isExistList = [];

                let disabledList = deptEn.userList.filter(
                  (item) => item.disabled
                );
                if (disabledList.length == deptEn.userList.length) {
                  deptEn.disabled = true;
                }
                if (this.endSelectData.size > 0) {
                  // console.log(deptEn.userList)
                  $.each(deptEn.userList, (j, userEn) => {
                    if (this.checkUserIsExist(userEn.userID)) {
                      deptEn.isExistList.push(userEn.userID);
                    }
                  });
                }

                deptEn.multiChecked = $.extend([], deptEn.isExistList);
                if (deptEn.isExistList.length == deptEn.userList.length) {
                  deptEn.checked = true;
                  deptEn.disabled = true;
                } else if (deptEn.isExistList.length > 0) {
                  deptEn.indeterminate = true;
                }
              });
              this.deptUserList = response.data.data;
              this.oldUser = response.data.data[0].userList;
              this.deptUserList[0].userList = [];
              this.pageNum = 0;
              // 人员加载
              if (this.timeout) {
                clearTimeout(this.timeout);
              }
              this.timeout = setTimeout(() => {
                this.loadUserFun();
              }, 100);
              // this.loadUserFun()
              ///
            }
          });
        $("#btnSearchUser")
          .off("click")
          .on("click", () => {
            this.getUsersByDept(data, this.searchUserVal);
          });
      }
    },
    closeUser() {
      this.$emit("module-colse");
      this.searchUserVal = ""
      this.getUsersByDept(this.data, this.searchUserVal);
      this.choosePerson = this.choosePersonRecord;
      this.deptUserList[0].multiChecked = this.choosePersonRecord2;
      if(this.checkAllRecord){
      this.deptUserList[0].indeterminate = this.checkAllRecord.indeterminate;
      this.deptUserList[0].checked = this.checkAllRecord.checked;
      }

    },
    checkUserIsExist(userID) {
      let isExist = false;
      this.endSelectData.forEach((item) => {
        if (item == userID) {
          isExist = true;
        }
      });
      return isExist;
    },
    addUserConfirm() {
      if (this.componentType === "radio") {
        this.$emit("radio-end", this.choosePerson, this.deptUserList,this.choosePersonRecordData);
      } else if (this.componentType === "multiple") {
        this.checkAllRecord.checked = this.deptUserList[0].checked;
        this.checkAllRecord.indeterminate = this.deptUserList[0].indeterminate;
        this.$emit(
          "multiple-end",
          this.endSelectData,
          this.endSelectData2,
          this.checkAllRecord
        );
      }
    },
    //全选、反选
    checkAllUser(i) {
      let currDept = this.deptUserList[i];
      if (currDept.checked) {
        currDept.userList.forEach((item) => {
          this.endSelectData.add(item.userID);
          this.endSelectData2.add(item.userName);
        });
        for (let j = 0; j < currDept.userList.length; j++) {
          if (
            currDept.multiChecked.indexOf(currDept.userList[j].userID) == -1
          ) {
            // currDept.multiChecked.push(currDept.userList[j].userID);
          }
        }
        currDept.indeterminate = false;
      } else {
        currDept.userList.forEach((item) => {
          this.endSelectData.delete(item.userID);
          this.endSelectData2.delete(item.userName);
        });
        currDept.isExistList = [];
        currDept.multiChecked = $.extend([], currDept.isExistList);
      }
      // 全选时刷新其他部门的人员
      this.refreshSelectUsers();
    },
    // 选中发起人
    changeRadio(data,i){
      var that=this
      that.choosePersonRecordData=null
      let currDept = that.deptUserList[i];
      currDept.userList.forEach((item) => {
        if(item.userID==data){
          that.choosePersonRecordData=item
        }
      });

    },
    // 选中单个复选框
    change(data, i) {
      //循环每个部门下的相同人员
      let currDept = this.deptUserList[i];
      currDept.userList.forEach((item) => {
        this.endSelectData.delete(item.userID);
      });
      this.endSelectData2 = new Set();
      data.forEach((item) => {
        this.endSelectData.add(item);
        this.presentData.map((item1) => {
          if (item1.userID === item) {
            this.endSelectData2.add(item1.userName);
          }
        });
      });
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
    refreshSelectUsers() {
      $.each(this.deptUserList, (i, deptEn) => {
        deptEn.indeterminate = false;
        deptEn.checked = false;
        deptEn.isExistList = [];

        if (this.endSelectData.size > 0) {
          $.each(deptEn.userList, (j, userEn) => {
            if (this.checkUserIsExist(userEn.userID)) {
              deptEn.isExistList.push(userEn.userID);
            }
          });
        }

        deptEn.multiChecked = $.extend([], deptEn.isExistList);

        if (deptEn.isExistList.length == deptEn.userList.length) {
          deptEn.checked = true;
        } else if (deptEn.isExistList.length > 0) {
          deptEn.indeterminate = true;
        }
      });
    },
  },
  watch: {
    peopleModal: function (val) {
      if (this.componentType != this.isComponentType) {
        this.searchUserVal = ''
        this.searchUser()
        this.isComponentType = this.componentType
      }
      this.perPeopleModal = val;
      if (this.attendRecord.length === this.deptUserList[0].userList.length) {
        this.deptUserList[0].indeterminate = false;
        this.deptUserList[0].checked = true;
      } else if(this.attendRecord.length>0){
        this.deptUserList[0].indeterminate = true;
        this.deptUserList[0].checked = false;
      }
    },
    chooseChance: function (val) {
      this.choosePersonRecord = val == "undefined" ||  val == ""? 0 : Number(val);
    },
    chooseChanceMore: function (val) {
      this.choosePerson = val == "undefined" ||  val == "" ? 0 : Number(val);
    },
    attendRecord: function (val) {
      this.choosePersonRecord2 = val == "undefined" ? 0 : val;
      this.deptUserList[0].multiChecked = val == "undefined" ? 0 : val;
      if (!this.endSelectData.length) {
        this.presentData.forEach((item)=>{
          if (this.deptUserList[0].multiChecked.indexOf(item.userID)!=-1) {
            this.endSelectData2.add(item.userName)
            this.endSelectData.add(item.userID)
          }
        })
      }
    },
  },
  mounted() {
    this.initDeptList();
  },
};
</script>
<style scoped>
 /* 标题超出覆盖checkbox*/
.textTit{
  width: 88%;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
</style>
