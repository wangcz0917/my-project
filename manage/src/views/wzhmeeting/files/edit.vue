
<template>
  <div>
    <Row>
      <Card>
        <p slot="title">
          <Icon type="ios-list"></Icon>
          {{ pageTitle }}
        </p>
        <Row>
          <Form
            class="step-form"
            ref="step"
            :model="step"
            :rules="stepRules"
            :label-width="100"
          >
            <FormItem label="会议名称：" prop="meetingId">
              <Select
                v-model.trim="step.meetingId"
                :disabled="step.meetingDatumId ? true : false"
                placeholder="请选择会议"
                @on-change="switchMeetingJudge"
                filterable
              >
                <Option
                  v-for="item in meetingList"
                  :value="item.pkid"
                  :key="item.pkid"
                  >{{ item.meetingName.trim("") }}</Option
                >
              </Select>
            </FormItem>
            <FormItem label="议题名称：" prop="meetingTopicId">
              <template v-for="item in topicList">
                <span :key="item.pkid" v-if="item.pkid == step.meetingTopicId">
                  {{ item.title.trim("") }}
                </span>
              </template>
              <!-- <Select
                v-model.trim="step.meetingTopicId"
                :disabled="step.meetingDatumId ? true : false"
                ref="meetingTopicId"
                placeholder="请选择议题"
                filterable
                @on-change="switchTopicAndDatum"
                :clearable="step.meetingDatumId ? false : true"
              >
                <Option
                  v-for="item in topicList"
                  :value="item.pkid"
                  :key="item.pkid"
                  >{{ item.title.trim("") }}</Option
                >
              </Select> -->
            </FormItem>

            <FormItem label="文件夹：" v-if="$route.query.type != 'control'">
              {{ folderName }}
            </FormItem>

            <FormItem label="选择文件：" prop="waitUploadFiles" v-if="isAddFolder">
              <FolderAdd ref="folderAdd" class="folderAddStyle" :encryptLevelList="encryptLevelList" @currentChange="currentChange"></FolderAdd>
            </FormItem>

            <FormItem label="选择文件：" prop="waitUploadFiles" v-else>
              <Upload-files
                :isShowFileList="!step.meetingDatumId"
                name="资料"
                :multiple="multiple"
                ref="uploadFile"
                v-model.trim="step.waitUploadFiles"
                :extraData="{ meetingId: step.meetingId }"
                @onSuccess="uploadBack"
                @onRemove="editRemobeFile"
                @beforeUpload="handleUpload"
                :editData="uploadEdit"
                :fileHeight="61"
                :initial="true"
                :maxSize="1000000"
                @changeFileLevel="changeFileLevel"
                :encryptLevelList="encryptLevelList"
              ></Upload-files>
            </FormItem>

            <FormItem label="资料密级：" v-if="$misc.getSecrecySystem() && step.meetingDatumId">
              <RadioGroup v-model.trim="step.encryptLevel">
                <Radio 
                  v-for="item,index in encryptLevelList" 
                  :key="index" 
                  :disabled="item.isDisabled || isLevelDisabled"
                  :label="item.optionValue">
                  {{ item.optionName }}
                </Radio>
              </RadioGroup>
            </FormItem>
            <FormItem label="查看人员：" v-if="isSecretLevelt">
              <RadioGroup v-model="perOption">
                <Radio label="全部人员"></Radio>
                <Radio label="指定人员"></Radio>
              </RadioGroup>
            </FormItem>
            <div v-if="perOption == '指定人员'" style="margin-top: 10px">
              <FormItem label="查看用户：" v-if="this.userIds.length > 0">
                <userSeletModal
                  @multiple-end="saveViewUserIds"
                  componentType="multiple"
                  :modelUserData="modelUserData"
                  @getUserData="getUsersByDept"
                  :selectDelUser="viewUserData"
                  :isdelUser="true"
                  @handleClose2="handleClose2"
                  modalId="viewUser"
                >
                </userSeletModal>
              </FormItem>
              <FormItem v-else>
                <Row>
                  <Col span="4">
                    暂无用户
                  </Col>
                </Row>
              </FormItem>
              <FormItem label="修改用户：" v-if="this.userIds.length > 0">
                <userSeletModal
                  @multiple-end="saveModifyUserIds"
                  componentType="multiple"
                  :modelUserData="modelUserData1"
                  @getUserData="getUsersByDept"
                  :selectDelUser="modifyUserData"
                  :isdelUser="true"
                  @handleClose2="handleClose1"
                  modalId="editUser"
                >
                </userSeletModal>
              </FormItem>
              <FormItem v-else>
                <Row>
                  <Col span="4">
                    暂无用户
                  </Col>
                </Row>
              </FormItem>
            </div>
            <FormItem label="禁止下载：" v-if="fileControlOpen == 1">
              <i-switch v-model.trim="step.clientNotDownLoad">
                <span slot="1">是</span>
                <span slot="0">否</span>
              </i-switch>
              <span style="color: #999">（该功能仅限平板设备使用）</span>
            </FormItem>
            <FormItem label="文件介绍：">
              <Input
                v-model.trim="step.datumMemo"
                type="textarea"
                :autosize="{ minRows: 4, maxRows: 5 }"
                placeholder="请输入介绍"
              />
            </FormItem>

            <FormItem label class="last-item-btn">
              <Button @click="handleBack" style="width: 100px">返回</Button>
              <Button
                @click="handleSubmit"
                style="width: 100px; margin-left: 20px"
                :loading="modal_loading"
                type="primary"
                >保存
              </Button>
            </FormItem>
          </Form>
        </Row>
      </Card>
    </Row>
  </div>
</template>

<script>
import UploadFiles from "@/components/upload-files/upload-files";
// 人员选择弹框
import userSeletModal from "@/components/userSelet-modal/userSeletModal";
// 添加文件夹、文件
import FolderAdd from "../component/folderadd/folderadd";
//验证会议
const validateMeetingId = (rule, value, callback) => {
  if (value == null || value == "" || value == 0) {
    callback(new Error("请选择会议"));
  } else {
    callback();
  }
};
//验证议题
const validateMeetingTopicId = (rule, value, callback) => {
  if (value == null || value == "" || value == 0) {
    callback(new Error("请选择议题"));
  } else {
    callback();
  }
};
export default {
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  components: {
    UploadFiles,
    userSeletModal,
    FolderAdd,
  },
  watch: {
    topicList: {
      handler(val, oldVal) {
        //切换会议清空所有本地存储数据
        if (this.$refs.uploadFile) {
          this.$refs.uploadFile.clearFiles();
        }

        var that = this;
        if (val.length < 1) {
          this.filesObj = {};
          that.postfiles = {};
        } else {
          val.forEach((el, index) => {
            that.filesObj["key" + el.pkid] = [];
            that.postfiles["key" + el.pkid] = [];
          });
        }
      },
      deep: true, //true 深度监听
    },
  },
  data() {
    return {
      isLevelDisabled:false,  // 是否禁止选择密级
      folderName:"",
      encryptLevelList:[],
      isAddFolder:false,        // 是否添加文件夹
      // 本地存储资料的数据集合

      filesObj: {}, //本地存储的影像集合（显示）
      postfiles: {}, //本地存储的影像集合（上传）
      multiple: true, //是否上传多个文件 默认true
      pageTitle: "添加文件",
      modal_loading: false,
      meetingList: [],
      topicList: [],
      typeList: [
        {
          value: "0",
          label: "图片",
        },
        {
          value: "1",
          label: "视频",
        },
        {
          value: "2",
          label: "文件",
        },
      ],
      fileExts: ["doc", "docx", "ppt", "pptx", "xls", "xlsx", "pdf"],
      step: {
        meetingDatumId: "",
        meetingname: "",
        topicname: "",
        title: "",
        filetype: "2",
        sort: 99,
        datumMemo: "",
        lib: [],
        meetingId: "",
        meetingTopicId: "",
        encryptLevel: 5,
        //datumInfos: new Array(),
        waitUploadFiles: new Array(),
        isEditRemoveFile: false,
        datumID: "", //资料编号
        isStatus: false,
        accessLimit: 1,
        clientNotDownLoad: false,
      },
      modelUserData: [], // 部门下的人员
      modelUserData1: [], // 部门下的人员
      isOneLode: true, // 第一次加载部门数据
      viewUserData: [], // 已选查看人员
      modifyUserData:[], // 已选修改人员
      pageNo: 1,
      pageSize: 200,

      filesRules: {
        meetingTopicId: [
          {
            required: true,
            trigger: "change",
            validator: validateMeetingTopicId,
          },
        ],
        waitUploadFiles: [
          { required: true, trigger: "blur", validator: this.validateDatums },
        ],
      },
      //文件夹
      directory: [],
      stepRules: {
        meetingId: [
          {
            required: true,
            message: "请选择会议",
            trigger: "change",
            validator: validateMeetingId,
          },
        ],
        meetingTopicId: [
          {
            required: true,
            message: "请选择议题",
            trigger: "change",
            validator: validateMeetingTopicId,
          },
        ],
        title: [
          { required: true, message: "请选择文件或输入名称", trigger: "blur" },
          { type: "string", max: 100, message: "最多100字", trigger: "blur" },
        ],
        waitUploadFiles: [
          { required: true, trigger: "blur", validator: this.validateDatums },
        ],
      },
      newDataFileList:[],
      perOption: "全部人员",
      peopleData: [],
      isSecretLevelt: false, //文件是否加密
      uploadEdit: {}, //编辑数据
      fileControlOpen: -1, //禁止下载的开关
      topicUserList: [], // 议题人员数据
      isNotEditFile:false,   // 是否没有修改文件
    };
  },
  methods: {
    // 点击选择文件
    currentChange(checkData){
      if (this.isAddFolder) {
        this.newDataFileList = this.$refs.folderAdd.submitFolder();
        this.$refs.step.validateField('waitUploadFiles');
      }
    },
    //验证文件
    validateDatums(rule, value, callback) {
      if (this.isAddFolder) {
        if(this.newDataFileList && this.newDataFileList.maxFileFlag){
          callback(new Error("文件数量不可超过"+ this.$refs.folderAdd.maxFileNum +"个"));
        }
        else if (!this.newDataFileList.files || this.newDataFileList.files.length <= 0) {
          callback(new Error("请选择文件"));
        } else{
          callback();
        }
      } else{
        if ((value.length == 0 && rule.required)) {
          callback(new Error("请选择文件"));
        } else {
          callback();
        }
      }
    },
    // 获取议题下的人员
    getTopicUser(callBack, callBackTopicInfo) {
      this.$app
        .post("/meetingTopicUser/list?a=" + Math.random(), {
          topicIds: [this.step.meetingTopicId],
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.userIds = [];
            this.topicUserList = res.data.data;
            res.data.data.map((item) => {
              this.userIds.push(item.userId);
            });

            if (callBack && (this.perOption == "指定人员")) {
              callBack();
            }
            if (callBackTopicInfo) {
              callBackTopicInfo();
            }
          }
        });
    },
    // 根据部门、搜索名称获取人员
    getUsersByDept(data, searchVal) {
      if (!data) {
        data = [{ id: null }];
      }

      if (data[0].type) {
        this.pageNo++;
      } else if (data[0].type == undefined) {
        this.pageNo = 1;
        this.modelUserData = [];
        this.modelUserData1 = [];
      }
      let userData = [];
      let userType = JSON.parse(sessionStorage.getItem("emums")).userType;
      this.$app
        .post(
          "/meeting-appoint/selector-users?a=" + Math.random(),
          {
            departmentId: data[0].id,
            search: searchVal,
            pageNo: this.pageNo,
            pageSize: this.pageSize,
            userIds: this.userIds,
            onlyMeetingServiceUser:false,     // 查询会务人员
            userTypes: [userType.normal, userType.work, userType.clerk, userType.temp],   // 查询人员类型
          },
          false,
          true
        )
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
            if ($("#viewUser>.ivu-modal-mask").is(":visible")) {
              if (this.modelUserData.length > 0) {
                var userList = JSON.parse(JSON.stringify(this.modelUserData[0]));
                var newUserList = JSON.parse(JSON.stringify(userData[0]));
                for (var i = 0; i < newUserList.userList.length; i++) {
                  userList.userList.push(newUserList.userList[i]);
                }
                userData[0].userList = userList.userList;
                this.$nextTick(() => {
                  this.modelUserData = JSON.parse(JSON.stringify(userData));
                });
              } else {
                this.modelUserData = userData;
              }
            }
            if ($("#editUser>.ivu-modal-mask").is(":visible")) {
              if (this.modelUserData1.length > 0) {
                var userList = JSON.parse(JSON.stringify(this.modelUserData1[0]));
                var newUserList = JSON.parse(JSON.stringify(userData[0]));
                for (var i = 0; i < newUserList.userList.length; i++) {
                  userList.userList.push(newUserList.userList[i]);
                }
                userData[0].userList = userList.userList;
                this.$nextTick(() => {
                  this.modelUserData1 = JSON.parse(JSON.stringify(userData));
                });
              } else {
                this.modelUserData1 = userData;
              }
            }
          } else {
            //console.log(response.data.msg);
          }
        });
    },
    handleClose2(id) {
      this.viewUserData = this.viewUserData.filter((item) => item.id != id);
      this.$Message.success("删除成功");
    },
    handleClose1(id) {
      this.modifyUserData = this.modifyUserData.filter((item) => item.id != id);
      this.$Message.success("删除成功");
    },
    saveViewUserIds(users, userData) {
      this.viewUserData = userData;
      this.$Message.success("人员已更新");
    },
    saveModifyUserIds(users, userData) {
      this.modifyUserData = userData;
      this.$Message.success("人员已更新");
    },
    handleSubmit() {
      var that = this;
      if (this.isAddFolder) {
        this.newDataFileList = this.$refs.folderAdd.submitFolder();
      }
      this.$refs["step"].validate((valid) => {
        if (valid) {
          if (
            that.step.meetingDatumId != null &&
            that.step.meetingDatumId != "" &&
            that.step.waitUploadFiles.length > 1
          ) {
            that.$Message.error("修改时不允许上传多个文件");
            return;
          }
          // if (
          //   (that.perOption == "指定人员") &&
          //   that.isCheckedTopicUserId.length == 0
          // ) {
          //   that.$Message.error("请选择指定人员");
          //   return;
          // }

          //是否有新文件上传
          // for (let i of that.step.waitUploadFiles) {
          //     //-1是源文件不上传

          //     if (i.keyID != -1 && that.step.isStatus == false) {
          //         that.$refs.upload.postFiles(i);
          //         that.step.isEditRemoveFile = true;
          //     }

          // }
          if (this.isAddFolder) {
            that.saveDatum(null, this.step.meetingTopicId);
          }
          for (var key in that.postfiles) {
            let TopicId = key.split("key")[1];
            
            if (
              that.step.meetingDatumId != null &&
              that.step.meetingDatumId != ""
            ) {
              if (TopicId == that.step.meetingTopicId) {
                that.saveDatum(that.postfiles[key], TopicId, key);
              }
            } else {
              if (that.postfiles[key].length > 0) {
                that.saveDatum(that.postfiles[key], TopicId, key);
              }
            }
          }
        }
      });
    },
    handleBack() {
      if (this.$route.query.type == "control") {
        this.$router.go(-1);
      } else{
        this.$router.push({
          name: "files-list",
          query: { topicId: this.$route.query.topicID, meetingId: this.step.meetingId, folderId: this.folderId,},
        });
      }
    },
    format(labels, selectedData) {
      const index = labels.length - 1;
      const data = selectedData[index] || false;
      if (data && data.code) {
        return labels[index];
      }
      return labels[index];
    },
    uploadBack(res) {
      /* if (res.code == 1) {
                    this.$Message.error(res.msg);
                } else {
                    //this.files.datumInfos.push(res.data);
                }*/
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
    // 文件密级修改
    changeFileLevel(files){
      this.filesObj["key" + this.step.meetingTopicId] = files;
    },

    editRemobeFile(i) {
      this.step.waitUploadFiles.splice(i, 1);
      if (this.multiple == false) {
        this.step.isEditRemoveFile = true;
      }
    },

    noticeClient(fileIds, TopicId) {
      const clientType = this.$store.state.app.enums.clientType;
      // 通知客户端、PAD
      this.$_commSocket.sendTo_Meeting_Client(
        "datumReload",
        {
          topicId: TopicId,
          isDownload: true,
          topicIds: [],
          delIds: [],
          fileIds: fileIds,
          meetingId: this.step.meetingId,
          isNotEditFile: this.isNotEditFile,
        },
        this.step.meetingId,
        [
          clientType.ELEVATOR,
          clientType.ELEVATOR_BIG_SCREEN,
          clientType.PAD,
          clientType.PAD_BIG_SCREEN,
        ]
      );
    },

    saveDatum(waitUploadFilesObj, TopicId, key) {
      this.$store.commit("changeShowLoading", { status: true, text: "" });
      let formData = new FormData();
      if (this.isAddFolder) {
        for (let i = 0; i < this.newDataFileList.files.length; i++) {
          formData.append("files", this.newDataFileList.files[i]); //上传附件文件
        }
      } else{
        for (let i = 0; i < waitUploadFilesObj.length; i++) {
          if (this.step.meetingDatumId) {
            formData.append("files", waitUploadFilesObj[i]);
          } else{
            const originalFile = waitUploadFilesObj[i];
            let modifiedFile = originalFile;
            
            // 在 filesObj[key] 中查找匹配项
            const matchedItem = this.filesObj[key].find(
              item => item.name === originalFile.name
            );
            
            // 如果找到匹配项则创建新文件对象
            if (matchedItem) {
              // 创建新文件名
              const newFileName = `${originalFile.name}||${matchedItem.encryptLevel}`;
              
              // 创建新 File 对象 (核心步骤)
              modifiedFile = new File(
                [originalFile],          // 文件内容 (Blob)
                newFileName,             // 新文件名
                {
                  type: originalFile.type,                     // 保留原文件类型
                  lastModified: originalFile.lastModified      // 保留修改时间
                }
              );
            }
  
            formData.append("files", modifiedFile); //上传附件文件
          }
        }
        this.isNotEditFile = false;
        // 如果上传的文件不做修改传这个值
        if (waitUploadFilesObj.length < 1) {
          formData.append("isChange", "0");
          this.isNotEditFile = true;
        }
      }

      //
      formData.append("meetingId", this.step.meetingId);
      formData.append("topicId", TopicId);
      formData.append(
        "datumId",
        this.step.meetingDatumId == null ? "" : this.step.meetingDatumId
      );
      if (this.step.meetingDatumId) {
        formData.append("encryptLevel", this.step.encryptLevel);
      }
      formData.append("datumMemo", this.step.datumMemo);
      formData.append("isEditRemoveFile", this.step.isEditRemoveFile);
      formData.append("isStatus", this.step.isStatus);
      formData.append("datumID", this.step.datumID);
      formData.append("sort", this.step.sort);
      formData.append("clientNotDownLoad", this.step.clientNotDownLoad);

      // 当文件上传到议题下时，folderId设置为0
      this.topicList.map((item)=>{
        if (item.pkid == this.folderId) {
          this.folderId = 0;
        }
      })
      if (this.folderId == 0) {
        formData.append("catalogueId", '00000000000000000000000000000000');
      } else{
        formData.append("catalogueId", this.folderId);
      }
      if (this.isSecretLevelt) {
        if (this.perOption == "全部人员") {
          this.step.accessLimit = 1;
          formData.append("accessLimit", this.step.accessLimit);
          let userIds = [];
          for (let item of this.peopleData) {
            userIds.push(item.userId);
          }
          formData.append("userIds", userIds);
        } else {
          this.step.accessLimit = 2;
          formData.append("accessLimit", this.step.accessLimit);
          let viewUserIds = [];
          this.viewUserData.map((item)=>{
            viewUserIds.push(item.id);
          })
          formData.append("viewUserIds", viewUserIds);

          let modifyUserIds = [];
          this.modifyUserData.map((item)=>{
            modifyUserIds.push(item.id);
          })
          formData.append("modifyUserIds", modifyUserIds);
        }
      } else {
        formData.append("accessLimit", this.step.accessLimit);
      }
      this.$app.post("/meetingDatum/saveDatum", formData).then((res) => {
        //获取排序最大值
        if (res.data.code == 0) {
          this.$store.commit("changeShowLoading", { status: false, text: "" });
          this.modal_loading = false;
          this.$Message.success("保存成功");
          this.noticeClient(res.data.data, TopicId);
          if (this.$route.query.type == "control") {
            this.$router.go(-1);
          } else{
            this.$router.push({
              name: "files-list",
              query: {
                meetingId: this.step.meetingId,
                topicId: TopicId,
                folderId: this.folderId,
              },
            });
          }
        } else {
          this.$store.commit("changeShowLoading", { status: false, text: "" });
          this.modal_loading = false;
          this.$Message.error(res.data.msg);
        }
      });
    },
    // 获取会议配置
    getConfigList(id) {
      if (!id) {
        return;
      }
      var param={}
      param.businessConfigList=[ {
          businessId: id,
          configNos: [
            this.$store.state.configNos.meetingConfigNos.disable_file_download,
            this.$store.state.configNos.meetingConfigNos.enable_file_authority,
          ],
        }]
      this.$app
        .post("/config", param)
        .then((res) => {
          var businessConfigList=res.data.data.businessConfigList 
          if (res.data.code == 0 && businessConfigList.length > 0) {
            businessConfigList.map((item) => {
              switch (item.configNo) {
                // 文件是否可以下载
                case this.$store.state.configNos.meetingConfigNos
                  .disable_file_download:
                  this.fileControlOpen = item.configValue;
                  break;

                // 启用资料查看权限
                case this.$store.state.configNos.meetingConfigNos
                  .enable_file_authority:
                  this.isSecretLevelt = item.configValue == 1 ? true : false;

                  break;

                default:
                  break;
              }
            });
          }
        });
    },
    switchMeetingJudge(meetingId) {
      this.encryptLevelList=JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelList))
      
      if (!this.step.meetingDatumId) {
        // 添加的时候随意切换
        this.switchMeeting(meetingId);

        // 切换会议时清空会议资料
        this.filesObj = {};
        this.postfiles = {};
        this.step.waitUploadFiles = [];
      } else {
        //修改的时候切换一次
        this.step.meetingId = meetingId;
        this.$app
          .post("/meetingTopic/getCurentTopicList", { meetingID: meetingId })
          .then((res) => {
            if (res.data.code == 0) {
              this.topicList = res.data.data;
              let isThisTopic = false;
              //切换会议后默认选择第一个
              for (let item of this.topicList) {
                if (this.step.meetingTopicId === item.pkid) {
                  isThisTopic = true;
                  break;
                }
              }
              if (!isThisTopic) {
                this.step.meetingTopicId = res.data.data[0].pkid;
              }
              // 重置状态
              this.step.filetype = "2";
              this.step.datumMemo = "";
              this.step.lib = [];
              this.step.encryptLevel = 5;
              this.step.waitUploadFiles = [];
              this.uploadEdit = {
                name: "",
                src: "",
              };
              this.step.datumID = "";
              this.step.isStatus = false;
              this.step.accessLimit = 1;
              this.step.meetingDatumId = "";
              this.step.isEditRemoveFile = false;
              this.pageTitle = "添加文件";
              this.perOption = "全部人员";

              this.getTopicUser();
            }
          });
      }

      this.getConfigList(meetingId);
    },
    //会议加载完 会触发
    switchMeeting(meetingId, callback, isInitFolderName) {
      this.step.meetingId = meetingId;
      var that = this;
      this.$app
        .post("/meetingTopic/getCurentTopicList", { meetingID: meetingId })
        .then((res) => {
          if (res.data.code == 0) {
            // this.$refs.meetingTopicId.clearSingleSelect();
            this.topicList = res.data.data;
            let isThisTopic = false;


            var encryptLevelMax=0
            this.meetingList.map((item,index)=>{
              if(item.pkid==this.step.meetingId){
                encryptLevelMax=item.encryptLevel
              }
            })

        
            var encryptLevelList=[]
            
            this.encryptLevelList.map((item,idnex)=>{
              item.isDisabled=false
              if(item.optionValue>=encryptLevelMax){
                // this.encryptLevelList.splice(idnex,1)
                encryptLevelList.push(item)
              }
            })
            if (encryptLevelList.length == 0) {
              encryptLevelList.push(this.encryptLevelList[this.encryptLevelList.length-1]);
            }

            this.encryptLevelList=encryptLevelList;
            //切换会议后默认选择第一个
            for (let item of this.topicList) {
              if (this.step.meetingTopicId === item.pkid) {
                isThisTopic = true;
                if (!isInitFolderName) {
                  this.folderName = item.title;
                  this.folderId = 0;
                }
                break;
              }
            }
            if (!isThisTopic) {
              that.$nextTick(() => {
                if (res.data.data[0]) {
                  that.step.meetingTopicId = res.data.data[0].pkid;
                  if (!isInitFolderName) {
                    this.folderName = res.data.data[0].title;
                    this.folderId = 0;
                  }
                  //去除回显的错误提示
                  that.$refs.step.validateField("meetingTopicId");
                }
              });
            }

            this.$nextTick(() => {
              this.getTopicUser(null, this.initMeetingDatum);
            });

            this.$app
              .post("/meeting-appoint/audit/detail", {
                meetingId: meetingId
              })
              .then(res => {
                if (res.data.code == 0) {
                  let meetingEncryptLevel = res.data.data.encryptLevel;
                  localStorage.setItem("encryptLevel",meetingEncryptLevel);
                  this.encryptLevelList.forEach((item)=>{
                    if (item.leve < meetingEncryptLevel) {
                      item.isDisabled = true;
                    }
                  })
                }
              })

          }
          if (callback) {
            callback();
          }
        });
    },

    initMeetingDatum() {
      this.isLevelDisabled = false;
      if (
        this.step.meetingDatumId != "" &&
        typeof this.step.meetingDatumId != "undefined"
      ) {
        this.$app
          .post("/meetingDatum/getDatum", {
            meetingDatumId: this.step.meetingDatumId,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.step.sort = res.data.data.meetingDatum.sort;
              this.step.datumMemo = res.data.data.meetingDatum.datum.memo;
              this.uploadEdit = {
                name: res.data.data.meetingDatum.datum.fTitle,
                src:
                  res.data.data.meetingDatum.datum.uploadUrl +
                  res.data.data.meetingDatum.datum.initPath,
              };
              // console.log(ajaxUrl +res.data.data.meetingDatum.datum.initPath)
              // debugger
              this.step.waitUploadFiles = [
                {
                  name: res.data.data.datumName,
                  keyID: -1,
                },
              ];
              this.step.isEditRemoveFile = false;
              this.step.datumID = res.data.data.meetingDatum.datumId;
              /*this.step.meetingTopicId = res.data.data.meetingDatum.topicId;*/
              this.step.encryptLevel =
                res.data.data.encryptLevel != ""
                  ? res.data.data.encryptLevel
                  : 5;
              this.step.clientNotDownLoad = res.data.data.meetingDatum
                .clientNotDownLoad
                ? true
                : false;
              this.step.isStatus = false;
              if (res.data.data.meetingDatum.accessLimit == 2) {
                this.perOption = "指定人员";
              }
              // 查看人员
              this.viewUserData = [];
              // 修改人员
              this.modifyUserData = [];
              let datumAllowOpt = JSON.parse(sessionStorage.getItem('emums')).datumAllowOpt;
             
              this.topicUserList.map((list) => {
                res.data.data.accessLimitList.map((item)=>{
                  // 是否有查看人员
                  if (item.userId == list.userId && item.allowOpt & datumAllowOpt.view.value) {
                    this.viewUserData.push({
                      id: list.userId,
                      nickname: list.nickName,
                    });
                  }
                  // 是否有修改人员
                  if (item.userId == list.userId && item.allowOpt & datumAllowOpt.modify.value) {
                    this.modifyUserData.push({
                      id: list.userId,
                      nickname: list.nickName,
                    });
                  }
                })
              });
            }
            this.pageTitle = "编辑文件";
            this.encryptLevelList.map((item)=>{
              if (!item.isDisabled && res.data.data.meetingDatum.datum.fTitle.indexOf(item.optionName) != -1) {
                this.isLevelDisabled = true;
              }
            })
          });
      } else {
        this.pageTitle = "添加文件";
        //获得资料编号最大排序
        this.getMaxSort();
        this.step.isStatus = true;
        this.viewUserData = [];
        this.modifyUserData = [];
      }
    } /**切换议题**/,
    switchTopicAndDatum(topicId) {
      //给议题赋值
      this.step.meetingTopicId = topicId;
      
      this.topicList.map((item)=>{
        if (item.pkid == topicId) {
          this.folderName = item.title;
          this.folderId = 0;
        }
      })
      
      this.getTopicUserTotal(this.step.meetingTopicId);
      this.getTopicUser(this.getUsersByDept);
    },
    getMaxSort() {
      if (this.step.meetingDatumId == null || this.step.meetingDatumId == "") {
        //获取排序最大值
        this.$misc.getMaxSort(
          this,
          "/meetingDatum/findMeetingDatumMaxSort",
          { topicId: this.step.meetingTopicId },
          (res) => {
            this.step.sort = res;
          }
        );
      }
    },

    // 切换议题时清空会议资料
    getTopicUserTotal(topicId) {
      this.filesObj = {};
      this.postfiles = {};
      this.step.waitUploadFiles = [];

      this.step.waitUploadFiles = this.postfiles["key" + topicId]
        ? this.postfiles["key" + topicId]
        : [];
        if (this.$refs.uploadFile) {
          this.$refs.uploadFile.loadfiles(
            this.filesObj["key" + topicId] ? this.filesObj["key" + topicId] : []
          );
        }
      // console.log(this.filesObj['key'+topicId]?this.filesObj['key'+topicId]:[],333333)
    },

    getEncryptLevelSwitch() {
      // 密级开关
      let tenantId = localStorage.getItem("tenantId");
      var param={}
      param.businessConfigList=[{
        businessId: tenantId,
        configNos: [
          this.$store.state.configNos.tenantonfigNos
            .enable_meeting_secret_level,
        ],
      }]
      this.$app
        .post("/config", param)
        .then((res) => {
          var businessConfigList=res.data.data.businessConfigList 
          if (res.data.code == 0 && businessConfigList.length > 0) {
            businessConfigList.map((item) => {
              switch (item.configNo) {
                // 密级是否开启
                case this.$store.state.configNos.tenantonfigNos
                  .enable_meeting_secret_level:
                  this.isEncrypt = item.configValue == 1;
                  break;
                default:
                  break;
              }
            });
          }
        });
    },

  },
  created() {

    this.encryptLevelList=JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelList))
    

    this.isAddFolder = false;
    // 是否添加文件夹
    if (this.$route.query.type == "addFolder") {
      this.isAddFolder = true;
    }

   
  },
  mounted() {
    this.folderName = this.$route.query.folderName;
    var ua = navigator.userAgent.toLocaleLowerCase();
    if (ua.match(/msie/) != null || ua.match(/trident/) != null) {
      $("input.ivu-select-input").focus(),
        setTimeout(() => {
          $("input.ivu-select-input").blur();
          $(".ivu-select-dropdown").hide();
          $(".ivu-icon-arrow-down-b").eq(2).click();
        }, 200);
    }
    this.step.meetingId = this.$route.query.meetingID;
    this.step.meetingTopicId = this.$route.query.topicID;
    this.step.meetingDatumId = this.$route.query.meetingDatumId;
    this.folderId = this.$route.query.folderId;


    this.$app
    .post("/meeting/meetingList", { roomNo: this.getMeetingRoomNo })
    .then((res) => {
      if (res.data.code == 0) {
        this.meetingList = res.data.data;
        //初始化数据
        this.switchMeeting(this.step.meetingId, () => {
          this.getTopicUserTotal(this.step.meetingTopicId);
        },true);
        this.getConfigList(this.step.meetingId);

      }
    });

  },
};
</script>

<style lang="less" scoped>
  /deep/.ivu-form-item-error{
    .folderAddStyle{
      .ivu-select-selection{
        border: 1px solid #dddee1;
      }
      .ivu-select-visible{
        .ivu-select-selection{
          border-color: #57a3f3;
          box-shadow: 0 0 0 2px rgba(45, 140, 240, .2);
        }
      }
      .ivu-select-arrow{
        color: #80848f;
      }
    }
  }
</style>
