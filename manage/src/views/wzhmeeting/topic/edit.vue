
<template>
    <div>
      <Row>
          <Card>
              <p slot="title">
                <Icon type="ios-list"></Icon> {{pageTitle}}
              </p>
              <Row>

                <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">

                    <FormItem label="会议名称：" prop="meetingId" >
                        <Select v-model.trim="step.meetingId" placeholder="请选择会议" :disabled="$route.query.topicID?true:false" filterable @on-change="changeMeetingEvent">
                            <Option v-for="item in meetingList" :value="item.pkid" :key="item.pkid">{{ item.meetingName }}</Option>
                        </Select>
                    </FormItem>

                    <FormItem label="议题名称：" prop="title">
                        <Input v-model.trim="step.title" type="text" placeholder="请输入议题名称" />
                    </FormItem>

                    <FormItem label="主讲人：" >
                        <Input v-model.trim="step.keySpeaker" type="text" placeholder="请输入主讲人" />
                    </FormItem>

                    <FormItem label="列席人员：" >
                        <Input v-model.trim="step.columnPeople" type="text" placeholder="请输入列席人员" />
                    </FormItem>

                    <FormItem label="议题内容：" prop="content">
                        <Input v-model.trim="step.content" type="textarea" :autosize="{minRows: 4, maxRows: 7}" placeholder="请输入议题内容"/>
                    </FormItem>
                    <!--<FormItem label="责成部门/人：" prop="company">-->
                        <!--<Input v-model.trim="step.ext1" type="text" placeholder="请输入责成部门/人"/>-->
                    <!--</FormItem>-->
                    <FormItem label="状态：" v-if="leastUnit=='topic'">
                        <Select v-model.trim="step.status" placeholder="请选择状态">
                            <Option v-for="item in statusList" :value="item.value" :key="item.value">{{ item.label }}</Option>
                        </Select>
                    </FormItem>

                    <FormItem :label="item.name + '：'" v-for="item in extendPropertyInfos" :key="item.pkid">
                      <Input v-model.trim="item.value"
                            type="text"
                            :maxlength="100"
                            :placeholder="'请输入' + item.name" />
                    </FormItem>

                    <!--<FormItem label="排序：">
                        <InputNumber v-model.trim="step.sort" :min="1"></InputNumber>
                    </FormItem>-->
                    <FormItem label="" class="last-item-btn">
                        <Button @click="handleBack" style="width:100px;">返回</Button>
                        <Button @click="handleSubmit" :loading="loading" style="width:100px;margin-left:20px;" type="primary">保存</Button>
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
// 议题名称特殊字符验证
const topicNameVerify = (rule, value, callback) => {
  if(/["\\/'“”‘\\/<>]/im.test(value)) {
    return callback(new Error("包含特殊字符"));
  }else{
    return callback();
  }
};
export default {
    computed: {
      getMeetingRoomNo() {
        return this.$store.state.app.meetingRoomNo;
      },
    },
    data () {
        return {
            loading: false,// 保存按钮加载限制
            leastUnit:"",// 会议最小单位
            pageTitle:'添加议题',
            topicTypeArray:[],
            defaultCascader:new Array(),
            meetingList: [
            ],
            statusList: [
                {
                    value: "1",
                    label: '未开始'
                },
                {
                    value: "2",
                    label: '进行中'
                },
                {
                    value: "0",
                    label: '已结束'
                }
            ],
            oldStatus: null,
            step: {
                pkid:'',
                name:'',
                title:'',
                company: '',
                sort: 1,
                ext1:'',
                status: '1',
                content: '',
                meetingId:'',
                tType:0,
                createType:1,
                tTypeValue:'',
                keySpeaker:'',
                columnPeople:'',
                extendPropertyInfos:[
                  {
                    "propertyId": "",      // 拓展字段id
                    "value": ""            // 拓展字段内容
                  }
                ]
            },
            extendPropertyInfos:[],     // 议题拓展字段
            stepRules: {
                meetingId: [
                    { required: true, message: '请选择会议名称', trigger: 'change',validator: validateMeetingId},
                    {trigger: 'blur', validator: this.$misc.validateHtmlInput},
                ],
                title: [
                    { required: true, message: '请输入议题名称', trigger: 'blur' },
                    { type: 'string', max: 100, message: '最多100字', trigger: 'blur'},
                    {trigger: 'blur', validator: this.$misc.validateHtmlInput},
                  {trigger: "blur", validator: this.$misc.validateEmoji},

                ],
              content: [
                {trigger: "blur", validator: this.$misc.validateEmoji},
                { type: "string", max: 200, message: "最多200字", trigger: "blur" },
              ],
                ext1: [
                    { type: 'string', max: 100, message: '最多100字', trigger: 'blur'},
                    {trigger: 'blur', validator: this.$misc.validateInput},
                ]
            }
        };
    },
    methods: {
      handleSubmit() {
        let that = this;
        this.$refs['step'].validate((valid) => {
          if (valid) {
            // 设置开启loading
            this.loading = true;

            this.step.extendPropertyInfos = [];
            this.extendPropertyInfos.map((item)=>{
              this.step.extendPropertyInfos.push({
                propertyId: item.pkid,
                value: item.value? item.value: "",
              })
            })

            this.$app.post("/meetingTopic/saveTopic", this.step).then(res => {

              if (res.data.code == 0) {

                const clientType = this.$store.state.app.enums.clientType;

                //如果未修改议题状态则只刷新客户端议题
                if (that.oldStatus == null || that.oldStatus == that.step.status) {
                  that.clientReloadFile();
                } else {
                  //如果修改议题状态则需要客户端重连websocket
                  // 通知客户端、PAD、PAD大屏、茶水间、候会室 门牌
                  // that.$_commSocket.sendTo_Meeting_Client("topicStart", {
                  //   "meetingId": this.step.meetingId,
                  //   "topicId": that.step.pkid,
                  //   "oldStatus": that.oldStatus,
                  //   "newStatus": that.step.status
                  // }, that.step.meetingId, [clientType.ELEVATOR, clientType.ELEVATOR_BIG_SCREEN, clientType.PAD, clientType.PAD_BIG_SCREEN, clientType.TEA_ROOM, clientType.WAIT_ROOM, clientType.DOORPLATE]);

                  // 通知客户端、PAD、升降器大屏
                  this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
                    "topicStart", 
                    {
                      meetingId: that.step.meetingId,
                      topicId: that.step.pkid,
                      topicStatus: that.step.status,
                    },
                    [
                      {
                        rooms: null,
                        meetings: [that.step.meetingId],
                        nodes: null,
                        users: null,
                        clients: [
                          clientType.ELEVATOR,
                          clientType.PAD,
                          clientType.ELEVATOR_BIG_SCREEN,
                          clientType.WAIT_SCREEN
                        ],
                        type: "Allow"
                      },
                    ],
                    [
                      {
                        rooms: null,
                        meetings: null,
                        nodes: null,
                        users: that.userIds,
                        clients: [
                          clientType.ELEVATOR,
                          clientType.PAD,
                          clientType.ELEVATOR_BIG_SCREEN,
                          clientType.WAIT_SCREEN
                        ],
                        type: "Allow"
                      },
                    ],
                  );
                }

                that.$Message.success("保存成功");

                that.$router.push({
                  name: 'topic-list',
                  query: {meetingId: this.step.meetingId}
                });
              } else {
                that.$Message.error(res.data.msg)
              }
              // 设置取消loading
              this.loading = false;
            });
          }
        });
      },
        handleBack(){
            this.$router.push({
                name: 'topic-list',
                query: {meetingId: this.step.meetingId}
            });
        },
        clientReloadFile(){
          const clientType = this.$store.state.app.enums.clientType;

          console.log(clientType,78888)
          // 通知客户端、PAD、PAD大屏、候会室 门牌
          this.$_commSocket.sendTo_Meeting_Client("topicReload", {meetingId:this.step.meetingId}, this.step.meetingId, [clientType.ELEVATOR,clientType.ELEVATOR_BIG_SCREEN, clientType.PAD, clientType.PAD_BIG_SCREEN, clientType.WAIT_ROOM,clientType.DOORPLATE,clientType.WAIT_SCREEN]);
        },
        // 切换会议
        changeMeetingEvent(){
          if(this.step.pkid){
            // 状态清空
            this.pageTitle = "添加议题";
            this.step.pkid="";
            this.step.name="";
            this.step.title="";
            this.step.status='1';
            this.step.sort=1;
            this.step.content="";
            this.step.tType=0;
            this.step.tTypeValue="";

            //获取排序最大值
            this.$misc.getMaxSort(this,"/meetingTopic/findMeetingTopicMaxSort",{"meetingId":this.step.meetingId},(res) => {
              this.step.sort = res;
            });

          }
          this.getMeetingProperties();
        },
        // 获取议题拓展字段
        getMeetingProperties () {
          this.$app.post("/extend/field/topicProperties", { "topicId": this.step.pkid?this.step.pkid:null, "meetingId":this.step.meetingId }).then(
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
        // 获取会议参数配置
        getConfigList(id){
          if (!id) {
            return
          }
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
        // 根据议题id获取人员
        getTopicUser(topicId){
          this.$app
          .post("/meetingTopicUser/list", { topicIds: [topicId] })
          .then(res => {
            if (res.data.code == 0) {
              this.userIds = [];
              if (res.data.data) {
                res.data.data.map((item)=>{
                  this.userIds.push(item.id);
                })
              }
            } else {
              this.$Message.error(res.data.msg);
            }
          });
        },
    },
    created() {
        this.$app.post("/meeting/meetingList", { roomNo: this.getMeetingRoomNo }).then(res => {
            if(res.data.code == 0) {
                this.meetingList = res.data.data;
            }
        });

        this.getConfigList(this.$route.query.id);

    },
    mounted() {
        this.step.meetingId= this.$route.query.id;
        this.step.pkid= this.$route.query.topicID;
        //编辑议题
        if (this.step.pkid !="" && typeof(this.step.pkid) != "undefined") {
            this.showAdd = false;
            this.$app.post("/meetingTopic/getTopic", {
                "meetingTopicId": this.step.pkid
            }).then(res => {
                if (res.data.code == 0) {
                    this.step.title = res.data.data.title;
                    this.step.ext1 = res.data.data.ext1;
                    this.step.sort = Number(res.data.data.sort);
                    this.step.content = res.data.data.content;
                    this.step.keySpeaker = res.data.data.keySpeaker;
                    this.step.columnPeople = res.data.data.columnPeople;
                    this.step.status = res.data.data.status.toString();
                    if (this.leastUnit == "topic" && this.step.status == "3") {
                      this.step.status = "1";
                    }
                    this.topicTypeArray = res.data.data.typearray;
                    this.oldStatus = this.step.status;

                    this.getTopicUser(this.step.pkid);
                }
            });

            this.pageTitle = "编辑议题";

        }
        //新增
        else{
            //获取排序最大值
            this.$misc.getMaxSort(this,"/meetingTopic/findMeetingTopicMaxSort",{"meetingId":this.step.meetingId},(res) => {
                this.step.sort = res;
            });
        }

        this.getMeetingProperties();
    },
};
</script>
