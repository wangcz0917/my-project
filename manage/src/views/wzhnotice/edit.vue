<template>
    <div>
      <Row>
          <Card>
              <p slot="title">
                <Icon type="ios-list"></Icon> 添加通知
              </p>
              <Row>

                <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">

                    <FormItem label="选择会议：" prop="meetingId">
                        <Select v-model.trim="step.meetingId" placeholder="请选择会议" @on-change="initTopics" filterable >
                            <Option v-for="item in meetingList" :value="item.pkid" :key="item.pkid" >{{ item.meetingName }}</Option>
                        </Select>
                    </FormItem>

                    <FormItem label="议题名称：" prop="meetingTopicId">
                        <Select v-model.trim="step.meetingTopicId" placeholder="请选择议题"  @on-change="selectUsers($event,true)">
                            <Option v-for="item in topicList" :value="item.pkid" :key="item.pkid">{{ item.title }}</Option>
                        </Select>
                    </FormItem>

                    <FormItem label="通知标题：" prop="nTitle">
                        <Input v-model.trim="step.nTitle" type="text" placeholder="请输入通知标题"/>
                    </FormItem>

                    <FormItem label="通知用户：">
                        <RadioGroup v-model.trim="step.receiverType">
                            <Radio :label="1">
                                <span>所有人</span>
                            </Radio>
                            <Radio :label="2">
                                <span>选择人员</span>
                            </Radio>
                          <template v-if="!isStandard">
                            <Radio :label="3">
                                <span>候会室</span>
                            </Radio>
                            <!-- <Radio :label="5">
                              <span>门牌</span>
                            </Radio> -->
                          </template>
                        </RadioGroup>
                    </FormItem>

                    <div v-if="step.receiverType=='2'" >

                        <FormItem label="可选用户：" v-if="this.topicUserIds.length > 0" >
                          <!-- <PersonSelector :topicId="step.meetingTopicId" :checkedUsers="step.userValue" :userTotal="topicUserTotal"
                           @ok="saveUsers"
                            @handleClose2="handleClose2"
                           ></PersonSelector> -->
                           <userSeletModal
                              @multiple-end="saveUsers"
                              componentType="multiple"
                              :modelUserData="modelUserData"
                              @getUserData="getUsersByDept"
                              :selectDelUser="selectDelUser"
                              :isdelUser="true"
                              @handleClose2="handleClose2">
                            </userSeletModal>
                        </FormItem>

                        <FormItem label="可选用户：" v-else>
                            <Row>
                                <Col span="4">
                                    暂无用户
                                </Col>
                            </Row>
                        </FormItem>
                    </div>

                    <!--<FormItem label="排序：">-->
                        <!--<InputNumber v-model.trim="step.sort"></InputNumber>-->
                    <!--</FormItem>-->

                    <FormItem label="通知内容：" prop="nContent">
                        <Input v-model.trim="step.nContent" type="textarea" :autosize="{minRows: 4}" placeholder="请输入通知内容"/>
                    </FormItem>

                    <FormItem  label="" class="last-item-btn">
                        <Button @click="handleBack" style="width:100px;">返回</Button>
                        <Button @click="handleSubmit" style="width:100px;margin-left:20px;" :loading="saveNoticeLoading" type="primary">保存</Button>
                    </FormItem>

                </Form>
              </Row>
          </Card>
        </Row>
    </div>
</template>

<script>

    //验证会议
    const validateMeetingId = (rule, value, callback) => {
        if (value == null || value == '') {
            callback(new Error("请选择会议"));
        }else {
            callback();
        }
    };

    //验证议题
    const validateTopicId = (rule, value, callback) => {
        if (value == null || value == '') {
            callback(new Error("请选择议题"));
        }else {
            callback();
        }
    };
import PersonSelector from "../../components/person-selector/PersonSelector";
// 人员选择弹框
import userSeletModal from "@/components/userSelet-modal/userSeletModal";
export default {
  components: {
    // PersonSelector
    userSeletModal
  },
  data () {
        return {
          // 是否是标准版的
          isStandard: this.$misc.isStandard,
          // 通知保存按钮Loading
          saveNoticeLoading: false,
            meetingList: [],
            topicList: [],
            index: 1,
            step: {
                meetingId:"0",
                meetingTopicId:0,
                meetingname:'',
                nTitle:'',
                receiverType:1,
                sort: 1,
                nContent:"",
                userlist: [],
                userValue:[]
            },
            stepRules: {
                meetingId: [
                    { required: true, trigger: 'change',validator: validateMeetingId}
                ],
                meetingTopicId: [
                    { required: true, trigger: 'change',validator: validateTopicId}
                ],

                nTitle: [
                    { required: true, message: '请输入通知名称', trigger: 'blur' },
                    { type: 'string', max: 100, message: '最多100字', trigger: 'blur'},
                    {trigger: 'blur', validator: this.$misc.validateInput},
                ],
              nContent: [
                  { type: 'string', max: 255, message: '最多255字', trigger: 'blur'},
                ]
            },
            modelUserData: [],       // 部门下的人员 
            isOneLode: true,         // 第一次加载部门数据
            searchVal:"",            // 人员组件弹框搜索人员
            deptIdData:[],           // 人员组件弹框部门 
            selectDelUser:[],        // 已选人员
            pageSize:200,
            pageNo:1,
            topicUserIds:[],          // 议题下的人员ids
        };
    },
    computed: {
        getMeetingRoomNo() {
            return this.$store.state.app.meetingRoomNo;
        },
    },
    methods: {
        // 根据部门、搜索名称获取人员
        getUsersByDept(data,searchVal){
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
              "userIds":this.topicUserIds,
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
        //
        handleClose2(id){
            this.step.userValue=this.step.userValue.filter((item) =>item!=id);
            this.selectDelUser = this.selectDelUser.filter((item) => item.id != id);
            this.$Message.success("删除成功");
        },
      saveUsers(users, userData) {
        this.step.userValue = [];
        this.step.userValue = users;
        this.selectDelUser = userData;
        this.$Message.success("人员已更新");
      },
        handleSubmit () {
            this.$refs['step'].validate((valid) => {
                if (valid) {
                    let that = this;
                    //判断是否选择用户
                    if(that.step.userValue.length == 0 && that.step.receiverType == 2){
                        that.$Message.error("请选择通知用户");
                        return;
                    }


                  // 保存按钮loading开
                  this.saveNoticeLoading = true;
                    that.$app.post("/notice/save",that.step).then(res => {

                        if(res.data.code == 0){
                          const clientType = this.$store.state.app.enums.clientType;
                          if(that.step.receiverType==3){
                            //通知候会室
                            that.$_commSocket.sendTo_Rooms_Meeting_Nodes_Users_Client_Type("noticeSendWait", "", null, this.step.meetingId, null, null, [clientType.WAIT_ROOM], "Allow");
                          }else{
                            // 通知客户端、PAD所有人员
                            let topicUserIds = this.step.userValue;

                            let userIds = null;
                            if (this.step.userValue.length > 0) {
                              userIds = this.step.userValue;
                            }
                            // 通知客户端、PAD指定人员
                            this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type("noticeSend", {"userIds": userIds,"topicId":this.step.meetingTopicId}, null, this.step.meetingId, null, topicUserIds, [clientType.ELEVATOR, clientType.PAD], "Allow");
                          
                          }

                          that.$Message.success("保存成功");

                          that.$router.push({
                            name: 'notice-list'
                          });
                        }else{
                            that.$Message.error(res.data.msg)
                        }
                      // 保存按钮loading关
                      this.saveNoticeLoading = false;
                    });
                }
            });
        },
        handleBack(){
          this.$router.push({
              name: 'notice-list'
          });
        },

        selectUsers(topicId,isGetUsersByDept){
            this.$app.post('/meetingTopicUser/list?a=' + Math.random(), {
              topicIds: [topicId]
            }).then(response => {
              if (response.data.code == 0) {
                this.topicUserIds = [];
                response.data.data.map((item)=>{
                  this.topicUserIds.push(item.userId)
                })
                if (isGetUsersByDept && this.step.receiverType=='2') {
                  this.getUsersByDept();
                }
              }
            })
        },
        initTopics(meetingId){
            this.$app.post("/meetingTopic/getCurentTopicList",{meetingID:meetingId }).then(res => {
                if(res.data.code == 0) {
                    this.topicList = res.data.data;
                    //切换会议后默认选择第一个
                    if (res.data.data.length>0) {
                        this.step.meetingTopicId = res.data.data[0].pkid;
                    }else{
                        this.step.meetingTopicId=""
                    }
                    //获取人员
                    this.selectUsers(this.step.meetingTopicId);
                }
            });
        },
        findVoteMaxSort(meetingId){

            //获取排序最大值
            this.$misc.getMaxSort(this,"/vote/findVoteMaxSort",{"meetingId":meetingId},(res) => {
                this.step.sort = res;
            });
        },
    },
    created() {

        this.$app.post("/meeting/meetingList", { roomNo: this.getMeetingRoomNo }).then(res => {
            if(res.data.code == 0) {
                this.meetingList = res.data.data;
            }
        });
        //
        this.$misc.manipulateMeetingId(this,this.$route.query.meetingId,(meetingId) => {
            this.step.meetingId = meetingId;
            this.initTopics(meetingId);
            this.findVoteMaxSort(meetingId);
        });




    },
};
</script>
