<template>
  <div>
    <!--选择人员弹框-->
    <div id="listBoxShow">
      <h4 class="listHeader">
        <Row>
          <Col span="12">
            <Icon type="arrow-move"></Icon>
            <span>用户列表</span>
          </Col>
          <Col span="12" style="text-align: right" v-if="isShowFootBtn">
            <Tooltip content="添加参会人员" placement="bottom">
              <Button
                type="primary"
                shape="circle"
                size="small"
                icon="plus-round"
                @click="addUserBtn"
              ></Button>
            </Tooltip>
            <Tooltip
              content="导入参会人员"
              placement="bottom"
              v-if="location == 'control'"
            >
              <Button
                type="warning"
                shape="circle"
                size="small"
                icon="archive"
                @click="importUserBtn"
              ></Button>
            </Tooltip>
            <Tooltip content="自动入座" placement="bottom">
              <Button
                type="success"
                shape="circle"
                size="small"
                icon="log-in"
                @click="autoSeatBtn"
              ></Button>
            </Tooltip>
          </Col>
        </Row>
      </h4>

      <div class="listMain">
        <Input
          v-model.trim="searchTxt"
          @on-change="searchUser"
          placeholder="请输入人名查询"
          clearable
          size="small"
        />
        <div class="userList" @scroll="scrollLoadUser">
          <div v-if="nowList.length > 0">
            <CheckboxGroup
              v-model.trim="multiChecked"
              @on-change="changeUserFun"
            >
              <template v-for="user in nowList">
                <Checkbox
                  :key="user.userID"
                  :label="user.userID"
                  :disabled="user.disabled"
                  :keyVal="user.nodeID"
                  :user="user.userID"
                  :class="
                    user.nodeID != 0 ||
                    user.personLayout.pointX != 0 ||
                    user.personLayout.pointY != 0 || 
                    user.userStatus != userStatusEnums.normal.value
                      ? 'noDrag'
                      : ''
                  "
                >
                  <div @click="posUserFun(user)">
                    <span>
                      <span class="uname">{{ user.userName + setUserLevelText(user.encryptLevel) | ellipsis }}</span>
                      <Tooltip
                        v-if="user.nodeID != 0"
                        content="已绑定座位"
                        placement="top"
                      >
                        <Icon type="locked" size="14"></Icon>
                      </Tooltip>
                    </span>
                  </div>

                  <Dropdown style="line-height: inherit">
                    <a href="javascript:void(0)">
                      <Icon type="ios-information-outline" size="18"></Icon>
                    </a>
                    <Dropdown-menu slot="list">
                      <Dropdown-item
                        ><a
                          href="javascript:void(0)"
                          @click="editUserFun(user)"
                          style="color: #666;text-align: center;"
                          >查看详情</a
                        ></Dropdown-item
                      >
                      <Dropdown-item>
                        <a
                          href="javascript:void(0)"
                          v-if="
                            user.personLayout.pointX != 0 ||
                            user.personLayout.pointY != 0 ||
                            (user.personLayout.pointX == 0 &&
                              user.personLayout.pointY == 0 &&
                              user.nodeID != 0)
                          "
                          style="color: #666;text-align: center;"
                          @click="toPosUserFun(user)"
                          >当前定位</a
                        >
                        <a href="javascript:void(0)" v-else style="color: #ccc;text-align: center;"
                          >当前定位</a
                        >
                      </Dropdown-item>
                    </Dropdown-menu>
                  </Dropdown>
                </Checkbox>
              </template>
            </CheckboxGroup>
          </div>

          <div class="noUser" v-else>
            <Icon type="person-stalker"></Icon>
            <!-- <span>{{ searchTxt != "" ? "查无此人" : "当前会议无用户" }}</span> -->
            <span>{{ searchTxt != "" ? "查无此人" : leastUnit !== "topic"?"当前会议无用户":"当前议题无用户" }}</span>
            <Button
              v-if="searchTxt == '' && isShowFootBtn"
              type="primary"
              shape="circle"
              icon="plus-round"
              @click="addUserBtn"
              >添加人员</Button
            >
          </div>
          <p
            v-show="nowList.length != oldUser.length"
            style="text-align: center; color: #aaa"
          >
            加载更多
          </p>
        </div>
      </div>

      <div class="listFooter">
        <Row>
          <Col span="12">
            <Checkbox
              v-model.trim="checkAll"
              :indeterminate="indeterminate"
              @on-change="checkAllUser"
              :disabled="nowList.length == 0"
              >全选</Checkbox
            >
            <Poptip
              confirm
              title="是否删除所选人员？"
              @on-ok="delUserFun"
              @on-cancel="cancelDel"
              placement="top"
            >
              <Button
                type="error"
                icon="trash-a"
                shape="circle"
                size="small"
                :disabled="multiChecked.length == 0"
              ></Button>
            </Poptip>
          </Col>
          <Col span="12" style="text-align: right">
            <Tooltip content="显示所有或未排座人员" placement="top">
              <i-switch
                size="large"
                v-model="userNodeStatus"
                @on-change="userNodeStatusFun"
                v-show="searchTxt == ''"
              >
                <span slot="open">所有</span>
                <span slot="close">未排</span>
              </i-switch>
            </Tooltip>
          </Col>
        </Row>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  props: {
    // 当前操作模式:0所有,1用户,2终端
    layoutMode: {
      type: String,
      default: "0",
    },
    // 所对应的页面类型 control || navigation
    location: {
      default: {},
    },
    // 会议最小单位
    leastUnit:{
      type: String,
      default: "meeting",
    },
    // 是否显示添加人员等按钮
    isShowFootBtn: {
      type: Boolean,
      default: false,
    },
  },
  computed: {
    personList() {
      return this.$store.state.app.ControlCenter
        ? this.$store.state.app.ControlCenter.persons || []
        : [];
    },
    setUserLevelText(){
      return val =>{
        var encryptLevel = val;
        var encryptLevelName=''
        this.$store.commit("judgeMeetLevelUser", {vm:this,encryptLevel:encryptLevel,callback:(name)=>{
          encryptLevelName=name
        }} );

        return encryptLevelName? " (" + encryptLevelName + ")" : "";
      }
    },
  },
  data() {
    return {
      // 定位
      boxPos: {},
      // 所有参会用户
      userList: [],
      // 搜索文本
      searchTxt: "",
      // 当前用户列表
      nowList: [],
      // 选中用户
      multiChecked: [],
      // 是否全选
      checkAll: false,
      // 选择了，但未全选
      indeterminate: false,
      // 是否显示所有用户
      userNodeStatus: true,
      // 临时拖动用户ID
      moveUserId: 0,

      // 当前第几次加载
      pageNum: 0,
      // 每次加载的数量
      pageListNum: 100,
      // 加载滚动的刷新率
      timeout: null,
      // 源数据
      oldUser: [],
      // 人员状态
      userStatusEnums:{}, 
    };
  },
  watch: {
    // 父级参会用户变化
    personList: {
      deep: false,
      handler() {
        this.userList = this.personList;
        this.reloadUserFun(this.userList);
        this.initList();
      },
    },
    // 当前用户列表变更
    nowList: {
      deep: false,
      handler() {
        // 人员变更时,清除当前选中状态
        this.multiChecked = [];
        this.checkAll = false;
        this.indeterminate = false;
        // 更新事件绑定等
        this.initList();
      },
    },
    // 切换操作模式
    layoutMode: {
      deep: false,
      handler() {
        this.initList();
      },
    },
  },
  mounted() {
    this.initFun();
    this.userList = this.personList;
    this.reloadUserFun(this.userList);
  },
  methods: {
    // 人数过多，分流显示
    reloadUserFun(data) {
      this.oldUser = data;
      this.nowList = [];
      this.pageNum = 0;
      // 人员加载
      this.loadUserFun();
    },
    //初始化
    initFun() {
      var that = this;
      // 用户外框拖动
      try {
        $("#listBoxShow").draggable("destroy");
      } catch (e) {}

      // 获取之前的定位
      var posT = JSON.parse(sessionStorage.getItem("controlUserBoxPos")) || {
        x: 0,
        y: 0,
      };
      this.boxPos = posT;
      if(this.boxPos.top<-63){
        this.boxPos.top=-63
      }
      $("#listBoxShow")
        .css({ left: this.boxPos.left, top: this.boxPos.top })
        .draggable({
          // 拖住鼠标
          cursor: "move",
          // 可拖动的DOM区域
          handle: ".listHeader",
          // 限制范围
          containment: ".single-page",
          // 停止移动
          stop: function (event, ui) {
            // 本地保存移动后的位置
            let _data = JSON.stringify({
              left: ui.position.left,
              top: ui.position.top,
            });
            sessionStorage.setItem("controlUserBoxPos", _data);
          },
        });
    },

    // 初始化功能按钮
    // 添加用户
    addUserBtn() {
      this.$emit("addUser");
    },
    // 导入用户
    importUserBtn() {
      this.$emit("importUser");
    },
    // 自动排座
    autoSeatBtn() {
      this.$emit("autoSeat");
    },

    //初始化用户列表
    initList() {
      var that = this;

      // 人员列表绑定拖动
      try {
        $("#listBoxShow .userList label").draggable("destroy");
      } catch (e) {}
      try {
        $("#listBoxShow .userList").droppable("destroy");
      } catch (e) {}

      setTimeout(function () {
        // 拖动参会人员
        $("#listBoxShow .userList label").draggable({
          // 拖住鼠标
          cursor: "move",
          // 鼠标偏移量，根据DOM宽的一半来
          cursorAt: { left: 30, top: 30 },
          // 限制拖动范围
          containment: "#divLayoutMain",
          // 移动一定值后算移动
          distance: 5,
          // 拖动超出不滚动
          scroll: false,
          // 拖动的对象置顶
          stack: "#listBoxShow .userList label",
          // 排除指定DOM
          cancel: ".noDrag",
          // 拖动层级
          zIndex: 200,
          start: function (event, ui) {
            // 非只操作终端时
            if (that.layoutMode != "2") {
              $("#listBoxShow .userList label.ui-draggable-dragging span")
                .eq(0)
                .addClass("layoutUser")
                .html("");
              $(this).addClass("oldDrag");

              dmControl.tempData.moveUser = $(this).attr("user");

              that.moveUserId = $(this).attr("user");
              var mPerson = dmControl.getPersonData(that.moveUserId);

              $(".tempUser").attr({
                keyval: mPerson.nodeID,
                user: mPerson.userID,
              });
              $(".tempUser .uimg").addClass(mPerson.personLayout.style);
              $(".tempUser .uname").html(mPerson.userName);
            }
          },
          drag: function (event, ui) {},
          stop: function (event, ui) {
            $(this).removeClass("oldDrag");
            if (that.moveUserId != 0) {
              that.$emit("dragDrop", {
                userId: that.moveUserId,
                x: ui.offset.left,
                y: ui.offset.top,
              });
              that.moveUserId = 0;
            }
          },
          helper: function (event) {
            // 非只操作终端时
            if (that.layoutMode != "2") {
              let htmlStr = `<div data-type="user" keyval="" user="" class="tempUser">
                                <div class="uimg"></div>
                                <div class="uname"></div>
                              </div>`;
              return $(htmlStr);
            } else {
              return $(
                "<div style='width:10em;text-align:center;background:rgba(0,0,0,0.5); color:#fff;border-radius:5px;'>当前模式不可拖动</div>"
              );
            }
          },
        });

        // 拖动后，放在框内时视为无效操作
        $("#listBoxShow .userList").droppable({
          drop: function (event, ui) {
            // 确认被放下的是框内的用户
            if (that.moveUserId != 0) {
              that.moveUserId = 0;
              dmControl.tempData.moveUser = 0;
            }
          },
        });
      }, 350);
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
    async loadUserFun() {
      var that = this;
      if (that.nowList.length < that.oldUser.length) {
        that.pageNum++;
        let nowList = JSON.parse(JSON.stringify(that.nowList));
        nowList = nowList.concat(
          that.oldUser.filter(function (item, index) {
            return (
              index > that.pageListNum * (that.pageNum - 1) - 1 &&
              index < that.pageListNum * that.pageNum
            );
          })
        );
        let userIds = [];
        nowList.map((item)=>{
          if (item.userName.split("(").length == 1) {
            userIds.push(item.userID);
          }
        })

        if (userIds.length > 0) {
          await new Promise((resolve) => {
            this.$misc.getUserListLevel(this, userIds, (res) => {
              res.data.map((list)=>{
                nowList.map((item)=>{
                  if (list.id == item.userID) {
                    item.encryptLevel = list.encryptLevel;
                  }
                })
              })
              resolve(); // 回调完成时手动触发resolve
            });
          });
        }
        that.nowList = nowList;
      }
    },
    // 搜索用户
    searchUser() {
      var that = this;
      var userT = [];
      that.data = that.userList;
      if (that.data.length > 0) {
        if (that.searchTxt != "") {
          userT = that.userList;
        }

        that.indeterminate = false;
        that.checkAll = false;
        userT = [];

        this.multiChecked = [];
        $.each(that.data, (i, user) => {
          if (user.userName.indexOf(that.searchTxt) >= 0) {
            userT.push(user);
          }
        });
      }
      this.reloadUserFun(userT);
      // 筛选状态显示所有
      this.userNodeStatus = true;
    },
    // 搜索用户
    noSearchUser() {
      this.searchTxt = "";
      // 筛选状态显示所有
      this.userNodeStatus = true;
    },
    //全选、反选
    checkAllUser() {
      let currDept = this.nowList;
      if (this.checkAll) {
        for (let j = 0; j < currDept.length; j++) {
          if (this.multiChecked.indexOf(currDept[j].userID) == -1) {
            this.multiChecked.push(currDept[j].userID);
          }
        }
        this.indeterminate = false;
      } else {
        this.multiChecked = [];
      }
    },
    // 选中单个复选框
    changeUserFun(data) {
      if (data.length === this.nowList.length) {
        this.indeterminate = false;
        this.checkAll = true;
      } else if (data.length > 0) {
        this.indeterminate = true;
        this.checkAll = false;
      } else {
        this.indeterminate = false;
        this.checkAll = false;
      }
    },
    // 显示所有还是未排用户
    userNodeStatusFun(val) {
      var userT = [];
      this.checkAll = false;
      this.indeterminate = false;
      this.multiChecked = [];
      if (this.userNodeStatus) {
        userT = this.userList;
      } else {
        userT = [];
        for (let i = 0; i < this.userList.length; i++) {
          if (this.userList[i].nodeID == 0) {
            userT.push(this.userList[i]);
          }
        }
      }
      this.reloadUserFun(userT);
    },
    // 当前定位
    posUserFun(user, scroll) {
      this.$emit("userPos", user.userID, scroll);
    },
    // 移动到用户所在位置
    toPosUserFun(user) {
      this.posUserFun(user, true);
    },
    // 编辑用户
    editUserFun(user) {
      let _data = {
        pkid: user.nodeID,
        nodeRelId: user.nodeRelId,
        userID: user.userID,
        // 类型：用户
        eleType: 3,
      };
      this.$emit("editUser", _data);
    },
    // 删除参会用户
    delUserFun() {
      let userArr = Array.from(new Set(this.multiChecked));
      this.$emit("delUser", userArr);
      // 筛选状态显示所有
      this.userNodeStatus = true;
      // 删除人员之后清空搜索内容
      this.searchTxt = "";
    },
    cancelDel(){
      this.multiChecked = []
      this.checkAll = false
    }
  },
  filters: {
    // 限制超过字数...
    ellipsis(value) {
      if (!value) return "";
      if (value.length > 8) {
        return value.slice(0, 8) + "...";
      }
      return value;
    },
  },
  created() {
    this.userStatusEnums = JSON.parse(sessionStorage.getItem('emums')).userStatusEnums;
  },
};
</script>

<style lang="less">
#listBoxShow {
  width: 220px;
  position: absolute;
  left: 100px;
  top: 10px;
  z-index: 110;
  border: 1px solid #dddee1;
  background: #fff;
  border-radius: 5px;

  &:hover {
    border-color: #eee;
    box-shadow: 0 1px 6px rgba(0, 0, 0, 0.2);
  }
  .listHeader {
    height: 44px;
    line-height: 44px;
    padding: 0 12px;
    color: #2d8cf0;
  }
  .ivu-tooltip-inner {
    font-weight: 100;
  }
  .listMain {
    width: 196px;
    box-sizing: border-box;
    border: 1px #dddee1 solid;
    overflow-y: auto;
    margin: 0 12px;
    padding: 12px 0;
    .ivu-input-type {
      margin: 0 12px 5px;
      width: auto;
      display: block;
    }

    .userList {
      height: 400px;
      overflow: hidden;
      overflow-y: auto;
      padding: 0 12px;

      label {
        width: 100%;
        height: 40px;
        line-height: 40px;
        border-bottom: 1px #eee solid;
        display: -webkit-box;
        -webkit-box-align: center;
        display: box;
        box-align: center;
        .ivu-checkbox {
          display: block;
          margin-right: 5px;
        }
        & > div {
          box-flex: 1;
          -webkit-box-flex: 1;
        }
        .ivu-dropdown-item{
          width:100%;
          height: 30px;
          line-height: 30px;
          // @cs:这里居中展示
          // text-indent: 1em;
          padding:0;
          display: block;
        }
        .ivu-dropdown-item a {
          display: block;
          width: 100%;
          height: 100%;
        }
        &.ui-draggable-dragging {
          width: 60px;
          height: 75px;
          cursor: pointer;
          border: none;
          & > span:first-child {
            display: block;
            margin: 5px auto 0 auto;
            background-size: contain !important;
          }
          & > span:last-child {
            height: auto;
            line-height: 1.5;
            display: block;
            padding: 3px 0;
            border-radius: 10px;
            text-align: center;
            font-size: 12px;
            color: #fff;
            background-color: rgba(0, 0, 0, 0.5);
          }
        }
        &.oldDrag {
          span {
            opacity: 0.5;
          }
        }
      }

      &::-webkit-scrollbar-track {
        background: #eee;
        border-radius: 3px;
      }

      &::-webkit-scrollbar {
        width: 3px;
        height: 3px;
        border-radius: 3px;
      }

      &::-webkit-scrollbar-thumb {
        background: #ccc;
        border-radius: 3px;
      }

      .noDrag {
        span.uname {
          opacity: 0.5;
        }
      }

      .noUser {
        width: 100%;
        line-height: 5rem;
        text-align: center;
        color: #ccc;
      }
    }
  }
  .listFooter {
    padding: 12px;
    height: 48px;
  }

  .ivu-btn-small {
    line-height: 1;
  }
}
</style>
