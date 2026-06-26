<template>
  <div>
    <Modal
      :mask-closable="false"
      v-model.trim="userInfoModalStatus"
      id="userInfoModal"
      width="430"
      class-name="vertical-center-modal"
    >
      <Tabs type="card">
        <TabPane label="人员信息" id="userInfoPane">
          <Form
            :model="newUserInfo"
            :label-width="85"
            v-show="addNewUser"
            :rules="userInfoValidate"
            ref="userInfo-form"
          >
            <FormItem label="人员名称：" prop="userName">
              <AutoComplete
                v-model.trim="newUserInfo.userName"
                placeholder="请输入人员名称"
                @on-search="userNameCheck"
              >
                <Option
                  v-for="item in searchedUsers"
                  :value="item.nickname"
                  :key="item.pkid"
                  @click.native="selectedTempUser(item.pkid)"
                  >{{ item.nickname }}</Option
                >
              </AutoComplete>
            </FormItem>
            <FormItem label="隶属公司：" prop="company">
              <Input
                v-model.trim="newUserInfo.company"
                placeholder="请输入公司"
              ></Input>
            </FormItem>
            <FormItem label="所属部门：" prop="deptName" v-if="false">
              <Input
                v-model.trim="newUserInfo.deptName"
                placeholder="请输入部门"
              ></Input>
            </FormItem>
            <FormItem label="担当职务：" prop="userRank">
              <Input
                v-model.trim="newUserInfo.userRank"
                placeholder="请输入职务"
              ></Input>
            </FormItem>
            <FormItem label="电话号码：" prop="phone">
              <Input
                v-model.trim="newUserInfo.phone"
                placeholder="请输入电话号码"
              ></Input>
            </FormItem>
            <FormItem label="人员密级："
                    prop="encryptLevel"
                    v-if="$misc.getSecrecySystem()">
              <RadioGroup v-model.trim="newUserInfo.encryptLevel">
                  <Radio 
                    v-for="item,index in encryptLevelListU" 
                    :key="index" 
                    :label="item.optionValue"
                    :disabled="item.isDisabled">
                    {{ item.optionName }}
                  </Radio>
              </RadioGroup>
            </FormItem>
            <FormItem label="参会身份：" prop="roleID" :required="true">
              <Select
                v-model.trim="newUserInfo.roleID"
                placement="top"
                placeholder="请选择参会身份"
                disabled
              >
                <Option
                  v-for="(role, index) in userRoleList"
                  :key="index"
                  :value="role.pkid"
                  >{{ role.rName }}</Option
                >
              </Select>
            </FormItem>
          </Form>
          <Form :model="userInfo" :label-width="85" v-show="!addNewUser">
            <FormItem label="人员名称：">
              <span>{{ userInfo.userName }}</span>
            </FormItem>
            <FormItem label="隶属公司：">
              <span>{{ userInfo.company }}</span>
            </FormItem>
            <FormItem label="所属部门：">
              <span>{{ userInfo.deptName }}</span>
            </FormItem>
            <FormItem label="担当职务：">
              <span>{{ userInfo.userRank }}</span>
            </FormItem>
            <FormItem label="联系方式：">
              <span>{{ userInfo.phone }}</span>
            </FormItem>
            <FormItem label="人员密级：" v-if="userInfo.encryptLevel">
              <span>{{ encryptLevelText(userInfo.encryptLevel) }} </span>
            </FormItem>
            <FormItem label="参会身份：" :required="true">
              <Select
                v-model.trim="userInfo.roleID"
                placement="top"
                :label-in-value="true"
                placeholder="请选择参会身份"
                @on-change="
                  (v) => {
                    setRole ? updateUserRole(v, userInfo.userID) : () => {};
                  }
                "
              >
                <Option
                  v-for="(role, index) in userRoleList"
                  :key="index"
                  :value="role.pkid"
                  >{{ role.rName }}</Option
                >
              </Select>
            </FormItem>
          </Form>
        </TabPane>

        <TabPane label="呼叫内容" id="shoutPane">
          <Row
            v-for="(shout, i) in userShoutList"
            :key="i"
            type="flex"
            justify="center"
            align="middle"
            class-name="shoutLi"
          >
            <Col span="6">
              <span class="linePort">{{ i + 1 }}、</span>
              <span>{{ shout.opsTime }}</span>
            </Col>

            <Col span="13" v-if="shout.type == 3">
              <Button @click="showImg(i)">手写呼叫</Button>
            </Col>

            <Col span="13" v-else class="nant">
              {{ shout.content }}
            </Col>

            <Col span="4" style="text-align: right;">
              <Button
                type="info"
                style="padding: 4px 8px"
                v-if="shout.status == 0"
                @click="handleShout(shout.pkID)"
                >处　理</Button
              >
              <Button disabled v-else>已处理</Button>
            </Col>
          </Row>
          <Alert v-if="userShoutList.length == 0" type="warning"
            >当前人员无服务需求！</Alert
          >
        </TabPane>

        <TabPane label="通知消息" id="noticePane">
          <Input
            v-model.trim="noticeContent"
            :maxlength="255"
            style="width: 90%; margin: 0 auto"
          >
            <Button slot="append" id="btnSendNotice">发送</Button>
          </Input>
          <div class="noticeListBox">
            <Row
              v-for="(notice, i) in userNoticeList"
              :key="i"
              type="flex"
              justify="center"
              align="middle"
              class-name="noticeLi"
            >
              <Col span="12">
                {{ notice.content }}
              </Col>
              <Col span="8">
                {{ notice.opsTime }}
              </Col>
              <Col span="4" style="text-align: center">
                <span v-if="notice.isRead">已读</span>
                <Tag type="border" color="#aaa" v-else>未读</Tag>
              </Col>
            </Row>
          </div>
        </TabPane>
      </Tabs>
      <div slot="footer">
        <Button type="text" @click="userInfoModalStatus = false">关闭</Button>
        <Button
          type="primary"
          v-if="addNewUser"
          :loading="btnLoading"
          @click="addTempUser('userInfo-form')"
          >保存</Button
        >
      </div>
    </Modal>

    <!--手写呼叫框-->
    <Modal :mask-closable="false" width="520px" v-model="handwrittenModal">
      <p slot="header" style="color: #2d8cf0">
        <Icon type="image"></Icon>
        <span>查看呼叫</span>
      </p>
      <div>
        <img :src="imgSrc" style="width: 100%" />
      </div>
      <div slot="footer" style="text-align: right">
        <Button type="text" @click="closeHandwrittenModal">关闭</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
export default {
  // 框-人员信息
  name: "modaluserinfo",
  props: {
    // 弹框状态
    userInfoModal: {
      type: Boolean,
      default: false,
    },
    // 点击DOM后的变量
    userInfoModalTemp: {
      default: {},
    },
    // 所对应的页面类型 control || navigation
    location: {
      default: {},
    },
    // 当前会议信息
    meetingInfo: {
      default: {},
    },
    // 当前进行中的议题id
    topicId: {
      default: {},
    },
    // 系统最小单位，会议Meeting或议题Topic
    leastUnit: {
      type: String,
      default: "",
    },
    // 高等级系统下添加临时人员
    isTemporaryUser: {
      type: Boolean,
      default: false,
    },
  },
  computed: {
    ControlCenter() {
      return this.$store.state.app.ControlCenter;
    },
    encryptLevelText(){
      return (encryptLevel)=>{
        this.encryptLevelListU.map((item)=>{
          if (encryptLevel == item.optionValue) {
            return item.optionName;
          }
        })
      }
    },
  },
  data() {
    return {
      // 保存按钮loading
      btnLoading:false,
      // 服务路径
      ajaxUrl: ajaxUrl,
      // 弹框状态
      userInfoModalStatus: false,
      // 人员信息
      userInfo: {
        userName: "",
        company: "",
        userRank: "",
        phone: "",
        deptName: "",
        roleID: "101",
      },
      // 用户验证信息
      userInfoValidate: {
        userName: [
          { required: true, message: "人员名称不能为空", trigger: "blur" },
          { max: 50, message: "最多输入50个字符", trigger: "change" },
          { required: true, trigger: "blur", validator: this.nickNameCheck },
        ],
        roleID: [
          {
            required: true,
            message: "请选择人员参会身份",
            trigger: "change",
          },
        ],
        phone: [
          { trigger: 'blur', validator: this.$misc.validateInput }
          , { trigger: 'blur', validator: this.phoneVerify }
        ],
      },
      // 修改人员与会身份
      setRole: false,
      // 新增用户时的搜索结果
      searchedUsers: [],
      // 是否检查昵称重复
      noCheck: false,
      // 手写呼叫模态框
      handwrittenModal: false,
      // 手写呼叫图片路径
      imgSrc: "",
      // 人员呼叫列表
      userShoutList: {},
      // 人员通知列表
      userNoticeList: {},
      // 切换来宾用户的临时变量
      guestName: "",
      // 是否选择已存在临时人员
      selectTempStatus: false,
      // 手动添加与会人员
      addNewUser: false,
      // 人员角色集合
      userRoleList: [
        {
          pkid: "100",
          rName: "主持人",
        },
        {
          pkid: "101",
          rName: "参会人员",
        },
      ],
      // 新人员信息对象（新增）
      newUserInfo: {
        userName: "",
        company: "",
        userRank: "",
        phone: "",
        deptName: "",
        roleID: "101",
        nodeID: 0,
        nodeRelId: 0,
        encryptLevel:4,
      },
      // 要发送的通知内容
      noticeContent: "",
      // 来宾身份临时数据
      tempUserRoleId: "",
      encryptLevelListU:[],
    };
  },
  mounted() {
    // 初始化前端角色列表
    this.frontRoleList();
  },
  created () {
  },
  methods: {
    phoneVerify (rule, value, callback) {
      if (value == "") {
        callback();
      } else {
        if (!/^(13[0-9]|14[01456879]|15[0-35-9]|16[2567]|17[0-8]|18[0-9]|19[0-35-9])\d{8}$/.test(value)) {
          callback(new Error("手机号码格式不正确"));
        } else {
          this.$app.post("/user/check/phone", {id: this.newUserInfo.userID, phone: value}).then(res => {
            if (res.data.code == 1) {
              callback(new Error("该手机号码已被绑定，请更换"));
            } else {
              callback();
            }
          })
        }
      }
    },
    // 显示弹框
    userInfoOpen() {
      var that = this;
      that.userInfoModalStatus = true;
      var person = that.userInfoModalTemp;

      // 获取人员呼叫
      let gerUserShout = function () {
        that.$app
          .post("/user/getUserShout?a=" + Math.random(), {
            meetingID: that.ControlCenter.meetingID,
            userID: person.userID,
          })
          .then((response) => {
            if (response.data.code == 0) {
              that.userShoutList = response.data.data;
            }
          });
      };
      // 获取人员通知
      let getUserNotice = function () {
        that.$app
          .post("/user/getUserNotice?r=" + Math.random(), {
            meetingID: that.ControlCenter.meetingID,
            userID: person.userID,
          })
          .then((response) => {
            if (response.data.code == 0) {
              that.userNoticeList = response.data.data;
            }
          });
        // 发送通知方法
        $("#btnSendNotice")
          .off("click")
          .on("click", () => {
            let content = that.noticeContent;
            if (content != "") {
              let params = {
                meetingId: that.ControlCenter.meetingID,
                meetingTopicId: that.ControlCenter.topicID,
                sort: 99,
                userValue: [person.userID],
                nContent: content,
                receiverType: 2,
                nTitle: "通知",
              };
              const clientType = that.$store.state.app.enums.clientType;
              that.$app
                .post("/notice/save?a=" + Math.random(), params)
                .then((response) => {
                  if (response.data.code == 0) {
                    that.ControlCenter.message("发送成功！", 0);
                    that.noticeContent = "";

                    getUserNotice();
                    //通知客户端接收通知
                    that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                      "noticeSend",
                      { userIds: [person.userID] },
                      null,
                      that.ControlCenter.meetingID,
                      null,
                      null,
                      [clientType.ELEVATOR, clientType.PAD],
                      "Allow"
                    );
                  } else {
                    that.ControlCenter.message("发送失败！", 1);
                  }
                });
            } else {
              that.ControlCenter.message("请输入通知内容！");
            }
          });
      };
      // 获取人员信息
      let getUserInfo = function () {
        let userID = person.userID ?  person.userID : person.userId;
        that.$app
          .post("/user/getUserInfo?a=" + Math.random(), {
            userID: userID,
          })
          .then((response) => {
            if (response.data.code == 0) {
              let _userInfo = response.data.data;
              // 人存在
              if (person.os) {
                _userInfo.roleID = person.roleID;
                _userInfo.pkID = person.pkID;
                _userInfo.roleName = person.roleName;
                _userInfo.nodeID = person.nodeID;
                _userInfo.nodeRelId = person.nodeRelId;
              }
              if(!that.userInfo.userID){
                that.userInfo.userID=_userInfo.userID
              }

              // 注释注意，临时人员在此步为获取会未获取到id引起处理按钮点击有反应单不变化（根据原来业务暂不修改注明）
              // 判断临时人员可修改信息
              if (_userInfo.userStatus === 8 || that.isTemporaryUser) {
                if (that.isTemporaryUser) {
                  _userInfo.pkID = person.topicUserId;
                  that.newUserInfo = Object.assign({}, _userInfo, person);
                } else{
                  that.newUserInfo = _userInfo;
                }
                that.addNewUser = true;
                that.noCheck = false;
              } else {
                that.userInfo = _userInfo;
                that.addNewUser = false;
                that.noCheck = true;
              }
              // 设置人员身份可修改状态
              if (!that.isTemporaryUser) {
                that.setRole = true;
              }
              
              that.tempUserRoleId = that.newUserInfo.roleID;
              that.selectTempStatus = false;
              if (that.isTemporaryUser) {
                return
              }
              // 如果当前人员有呼叫，优先显示呼叫信息
              if (parseInt(person.objectState.ECall) > 0 && person.eleType != 3) {
                $("#userInfoModal").find(".ivu-tabs-tab:eq(1)").click();
              } else {
                $("#userInfoModal").find(".ivu-tabs-tab:first").click();
              }
            } else {
              that.ControlCenter.message(response.data.msg, response.data.code);
            }
          });
      };
      // 点击椅子
      let clickChair = function () {
        
        that.newUserInfo.nodeID = person.pkid;
        that.newUserInfo.topicID = that.ControlCenter.topicID;
        that.newUserInfo.meetingID = that.ControlCenter.meetingID;
        that.newUserInfo.nodeRelId = person.nodeRelId;
        delete that.newUserInfo.pkID;
        delete that.newUserInfo.userID;
        if (that.isTemporaryUser) {
          delete that.newUserInfo.nodeID;
          delete that.newUserInfo.nodeRelId;
        }

        that.addNewUser = true;
        that.selectTempStatus = false;
      };
      if (this.isTemporaryUser) {
        if (!person.topicUserId) {
          that.newUserInfo = {
            userName: "",
            company: "",
            userRank: "",
            phone: "",
            deptName: "",
            roleID: "101",
            nodeID: 0,
            nodeRelId: 0,
          };
          that.newUserInfo.encryptLevel = this.encryptLevelListU[0].optionValue;
        }
        // 显示人员信息tab
        $("#userInfoModal").find(".ivu-tabs-tab:first").click();
        // 隐藏人员信息界面的呼叫与通知
        $("#userInfoModal").find(".ivu-tabs-tab:gt(0)").hide();

        that.userRoleList.map((item)=>{
          if (item.isDefault) {
            that.newUserInfo.roleID = item.pkid;
          }
        })

        if (person.topicUserId) {
          person.roleID = that.newUserInfo.roleID;
          getUserInfo();
        } else{
          person = {}
          clickChair();
        }



        return
      }
      // 点击人员
      if (person.userID != 0) {
        // 未入座时
        if (person.eleType == 3) {
          // 隐藏人员信息界面的呼叫与通知
          $("#userInfoModal").find(".ivu-tabs-tab:gt(0)").hide();
          getUserInfo();
        }
        // 已入座时
        else {
          if (that.location == "control") {
            // 显示人员信息界面的呼叫与通知
            $("#userInfoModal").find(".ivu-tabs-tab:gt(0)").show();
            //座位上有人--显示人员信息框
            getUserInfo();
            gerUserShout();
            getUserNotice();
          } else {
            // 隐藏人员信息界面的呼叫与通知
            $("#userInfoModal").find(".ivu-tabs-tab:gt(0)").hide();
            getUserInfo();
          }
        }
      }
      // 空座位
      else {
        if (!that.$misc.getSecrecySystem()) {
          // 显示人员信息tab
          $("#userInfoModal").find(".ivu-tabs-tab:first").click();
          // 隐藏人员信息界面的呼叫与通知
          $("#userInfoModal").find(".ivu-tabs-tab:gt(0)").hide();
  
          that.userRoleList.map((item)=>{
            if (item.isDefault) {
              that.newUserInfo.roleID = item.pkid;
            }
          })
  
          clickChair();
        } else{
          that.userInfoModalStatus = false;
        }
      }
    },
    // 初始化前端角色列表
    frontRoleList() {
      this.$app
        .post("/role/frontRoleList?a=" + Math.random(), {})
        .then((response) => {
          if (response.data.code == 0) {
            this.userRoleList = response.data.data;
          } else {
            //console.log(response.data.msg);
          }
        });
    },
    // 手动添加或修改人员
    addTempUser(name) {
      var that = this;
      that.$refs[name].validate((valid) => {
        if (valid) {
          let params = $.extend({}, that.newUserInfo);

          if (that.$misc.getSecrecySystem()) {
            let userText  = "添加";
            if (params.pkID) {
              userText = "编辑";
            }
            that.$Modal.confirm({
              title: '确认人员',
              content: '<p>是否确认'+ userText +'此人员</p>',
              onOk: () => {
                 that.addTemporaryUserFun(params);
              },
              onCancel: () => {
                
              }
            });
          } else{
            that.addTemporaryUserFun(params);
          }
        }
      });
    },
    // 保存临时人员方法
    addTemporaryUserFun(params){
      let that = this;
      let emums = JSON.parse(sessionStorage.getItem("emums"));

      that.btnLoading = true;
      params.location = that.location;
      const clientType = that.$store.state.app.enums.clientType;
      that.$app
        .post("/user/addOrUpdateTempUser?a=" + Math.random(), params)
        .then((response) => {
          var _data = response.data.data;
          that.ControlCenter.message(response.data.msg, response.data.code);
          if (response.data.code == 0) {
            // 修改
            if (params.pkID) {
              _data.userData.nodeID = params.nodeID;
              _data.userData.nodeRelId = params.nodeRelId;

              that.ControlCenter.treatData().editUser(_data.userData);
              // 修改人员图标
              let user = that.ControlCenter.getPersonData(
                _data.userData.userID
              );
              that.ControlCenter.extAction().setUserIcon(user);
            }
            // 增加
            else {
              that.ControlCenter.treatData().addTempUser(
                _data.userData,
                params.nodeID
              );
            }
            that.ControlCenter.refresh().person();
            if (that.isTemporaryUser) {
              this.$emit("saveTemporaryUser")
            } else{
              // 只有会议中控增加或修改的用户进行通知
              if (that.location == "control") {
                params = $.extend(params, _data.userData);

                //判断是否是修改的
                if (_data.saveLogo) {
                  params.nodeRelId = _data.userData.nodeID;
                }

                // 正在开会才刷新客户端
                if (
                  (that.meetingInfo.meetingStatus == 1 ||
                    that.meetingInfo.meetingStatus == 5) &&
                  (that.leastUnit == emums.meetingSource.MEETING ||
                    that.topicId == that.ControlCenter.topicID)
                ) {
                  if (
                    that.newUserInfo.pkID > 0 &&
                    that.tempUserRoleId != that.newUserInfo.roleID
                  ) {
                    that.setRolewebsocket(params,true)
                  } else {
                    //添加临时人员后，通知客户端
                    that.$emit("socketSend", {
                      type: "userSeat",
                      data: { nodeIds: [params.nodeID] },
                      userID: null,
                      nodeID: [params.nodeID],
                      client: [clientType.ELEVATOR, clientType.TEA_ROOM, clientType.WAIT_ROOM, clientType.PAD],
                    });
                  }
                }
              }
            }
          }
          that.userInfoModalStatus = false;
          that.btnLoading = false;
        });
    },
    // 新增用户时的搜索
    userNameCheck(value) {
      this.selectTempStatus = false;
      this.$app.get("/user/getUsersByName", { nickName: value }).then((res) => {
        if (res.data.code == 0) {
          this.searchedUsers = res.data.data;
        }
      });
    },
    // 选择搜索后的用户
    selectedTempUser(value) {
      var that = this;
      this.selectTempStatus = true;
      this.$app
        .post("/user/getUserInfo?a=" + Math.random(), { userID: value })
        .then((res) => {
          if (res.data.code == 0) {
            $.extend(true, that.newUserInfo, res.data.data);
          }
        });
    },
    // 发送修改角色websocket
    setRolewebsocket(user,isControl){
      const clientType = this.$store.state.app.enums.clientType;
      if (isControl) {
        //修改与会身份后，通知客户端、PAD、茶水间
        this.$emit("socketSend", {
          type: "userRoleChange",
          data: { topicUserId: user.userID },
          userID: [user.userID],
          nodeID: null,
          client: [clientType.TEA_ROOM, clientType.ELEVATOR, clientType.PAD],
        });
      } else{
        //修改与会身份后，通知客户端、PAD、茶水间
        this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
          "userRoleChange",
          { topicUserId: user.userID },
          null,
          [this.meetingID],
          null,
          [user.userID],
          [clientType.TEA_ROOM, clientType.ELEVATOR, clientType.PAD],
          "Allow"
        );
      }
    },
    // 修改角色
    updateUserRole(item, userID) {
      let emums = JSON.parse(sessionStorage.getItem("emums"));
      var that = this;
      let user = this.ControlCenter.getPersonData(userID);
      if (user) {
        if (user.pkID == 0) {
          user.roleName = item.label;
          user.roleID = item.value;
        } else {
          //记录用户当前坐的位置（人员离座后用到）
          let nowNodeId = user.nodeID;
          //记录当前操作状态
          let nowOs = user.os;

          let params = {
            meetingID: that.ControlCenter.meetingID,
            topicID: that.ControlCenter.topicID,
            userData: user,
            newRole: item.value,
            location: that.location,
          };

          // 在中控下非向导
          if ($("#btnApply").is(":hidden") && that.location == "control") {
            // const clientType = that.$store.state.app.enums.clientType;
            that.$app
              .post("/user/updateUserRole?a=" + Math.random(), params)
              .then((response) => {
                if (response.data.code == 0) {
                  response.data.data.nodeID = nowNodeId;
                  response.data.data.os = nowOs;

                  let data = response.data.data;
                  // 呼叫状态
                  data.objectState.ECall = user.objectState.ECall;

                  that.ControlCenter.treatData().editUser(data);
                  that.$Message.success("修改成功！");
                  that.ControlCenter.extAction().setUserIcon(user);
                  if (
                    (that.meetingInfo.meetingStatus == 1 ||
                      that.meetingInfo.meetingStatus == 5) &&
                    (that.leastUnit == emums.meetingSource.MEETING ||
                      that.topicId == that.ControlCenter.topicID)
                  ) {
                    if (
                      that.refreshTime != null &&
                      new Date().getTime() - that.refreshTime < 4000
                    ) {
                      that.$Message.info("刷新终端过快，4秒后将刷新该终端");
                      //修改与会身份后，通知客户端
                      setTimeout(function () {

                        that.setRolewebsocket(user,true);

                      }, 4000);
                    } else {

                      that.setRolewebsocket(user,true);

                    }
                  }
                } else {
                  //this.$Message.warning('修改失败！');
                }
              });
          } else {
            let that = this;
            that.$app
              .post("/user/updateUserRole?a=" + Math.random(), params)
              .then((response) => {
                if (response.data.code == 0) {
                  response.data.data.nodeID = nowNodeId;
                  response.data.data.os = nowOs;

                  let data = response.data.data;
                  // 呼叫状态
                  data.objectState.ECall = user.objectState.ECall;
                  if (that.location == "control") {
                    delete data.nodeRelId;
                  }
                  that.ControlCenter.treatData().editUser(data);
                  that.$Message.success("修改成功！");
                  that.ControlCenter.extAction().setUserIcon(user);
                  const clientType = this.$store.state.app.enums.clientType;
                  if (
                    (this.meetingInfo.meetingStatus == 1 ||
                      this.meetingInfo.meetingStatus == 5) &&
                    (this.leastUnit == emums.meetingSource.MEETING ||
                      this.topicId == this.ControlCenter.topicID)
                  ) {
                    if (
                      this.refreshTime != null &&
                      new Date().getTime() - this.refreshTime < 4000
                    ) {
                      this.$Message.info("刷新终端过快，4秒后将刷新该终端");
                      //修改与会身份后，通知客户端
                      setTimeout(function () {

                        that.setRolewebsocket(user);
                      }, 4000);
                    } else {
                      that.setRolewebsocket(user);
                    }
                  }
                  // 修改成功
                } else {
                  // 修改失败
                }
              });
          }
        }
      }
    },
    // 名称检查
    nickNameCheck(rule, value, callback) {
      if (this.noCheck && !this.selectTempStatus) {
        this.$app
          .get("/user/guestNameCheck", { nickName: value })
          .then((res) => {
            if (res.data.code != "0") {
              callback(new Error("昵称重复，请修改名称"));
            } else {
              callback();
            }
          });
      } else {
        callback();
      }
    },
    // 处理呼叫服务
    handleShout(shoutID) {
      var that=this
      this.$app
        .post("/shoutServer/updateShoutStatus?a=" + Math.random(), {
          shoutID: shoutID,
          optStatus: 1,
        })
        .then((response) => {
          if (response.data.code == 0) {
            this.$Message.success("处理成功！");

            let userID = that.userInfo.userID;
            let user = this.ControlCenter.getPersonData(userID);
            if (user) {
              // 通知客户端
              this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                "shoutDeal",
                "",
                null,
                [this.ControlCenter.MeetingID],
                null,
                [user.userID],
                null,
                "Allow"
              );

              // 判断当前人员是否还有未处理的呼叫
              let shoutCount = 0;
              $.each(this.userShoutList, (i, item) => {
                if (item.pkID == shoutID) {
                  item.status = 1;
                }
                if (item.status == 0) {
                  shoutCount++;
                }
              });
              if (shoutCount == 0) {
                // 修改人员图标
                $(this.ControlCenter.divDefaultNodeArea)
                  .children("div[data-type='chair'][user=" + userID + "]")
                  .children("div:first")
                  .removeClass("call");

                user.objectState.ECall = 0;
              }
            }
          } else {
            this.$Message.warning("处理异常！");
          }
        });
    },
    // 手写呼叫
    showImg(i) {
      this.handwrittenModal = true;
      this.imgSrc =
        this.userShoutList[i].uploadUrl + this.userShoutList[i].content;
    },
    // 关闭手写呼叫框
    closeHandwrittenModal() {
      this.handwrittenModal = false;
    },
  },
  watch: {
    // 父级激活
    userInfoModal: {
      deep: false,
      handler() {
        this.$refs["userInfo-form"].resetFields();
        this.userInfoOpen();
      },
    },
    // 监听当前的会议数据
    meetingInfo: {
      deep: true,
      handler() {
        
        this.encryptLevelListU=JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelListU));

        var encryptLevelListS=this.$store.state.app.encryptLevelListS

        var userList=encryptLevelListS.allowUserValue.split(",")

        for(let i = this.encryptLevelListU.length - 1; i >= 0; i--) {
          if (userList.indexOf(this.encryptLevelListU[i].optionValue+'') == -1) {
            this.encryptLevelListU.splice(i,1)
          }
        }

        // 当前会议密级配置
        let encryptLevelList = JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelList));

        // 当前会议密级配置
        let encryptLevelInfo = encryptLevelList.find(item => item.optionValue == this.meetingInfo.encryptLevel) || {};

        encryptLevelInfo.allowUserValueList= encryptLevelInfo.allowUserValue.split(",")
        
        // 人员等级配置
        for(let i = this.encryptLevelListU.length - 1; i >= 0; i--) {
          if(encryptLevelInfo.allowUserValueList.indexOf(this.encryptLevelListU[i].optionValue+'') == -1) {
            this.encryptLevelListU.splice(i, 1)
          }
        }
      },
    },
  },
};
</script>

<style lang="less">
#userInfoModal {
  .ivu-modal-close {
    z-index: 1;
  }
  #userInfoPane {
    .ivu-select-dropdown-list {
      max-height: 150px;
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
  }

  #shoutPane {
    max-height: 336px;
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

    .shoutLi {
      font-size: 14px;
      border-bottom: 1px #ddd dashed;
      padding: 5px;
      /*height: 45px;*/
      white-space: normal !important;
    }
    .nant {
      white-space: normal !important;
      word-break: break-all;
    }
    & .linePort {
      width: 2.5em;
      display: block;
      float: left;
    }
  }

  #noticePane {
    .noticeListBox {
      margin-top: 16px;
      border-top: 1px solid #ddd;
      max-height: 288px;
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

      .noticeLi {
        font-size: 14px;
        border-bottom: 1px #ddd dashed;
        padding: 5px;
        line-height: 30px;

        & > div {
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }
      }
    }
  }
  .ivu-modal-mask{
    z-index: 1000;
  }
  .ivu-modal-wrap{
    z-index: 1000;
  }
}
</style>
