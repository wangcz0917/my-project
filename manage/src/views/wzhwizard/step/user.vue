<template>
  <div class="step-div">
    <hr style=" border-top: 1px solid #dbdddf; border-bottom: none; margin-bottom: 10px; " />
    <div id="divLayoutTop">
      <div class="divLayoutBottomLeft">
        <Button type="error" class="layoutBtn" id="btnDelete">移出人员</Button>
      </div>
      <div class="divLayoutBottomCenter">
        <span id="layoutMeetingName" :title="realMeetingName">{{meetingInfo.meetingName}}</span>
        <span id="layoutTopicName" v-if="meetingInfo.topicName">
          <span v-if="leastUnit == 'topic'">
            <span :title="meetingInfo.topicName">—【{{ meetingInfo.topicName }}】</span>
          </span>
        </span>
        <template v-if="multipleUnit && roomList.length > 1">
          <Select v-model="rooms" style="width: 200px; position: fixed; top: 100px; right: 10px" placeholder="请输入会议室" @on-change="changeRoom" >
            <Option
              v-for="item in roomList"
              :value="item.roomNo"
              :key="item.roomNo"
              >{{ item.roomName }}</Option
            >
          </Select>
        </template>
      </div>
      <div class="divLayoutBottomRight meetingControlDiv">
        <Button
          type="primary"
          @click="temporaryUserOpen"
          v-if="isShowTemporaryUser && $misc.getSecrecySystem()"
        >临时人员管理
        </Button>
      </div>
    </div>
    <!-- 外框 -->
    <div id="divLayoutMain">

      <!-- 用户列表 有会议有议题时显示 -->
      <userlist-box
        v-if="userListBoxStatus"
        v-show="meetingInfo.topicName"
        v-bind:layoutMode="layoutMode"
        @userPos="userPosFun"
        @addUser="addUserModal=!addUserModal"
        @importUser="morPathModal=true"
        @autoSeat="rowSeatModal=true"
        @editUser="editUserFun"
        @delUser="delUserFun"
        @dragDrop="userListBoxDrop"
        :location="'navigation'"
        :isShowFootBtn="isShowFootBtn"
        ref="userListBox"
        ></userlist-box>

      <!-- 布局框 -->
      <div id="divLayoutMainCenter" style="margin: 10px 0; overflow: hidden">
        <!-- 布局 -->
        <!--<div id="divLayoutMainCenterDiv">
              <div id="divLayoutMainCenterDivBox">
                  <div id="divDefaultNodeArea"></div>
              </div>
          </div>-->
      </div>

      <Tooltip
        id="divLayoutMainPrevTopic"
        class="layoutBtn topicBtn"
        content="上一个议题"
        placement="top"
        :delay="500"
        :transfer="false"
      >
        <Icon size="35" type="ios-arrow-back" />
      </Tooltip>
      <Tooltip
        id="divLayoutMainNextTopic"
        class="layoutBtn topicBtn"
        content="下一个议题"
        placement="top"
        :delay="500"
        :transfer="false"
        v-if="leastUnit == 'topic'"
      >
        <Icon size="35" type="ios-arrow-forward" />
      </Tooltip>
    </div>
    <!-- 底部-按钮 -->
    <div id="divLayoutBottom">
      <div class="divLayoutBottomLeft">
        <Button
          @click="handleSubmit('prev')"
          type="primary"
          style="margin-right: 10px"
          >上一步</Button
        >
      </div>
      <div class="divLayoutBottomCenter">
        <div class="meetingControlDiv">
        </div>
        <div class="layoutControlDiv">
        </div>
      </div>
      <div class="divLayoutBottomRight">
        <div class="layoutControlDiv">
          <Button
            type="primary"
            class="layoutBtn"
            id="btnApply"
            style="margin-top: -2000px"
            >排位应用</Button
          >
          <Button
            @click="handleSubmit('next')"
            style="float: right; margin-left: 10px"
            type="primary"
            >下一步</Button
          >
        </div>
        <div class="meetingControlDiv">
        </div>
      </div>
    </div>

    <!--人员信息弹框-->
    <modal-user-info
      :userInfoModal="userInfoModal"
      :userInfoModalTemp="userInfoModalTemp"
      :location="'navigation'"
      :meetingInfo="meetingInfo"
      :topicId="topicId"
      :leastUnit="leastUnit"
      :isTemporaryUser="isTemporaryUser"
      @saveTemporaryUser="saveTemporaryUser"
    ></modal-user-info>

    <!--添加人员弹框-->
    <!-- <modal-user-select
      :addUserModal="addUserModal"
      @addSelectUser="addSelectUser"
    ></modal-user-select> -->

    <userSeletModal
      :peopleModal="addUserModal"
      @module-colse="addUserModal = false"
      @multiple-end="addSelectUser"
      componentType="multiple"
      :modelUserData="modelUserData"
      @getUserData="getUserData"
      :okLoading="okLoading"
      :notDelUserData="personList"
      ref="userSeletModal"
      :isShowStyle="true"
      >
    </userSeletModal>

    <!--终端信息弹框-->
    <modal-node-info
      :nodeInfoModal="nodeInfoModal"
      :nodeInfo="nodeInfo"
      :nodeSystemList="nodeSystemList"
    > </modal-node-info>

    <!-- 临时人员授权 -->
    <TemporaryUserList
      ref="temporaryUserList"
      :topicId="topicId"
      :topicList="meetingInfo.topics"
      @changeTemporaryUser="changeTemporaryUser"
      @closeTemporaryUser="closeTemporaryUser"
      :meetingInfo="meetingInfo">
    </TemporaryUserList>

    <!--自动排位弹框-->
    <Modal
      :mask-closable="false"
      v-model.trim="rowSeatModal"
      title=""
      class-name="vertical-center-modal"
    >
      <div style="font-size: 14px">
        <p style="margin: 10px 0 5px 0">
          <b>自动排座：</b>只对未入座的与会者按照终端排序号排座
        </p>
        <p><b>全部排座：</b>所有与会者都参与排座，包括已经入座的用户。</p>
      </div>
      <div slot="footer">
        <Button type="text" @click="rowSeatModal = false">取消</Button>
        <Button
          type="info"
          @click="
            (v) => {
              ControlCenter.autoSeat(false);
              rowSeatModal = false;
            }
          "
          >自动排位</Button
        >
        <Button
          type="primary"
          @click="
            (v) => {
              ControlCenter.autoSeat(true);
              rowSeatModal = false;
            }
          "
          >全部排位</Button
        >
      </div>
    </Modal>
  </div>
</template>

<script>
import { MeetingControl } from "@/views/wzhcontrol/js/MeetingControl";
// 参会用户列表
import UserlistBox from '@/views/wzhcontrol/component/userlistbox';
// 终端信息框
import ModalNodeInfo from '@/views/wzhcontrol/component/modalnodeinfo';
// 用户信息
import ModalUserInfo from '@/views/wzhcontrol/component/modaluserinfo';
// 人员选择
// import ModalUserSelect from '@/views/wzhcontrol/component/modaluserselect';

// 人员选择弹框
import userSeletModal from "@/components/userSelet-modal/userSeletModal"
// 临时人员授权
import TemporaryUserList from '@/views/wzhcontrol/component/temporaryUserList';


export default {
  props: ["stepNum"],
  components: {
    UserlistBox,
    ModalNodeInfo,
    ModalUserInfo,
    // ModalUserSelect,
    userSeletModal,
    TemporaryUserList,
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },

	  personList() {
      return this.$store.state.app.ControlCenter
        ? this.$store.state.app.ControlCenter.persons || []
        : [];
    },
  },
  data() {
    return {
      userListBoxStatus:false,  // 是否使用用户列表窗口模式
      layoutMode:'1',           // 当前选择模式，0所有，1人员，2终端

      isTemplate: false,
      multipleUnit: false, // 多会议室会议单位
      roomList: [], // 多选下拉框数据
      rooms: [],
      roomNo: "",
      // 会议中心控制器
      ControlCenter: null,
      // 会议详情
      meetingInfo: {
        meetingName: "",
        topicName: "",
        meetingTime: "2018-08-05 16:55 - 18:21",
        creator: "超级管理员",
        meetingStatus: 0,
        topics: [],
      },
      MeetingID: -1,
      data: [],
      // 弹框显隐控制
      userInfoModal: false,   // 用户信息框
      addUserModal: false,    // 添加参会人员框
      rowSeatModal: false,    // 自动排位框
      nodeInfoModal: false,   // 终端信息框
      realMeetingName: "",
      // 终端信息
      nodeInfo: {
        SignalType: [],
      },
      userInfoModalTemp:{},   // 点击人员\椅子等后的变量

      leastUnit: "meeting",   // 系统最小单位，会议Meeting或议题Topic
      topicId: "",             // 当前进行中的议题id


      modelUserData: [],      // 人员选择器人员数据
      okLoading:false,        // 人员选择器加载Loading

      pageNo:1,
      pageSize:200,
      nodeSystemList:[],      // 系统操作类型
      resizeTime:null,
      nodeIconList:[],                  // 终端图标
      chairIconList:[],                 // 座位图标
      isTemporaryUser:false,            // 高等级系统下添加临时人员
      isShowTemporaryUser:false,    //是否显示临时人员按钮
    };
  },
  created(){
    // 获取系统操作类型
    this.$app.post("/node/systemList", {}).then(res => {
      if (res.data.code == 0) {
        this.nodeSystemList = res.data.data;
      }
    })
  },
  beforeDestroy() {  
    if (this.resizeTime) {
      clearTimeout(this.resizeTime);  
    }
    $(window).off("resize").resize();
  },
  mounted() {
    var $vue = this;
    // 会议ID号
    var MeetingID = 0;
    if (
      this.$store.state.app.navigationMeetingId != null &&
      this.$store.state.app.navigationMeetingId != ""
    ) {
      MeetingID = this.$store.state.app.navigationMeetingId;
    } else {
      MeetingID = this.$route.query.meetingId;
    }
    // 获取是否开启多会议室
    this.$app
      .post("/paramSystem/getConfigList", {
        configNos:[
          // 是否开启多会议室
          this.$store.state.configNos.systemConfigNos.enable_multi_room,
        ]
      }).then(res => {
        if (res.data.code == 0 && res.data.data.length>0) {
          res.data.data.map((item)=>{
            switch (item.configNo) {
              // 是否开启多会议室
              case this.$store.state.configNos.systemConfigNos.enable_multi_room:
                  this.multipleUnit = item.configValue == 1? true: false;
                  this.getRoomOptions(MeetingID);
                break;
            
              default:
                break;
            }
          })

        }
      })

    // 议题ID号
    var TopicID = 0;

    // 会议中控对象
    $vue.ControlCenter = new MeetingControl(
      document.getElementById("divLayoutMainCenter"),
      {
        // 会议ID
        meetingID: MeetingID,
        // 议题ID
        topicID: TopicID,
        // 默认模式，非布局、非点选、人员控制、非终端控制
        layoutMode: {layout: false,select:false,person:true,control:false},
        // 按钮-删除
        btnDelete: document.getElementById("btnDelete"),
        // 按钮-应用
        btnApply: document.getElementById("btnApply"),
      },
      {
        // 加载布局背景
        eventImgLoad: function (e, callback) {
          callback();
        },
        // 加载终端布局数据
        eventNodeLoad: function (e, callback) {
          let that = e;
          let roomNo = "";
          $vue.roomNo? roomNo = $vue.roomNo: roomNo = $vue.getMeetingRoomNo;

          // 获取终端相关图标
          $vue.$app
            .post("node/roomNodeLayoutList?a=" + Math.random(), { })
            .then((res) => {
              if (res.data.code == 0) {
                $vue.$app
                  .post("/layout/getNodeLayout?a=" + Math.random(), {
                    roomNo: roomNo,
                  })
                  .then((response) => {
                    try {
                      if (response.data.code == 0) {
                        if (callback) {
                         // 获取终端图标方案
                          $vue.nodeIconList = [];
                          // 获取椅子图标方案
                          $vue.chairIconList = [];
                          res.data.data.map((item)=>{
                            if (item.type == "device") {
                              $vue.nodeIconList.push(item);
                            }
                            if (item.type == "chair") {
                              $vue.chairIconList.push(item);
                            }
                          })

                          var result = response.data;
                          callback(
                            result.data,
                            null,
                            $vue.nodeIconList,
                            $vue.chairIconList,
                          );
                        }
                      } else {
                        that.message(response.data.msg, response.data.cod);
                      }
                    } catch (e) {}
                  });
              }
            })

        },
        // 加载会议数据
        eventMeetingLoad: function (e, callback) {
          let that = e;
          // 隐藏所有按钮
          $(".layoutBtn").hide();

          $vue.$app
            .post("/meeting/getMeetingInfo?a=" + Math.random(), {
              meetingID: that.meetingID,
              roomNo: $vue.getMeetingRoomNo
            })
            .then(async (response) => {
              if (response.data.code == 0) {
                $vue.isShowTemporaryUser = false;
                let userId = sessionStorage.getItem("setUserId");
                // 是超级管理员或者是会务人员,发起人或者创建人有下方按钮
                if ($vue.$_isSpecialRole().CONFERENCE_COORDINATOR || $vue.$_isAdmin() || userId == response.data.data.originator || userId == response.data.data.creatorId) {
                  $vue.isShowFootBtn = true;
                }

                if ($vue.$_isSpecialRole().CONFERENCE_COORDINATOR || userId == response.data.data.originator || userId == response.data.data.creatorId) {
                  $vue.isShowTemporaryUser = true;
                }
                // 获取会议最小单位
                await $vue.getLeastUnit(response.data.data.meetingID);
                // 议题数据-取当前进行中的议题
                await $vue.getTopicList(response.data.data,callback);
              } else {
                that.message("请重新选择会议！", response.data.code);
              }
            });
        },
        // 加载人员数据
        eventPersonLoad: function (e, callback) {
          let that = e;
          $vue.$app
            .post("/layout/getUserLayout?a=" + Math.random(), {
              meetingID: that.meetingID,
              topicID: that.topicID,
              roomNo: $vue.getMeetingRoomNo,
            })
            .then((response) => {
              try {
                if (response.data.code == 0) {
                  if (callback) {
                    $vue.userListBoxStatus=true;

                    response.data.data.map((item,index)=>{
                      item.id=item.userID
                      item.pkid=item.userID
                    })


                    callback(response.data.data);
                  }
                } else {
                  // console.log(response.data.msg);
                }
              } catch (e) {}
            });
        },
        // 布局图片加载完成 调整大小
        callback_loadbg: function () {
          // 清除绑定窗口变化事件
          $(window).off("resize").resize();

          // 窗口变化时重新加载桌子布局
          $vue.resizeTime = null;
          $(window).off("resize").resize(function() {
            if ($vue.resizeTime) {
              clearTimeout($vue.resizeTime);  
            }
            $vue.resizeTime = setTimeout(() => {
              $vue.ControlCenter.loadBgImg(function (e) {
                // 加载数据
                $vue.ControlCenter.Refreshs(e,)
              })
            }, 500);
          })
          // 窗体高度
          $("#divLayoutMainCenter").css({height: $("body").height() - 373 + "px",overflow: "hidden"});

          var layoutBox=$('#divLayoutMainCenterDivBox');
          layoutBox.removeClass();
          if (layoutBox.height() >=$("#divLayoutMainCenter").height()) {
            layoutBox.addClass("bigImg");
          } else {
            layoutBox.addClass("smallImg");
          }
        },
        // 输出会议信息
        callback_meetingback: function (e) {
          var that = e;
          // ------------ 页面信息 --------------
          var meetingInfo = that.meetingInfo;

          that.meetingID = MeetingID;
          $.extend($vue.meetingInfo, meetingInfo);

          if (meetingInfo.topics.length == 0) {
            that.message("该会议无议题！", 1);
          } else {
            if (!that.topicID) {
              that.topicID = meetingInfo.topics[0].topicID;
              $vue.meetingInfo.topicName = meetingInfo.topics[0].topicName;
              $("#divLayoutMainPrevTopic").hide();
              if (meetingInfo.topics.length > 1) {
                setTimeout(() => {
                  $("#divLayoutMainNextTopic")
                    .show()
                    .data("topicid", meetingInfo.topics[1].topicID);
                }, 200);
              } else {
                $("#divLayoutMainNextTopic").hide();
              }
            } else {
              $.each(meetingInfo.topics, function (index, item) {
                if (item.topicID == that.topicID) {
                  $vue.meetingInfo.topicName = item.topicName;
                  if (index - 1 < 0) {
                    $("#divLayoutMainPrevTopic").hide();
                  } else {
                    $("#divLayoutMainPrevTopic")
                      .show()
                      .data("topicid", meetingInfo.topics[index - 1].topicID);
                  }
                  if (index + 1 == meetingInfo.topics.length) {
                    $("#divLayoutMainNextTopic").hide();
                  } else {
                    $("#divLayoutMainNextTopic")
                      .show()
                      .data("topicid", meetingInfo.topics[index + 1].topicID);
                  }
                }
              });
            }
          }
          $vue.realMeetingName = meetingInfo.meetingName;
          if (meetingInfo.meetingName.length > 17) {
            $vue.meetingInfo.meetingName =
              meetingInfo.meetingName.substr(0, 16) + "...";
          }
        },
        // 布局加载完成
        callback_load: function (e) {
          let that = e;
          window.dmControl=e;
          if (!that.layoutMode.layout) {
            // 监听Ctrl按下放开，用于选择
            $(document).off("keydown keyup").on("keydown", function (e) {
                let keycode = e.keyCode || e.which;
                if (keycode == 17) {
                  that.layoutMode.select=true;
                }
              })
              .on("keyup", function (e) {
                let keycode = e.keyCode || e.which;
                if (keycode == 17) {
                  that.layoutMode.select=false;
                }
              });

              $(".layoutControlDiv").show();
          }
        },
          // 绑定页面按钮事件
        bindEvent: function (e) {
          // 绑定页面按钮事件
          let that = e;

          // 保存人员布局
          $("#btnApply")
            .unbind("click")
            .click(function () {
              that.saveLayoutUsers(
                "layout/saveUserLayout?a=" + Math.random(),
                () => {
                  // 通知客户端
                  // _commSocket.simpleSend("refresh", "");
                  $vue.$Spin.hide();
                },
                $vue,
                "navigation"
              );
            });
          // 删除人员事件
          $("#btnDelete")
            .off()
            .on("click", function () {
              $.each(
                $(
                  "div.selected[data-type='user'],div.selected[data-type='chair'][user!='0']"
                ),
                function (index, item) {
                  let userID = $(this).attr("user");
                  if (userID) {
                    that.treatData().delUser(userID);
                  }
                }
              );
              that.refresh().person();
              $(this).fadeOut();
              // 删除及时保存数据
              that.deleteSaveUsers(
                "layout/saveUserLayout?a=" + Math.random(),
                () => {
                  $vue.$Spin.hide();
                },
                $vue,
                "navigation"
              );
            });
          // 切换议题事件
          $("#divLayoutMainNextTopic,#divLayoutMainPrevTopic")
            .off()
            .on("click", function () {
              let topicID = $(this).data("topicid");
              if (topicID && topicID) {
                that.switchTopic(topicID, () => {
                  $vue.confirmModal = true;
                });
              }
            });
        },
        // 弹出框
        eventConfirm: function (type, objData) {
          if (objData) {
            $vue.$Modal[type](objData);
          }
        },
        // 提示框
        eventPrompt: function (msg, status) {
          switch (parseInt(status)) {
            case 0:
              $vue.$Message.success(msg);
              break;
            case 1:
              $vue.$Message.warning(msg);
              break;
            default:
              $vue.$Message.info(msg);
              break;
          }
        },
        // 终端人员等点击事件
        click: function (e, data) {
          let that = e || $vue.ControlCenter;
          let person = that.getPersonData(data.userID);
          $vue.userInfoModalTemp=person || data;
          $vue.userInfoModalTemp.eleType=data.eleType;

          // 获取终端信息
          let getNodeInfo = function () {
            $vue.$app
              .post("/node/getNodeInfo?r=" + Math.random(), {
                nodeId: data.pkid,
              })
              .then((response) => {
                if (response.data.code == 0) {

                  let nodeData = response.data.data;

                  if (nodeData.nodeDetailInfo.signalType == 3) {
                    nodeData.SignalType = ["1", "2"];
                  } else {
                    nodeData.SignalType = [nodeData.nodeDetailInfo.signalType==undefined?undefined:(nodeData.nodeDetailInfo.signalType).toString()];
                  }

                  $vue.$app
                    .post('/node/getRoomNodeInfo?r=' + Math.random(), {
                      nodeId: data.pkid,
                      roomNo: $vue.getMeetingRoomNo
                    })
                    .then(res => {
                      if (res.data.code == 0) {
                        $vue.nodeInfo = Object.assign(nodeData,res.data.data);
                        $vue.nodeInfoModal = !$vue.nodeInfoModal;
                      }
                    })

                  
                } else {
                  that.message(response.data.msg, response.data.code);
                }
              });
          };
          // 类型判断
          switch (data.eleType) {
            case 1: //单击终端
              getNodeInfo();
              break;
            case 2: // 单击座位
            case 3: // 单击人员
              $vue.userInfoModal=!$vue.userInfoModal;
              break;
            default:
              that.message("不可操作");
              break;
          }
        },
      }
    );
    this.$store.commit("setControlCenter",$vue.ControlCenter);
  },
  methods: {
    // 保存临时人员，让临时人员列表进行刷新
    saveTemporaryUser(){
      this.$refs.temporaryUserList.temporaryUserOpen(true);
    },
    // 关闭临时人员管理弹框,重置添加临时人员的变量
    closeTemporaryUser(){
      this.isTemporaryUser = false;
    },
    // 点击添加临时人员按钮
    changeTemporaryUser(isTemporaryUser,userInfo){
      if (userInfo) {
        this.userInfoModalTemp = userInfo;
      } else{
        this.userInfoModalTemp = {};
      }
      this.isTemporaryUser = isTemporaryUser;
      this.userInfoModal = !this.userInfoModal;
    },
    // 点击临时人员授权按钮
    temporaryUserOpen(){
      this.$refs.temporaryUserList.temporaryUserOpen();
    },
    // 根据会议id获取议题列表
    getTopicList(meetingInfo,callback){
      this.$app
        .post("/meetingTopic/topicList", { meetingId: meetingInfo.meetingID })
        .then(res => {
          if (res.data.code == 0) {
            if (res.data.data) {
              // 议题列表
              meetingInfo.topics = [];
              res.data.data.map((item)=>{
                meetingInfo.topics.push({
                  topicID: item.id,
                  topicStatus: item.status,
                  topicName: item.title,
                  topicDatums:[],
                })
                if (meetingInfo.meetingType == 2) {
                  // 议题数据-取当前进行中的议题
                  let progress = this.$store.state.app.enums.topicStatus.progress;
                  progress = progress == null ? 2 : progress;
                  if (item.status == progress) {
                    this.topicId = item.id;
                  }
                  this.isTemplate = true;
                }
              })
              
              if (callback) {
                callback(meetingInfo,this.leastUnit);
              }
            }
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    // 根据部门、搜索名称获取人员
    getUserData(data,searchVal){
      if (!data) {
        data = [ { id:null } ];
      }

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
                userID:item.pkid,
                encryptLevel:item.encryptLevel,
                encryptLevelText:item.encryptLevelText,
                disabled: item.userType == 64,    // 临时人员不可选择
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
          
          } else {
            //console.log(response.data.msg);
          }
        });
    },


    // 列表框-用户定位,用户及是否移动定位
    userPosFun(_userID,_scroll){
      // 定位显示动画
      var userDom=$("#divDefaultNodeArea div[user="+_userID+"]");
      if(!userDom.hasClass("posShowAn")){
        userDom.addClass("posShowAn");
        setTimeout(function(){
          var userDom=$("#divDefaultNodeArea div[user="+_userID+"]");
          if(userDom.hasClass("posShowAn")){
            userDom.removeClass("posShowAn");
          }
        },1000);
      }
      // 移动布局定位
      if(_scroll){
        var pDom=$("#divLayoutMainCenter");
        let tT=userDom.offset().top-pDom.offset().top-pDom.height()/2+pDom[0].scrollTop;
        let lT=userDom.offset().left-pDom.offset().left-pDom.width()/2+pDom[0].scrollLeft;
        pDom.animate({scrollTop:tT,scrollLeft:lT},300);
      }
    },
    // 列表框-参会人员列表框中拖出用户放下时
    userListBoxDrop(_props){
      var mPerson = dmControl.getPersonData(_props.userId);
      $("#divDefaultNodeArea div[user="+mPerson.userID+"]").removeClass("noShow");

      // 重计算位置
      dmControl.pdo().setPersonPst(mPerson.userID, {
        "pointX": _props.x-$("#divDefaultNodeArea").offset().left,
        "pointY": _props.y-$("#divDefaultNodeArea").offset().top
      });
      $("#divDefaultNodeArea div[data-type='user'][user="+mPerson.userID+"]").css({"top":mPerson.personLayout.pointY+"px","left":mPerson.personLayout.pointX+"px"});
    },
    // 人员选择添加完成
    addSelectUser(_data){
      if (_data && _data.length != 0) {
        this.okLoading = true;
        // 添加人员并返回对应人员的数据
        this.$app
          .post("/layout/addUserLayout?a=" + Math.random(), {
            meetingId: dmControl.meetingID,
            topicId: dmControl.topicID,
            userIds: _data,
            roomNo: this.getMeetingRoomNo,
          })
          .then((response) => {
            if (response.data.code == 0) {
              this.$Message.info("人员已添加");
              this.okLoading = false;
              this.addUserModal = false;
              // this.getUserData();
              //添加成功 会议下人员赋为true
              this.$store.commit("setIsMeetingRelatedUserId", true);
              this.ControlCenter.persons = this.ControlCenter.persons.concat(response.data.data);
              // 刷新
              this.ControlCenter.refresh().person();
              // 清空搜索内容与重置状态
              this.$refs.userListBox.noSearchUser();
            } else {
              dmControl.message(response.data.msg, response.data.code);
            }
          });
      } else {
        this.$Message.info("暂无人员添加");
        this.addUserModal = false;
        // this.getUserData();
      }



      return
      //添加成功 会议下人员赋为true
      this.$store.commit("setIsMeetingRelatedUserId", true);
      this.ControlCenter.persons = this.ControlCenter.persons.concat(_data);
      // 刷新
      this.ControlCenter.refresh().person();
      // 清空搜索内容与重置状态
      this.$refs.userListBox.noSearchUser();
    },
    // 列表框-编辑参会人员
    editUserFun(_this){
      var _data = {
        pkid: _this.pkid,
        nodeRelId: _this.nodeRelId,
        userID: _this.userID,
        eleType: _this.eleType,
        layoutMode: dmControl.layoutMode
      };

      dmControl.eventAction.click(dmControl, _data);
    },
    // 列表框-删除参会人员
    delUserFun(userArr){
      // 判断选择的数据值有效
      if (userArr.length) {
        // 删除人员
        this.$app
          .post('/layout/deleteUserLayout?a=' + Math.random(), {
            "meetingId": this.ControlCenter.meetingID,    // 会议ID
            "topicId": this.ControlCenter.topicID,      // 议题ID
            "userIds": userArr,            // 用户ID集合
            "roomNo": this.getMeetingRoomNo,
          })
          .then(response => {
            if (response.data.code == 0) {
              this.$Message.success('删除成功!');
              this.$refs.userSeletModal.handleClose(null,userArr)
              // 删除页面对象数据
              let data = dmControl.persons;
              for (var i = data.length - 1; i >= 0; i--) {
                if (("," + userArr.join(",") + ",").indexOf("," + data[i].userID + ",") >= 0) {
                  dmControl.persons[i].personLayout.pointX = 0;
                  dmControl.persons[i].personLayout.pointY = 0;
                  dmControl.persons[i].nodeID = 0;
                  dmControl.persons[i].nodeRelID = 0;
                  data.splice(i, 1);
                }
              }
              ;
              // 刷新
              dmControl.refresh().person();
              
              // this.getUserData();
            } else {
              this.ControlCenter.message(response.data.msg, response.data.code);
            }
          });
      } else {
        this.$Message.warning('未选择人员');
      }
    },

    changeRoom(value) {
      // 应用
      if (!$("#btnApply").is(":hidden")) {
        $("#btnApply").click();
      }
      this.roomNo = value;
      this.ControlCenter.refresh().all();
    },
    getRoomOptions(meetingId) {
      this.$app
        .post("/roomMeeting/meetingRoomList", { meetingId: meetingId })
        .then((res) => {
          if (res.data.code == 0) {
            this.roomList = res.data.data;
            // 判断是否是多会议室的配置
            if (this.multipleUnit && this.roomList.length > 0) {
              // 是则把多个会议室数组绑定到下拉框
              if (this.rooms) {
                this.rooms.push(this.roomList[0].roomNo);
              }
            } else {
              if (this.roomList.length < 1) {
                this.roomList.push({ roomNo: "0" });
              }
              // 不是则把单个会议室的编号绑定到变量中
              this.roomNo = this.roomList[0].roomNo;
              this.rooms.push(this.roomList[0].roomNo);
            }
          } else {
            this.$Message.info("getMeetingRooms请求失败！");
          }
        });
    },
    // 获取系统最小单位
    getLeastUnit(id) {
      var param={}
      param.businessConfigList=[{ 
        businessId:id, 
        configNos: [
          this.$store.state.configNos.meetingConfigNos.meeting_unit,
        ] 
      }]
      this.$app.post("/config", param).then(res => {
          var businessConfigList=res.data.data.businessConfigList
          if (res.data.code == 0 && businessConfigList.length>0) {
            businessConfigList.map((item)=>{
              switch (item.configNo) {
                // 会议最小单位
                case this.$store.state.configNos.meetingConfigNos.meeting_unit:
                    this.leastUnit = item.configValue;
                  break;
              
                default:
                  break;
              }
            })

          }
        })
    },

    // 下载资料
    downloadDatum(datumID) {},
    handleSubmit(num) {
      if (
        this.isTemplate ||
        this.roomList[this.roomList.length - 1].roomNo == this.rooms ||
        num == "prev"
      ) {
        this.skip(num);
      } else {
        if (num == "next") {
          if (this.roomList.length == 1) {
            this.skip(num);
          } else {
            for (var i = 0; i < this.roomList.length; i++) {
              if (this.roomList[i].roomNo == this.rooms) {
                this.rooms = this.roomList[i + 1].roomNo;
                this.changeRoom(this.roomList[i + 1].roomNo);
                return false;
              }
            }
          }
        }
      }
    },
    skip(num) {
      // 跳转到指定位置
      let stepTemp = this.$store.state.app.wizardStepNumTemp;
      if (stepTemp > this.stepNum) {
        // 事件监听到父级执行
        if (!$("#btnApply").is(":hidden")) {
          $("#btnApply").click();
        }
        this.$emit("submitFun", stepTemp);
      } else {
        // 事件监听到父级执行
        if (!$("#btnApply").is(":hidden")) {
          $("#btnApply").click();
        }
        this.$emit("submitFun", num);
      }
    },
  },
};
</script>
<style src="@/views/wzhcontrol/center.css"></style>
<style lang="less" scoped>

#layoutMeetingName, #layoutRoomName{
  cursor:default;
}
.noData {
  text-align: center;
  font-size: 16px;
  color: #aaa;
  padding-top: 10px;
}

#meetingModal {
  .ivu-modal-body {
    height: 600px;
    overflow-y: scroll;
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
    .meetingBox {
      margin: 16px 0;
      &:first-child {
        margin-top: 0;
      }
      &:last-child {
        margin-bottom: 0;
      }
      .meetingListLeft {
        font-size: 16px;
        text-align: center;
        color: #666;
      }
      .meetingLi {
        margin-left: 16px;
        padding: 16px;
        cursor: pointer;
        position: relative;
        &:hover {
          background: #f1f1f1;
        }
        .meetingListDiv {
          margin-bottom: 10px;
          .meetingListDivTitle {
            font-size: 16px;
            color: #666;
            white-space: nowrap;
            text-overflow: ellipsis;
            overflow: hidden;
            max-width: 315px;
            vertical-align: middle;
            display: inline-block;
          }
        }
        .li-line {
          width: 70%;
          border: 1px none #eee;
          border-bottom-style: solid;
          position: absolute;
          bottom: 0;
          left: 15%;
        }
      }
      .grey {
        color: #adadad;
        font-weight: bold;
        display: inline-block;
        width: 180px;
        i {
          margin-right: 5px;
          display: inline-block;
          vertical-align: middle;
        }
        span {
          margin-right: 5px;
          display: inline-block;
          vertical-align: middle;
        }
      }
    }
  }
}

.vertical-center-modal {
  display: flex;
  align-items: center;
  justify-content: center;
  .ivu-modal {
    top: 0;
  }
}

#divLayoutBottom {
  .divLayoutBottomRight,
  .divLayoutBottomLeft,
  .divLayoutBottomCenter {
    :global(.ivu-btn) {
      width: 100px !important;
    }
  }
}
#divLayoutTop{
  .divLayoutBottomCenter{
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }
}
</style>
