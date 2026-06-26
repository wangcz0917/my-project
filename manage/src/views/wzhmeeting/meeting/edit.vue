<style lang="less">
#meetingEditVue {
  // height: 100%;
  // :global(.ivu-card){
  //   height: 100%;
  // }
  // >:global(.ivu-row){
  //   height: 100%;
  //   &>.ivu-card-bordered{
  //     position: relative;
  //     overflow: auto;
  //     padding-bottom: 50px;
  //   }
  //   &>.step-form{
  //     overflow: auto;
  //   }
  .editButtonBox {
    // position: absolute;
    // height: 40px;
    background: #fff;
    bottom: 0;
    // left: 0;
    // width: 99%;
    margin: 0;
    text-align: right;
    box-sizing: border-box;
  }
  // }

  /deep/.iconBox24 {
    width: 24px;
    height: 24px;
    & > img {
      line-height: 24px;
    }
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

  .showNo{
    position: relative;
  }

  .showNo>label::before{
      content: '*';
      display: inline-block;
      margin-right: 4px;
      line-height: 1;
      font-family: SimSun;
      font-size: 12px;
      color: #ed3f14;
  }
}
</style>

<template>
  <div id="meetingEditVue">
    <Row>
      <Card>
        <p slot="title"
           v-if="showAdd">
          <Icon type="ios-list"></Icon> 添加会议
        </p>
        <p slot="title"
           v-else>
          <Icon type="ios-list"></Icon> 修改会议
        </p>
        <Row>
          <Form class="step-form"
                ref="step"
                :model="step"
                :rules="stepRules"
                :label-width="120">

            <FormItem label="会议名称："
                      prop="meetingName">
              <Input v-model.trim="step.meetingName"
                     type="text"
                     placeholder="请输入名称" />
            </FormItem>

            <FormItem label="开会时间："
                      prop="openTime">
              <DatePicker format="yyyy-MM-dd HH:mm"
                          v-model.trim="step.openTime"
                          :options="startTimeOptions"
                          type="datetime"
                          placeholder="开会时间"
                          @on-change="changeOpenDefTime"></DatePicker>
            </FormItem>

            <FormItem label="闭会时间："
                      prop="closeTime">
              <DatePicker format="yyyy-MM-dd HH:mm"
                          v-model.trim="step.closeTime"
                          :options="endTimeOptions"
                          type="datetime"
                          placeholder="闭会时间"
                          @on-change="changeEndDefTime"></DatePicker>
            </FormItem>

            <FormItem label="参会人员：" >
                <Input v-model.trim="step.participants" type="text" placeholder="请输入参会人员" />
            </FormItem>
            <FormItem label="基础设施："
                      v-show="publicNodeList.length>0">
              <Checkbox-group v-model="publicNodeSelect"
                              @on-change="checkboxGrouFc">
                <Checkbox v-for="(item,index) of publicNodeList"
                          :label="item.pkid"
                          :key="item.pkid+index">
                  <Avatar class="iconBox24"
                          shape="square"
                          :src="item.uploadUrl+item.img"
                          size="small" />
                  <span class="nodeNameTxt">{{ item.nodeName }}</span>
                </Checkbox>
              </Checkbox-group>
            </FormItem>
            <!-- <FormItem label="会议密级："
                      v-if="$misc.getSecrecySystem()">
              <RadioGroup v-model.trim="step.encryptLevel" @on-change="changeEncryptLevel">
                <Radio 
                  v-for="item,index in encryptLevelList" 
                  :key="index"   
                  :disabled="item.isDisabled" 
                  :label="item.optionValue">
                  {{ item.optionName }}
                </Radio>
              </RadioGroup>
            </FormItem> -->
            <!-- step.encryptLevel<3 -->
            <FormItem label="参会口令：" :class="( isMeetingPass? 'showNo':'') "  prop="meetingPassword">
                 <Input :type="seen?'text':'password'" :icon="seen ?'eye':'eye-disabled'" @on-click="changeIcon" v-model="step.meetingPassword" placeholder="请输入18位以下的参会口令"/>
            </FormItem>
            <FormItem label="状态："
                      prop="mStatus">
              <Select v-model.trim="step.mStatus"
                      placeholder="请选择状态"
                      :disabled="mStatusBl">
                <Option v-for="item in statusList"
                        :value="item.value"
                        :disabled="item.value==3||item.value==8"
                        :key="item.value">{{ item.label }}</Option>
              </Select>
            </FormItem>

            <FormItem label="欢迎词："
                      prop="bigScreenWelcome">
              <Input v-model.trim="step.bigScreenWelcome"
                     type="textarea"
                     :autosize="{minRows: 4}"
                     placeholder="请输入大屏欢迎词" />
            </FormItem>

            <FormItem label="会议简介：" prop="introduction">
              <Input v-model.trim="step.introduction"
                     type="textarea"
                     :autosize="{minRows: 4}"
                     placeholder="请输入会议简介" />
            </FormItem>

            <FormItem :label="item.name + '：'" v-for="item in extendPropertyInfos" :key="item.pkid">
              <Input v-model.trim="item.value"
                     type="text"
                     :maxlength="100"
                     :placeholder="'请输入' + item.name" />
            </FormItem>
            

            <div class="editButtonBox">
              <Button @click="handleBack"
                      style="width:100px;">返回</Button>
              <Button @click="handleSubmit"
                      style="width:100px;margin-left:20px;"
                      type="primary">保存</Button>
            </div>
          </Form>
        </Row>
      </Card>

    </Row>
  </div>
</template>

<script>

export default {
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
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
    const opentimeValidate = (rule, value, callback) => {
      if (that.clashList.length) {
        callback(new Error("所选择的时间与其他会议时间冲突"));
      }else {
        callback();
      }
    };

    const setIsLessOpentime = (rule, value, callback) => {
      let nowTime = new Date().getTime();
      let openTime = new Date(this.step.openTime).getTime();
      
      if (openTime < nowTime) {
        callback(new Error("开始时间不得小于当前时间"));
      }else {
        callback();
      }
    };
    
    const closetimeValidate = (rule, value, callback) => {
      if (that.step.openTime > value) {
        callback(new Error("闭会时间不能小于开会时间"));
      } else if(value){
    
        const dateC = new Date(value)
        const YC = dateC.getFullYear()
        const MC = dateC.getMonth() + 1 < 10 ? '0'+(dateC.getMonth()+1) : dateC.getMonth()+1 
        const DC = dateC.getDate()
        let thisDay=`${YC}-${MC}-${DC}`
        const dateO = new Date(that.step.openTime)
        const YO = dateO.getFullYear()
        const MO = dateO.getMonth() + 1 < 10 ? '0'+(dateO.getMonth()+1) : dateO.getMonth()+1 
        const DO = dateO.getDate()
        let openDay=`${YO}-${MO}-${DO}`

        if(thisDay != openDay){
          callback(new Error("所选择的时间不能跨天"));
        }else{
          callback()
        }
      } else if (that.clashList.length) {
        callback(new Error("所选择的时间与其他会议时间冲突"));
      } else {
        callback();
      }
    };
    const meetingStatus = (rule, value, callback) => {
      if (this.isMeetingTopic && value == 1) {
        callback(new Error("该会议下没有议题,不允许将会议修改为进行中!"));
      } else {
        callback();
      }
    };
    const bigScreenWelcomeValidate = (rule, value, callback) => {
      if (value && value.length > 80) {
        callback(new Error("最多80字"));
      } else {
        callback();
      }
    };
    return {
      meetingUserIds:[],          // 会议下人员的ids
      progressMeetingIds:[],      // 进行中的会议ids
      //会议室占用提示布尔值
      confirmBool: false,
      confirmMettingName: '',//会议名称
      confirmUser: '',//会议名称
      //
      publicNodeList: [],// 会议室下设备集合
      publicNodeSelect: [],// 回显基础设施数据
      ajaxUrl: ajaxUrl,// 请求路径地址
      changeOpenTime: '',
      changeCloseTime: '',
      clashList: [], //冲突会议
      rooms: [],
      isMeetingDatumDelete:0, //删除离线文件
      startTimeOptions: {
        disabledDate (date) {
          return date.valueOf() < Date.now() - 86400000;
        }
      }, //开始日期设置
      endTimeOptions: {
        disabledDate (date) {
          return date.valueOf() < Date.now() - 86400000;
        }
      }, //结束日期设置
      statusList: [
        {
          value: 0,
          label: '未开始'
        }, {
          value: 1,
          label: '进行中'
        }, {
          value: 2,
          label: '已结束'
        }, {
          value: 3,
          label: '已取消'
        }, {
          value: 8,
          label: '未启用'
        }
      ],
      // 记录旧数据
      oldStep: {
        pkid: 0,
        bigScreenWelcome: ''
      },
      mStatusBl: false,//判断是否可以操作
      encryptLevelList:[],
      isMeetingPass:0,
      step: {
        meetingName: '',
        openTime: '',
        closeTime: '',
        sponsor: '',
        theOrganizer: '',
        theOrganizers: '',
        ext1: '',
        ext2: '',
        sort: 0,
        encryptLevel: 4,
        mStatus: '',
        meetingSchedule: '',
        introduction: '',// 会议简介
        bigScreenWelcome: '',// 大屏欢迎词
        pkid: '',
        publicNodeIds: [],// 会议选择设备数据
        participants:"",  // 参会人员
        isMeetingDatumDelete:0, //删除离线文件
        extendPropertyInfos:[
          {
            "propertyId": "",      // 拓展字段id
            "value": ""            // 拓展字段内容
          }
        ]
      },
      extendPropertyInfos:[],     // 拓展信息数组
      isMeetingTopic: false,//判断会议下是否有议题 默认false代表有 true代表没有
      showAdd: true,
      oldMeetingStatus: '',
      stepRules: {
        meetingName: [
          { required: true, trigger: 'blur', message: '请输入会议名称' },
          { trigger: 'blur', validator: meetingNameValidate },
          {trigger: "blur", validator: this.$misc.validateEmoji},
          { type: 'string', max: 100, message: '最多100字', trigger: 'blur' }
        ],
        introduction: [
          {trigger: "blur", validator: this.$misc.validateEmoji},
        ],
        openTime: [
          { required: true, message: '请选择开会时间', trigger: 'blur', type: 'date' },
          { validator: opentimeValidate, trigger: 'blur' },
          { validator: setIsLessOpentime, trigger: 'blur' }
        ],
        closeTime: [
          { required: true, message: '请选择闭会时间', trigger: 'blur', type: 'date' }, { validator: closetimeValidate, trigger: 'blur' }
        ],
        sponsor: [{ trigger: 'blur', validator: this.$misc.validateInput },
        { type: 'string', max: 50, message: '最多50字', trigger: 'blur' }

        ],
        theOrganizer: [{ trigger: 'blur', validator: this.$misc.validateInput },
        { type: 'string', max: 50, message: '最多50字', trigger: 'blur' }
        ],
        theOrganizers: [{ trigger: 'blur', validator: this.$misc.validateInput },
        { type: 'string', max: 50, message: '最多50字', trigger: 'blur' }
        ],
        ext1: [{ trigger: 'blur', validator: this.$misc.validateInput },
        { type: 'string', max: 50, message: '最多50字', trigger: 'blur' }
        ],
        ext2: [{ trigger: 'blur', validator: this.$misc.validateInput },
        { type: 'string', max: 50, message: '最多50字', trigger: 'blur' }
        ],
        mStatus: [
          { required: false, validator: meetingStatus, trigger: 'change' }
        ],
        bigScreenWelcome: [
          { validator: bigScreenWelcomeValidate, trigger: 'blur' }
        ],
        meetingPassword: [
          { validator: this.passwordValid, trigger: 'blur' }
        ],
      },
      seen:false, //密码的眼睛
    };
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
    passwordValid(rule,value,callback) {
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
    //选择设备触发事件、
    checkboxGrouFc (val) {
      this.step.publicNodeIds = val.toString();
    },
    checkClashDetail () {
      let openTime = this.changeOpenTime ? this.changeOpenTime : new Date(this.step.openTime).format('yyyy-MM-dd hh:mm')
      let closeTime = this.changeCloseTime ? this.changeCloseTime : new Date(this.step.closeTime).format('yyyy-MM-dd hh:mm')
      let openDate = openTime.split(" ")[0];
      let closeDate = closeTime.split(" ")[0];
      return this.$app
        .post("/meeting/list", {
          roomNos: this.rooms,
          openTime: openDate,
          closeTime: closeDate,
          meetingStatuses: [
            this.$store.state.app.enums.meetingStatus.SHZ,
            this.$store.state.app.enums.meetingStatus.notStarted,
            this.$store.state.app.enums.meetingStatus.progress,
            this.$store.state.app.enums.meetingStatus.prepare,
          ]
        })
        .then((res) => {
          if (res.data.code == 0) {

            this.clashList = res.data.data.filter(
              (item) => {
                let rangeStart = new Date(openTime).getTime();
                let rangeEnd = new Date(closeTime).getTime();

                let isFlag = this.doTimeRangesOverlap(rangeStart,rangeEnd,item.openTime,item.closeTime);

                return (item.id !== this.step.pkid && item.status != 2 && isFlag);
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
    changeOpenDefTime (val) {
      this.changeOpenTime = val
      this.checkClashDetail().then(() => {
        this.$refs.step.validateField("closeTime")
      })
    },
    changeEndDefTime (val) {
      this.changeCloseTime = val
      this.checkClashDetail().then(() => {
        this.$refs.step.validateField("openTime")
      })
    },
    // 结束会议websocket
    sendMeetingStop(data,meetings){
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
    // 请求是否有占用时间的会议
    getBoardroomCheck(){
      // 请求是否有进行中的会议
      this.$app.post("/meeting/list", {
        roomNos: this.rooms,
        meetingStatuses: [
          this.$store.state.app.enums.meetingStatus.progress,
          this.$store.state.app.enums.meetingStatus.prepare
        ]
      }).then(response => {
        if (response.data.code == 0) {
          this.progressMeetingIds = [];
          let meetingNamas = [];
          if (response.data.data && response.data.data.length > 0) {
            response.data.data.map((item)=>{
              this.progressMeetingIds.push(item.id);
              meetingNamas.push(item.name);
            })

            this.progressMeetingIds = Array.from(new Set(this.progressMeetingIds));
            meetingNamas = Array.from(new Set(meetingNamas));

            //有开始的会议，提示结束开始的会议确认框
            this.$Modal.confirm({
              title: '提示：',
              content: '<p>当前会议室有会议正在进行中，是否确认开始当前会议，并结束正在进行中会议：</p><b style="word-break: break-all">“'+ meetingNamas.join(",") +'”</b>',
              loading: true,
              onOk: async () => {
                this.$Modal.remove();
                //开始当前会议
                this.modifySaveSubmitMethod();

                let stopData = {
                  "meetingId":this.progressMeetingIds
                }
                // 结束进行中的会议websocket
                this.sendMeetingStop(stopData,this.progressMeetingIds);

              }
            });

          } else{
            //没有开始的会议则提交
            this.modifySaveSubmitMethod();
          }
        } else{
          this.$Message.error(response.data.msg);
        }
      })
    },
    handleSubmit () {
      let that = this;
      this.$refs['step'].validate((valid) => {
        if (valid) {
          // 是否是进行中和预开始相互切换
          let start = (this.oldMeetingStatus == 1 && this.step.mStatus == 5) || (this.oldMeetingStatus == 5 && this.step.mStatus == 1);
          //判断修改的状态是否是进行中
          if (this.oldMeetingStatus != this.step.mStatus && !start && (this.step.mStatus == 1 || this.step.mStatus == 5)) {
            this.getBoardroomCheck();
          } else {
            //不是进行中则提交
            this.modifySaveSubmitMethod();
          }
        }
      });
    },
    //修改保存提交方法
    modifySaveSubmitMethod () {
      const clientType = this.$store.state.app.enums.clientType;
      // 获取选择的设备id组装成字符串
      this.step.publicNodeIds = this.publicNodeSelect.toString();
      this.step.roomNo = this.getMeetingRoomNo;

      this.step.extendPropertyInfos = [];
      this.extendPropertyInfos.map((item)=>{
        this.step.extendPropertyInfos.push({
          propertyId: item.pkid,
          value: item.value? item.value: "",
        })
      })
      this.$app.post("/meeting/save", this.step).then(res => {
        if (res.data.code == 0) {
          this.$Message.success("保存成功");
          //如果状态是修改为进行中且原状态不是进行中则刷新客户端
          if ((this.step.mStatus == 1 || this.step.mStatus == 5) && this.oldMeetingStatus != this.step.mStatus) {
            // 刷新桌牌
            let form = new FormData;
            form.append("meetingId", this.step.pkid);
            form.append("isStart", true);
            this.$app.post("/system/refreshTablePlate", form).then(res => {
            });
            // this.step.pkid

            let startData = {
              "roomNos": this.rooms,
              "meetingId": this.step.pkid,
              "lastMeetingId": this.progressMeetingIds,
            }
            setTimeout(() => {
              this.sendMeetingStart(startData,this.rooms,this.meetingUserIds)
            }, 3000);
          }
          //如果是进行中修改成别的状态 需要刷新客户端
          if (this.oldMeetingStatus == 1 && this.step.mStatus != this.oldMeetingStatus) {

            let stopData = {
              "meetingId": this.step.pkid
            }
            // 结束会议
            this.sendMeetingStop(stopData,this.step.pkid);
          }
          // 修改大屏欢迎词刷新大屏
          if (this.step.mStatus == 5 || (this.oldStep.pkid && this.oldStep.bigScreenWelcome != this.step.bigScreenWelcome)) {
            this.$_commSocket.sendTo_Rooms_Meeting_Nodes_Users_Client_Type("meetingReload", { "meetingId": this.step.meetingId }, this.rooms, null, null, null, [clientType.ELEVATOR_BIG_SCREEN, clientType.PAD_BIG_SCREEN,clientType.WAIT_SCREEN], 'Allow');
          }

          //导览屏修改会议业务
          {

            //修改了会议状态刷新导览屏
            if (this.step.mStatus != this.oldMeetingStatus) {

              //通知导览屏
              this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("meetingReload", "", null, null, null, null, [clientType.GUIDE, clientType.DOORPLATE,clientType.WAIT_SCREEN], 'Allow');
            }

          }

          this.getTopicList();

          this.$router.push({
            name: 'meeting-list'
          });
        } else {
          this.$Message.error(res.data.msg)
        }
      });
    },

    // 获取议题列表
    getTopicList(){
      this.$app
        .post("/meetingTopic/topicList", { meetingId: this.step.pkid })
        .then(res => {
          if (res.data.code == 0) {
            if (res.data.data) {
              let topicIds = [];
              res.data.data.map((item)=>{
                topicIds.push(item.id)
              })
              if (topicIds.length > 0) {
                this.getMeetingTopicUser(topicIds);
              }
            }
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },

    // 获取议题参会人员
    getMeetingTopicUser(topicIds){
      const clientType = this.$store.state.app.enums.clientType;
      this.$app
      .post("/meetingTopicUser/list", { topicIds: topicIds })
      .then(res => {
        if (res.data.code == 0) {
          if (res.data.data) {
            let users = this.removeDuplicatesByUserId(res.data.data);
            let userIds = [];
            users.map((item)=>{
              userIds.push(item.userId);
            })
            
            // 有人员数据的话 传对应的数据内容

            this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type("changeMeetingInfo", null, 
              [
                {
                  rooms:this.rooms.join(","),
                  meetings: null,
                  nodes: null,
                  users: userIds,
                  clients: [clientType.ELEVATOR,clientType.PAD],
                  type: "Allow"
                },
                {
                  rooms: null,
                  meetings: null,
                  nodes: null,
                  users: null,
                  clients: [clientType.DOORPLATE,clientType.ELEVATOR_BIG_SCREEN,clientType.WAIT_SCREEN],
                  type: "Allow"
                },
              ]
            );
          }
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },

    removeDuplicatesByUserId(arr) {  
      let seen = new Set(); // 用于存储已经见过的userId  
      return arr.filter(item => {  
        if (!seen.has(item.userId)) {  
          seen.add(item.userId); // 如果userId未见过，则添加到Set中，并返回true（保留该对象）  
          return true;  
        }  
        // 如果userId已见过，则不添加到结果数组中，返回false  
        return false;  
      });  
    },

    judegMeetingTopicExists (meetingId) {//判断会议下是否存在议题
      this.$app.post("/meeting/meetingtopicexists", { "meetingId": meetingId }).then(res => {
        this.isMeetingTopic = res.data.data;
      });
    },
    handleBack () {
      this.$router.push({
        name: 'meeting-list'
      });
    },
    getRoomMeeting (meetingId) {
      this.$app.post("/roomMeeting/meetingRoomList", { "meetingId": meetingId }).then(
        res => {
          if (res.data.code == 0) {
            this.rooms = [];
            res.data.data.map((item)=>{
              this.rooms.push(item.roomNo);
            })
          } else {
            this.$Message.info("getMeetingRooms请求失败！")
          }
        }
      )
    },
     // 控制密码是否可见
     changeIcon() {
      this.seen = !this.seen;
    },

    // 获取会议拓展字段
    getMeetingProperties () {
      this.$app.post("/extend/field/meetingProperties", { "meetingId": this.step.pkid, "meetingTemplateId": this.$route.query.meetingTemplateId  }).then(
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
  },
  mounted () {
    this.encryptLevelList=JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelList))

    this.step.pkid = this.$route.query.id;
    let meetingTemplateId = this.$route.query.meetingTemplateId
    this.getRoomMeeting(this.step.pkid);
    
    if (this.step.pkid != "" && typeof (this.step.pkid) != "undefined") {
      //判断回一下是否存在议题
      this.judegMeetingTopicExists(this.step.pkid);


      this.$app.post("/layout/getUserLayout", {
        "meetingId": this.step.pkid,
        "roomNo": this.getMeetingRoomNo,
      }).then(res => {
        this.meetingUserIds = [];
      })

      this.showAdd = false;
      this.$app.post("/meeting/get", {
        "meetingId": this.step.pkid
      }).then(res => {
        if (res.data.code == 0) {
          // 会议室下的设备数据
          if (res.data.data.publicNodes) {
            this.publicNodeList = res.data.data.publicNodes;
            // 回显基础设施
            let publicArray = res.data.data.publicNodeIds;
            // 获取字符串数组
            let returnPublicArray = publicArray.split(',');
            // 判断数组有值
            if (returnPublicArray[0]) {
              // 循环转换成数值的数组
              this.publicNodeSelect = returnPublicArray.map(obj => {
                return +obj;
              });
            }
          }
          this.step.meetingName = res.data.data.meetingName;
          this.step.openTime = res.data.data.openTime;
          this.step.closeTime = res.data.data.closeTime;
          this.step.sponsor = res.data.data.sponsor;
          this.step.theOrganizer = res.data.data.theOrganizer;
          this.step.theOrganizers = res.data.data.theOrganizers;
          this.step.ext1 = res.data.data.ext1;
          this.step.ext2 = res.data.data.ext2;
          this.step.sort = res.data.data.sort;
          this.step.participants = res.data.data.participants;
          this.step.encryptLevel = res.data.data.encryptLevel != "" ? res.data.data.encryptLevel : 5;
          this.step.meetingPassword = res.data.data.meetingPassword

          this.changeEncryptLevel();

          this.step.meetingSchedule = res.data.data.meetingSchedule;
          this.step.introduction = res.data.data.introduction;
          this.step.bigScreenWelcome = res.data.data.bigScreenWelcome;
          this.step.mStatus = res.data.data.mStatus;
          if (res.data.data.mStatus == 9) {
            this.mStatusBl = true
          }
          this.oldMeetingStatus = res.data.data.mStatus;

          this.oldStep.pkid = this.step.pkid;
          this.oldStep.bigScreenWelcome = this.step.bigScreenWelcome;
        }
      });


      this.getMeetingProperties();
    }

  }
};
</script>
