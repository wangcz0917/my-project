<template>
  <div>
    <Modal v-model="taskMode1"
        title="添加任务"
        :mask-closable="false"
        @on-cancel="closeTaskMode">
      <div class="modal-content">
        <Form ref="formItem"
              :model="formItem"
              :rules="ruleValidate"
              :label-width="130">
          <FormItem label="任务名称：" prop="title">
            <Input type="text" v-model="formItem.title" placeholder="请输入任务名称"></Input>
          </FormItem>
          <FormItem label="审批人："
                  prop="execUserIds"
                  v-if="isApprovalUsers">
          <Button @click="setApproveModal" type="primary">{{ selectRadioUser.nickname?selectRadioUser.nickname:"选择审批人" }} </Button>

        </FormItem>
          <FormItem label="执行人："
                    prop="execUserIds">
            <Button type="primary" class="executorNames" @click="clickExecUser">{{ names.length>0?names.join(","):"选择执行人" }}</Button>
          </FormItem>
          <FormItem label="任务预计截至时间："
                    prop="finishTime">
              <Date-picker type="datetime" :options="options" v-model="formItem.finishTime" format="yyyy-MM-dd HH:mm" placeholder="选择日期和时间" style="width: 200px"  @on-change="formItem.finishTime=$event"></Date-picker>
          </FormItem>
          <FormItem label="任务描述：" prop="description">
            <Input v-model.trim="formItem.description"
                type="textarea"
                :autosize="{ minRows: 5 }"
                placeholder="请输入任务描述"
                :maxlength="200"></Input>
          </FormItem>
        </Form>
      </div>
      <div slot="footer">
        <Button type="text" @click="closeTaskMode">取消</Button>
        <Button type="primary" @click="taskModalConfirm">确定</Button>
      </div>
    </Modal>

    <userSeletModal
      :peopleModal="perPeopleModal"
      @module-colse="perPeopleModal = false"
      @radio-end="addUserConfirm"
      @multiple-end="saveTopicUsers"
      :componentType="componentType"
      :modelUserData="modelUserData"
      :selectDelUser="selectDelUser"
      @getUserData="getUsersByDept"
      :selectRadioUser="selectRadioUser"
      :isClearSearchVal="true"
      v-if="taskMode1">
    </userSeletModal>
  </div>
</template>

<script>
import userSeletModal from "@/components/userSelet-modal/userSeletModal";
export default {
  name: 'codeTaskMode',
  components:{
    userSeletModal
  },
  props: {
    // 弹框开关
    taskMode: {
      type: Boolean,
      default: false,
    },
    // 已选择的审批人
    selectUserUserIds:{
      type: Array,
      default: ()=>[]
    },
    // 任务详情
    formItemInfo:{
      type: Object,
      default:()=>{},
    },
    // 是否显示选择审批人
    isApprovalUsers:{
      type: Boolean,
      default: false,
    },
    // 议题id
    relationId:{
      type: String,
      default: "",
    }
    
  },
  watch: {
    taskMode: function (val){
      this.taskMode1 = val;
      this.$refs.formItem.resetFields();
      this.selectDelUser = [];
      this.formItem.approvalUserIds = "";
      this.formItem.dutyUserId = "";
      this.selectRadioUser = {};
      this.names = [];
    },
  },
  data() {
    const validateTime = (rule, value, callback) => {
      if (!value) {
        callback(new Error("请选择开始时间"));
      } else if(value){
        callback();
      }
    }
    const validateExecUserIds = (rule, value, callback) => {
      if (value.length == 0) {
        callback(new Error("请选择执行人"));
      } else if(value){
        callback();
      }
    }
    const validateDutyUserId = (rule, value, callback) => {
      if (!this.formItem.dutyUserId) {
        callback(new Error("请选择负责人"));
      } else {
        callback();
      }
    }
    return {
      taskMode1:false,
      modelUserData: [],      // 选择器人员数据
      selectDelUser:[],       // 已选择人员
      isLoad:false,           // 请求已选择人员信息后展示弹框
      pageNo:1,
      pageSize:200,
      perPeopleModal:false,   // 人员选择器弹框
      componentType:"multiple",
      selectRadioUser:{},     // 审批人


      formItem:{
        title: "",              // 任务名称
        execUserIds: [],         // 执行人
        finishTime:"",           // 任务时间
        description:"",         // 任务描述
        type:1,                 // 一般任务
        relationId:"",          // 议题id
        relationType:2,          // 议题任务
        approvalUserIds:"",     // 选择的审批人
        initiateUserId:"",      // 发起人
        dutyUserId:"",          // 负责人
      },
      ruleValidate: {
        title: [
          { required: true, trigger: 'blur', message: '请输入任务名称' },
          {trigger: "blur", validator: this.$misc.validateEmoji},
          { type: 'string', max: 80, message: '最多80字', trigger: 'blur' }
        ],
        finishTime: [
          { required: true, validator: validateTime, },
        ],
        execUserIds: [
          { required: true, validator: validateExecUserIds, },
        ],
        // dutyUserId: [
        //   { required: true, validator: validateDutyUserId, },
        // ],
      },
      options: {
        disabledDate (date) {
          return date && date.valueOf() < Date.now() - 86400000;
        }
      },

      approveModal:false,
      approveUserUserIds:"",
      names:[],
      userIds:[],     // 会务人员id
    };
  },

  mounted() {

  },

  methods: {
    // 点击执行人弹框
    clickExecUser(){
      this.componentType = "multiple";
      this.perPeopleModal = true;
    },
    // 打开选择审批人的弹框
    setApproveModal(){
      this.componentType = "radio";
      this.approveUserUserIds = this.formItem.approvalUserIds;
      this.perPeopleModal = true;
    },
    // 选择的审批人
    addUserConfirm(id,data){
      this.perPeopleModal = false;
      this.formItem.approvalUserIds = id;
      this.selectRadioUser = data;
    },
    // 获取议题下的人员
    async getTopicUser(){
      await this.$app.post("/meetingTopicUser/list?a=" + Math.random(), { topicIds:[this.relationId] })
        .then((res) => {
          if (res.data.code == 0) {
            this.userIds = [];
            res.data.data.map((item)=>{
              this.userIds.push(item.userId)
            })
          }
        });
    },
    // 根据部门、搜索名称获取人员
    async getUsersByDept(data,searchVal){


      if (!data) {
         data = [ { id:null } ];
      }
      await this.getTopicUser();

      if(data[0].type){
        this.pageNo++
      }else if(data[0].type==undefined){
        this.pageNo=1
        this.modelUserData=[]
      }
      let userData = [];
      let userType = JSON.parse(sessionStorage.getItem("emums")).userType;
      await this.$app
        .post("/meeting-appoint/selector-users?a=" + Math.random(), {
          "departmentId": data[0].id,
          "search": searchVal,
          "pageNo":this.pageNo,
          "pageSize":this.pageSize,
          "userIds":this.userIds,
          "onlyMeetingServiceUser":false,     // 查询会务人员
          "userTypes": [userType.normal, userType.work, userType.clerk, userType.temp],   // 查询人员类型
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
    // 选择人员
    saveTopicUsers(ids, data){
      this.selectDelUser = data
      this.names = [];
      data.map((item)=>{
        this.names.push(item.nickname);
      })
      this.formItem.execUserIds = ids;
      this.perPeopleModal = false;
      this.$refs.formItem.validateField('execUserIds', (val) => {})
    },
    // 通知客户端更新议题任务
    notifyClient(){
      // 普通议题任务通知刷新
      if (this.formItem.relationType == 2) {
        let userIds = [];
        userIds.push(this.formItem.initiateUserId);
        this.formItem.approvalUserIds.map((item)=>{
          if (item) {
            userIds.push(item);
          }
        })
        userIds = userIds.concat(this.formItem.execUserIds);
  
        const clientType = this.$store.state.app.enums.clientType;
        this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type("issuesTask", 
          { topicId: this.relationId }, 
          [
            {
              rooms: null,
              meetings: null,
              nodes: null,
              users: userIds,
              clients: [clientType.ELEVATOR, clientType.PAD, clientType.PAD_BIG_SCREEN, clientType.WAIT_ROOM],
              type: "Allow"
            },
          ]
        );
      }
    },
    // 保存任务
    taskModalConfirm(){
      let finishTime = new Date(this.formItem.finishTime).getTime();
      let nowTime = new Date().getTime();
      if (finishTime<nowTime) {
        this.$Message.error("截至时间不可小于当前时间");
        return
      }
      this.$refs['formItem'].validate((valid) => {
        if (valid) {
          // 审批人也为负责人
          this.formItem.dutyUserId = this.formItem.approvalUserIds;
          let approvalUserIds = [];
          approvalUserIds.push(this.formItem.approvalUserIds)
          this.formItem.approvalUserIds = approvalUserIds;
          this.formItem.initiateUserId = sessionStorage.getItem("setUserId");
          
          this.$emit('taskModalConfirm',this.formItem,(()=>{
            this.notifyClient();
          }));
        }
      })
    },
    // 取消任务弹框
    closeTaskMode(){
      this.$emit('closeTaskMode');
    },
  },
};
</script>

<style lang="less" scoped>
  .executorNames{
    text-align: left;
    white-space: normal;
  }
</style>