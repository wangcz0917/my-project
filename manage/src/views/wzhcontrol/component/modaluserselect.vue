<template>
  <div>
    <Modal
      :mask-closable="false"
      v-model.trim="choosePeopleModal"
      width="800"
      id="choosePeopleModal"
      @on-cancel="closeModal"
    >
      <p slot="header" style="color: #2d8cf0">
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
            style="margin: 14px 3%; width: 94%"
            :maxlength="255"
            @on-change="searchUser"
            placeholder="请输入人员名称查询"
            clearable
          />
          <div id="userList" @scroll="scrollLoadUser">
            <template v-for="(dept, i) in deptUserList">
              <Card dis-hover :bordered="false" :key="i" v-if="i == 0">
                <p slot="title" class="textTit">
                  {{ dept.deptName }} ({{ dept.multiChecked.length }}/{{
                    oldUser.length
                  }})
                </p>
                <a href="#" slot="extra" v-if="dept.userList.length != 0">
                  <Checkbox
                    v-model.trim="dept.checked"
                    :indeterminate="dept.indeterminate"
                    :disabled="dept.disabled"
                    @on-change="checkAllUser(i)"
                    >全选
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
        </Col>
      </Row>
      <div slot="footer">
        <Button type="text" @click="closeModal">关闭</Button>

        <Button type="primary" @click="saveTopicUsers" :loading="loading">确定</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
export default {
  // 框-选择人员
  name: "modaluserselect",
  props: {
    addUserModal: {
      type: Boolean,
      default: false,
    },
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data() {
    return {
      // 弹框状态
      choosePeopleModal: false,
      // 所选部门
      data: [],
      // 部门树结构
      deptTreeData: [],
      // 添加人员的搜索人员值
      searchUserVal: "",
      // 部门人员集合
      deptUserList: null,

      // 人员选择当前第几次加载
      pageNum: 0,
      // 每次加载的数量
      pageListNum: 68,
      // 加载滚动的刷新率
      timeout: null,
      // 当前部门下的源数据
      oldUser: [],
      // 提交中
      loading: false,
    };
  },
  mounted() {
    // 获取部门树
    this.initDeptList();
  },
  methods: {
    // 显示弹框
    addUserOpen() {
      this.choosePeopleModal = true;
      // 刷新部门树型结构
      this.initDeptList();
      this.getUsersByDept([{ id: 0 }], "");
    },
    // 全选、反选
    checkAllUser(i) {
      let currDept = this.deptUserList[i];

      if (currDept.checked) {
        for (let j = 0; j < currDept.userList.length; j++) {
          if (
            !currDept.userList[j].disabled &&
            currDept.multiChecked.indexOf(currDept.userList[j].userID) == -1
          ) {
            currDept.multiChecked.push(currDept.userList[j].userID);
          }
        }
        currDept.indeterminate = false;
      } else {
        currDept.multiChecked = $.extend([], currDept.isExistList);

        if (currDept.isExistList.length > 0) {
          currDept.indeterminate = true;
        } else {
          currDept.indeterminate = false;
        }
      }
    },
    // 选中单个复选框
    change(data, i) {
      let currDept = this.deptUserList[i];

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
    },
    // 关闭弹窗
     closeModal(){
        this.choosePeopleModal = false;
        this.searchUserVal = ''
      },
    // 添加人员搜索
    searchUser() {
      this.getUsersByDept(this.data, this.searchUserVal);
    },
    // 根据部门ID获取人员集合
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
            meetingId: dmControl.meetingID,
          })
          .then((response) => {
            if (response.data.code == 0) {
              $.each(response.data.data, (i, deptEn) => {
                console.log(deptEn)
                deptEn.indeterminate = false;
                deptEn.checked = false;
                deptEn.disabled = false;
                deptEn.isExistList = [];

                $.each(deptEn.userList, (j, userEn) => {
                  if (this.checkUserIsExist(userEn.userID)) {
                    userEn.disabled = true;
                    deptEn.isExistList.push(userEn.userID);
                  }
                });

                let disabledList = deptEn.userList.filter(
                  (item) => item.disabled
                );
                if (disabledList.length == deptEn.userList.length) {
                  deptEn.disabled = true;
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
              this.loadUserFun();
              //console.log(JSON.stringify(this.deptUserList))
            } else {
              //console.log(response.data.msg);
            }
          });
        $("#btnSearchUser")
          .off("click")
          .on("click", () => {
            this.getUsersByDept(data, this.searchUserVal);
          });
      }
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
    // 人员验证是否存在
    checkUserIsExist(userID) {
      let isExist = false;
      let user = dmControl.getPersonData(userID);
      if (user) {
        isExist = true;
      }

      return isExist;
    },
    // 添加与会人员
    saveTopicUsers() {
      let addUserIDs = [];
      $("#userList")
        .find(":checked[disabled!=disabled]")
        .each((i, item) => {
          if ($(item).val() && $(item).val() > 0) {
            addUserIDs.push(parseInt($(item).val()));
          }
        });

      if (addUserIDs.length > 0) {
        // 添加人员并返回对应人员的数据
        this.loading = true;
        this.$app
          .post("/layout/addUserLayout?a=" + Math.random(), {
            meetingId: dmControl.meetingID,
            topicId: dmControl.topicID,
            userIds: addUserIDs,
            roomNo: this.getMeetingRoomNo,
          })
          .then((response) => {
            if (response.data.code == 0) {
              this.choosePeopleModal = false;
              this.$Message.info("人员已添加");
              this.$emit("addSelectUser", response.data.data);
            } else {
              dmControl.message(response.data.msg, response.data.code);
            }
            this.loading = false;
          });
      } else {
        this.$Message.info("请添加人员");
      }
    },
    // 初始化部门列表
    initDeptList() {
      this.$app
        .post("/dept/getList?a=" + Math.random(), {})
        .then((response) => {
          if (response.data.code == 0) {
            let treeData = response.data.data.data;
            if (!treeData) {
              treeData = [];
            }
            treeData.unshift(
              { title: "全部人员", selected: true, id: 0 },
              { title: "其他人员", selected: false, id: -1 }
            );
            this.deptTreeData = response.data.data.data;
          } else {
          }
        });
    },
  },
  watch: {
    // 父级激活
    addUserModal: {
      deep: false,
      handler() {
        this.addUserOpen();
      },
    },
  },
};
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
