
<template>
  <div class="step-div">
    <div class="step-header-con">
      <!--<h2>会议信息</h2> -->
    </div>
    <Form class="step-form wizardMain"
          ref="step"
          :model="step"
          :rules="stepRules"
          :label-width="120">
      <FormItem label="会议室名称："
                v-if="rType == 1 && roomName">
        <span>{{ roomName }}</span>
      </FormItem>
      <FormItem label="会议名称："
                prop="meetingName">
        <Input v-model.trim="step.meetingName"
               type="text"
               @on-keyup="stopSpecial"
               placeholder="请输入会议名称"
               :readonly="noEdit"
               clearable />

      </FormItem>

      <!-- <FormItem prop="originatorName" label="发起人：">
        <Input
          type="text"
          @click.native="showPerPeople"
          @on-clear="clearCreator"
          :clearable="!noEdit"
          readonly
          class="show-ipt"
          v-model="step.originatorName"
          placeholder="请选择发起人"
        />
      </FormItem> -->
      <FormItem label="时间段：">
        <DatePicker :value="step.openDateTime"
                    @on-change="changeDate"
                    type="date"
                    format="yyyy-MM-dd"
                    :options="startTimeOptions"
                    :clearable="false"
                    :editable="false"
                    :readonly="noEdit"
                    placeholder="请选择开会日期"
                    style="width: 200px"></DatePicker>
        <div class="timerBox">
          <TimePicker v-model.trim="step.openDefTime"
                      @on-change="changeOpenDefTime"
                      format="HH:mm"
                      placeholder="请选择开会具体时间"
                      :clearable="false"
                      :editable="false"
                      :readonly="noEdit"
                      style="width: 200px"
                      :class="{ item_error: openTimeVaildate }"
                      :disabled-hours="disAbleHour"
                      :disabled-minutes="disAbleMin"></TimePicker>
          <span class="errorTxt"
                v-if="openTimeVaildate">开始时间不得晚于结束时间</span>
        </div>
        <span style="width: 50px; text-align: center; display: inline-block">——</span>
        <div class="timerBox">
          <TimePicker v-model.trim="step.closeDefTime"
                      @on-change="changeCloseDefTime"
                      format="HH:mm"
                      placeholder="请选择闭会具体时间"
                      :clearable="false"
                      :editable="false"
                      style="width: 200px"
                      :class="{ item_error: closeTimeVaildate }"
                      :readonly="noEdit"
                      :disabled-hours="disAbleHour"
                      :disabled-minutes="disAbleMin1"></TimePicker>
          <span class="errorTxt"
                v-if="closeTimeVaildate">结束时间不得早于开始时间</span>
        </div>
        <time-line style="width: 100%; margin-top: 2rem"
                   ref="timeLine"
                   :isMeetRoomAudit="isAudit"
                   :occData="occData"
                   :isActive="isActive"
                   @changeTime="changeLineTime"
                   :meetingData="meetingDatas"
                   :clashDetail="clashDetail"
                   @editTime="checkConflicts"
                   :isEdit="!noEdit"
                   :isAdd="isAdd"
                   v-if="isTimeShow"
                   :paginBtm="'0px'"
                   :newTime="step.openDateTime"
                   :currStatus="step.meetingStatus"></time-line>
        <!-- <span style="opacity: 0">{{ openDefTime }}</span> -->
      </FormItem>

      <FormItem label="参会人员：" >
          <Input v-model.trim="step.participants" type="text" placeholder="请输入参会人员" />
      </FormItem>


      <FormItem prop="checkAllGroup"
                label="通知方式："
                v-if="noticeMannerList.isOpen">
        <CheckboxGroup v-model="step.remindTypes">
          <Checkbox :label="item.code"
                    v-for="(item, index) in remindWay"
                    :key="`remind${index}`"
                    :disabled="noEdit">
            <span>{{ item.message }}</span>
          </Checkbox>
        </CheckboxGroup>
      </FormItem>
      <!-- <FormItem prop="createId" label="会议类型：">
         <Select  v-model.trim="step.createId" placeholder="请选择类型">
            <Option v-for="item in createArray" :value="item.id" :key="item.id">
                {{ item.creatName}}
            </Option>
        </Select>
      </FormItem> -->
      <FormItem label="会议密级："
                prop="encryptLevel"
                v-if="$misc.getSecrecySystem()">
        <RadioGroup v-model.trim="step.encryptLevel" @on-change="changeEncryptLevel">
          <!-- || item.optionValue < userEncryptLevel -->
          <Radio 
            v-for="item,index in encryptLevelList" 
            :key="index" 
            :disabled="noEdit || item.isDisabled"
            :label="item.optionValue">
            {{ item.optionName }}
          </Radio>
        </RadioGroup>
      </FormItem>
      <FormItem label="参会口令：" :class="(isMeetingPass ? 'showNo':'') "  prop="meetingPassword">
                 <Input :type="seen?'text':'password'" :icon="seen ?'eye':'eye-disabled'" @on-click="changeIcon" v-model="step.meetingPassword" placeholder="请输入18位以下的参会口令"/>
            </FormItem>
      <FormItem label="基础设施："
                v-show="publicNodeList.length > 0">
        <Checkbox-group v-model="publicNodeSelect"
                        @on-change="checkboxGrouFc">
          <template v-for="(item) of publicNodeList">
            <Checkbox :label="item.id"
                      :key="item.id">
              <Avatar class="iconBox24"
                      shape="square"
                      :src="item.uploadUrl+item.img"
                      size="small" />
              <span class="nodeNameTxt">{{ item.nodeName }}</span>
            </Checkbox>
          </template>
        </Checkbox-group>
      </FormItem>
      <FormItem label="主会场："
                v-if="multipleUnit">
        <Select v-model="step.mainRoomNo"
                class="selectHide"
                style="width: 260px"
                placeholder="请选择会议室" @on-change="chageMode" disabled>
          <Option v-for="item in roomList"
                  :value="item.roomNo"
                  :key="item.roomNo">{{ item.roomName }}</Option>
        </Select>
      </FormItem>

      <FormItem label="分会场："
                v-if="multipleUnit">
        <Select class="selectHide"
                v-model="step.branchRoomNos"
                multiple
                style="width: 260px"
                placeholder="请选择会议室" @on-change="chageMode">
          <Option v-for="item in roomList"
                  :disabled="item.roomNo == step.mainRoomNo"
                  :value="item.roomNo"
                  :key="item.roomNo">{{ item.roomName }}</Option>
        </Select>
      </FormItem>
      <FormItem label="欢迎词："
                prop="bigScreenWelcome">
        <Input v-model.trim="step.meetingDetail.bigScreenWelcome"
               type="textarea"
               :autosize="{ minRows: 4 }"
               placeholder="请输入欢迎词"
               :readonly="noEdit" />
      </FormItem>

      <FormItem prop="originatorName"
                label="发起人：">
        <Button style="min-width: 130px;width:auto"
                @click="showPerPeople"
                :icon="step.originator.length == 0?'':'checkmark-round'"
                :type="step.originator.length == 0?'default':'primary'">{{step.originatorName?step.originatorName:'选择发起人'}}
        </Button>
      </FormItem>
      <!-- 是否同步到钉钉日程 -->
      <!-- <FormItem label="同步到钉钉日程：">
        <i-switch v-model="step.dingdingDate" :true-value="0" :false-value="1">
          <span slot="open">是</span>
          <span slot="close">否</span>
        </i-switch>
      </FormItem> -->

      <FormItem label="会议简介：" prop="introduction">
        <Input v-model.trim="step.introduction"
               type="textarea"
               :autosize="{ minRows: 4 }"
               placeholder="请输入会议简介" />
      </FormItem>

      <FormItem :label="item.name + '：'" v-for="item in extendPropertyInfos" :key="item.pkid">
        <Input v-model.trim="item.value"
                type="text"
                :maxlength="100"
                :placeholder="'请输入' + item.name" />
      </FormItem>
    </Form>
    <div class="wizardBottom">
      <Button v-if="isSteps"
              @click="pageBack"
              type="primary">上一步</Button>
      <Button v-else
              type="primary"
              @click="goBackFn">返回</Button>

      <Button 
        type="warning" 
        @click="importMeetingModal = true"
        >
        导入会议
      </Button>

      <Button v-if="!isSteps"
              @click="nextStep(true)"
              style="float: right"
              type="primary">保存</Button>
      <Button v-else
              @click="nextStep(false)"
              style="float: right"
              type="primary">下一步</Button>
    </div>
    <Modal :mask-closable="false"
           v-model.trim="copyInfoModal"
           width="420"
           @on-cancel="copyInfoModal = false">
      <p slot="header">
        <span>请选择复制的项</span>
      </p>
      <div style="text-align: center">
        <Checkbox :indeterminate="indeterminate"
                  :value="checkAll"
                  @click.prevent.native="handleCheckAll">全选</Checkbox>
        <CheckboxGroup v-model.trim="copyItemIdList"
                       @on-change="checkAllGroupChange"
                       style="display: inline-block">
          <Checkbox :label="0">人员</Checkbox>
          <Checkbox :label="1">议题</Checkbox>
          <Checkbox :label="2">资料</Checkbox>
          <Checkbox :label="3">投票</Checkbox>
        </CheckboxGroup>
      </div>
      <div slot="footer">
        <Button type="text"
                size="large"
                @click="copyInfoModal = false">取消</Button>
        <Button type="primary"
                size="large"
                @click="handleSubmit(false)">确认</Button>
      </div>
    </Modal>

    <!-- <Modal :mask-closable="false"
           v-model.trim="perPeopleModal"
           width="800"
           id="choosePeopleModal">
      <p slot="header"
         style="color: #2d8cf0">
        <Icon type="checkmark-round"></Icon>
        <span>选择人员</span>
      </p>
      <Row :gutter="24">
        <Col span="6">
        <Tree class="leftMenuTree"
              :data="deptTreeData"
              @on-select-change="getUsersByDept"
              empty-text="请先添加部门！"></Tree>
        </Col>
        <Col span="18">
        <Input v-model.trim="searchUserVal"
               style="margin:14px 3%;width:94%;"
               :maxlength="255"
               @on-change="searchUser"
               placeholder="请输入人员名称查询"
               clearable />
        <div id="userList"
             @scroll="scrollLoadUser">
          <template v-for="(dept, i) in deptUserList">
            <Card dis-hover
                  :bordered="false"
                  :key="i"
                  v-if="i==0">
              <p slot="title" class="textTit">
                {{ dept.deptName }} ({{ oldUser.length }})
              </p>
              <RadioGroup v-model.trim="choosePerson"  @on-change="
                    (v) => {
                      changeRadio(v, i);
                    }
                  ">
                <Radio v-for="(user, j) in dept.userList"
                       :key="j"
                       :label="user.userID"
                       :disabled="user.disabled"
                       style="display: inline-flex; align-items: center">
                  <span style="
                        word-wrap: break-word;
                        width: 8em;
                        margin-left: 0.5em;
                      ">{{ user.userName }}</span>
                </Radio>
              </RadioGroup>
              <div v-if="dept.userList.length == 0"
                   style="text-align: center; color: #aaa">
                该部门无人员
              </div>
              <p v-else
                 v-show="dept.userList.length!=oldUser.length"
                 style="text-align: center; color: #aaa;">加载更多</p>
            </Card>
          </template>
        </div>
        </Col>
      </Row>
      <div slot="footer">
        <Button type="text"
                @click="perPeopleModal = false">关闭</Button>
        <Button type="primary"
                @click="addUserConfirm">确定</Button>
      </div>
    </Modal> -->
    <!-- 跳转列表或中控 -->
    <Modal :mask-closable="true"
           v-model="morPathModal"
           title="选择跳转"
           width="460"
           class="morPathModal"
           :footer-hide="true"
           :closable="true">
      <Row>
        <Col span="12"
             v-for="item in morPathData"
             :key="item.text"
             style="text-align: center">
        <template>
          <div class="homeModalCard"
               @click="morPathJumps(item.id)">
            <Icon :type="item.icon"
                  size="25"></Icon>
            <p>{{ item.text }}</p>
          </div>
        </template>
        </Col>
      </Row>
    </Modal>
    <!-- 导入会议功能 -->
    <Modal
      :mask-closable="false"
      v-model="importMeetingModal"
      title="功能选择"
      width="460"
      class="morPathModal"
      :footer-hide="true"
    >
      <Row>
        <Col span="12" v-for="item in importMeetingData" :key="item.text" style="text-align:center;">
          <div class="homeModalCard" @click="changeImportMeeting(item.id)">
            <Icon :type="item.icon" size="25"></Icon>
            <p>{{item.text}}</p>
          </div>
        </Col>
      </Row>
    </Modal>

    <form enctype="multipart/form-data" name="form1" id="importMeeting">
      <input
        v-show="false"
        id="inputFile"
        type="file"
        ref="file"
        accept=".zip"
        @change="getFile($event)"
      >
    </form>
    <userSeletModal
      :peopleModal="perPeopleModal"
      @module-colse="perPeopleModal = false"
      @radio-end="addUserConfirm"
      componentType="radio"
      :modelUserData="modelUserData"
      @getUserData="getUsersByDept"
      :selectRadioUser="selectRadioUser"
      :isShowStyle="true">
    </userSeletModal>
  </div>
</template>

<script>
import TimeLine from "@/components/improve-time";
import PersonSelector from "../../../components/person-selector/PersonSelector.vue";
// 人员选择弹框
import userSeletModal from "@/components/userSelet-modal/userSeletModal";
export default {
  props: ["stepNum", 'isSteps','isBack'],
  components: {
    TimeLine,
    PersonSelector,
    userSeletModal
  },
  data () {
    var that = this;
    // 验证会议名称
    const meetingNameValidate = (rule, value, callback) => {
      // 判断是否开启特殊字符开关
      if (that.$store.state.app.specialCharacterConfig) {
        // 开启则不在验证字符，直接通过
        callback();
      } else {
        // 验证标签特殊字符
        return that.$misc.validateHtmlInput(rule, value, function (data) {
          // 判断验证的标签特殊字符是否有返回的值
          if (data) {
            // 返回验证的值
            callback(data);
          } else {
            // 验证斜杠双引号特殊字符
            return that.$misc.validateInput(rule, value, callback);
          }
        });
      }
    };
    const closetimeValidate = (rule, value, callback) => {
      if (this.step.closeDefTime != "") {
        let newOpenTime =
          new Date(this.step["openDateTime"]).format("yyyy-MM-dd") +
          " " +
          this.step["openDefTime"];
        let closeOpenTime =
          new Date(this.step["openDateTime"]).format("yyyy-MM-dd") +
          " " +
          this.step["closeDefTime"];
        if (
          new Date(newOpenTime).getTime() >= new Date(closeOpenTime).getTime()
        ) {
          callback(new Error("闭会时间不能小于等于开会时间"));
        } else {
          callback();
        }
      } else {
        callback();
      }
      /*     if (this.step.openTime > value) {
        callback(new Error("闭会时间不能小于开会时间"));
      } else {
        callback();
      } */
    };
    const bigScreenWelcomeValidate = (rule, value, callback) => {
      if (this.step.meetingDetail.bigScreenWelcome && this.step.meetingDetail.bigScreenWelcome.length > 80) {
        callback(new Error("最多80字"));
      } else {
        callback();
      }
    };
    return {
      importMeetingModal: false, // 会议导入弹框
      // 会议导入
      importMeetingData: [
        //跳转数据
        {id: 1, text: '下载模板', icon: 'android-download'},
        {id: 2, text: '导入会议', icon: 'log-in'}
      ],
      originatorName:"",// 点击发起人暂时存放的名字
      // yangbo
      publicNodeSelect: [], //回显基础设施数据
      roomName: this.$route.query.roomName, //会议室名称
      rType: this.$route.query.rType, //是否是普通会议
      onLoadId: "", //初始化id仅供这接口使用user/getListByDept
      morPathData: [
        { id: 1, text: "会议中控", icon: "android-desktop", disabled: false },
        { id: 2, text: "会议列表", icon: "ios-paper-outline", disabled: false },
      ],
      morPathModal: false, //保存询问弹窗是否显示
      isSwaitch: false,
      checkAllGroup: [],

      publicNodeList: [],
      // createArray:[
      //   {id:'1',creatName:'普通会议室'},
      //   {id:'2',creatName:'智能会议室'}
      // ],
      // 结束
      openTimeVaildate: false,
      closeTimeVaildate: false,

      noticeMannerList: { isOpen: false, value: [] }, // 填写的数据
      remindWay: [], //通知方式内容
      openDefTime: "",

      disAbleHour: [],
      disAbleMin1: [], //结束分钟限制
      disAbleMin: [],

      multipleUnit: false, // 多会议室会议单位
      roomList: [], // 多选下拉框数据
      rooms: [], // 已选下拉框数
      startTimeOptions: {
        disabledDate (date) {
          return date.valueOf() < Date.now() - 86400000;
        },
      }, //开始日期设置
      endTimeOptions: {
        disabledDate (date) {
          return date.valueOf() < Date.now() - 86400000;
        },
      }, //结束日期设置
      isShowSecretRadio: false,
      stepRules: {
        meetingName: [
          {
            required: true,
            trigger: "blur",
            validator: this.validateMeetingTitle,
          },
          { type: "string", max: 100, message: "最多100字", trigger: "blur" },
          { trigger: "blur", validator: meetingNameValidate },
          {trigger: "blur", validator: this.$misc.validateEmoji},
        ],
        introduction: [
          {trigger: "blur", validator: this.$misc.validateEmoji},
        ],
        originatorName: [
          {
            required: true,
            message: "请选择发起人",
            trigger: "change",
          },
        ],
        createId: [
          {
            required: true,
            trigger: "change",
            validator: this.createFc,
          },
        ],
        meetingPassword: [
          { validator: this.passwordValid, trigger: 'blur' }
        ],
        openDateTime: [
          {
            required: true,
            message: "请选择开会时间",
            trigger: "change",
            type: "date",
          },
          { validator: closetimeValidate, trigger: "change" },
        ],
        // closeDefTime: [{ validator: closetimeValidate, trigger: "change" }]
        bigScreenWelcome: [{ validator: bigScreenWelcomeValidate, trigger: "blur" }],
      },
      isCopy: false,
      copyInfoModal: false,
      copyItemIdList: [],
      checkAll: false,
      indeterminate: false,

      occData: [], //占用的时间
      isActive: true,
      meetingDatas: [], //关于这个会议室下的会议的所有信息
      clashDetail: [],
      noEdit: false,
      isTimeShow: true,
      encryptLevelList:[],
      step: {
        // createId:'',//会议类型id
      
        meetingSchedule: "", //会议安排
        originator: "", //发起人id
        newMeetingId: "",
        meetingName: "",
        openTime: "",
        closeTime: "",
        openDateTime: "",
        closeDateTime: "",
        closeDefTime: "",
        navigationId: "",
        templateMeetingId: "",
        encryptLevel: 4,
        introduction: "",// 会议简介
        meetingDetail:{
          bigScreenWelcome: "",// 大屏欢迎词
          publicNodeIds: "", //基础设施id集合
        },
 
        id: null,
        boardroomId: null,
        isCycle: 0, //是否是周期会议
        openDefTime: "",
        meetingStatus: 1,
        remindTypes: [], //通知方式
        remindType:0,
        isAppoint: true,
        participants:"",
        // dingdingDate: 0,
        branchRoomNos:[],         // 分会场会议室编号
        extendPropertyInfos:[
          {
            "propertyId": "",      // 拓展字段id
            "value": ""            // 拓展字段内容
          }
        ]
      },
      isEdit: false,
      isClear: false,
      perPeopleModal: false, //人员选择框
      deptTreeData: [],
      searchUserVal: "", //人员搜索内容
      data: [],
      deptUserList: [],
      choosePerson: "", //当前选中的人员
      userListData: [],

      // 人员选择当前第几次加载
      pageNum: 0,
      // 每次加载的数量
      pageListNum: 68,
      // 加载滚动的刷新率
      timeout: null,
      // 当前部门下的源数据
      oldUser: [],
      seen:false, //密码的眼睛

      modelUserData: [],      // 选择器人员数据
      okLoading:false,        // 人员选择器确定加载Loading
      selectRadioUser: {},      // 已选发起人

      pageNo:1,
      pageSize:200,
      extendPropertyInfos:[],     // 会议信息拓展数据

      isInit:true,          // 初次进入不执行选择会议室的方法
      isMeetingPass:0,
      userEncryptLevel:"",    // 人员密级密级
    };


  },
  computed: {
    isAudit () {
      return typeof this.$route.query.isAudit == "undefined" ? false : true;
    },
    isAdd () {
      return typeof this.$route.query.add == "undefined" ? false : true;
    },
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  methods: {
    // 选择会议密级
    changeEncryptLevel(){
      this.encryptLevelList.map((item)=>{
        if (item.optionValue == this.step.encryptLevel) {
          this.isMeetingPass = item.secret;
        }
      })
    },
    // 导入会议
    changeImportMeeting(id){
      // 下载模板
      if (id == 1) {
        this.$Message.info('下载模板');
        let url = ajaxUrl + '/navigation/meeting/meetingImport/template';
        this.$app.getFiles(url, {}, '导入会议.zip');
      } else{   // 导入会议
        this.$refs.file.click();
      }
    },
    // 导入会议文件上传前
    getFile (event) {
      event.preventDefault();
      this.importMeetingModal = false; //关闭选择模态框
      let formData = new FormData();
      formData.append('file', event.target.files[0]);
      let data = {
        meetingName: this.step.meetingName? this.step.meetingName: "",
        mainRoomNo: this.step.mainRoomNo,
        meetingTemplateId: this.step.meetingTemplateId,
        openDateTime: this.step.openDateTime + " " + this.step.openDefTime,
        closeDateTime: this.step.openDateTime + " " + this.step.closeDefTime,
        meetingOriginatorId: this.step.originator,
        meetingEncryptLevel: this.step.encryptLevel,
      }
      formData.append('meeting', new Blob([JSON.stringify(data)], {type: "application/json"}));
      
      this.$store.commit("changeShowLoading", {
        status: true,
        text: "导入会议中",
      });
      this.$app
        .post('/navigation/meeting/meetingImport?a=' + Math.random(), formData)
        .then(res => {
          if (res.data.code == 0) {
            this.$Message.success("导入成功");
            this.isEdit = true;
            if (res.data.msg) {
              this.getMeetingInfo(res.data.msg,true);
            }
          } else {
            this.$Message.error(res.data.msg);
          }
          document.getElementById('importMeeting').reset();
          this.$store.commit("changeShowLoading", {
            status: false,
            text: "",
          });
        });
    },
    // ytangbo
    goBackFn () {
      //返回功能
      let goBackUrl = this.$route.query.goBackUrl;
      if (!this.isSteps) {
        this.$router.back()
      } else {
        this.$router.push({
          name: goBackUrl,
        });
      }
    },
    morPathJumps (id) {
      if (id == 1) {
        let query = { id: this.meetingId };
        //  会议中控
        this.$router.push({
          name: "control-page",
          query: query,
        });
      } else {
        //普通会议
        this.$router.push({
          name: "meeting-list",
        });
      }
    },
    // 参会密码校验
    passwordValid(rule, value, callback) {
      if (this.isMeetingPass) {
        if (value == '' || value == undefined || value == null) {
          callback(new Error("请输入参会口令"));
        }
        let reg = /^[A-Za-z0-9]{1,17}$/
        if (!reg.test(value)) {
          callback(new Error("长度在18位以下的数字或英文"));
        } else {
          callback();
        }
      } else{
        if (value) {
          let reg = /^[A-Za-z0-9]{1,17}$/
          if (!reg.test(value)) {
            callback(new Error("长度在18位以下的数字或英文"));
          } else {
            callback();
          }
        }
        callback();
      }
      
    },
    createFc (rule, value, callback) {
      if (!value) {
        callback(new Error("请选择会议室类型"));
      } else {
        callback();
      }
      this.step.createId = value;
    },
    checkboxGrouFc (val) {
      //选择设备触发事件、
      this.step.meetingDetail.publicNodeIds = val.toString();
    },

    saveOk (id) {
      this.$app
        .post("/navigation/meeting/completeMeeting", {
          meetingId: id,
        })
        .then((res) => {
          this.meetingId = id;
          this.morPathModal = true;
          this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
            "refreshData",
            null,
            this.rooms,
            null,
            null,
            null,
            null,
            "Allow"
          );
          //   发送系统在线审核消息
          this.$app
            .post("/boardroom/getroominfobyid", {
              pkid: this.$store.state.app.meetingRoomId,
            })
            .then((res) => {
              if (res.data.code == 0) {
                if (res.data.data.userIds != "") {
                  // 向后台发送审批通知命令，带上审批人员集合id数据
                  this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                    "meetingAudit",
                    { userIds: res.data.data.auditUserIds },
                    null,
                    null,
                    null,
                    null,
                    [this.$store.state.app.enums.clientType.SYSTEM],
                    "Allow"
                  );
                }
              }
            });
        });
    },
    // getDateFc(){//获取初始化数据函数集合
    //     //   获取设备信息
    //   this.$app.get("/admin/publicNode/getAll").then(res => {
    //     if (res.data.code === 0) {
    //       this.publicNodeList = res.data.data;
    //     }
    //   });
    // },
    // 结束

      // 选中发起人
    changeRadio(data,i){
      var that=this
      that.choosePersonRecordData=null
      let currDept = that.deptUserList[i];
      let selectedData =  currDept.userList.find((item) => {
        return item.userID==data
      });
      this.originatorName = selectedData.userName
    },
    //清空发起人框
    clearCreator () {
      this.step.creator = "";
      this.step.originatorName = "";
      this.step.originator = "";
      this.isClear = true;
      setTimeout(() => {
        this.isClear = false;
      }, 200);
    },
    showPerPeople (e) {
      var that = this
      if (this.noEdit) return;
      e.stopPropagation();
      e.preventDefault();
      setTimeout(() => {
        if (!this.isClear) {
          this.perPeopleModal = true;
          that.choosePerson = Number(that.step.originator);
        }
      }, 100);
    },
    findDeptData (data) {
      for (let item of data) {
        this.userListData = this.userListData.concat(item.userList);
        if (item.children) {
          this.findDeptData(item.children);
        }
      }
    },
    // 确认人员
    addUserConfirm (choosePerson,choosePersonRecordData) {
      this.step.originator = choosePerson;
      this.step.originatorName = choosePersonRecordData.nickname;
      this.selectRadioUser = {
        id: choosePerson,
        nickname: choosePersonRecordData.nickname,
      }
      this.$Message.success("选择发起人成功");
      this.perPeopleModal = false;
    },
    // 根据部门ID获取人员集合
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
              this.$nextTick(()=>{
                this.modelUserData = JSON.parse(JSON.stringify(userData));
              })
            }else{
              this.modelUserData = userData;
            }

          }
        });
    },
    timeVaildate (type) {
      let openTime = this.step.openDateTime + " " + this.step.openDefTime;
      let closeTime = this.step.openDateTime + " " + this.step.closeDefTime;
      if (new Date(openTime).getTime() >= new Date(closeTime).getTime()) {
        if (type == "open") {
          this.$Message.warning("开始时间不得大于结束时间");
          this.openTimeVaildate = true;
        } else {
          this.$Message.warning("结束时间不得小于开始时间");
          this.closeTimeVaildate = true;
        }
        return false;
      } else {
        this.openTimeVaildate = false;
        this.closeTimeVaildate = false;
        return true;
      }
    },
    /**
     * 修改开会时间
     */
    changeOpenDefTime (val) {
      if (this.timeVaildate("open")) {
        this.getNowData1();
        this.getMeetingTime();
        this.$set(this.occData, 0, this.step.openTime);
        this.getNowData();
        this.checkClashDetail(
          this.step.openTime,
          this.step.closeTime,
        );
      }
    },
    //根据是否是周期会议得到当前时间
    getMeetingTime () {
      if (this.step.isCycle == 1) {
        if (this.step.openDateTime[0]) {
          this.step.openTime =
            this.step.openDateTime[0] + " " + this.step.openDefTime;
        }
        if (this.step.openDateTime[1]) {
          this.step.closeTime =
            this.step.openDateTime[1] + " " + this.step.closeDefTime;
        }
      } else {
        this.step.openTime =
          this.step.openDateTime + " " + this.step.openDefTime;
        this.step.closeTime =
          this.step.openDateTime + " " + this.step.closeDefTime;
      }
    },
    changeCloseDefTime (val) {
      // 验证时间是否通过
      if (this.timeVaildate("close")) {
        this.$set(this.occData, 1, val);
        this.$set(this.occData, 0, this.step.openDefTime);
        this.changeLineTime(this.occData);
        this.getNowData();
        this.getNowData1();
        this.getMeetingTime();
        this.checkClashDetail(
          this.step.openTime,
          this.step.closeTime,
        );
      }
    },
    changeDate (val) {
      this.step.openDateTime = val;
      this.getMeetingTime();
      this.$set(this.occData, 0, this.step.openTime);

      this.checkClashDetail(
        this.step.openTime,
        this.step.closeTime,
        true,
      );
      this.getNowData();
      this.getNowData1();
    },
    changeLineTime (arr) {
      this.step.openDefTime = arr[0];
      // this.step.openTime = this.step.openTime.split(" ")[0] + " " + arr[0];
      // @cs:防止预约不是当天的会议，读取错误的开始日期导致时间轴被禁用
      this.step.openTime = this.step.openDateTime + " " + arr[0];

      this.openDefTime = arr[0];
      if (arr.length > 0) {
        this.step.closeDefTime = arr[1];
        this.step.closeTime = this.step.closeTime.split(" ")[0] + " " + arr[1];
      }
      this.occData[0] = this.step.openTime;
      this.occData[1] = arr[1];
      this.timeVaildate("open");
      this.timeVaildate("close");
    },
    checkConflicts () {
      this.getMeetingTime();
      this.checkClashDetail(
        this.step.openTime,
        this.step.closeTime,
      );
    },
    //设置结束不可选时间
    getNowData1 () {
      if (this.isAdd) {
        // 判断如果结束小时等于开始小时 开始时间分钟之前都不能选，否则就可以选择。
        let time1 = this.step.openDefTime.split(":")[0];
        let min1 = this.step.openDefTime.split(":")[1];
        let time2 = this.step.closeDefTime.split(":")[0];
        this.disAbleMin1 = [];
        if (time1 == time2) {
          for (let i = 0; i <= min1; i++) {
            this.disAbleMin1.push(i);
          }
        } else {
          this.disAbleMin1 = [];
        }
      }
    },
    //设置不可选时间
    getNowData () {
      if (this.isAdd) {
        let nowData = new Date();
        let nowDate = nowData.format("yyyy-MM-dd");
        let [hour, min] = [nowData.getHours(), nowData.getMinutes()];
        if (nowDate == this.step.openDateTime) {
          this.disAbleHour = [];
          this.disAbleMin = [];
          for (let i = 0; i < hour; i++) {
            this.disAbleHour.push(i);
          }
          //如果当前时间和选中的开始时间一致；就限制分钟，如果不就不限制；
          if (hour == this.step.openDefTime.split(":")[0]) {
            for (let i = 0; i < min; i++) {
              this.disAbleMin.push(i);
            }
            if(Number(this.step.openDefTime.split(':')[1])<Number(min)){
              this.step.openDefTime = this.step.openDefTime.split(':')[0] + ":" + (min<10?"0" + min: min)
            }
          } else {
            this.disAbleMin = [];
          }
        } else {
          this.disAbleHour = [];
          this.disAbleMin = [];
        }
      }
    },
    // 选择多会议室方法
    chageMode() {
      // 初次进入不执行
      if(this.isInit){
        this.isInit = false;
        return
      }
      let openTime = this.step.openDateTime + " " + this.step.openDefTime;
      let closeTime = this.step.openDateTime + " " + this.step.closeDefTime;
      if (this.step.openDateTime && this.step.openDefTime) {
        this.checkClashDetail(openTime, closeTime, true);
      } else{
        this.checkClashDetail(this.step.openTime, this.step.closeTime, true);
      }
    },

    //查看会议是否冲突   isLoadPublic:是否赋值会议室下的设备数据和会议室下的会议信息
    checkClashDetail (sTime, eTime, isLoadPublic) {
      let that = this;

      let meetingRoomNos = [];

      meetingRoomNos.push(this.step.mainRoomNo);

      if (this.step.branchRoomNos.length >0) {
        meetingRoomNos = meetingRoomNos.concat(this.step.branchRoomNos);
      }

      // this.$app
      //   .post("/meeting/appoint/room/info", {
      //     roomNos: roomList,
      //     appointStatuses: [
      //       meetingAppointStatusEnum.auditing,
      //       meetingAppointStatusEnum.pass,
      //     ],
      //     meetingStatuses: [
      //       meetingStatusEnum.notStarted,
      //       meetingStatusEnum.progress,
      //     ],
      //     roomNo: this.$store.state.app.meetingRoomNo,
      //     meetingStartDateTime: sTime,
      //     meetingEndDateTime: eTime,
      //   })
      //   .then((res) => {
      //     if (res.data.code == 0) {
      //       that.clashDetail = res.data.data.roomJsons[0].meetingList.filter(
      //         (item) => {
      //           return (item.meetingId !== that.step.newMeetingId && item.meetingStatus != 2);
      //         }
      //       );

      //       if (isLoadPublic) {
      //         // 会议室下的设备数据
      //         that.publicNodeList = res.data.data.publicNodes;
      //         that.meetingDatas = res.data.data.roomJsons[0].meetingList.filter(
      //           (item) => item.meetingId !== that.step.newMeetingId
      //         );
      //       }
      //     }
      //   });
    
      let openTime = sTime.split(" ")[0];
      let closeTime = eTime.split(" ")[0];

      this.$app
        .post("/meeting-appoint/meeting-list", {
          roomNos: meetingRoomNos,
          openTime: openTime,
          closeTime: closeTime,
          meetingStatuses: [
            this.$store.state.app.enums.meetingStatus.SHZ,
            this.$store.state.app.enums.meetingStatus.notStarted,
            this.$store.state.app.enums.meetingStatus.progress,
            this.$store.state.app.enums.meetingStatus.prepare,
          ]
        })
        .then((res) => {
          if (res.data.code == 0) {
            that.clashDetail = res.data.data.filter(
              (item) => {
                let openTime = "";
                let closeTime = "";
                if (sTime.split(" ").length > 1) {
                  openTime = new Date(sTime).getTime();
                  closeTime = new Date(eTime).getTime();
                } else{
                  openTime = new Date(sTime + " " + that.step.openDefTime).getTime();
                  closeTime = new Date(eTime + " " + that.step.closeDefTime).getTime();
                }

                item.openTime = new Date(item.openTime).getTime();
                item.closeTime = new Date(item.closeTime).getTime();

                let isFlag = this.doTimeRangesOverlap(openTime,closeTime,item.openTime,item.closeTime);
                
                return (item.pkid !== that.step.newMeetingId && item.status != 2 && isFlag);
              }
            );
            
            that.meetingDatas = res.data.data.filter(
              (item) =>{
                item.openTime = this.$misc.formatDate(new Date(item.openTime));
                item.closeTime = this.$misc.formatDate(new Date(item.closeTime));
                return item.pkid !== that.step.newMeetingId
              } 
            );
          }
        });
    },
    // 判断时间段是否冲突
    doTimeRangesOverlap(range1Start, range1End, range2Start, range2End) {  
      // 判断两个时间段是否有重叠  
      return (range1End >= range2Start) && (range2End >= range1Start);  
    },

    //全选点击事件
    handleCheckAll () {
      if (this.indeterminate) {
        this.checkAll = true;
      } else {
        this.checkAll = !this.checkAll;
      }
      this.indeterminate = false;
      if (this.checkAll) {
        this.copyItemIdList = [0, 1, 2, 3];
      } else {
        this.copyItemIdList = [];
      }
    },
    //单击复选框事件
    checkAllGroupChange (data) {
      if (data.length === 4) {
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
    validateMeetingTitle (rule, value, callback) {
      if (!value) {
        return callback(new Error("请填写会议名称"));
      } else {
        return callback();
      }
      /*      this.$app
              .post("/navigation/meeting/validationMeetingName", {
                meetingName: value,
                pkid: this.step.newMeetingId,
              })
              .then((res) => {
                if (res.data.data.status == 1) {
                  this.copyInfoModal = false;
                  return callback(new Error("会议名称已存在"));
                } else {
                  callback();
                }
              });*/
    },
    //特殊字符验证
    stopSpecial (e) {
      let reg = new RegExp(this.$misc.reg);
      e.target.value = e.target.value.replace(reg, "");
    },
    pageBack () {
      // 获取跳转的标识
      let jump = this.$route.query.jump;
      // 判断标识是否有效
      if (jump) {
        // 有效跳转到会议列表中传入对应的标识
        this.$router.push({
          name: "meeting-list",
          query: {
            // 跳转列表标识，用于返回的时候跳转到那个列表中
            jump: jump,
          },
        });
      } else {
        // 无效则返回上一页面数据
        this.$router.go(-1);
      }
    },

    nextStep (bolStaus) {

      if (!this.noEdit) {
        let nowTime = new Date().getTime();
        let openTime = new Date(this.step.openDateTime + " " + this.step.openDefTime).getTime();
        if (openTime < nowTime) {
          this.$Message.error("开始时间不得小于当前时间");
          return
        } else if (this.closeTimeVaildate || this.openTimeVaildate) {
          this.$Message.error("开始与结束时间冲突，请重新选择");
          return
        } else if (this.clashDetail.length) {
          this.$Message.error("会议时间冲突，请重新选择");
          return
        }
      }
      if (this.isCopy && this.isSteps) {
        this.openCopyModal();
      } else if (this.noEdit) {
        // 如果为不可编辑状态则直接下一步
        //跳转到指定位置
        let stepTemp = this.$store.state.app.wizardStepNumTemp;
        if (stepTemp > this.stepNum) {
          //事件监听到父级执行
          this.$emit("submitFun", stepTemp);
        } else {
          //事件监听到父级执行
          this.$emit("submitFun", "next");
        }
      } else {
        if (this.step.remindTypes && this.step.remindTypes.length > 0) {
          // 一闪而过的提示要它干嘛？这个设置是默认的，不需要提示，注释掉
          // this.$Message.info(
          //   "选择多种通知方式，会同时发送！系统管理->参数配置管理->高级配置->通知功能开关可以关闭！"
          // );
        }
        this.copyItemIdList = [0, 1, 2, 3];
        this.handleSubmit(bolStaus);
      }
    },

    openCopyModal () {
      this.copyInfoModal = true;
    },

    handleSubmit (bolStaus) {
      var that = this;
      that.$refs["step"].validate((valid) => {
        if (valid) {
          that.copyInfoModal = false;
          if (
            that.step.mainRoomNo.length > 0
          ) {
            if (
              that.step.navigationId == null ||
              that.step.navigationId == ""
            ) {
              that.step.navigationId = that.$route.query.navigationId;
            }
            if (
              that.step.templateMeetingId == null ||
              that.step.templateMeetingId == ""
            ) {
              that.step.templateMeetingId = that.$route.query.templateMeetingId;
            }
            if (
              that.step.newMeetingId == null ||
              that.step.newMeetingId == ""
            ) {
              that.step.newMeetingId = that.$route.query.meetingId;
            }
            if (
              that.step.newMeetingId == null ||
              that.step.newMeetingId == ""
            ) {
              that.step.newMeetingId =
                that.$store.state.app.navigationMeetingId;
            }

            let newOpenTime =
              new Date(that.step["openDateTime"]).format("yyyy-MM-dd") +
              " " +
              that.step["openDefTime"];
            let closeOpenTime =
              that.step["closeDefTime"] == ""
                ? ""
                : new Date(that.step["openDateTime"]).format("yyyy-MM-dd") +
                " " +
                that.step["closeDefTime"];
            [that.step.openTime, that.step.closeTime] = [
              newOpenTime,
              closeOpenTime,
            ];
            // 显示loading
            that.$store.commit("changeShowLoading", {
              status: true,
              text: that.isEdit ? "保存会议中" : "新增会议中",
            });
            // 选择性复制
            that.step.checkUser = that.copyItemIdList.indexOf(0) !== -1;
            that.step.checkTopic = that.copyItemIdList.indexOf(1) !== -1;
            that.step.checkDatum = that.copyItemIdList.indexOf(2) !== -1;
            that.step.checkVote = that.copyItemIdList.indexOf(3) !== -1;
            // 会议是否为重新发起预约
            if (that.$route.query.isReissueAppoint) {
              that.step.isReissueAppoint = true;
            }

            if(that.publicNodeSelect.length>0){
              that.step.meetingDetail.publicNodeIds = that.publicNodeSelect.join(",");
            }
         

            that.step.extendPropertyInfos = [];
            that.extendPropertyInfos.map((item)=>{
              that.step.extendPropertyInfos.push({
                propertyId: item.pkid,
                value: item.value? item.value: "",
              })
            })

            that.step.remindType=0
            if(that.step.remindTypes.length>0){
              that.step.remindTypes.map((item,index)=>{
                that.step.remindType=that.step.remindType+item
              })
            }

       
            that.$app
              .post("/meeting-appoint/meeting-copy", that.step)
              .then((res) => {
                setTimeout(() => {
                  that.$store.commit("changeShowLoading", {
                    status: false,
                    text: "",
                  });

                  if (res.data.code == 0) {
                    // 存储会议密级,在添加参会人员页面中使用
                    localStorage.setItem("encryptLevel", that.step.encryptLevel); 

                    that.$store.commit("setNavigationMeetingId", res.data.data.pkid);
                    that.$store.commit(
                      "setIsNavigationAppoint",
                      that.step.isAppoint
                    );
                    that.step.newMeetingId = res.data.data.pkid;

                    //跳转到指定位置
                    let stepTemp = that.$store.state.app.wizardStepNumTemp;
                    if (!bolStaus) {
                      // 是否普通会议 是的话过滤
                      if (stepTemp > that.stepNum) {
                        //事件监听到父级执行
                        that.$emit("submitFun", stepTemp);
                      } else {
                        //事件监听到父级执行
                        that.$emit("submitFun", "next");
                      }
                    }

                      // that.$app
                      //   .post("/navigation/meeting/checkRooms", {
                      //     oldMeetingId: that.step.templateMeetingId,
                      //     newMeetingId: that.step.newMeetingId,
                      //   })
                      //   .then((res) => {
                      //     if (bolStaus) {
                      //       that.saveOk(that.step.newMeetingId);
                      //     } else {
                      //     }
                      //   });
                  } else {
                    that.$Message.error(res.data.msg);
                  }
                }, 1000);
              });
          } else {
            that.$Message.info("请选择会议室！");
          }
        }
      });
    },

    setOpenTime: function (openTime) {
      // this.endTimeOptions = {
      //     disabledDate(date) {
      //         return date.valueOf() < new Date(openTime).valueOf();
      //     }
      // };
      this.step.openDateTime = openTime;
    },
    //判断时分大小  如果t1比t2小 返回true，否则返回false
    judgeTime (t1, t2) {
      let t11 = t1.split(":");
      let t21 = t2.split(":");
      if (t11[0] > t21[0]) {
        return true;
      } else if (t11[0] < t21[0]) {
        return false;
      } else {
        if (t11[1] > t21[1]) {
          return true;
        } else if (t11[1] < t21[1]) {
          return false;
        } else {
          //一样大
          return false;
        }
      }
    },

    // 获取会议室接口（整合）
    getUrlsrc(meetingId){
      var that = this
      return new Promise(function (resolve) {
        if(meetingId){ //根据会议id来获取会议室如果会议室id为空返回当前操作会议室
          that.$app.post("/roomMeeting/meetingRoomList", { meetingId: meetingId }).then((res) => {
            if (res.data.code == 0) {
              that.rooms = [];
              that.step.branchRoomNos = [];
              res.data.data.map((item)=>{
                that.rooms.push(item.roomNo);

                if (res.data.data.length == 1) {
                  that.step.mainRoomNo = res.data.data[0].roomNo;
                  return
                }
                if (item.isPrimary) {
                  that.step.mainRoomNo = item.roomNo;
                } else{
                  that.step.branchRoomNos.push(item.roomNo)
                }
              })

              if (!that.step.mainRoomNo) {
                that.step.mainRoomNo = this.$route.query.roomNo;
              }
              
              that.$app.post("/boardroom/info", { roomNo: that.step.mainRoomNo }).then((result) => {
                if (result.data.code == 0) {
                  that.getPublicNodeList(result.data.data.publicNodeIds);
                } else {
                  that.$Message.info("请求失败");
                }
              });

            } else {
              that.$Message.info("getMeetingRooms请求失败！");
            }
            resolve()
          });
        }else{ //返回当前操作会议室
          that.$app.post("/boardroom/info", { roomNo: that.getMeetingRoomNo }).then((result) => {
            if (result.data.code == 0) {
              let newArray = [];
              newArray.push(result.data.data.roomNo);
              that.rooms = newArray;

              that.step.mainRoomNo = that.getMeetingRoomNo;
              that.step.branchRoomNos = [];
              that.getPublicNodeList(result.data.data.publicNodeIds);
            } else {
              that.$Message.info("请求失败");
            }
            resolve()
          });
        }
      })
    },
    // 获取设备类型
    getPublicNodeList(ids){
      this.publicNodeList = [];
      if (ids) {
        this.$app
          .post("/admin/publicNode/list?a=" + Math.random(), { publicNodeIds: ids.split(",") })
          .then((response) => {
            if (response.data.code == 0) {
              // 赋值设备集合数据
              this.publicNodeList = response.data.data;
            } else{
              this.$Message.error(res.data.msg);
            }
          });
      } else{
      }
    },
    // 

    getRoomMeeting (meetingId) {
      this.$app
        .post("/roomMeeting/meetingRoomList", { meetingId: meetingId })
        .then((res) => {
          if (res.data.code == 0) {
            this.rooms = [];
            res.data.data.map((item)=>{
              this.rooms.push(item.roomNo);
            })
          } else {
            this.$Message.info("getMeetingRooms请求失败！");
          }
        });
    },
    getMeetingInfo (importMeetingId) {
      let self = this;
      //会议完善列表跳转时传入
      let meetingId = this.$route.query.meetingId;
      let meetingTemplateId = this.$route.query.meetingTemplateId
      if (!meetingId) {
        //添加会议后保存的新会议ID
        meetingId = this.$store.state.app.navigationMeetingId;
      }
      if (importMeetingId) {
        meetingId = importMeetingId;
      }
      let isTemplateMeetingId = false;

      if (!meetingId) {
        //选择会议模板时传入
        meetingId = this.$route.query.templateMeetingId;
        isTemplateMeetingId = true;
      }
      let isCopy = this.$route.query.isCopy;
      // 区分是否是从下一步返回来的
      if(isCopy && this.isBack){
        this.isCopy = isCopy;
      } else{
        isCopy = false
      }

      this.$app
        .post("/meeting-appoint/navigation/meeting-info", {
          meetingId: meetingId,
          isCopy: isCopy,
          // roomNo: this.getMeetingRoomNo,
        })
        .then((res) => {
          if (res.data.code == 0) {

            // res.data.data.encryptLevel=5
            // 回显基础设施
            self.step = res.data.data;
            let publicArray = res.data.data.meetingDetail.publicNodeIds;
            self.publicNodeSelect = [];
            if (publicArray) {
              self.publicNodeSelect = publicArray.split(",");
            } 
            // if (returnPublicArray[0]) {
            //   self.publicNodeSelect = returnPublicArray.map((obj) => {
            //     return +obj;
            //   });
            // }

            //回显预约人
            self.$set(
              self.step,
              "originator",
              res.data.data.originator
                ? res.data.data.originator
                : sessionStorage.getItem("setUserId")
            );
            self.$set(
              self.step,
              "originatorName",
              res.data.data.originatorName
                ? res.data.data.originatorName
                : sessionStorage.getItem("userName")
            );

            self.selectRadioUser = {
              id: res.data.data.originator? res.data.data.originator: sessionStorage.getItem("setUserId"),
              nickname: res.data.data.originatorName? res.data.data.originatorName: sessionStorage.getItem("userName"),
            }

            // 是否有通知方式展示
            self.step.isAppoint = res.data.data.isAppoint;
            // 显示参会人员
            self.step.participants = res.data.data.participants;
            // 修改会议状态
            self.step.meetingStatus = 1;
            // 默认赋值时间
            // 通过newMeetingId来判断用户是否为新增或者编辑状态
            if (!self.step.newMeetingId && self.$route.query.startTime) {
              // 判断用户是否为排期表选择时间进来的
              // 添加状态使用用户选择的时间
              self.step.openDateTime =
                self.$route.query.startTime.split(" ")[0];
              self.step.openDefTime = self.$route.query.startTime.split(" ")[1];
              self.step.closeDefTime =
                self.$route.query.endTime.split(" ")[1] == "00:00:00"
                  ? "23:59:59"
                  : self.$route.query.endTime.split(" ")[1];
            } else {
              let openTime = new Date(self.step.openTime).getTime() +  1000 * 60 * 10;
              self.step.openTime = this.$misc.formatDate(new Date(openTime));
              let openTimeMs = new Date(self.step.openTime).getTime();
              let nowTimeMs = new Date().getTime();
              
              if (openTimeMs < nowTimeMs) {
                let closeTimeMs = new Date(self.step.closeTime).getTime();
                let differenceTime = closeTimeMs - openTimeMs;
                self.step.openTime = this.$misc.formatDate(new Date(nowTimeMs + 1000 * 60));
                self.step.closeTime = this.$misc.formatDate(new Date(nowTimeMs + differenceTime + 1000 * 60));
                this.$Message.info("会议时间已过期，已改为当前时间");
              }
              // 编辑预约页面都使用后台传入的时间
              self.step.openDateTime = self.step.openTime.split(" ")[0];
              self.step.openDefTime = self.step.openTime.split(" ")[1];
              self.step.closeDefTime =
                self.step.closeTime.split(" ")[1] == "00:00:00"
                  ? "23:59:59"
                  : self.step.closeTime.split(" ")[1];
            }
            self.occData = [];
            self.occData.splice(0, self.occData.length - 1);
            self.occData.push(
              self.step.openDateTime + " " + self.step.openDefTime
            );
            self.occData.push(self.step.closeDefTime);

            // let openTimes = this.step.openTime.split(" ")
            // let closeTimes = this.step.closeTime.split(" ")
            // [
            //   this.step.openDateTime,
            //   this.step.openDefTime,
            //   this.step.closeDateTime,
            //   this.step.closeDefTime
            // ] = [openTimes[0], openTimes[1], closeTimes[0], closeTimes[1]];
            self.$store.commit(
              "setNavigationMeetingId",
              res.data.data.pkid
            );

            // 设置不可选时间
            self.getNowData()
            self.getNowData1()

            // if(res.data.data.pkid){
            //   self.step.newMeetingId=pkid
            // }
            let newMeetingId = res.data.data.pkid
              ? res.data.data.pkid
              : res.data.data.templateMeetingId;

            //开始获取会影响的会议室
            self.getRelMeetingRooms(meetingId,isCopy).then(()=>{
              // 查看会议是否冲突
              self.checkClashDetail(
                self.step.openDateTime,
                self.step.openDateTime,
                true
              );
            });
            // self.step.dingdingDate = 0;

          }
          this.getMeetingProperties(meetingId,self.step.meetingTemplateId,isTemplateMeetingId);

          this.changeEncryptLevel();
        });
    },
    // 获取会议拓展字段
    getMeetingProperties (meetingId,meetingTemplateId,isTemplateMeetingId) {
      if (isTemplateMeetingId) {
        meetingId = null;
      }
      this.$app.post("/meeting-appoint/meetingProperties", { "meetingId": meetingId, "meetingTemplateId": meetingTemplateId  }).then(
        res => {
          if (res.data.code == 0) {
            this.extendPropertyInfos = res.data.data;
            this.extendPropertyInfos.map((item)=>{
              if (item.extendFieldValue.value) {
                item.value = item.extendFieldValue.value;
              }
            })
          } else {
            this.$Message.error(res.data.msg)
          }
        }
      )
    },
    // 获取最终该会议可用会议室及其会议室信息
    getRelMeetingRooms(meetingId,isCopy){
      var self =this
      // 获取所有会议室
      return new Promise(function (resolve) {
        self.$app.post("/boardroom/list",{
          statuses: [JSON.parse(sessionStorage.getItem('emums')).boardRoomStatus.enabled],
        }).then(res => {
           if (res.data.code == 0) {
            self.roomList = res.data.data;
            // 判断存不存在newMeetingId字段如果不存在判断isCopy字段是否存在，若都不存在值为Null
            let thisMeetingId=self.step.pkid?self.step.pkid:isCopy?meetingId:null
            self.getUrlsrc(thisMeetingId).then(()=>{
              resolve();
            })

          } else {
            resolve();
            self.$Message.info("请求失败");
          }
        }).catch(()=>{
          resolve();
        });
      })

    },
    // 获取通知方式配置数据
    getNoticeManner () {
      let that = this;
      this.$app
        .post("/paramSystem/getConfigList", {
          configNos:[
            // 通知方式
            this.$store.state.configNos.systemConfigNos.meeting_notification_method,
            // 是否开启多会议室
            this.$store.state.configNos.systemConfigNos.enable_multi_room,
          ]
        })
        .then((res) => {
          // 判断获取数据是否成功
          if (res.data.code == 0) {
            res.data.data.map((item)=>{
              switch (item.configNo) {
                // 通知方式
                case this.$store.state.configNos.systemConfigNos.meeting_notification_method:
                  // 判断数据值是否有值
                  if (item.configValue) {
                    try {
                      // 有值则使用数据
                      var noticeMannerList = JSON.parse(item.configValue);
                      // 根据获取的字符串替换值
                      that.noticeMannerList.isOpen = noticeMannerList.isOpen === "true" && noticeMannerList.value.length > 0;
                    } catch (error) {
                      that.noticeMannerList = { isOpen: false, value: [] };
                    }
                  } else {
                    // 否则使用默认的
                    that.noticeMannerList = { isOpen: false, value: [] };
                  }
                  
                  if (that.noticeMannerList.isOpen) {
                    // 通知方式赋值
                    let enums = JSON.parse(sessionStorage.getItem("emums"));
                    // 微信通知功能暂时不需要
                    // delete enums.remindType["wechat"];
                    for (let key in enums.remindType) {
                      let name = "";
                      switch (key) {
                        case "email":
                          name = "邮箱";
                          // 根据通知方式配置显示
                          if (noticeMannerList.value.indexOf(enums.remindType[key]) > -1) {
                            // 放入配置的数据
                            that.remindWay.push({
                              code: enums.remindType[key],
                              message: name,
                            });
                          }
                          break;
                        case "phone":
                          name = "电话";
                          // 根据通知方式配置显示
                          if (noticeMannerList.value.indexOf(enums.remindType[key]) > -1) {
                            // 放入配置的数据
                            that.remindWay.push({
                              code: enums.remindType[key],
                              message: name,
                            });
                          }
                          break;
                        case "sms":
                          name = "短信";
                          // 根据通知方式配置显示
                          if (noticeMannerList.value.indexOf(enums.remindType[key]) > -1) {
                            // 放入配置的数据
                            that.remindWay.push({
                              code: enums.remindType[key],
                              message: name,
                            });
                          }
                          break;
                        case "wechat":
                          name = "微信";
                          // 根据通知方式配置显示
                          if (noticeMannerList.value.indexOf(enums.remindType[key]) > -1) {
                            // 放入配置的数据
                            that.remindWay.push({
                              code: enums.remindType[key],
                              message: name,
                            });
                          }
                          break;
                        case "dingding":
                          name = "钉钉";
                          // 根据通知方式配置显示
                          if (noticeMannerList.value.indexOf(enums.remindType[key]) > -1) {
                            // 放入配置的数据
                            that.remindWay.push({
                              code: enums.remindType[key],
                              message: name,
                            });
                          }
                          break;
                      }
                    }
                  }
                  break;
                // 是否开启多会议室
                case this.$store.state.configNos.systemConfigNos.enable_multi_room:
                  this.multipleUnit = item.configValue == 1? true: false;
                  break;
              
                default:
                  break;
              }
            })
          }
        });
    },
     // 控制密码是否可见
     changeIcon() {
      this.seen = !this.seen;
    },

    getEncryptLevelList(data){
      // console.log(data)
      var encryptLevelList=JSON.parse(data.configValue)
      
      var numberData=[]
      encryptLevelList.levelConfigOptinosList.map((item,index)=>{
        // item.isDisabled=false
        numberData.push(item.optionValue)
      })

      // numberData.sort(function(a, b) { return b-a; });
      this.isMeetingPass=encryptLevelList.levelConfigOptinosList[0].secret
      
      // console.log(encryptLevelList.levelConfigOptinosList,numberData)
      this.encryptLevelList=encryptLevelList.levelConfigOptinosList
      
    },
  },

  created () {
    // this.userEncryptLevel = sessionStorage.getItem("userEncryptLevel");
    // if (this.userEncryptLevel === "") {
    //   this.userEncryptLevel = this.$store.state.app.encryptLevelList[0].leve;
    // }
    this.encryptLevelList=JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelList))

    this.isMeetingPass=this.encryptLevelList[0].isConfidential

    
    // 判断当前页面是否为编辑状态
    if (this.$route.query.isEdit != undefined) {
      this.isEdit = JSON.parse(this.$route.query.isEdit);
    }
    if (this.$route.query.noEdit != undefined) {
      this.noEdit = JSON.parse(this.$route.query.noEdit);
    }
    // this.initDeptList();
  },

  mounted: function () {
    // 获取会议信息
    this.getMeetingInfo();

    // 获取通知方式配置数据
    this.getNoticeManner();

  },
};
</script>
<style lang="less" scoped>
#wizardDiv {
  & > .step-div {
    overflow: auto;
    padding-bottom: 50px;
    position: relative;
  }
  .wizardMain {
    position: absolute;
    width: 100%;
    top: 60px;
    bottom: 50px;
  }
}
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
.step-form {
  padding-right: 5%;
  :global(.iconBox24) {
    width: 29px;
    height: 24px;
    padding-left: 5px;
    // :global(img){
    //   line-height: 24px;
    //   margin-left: 5px;
    // }
    // & > img {

    // }
  }
}
.timerBox {
  display: inline-block;
  position: relative;
  .errorTxt {
    position: absolute;
    bottom: -30px;
    left: 0;
    color: #ed3f14;
  }
}
.selectHide{
  /deep/.ivu-tag{
    // display: flex;
    // align-items: center;

    .ivu-tag-text{
      display: inline-block;
      max-width: 190px;
      overflow: hidden;
      text-overflow:ellipsis;
      white-space: nowrap;
    }

    .ivu-icon{
      top: -5px;
    }
  }


}
.item_error /deep/ .ivu-input {
  border: 1px solid #ed3f14;
}
.showNo{
  position: relative;
}

.showNo::before{
  
    content: '*';
    display: inline-block;
    margin-right: 4px;
    line-height: 1;
    font-family: SimSun;
    font-size: 12px;
    color: #ed3f14;
    position: absolute;
    top: 10px;
    left: 38px;
}
.textTit{
  width: 88%;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.homeModalCard {
  height: 100px;
  overflow: hidden;
  width: 180px;
  display: inline-block;
  background-color: #f9fafc;
  border: 1px solid #e8eaec;
  border-radius: 4px;
  cursor: pointer;
  text-align: center;
  padding-top: 21px;
  &:hover {
    border: 1px solid #2d8cf0;
  }
  p {
    margin-top: 10px;
  }
}
</style>
