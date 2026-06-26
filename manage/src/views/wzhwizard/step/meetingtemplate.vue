<template>
    <div class="step-div">
        <div class="step-header-con">
            <!--<h2>模板信息</h2>-->
        </div>
        <Form class="step-form wizardMain" ref="step" :model="step" :rules="stepRules" :label-width="120">
            <FormItem label="名称：" prop="templateName">
                <Input v-model.trim="step.templateName" type="text" placeholder="请输入名称" />
            </FormItem>
 
            <FormItem label="选择图标：">
                 <upload-files
                    name="图片"
                    ref="upload"
                    :max-size="1024"
                    :formatArr="[4]"
                    :action="actionURL"
                    :multiple="multiple"
                    :fileHeight="109"
                    :initial="true"
                    @onSuccess="uploadBack"
                    @beforeUpload="handleUpload"
                    :editData="editData"
                ></upload-files>
            </FormItem> 

            <FormItem prop="templateResponsibleUser"
                label="会议类型负责人：">
                <Button
                    @click="showPerPeople"
                    type="primary">{{selectRadioUser.nickname?selectRadioUser.nickname:'选择负责人'}}
                </Button>
            </FormItem>
            <template  v-for="item,index in workflowTypeList">
                <FormItem :label="item.label" :key="index" v-show="item.isShow">
                    <Select v-model="item.flowManageId" style="width:260px" clearable>
                        <Option v-for="item,index in item.list" :value="item.pkid" :key="index">{{ item.workflowName }}</Option>
                    </Select>
                </FormItem>
            </template>

            <FormItem label="是否默认：">
                <i-switch
                    v-model.trim="step.isDefault"
                    :true-value="1"
                    :false-value="0">
                    <span slot="open">是</span>
                    <span slot="close">否</span>
                </i-switch>
                <!-- <RadioGroup v-model.trim="step.isDefault">
                    <Radio label="0">否</Radio>
                    <Radio label="1">是</Radio>
                </RadioGroup> -->
            </FormItem>
            
            <FormItem :label="item.label + ':'" v-for="item,index in expandList" :key="index + 999">
                <Select v-model="item.id" style="width:260px" clearable>
                    <Option v-for="item,index in item.list" :value="item.id" :key="index">{{ item.name }}</Option>
                </Select>
            </FormItem>

            <div class="wizardBottom">
                <Button @click="pageBack">返回</Button>
                <Button @click="handleSubmit('next')" style="float:right;" type="primary">下一步</Button>
            </div>

        </Form>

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
import UploadFiles from "@/components/upload-files/upload-files";
// 人员选择弹框
import userSeletModal from "@/components/userSelet-modal/userSeletModal";
    export default {
        components:{
            UploadFiles,
            userSeletModal
        },
        props: ["stepNum"],
        data () {

            return {
                multiple:false,
                editData:{},
                file1Img:"",
                actionURL:ajaxUrl + "/file/uploadMeetingTemplateIco",
                expandList:[
                    {
                        list:[],
                        id:"",
                        label:"会议信息拓展",
                    },
                    {
                        list:[],
                        id:"",
                        label:"议题信息拓展",
                    }
                ],
                step: {
                    "pkid":"",
                    "templateName":"",
                    "navigationId":"",
                    "isDefault":0,
                    "iconPath":"",
                    "isSecretLevelt":0,
                    "isTopicType":0,
                    "encodeFileType":0,
                    "autoControl":0,
                    "isFileEncry":0,
                    "blueToothSwitch":-1,
                    "isMeetingDatumDelete":-1,
                    "fileControlOpen":0,
                    "flowManageIds":[],
                    "templateResponsibleUser":"",
					"extendGroupIds":[],
                },
                workflowTypeList:[
                    {
                        id:0,
                        label:"会议流程",
                        flowManageId:"",
                        list:[],
                        isShow: true,
                    },
                    {
                        id:1,
                        label:"会议纪要流程",
                        flowManageId:"",
                        list:[],
                        isShow: false,
                    },
                    {
                        id:2,
                        label:"议题任务流程",
                        flowManageId:"",
                        list:[],
                        isShow: true,
                    },
                    {
                        id:3,
                        label:"议题审核流程",
                        flowManageId:"",
                        list:[],
                        isShow: true,
                    },
                            
                ],
                stepRules: {
                    templateName: [
                        { required: true,  trigger: 'blur' , validator: this.validateMeetingTemplateName},
                        {trigger: 'blur', validator: this.$misc.validateInput},
                        { type: 'string', max: 50, message: '最多50字', trigger: 'blur'}
                    ]
                },

                tableData1:[],

                perPeopleModal:false,
                modelUserData:[],
                selectRadioUser:{},
                pageNo:1,
                pageSize:200,
            };
        },
        methods: {
            // 选择模板负责人
            showPerPeople(){
                this.perPeopleModal = true;
            },
            // 确认人员
            addUserConfirm (choosePerson,choosePersonRecordData) {
                this.step.templateResponsibleUser = choosePerson;
                this.selectRadioUser = choosePersonRecordData;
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
            getWorkflowModelList(callBack){
                this.$app
                    .post("/workflow/getWorkflowModelList", {
                        pageNo: 1,
                        pageSize:999,
                    })
                    .then(res => {
                        if (res.data.code == 0) {
                            // this.tableData1 = res.data.data.records;
                            res.data.data.records.map((item)=>{
                                this.workflowTypeList[item.workflowType].list.push(item);
                            })
                            if (callBack) {
                                callBack();
                            }
                        }
                    });
            },
             validateMeetingTemplateName(rule, value, callback){
                if(!value){
                    return callback(new Error("请输入模板名称"));
                }

                this.$app.post("/meeting/template/validationTemplateName",{"mName":value,"pkid":this.step.pkid,"roomNo":this.$store.state.app.meetingRoomNo}).then(res => {

                    if(res.data.data.status == 1){
                        return callback(new Error("模板名称已存在"));
                    }else{
                        callback();
                    }


                });
            },
            pageBack(){
              this.$router.go(-1);
            },
            handleSubmit (num) {
                var that = this;
                this.$refs['step'].validate((valid) => {
                    if (valid) {

                        if(that.step.navigationId == null || that.step.navigationId == ''){
                            that.step.navigationId = that.$route.query.navigationId;
                        }

                        if(that.step.pkid == null || that.step.pkid == ''){
                            that.step.pkid = that.$route.query.meetingTemplateId;
                        }
                        this.step.extendGroupIds = [];
                        this.expandList.map((item)=>{
                            this.step.extendGroupIds.push(item.id);
                        })

                        this.step.roomNo = this.$store.state.app.meetingRoomNo;
                        this.workflowTypeList.map((item)=>{
                            if (item.flowManageId) {
                                this.step.flowManageIds.push(item.flowManageId);
                            }
                        })

                        this.$app.post("/meeting/template/add",this.step).then(res => {

                            if(res.data.code == 0){
                                that.$store.commit("setMeetingTemplateId",res.data.data.meetingTemplateId);
                                that.$store.commit("setNavigationMeetingId",res.data.data.meetingId);

                                //跳转到指定位置
                                let stepTemp=that.$store.state.app.wizardStepNumTemp;
                                if(stepTemp>that.stepNum){
                                    //事件监听到父级执行
                                    that.$emit("submitFun",stepTemp);
                                }
                                else{
                                    //事件监听到父级执行
                                    that.$emit("submitFun",num);
                                }
                            }else{

                                this.$Message.error(res.data.msg)
                            }
                        });
                    }
                });
            },
            uploadBack(res,file){
                 this.step.iconPath = res.data
            },
            handleUpload(file){
                let formData = new FormData();
                formData.append("file",file);
                this.$app.post("/file/uploadMeetingImg", formData).then(res => {
                    if (res.data.code == 0) {
                        this.step.iconPath = res.data.data;
                    }
                });
            },
            encodeFileTypeChange(value){
              this.$Modal.confirm({
                title: "提示",
                content:"改变资料存储状态会使已经上传的文件异常！",
                onOk: () => {

                },
                onCancel: () => {
                  if(value==0){
                    this.step.encodeFileType=1;
                  }else{
                    this.step.encodeFileType=0;
                  }
                },
              })
            },
            getExpandList() {
                this.$app
                    .post("/extend/field/groupList",{})
                    .then((res) => {
                    if (res.data.code == 0) {
                        res.data.data.map((item)=>{
                            let idIdex = this.step.extendGroupIds.indexOf(item.id);
                            switch (item.useType) {
                                case 1:
                                    this.expandList[0].list.push(item);
                                    if (idIdex != -1) {
                                        this.expandList[0].id = this.step.extendGroupIds[idIdex];
                                        return
                                    }
                                    if (item.isDefault) {
                                        this.expandList[0].id = item.id;
                                    }
                                    break;
                                case 2:
                                    this.expandList[1].list.push(item);
                                    if (idIdex != -1) {
                                        this.expandList[1].id = this.step.extendGroupIds[idIdex];
                                        return
                                    }
                                    if (item.isDefault) {
                                        this.expandList[1].id = item.id;
                                    }
                                    break;
                                default:
                                    break;
                            }
                        })
                    }
                });
            },

        },
      mounted: function () {
        let meetingTemplateId = this.$route.query.meetingTemplateId;

        if (meetingTemplateId == null) {
          meetingTemplateId = this.$store.state.app.meetingTemplateId;
        }

        this.$app.post("/meeting/template/info", {"meetingTemplateId": meetingTemplateId}).then(res => {
          if (res.data.code == 0) {
            this.step = res.data.data;
            if (this.step.encodeFileType == null || this.step.encodeFileType == "") {
              this.step.encodeFileType = 0
            }
            this.step.isDefault = Number(this.step.isDefault)
            this.step.autoControl = Number(this.step.autoControl)
            this.step.isSecretLevelt = Number(this.step.isSecretLevelt)
            this.step.isTopicType = Number(this.step.isTopicType)
            this.step.isFileEncry = Number(this.step.isFileEncry)
            this.step.fileControlOpen = Number(this.step.fileControlOpen)
            this.step.isMeetingDatumDelete = Number(this.step.isMeetingDatumDelete)
            this.step.blueToothSwitch  = Number(this.step.blueToothSwitch)
            this.step.type = res.data.data.type ? res.data.data.type : 0;
            this.editData = {
              name: '',
              src: res.data.data.iconPath?res.data.data.uploadUrl + res.data.data.iconPath:"" 
            };
            
            if (res.data.data.templateResponsibleUser) {
                this.selectRadioUser = {
                    id: res.data.data.templateResponsibleUser.responsibleUser,
                    nickname: res.data.data.templateResponsibleUser.responsibleUserName,
                } 
                this.step.templateResponsibleUser = res.data.data.templateResponsibleUser.responsibleUser;
            }
            
            this.$store.commit("setNavigationMeetingId", res.data.data.meetingId);
          }

			// 获取信息拓展
          	this.getExpandList();

            // 获取流程模板
            this.getWorkflowModelList((()=>{
                if (res.data.code == 0) {
                    this.step.flowManageIds = [];
                    if (res.data.data.tblWorkflowRelationList) {
                        res.data.data.tblWorkflowRelationList.map((item)=>{
                            this.workflowTypeList[item.workflowType].flowManageId = item.workflowId;
                        })
                    }
                }
            }));
        });
      }
    };
</script>
