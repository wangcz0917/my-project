<style lang="less" scoped>
.lineupPeople {
  display: inline-block;
}
/deep/ .cascader-multi .ivu-cascader-menu {
  width: auto;
  min-width: 150px;
}
/deep/ textarea.ivu-input {
  resize: none !important;
}
.formInput {
  width: 100%;
  /deep/ .inline {
    // width: 100%;
    max-width: 200px;
    background-color: #fff;
    box-sizing: border-box;
    border-radius: 4px;
    box-shadow: 0 1px 6px #999 !important;
    z-index: 900;
    border-radius: 3px;
    .ivu-cascader-menu {
      width: 200px;
      .ivu-cascader-menu-item {
        width: 100%;
        .w-full {
          overflow: hidden;
          white-space: nowrap;
          text-overflow: ellipsis;
        }
      }
    }
  }
}
.attendanceName{
  max-width: 100%;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>

<template>
  <div id="userEdit">
    <Row>
      <Card>
        <p slot="title">
          <Icon type="ios-list"></Icon>
          {{ pagetitle }}
        </p>

        <Form
          class="step-form"
          ref="step"
          :model="step"
          :rules="stepRules"
          :label-width="120"
        >
          <FormItem label="选择会议类型：" v-if="!amendPkid" prop="meetingTemplateId">
            <Select v-model="step.meetingTemplateId" style="width:260px" @on-change="changeMeetingTemplate">
                <Option v-for="item in meetingTemplateLsit" :value="item.pkid" :key="item.pkid">{{ item.mName }}</Option>
            </Select>
          </FormItem>
          <FormItem label="议题名称：" prop="topicName">
            <Input
              v-model.trim="step.topicName"
              type="text"
              placeholder="请输入议题名称"
            />
          </FormItem>
          <FormItem label="发起人："  prop="OriginatorUserName">
            <Button
              style="min-width: 100px; width: auto"
              @click="showPerPeople($event, 3)"
              :type="'primary'"
              :icon="step.OriginatorUserName ? 'checkmark-round' : ''"
              >{{ step.OriginatorUserName ? step.OriginatorUserName : "选择发起人" }}
            </Button>
          </FormItem>
          <FormItem label="参会人员：" prop="attendance">
            <Button
              style="min-width: 100px; width: auto"
              class="attendanceName"
              @click="showPerPeople($event, 4)"
              :type="'primary'"
              :icon="step.seatsUserIds ? 'checkmark-round' : ''"
              >{{
                step.attendance
                  ? "已选择" + step.attendance + "人"
                  : "选择参会人员"
              }}
            </Button>
          </FormItem>

          <!-- <FormItem label="审批人："
                    prop="execUserIds"
                    v-if="!amendPkid && isApprovalUsers">
            <Button @click="setApproveModal" type="primary">{{ approveNames.length>0?approveNames.join(","):"选择审批人" }} </Button>
          </FormItem> -->

          <FormItem label="议题内容：" prop="content">
            <Input
              v-model.trim="step.topicContent"
              type="textarea"
              :rows="5"
              :autosize="{ minRows: 5, maxRows: 5 }"
              placeholder="请输入议题内容"
            ></Input>
          </FormItem>
          <FormItem label="选择文件：" prop="waitUploadFiles">
            <Upload-files
              name="资料"
              :multiple="multiple"
              ref="upload"
              v-model.trim="step.waitUploadFiles"
              :editData="uploadEdit"
              @onRemove="editRemobeFile"
              @beforeUpload="handleUpload"
              :fileHeight="100"
              :initial="true"
              :maxSize="1000000"
              :defaultList="defaultList"
              :isRemoveFile="true"
            ></Upload-files>
          </FormItem>
          <FormItem label class="last-item-btn" style="margin-top: 10px;">
            <Button @click="handleBack" style="width: 100px; margin-right: 20px"
              >返回</Button
            >
            <Button
              :loading="loading"
              @click="handleSubmit"
              style="width: 100px"
              type="primary"
              >保存</Button
            >
          </FormItem>
        </Form>
      </Card>
    </Row>
    <!-- 选择发起人弹框单双选 -->
    <userSeletModal
      :peopleModal="perPeopleModal"
      @module-colse="perPeopleModal = false"
      @radio-end="addUserConfirm"
      @multiple-end="saveTopicUsers"
      :componentType="componentType"
      :modelUserData="modelUserData"
      :selectDelUser="selectDelUser"
      @getUserData="getUsersByDept"
      :okLoading="okLoading"
      :selectRadioUser="selectRadioUser"
      :isClearSearchVal="true"
      v-if="isLoad">
    </userSeletModal>

    <Modal v-model="approveModal"
        title="参会人员中添加审批人"
        :mask-closable="false">
        <div class="approveUserBox">
          <Checkbox-group v-model="approveUserUserIds">
            <Checkbox :label="item.userID" v-for="item in selectDelUser" :key="item.userID">
              <span>{{ item.userName }}</span>
            </Checkbox>
        </Checkbox-group>
        </div>
      <div slot="footer">
        <Button type="text" @click="approveModal = false">取消</Button>
        <Button type="primary" @click="saveApproveUser">确定</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
import UploadFiles from "@/components/upload-files/upload-files";
// import SelectPersonnel from "@/components/select-personnel/SelectPersonnel";
// 人员选择弹框
import userSeletModal from "@/components/userSelet-modal/userSeletModal";
export default {
  components: {
    UploadFiles,
    // SelectPersonnel,
    userSeletModal
  },
  data() {
    return {
      pagetitle: "添加议题", //添加议题的提示头部
      loading: false, //防止保存按钮多次点击
      attendRecord: [], //参会人员记录
      amendPkid: "", // 记录修改时的pkid
      componentType: "", //人员选择组件的类型
      choosePerson: "", //当前选中的人员
      perPeopleModal: false, //控制人员选择框开启关闭
      userListData: [], //人员列表
      meetingType: [], //会议类型

      multiple: true, //是否上传多个文件，默认多个文件
      uploadEdit: {}, //额外的文件
      filesObj: {}, //本地存储的影像集合（显示）
      postfiles: {}, //本地存储的影像集合（上传）
      defaultList: [], //默认展示的文件
      checkAllRecord: {}, //记录是否全选
      chooseChanceMore: 0,//记录当前选择的choosePerson

      step: {
        topicName: "", //议题名称
        waitUploadFiles: new Array(), //所有的资料
        topicContent: "", //议题内容
        leadership: "", //提议领导
        creator: "", //创建人
        judgment: "", //判断人员类型
        meetingType: "", //会议类型
        reporterId: 0, //汇报人
        originatorUserId: 0, //发起人
        deptId: new Array(), //呈报部门
        seatsUserIds: "", //复选框共选多少人
        originatorName: "", //汇报人
        OriginatorUserName: "", //发起人
        attendance: "", //复选框共选多少人
        originatorId: 0, //被选人id
        rmTopicDatumIds: [], //删除文件时传入的文件id
        isEditRemoveFile: false, //是否移除文件
        meetingTemplateId:"",
        approvalUserIds:[],     // 选择的审批人
      },

      stepRules: {
        topicName: [
          { required: true, message: "请输入议题名称", trigger: "blur" },
          { type: "string", max: 100, message: "最多100字", trigger: "blur" },
          { trigger: "blur", validator: this.$misc.validateHtmlInput },
        ],
        meetingTemplateId: [
          { required: true, message: "请选择会议类型", trigger: "change" },
        ],
        meetingType: [
          {
            required: true,
            type: "number",
            trigger: "change",
            message: "请选择会议类型",
          },
        ],
        deptId: [
          {
            required: true,
            type: "array",
            message: "请选择呈报部门",
            trigger: "chance",
          },
        ],
        leadership: [
          {
            required: true,
            type: "array",
            trigger: "change",
            message: "请选择提议领导",
          },
        ],
        originatorName: [
          {
            required: true,
            type: "string",
            trigger: "change",
            message: "请选择选择汇报人",
          },
        ],
        OriginatorUserName: [
          {
            required: true,
            type: "string",
            trigger: "change",
            message: "请选择发起人",
          },
        ],
        attendance: [
          {
            required: true,
            type: "string",
            trigger: "change",
            message: "请选择参会人员",
          },
        ],
        topicContent: [
          { type: "string", max: 200, message: "最多200字", trigger: "blur" },
        ],
        creator: [
          {
            required: true,
            trigger: "change",
            message: "请选择选择创建人",
          },
        ],
      },

      modelUserData: [],      // 选择器人员数据
      okLoading:false,        // 人员选择器确定加载Loading
      selectRadioUser: {},    // 已选发起人
      selectDelUser:[],       // 已选择参会人员
      isLoad:false,           // 请求已选择人员信息后展示弹框
      pageNo:1,
      pageSize:200,
      meetingTemplateLsit:[],     // 模板列表

      approveModal:false,
      approveUserUserIds:[],  // 已选择的审批人
      approveNames:[],
      isApprovalUsers:false,
      encryptLevelList:[],
    };
  },
  computed: {
    userImgUrl() {
      return this.$store.state.app.userImgUrl;
    },
  },
  methods: {
    changeMeetingTemplate(){
      this.meetingTemplateLsit.map((item)=>{
        if (item.pkid == this.step.meetingTemplateId && item.isApprovalUsers) {
          this.isApprovalUsers = true;
        }
      })
    },
    // 选择的审批人
    saveApproveUser(){
      this.step.approvalUserIds = this.approveUserUserIds;
      this.approveNames = [];
      this.selectDelUser.map((item)=>{
        if (this.step.approvalUserIds.indexOf(item.userID) != -1) {
          this.approveNames.push(item.userName);
        }
      })
      this.approveModal = false;
    },
    // 打开选择审批人的弹框
    setApproveModal(){
      this.approveUserUserIds = this.step.approvalUserIds;
      this.approveModal = true;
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
          
          }
        });
    },
    editRemobeFile(i) {
      if (this.postfiles.keyundefined) {
        this.postfiles.keyundefined.splice(i, 1);
      }
      if (this.step.waitUploadFiles[i]) {
        this.step.rmTopicDatumIds.push(this.step.waitUploadFiles[i].pkid);
      }
      if (this.multiple == false) {
        this.step.isEditRemoveFile = true;
      }
    },
    showPerPeople(e, value) {
      this.perPeopleModal = true;
      if (value === 2) {
        this.chooseChanceMore = this.step.reporterId
        this.componentType = "radio";
        this.step.judgment = 2;
      } else if (value === 3) {
        this.chooseChanceMore = this.step.originatorUserId
        this.componentType = "radio";
        this.step.judgment = 3;
      } else if (value === 4) {
        this.componentType = "multiple";
        this.step.judgment = 4;
      }
      setTimeout(() => {
        this.choosePerson = Number(this.step.originatorId);
      }, 100);
      e.stopPropagation();
      e.preventDefault();
    },
    handleUpload(file, files) {
      // 选择文件后 这里判断文件类型 保存文件 自定义一个keyid 值 方便后面删除操作
      if (this.multiple) {
        let keyID = Math.random().toString().substr(2);
        file["keyID"] = keyID;
        this.step.waitUploadFiles.push(file);
      } else {
        this.step.isEditRemoveFile = true;
        this.step.waitUploadFiles = [];
        this.step.waitUploadFiles.push(file);
      }
      this.filesObj["key" + this.step.meetingTopicId] = files;
      this.postfiles["key" + this.step.meetingTopicId] =
        this.step.waitUploadFiles;
    },
    //返回到议题管理页面
    handleBack() {
      this.$router.push({
        name: "my-issue",
        query: { meetingId: this.step.meetingId },
      });
    },
    saveTopicUsers(endSelectData, endSelectData2) {
      this.selectDelUser = endSelectData2;
      var peopleTitles = "";
      endSelectData2.forEach((item, index) => {
        peopleTitles += item.nickname + ",";
      });
      var arr = [];
      endSelectData.forEach((item, index) => {
        arr.push(item);
      });
      this.attendRecord = arr;
      peopleTitles = peopleTitles.substring(0, peopleTitles.length - 1);
      this.step.seatsUserIds = arr;
      this.step.attendance = peopleTitles + " 共" + endSelectData.length;
      //防止多选修改时0人通过
      if(this.step.attendance == ' 共0'){
        this.step.attendance = ""
        this.step.seatsUserIds = "";
      }
      this.$refs.step.validateField('attendance',(val)=>{})
      this.perPeopleModal = false;
    },
    handleSubmit() {
      var that = this;
      this.$refs["step"].validate((valid) => {
        if (valid) {
          that.loading = true;
          if (that.postfiles.keyundefined) {
            for (var key in that.postfiles) {
              if (that.postfiles[key].length > 0) {
                let TopicId = key.split("key")[1];
                that.saveDatum(that.postfiles[key], TopicId);
              }
            }
          } else {
            that.saveDatum();
          }
        }
      });
    },
    saveDatum(waitUploadFilesObj) {
      let formData = new FormData();
      if (waitUploadFilesObj) {
        for (let i = 0; i < waitUploadFilesObj.length; i++) {
          let modifiedFile = waitUploadFilesObj[i];
          let encryptLevel = this.encryptLevelList.find(item=>!item.isDisabled).optionValue
          // 创建新文件名
          const newFileName = `${waitUploadFilesObj[i].name}||${encryptLevel}`;
          
          // 创建新 File 对象 (核心步骤)
          modifiedFile = new File(
            [waitUploadFilesObj[i]],          // 文件内容 (Blob)
            newFileName,             // 新文件名
            {
              type: waitUploadFilesObj.type,                     // 保留原文件类型
              lastModified: waitUploadFilesObj.lastModified      // 保留修改时间
            }
          );
          formData.append("files", modifiedFile); //上传附件文件
        }
      }

      if (this.amendPkid) {
        formData.append("taskTopicId", this.amendPkid);
      }
      formData.append("topicName", this.step.topicName);
      if (this.step.topicContent) {
        formData.append("topicContent", this.step.topicContent);
      }
      // formData.append("meetingType", this.step.meetingType);
      // formData.append("deptId", this.step.deptId);
      // formData.append("reporterId", this.step.reporterId);
      formData.append("originatorUserId", this.step.originatorUserId);
      formData.append("seatsUserIds", this.step.seatsUserIds);
      formData.append("meetingTemplateId", this.step.meetingTemplateId);
      formData.append("approvalUserIds ", this.step.approvalUserIds );
      if (this.step.rmTopicDatumIds.length > 0) {
        formData.append("rmTopicDatumIds", this.step.rmTopicDatumIds);
      }
      //防止多次点击
      this.$app.post("/taskTopic/saveOrEdit", formData).then((res) => {
        //获取排序最大值
        if (res.data.code == 0) {
          this.$Message.success("保存成功");
          this.$router.push({
            name: "my-issue",
          });
        } else if (res.data.code == 1) {
          this.$Message.error(res.data.msg);
        }

        this.loading = false;
      });
    },
    // 确认人员
    addUserConfirm(choosePerson, choosePersonRecordData) {
      if (choosePerson != 0) {
        this.selectRadioUser = choosePersonRecordData;
        this.step.originatorId = choosePerson;
        // this.findDeptData(deptUserList);
        if (this.step.judgment === 2) {
          this.step.reporterId = choosePerson;
          this.chooseChanceMore = choosePerson;
          this.step.originatorName = this.userListData.filter(
            (item) => item.userID == choosePerson
          )[0].userName;
        } else if (this.step.judgment === 3) {
          this.step.originatorUserId = choosePerson;
          this.chooseChanceMore = choosePerson;
          // this.step.OriginatorUserName = this.userListData.filter(
          //   (item) => item.userID == choosePerson )[0].userName;
          this.step.OriginatorUserName=choosePersonRecordData.nickname
        } else if (this.step.judgment === 4) {
          this.step.attendance = this.userListData.filter(
            (item) => item.userID == choosePerson
          )[0].userName;
        }
        this.$refs.step.validateField('OriginatorUserName', (val) => {
        })
        this.perPeopleModal = false;
      } else{
        this.$Message.info("请先选择人员")
      }

    },
    findDeptData(data) {
      for (let item of data) {
        this.userListData = this.userListData.concat(item.userList);
        if (item.children) {
          this.findDeptData(item.children);
        }
      }
    },
    //关闭人员组件
    closeUser() {
      this.perPeopleModal = false;
      this.chooseChanceMore = 0;
    },
    //获取页面所需的数据,部门、会议
    getDepartmentType() {
      this.loading = false;
      this.amendPkid = "";
      if (this.$route.params.step) {
        this.step = this.$route.params.step;
        if (this.step.meetingType === "党组会") {
          this.step.meetingType = 1;
        } else if (this.step.meetingType === "办公会") {
          this.step.meetingType = 2;
        } else if (this.step.meetingType === "碰头会") {
          this.step.meetingType = 3;
        } else if (this.step.meetingType === "监委会") {
          this.step.meetingType = 4;
        }
        this.$app
          .post("/taskTopic/gettaskTopicByTopicId", {
            taskTopicId: this.step.pkid,
          })
          .then((res) => {
            if (res.data.code == 0) {
              setTimeout(() => {
                this.step.deptId = res.data.data.taskTopicDeptIds;
                this.step.waitUploadFiles = res.data.data.taskTopicDatum;
                this.step.originatorName = this.step.reporterName;
                this.step.OriginatorUserName = res.data.data.originatorUserName;
                this.step.seatsUserIds = res.data.data.taskTopicSeatsUserIds;
                this.step.reporterId = res.data.data.reporterId;
                this.step.originatorUserId = res.data.data.originatorUserId;
                this.attendRecord = res.data.data.taskTopicSeatsUserIds;
                this.step.attendance =
                  this.step.seatsuser +
                  " 共" +
                  this.step.seatsuser.split(",").length; //选择人员
                this.pagetitle = "修改议题";
                this.amendPkid = res.data.data.pkid;
                this.step.rmTopicDatumIds = [];


                // 人员选择器已选多选人员
                this.attendRecord.map((item)=>{
                  this.selectDelUser.push({
                    id:item
                  })
                })
                let userNames = res.data.data.seatsuser.split(",")
                userNames.map((item,index)=>{
                  this.selectDelUser[index].userName = item;
                })
                // 人员选择器发起人
                this.selectRadioUser = {
                  id: res.data.data.originatorUserId? res.data.data.originatorUserId: "",
                  nickname: this.step.originatorUserName? this.step.originatorUserName: "",
                }

                this.isLoad = true;
                // 文件回显
                res.data.data.taskTopicDatum.map((item) => {
                  var str = "";
                  if (item.fileInitPath.includes("http") !== -1) {
                    str = this.userImgUrl + item.fileInitPath;
                  } else {
                    str = item.fileInitPath;
                  }
                  this.defaultList.push({
                    name: item.fileName,
                    src: str,
                  });
                });
              }, 100);
            }
          });
      } else{
        this.isLoad = true;
      }
      //根据身份添加会议
      var identity = localStorage.getItem("identity");
      switch (identity) {
        case "党组会秘书":
          this.meetingType = [{ pkid: 1, pname: "党组会" }];
          break;
        case "办公会秘书":
          this.meetingType = [{ pkid: 2, pname: "办公会" }];
          break;
        case "碰头会秘书":
          this.meetingType = [{ pkid: 3, pname: "碰头会" }];
          break;
        case "监委会秘书":
          this.meetingType = [{ pkid: 4, pname: "监委会" }];
          break;
        default:
          this.meetingType = [
            { pkid: 1, pname: "党组会" },
            { pkid: 2, pname: "办公会" },
            { pkid: 3, pname: "碰头会" },
            { pkid: 4, pname: "监委会" },
          ];
      }
    },
    // 查询会议模板
    getTemplateList(){
      this.$app.post("/meeting/template/list",{ 
        pageNo: 1,
        pageSize: 999,
      }).then((res) => {
        if (res.data.code == 0) {
          this.meetingTemplateLsit = res.data.data;
        }
      });
    },
  },
  created() {
    this.encryptLevelList=JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelList))
    this.step.originatorUserId = sessionStorage.getItem("setUserId");
    this.step.OriginatorUserName = sessionStorage.getItem("userName");
    // 人员选择器发起人
    this.selectRadioUser = {
      userID: this.step.originatorUserId,
      nickname: this.step.OriginatorUserName,
    }

    //获取页面所需的数据
    this.getDepartmentType();
    this.getTemplateList();
  },
};
</script>
