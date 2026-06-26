<template>
  <div id="controlpage">
    <meet-select></meet-select>
    <Card :shadow="false" id="meetingCenterCard">
      <div slot="title" id="divLayoutTop">
        <div class="divLayoutBottomLeft">
          <Button type="error" class="layoutBtn" v-show="false" id="btnDelete"
          >移出人员
          </Button
          >
        </div>

        <div class="divLayoutBottomCenter">
          <!-- 无会议，默认显示会议的第一个议题 -->
          <div v-show="!meetingInfo.topicName">
            <Spin fix>
              <div style="margin-top: -267px">
                <Icon
                  type="load-c"
                  size="18"
                  class="demo-spin-icon-load"
                  v-if="tips == '加载中控布局中'"
                ></Icon>
              </div>
              <div class="large" style="font-size: 45px">{{ tips }}</div>
            </Spin>
          </div>
          <!-- 有会议时 -->
          <div v-show="meetingInfo.topicName">
            <Tooltip placement="bottom" :transfer="true" :delay="500">
              <div slot="content" style="white-space: normal">
                <p>当前会议：{{ meetingInfo.meetingName }}</p>
                <p v-if="leastUnit == 'topic'">
                  当前议题：{{ meetingInfo.topicName }}
                </p>
              </div>
              <p
                id="layoutMeetingName"
                :style="{
                  'font-size': leastUnit == 'topic' ? '1.2em' : '1.6em',
                  color: leastUnit == 'topic' ? '#333' : '#1c2438',
                }"
                @click="meetingInfoModal = !meetingInfoModal"
              >
                <!--缩短名称-->
                <span>{{ formatTxtLen(meetingInfo.meetingName, 20) + setEncryptLevelText(meetingInfo.encryptLevel)}}</span>
                <a class="remarks" href="#" @click.stop="getRemarkList"
                >设备需求
                  <Icon type="ios-help-outline"></Icon
                  >
                </a>
                <!-- 会议状态 -->
                <Tag class="meetingState"></Tag>
              </p>
              <!-- 议题模式 -->
              <span v-show="leastUnit == 'topic'">
                <span id="layoutTopicName" @click="meetingInfoModal = !meetingInfoModal">
                  <!--缩短名称-->
                  <span>{{ formatTxtLen(meetingInfo.topicName, 20) }}</span>
                  <!-- 议题状态 -->
                  <Tag class="topicsState"></Tag>
                </span>
              </span>
            </Tooltip>
          </div>
        </div>

        <div class="divLayoutBottomRight">
          <Button
            type="primary"
            @click="temporaryUserOpen"
            v-if="isShowTemporaryUser && $misc.getSecrecySystem()"
          >临时人员管理
          </Button>
          <Button
            type="success"
            @click="selMeetingModal = !selMeetingModal"
            v-show="meetingList.length != 0"
          >切换会议
          </Button>
        </div>
      </div>

      <!-- 外框 -->
      <div id="divLayoutMain">
        <Tooltip
          :content="leastUnit=='topic'?'议题状态':'会议状态'"
          placement="top"
          style="position: absolute; right: 0%; z-index: 102"
        >
          <div id="divLayoutMainSta">
            <img src="" alt=""/>
          </div>
        </Tooltip>

        <!-- 用户列表 有会议有议题时显示 -->
        <userlist-box
          v-if="userListBoxStatus"
          v-show="meetingInfo.topicName"
          v-bind:layoutMode="layoutMode"
          @userPos="userPosFun"
          @addUser="addUserModal = !addUserModal"
          @importUser="morPathModal = !morPathModal"
          @autoSeat="rowSeatModal = true"
          @editUser="editUserFun"
          @delUser="delUserFun"
          @dragDrop="userListBoxDrop"
          :location="'control'"
          :leastUnit="leastUnit"
          :isShowFootBtn="isShowFootBtn"
          ref="userListBox"
        ></userlist-box>

        <!-- 布局框 -->
        <div id="divLayoutMainCenter">
          <!-- 布局 -->
          <!--<div id="divLayoutMainCenterDiv">
                <div id="divLayoutMainCenterDivBox">
                    <div id="divDefaultNodeArea"></div>
                </div>
              </div>-->
        </div>

        <!-- 切换议题按钮箭头 -->
        <Tooltip
          id="divLayoutMainPrevTopic"
          class="layoutBtn topicBtn"
          content="上一个议题"
          placement="top"
          :delay="500"
          :transfer="false"
          v-show="false"
        >
          <Icon size="35" type="ios-arrow-back"/>
        </Tooltip>

        <Tooltip
          id="divLayoutMainNextTopic"
          class="layoutBtn topicBtn"
          content="下一个议题"
          placement="top"
          :delay="500"
          :transfer="false"
          v-if="leastUnit == 'topic'"
          v-show="false"
        >
          <Icon size="35" type="ios-arrow-forward"/>
        </Tooltip>
      </div>

      <!-- 底部-按钮 -->
      <div
        id="divLayoutBottom"
        style="padding-top: 10px; margin-top: 10px; height: 32px"
      >
        <div class="divLayoutBottomLeft">
          <Radio-group
            v-model="layoutMode"
            type="button"
            @on-change="layoutModeFun"
          >
            <Radio label="0"><span>所有</span></Radio>
            <Radio label="1"><span>人员</span></Radio>
            <Radio label="2"><span>终端</span></Radio>
          </Radio-group>
          <Poptip trigger="hover" title="" >
            <div slot="content">
               <span >
            <b>选择：</b>空白区域拖动框选 / 按住CTRL点选及反选
          </span>
            </div>
              <Icon type="help-circled" color="#5cadff" size="18" style="margin-left: 5px;vertical-align: middle; cursor: pointer;"></Icon>
          </Poptip>
         
        </div>

        <div class="divLayoutBottomCenter" v-show="isShowFootBtn">
          <div
            class="meetingControlDiv"
            v-show="meetingInfo.meetingStatus == 1"
          >
            <div id="btnControlGroup">
              <Poptip
              style="text-align:left"
              confirm
              v-show="isRefreshTable" 
              title="请确认当前会议及人员排位，刷新后将实时更新至设备显示,请谨慎操作！"
              @on-ok="refreshTable"
              placement="top">
              <Button type="info">刷新桌牌</Button>
              </Poptip>
              <Button
                type="info"
                class="btnControl btnSendSignaModal"
                useType="1"
              >全升
              </Button
              >
              <Button
                type="info"
                class="btnControl btnSendSignaModal"
                useType="2"
              >全降
              </Button
              >
              <!--<Button type="info" class="btnControl btnSendSignaModal" useType="3">停止</Button>-->
              <Button type="info" class="btnControl btnNodeStartingUp"
              >全开
              </Button
              >
              <Button type="info" class="btnControl btnNodeShutDown"
              >全关
              </Button
              >
              <Poptip
                style="text-align:left;"
                confirm
                v-if="controlIsShow"
                title="您确认全重启？(平板会同步重启)"
                @on-ok="confirmRestart"
                @on-cancel="cancel">
                  <Button type="info" v-if="runningPadVersion!=''" class="btnControl btnNodeRestart">全重启</Button>
              </Poptip>
              <!-- <Poptip
                style="text-align:left;"
                confirm
                title="您确认离线文件全删除？"
                @on-ok="btnDelFile"
                @on-cancel="cancelDel">
                  <Button type="info" class="btnControl">离线文件全删除</Button>
                </Poptip> -->
                
            </div>
            <div id="btnControlSingle" style="display: none;">
              <Button
                type="info"
                class="btnControl btnSendSignaModal"
                useType="1"
              >上升
              </Button
              >
              <Button
                type="info"
                class="btnControl btnSendSignaModal"
                useType="2"
              >下降
              </Button
              >
              <!--<Button type="info" class="btnControl btnSendSignaModal" useType="3">停止</Button>-->
              <Button type="info" class="btnControl btnNodeStartingUp"
              >开机
              </Button
              >
              <Button type="info" class="btnControl btnNodeShutDown"
              >关机
              </Button
              >
              <Poptip
                style="text-align:left;"
                confirm
                title="您确认重启？"
                @on-ok="confirmRestart"
                @on-cancel="cancel">
                <Button type="info" v-if="runningPadVersion!=''" class="btnControl btnNodeRestart">重启</Button>
              </Poptip>
              <!-- <Poptip
                style="text-align:left;"
                confirm
                title="您确认离线文件删除？"
                @on-ok="btnDelFile"
                @on-cancel="cancelDel">
              <Button type="info" class="btnControl">离线文件删除</Button>
            </Poptip> -->
            </div>
          </div>
        </div>

        <div class="divLayoutBottomRight" v-show="isShowFootBtn">
          <Button type="primary" class="layoutBtn" v-show="false" id="btnApply"
          >排位应用
          </Button
          >
          <Button
            type="success"
            class="layoutBtn"
            v-show="false"
            style="float: right"
            :data-opt="meetingStateEnum.progress"
            id="btnStartMeeting"
          >开始会议
          </Button>
          <Button
            type="error"
            class="layoutBtn"
            v-show="false"
            style="float: right"
            :data-opt="meetingStateEnum.ended"
            id="btnCloseMeeting"
          >结束会议
          </Button>
        </div>
      </div>
    </Card>

    <!--会议详情弹框-->
    <modal-meeting-info
      :meetingInfoModal="meetingInfoModal"
      :getStatusObj="getStatusObj"
      :meetingInfo="meetingInfo"
      :leastUnit="leastUnit"
      @deleteDatum="deleteDatum"
    ></modal-meeting-info>

    <!--选择会议弹框-->
    <modal-meeting-change
      :selMeetingModal="selMeetingModal"
      :meetingList="meetingList"
      :meetingInfo="meetingInfo"
      :getStatusObj="getStatusObj"
      @switchMeeting="switchMeetingFun"
    ></modal-meeting-change>

    <!--人员信息弹框-->
    <modal-user-info
      :userInfoModal="userInfoModal"
      :userInfoModalTemp="userInfoModalTemp"
      :location="'control'"
      :meetingInfo="meetingInfo"
      :topicId="topicId"
      :leastUnit="leastUnit"
      @socketSend="socketSend"
      :isTemporaryUser="isTemporaryUser"
      @saveTemporaryUser="saveTemporaryUser"
    ></modal-user-info>

    <!--终端信息弹框-->
    <modal-node-info :nodeInfoModal="nodeInfoModal" :nodeSystemList="nodeSystemList" :nodeInfo="nodeInfo" :nodeIconList="nodeIconList">
    </modal-node-info>

    <!--添加人员弹框-->
    <!-- <modal-user-select
      :addUserModal="addUserModal"
      @addSelectUser="addSelectUser"
    ></modal-user-select> -->

    <userSeletModal
      ref="userSeletModal"
      :peopleModal="addUserModal"
      @module-colse="addUserModal = false"
      @multiple-end="addSelectUser"
      componentType="multiple"
      :modelUserData="modelUserData"
      @getUserData="getUserData"
      :okLoading="okLoading"
      :notDelUserData="personList"
      :isShowStyle="true"
      >
    </userSeletModal>

    <!-- 临时人员授权 -->
    <TemporaryUserList
      ref="temporaryUserList"
      :topicId="topicId"
      :topicList="topicList"
      @changeTemporaryUser="changeTemporaryUser"
      @closeTemporaryUser="closeTemporaryUser"
      :meetingInfo="meetingInfo">

    </TemporaryUserList>
    <!--自动排位弹框-->
    <Modal
      :mask-closable="false"
      v-model.trim="rowSeatModal"
      title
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
        >自动排位
        </Button
        >
        <Button
          type="primary"
          @click="
            (v) => {
              ControlCenter.autoSeat(true);
              rowSeatModal = false;
            }
          "
        >全部排位
        </Button
        >
      </div>
    </Modal>

    <!-- 调换入座提示 -->
    <Button id="#openMoveModal" @click="openMoveModal" v-show="false"></Button>
    <Modal
      :mask-closable="false"
      v-model.trim="moveModal"
      title
      class-name="vertical-center-modal"
    >
      <div style="font-size: 14px">
        <p style="margin: 10px 0 5px 0">
          <b>调换入座</b>：位置上的人员会离开位置，拖动的人员将入座。
        </p>
        <p><b>入座移位</b>：拖动的人员将入座，位置上的人员依次往后移。</p>
      </div>
      <div slot="footer">
        <Button type="text" id="cancelMove">取消</Button>
        <Button type="info" id="moveChange">调换入座</Button>
        <Button type="primary" id="moveOut">入座移位</Button>
      </div>
    </Modal>

    <!-- 要控制的设备类型 -->
    <Modal :mask-closable="false" width="360" v-model="deviceModal">
      <div style="text-align: center">
        <p>{{ deviceTitle }}</p>
      </div>
      <div slot="footer" style="text-align: center">
        <Button type="info" class="btnSendSignal" @click="btnSendSignal('rise')"
        >升降机
        </Button
        >
        <Button
          type="info"
          class="btnSendSignal"
          v-if="liftConfig.indexOf('2') > -1 && deviceAction != 'stop'"
          @click="btnSendSignal('straw')"
        >麦秆
        </Button
        >
        <Button
          type="info"
          class="btnSendSignal"
          v-if="liftConfig.indexOf('3') > -1"
          @click="btnSendSignal('table')"
        >桌牌
        </Button
        >
        <Button
          type="info"
          class="btnSendSignal"
          v-if="liftConfig.indexOf('0') > -1"
          @click="btnSendSignal('all')"
        >全部设备
        </Button
        >
      </div>
    </Modal>

    <!-- 导入人员 -->
    <import-user
      :morPathStatus="morPathModal"
      :meetingID="ControlCenter.meetingID"
      :topicID="ControlCenter.topicID"
      @importEnd="importUserEnd"
    ></import-user>

    <!--提醒开始会议-->
    <Modal
      :mask-closable="false"
      v-model="confirmStartModal"
      width="360"
      class-name="vertical-center-modal"
    >
      <p slot="header">
        <Icon type="android-alert" size="20" color="#f90"></Icon>
        <span style="font-size: 16px">提示：</span>
      </p>
      <div id="promptText" style="text-indent: 28px; padding: 0 18px; font-size: 14px">
        当前会议室有会议正在占用中，是否确认开始当前会议并结束 “{{ meetingNamas.join(",") }}” 会议。
      </div>
      <div slot="footer">
        <Button type="text" @click="confirmStartModal = false">关闭</Button>
        <Button type="primary" :loading="checkLoading" @click="getBoardroomCheck(checkOptState, true, true)"
        >确定
        </Button
        >
      </div>
    </Modal>

    <!--开始或者预开始会议-->
    <Modal
      :mask-closable="false"
      v-model="confirmStartOrPrepareModal"
      width="360"
      class-name="vertical-center-modal"
    >
      <p slot="header">
        <Icon type="android-alert" size="20" color="#f90"></Icon>
        <span style="font-size: 16px">提示：</span>
      </p>
      <div style="text-indent: 28px; padding: 0 18px; font-size: 14px">
        您选择的会议开始时间距离现在还比较早，您可以选择预开始或者开始会议 “<b
        id="prepareMeetingName"
      ></b
      >” 。
      </div>
      <div slot="footer">
        <Button type="warning" @click="getBoardroomCheck(meetingStateEnum.prepare)">预开始</Button>
        <Button type="primary" @click="getBoardroomCheck(meetingStateEnum.progress, true)"
        >开始
        </Button
        >
      </div>
    </Modal>

    <!-- 查看设备备注 -->
    <Modal
      id="publicModal"
      :width="'550px'"
      v-model="remarkBol"
      title="会议设备列表"
      @on-ok="remarkBol = false"
      @on-cancel="remarkBol = false"
      footer-hide
    >
      <template v-for="(item, index) in remarkList">
        <div :key="index" class="publicBox">
          <Avatar
            :src="item.uploadUrl + item.img"
            class="publicImg"
            size="small"
          />
          <Tooltip class="publicName" :content="item.nodeName" placement="top">
            {{ item.nodeName }}
          </Tooltip>
        </div>
      </template>
      <template v-if="remarkList.length == 0">
        <p style="margin-bottom: 10px; font-weight: bold; text-align: center">
          暂无设备
        </p>
      </template>
    </Modal>
    <!-- 控制门牌开机关机   -->
    <!-- <Modal
      :mask-closable="false"
      v-model="doorShow"
      title="请控制当前门牌设备的开机关机"
      class-name="vertical-center-modal"
      :width="'300px'"
    >
      <div class="modalBtns">
        <Button type="info" @click="openDoor(true)">开启设备</Button>
        <Button type="error" @click="openDoor(false)">关闭设备</Button>
        <Button type="ghost" @click="previewDoor">预览</Button>
      </div>
      <div slot="footer" style="display: none"></div>
    </Modal> -->
    <Modal
      :mask-closable="false"
      v-model="doorShow"
      title="预览门牌"
      class-name="vertical-center-modal"
      width="992"
    >
    <template> 
          <div class="doorIframe">
            <iframe :src="doorplateSrc" style="height:1080px; width:1920px;margin:0;border:0;"> </iframe>
          </div>
          <div class="doorBootom">
            <span>门牌展示效果，非实时，展示为主</span>
            <div class="doorBtns">
            <Button type="info" style="margin-right:10px ;" @click="openDoor(true)">开启设备</Button>
            <Button type="error" @click="openDoor(false)">关闭设备</Button>
          </div>
          </div>
    </template>
    <div slot="footer" style="display: none"></div>
    </Modal>
    
  </div>
</template>

<script>

// 业务逻辑
import {MeetingControl} from './js/MeetingControl';
// 设备控制
import DeviceController from './js/DeviceController';
// 会议室选择
import MeetSelect from '@/components/meet-modelsel/meetModeSel';
// 参会用户列表
import UserlistBox from './component/userlistbox';
// 终端信息框
import ModalNodeInfo from './component/modalnodeinfo';
// 导入人员
import ImportUser from './component/importuser';
// 会议信息
import ModalMeetingInfo from './component/modalmeetinginfo';
// 会议切换
import ModalMeetingChange from './component/modalmeetingchange';
// 用户信息
import ModalUserInfo from './component/modaluserinfo';
// 人员选择
import ModalUserSelect from './component/modaluserselect';
// 人员选择弹框
import userSeletModal from "@/components/userSelet-modal/userSeletModal"
// 临时人员授权
import TemporaryUserList from './component/temporaryUserList';

export default {
  components: {
    MeetSelect,
    UserlistBox,
    ModalNodeInfo,
    ImportUser,
    ModalMeetingInfo,
    ModalMeetingChange,
    ModalUserInfo,
    ModalUserSelect,
    TemporaryUserList,
    userSeletModal
  },
  computed: {
    // 业务逻辑对象
    ControlCenter() {
      return this.$store.state.app.ControlCenter || {meetingID: 0, topicID: ""};
    },
    // 会议室编号
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },

	  // 已选人员
    personList() {
      return this.$store.state.app.ControlCenter
        ? this.$store.state.app.ControlCenter.persons || []
        : [];
    },

    setEncryptLevelText(){
      return val =>{
        var encryptLevel = val;
        var encryptLevelName=''
        this.$store.commit("judgeMeetLevel", {vm:this,encryptLevel:encryptLevel,callback:(name)=>{
          encryptLevelName=name
        }} );
        return encryptLevelName? " (" + encryptLevelName + ")" : "";
      }
    },
  },
  data() {
    return {
      isShowTemporaryUser:false,    //是否显示临时人员按钮
      isShowFootBtn:false,      // 是否显示底部按钮
      hasAluminum: false,// 当前会议室是否设置的是全铝款升降命令
      isRefreshTable: false, // 是否显示刷新桌牌按钮
      ajaxUrl: ajaxUrl,            // 服务路径
      doorplateSrc:null,
      doorMac:'',
      remarkBol: false,            // 设备是否显示布尔变量
      remarkList: [],             // 设备需求集合
      remarkIds:[],               // 设备需求ids

      beforeMeetingId: null,       // 开始下一会议时，记录前一会议Id
      tips: "加载中控布局中",       // 过渡加载提示
      refreshTime: null,           // 记录会议刷新时间，防止频繁刷新过快

      liftConfig: ["1"],          // 全部0，1升降器，2麦秆，3桌牌

      // 会议详情
      meetingInfo: {
        meetingID: '',             // 会议ID
        meetingName: '',          // 会议名称
        topicName: '',            // 当前议题名称
        meetingTime: '2021-09-05 16:55 - 18:21',
        creator: '',              // 创建人
        meetingStatus: 0,         // 当前会议状态
        topics: []                // 当前会议的议题集合
      },
      // 会议集合列表，切换会议时使用
      meetingList: [
        {
          meetingDate: '2018-10-01',
          week: '星期一',
          meetings: [
            {
              meetingName: '席媒智能会议室建设方案讨论会',
              meetingStatus: '1',
              meetingID: '0',
              meetingTime: '18:49 ~ 21:49',
              creator: '管理员'
            }
          ]
        }
      ],
      // 终端信息
      nodeInfo: {
        SignalType: [],
      },
      doorShow: false,                   // 控制门牌页面显示与隐藏
      doorNodeRelId: '',                 // 控制门牌的设备id

      userInfoModalTemp: {},             // 点击人员\椅子等后的变量- 用户信息框
      topicId: "",                       // 当前进行中的议题id
      meetSat: "/static/img/p1.png",     // 会议状态的图片
      layoutMode: '0',                   // 当前选择模式，0所有，1人员，2终端

      userListBoxStatus: false,          // 显示用户列表窗口
      morPathModal: false,              // 人员导入选择跳转模态框
      moveModal: false,                  // 人员调换位置入座、移座模态框
      meetingInfoModal: false,          // 会议详情框
      selMeetingModal: false,           // 切换会议框
      userInfoModal: false,             // 用户信息框
      nodeInfoModal: false,             // 终端信息框
      addUserModal: false,              // 添加参会人员框
      rowSeatModal: false,              // 自动排位框
      confirmStartModal: false,         // 会议占用提示框
      confirmStartOrPrepareModal: false, // 提前开始确认框
      checkLoading:false,

      deviceModal: false,               // 升降等选择设备对话框
      deviceTitle: '',                  // 升降等设备控制选择对话框标题
      deviceAction: '',                 // 设备用途 rise=上升|decline=下降|stop=停止

      isPrepare: false,                  // 会议预开始状态
      leastUnit: 'meeting',             // 系统最小单位，会议meeting或议题Topic
      isFrequently:true,                //频繁点击
      runningPadVersion:"" ,           //pad运行系统
	  
      
      modelUserData: [],                // 人员选择器人员数据
      okLoading:false,                  // 人员选择器加载Loading
      controlIsShow:false,               //可立控（mdm）开关
	    pageSize:200,    
      nodeSystemList:[],                // 系统操作类型
      meetingStateEnum:{},              // 会议预开始、开始、结束状态
      meetingRoomNos:[],                // 会议所关联的会议编号
      progressMeetingIds:[],            // 进行中的会议id
      meetingNamas:[],                  // 进行中会议名称
      checkOptState:1,                  // 会议室占用时预开始会议或者开始会议的状态
      isloadUserList:false,             // 初次进入时请求完中控人员数据后不去请求全部人员
      isInitAudioObj:true,              // 是否初次进入时播放语音播报
      resizeTime:null,                  // 窗口改变时重新加载桌子布局延时器
      nodeIconList:[],                  // 终端图标
      chairIconList:[],                 // 座位图标
      topicList:[],                     // 用来存储议题信息

      isTemporaryUser:false,            // 高等级系统下添加临时人员
  };
  },
  created() {
    let emums = JSON.parse(sessionStorage.getItem("emums"));
    this.meetingStateEnum = emums.meetingStatus;
    // 获取系统操作类型
    this.$app.post("/meeting-control/system-list", {}).then(res => {
      if (res.data.code == 0) {
        this.nodeSystemList = res.data.data;
      }
    })
    // 获取会议室的升降配置
    this.$app.post("/meeting-control/get-room-info-by-id", {pkid: this.$store.state.app.meetingRoomId}).then(res => {
      if (res.data.code == 0) {
        if (res.data.data.ext1 != "") {
          this.liftConfig = res.data.data.ext1.split(",");
        }
        
        // 判断配置桌牌字段数据有效
        if (res.data.data.hasTableConfig) {
          this.isRefreshTable = res.data.data.hasTableConfig;
        }
        this.runningPadVersion = res.data.data.runningPadVersion
        // 判断配置是否是全铝款升降命令字段数据有效
        if (res.data.data.hasAluminum) {
          this.hasAluminum = res.data.data.hasAluminum;
        }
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
    let emums = JSON.parse(sessionStorage.getItem('emums'));
    this.controlSwitch()
    this.$store.commit("setNowVue", this);
    var $vue = this;
      //呼叫服务播放提示音
      // var audioObj = document.createElement('audio');
      // audioObj.src = '/static/alert.mp3';
      // audioObj.addEventListener(
      //   'ended',
      //   function () {
      //     audioObj.pause();
      //   },
      //   false
      // );
      // this.$store.commit("setAudioObj", audioObj);

      // 获取会议列表
      this.initMeetingList();

      // 初始化
      window.dmControl = null;

      /*会议中控对象*/
      let ControlCenter = new MeetingControl(
        document.getElementById('divLayoutMainCenter'),
        {
          // 会议ID
          meetingID: this.$route.query.id || 0,
          // 议题ID
          topicID: "",
          // 默认模式，非布局、非点选、人员控制、终端控制
          layoutMode: {layout: false, select: false, person: true, control: true},
          // 按钮-移出人员-不离开会议
          btnDelete: document.getElementById('btnDelete'),
          // 按钮-应用-保存排座
          btnApply: document.getElementById('btnApply'),
          // 按钮-控制-升降开关
          btnControl: document.getElementsByClassName('btnControl'),
        },
        {
          /* 加载布局背景 */
          eventImgLoad: function (e, callback) {
            callback();
          },
          /* 加载终端布局数据，各类图标方案 */
          eventNodeLoad: function (e, callback) {
            let that = e;

            // 获取终端相关图标
            $vue.$app
              .post("/meeting-control/room-node-layout-list?a=" + Math.random(), { })
              .then((res) => {
                if (res.data.code == 0) {

                  $vue.$app
                    .post('/meeting-control/get-node-layout?a=' + Math.random(), { roomNo: $vue.getMeetingRoomNo })
                    .then(response => {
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
                          that.message(response.data.msg, response.data.code);
                        }
                      } catch (e) {
                      }
                    });
                }
              })

          },
          /* 加载会议数据 */
          eventMeetingLoad: function (e, callback) {
            let that = e;
            //隐藏所有按钮
            $('.layoutBtn').hide();

            $vue.$app
              .post('/meeting-control/get-meeting-info?a=' + Math.random(), {
                meetingID: that.meetingID,
                roomNo: $vue.getMeetingRoomNo
              })
              .then(async response => {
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

                  // 获取这个会议关联的会议室编号
                  $vue.meetingRoomNos = response.data.data.meetingRoomNos;
                  // 保存会议密级
                  if (response.data.data.encryptLevel) {
                    localStorage.setItem("encryptLevel",response.data.data.encryptLevel);
                  }
                  // 赋值设备ids
                  $vue.remarkIds = response.data.data.publicNodeIds;
                  // 获取会议最小单位
                  await $vue.getLeastUnit(response.data.data.meetingID);
                  // 议题数据-取当前进行中的议题
                  await $vue.getTopicList(response.data.data,callback);
                } else {
                  that.message('请重新选择会议！', response.data.code);
                  $vue.tips = "当前会议室没有您可操作的会议";
                }
              });
          },
          /* 加载人员数据 */
          eventPersonLoad: function (e, callback) {
            let that = e;
            $vue.$app
              .post('/meeting-control/get-user-layout?a=' + Math.random(), {
                meetingID: that.meetingID,
                topicID: that.topicID,
                roomNo: $vue.getMeetingRoomNo,
              })
              .then(response => {
                try {
                  if (response.data.code == 0) {
                    if (callback) {

                      response.data.data.map((item,index)=>{
                        item.pkid=item.userID
                      })

                      // 保存初始人员数据
                      e.initPersons = $.extend(true, [], response.data.data);
                      // 显示人员列表浮动框
                      $vue.userListBoxStatus = true;
                      callback(response.data.data);
                      if ($vue.isloadUserList) {
                        // 获取弹框人员
                        // $vue.getUserData();
                      }
                      $vue.isloadUserList = true;
  
                      // 是否有呼叫提醒
                      let isCallAudio = false;
                      // 呼叫人员ids
                      let callUserIds = [];
                      response.data.data.map((item)=>{
                        if (item.objectState.ECall == 1) {
                          isCallAudio = true;
                          callUserIds.push(item.userID);
                        }
                      })
                      // isInitAudioObj 只第一次进入时进行语音播报
                      if (isCallAudio && $vue.isInitAudioObj) {
                        $vue.isInitAudioObj = false;
                        // 语音播报
                        $vue.$store.state.app.audioObj.play();
                        // 人员闪动
                        callUserIds.map((item)=>{
                          $("#divDefaultNodeArea").children("div[data-type='chair'][user=" + item + "]").children("div:first").addClass("call");
                        })
                      }

                    }
                  } else {
                    //console.log(response.data.msg);
                  }
                } catch (e) {
                }
              });
          },
          /*布局图片加载完成 - 调整大小*/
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
                ControlCenter.loadBgImg(function (e) {
                  // 加载数据
                  ControlCenter.Refreshs(e,)
                })
              }, 500);
            })

            //窗体高度
            $('#divLayoutMainCenter').css({height: $('body').height() - 301 + 'px'});
            // 根据桌子图片大小进行中间样式绑定，判断桌子是否小于当前可视大小
            var layoutBox = $('#divLayoutMainCenterDivBox');
            layoutBox.removeClass();
            if (layoutBox.height() >= $('#divLayoutMainCenter').height()) {
              layoutBox.addClass('bigImg');
            } else {
              layoutBox.addClass('smallImg');
            }
          },
          //输出会议信息
          callback_meetingback: function (e) {
            var that = e;
            // 页面信息
            var meetingInfo = that.meetingInfo;
            that.meetingID = meetingInfo.meetingID;

            localStorage.setItem("currentMeetingId", that.meetingID);

            $.extend($vue.meetingInfo, meetingInfo);
            // 会议进行中 开始会议按钮
            if (meetingInfo.meetingStatus == 1) {
              $('#btnCloseMeeting').show();
              $('#btnStartMeeting').hide();
            } else {
              $('#btnStartMeeting').show();
              $('#btnCloseMeeting').hide();
            }
            if (meetingInfo.meetingID == "") {
              that.message('该会议室无会议！', 1);
              $vue.tips = "当前会议室没有您可操作的会议"
            } else {
              if (meetingInfo.topics.length == 0) {
                that.message('该会议无议题！', 1);
                that.tips = "当前会议室没有您可操作的会议"
              } else {
                if (!that.topicID) {

                  // 议题数据-取当前进行中的议题
                  let progress = $vue.$store.state.app.enums.topicStatus.progress;
                  progress = progress == null ? 2 : progress;
                  meetingInfo.topics.map((item)=>{
                    // 取当前进行中的议题
                    if (item.topicStatus == progress) {
                      that.topicID = item.topicID;
                      $vue.meetingInfo.topicName = item.topicName;
                    }
                  })
                  if (that.topicID) {
                    that.switchTopic(that.topicID, () => {});
                    return
                  }

                  // 如果没有进行中的议题，取第一个议题
                  that.topicID = meetingInfo.topics[0].topicID;
                  $vue.meetingInfo.topicName = meetingInfo.topics[0].topicName;
                  $('#divLayoutMainPrevTopic').hide();
                  if (meetingInfo.topics.length > 1) {
                    $('#divLayoutMainNextTopic')
                      .show()
                      .data('topicid', meetingInfo.topics[1].topicID);
                  } else {
                    $('#divLayoutMainNextTopic').hide();
                  }
                } else {
                  // 切换议题按钮显示判断
                  $.each(meetingInfo.topics, function (index, item) {
                    if (item.topicID == that.topicID) {
                      $vue.meetingInfo.topicName = item.topicName;
                      if (index - 1 < 0) {
                        $('#divLayoutMainPrevTopic').hide();
                      } else {
                        $('#divLayoutMainPrevTopic')
                          .show()
                          .data('topicid', meetingInfo.topics[index - 1].topicID);
                      }
                      if (index + 1 == meetingInfo.topics.length) {
                        $('#divLayoutMainNextTopic').hide();
                      } else {
                        $('#divLayoutMainNextTopic')
                          .show()
                          .data('topicid', meetingInfo.topics[index + 1].topicID);
                      }
                    }
                  });
                }
              }
            }
          },
          /*布局加载完成*/
          callback_load: function (e) {
            let that = e;
            // 全局中控对象
            window.dmControl = e;
            // 非终端布局
            if (!that.layoutMode.layout) {

              // 监听Ctrl按下放开，用于选择
              $(document).off("keydown keyup").on("keydown", function (e) {
                let keycode = e.keyCode || e.which;
                if (keycode == 17) {
                  that.layoutMode.select = true;
                }
              }).on("keyup", function (e) {
                let keycode = e.keyCode || e.which;
                if (keycode == 17) {
                  that.layoutMode.select = false;
                }
              })

              // 设备全升全降 || 设备单控
              if ($("div.selected[data-type='node'],div.selected[data-type='equip']").length > 0) {
                $('#btnControlGroup').hide();
                $('#btnControlSingle').show();
              } else {
                $('#btnControlGroup').show();
                $('#btnControlSingle').hide();
              }
            }
          },
          /*绑定页面按钮事件*/
          bindEvent: function (e) {
            let that = e;

            //升降停 显示选择设备对话框
            $(".btnSendSignaModal")
              .unbind("click")
              .click(function () {
                //根据下标获取发送的命令
                var commands = [null, "上升", "下降", "停止"];
                var uses = [null, "rise", "decline", "stop"];
                var useType = $(this).attr("useType");

                $vue.deviceTitle = "请选择您要" + commands[useType] + "的设备";
                if (useType == "3") {
                  $vue.deviceTitle += "(麦秆无法停止)";
                }
                $vue.deviceAction = uses[useType];

                //$vue.setParams();

                //判断是否只有升降机，如果只有升降机，那么不需要弹出选择按钮 @yhb @date 2019-4-4
                if (
                  $vue.liftConfig.length == 0 ||
                  ($vue.liftConfig.length == 1 && $vue.liftConfig[0] == "1")
                ) {
                  $vue.btnSendSignal("rise");
                } else {
                  $vue.deviceModal = true;
                }
                //默认控制升降机
              });

            //开机
            $(".btnNodeStartingUp")
              .unbind("click")
              .click(function () {
                //获取选中的终端
                var nodeIds = [];

                //获取选中的终端
                $("#divDefaultNodeArea")
                  .find(".selected")
                  .each(function () {
                    nodeIds.push($(this).attr("keyval"));
                  });

                DeviceController.starting(nodeIds, $vue.getMeetingRoomNo, (res) => {
                  if (res.code == 0) {
                    $vue.$Message.success("命令发送成功！");
                  } else {
                    $vue.$Message.error(res.msg);
                  }
                });
              });

            //关机
            $(".btnNodeShutDown")
              .unbind("click")
              .click(function () {
                // //获取选中的终端
                // var nodeRelIds = [];

                // //获取选中的终端
                // $("#divDefaultNodeArea")
                //   .find(".selected")
                //   .each(function () {
                //     nodeRelIds.push($(this).attr("keyval"));
                //   });

                $vue.$Message.success("命令发送成功！");

                //获取选中的终端
                var nodeIds = [];

                //获取选中的终端
                $("#divDefaultNodeArea")
                  .find(".selected")
                  .each(function () {
                    nodeIds.push($(this).attr("keyval"));
                  });
                // 先客户端发送命令关机，提示客户端关闭程序进行关机
                if (nodeIds.length > 0) {
                  // 发送关机命令
                  $vue.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                    "nodeShutdown",
                    null,
                    $vue.$store.state.app.meetingRoomNo,
                    null,
                    nodeIds,
                    null,
                    null,
                    "Allow"
                  );
                } else {
                  const clientType = $vue.$store.state.app.enums.clientType;
                  $vue.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                    "nodeShutdown",
                    null,
                    $vue.$store.state.app.meetingRoomNo,
                    null,
                    null,
                    null,
                    [clientType.ELEVATOR,clientType.PAD,clientType.ELEVATOR_BIG_SCREEN, clientType.PAD_BIG_SCREEN],
                    "Allow"
                  );
                }
                // 增加定时发送调用服务器执行关机,防止客户端没有启动，直接使用TCP关机
                setTimeout(function () {
                  // 调用服务器执行关机
                  DeviceController.shutdown(nodeIds, $vue.getMeetingRoomNo, (res) => {
                    if (res.code == 0) {
                      
                    } else{
                      // $vue.$Message.error({
                      //   content: res.msg,
                      //   duration: 5,
                      // });
                    }
                  });
                }, 10000);
              });
            /*保存人员布局*/
            $('#btnApply')
              .unbind('click')
              .click(function () {
                const clientType = $vue.$store.state.app.enums.clientType;
                that.saveLayoutUsers(
                  'layout/saveUserLayout?a=' + Math.random(),
                  (initData, editData) => {
                    // 取实际终端绑定发生变化的nodeID
                    let nodeRelIDs = editData.filter(data => (data.os == "EDIT_" || data.os == "ADD_") && data.nodeID != 0).map(data => data.nodeID);
                    // 查找换座位人员
                    let move = [];
                    editData.forEach(edit => {
                      if (edit.os == "EDIT_" && edit.nodeID != 0) {
                        let editUser = null;
                        let initUser = null;
                        let isExist = false;
                        initData.forEach(init => {
                          if (edit.userID == init.userID && edit.nodeID != init.nodeID) {
                            editUser = edit;
                            initUser = init;
                          }
                          if (edit.nodeID == init.nodeID) {
                            isExist = true;
                          }
                        });
                        if (editUser != null && initUser.nodeID != 0 && !isExist) {
                          move.push(editUser.userID);
                        }
                      }

                    });
                    // 取有变化的所有终端入座的nodeID
                    let nodeIDs = editData.filter(data => data.os != "INIT" && data.nodeID != 0).map(data => data.nodeID);
                    let nodeData = editData.filter(data => data.os != "INIT" && data.nodeID != 0).map(data => data);
                    let userIDs = editData.filter(data => (((data.os == "EDIT_" && nodeRelIDs.indexOf(data.nodeID) == -1) || data.os == "DEL_") && data.userID != 0) || (move.length > 0 && move.indexOf(data.userID) > -1)).map(data => data.userID);
                    // 如果添加新的人员进入会议那么告诉pad，让pad刷新选人页面
                    setTimeout(function () {
                      $vue.socketSend({type: 'userSelectList', data: null, userID: null, nodeID: null});
                    }, 1000);
                    // 进行中或预开始会议情况下
                    // 会议模式，当前会议或当前议题下才发命令
                    if (($vue.meetingInfo.meetingStatus == 1 || $vue.meetingInfo.meetingStatus == 5) && ($vue.leastUnit == emums.meetingSource.MEETING || $vue.topicId == e.topicID)) {
                      var sendUserFun = function () {
                        if (userIDs.length > 0) {
                          $vue.socketSend({
                            type: 'userLeave',
                            data: {"userIds": userIDs,"topicUserIds":userIDs},
                            userID: userIDs,
                            nodeID: null
                          });
                        }
                        if (nodeIDs.length > 0) {
                          setTimeout(() => {
                            $vue.socketSend({
                              type: 'userSeat',
                              data: {"nodeIds": nodeIDs,"nodeData": nodeData},
                              userID: null,
                              nodeID: nodeIDs,
                              client: [clientType.ELEVATOR, clientType.TEA_ROOM, clientType.WAIT_ROOM, clientType.PAD]
                            });
                          }, 1000)
                        }
                      };
                      if ($vue.refreshTime != null && new Date().getTime() - $vue.refreshTime < 4000) {
                        $vue.$Message.info("刷新终端过快，4秒后将刷新该终端");
                        setTimeout(function () {
                          sendUserFun();
                          $vue.refreshTime = null;
                        }, 4000)
                      } else {
                        sendUserFun();
                      }
                    }
                    // 议题模式，非当前议题下
                    else if (($vue.meetingInfo.meetingStatus == 1 || $vue.meetingInfo.meetingStatus == 5) && $vue.leastUnit == "topic" && $vue.topicId != e.topicID) {
                      // 如果议题模式修改了其他议题的人员信息==>入座、离座
                      let addUserIDs = editData.filter(data => data.os == "ADD_").map(data => data.userID);
                      // 离座命令
                      if (userIDs.length > 0) {
                        $vue.socketSend({
                          type: 'topicModelUserLeave',
                          data: {"userIds": userIDs},
                          userID: userIDs,
                          nodeID: null
                        });
                      }
                      // 入座命令
                      if (addUserIDs.length > 0) {
                        setTimeout(() => {
                          $vue.socketSend({
                            type: 'topicModelAddUsers',
                            data: {"addUserIDs": addUserIDs},
                            userID: null,
                            nodeID: nodeRelIDs
                          });
                        }, 200)
                      }
                    }
                    // 主持人id集合
                    var compereUserIds = editData
                      .filter((data) => data.isMeetingHost && data.nodeRelID)
                      .map((data) => data.nodeRelID);
                    // 发送中控布局到客户端页面主持人中控布局中刷新
                    if (compereUserIds.length > 0) {
                      // 刷新客户端页面主持人中控布局
                      $vue.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                        "refreshControlLayout",
                        {compereUserIds: compereUserIds},
                        null,
                        that.meetingID,
                        null,
                        compereUserIds,
                        [clientType.ELEVATOR],
                        "Allow"
                      );
                    }
                    $vue.$Spin.hide();
                    $vue.$refs.userListBox.noSearchUser();
                  },
                  $vue,
                  'control'
                );
              });
            /*移除人员事件*/
            $('#btnDelete')
              .off()
              .on('click', function () {
                $.each(
                  $('div.selected[data-type=\'user\'],div.selected[data-type=\'chair\'][user!=\'0\']'),
                  function (index, item) {
                    let userID = $(this).attr('user');
                    if (userID) {
                      that.treatData().delUser(userID);
                    }
                  }
                );
                that.refresh().person();
                $(this).fadeOut();
              });
            /*切换议题事件*/
            $('#divLayoutMainNextTopic,#divLayoutMainPrevTopic')
              .off()
              .on('click', function () {
                let topicID = $(this).data('topicid');
                if (topicID && topicID) {
                  that.switchTopic(topicID, () => {
                    $vue.confirmModal = true;
                  });
                }
              });
            /*开始、结束会议事件*/
            $('#btnStartMeeting,#btnCloseMeeting')
              .off()
              .on('click', function () {
                // 1开始，2结束
                var opt = $(this).data('opt');
                //是否点击的是开始会议
                var isStartMeeting = $("#btnStartMeeting").css("display") == "block";
                if (opt) {
                  let emums = JSON.parse(sessionStorage.getItem("emums"));
                  
                  if ($vue.meetingInfo.meetingStatus == emums.meetingStatus.canceled) {
                    return $vue.$Message.error("会议进行中失败，当前会议处于已取消状态");
                  }

                  if (opt == emums.meetingStatus.progress && $vue.meetingInfo.meetingStatus == emums.meetingStatus.SHZ) {
                    return $vue.$Message.error("会议进行中失败，当前会议处于审核中状态");
                  }
                  if (opt == emums.meetingStatus.progress && $vue.meetingInfo.meetingStatus == emums.meetingStatus.SHJJ) {
                    return $vue.$Message.error("会议进行中失败，当前会议处于审核拒绝状态");
                  }
                  // 是否开启预开始配置
                  if ($vue.isPrepare) {
                    if (isStartMeeting) {
                      // $vue.checkMeeting(opt, isStartMeeting, $vue.meetingInfo.meetingStatus);
                      // 当前时间加半个小时
                      let alfHourTime = new Date().getTime() + 1800000;
                      // 取会议开始时间
                      let time = $vue.meetingInfo.meetingTime.split(" — ")[0];
                      let nowTime = new Date(time).getTime();
                      // 判断会议开始时间是否大于当前半个小时, 则弹出预开始弹框,否则正常开启会议
                      if (nowTime > alfHourTime) {
                        $('#prepareMeetingName').html($vue.meetingInfo.meetingName);
                        $vue.confirmStartOrPrepareModal = true;
                      } else{
                        $vue.getBoardroomCheck(opt, isStartMeeting);
                      }
                    } else {
                      $vue.getBoardroomCheck(opt, isStartMeeting);
                    }
                  } else {
                    if($vue.isFrequently){
                       $vue.getBoardroomCheck(opt, isStartMeeting);
                    }

                  }
                }
              });

            //升降停 显示选择设备对话框
            $('.btnSendSignaModal')
              .unbind('click')
              .click(function () {
                //根据下标获取发送的命令
                var commands = [null, '上升', '下降', '停止'];
                var uses = [null, 'rise', 'decline', 'stop'];
                var useType = $(this).attr('useType');

                $vue.deviceTitle = '请选择您要' + commands[useType] + '的设备';
                if (useType == '3') {
                  $vue.deviceTitle += "(麦秆无法停止)";
                }
                $vue.deviceAction = uses[useType];

                //如果只有升降机无需弹框提示选择
                if ($vue.liftConfig.length == 0 || $vue.liftConfig.length == 1 && $vue.liftConfig[0] == "1") {
                  $vue.btnSendSignal('rise');
                } else {
                  $vue.deviceModal = true;
                }
              });

            //开机
            $('.btnNodeStartingUp')
              .unbind('click')
              .click(function () {
                //获取选中的终端
                var nodeIds = [];

                //获取选中的终端
                $('#divDefaultNodeArea')
                  .find('.selected')
                  .each(function () {
                    nodeIds.push($(this).attr('keyval'));
                  });

                // 发送控制命令
                DeviceController.starting(nodeIds, $vue.getMeetingRoomNo, res => {
                  if (res.code == 0) {
                    $vue.$Message.success('命令发送成功！');
                  } else {
                    $vue.$Message.error(res.msg);
                  }
                });
              });
            //控制门牌开关
            // let getDoorInfo = function (data) {
            //   // 门牌的id
            //   var nodeRelId = data.nodeRelId;
            //   // 显示门牌控制页面
            //   $vue.doorShow = true;
            //   // 赋值到全局变量中
            //   $vue.doorNodeRelId = nodeRelId;
             
            // };

            //关机
            $('.btnNodeShutDown')
              .unbind('click')
              .click(function () {
                //获取选中的终端
                var nodeRelIds = [];

                //获取选中的终端
                $('#divDefaultNodeArea')
                  .find('.selected')
                  .each(function () {
                    nodeRelIds.push($(this).attr('noderelid'));
                  });

                //获取选中的终端
                var nodeIds = [];

                //获取选中的终端
                $('#divDefaultNodeArea')
                  .find('.selected')
                  .each(function () {
                    nodeIds.push($(this).attr('keyval'));
                  });

                // 发送控制命令
                $vue.nodeShutDown({nodeRelID: nodeRelIds, nodeID: nodeIds});

                $vue.$Message.success('命令发送成功！');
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
            $vue.userInfoModalTemp = person || data;
            $vue.userInfoModalTemp.eleType = data.eleType;

            // 获取终端信息
            let getNodeInfo = function () {
              $vue.$app
                .post('/meeting-control/get-node-info?r=' + Math.random(), {
                  nodeId: data.pkid,
                })
                .then(response => {
                  if (response.data.code == 0) {
                    let nodeData = response.data.data;
                    if (nodeData.nodeDetailInfo.signalType == 3) {
                      nodeData.SignalType = ['1', '2'];
                    } else {
                      nodeData.SignalType = [nodeData.nodeDetailInfo.signalType == undefined ? undefined : (nodeData.nodeDetailInfo.signalType).toString()];
                    }

                    let nodeInfo = nodeData;
                   
                    $vue.$app
                      .post('/meeting-control/get-room-node-info?r=' + Math.random(), {
                        nodeId: data.pkid,
                        roomNo: $vue.getMeetingRoomNo
                      })
                      .then(res => {
                        if (res.data.code == 0) {
                          $vue.nodeInfo = Object.assign(nodeInfo,res.data.data);
                        }
                      })
                    $vue.nodeInfoModal = !$vue.nodeInfoModal;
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
                $vue.userInfoModal = !$vue.userInfoModal;
                break;
              case 4: //单击门牌
               getNodeInfo();
                break;
              default:
                that.message("不可操作");
                break;
            }
          }
        }
      );
      this.$store.commit("setControlCenter", ControlCenter);
  },
  methods: {
    // 保存临时人员，让临时人员列表进行刷新
    saveTemporaryUser(){
      this.$refs.temporaryUserList.temporaryUserOpen(true);
      // 让pad刷新选人页面
      this.socketSend({type: 'userSelectList', data: null, userID: null, nodeID: null});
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
    getRemarkList(){
      this.remarkList = [];
      if (this.remarkIds) {
        this.$app
          .post("/meeting-control/public-node/list?a=" + Math.random(), { publicNodeIds: this.remarkIds.split(",") })
          .then((response) => {
            if (response.data.code == 0) {
              // 赋值设备集合数据
              this.remarkList = response.data.data;
              this.remarkBol = true
            } else{
              this.$Message.error(res.data.msg);
            }
          });
      } else{
        this.remarkBol = true
      }
    },
    // 删除资料后重新获取资料
    deleteDatum(){
      this.getTopicList(this.meetingInfo);
    },
    // 根据会议id获取议题列表
    getTopicList(meetingInfo,callback,isTopic){
      this.$app
        .post("/meeting-control/topic-list", { meetingId: meetingInfo.meetingID })
        .then(res => {
          if (res.data.code == 0) {
            if (res.data.data) {
              // 议题列表
              meetingInfo.topics = [];
              // 议题ids
              let topicIds = [];

              // 议题数据-取当前进行中的议题
              let progress = this.$store.state.app.enums.topicStatus.progress;
              progress = progress == null ? 2 : progress;

              res.data.data.map((item)=>{
                meetingInfo.topics.push({
                  topicID: item.id,
                  topicStatus: item.status,
                  topicName: item.title,
                  topicDatums:[],
                })
                // 取当前进行中的议题
                if (item.status == progress) {
                  this.topicId = item.id;
                }
                topicIds.push(item.id)
              })

              this.topicList=res.data.data

              // 议题状态重新赋值议题，切换状态
              if (isTopic && isTopic == 'topic') {
                this.ControlCenter.meetingInfo.topics = this.meetingInfo.topics
                this.ControlCenter.changeMeet(this.ControlCenter.meetingInfo, isTopic);
              }

              this.getTopicDatumList(meetingInfo,topicIds,callback,isTopic);
            }
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    // 根据议题id获取资料
    getTopicDatumList(meetingInfo,topicIds,callback,isTopic){
      let thisTopicName = meetingInfo.topicName;

      this.$app
        .post("/meeting-control/topic-datum-list", { topicIds: topicIds })
        .then(res => {
          if (res.data.code == 0) {
            if (res.data.data) {
              let fileIds = [];
              res.data.data.map((item)=>{
                fileIds.push(item.meetingDatumId);
                // 把资料放到对应的议题中
                if (topicIds.indexOf(item.topicId) != -1) {
                  meetingInfo.topics[topicIds.indexOf(item.topicId)].topicDatums.push(item);
                }
              })

              this.$misc.getMeetingDatumLevel(this,fileIds,(data)=>{
                meetingInfo.topics.map((item)=>{
                  item.topicDatums.map((item)=>{
                    data.data.map((list)=>{
                      if (item.meetingDatumId == list.id) {
                        item.datumTitle += "(" + list.encryptLevelText + ")"
                      }
                    })
                  })
                })
              })
              
              // 切换议题状态时
              if (isTopic) {
                this.meetingInfo = meetingInfo;
                this.$set(this.meetingInfo, "topicName", thisTopicName);
                this.meetingInfo.topics.forEach(topic => {
                  if (topic.topicStatus == this.$store.state.app.enums.topicStatus.progress) {
                    this.topicId = topic.topicID;
                  }
                })
                this.changeMeet();
                // 议题状态重新赋值议题，切换状态
                if (isTopic == 'topic') {
                  this.ControlCenter.meetingInfo.topics = this.meetingInfo.topics
                  this.ControlCenter.changeMeet(this.ControlCenter.meetingInfo);

                }
                if (isTopic != 'topic') {
                  this.meetingInfoModal = !this.meetingInfoModal;
                }
              } else{
                if (callback) {
                  callback(meetingInfo,this.leastUnit);
                }
              }
            }
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
  //  是否显示mdm配置
   controlSwitch() {
          // this.$app.getSourceAndValue({configNo: 'IMMEDIATE_CONTROL'}).then(res => {
          //     if (res.data.code == 0) {
          //         if(res.data.data && res.data.data.value!=""){
          //             var value = JSON.parse(res.data.data.value)
          //             this.controlIsShow = value == "1" ? true : false
          //         }
          //     } 
          // });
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
        },false,true)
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
              userData[0].userList= userList.userList;
              this.$nextTick(()=>{
                this.modelUserData = JSON.parse(JSON.stringify(userData));
              })
            }else{
              this.modelUserData = userData;
            }
         
          } else {
            //console.log(response.data.msg);
          }
        });
    },
    // 控制设备
    openDoor(type) {
      var that = this;
      
      const clientType = that.$store.state.app.enums.clientType;
      that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
        type ? "devicesWakeUp" : "devicesDormancy",
        null,
        null,
        null,
        [that.doorNodeRelId],
        null,
        [clientType.DOORPLATE,clientType.WAIT_SCREEN],
        'Allow'
      );
      //请求完成 清空数据 关闭弹框
      this.doorNodeRelId = ""
      this.doorShow = false
    },
    // 列表框-用户定位,用户及是否移动定位
    userPosFun(_userID, _scroll) {
      // 定位显示动画
      var userDom = $("#divDefaultNodeArea div[user=" + _userID + "]");
      if (!userDom.hasClass("posShowAn")) {
        userDom.addClass("posShowAn");
        setTimeout(function () {
          var userDom = $("#divDefaultNodeArea div[user=" + _userID + "]");
          if (userDom.hasClass("posShowAn")) {
            userDom.removeClass("posShowAn");
          }
        }, 1000);
      }
      // 移动布局定位
      if (_scroll) {
        var pDom = $("#divLayoutMainCenter");
        let tT = userDom.offset().top - pDom.offset().top - pDom.height() / 2 + pDom[0].scrollTop;
        let lT = userDom.offset().left - pDom.offset().left - pDom.width() / 2 + pDom[0].scrollLeft;
        pDom.animate({scrollTop: tT, scrollLeft: lT}, 300);
      }
    },
    // 列表框-参会人员列表框中拖出用户放下时
    userListBoxDrop(_props) {
      var mPerson = dmControl.getPersonData(_props.userId);
      $("#divDefaultNodeArea div[user=" + mPerson.userID + "]").removeClass("noShow");

      // 重计算位置
      dmControl.pdo().setPersonPst(mPerson.userID, {
        "pointX": _props.x - $("#divDefaultNodeArea").offset().left,
        "pointY": _props.y - $("#divDefaultNodeArea").offset().top
      });
      $("#divDefaultNodeArea div[data-type='user'][user=" + mPerson.userID + "]").css({
        "top": mPerson.personLayout.pointY + "px",
        "left": mPerson.personLayout.pointX + "px"
      });
    },
    // 列表框-编辑参会人员
    editUserFun(_this) {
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
    delUserFun(userArr) {
      var that = this;
      if (userArr.length) {
        // 删除人员
        this.$app
          .post('/meeting-control/delete-user-layout?a=' + Math.random(), {
            "meetingId": this.ControlCenter.meetingID,    //会议ID
            "topicId": this.ControlCenter.topicID,      //议题ID
            "userIds": userArr,            //用户ID集合
            "roomNo": this.getMeetingRoomNo,
          })
          .then(response => {
            if (response.data.code == 0) {
              this.$Message.success('删除成功!');
              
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
              };
              // 刷新
              dmControl.refresh().person();
              
              // this.getUserData();
              // 隐藏移除人员按钮
              $("#btnDelete").fadeOut();

              this.$refs.userListBox.noSearchUser();
              // 发送命令
              that.socketSend({type: 'userLeave', data: {"userIds": userArr , isDelUser:true}, userID: userArr, nodeID: null});
              // 让pad刷新选人页面
              setTimeout(function () {
                that.socketSend({type: 'userSelectList', data: null, userID: null, nodeID: null});
              }, 1000);

            } else {
              this.ControlCenter.message(response.data.msg, response.data.code);
            }
          });
      } else {
        this.$Message.warning('未选择人员');
      }
    },
    // 人员选择添加完成
    addSelectUser(endSelectData) {
      if (endSelectData && endSelectData.length != 0) {
        this.okLoading = true;
        // 添加人员并返回对应人员的数据
        this.$app
          .post("/meeting-control/add-user-layout?a=" + Math.random(), {
            meetingId: dmControl.meetingID,
            topicId: dmControl.topicID,
            userIds: endSelectData,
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

              // 
              response.data.data.map((item,index)=>{
                item.pkid=item.userID
              })

              this.ControlCenter.persons = this.ControlCenter.persons.concat(response.data.data);
              //对添加的数据根据人员总序号进行排序
              var up = function (x,y) {
                return x.userTotalSort-y.userTotalSort;
              };
              this.ControlCenter.persons.sort(up)
              // 刷新
              this.ControlCenter.refresh().person();
              this.$refs.userListBox.noSearchUser();
              // 让pad刷新选人页面
              this.socketSend({type: 'userSelectList', data: null, userID: null, nodeID: null});
            } else {
              dmControl.message(response.data.msg, response.data.code);
            }
          });
      } else {
        this.$Message.info("暂无人员添加");
        this.addUserModal = false;
        // this.getUserData();
      }

    },
    // 导入人员
    importUserEnd(_data) {
      var that = this;
      const clientType = that.$store.state.app.enums.clientType;
      this.ControlCenter.persons = [];
      this.ControlCenter.refresh().person();

      this.$refs.userListBox.noSearchUser();
      // 发送命令
      let nodeIDs = _data.map(data => data.nodeId);
      let nodeData = _data.map(data => data);
      let nodeRelIDs = _data.map(data => data.nodeRelID);
      this.socketSend({
        type: 'userSeat',
        data: {"nodeIds": nodeIDs, "nodeData": nodeData},
        userID: null,
        nodeID: nodeIDs,
        client: [clientType.ELEVATOR, clientType.TEA_ROOM, clientType.WAIT_ROOM, clientType.PAD]
      });
      // 让pad刷新选人页面
      setTimeout(function () {
        that.socketSend({type: 'userSelectList', data: null, userID: null, nodeID: null});
      }, 1000);
    },
    // 选择模式切换
    layoutModeFun() {
      switch (this.layoutMode) {
        case '0':// 所有
          dmControl.extAction().changeLayoutMode.person(true);
          dmControl.extAction().changeLayoutMode.control(true);
          break;
        case '1':// 人员
          dmControl.extAction().changeLayoutMode.person(true);
          dmControl.extAction().changeLayoutMode.control(false);
          break;
        case '2':// 设备
          dmControl.extAction().changeLayoutMode.person(false);
          dmControl.extAction().changeLayoutMode.control(true);
          break;
      }
      // 隐藏移除人员按钮
      $("#btnDelete").fadeOut();
    },
    // 刷新桌牌
    refreshTable() {
      let form = new FormData;
      form.append("meetingId", this.ControlCenter.meetingID);
      form.append("isStart", true);
      this.$app.post("/meeting-control/refresh-table-plate", form).then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("命令发送成功");
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
     // 删除离线文件
     btnDelFile(){
         //获取选中的终端
         var nodeRelIds = [];
          //获取选中的终端
          $('#divDefaultNodeArea')
            .find('.selected')
            .each(function () {
              nodeRelIds.push($(this).attr('noderelid'));
            });

          //获取选中的终端
          var nodeIds = [];

          //获取选中的终端
          $('#divDefaultNodeArea')
            .find('.selected')
            .each(function () {
              nodeIds.push($(this).attr('keyval'));
            });
             // 当前操作会议ID
            var meetingID = this.ControlCenter.meetingID;
            if (nodeRelIds.length > 0) {
                  // 删除选择设备的离线文件
                  this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                    "clearMeetingFile",
                    {"meetingID":meetingID},
                    this.$store.state.app.meetingRoomNo,
                    null,
                    nodeRelIds,
                    null,
                    null,
                    "Allow"
                  );
                } else {
                   // 删除所有的离线文件
                  const clientType = this.$store.state.app.enums.clientType;
                  this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                    "clearMeetingFile",
                    {"meetingID":meetingID},
                    this.$store.state.app.meetingRoomNo,
                    null,
                    null,
                    null,
                    [clientType.ELEVATOR, clientType.PAD,clientType.ELEVATOR_BIG_SCREEN, clientType.PAD_BIG_SCREEN],
                    "Allow"
                  );
                }
        this.$Message.success("命令发送成功");
    },
    cancelDel(){
      this.$Message.info('已取消');
    },
    cancel(){
      this.$Message.info('已取消');
    },
     // 重启
     confirmRestart(){
          //获取选中的终端
          var nodeRelIds = [];
        //获取选中的终端
        $("#divDefaultNodeArea")
          .find(".selected")
          .each(function () {
            nodeRelIds.push($(this).attr("noderelid"));
          });
        this.$Message.success("命令发送成功！");
        if (nodeRelIds.length > 0) {
        // 发送关机命令
        this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
          "hemRebootDevice",
          null,
          this.$store.state.app.meetingRoomNo,
          null,
          nodeRelIds,
          null,
          null,
          "Allow"
        );
        }else {
        const clientType = this.$store.state.app.enums.clientType;
        this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
          "hemRebootDevice",
          null,
          this.$store.state.app.meetingRoomNo,
          null,
          null,
          null,
          [clientType.ELEVATOR, clientType.PAD,clientType.ELEVATOR_BIG_SCREEN, clientType.PAD_BIG_SCREEN],
          "Allow"
        );
        }
    },
    // 截取文本长度，txt内容，num长度
    formatTxtLen(txt, num) {
      txt = txt || "";
      num = num || 0;
      return txt.length > num ? txt.substring(0, num) + '...' : txt;
    },
    // 切换会议标准会议的状态
    changeMeet() {
      if (this.meetingInfo.meetingStatus == 0) {
        // 未开始
        this.meetSat = '/static/img/p2.png'
      } else if (this.meetingInfo.meetingStatus == 1) {
        // 进行中
        this.meetSat = '/static/img/p1.png'
      } else if (this.meetingInfo.meetingStatus == 2) {
        // 已结束
        this.meetSat = '/static/img/p3.png'
      } else if (this.meetingInfo.meetingStatus == 5) {
        // 预开始
        this.meetSat = '/static/img/p4.png'
      }
    },

    // 调换入座提示
    openMoveModal() {
      this.moveModal = true;
    },
    // 重新加载会议详情模态框
    reloadMeetingInfoModal(isTopic) {
      this.$app
        .post('/meeting-control/get-meeting-info?a=' + Math.random(), {
          meetingId: this.meetingInfo.meetingID,
          roomNo: this.getMeetingRoomNo
        })
        .then(response => {
          if (response.data.code == 0) {
            this.getTopicList(this.meetingInfo,null,isTopic);
            // this.remarkList = response.data.data.publicNodeList;

            // this.meetingInfo = response.data.data;
            // this.$set(this.meetingInfo, "topicName", thisTopicName);
            // this.meetingInfo.topics.forEach(topic => {
            //   if (topic.topicStatus == this.$store.state.app.enums.topicStatus.progress) {
            //     this.topicId = topic.topicID;
            //   }
            // })
            // this.changeMeet();
            // // 议题状态重新赋值议题，切换状态
            // if (isTopic == 'topic') {
            //   this.ControlCenter.meetingInfo.topics = this.meetingInfo.topics
            //   this.ControlCenter.changeMeet(this.ControlCenter.meetingInfo);
            // }
          }
        });
    },
    // 获取系统最小单位
    getLeastUnit(id,callback) {
      var param={}
      param.businessConfigList=[{ 
        businessId:id, 
        configNos: [
          this.$store.state.configNos.meetingConfigNos.meeting_unit,
          this.$store.state.configNos.meetingConfigNos.enable_meeting_prep_start,
        ] 
      }]
      this.$app.post("/config",param ).then(res => {
          var businessConfigList=res.data.data.businessConfigList 
          if (res.data.code == 0 && businessConfigList.length>0) {
            businessConfigList.map((item)=>{
              switch (item.configNo) {
                // 会议最小单位
                case this.$store.state.configNos.meetingConfigNos.meeting_unit:
                    this.leastUnit = item.configValue;
                  break;

                // 会议预开始开关
                case this.$store.state.configNos.meetingConfigNos.enable_meeting_prep_start:
                    this.isPrepare = item.configValue == 1? true: false;
                  break;
              
                default:
                  break;
              }
            })
          }
        })
    },
    // 切换会议
    switchMeetingFun(meetingID) {
      this.ControlCenter.switchMeeting(meetingID);
      //获取会议列表
      this.initMeetingList();
    },
    // 会议状态
    getStatusObj(status) {
      let statusObj = {
        str: '已结束',
        style: '#a0a0a0'
      };

      if (status == 0) {
        statusObj = {
          str: '未开始',
          style: '#47cb89'
        };
      } else if (status == 1) {
        statusObj = {
          str: '进行中',
          style: '#f16543'
        };
      } else if (status == 5) {
        statusObj = {
          str: '预开始',
          style: '#FFCC00'
        };
      } else if (status == 9) {
        statusObj = {
          str: '审批中',
          style: '#f90'
        };
      }

      return statusObj;
    },
    // 人员相关-发送命令
    socketSend(parps) {
      let emums = JSON.parse(sessionStorage.getItem("emums"));
      var that = this;
      // 限制接收类型
      const clientType = this.$store.state.app.enums.clientType;
      // 当前操作会议ID
      var meetingID = this.ControlCenter.meetingID;
      // 参数
      var parps = parps || {
        type: "",
        data: {},
        userID: null,
        nodeID: null
      };
      // 会议模式当前会议或议题模式当前议题
      var nowMeetingStatus = (this.meetingInfo.meetingStatus == 1 || this.meetingInfo.meetingStatus == 5) && (this.leastUnit == emums.meetingSource.MEETING || this.topicId == this.ControlCenter.topicID);
      // 议题模式下非当前议题下
      var nowTopicStatut = (this.meetingInfo.meetingStatus == 1 || this.meetingInfo.meetingStatus == 5) && this.leastUnit == emums.meetingSource.TOPIC && this.topicId != this.ControlCenter.topicID;

      switch (parps.type) {
        // 人员离座
        case "userLeave":
          if (nowMeetingStatus) {
            //通知客户端和PADV16人员离座、通知茶水间、候会室
            that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
              'userLeave',
              parps.data,
              null,
              meetingID,
              null,
              parps.userID,
              [clientType.ELEVATOR, clientType.TEA_ROOM, clientType.WAIT_ROOM, clientType.PAD],
              'Allow'
            );
          }
          break;
        // 人员入座
        case "userSeat":
          if (nowMeetingStatus) {
            parps.data.meetingId = meetingID;
            //通知客户端\PADV16人员入座、通知茶水间、候会室
            that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
              'userSeat',
              parps.data,
              that.$store.state.app.meetingRoomNo,
              null,
              parps.nodeID,
              null,
              parps.client,
              'Allow'
            );
          }
          break;
        // 议题下人员离座
        case "topicModelUserLeave":
          if (nowTopicStatut) {
            that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
              'topicModelUserLeave',
              parps.data,
              null,
              meetingID,
              null,
              parps.userID,
              [clientType.PAD],
              'Allow'
            );
          }
          break;
        // 议题下人员入座
        case "topicModelAddUsers":
          if (nowTopicStatut) {
            that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
              'topicModelAddUsers',
              parps.data,
              null,
              meetingID,
              parps.nodeID,
              null,
              [clientType.PAD],
              'Allow'
            );
          }
          break;
        // 人员删除或新增后，更新人员选择,让pad刷新选人页面
        case "userSelectList":
          that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
            'userSelectList',
            null,
            null,
            [meetingID],
            null,
            null,
            [clientType.PAD,clientType.ELEVATOR],
            'Allow'
          );
          break;
        // 更换身份
        case "userRoleChange":
          that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
            "userRoleChange",
            parps.data,
            null,
            [meetingID],
            null,
            null,
            parps.client,
            "Allow"
          );
          break;
        default:
          // console.log("发送无效命令！")
          break;
      }
    },
    // 结束会议websocket
    sendMeetingStop(data,rooms,meetings){
      this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
        "meetingStop", 
        data,
        [
          {
            rooms: null,
            meetings: meetings,
            nodes: null,
            users: null,
            clients: null,
            type: "Allow"
          },
          {
            rooms: rooms,
            meetings: null,
            nodes: null,
            users: null,
            clients: null,
            type: "Allow"
          },
        ],
      );
    },
    // 开始会议websocket
    sendMeetingStart(data,rooms,users){
      this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
        "meetingStart", 
        data,
        [
          {
            rooms: null,
            meetings: null,
            nodes: null,
            users: users,
            clients: null,
            type: "Allow"
          },
          {
            rooms: rooms,
            meetings: null,
            nodes: null,
            users: null,
            clients: null,
            type: "Allow"
          },
        ],
      );
    },
    // 修改会议状态
    updateMeetingStatus(opt, isStartMeeting){

      this.$store.commit('changeShowLoading', { status: true, text: "加载中" });

      this.confirmStartOrPrepareModal = false;
      this.isFrequently = false;
      let that = this;
      let param = {meetingId: this.ControlCenter.meetingID, meetingStatus: opt, roomNo:this.getMeetingRoomNo };
      let _url = "/meeting-control/update-mStatus";

      this.$app.post(_url + '?a=' + Math.random(), param).then(response => {


        this.$store.commit('changeShowLoading', { status: false, text: "" });

        let userids = [];
        that.personList.map((item)=>{
          userids.push(item.userID);
        })

        if (response.data.code == 0) {
          this.confirmStartModal = false;
          this.checkLoading = false;

          switch (opt) {
            case this.meetingStateEnum.progress:
                this.ControlCenter.message("已成功开始会议");
              break;

            case this.meetingStateEnum.prepare:
                this.ControlCenter.message("已成功预开启会议");
              break;

            case this.meetingStateEnum.ended:
                this.ControlCenter.message("已结束会议");
              break;
          
            default:
              break;
          }
          this.ControlCenter.meetingInfo.meetingStatus = param.meetingStatus;
          this.meetingInfo.meetingStatus = param.meetingStatus;
          // 非预开始
          if (opt != this.meetingStateEnum.prepare) {
            if (opt == this.meetingStateEnum.progress && this.leastUnit == "topic") {
              this.reloadMeetingInfoModal(this.leastUnit)
            } else {
              this.ControlCenter.changeMeet(this.ControlCenter.meetingInfo);
            }
            if (opt == this.meetingStateEnum.progress) {
              $('#btnCloseMeeting').show();
              $('#btnStartMeeting').hide();
            } else {
              $('#btnStartMeeting').show();
              $('#btnCloseMeeting').hide();
            }
          }
          if (opt != this.meetingStateEnum.progress) {
            //刷新中控布局中的会议,解决结束会议时，再点击刷新按钮，后台画面还存在已结束的会议信息的问题
            let roomId = that.$store.state.app.meetingRoomId;
            this.$misc.editCurrBoardRoom(that, roomId, null,(res) => {
              if (res.code == 0) {
                this.$store.commit("setMeetingRoomId", res.data.pkid);
                this.$store.commit("setMeetingRoomNo", res.data.roomNo);
                this.$store.commit("toggleReload", {
                  vm: that, fn: () => {
                    //如果是在终端切换会议室 也要刷新数据，强制将id改为0
                    if (that.$route.query.id) {
                      that.$route.query.id = 0;
                    }
                  }
                });
                //重新加载会议列表
                this.initMeetingList();
              }
            });
          }

          //重新加载会议列表
          this.initMeetingList();

          //判断点击的是否是开始会议或进入预开始
          if (isStartMeeting || opt == this.meetingStateEnum.prepare) {
            //重连websocket
            this.$misc.getSocketInfo(this, res => {
              if (res.code == 0) {
                this.$store.commit("setServicePath", {address: res.data.wAddress, vm: this});
              } else {
                this.$store.commit("setServicePath", {address: "", vm: this});
              }

              // 重置
              opt = opt == this.meetingStateEnum.prepare ? this.meetingStateEnum.progress : opt;

              let startData = {
                "roomNos": this.meetingRoomNos,
                "meetingId": this.ControlCenter.meetingID,
                "lastMeetingId": this.progressMeetingIds,
              }
              setTimeout(()=>{
                // 开始会议websocket
                this.sendMeetingStart(startData,this.meetingRoomNos,userids);
              },3000)

              // 如果有进行中的会议则结束掉
              if (this.progressMeetingIds.length > 0) {
                let stopData = {
                  "meetingId":this.progressMeetingIds
                }
                // 结束进行中的会议
                this.sendMeetingStop(stopData,this.meetingRoomNos,this.progressMeetingIds);
              }
            });
            that.topicId = that.meetingInfo.topics[0].topicID;
          } else {
            let stopData = {
              "meetingId": this.ControlCenter.meetingID,
            }
            // 结束进行中的会议
            this.sendMeetingStop(stopData,this.meetingRoomNos,this.ControlCenter.meetingID);
            
          }

          this.refreshTime = new Date().getTime();
        } else {
          if ($.isEmptyObject(response.data.data)) {
            this.ControlCenter.message(response.data.msg, response.data.code);
          } else {
            // 判断状态是否是无操作权限的
            if (response.data.code == -1) {
              let auditInfo = response.data.data.auditInfo == "" ? response.data.data.createName : response.data.data.auditInfo;
              // 提示
              this.$Message.info({
                duration: 5,
                closable: true,
                render: h => {
                  return h('div', [
                    h('div', {
                      style: {
                        textAlign: "left"
                      },
                    }, '当前会议室被占用'),
                    h('div', {
                      style: {
                        textAlign: "left"
                      },
                    }, '会议名称：' + response.data.data.meetingName),
                    h('div', {
                      style: {
                        textAlign: "left"
                      },
                    }, '会议联系人：' + auditInfo)
                  ])
                }
              });

            }
          }
        }
       this.isFrequently = true
      });
    },
    // 请求是否有占用时间的会议
    getBoardroomCheck(opt, isStartMeeting, isEndBeforeMeeting) {
      // 结束会议和在提示结束上场会议时不去不请求
      if (!isEndBeforeMeeting && opt != this.meetingStateEnum.ended) {
        // 请求是否有进行中的会议
        this.$app.post("/meeting-control/list", {
          roomNos: this.meetingRoomNos,
          meetingStatuses: [
            this.$store.state.app.enums.meetingStatus.progress,
            this.$store.state.app.enums.meetingStatus.prepare
          ]
        }).then(response => {
          if (response.data.code == 0) {
            this.progressMeetingIds = [];
            this.meetingNamas = [];
            if (response.data.data && response.data.data.length > 0) {
              response.data.data.map((item)=>{
                this.progressMeetingIds.push(item.id);
                this.meetingNamas.push(item.name);
              })
              this.progressMeetingIds = Array.from(new Set(this.progressMeetingIds));
              this.meetingNamas = Array.from(new Set(this.meetingNamas));
              // 提示有占用会议时,应是预开始还是开始会议
              this.checkOptState = opt;
              // 预开始更改提示文字
              if (opt == this.meetingStateEnum.prepare) {
                $("#promptText").html("当前会议室有会议正在占用中，是否确认预开始当前会议并结束"+ this.meetingNamas.join(",") +"会议。")
              }
              this.confirmStartOrPrepareModal = false;
              this.confirmStartModal = true;
            } else{
              var that=this
              that.updateMeetingStatus(opt, isStartMeeting);
            }
          } else{
            this.$Message.error(response.data.msg);
          }
        })
      } else{
        var that=this
        this.checkLoading = true;
        that.updateMeetingStatus(opt, isStartMeeting);
      }
    },
    // 初始化会议列表
    initMeetingList() {
      // 获取当前会议室所有会议-选择会议
      this.$app.post('/meeting-control/get-all', { roomNo: this.getMeetingRoomNo }).then(response => {
        if (response.data.code == 0) {
          this.meetingList = response.data.data;
        } else {
          this.meetingList = [];
        }
      });
    },

    // 设备升降停
    btnSendSignal(deviceType) {
      //获取选中的终端
      var nodeIds = [];

      //获取选中的终端
      $('#divDefaultNodeArea')
        .find('.selected')
        .each(function () {
          nodeIds.push($(this).attr('keyval'));
        });

      this.deviceModal = false;
      // 判断降设备发送关机命令是增加判断不是全铝款的类型才发送关机命令
      if ((deviceType == "rise" || deviceType == "all") && this.deviceAction == "decline" && !this.hasAluminum) {

        //获取选中的终端
        var nodeRelIds = [];

        //获取选中的终端
        $('#divDefaultNodeArea')
          .find('.selected')
          .each(function () {
            nodeRelIds.push($(this).attr('noderelid'));
          });

        // 关机
        this.nodeShutDown({nodeRelID: nodeRelIds, nodeID: nodeIds});
      }

      DeviceController.sendSignal(
        nodeIds,
        this.deviceAction,
        deviceType,
        this.getMeetingRoomNo,
        res => {
          if (res.code == 0) {
            this.$Message.success('命令发送成功！');
          } else {
            this.$Message.error(res.msg);
          }
        }
      );

    },
    // 关机命令
    nodeShutDown(parps) {
      var that = this;
      // 限制接收类型
      const clientType = this.$store.state.app.enums.clientType;
      // 是否为单控
      if (parps.nodeID.length > 0) {
        that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
          'nodeShutdown',
          null,
          that.$store.state.app.meetingRoomNo,
          null,
          parps.nodeID,
          null,
          null,
          'Allow'
        );
      } else {
        that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
          'nodeShutdown',
          null,
          that.$store.state.app.meetingRoomNo,
          null,
          null,
          null,
          [clientType.ELEVATOR,clientType.PAD, clientType.ELEVATOR_BIG_SCREEN, clientType.PAD_BIG_SCREEN],
          'Allow'
        );
      }
      // 增加定时发送调用服务器执行关机,防止客户端没有启动，直接使用TCP关机
      setTimeout(function () {
        // 调用服务器执行关机
        DeviceController.shutdown(parps.nodeID, that.getMeetingRoomNo, res => {
          if (res.code == 0) {
          } else{
            // that.$Message.error({
            //   content: res.msg,
            //   duration: 5,
            // });
          }
        });
      }, 10000);
    },
  }
};
</script>
<style src="./center.css"></style>
<style lang="less">
.modalBtns {
  display: flex;
  align-items: center;
  justify-content: space-around;
}

#confirmModel {
  .confirmList {
    display: flex;
    padding: 5px;
    font-size: 14px;

    dt {
      padding: 0 5px;
      text-align: right;
      width: 20%;
    }

    dd {
      width: 80%;
      font-weight: 600;
    }
  }
}

#publicModal {
  font-size: 0;

  .publicBox {
    display: inline-block;
    width: 97px;
    padding: 0 5px;
    text-align: center;

    .publicName {
      display: block;
      padding: 10px 0;
      word-break: break-all;

      :global(.ivu-tooltip-rel) {
        display: block;
        width: 100%;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }
  }

  .publicImg {
    border-radius: 0;
  }
}

.divLayoutBottomCenter {
  #layoutMeetingName {
    height: 27px;
    line-height: 27px;
  }

  .remarks {
    margin-left: 5px;
    font-weight: 400;
    font-size: 12px;
  }
}

.size {
  font-size: 2em;
}

#meetingCenterCard {
  .ivu-card-head {
    border: none;
    padding-bottom: 0;
  }
}

.noData {
  text-align: center;
  font-size: 16px;
  color: #aaa;
  padding-top: 10px;
}

.vertical-center-modal {
  display: flex;
  align-items: center;
  justify-content: center;

  .ivu-modal {
    top: 0;
    right: 35% \0;
    justify-content: center;
  }
}

#controlpage {
  .ivu-upload {
    display: inline-block;
  }
}

.statisticsContent {
  width: 100%;
  padding-right: 50px;
  padding-left: 50px;

  .content-ipt {
    height: 32px;
    line-height: 32px;
    display: flex;
    justify-content: space-between;
  }

  .content-text {
    height: 15px;
    line-height: 15px;
    margin-top: 17px;
    font-size: 12px;
    font-family: NotoSansHans-Regular;
    font-weight: 400;
    color: rgba(197, 200, 206, 1);
    display: flex;
    align-items: center;
    margin-left: 2px;

    img {
      display: inline-block;
      margin-right: 5px;
    }
  }

  .upload {
    margin-top: 10px;

    .uploadIcon {
      display: flex;
      justify-content: center;
      align-items: center;
      height: 164px;
      flex-direction: column;

      img {
        margin-bottom: 11px;
      }

      p {
        font-size: 12px;
        font-family: NotoSansHans-Regular;
        font-weight: 400;
        color: rgba(164, 172, 185, 1);
      }
    }
  }
}

.ivu-table .demo-table-error-row td {
  background-color: #f16643;
  color: #fff;
}

.ivu-tooltip-content .ivu-tooltip-inner {
  max-width: 400px;
}

.layoutBtn {
  display: none;
}
#controlpage {
  .ivu-spin-text {
    i {
      font-size: 45px !important;
    }
  
    div {
      font-size: 30px !important;
    }
  }
}

.topicsState, .meetingState {
  background-color: #fff;
  color: #fff;
  border: 1px solid #fff;
  letter-spacing: normal;
  padding: 0 8px;
  cursor: default;
}

.meetingState {
  font-weight: 400;
}
.doorIframe{
  width:960px; height: 540px; transform: scale(0.5) ;transform-origin:left top;
}
.doorBootom{
  display: flex;
  justify-content: space-between;
  font-size: 15px;
  padding: 20px 0 0;
}
</style>
