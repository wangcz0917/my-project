<style lang="less" scoped>
/*     .filesAddEdit /deep/ .ivu-select-selection{
            background: #fff;
        }
     */
.selPeopleBox {
  border: 1px solid #dddee1;

  max-height: 275px;
}

.addFileBtn{
  // margin-left: 20px;
}
.filesAddEdit{
  height: 100%;
  overflow: auto;
  padding-right: 5px;

  .filesBox{
    position: relative;
    padding-bottom: 20px;
    min-height: 100%;
  }
}

.folderTreeBox{
  margin-top: 10px;
  border: 1px solid #dbdddf;
  border-top-left-radius: 3px;

  /deep/.ivu-card-head{
    height: 60px;
  }

  .folderTree{
    border-radius: 3px 0 3px 3px;
  }
}
.fileLoading{
  /deep/.ivu-spin-text{
    font-size: 20px;
  }
}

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
<style lang="less">
.nav-files {
  .ivu-table-body {
    td {
      cursor: move !important;
    }
  }
}
</style>

<template>
  <div class="step-div nav-files">
    <div class="filesList" v-show="isList">
      <Row type="flex" justify="center" class="advanced-router h100"> 
        <Spin fix v-if="fileLoadingStatus" class="fileLoading">加载中...</Spin>

        <Col span="5" class="folderTreeBox">
          <FolderTree
            class="folderTree"
            ref="folderTreeRef"
            :meetingID="meetingId"
            :topicID="files.meetingTopicId"
            @getFileist="mockTableData"
            :titleWidth="182"
            :height="470"
            :isWizardFlag="true"
            @addFile="addDatum"
            :topicList="selectTopics"
            @operateTopic="operateTopic">

            <template v-slot:header>
              <label style="color: #666;">所属会议：</label>
              <span> {{ detailInfoData.meetingName }} </span>
            </template>

          </FolderTree>
        </Col>
        <Col span="19" style="">
          <div class="step-header-con" style="padding-left: 10px;">
            <Button style="margin-right: 10px;" type="warning" icon="plus" @click="addDatum(1)">导入文件夹</Button>
                <Button type="primary" icon="plus" @click="addDatum(2)">导入文件</Button>
            <!--<h2>会议资料</h2>-->
            <!--搜索-->
            <Input
              v-model.trim="filesSearch"
              placeholder="请输入文件名称查询"
              style="width: 200px"
              @on-change="mockTableData"
              clearable
            />
            
          </div>
          <div class="wizardMain" style="padding-left: 10px;">
            <DragableTable
              v-model="data"
              :columns-list="tableColumns"
              @on-end="handleOnend"
              @on-selection-change="changeChose"
            ></DragableTable>

            <!--底部功能栏-->
            <Row class="mainFooter" type="flex" align="middle" justify="center">
              <Col span="7">
                <Row type="flex" justify="start" class="mainFooterL">
                  <Poptip
                    confirm
                    placement="top-start"
                    title="是否删除所选文件？"
                    @on-ok="del"
                    @on-cancel="cancel"
                  >
                    <Button type="error" icon="trash-a">删除</Button>
                  </Poptip>
                </Row>
              </Col>
              <Col span="10">
                <Row type="flex" justify="center" class="mainFooterC">
                  <!-- 文字描述 -->
                </Row>
              </Col>
              <Col span="7">
                <Row type="flex" justify="end" class="mainFooterR"> </Row>
              </Col>
            </Row>
            <!--删除提示框-->
            <Modal :mask-closable="false" v-model.trim="modal2" width="360">
              <p slot="header" style="color: #f60; text-align: center">
                <Icon type="information-circled"></Icon>
                <span>确认删除</span>
              </p>
              <div style="text-align: center">
                <p>删除后文件将无法恢复</p>
              </div>
              <div slot="footer">
                <Button
                  type="primary"
                  size="large"
                  :loading="modal_loading"
                  @click="del"
                  >删除</Button
                >
              </div>
            </Modal>
          </div>
        </Col>
      </Row>
      <div class="wizardBottom">
        <Button @click="handleSubmit('prev')" type="primary">上一步</Button>
        <Button
          @click="handleSubmit('next')"
          style="float: right"
          type="primary"
          >下一步</Button
        >
      </div>
    </div>
    <div class="filesAddEdit" v-if="!isList">
      <div class="filesBox">
        <div
          style="
            height: 1px;
            width: 100%;
            border-top: 1px solid #dbdddf;
            margin-bottom: 14px;
          "
        ></div>
        <Form
          class="files-form"
          ref="files"
          :model="files"
          :rules="filesRules"
          :label-width="100"
        >
          <FormItem label="会议议题：" prop="meetingTopicId">
            <template v-for="item in selectTopics">
              <span :key="item.value" v-if="item.value == files.meetingTopicId">
                {{ item.label }}
              </span>
            </template>
            <!-- <Select
              :disabled="isEditFile"
              v-model.trim="files.meetingTopicId"
              placeholder="请选择议题"
              @on-change="switchTopicAndDatum"
            >
              <Option
                v-for="item in selectTopics"
                :value="item.value"
                :key="item.value"
                >{{ item.label }}</Option
              >
            </Select> -->
          </FormItem>
          <FormItem label="文件夹：">
            {{ folderName }}
          </FormItem>
          <FormItem label="选择文件：" prop="waitUploadFiles" v-if="addShowFile">
            <FolderAdd ref="folderAdd" class="folderAddStyle" :encryptLevelList="encryptLevelList" @currentChange="currentChange"></FolderAdd>
          </FormItem>
          <template v-else>
            <FormItem
              label="选择文件："
              :key="list.meetingTopicId"
              v-for="list in files.topicFiles"
              v-show="files.meetingTopicId == list.meetingTopicId || addShowFile"
            >
              <upload-files
                name="资料"
                ref="upload"
                :extraData="{ meetingId: files.meetingId }"
                :multiple="multiple"
                @onRemove="editRemobeFile"
                @onSuccess="uploadBack"
                @beforeUpload="handleUpload"
                :editData="editData"
                :max-size="100000"
                :fileHeight="100"
                :initial="true"
                :defaultList="defaultList"
                @changeFileLevel="changeFileLevel"
                :encryptLevelList="encryptLevelList"
                :isShowFileList="!files.meetingDatumId"
              ></upload-files>
            </FormItem>
          </template>
          
          <FormItem label="资料密级：" v-if="$misc.getSecrecySystem() && files.meetingDatumId">
            <RadioGroup v-model.trim="files.encryptLevel">
              <Radio 
                v-for="item,index in encryptLevelList" 
                :key="index" 
                :disabled="item.isDisabled || isLevelDisabled" 
                :label="item.optionValue">
                {{ item.optionName }}
              </Radio>
            </RadioGroup>
          </FormItem>
          <FormItem label="禁止下载：" v-if="fileControlOpen == 1">
            <i-switch v-model.trim="files.clientNotDownLoad" >
            <span slot="1">是</span>
            <span slot="0">否</span>
            </i-switch>
            <span style="color:#999 ;">（该功能仅限平板设备使用）</span>
          </FormItem>
          <FormItem label="文件介绍：">
              <Input
                  v-model.trim="files.datumMemo"
                  type="textarea"
                  :autosize="{minRows: 4,maxRows: 5}"
                  placeholder="请输入介绍"
              />
          </FormItem>
          <FormItem label="选择人员：" v-if="isSecretLevelt">
            <RadioGroup v-model="perOption">
              <Radio label="全部人员"></Radio>
              <Radio label="指定人员"></Radio>
            </RadioGroup>

          </FormItem>
          <div v-if="perOption == '指定人员'" style="margin-top: 10px">
            <FormItem label="查看用户：" v-if="topicUserIds.length > 0">
              <userSeletModal
                @multiple-end="saveViewUserIds"
                componentType="multiple"
                :modelUserData="modelUserData"
                @getUserData="getUsersByDept"
                :selectDelUser="viewUserData"
                :isdelUser="true"
                @handleClose2="handleClose2"
                modalId="viewUser">
              </userSeletModal>
            </FormItem>
            <FormItem v-else>
              <Row>
                <Col span="4">
                  暂无用户
                </Col>
              </Row>
            </FormItem>
            <FormItem label="修改用户：" v-if="topicUserIds.length > 0">
              <userSeletModal
                @multiple-end="saveModifyUserIds"
                componentType="multiple"
                :modelUserData="modelUserData1"
                @getUserData="getUsersByDept"
                :selectDelUser="modifyUserData"
                :isdelUser="true"
                @handleClose2="handleClose1"
                modalId="editUser">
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
        
        </Form>
        <div class="wizardBottom" style="height: 33px">
          <Button @click="backList()" type="primary">返回</Button>
          <Button
            @click="uploadDatum()"
            style="float: right"
            :loading="modal_loading"
            type="primary"
            >保存</Button
          >
        </div>
      </div>
    </div>
    <!-- 重新处理文件 -->
    <Modal
      :mask-closable="false"
      width="400"
      v-model.trim="processMethodModal"
      title="重新处理"
    >
      <div class="reprocessBox">
        <Form>
          <FormItem label="文件密码：">
            <div style="display: flex;align-items: center;">
              <Input
                type="password"
                v-model="retryData.password"
                placeholder="请输入文档密码"
              />
              <Checkbox v-model="retryData.checked" style="flex-shrink: 0; margin-left: 10px;"
                >清除密码</Checkbox
              >
            </div>
          </FormItem>
          <FormItem label="红头文件：">
            <Radio-group v-model="hasRedHeaderFile">
              <Radio :label="1" :disabled="isDisabled">处理</Radio>
              <Radio :label="0" :disabled="isDisabled">不处理</Radio>
            </Radio-group>
          </FormItem>
          <!-- <FormItem label="处理方式：">
            <CheckboxGroup v-model.trim="processMethod">
              <Checkbox v-for="item,index in processMethodList" :key="index" :label="item.type">{{ item.name }}</Checkbox>
            </CheckboxGroup>
          </FormItem> -->
        </Form>
      </div>
      <div slot="footer">
        <Button size="large" @click="processMethodModal = false">取消</Button>
        <Button type="primary" size="large" @click="endProcessMethod">保存</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
import UploadFiles from "@/components/upload-files/upload-files";
//验证文件
const validateMeetingTopicId = (rule, value, callback) => {
  if (value == null || value == "") {
    callback(new Error("请选择议题"));
  } else {
    callback();
  }
};
import DragableTable from "@/components/dragable-table/dragable-table";
// 人员选择弹框
import userSeletModal from "@/components/userSelet-modal/userSeletModal";
// 添加文件夹、文件
import FolderAdd from "../../wzhmeeting/component/folderadd/folderadd";

import FolderTree from "../../wzhmeeting/component/foldertree/foldertree";

export default {
  components: {
    DragableTable,
    UploadFiles,
    userSeletModal,
    FolderAdd,
    FolderTree,
  },
  props: ["stepNum"],
  data() {
    return {
      folderName:"",
      newDataFileList:[],
      encryptLevelList:[],
      accessLimit:1,      // 1 全部人员  2 特定用户
      isEditFile:false,   // 是否编辑议题
      topicUserIds: [],
      fileLoadingStatus: false,
      multiple: true, //是否上传多个文件 默认true
      filesSearch: "",
      searchTopicId: "",
      addShowFile: false,
      datumFromTitle: "添加资料",
      perOption: "全部人员",
      modal2: false,
      isClose: true,
      modal_loading: false,
      data: new Array(),
      tableData1: new Array(),
      delDatumIds: new Array(),
      selectTopics: new Array(),
      fileExts: ["doc", "docx", "ppt", "pptx", "xls", "xlsx", "pdf"],
      editData: {}, // 编辑时的数据
      defaultList: [], //会显的数据
      tableColumns: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: " ",
          key: "bcon",
          width: 65,
          sortable: false,
          render: (h, params) => {
            const row = params.row;
            let bicon = row.icon;
            let src = "src/images/tempdefault.png";
            if (bicon != "") {
              src = this.userImgUrl + bicon;
            }
            return h("img", {
              attrs: {
                src: src,
              },
              style: {
                height: "30px",
              },
            });
          },
        },
        {
          title: "标题",
          key: "title",
          minWidth: 245,
          /*sortable: true*/
        },
        {
          title: "文件后缀",
          width: 120,
          key: "fileExt",
        },
        {
          title: "文件大小",
          width: 120,
          key: "fileSize",
        },
        {
          title: "处理状态",
          key: "processStatus",
          sortable: false,
          width: 150,
          render: (h, params) => {
            const row = params.row;
            let color = "";
            let text = "";
            switch (row.processStatus) {
              case 1:
                color = "#19be6b";
                text = "已处理";
                break;
              case 2:
                color = "#ff9900";
                text = "携带密码";
                break;
              case 3:
                color = "#ed4014";
                text = "密码错误";
                break;
              case 7:
                color = "#ff9900";
                text = "处理中";
                // 判断百分比数据有效
                if (row.progress && row.progress > 0) {
                  // 则显示百分比数据
                  text = row.progress + "%";
                }
                break;
              case 8:
                color = "#19be6b";
                text = "已处理";
                break;
              case 9:
                color = "#ed4014";
                text = "处理失败";
                break;
              case 10:
                color = "#ed4014";
                text = "文件破损";
                break;

              default:
                color = "#808695";
                text = "已处理";
                break;
            }
            return h(
              "Tag",
              {
                props: {
                  type: "border",
                  color: color,
                },
                style: {
                  cursor: "default",
                  minWidth: "54px",
                  textAlign: "center",
                },
              },
              text
            );
          },
        },
        {
          title: "查看范围",
          key: "accessLimit",
          sortable: false,
          width: 150,
          render: (h, params) => {
            const row = params.row;
            let color = "";
            let text = "";
            switch (row.accessLimit) {
              case 1:
                color = "#19be6b";
                text = "全部用户";
                break;
              case 2:
                color = "#ed4014";
                text = "特定用户";
                break;
              case 3:
                color = "#ff9900";
                text = "个人文件";
                break;
            }
            return h(
              "Tag",
              {
                props: {
                  type: "border",
                  color: color,
                },
                style: {
                  cursor: "default",
                  minWidth: "54px",
                  textAlign: "center",
                },
              },
              text
            );
          },
        },
        {
          title: "创建者",
          width: 110,
          key: "creatorName",
        },
        {
          title: "操作",
          key: "action",
          width: 280,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            //切图状态
            let cropStatus = params.row.processStatus;
            //是否切图失败
            let cropStatusSuccess = [2, 3, 9].indexOf(cropStatus) === -1;

            return h("div", [
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改文件",
              //       placement: "top",
              //     },
              //   },
              //   [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "edit",
                      size: "small",
                      // shape: "circle",
                      disabled: false
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.addShowFile = false;
                        this.defaultList = []
                        this.datumFromTitle = "编辑资料";
                        this.files.meetingDatumId = params.row.pkid;
                        this.isOneLode = true;
                        this.isEditFile = true;
                        this.accessLimit = params.row.accessLimit;
                        this.viewUserData = [];
                        this.modifyUserData = [];
                        this.editDatum();
                      },
                    },
                  },'修改'),
              //   ]
              // ),

              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "重新处理",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "warning",
                      icon: "refresh",
                      size: "small",
                      disabled: !(cropStatus == 8 || cropStatus == 9 || cropStatus == 2 || cropStatus == 3),
                    },
                    style: {
                      margin: "0 2px",
                      display: 'inline-block'
                    },
                    on: {
                      click: () => {
                        this.retryData =  {
                          password: null,
                          checked: false,
                        }
                        this.processMethod = [];
                        this.processMethodList.map((item)=>{
                          this.processMethod.push(item.type & params.row.processMethod)
                        })
                        this.processMethodData = params.row;
                        this.hasRedHeaderFile = this.processMethodData.hasRedHeaderFile? 1: 0;
                        this.processMethodModal = true;
                        // this.openPasswordModal(params.row);
                      },
                    },
                  },'重新处理'),
                ]
              ),
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: params.row.hasRedHeaderFile && params.row.fileExt.toLowerCase() === "pdf" ? "已处理红头文件" : params.row.fileExt.toLowerCase() !== "pdf" ? "不用处理红头文件" : "处理红头文件",
              //       placement: "top",
              //     },
              //   },
              //   [
              //     h("Button", {
              //       props: {
              //         type: "error",
              //         icon: "loop",
              //         size: "small",
              //         // shape: "circle",
              //         disabled: (params.row.cropStatus !== 8 || (params.row.hasRedHeaderFile !== "" && params.row.hasRedHeaderFile) || params.row.fileExt.toLowerCase() !== "pdf")?true:false,
              //       },
              //       style: {
              //         margin: "0 2px",
              //         display: 'inline-block'
              //         // display: params.row.cropStatus !== 8 || (params.row.hasRedHeaderFile !== "" && params.row.hasRedHeaderFile) || params.row.fileExt !== "pdf" ? "none" : "inline-block",
              //       },
              //       on: {
              //         click: () => {
              //           // 设置为处理红头文件
              //           params.row.hasRedHeaderFile = true;
              //           // 重新处理
              //           this.openPasswordModal(params.row);
              //         },
              //       },
              //     },'红头文件'),
              //   ]
              // ),

              /*h(
                "Tooltip",
                {
                  props: {
                    content: "删除文件",
                    placement: "top"
                  }
                },
                [
                  h("Button", {
                    props: {
                      type: "error",
                      icon: "trash-a",
                      size: "small",
                      shape: "circle"
                    },
                    style: {
                      margin: "0 2px"
                    },
                    on: {
                      click: () => {
                        this.delDatumIds.push(params.row.pkid.toString());
                        this.modal2 = true;
                      }
                    }
                  })
                ]
              )*/
            ]);
          },
        },
      ],
      files: {
        meetingDatumId: "", //文件编号
        meetingId: "", //会议编号
        meetingTopicId: "", //会议议题编号
        datumMemo: "", //文件描述
        datumInfos: new Array(), //文件信息数组
        waitUploadFiles: new Array(), //文件数组
        isStatus: false, //文件资料新增还是编辑
        uploadFileUUID: "",
        datumID: "", //资料编号
        accessLimit: 1,
        encryptLevel: 5,
        sort: 1,
        topicFiles: [
          { meetingTopicId: "", isEditRemoveFile: false, waitUploadFiles: [] },
        ],
        clientNotDownLoad:false, //禁止下载
      },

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
      isList: true, // 是否是列表页面
      isSecretLevelt: false, //文件是否加密
      indeterminate: false,
      peopleData: [], // 人员数据
      // updateCode
      checkAll: false, // 是否全选
      chooseNotPeople: false, // 是否反选
      fileControlOpen:-1, //禁止下载的开关
	  
	  modelUserData: [],       // 部门下的人员 
    modelUserData1: [],       // 部门下的人员 
      isOneLode: true,         // 第一次加载部门数据
      viewUserData:[],        // 已选查看人员
      modifyUserData:[],        // 已选修改人员
      pageNo:1,
      pageSize:200,

      processMethodModal:false,         // 文件处理方式弹框
      processMethodList:[],             // 文件处理方式
      processMethod:[],                 // 文件已选处理方式
      processMethodData:{},             // 重新处理时点击的文件数据
      selectProcessMethod:"",           // 传给后端处理方式
      retryData: {
        password: null,
        checked: false
      },
      catalogueId: 0,
      hasRedHeaderFile:0,
      detailInfoData:{},              // 会议详情数据
      accessLimitList:[],             // 已选的查看和修改资料人员
      filesList:[],                   // 文件列表,用作对比文件资料的密级
      isLevelDisabled:false,          // 是否禁选资料密级
    };

  },
  methods: {
    // 操作议题
    operateTopic(data){
      // 删除议题
      if (data.operateTopic == "removeTopic") {
        this.$app
          .post("/meeting-appoint/topic-del", { topicIds: [data.pkid] })
          .then((res) => {
            
            this.$store.commit("changeShowLoading", {
              status: false,
              text: "",
            });

            if (res.data.code == 0) {
              //重新加载列表
              this.getTopicList();
              this.$Message.success("删除成功");
            } else {
              this.$Message.error(res.data.msg);
            }
          });
      } else{
        // 获取议题数据
        this.$app
          .post("/meeting-appoint/topic-info/"+data.pkid, {  })
          .then((res) => {
            if (res.data.code == 0) {
              let topicData = res.data.data;
              let step = {
                title: data.title,
                keySpeaker: topicData.keySpeaker,
                columnPeople: topicData.columnPeople,
                content: topicData.content,
                status: topicData.status,
                meetingId: topicData.meetingId,
                pkid: data.pkid,
              }
              // 修改议题名称
              this.$app
                .post("/meeting-appoint/topic-save", step)
                .then((res) => {
                  this.$refs.folderTreeRef.saveLoading = false;
                  if (res.data.code == 0) {
                    //重新加载列表
                    this.getTopicList();
                    this.$Message.success("保存成功");
                  } else {
                    this.$Message.error(res.data.msg);
                  }
                });
            } else {
              this.$Message.error(res.data.msg);
            }
          });
      }
    },
    // 点击选择文件
    currentChange(){
      this.newDataFileList = this.$refs.folderAdd.submitFolder();
      this.$refs.files.validateField('waitUploadFiles');
    },
    //验证文件
    validateDatums (rule, value, callback) {
      if (this.addShowFile) {
        if(this.newDataFileList && this.newDataFileList.maxFileFlag){
          callback(new Error("文件数量不可超过"+ this.$refs.folderAdd.maxFileNum +"个"));
        }
        else if (!this.newDataFileList.files || this.newDataFileList.files.length <= 0) {
          callback(new Error("请选择文件"));
        } else{
          callback();
        }
      } else{
        if (value.length == 0 && rule.required) {
          callback(new Error("请选择文件"));
        } else {
          callback();
        }
      }
    },
    // 保存文件处理方式 
    endProcessMethod(){
      this.selectProcessMethod = 0;
      this.processMethod.map((item)=>{
        this.selectProcessMethod += Number(item);
      })
      this.processMethodData.password = this.retryData.password;
      this.processMethodData.checked = this.retryData.checked;
      this.processMethodData.hasRedHeaderFile = this.hasRedHeaderFile == 1;
      
      if (!this.selectProcessMethod) {
        this.$Message.error("请选择处理方式");
        return
      }
      this.retrySlicing(this.processMethodData.pkid,this.processMethodData.password,this.processMethodData.hasRedHeaderFile);
      this.processMethodModal = false;
    },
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
        this.modelUserData1 = [];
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
    //
    handleClose2(id){
      this.viewUserData=this.viewUserData.filter((item) =>item.id!=id);
      this.$Message.success("删除成功");
    },
    saveViewUserIds(users, userData) {
      this.viewUserData = userData;
      this.$Message.success("人员已更新");
    },
    handleClose1(id){
      this.modifyUserData=this.modifyUserData.filter((item) =>item.id!=id);
      this.$Message.success("删除成功");
    },
    saveModifyUserIds(users, userData) {
      this.modifyUserData = userData;
      this.$Message.success("人员已更新");
    },
    
    handleOnend(e) {
      //console.log("on-end", e);
      this.$app
        .post("/meetingDatum/updateSort", {
          datumArr: e.value,
          //pageNo:this.currentPage
          pageNo: 1,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          }
        });
    },
    handleSubmit(num) {
      //跳转到指定位置
      let stepTemp = this.$store.state.app.wizardStepNumTemp;
      if (stepTemp > this.stepNum) {
        //事件监听到父级执行
        this.$emit("submitFun", stepTemp);
      } else {
        //事件监听到父级执行
        this.$emit("submitFun", num);
      }
    },
    mockTableData(isInitFolder) {
      if (this.$refs.folderTreeRef.folderName) {
        this.folderName = this.$refs.folderTreeRef.folderName;
      }
      if (this.$refs.folderTreeRef.topicId) {
        this.searchTopicId = this.$refs.folderTreeRef.topicId;
      }
      this.files.meetingTopicId = this.searchTopicId
        ? this.searchTopicId
        : this.selectTopics[0].value;
      this.fileLoadingStatus = true;

      try {
        if (isInitFolder == "-1") {
          this.selectTopics.map((item)=>{
            if (item.value == this.searchTopicId) {
              this.$refs.folderTreeRef.initFolder(item.label,item.value);
            }
          })
          this.folderName = this.$refs.folderTreeRef.folderName;
          return;
        }
      } catch (error) {
        
      }
      setTimeout(() => {
        
        this.catalogueId = this.$refs.folderTreeRef.folderId;
        if (this.$refs.folderTreeRef.currentTopicId) {
          this.searchTopicId = this.$refs.folderTreeRef.currentTopicId;
        }
        // 选择的时议题id时catalogueId重置为0，防止查询不到此议题下文件夹的资料
        let catalogueId = JSON.parse(JSON.stringify(this.catalogueId));
        
        if (catalogueId == 0) {
          catalogueId = "00000000000000000000000000000000";
        }
        this.selectTopics.map((item)=>{
          if (item.value == this.catalogueId) {
            this.catalogueId = 0;
            catalogueId = "00000000000000000000000000000000";
            this.searchTopicId = item.value;
          }
        })


        this.$app
          .post("/meeting-appoint/datum-list", {
            // meetingID: this.meetingId,
            topicId: this.searchTopicId,
            datumTitle: this.filesSearch,
            catalogueId: catalogueId,
          })
          .then((res) => {
            if (res.data.code == 0) {
              // 赋值百分比数据
              this.data = res.data.data.map((data) => {
                data.create=data.creatorName
                data.progress = data.processStatus == 7 ? 0 : 100;
                data._disabled = data.processStatus == 7 ? true : false;
                return data;
              });
              this.$emit("windowSize");
              
            } else {
              this.$Message.error(res.data.msg);
            }
            this.fileLoadingStatus = false;
            // this.$store.commit("changeShowLoading", { status: false, text: "正在加载中" });
          });
        //console.log(this.files.topicFiles);
      });
      
    },
    //删除提示
    del() {
      if (this.delDatumIds.length == 0) {
        this.$Message.warning("请选择需要删除项!");
        return;
      }
      this.$app
        .post("/meeting-appoint/datum-del", { meetingDatumIds: this.delDatumIds })
        .then((res) => {
          this.modal_loading = false;
          this.modal2 = false;

          if (res.data.code == 0) {
            //重新加载列表
            this.mockTableData();
            this.$Message.success("删除成功");
            this.delDatumIds = new Array();
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    //删除取消
    cancel() {
      //this.$Message.info('取消操作');
    },
    //添加
    addDatum(type) {
      this.isLevelDisabled = false;
      this.isEditFile = false;
      this.addShowFile = true
      // 文件上传
      if (type == 2) {
        this.addShowFile = false;
      }

      if (type && type.id) {
        this.folderName = type.title;
        this.catalogueId = type.id;
        this.addShowFile = false;
      }
      
      //添加时清空回显
      this.defaultList = []
      // 添加时先绑定议题id，防止切换议题返回时再次添加报错
      this.files.meetingTopicId = this.searchTopicId
        ? this.searchTopicId
        : this.selectTopics[0].value;

      //获取资料最大排序
      this.getMaxSort(this.files.meetingTopicId);
      this.viewUserData = [];
      this.modifyUserData = [];
      this.isList = false;
      this.filesList = [];
      this.files.waitUploadFiles = new Array();
      this.files.datumInfos = new Array();
      this.files.datumMemo = "";
      this.files.meetingDatumId = "";
      this.files.datumID = "";
      this.files.isStatus = true;
      this.files.encryptLevel = 5;
      this.datumFromTitle = "添加资料";
      this.perOption = "全部人员";
      this.editData = {};
      let topicId = this.searchTopicId
        ? this.searchTopicId
        : this.selectTopics[0].value;
      this.files.topicFiles = [
        {
          meetingTopicId: topicId,
          isEditRemoveFile: false,
          waitUploadFiles: [],
        },
      ];

      // 获取这个议题下所有的人员
      this.getTopicUserTotal(this.files.meetingTopicId);
    },
    editDatum() {
      this.$app
        .post("/meeting-appoint/datum-info/"+this.files.meetingDatumId, {})
        .then((res) => {
          if (res.data.code == 0) {
            this.files.datumMemo = res.data.data.datumMemo;
            this.files.meetingTopicId = res.data.data.meetingTopicId;
            this.files.topicFiles = [
              {
                meetingTopicId: res.data.data.meetingTopicId,
                isEditRemoveFile: false,
                waitUploadFiles: [
                  {
                    name: res.data.data.datumName,
                    src: res.data.data.datumUrl,
                  },
                ],
              },
            ];
            this.files.meetingDatumId = res.data.data.meetingDatumId;
            this.files.datumID = res.data.data.datumId;
            this.files.encryptLevel = res.data.data.encryptLevel;
            this.accessLimitList = res.data.data.accessLimitList;
            //将数组文件清空
            this.filesList = [];
            this.files.waitUploadFiles = new Array();
            this.files.waitUploadFiles = [
              {
                name: res.data.data.datumName,
                keyID: -1,
              },
            ];
            this.editData = {
              name: res.data.data.datumName,
              src: res.data.data.datumUrl,
            };
            this.defaultList.push(this.editData)
            //console.log("this.editData:", this.editData);
            this.files.datumInfos = new Array();

            this.filesRules.waitUploadFiles[0].required = false;

            this.files.isStatus = false;
            
            // 获取这个议题下所有的人员
            this.getTopicUserTotal(this.files.meetingTopicId);
            this.isLevelDisabled = false;
            this.encryptLevelList.map((item)=>{
              if (!item.isDisabled && res.data.data.datumName.indexOf(item.optionName) != -1) {
                this.isLevelDisabled = true;
              }
            })
          } else {
            this.$Message.error(res.data.msg);
          }
        });
        //显示编辑列表
        this.isList = false;
    },
    //提交
    uploadDatum() {
      if (this.addShowFile) {
        this.newDataFileList = this.$refs.folderAdd.submitFolder();
      }
      this.$refs["files"].validate((valid) => {
        if (valid) {
          if (
            this.files.meetingDatumId != null &&
            this.files.meetingDatumId != ""
            // this.files.waitUploadFiles.length > 1
          ) {
            // this.files.topicFiles.forEach(item => {
            //   if (item.waitUploadFiles.length > 1) {
            //
            //     return;
            //   }
            // });
            let flag = false;
            this.files.topicFiles.some((item) => {
              if (item.waitUploadFiles.length > 1) {
                flag = true;
              }
            });
            if (flag) {
              this.$Message.error("修改时不允许上传多个文件");
              return;
            }
          }
          // if (
          //   this.isSecretLevelt &&
          //   this.perOption == "指定人员" &&
          //   this.isCheckedTopicUser.length == 0
          // ) {
          //   this.$Message.error("请选择指定人员");
          //   return;
          // }
          // if (this.files.waitUploadFiles.length == 0) {
          //   this.$Message.error("请选择文件");
          //   return;
          // }
          let isNull = [];
          this.files.topicFiles.forEach((item) => {
            //console.log(item)
            if (item.waitUploadFiles.length == 0) {
              isNull.push(1);
            }
          });
          //console.log("isNull:", isNull);
          if (isNull.length == this.files.topicFiles.length && !this.addShowFile) {
            this.$Message.error("请选择文件");
            return;
          }
          this.saveFiles();
        }
      });
    },
    uploadBack(res) {
      /*if (res.code == 1) {
                    this.$Message.error(res.msg);
                } else {
                    this.files.datumInfos.push(res.data);
                }*/
    },
    handleUpload(file, files) {
      // 选择文件后 这里判断文件类型 保存文件 自定义一个keyid 值 方便后面删除操作
      if (this.multiple) {
        let keyID = Math.random().toString().substr(2);
        file["keyID"] = keyID;
        this.files.topicFiles.forEach((item) => {
          //console.log(this.files.meetingTopicId, item.meetingTopicId);
          if (this.files.meetingTopicId == item.meetingTopicId) {
            item.waitUploadFiles.push(file);
          }
        });
      } else {
        this.files.waitUploadFiles = [];
        this.files.waitUploadFiles.push(file);
      }
      this.filesList = files;
      return false;
    },
    // 文件密级修改
    changeFileLevel(files){
      this.filesList = files;
    },
    editRemobeFile(i) {
      //console.log(this.files);
      this.files.topicFiles.forEach((item) => {
        //当前议题下的文件列表
        item.meetingTopicId == this.files.meetingTopicId &&
          item.waitUploadFiles.splice(i, 1);
      });
    },

    changeChose(data) {
      this.delDatumIds = [];
      for (let i of data) {
        this.delDatumIds.push(i.pkid);
      }
    },
    //提交
    saveFiles() {
      this.$store.commit("changeShowLoading", { status: true, text: "" });

      let newTopicFiles = [];
      this.files.topicFiles.some((item) => {
        if (this.addShowFile || item.waitUploadFiles.length > 0) {
          newTopicFiles.push(item);
        }
      });
      //console.log("this.files.topicFiles---------/-------------",newTopicFiles);
      for (let i = 0; i < newTopicFiles.length; i++) {
        let formData = new FormData();
        // //console.log(newTopicFiles[i].waitUploadFiles)
        if (this.addShowFile) {
          for (let j = 0; j < this.newDataFileList.files.length; j++) {
            formData.append("files", this.newDataFileList.files[j]); //上传附件文件
          }
        } else{
          for (let j = 0; j < newTopicFiles[i].waitUploadFiles.length; j++) {
            if(this.files.meetingDatumId){
              formData.append("files", newTopicFiles[i].waitUploadFiles[j]); 
            } else{
              const originalFile = newTopicFiles[i].waitUploadFiles[j];
              let modifiedFile = originalFile;
              
              // 在 filesObj[key] 中查找匹配项
              const matchedItem = this.filesList.find(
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
        }
        formData.append("meetingId", this.meetingId);
        formData.append("topicId", newTopicFiles[i].meetingTopicId);
        formData.append("datumId", this.files.meetingDatumId);
        formData.append("datumMemo", this.files.datumMemo);
        formData.append("isEditRemoveFile", newTopicFiles[i].isEditRemoveFile);
        formData.append("isStatus", this.files.isStatus);
        formData.append("datumID", this.files.datumID);
        formData.append("sort", this.files.sort);
        if (this.files.meetingDatumId) {
          formData.append("encryptLevel", this.files.encryptLevel);
        }
        formData.append('clientNotDownLoad', this.files.clientNotDownLoad);
        // 当文件上传到议题下时，folderId设置为0
        this.selectTopics.map((item)=>{
          if (item.pkid == this.catalogueId) {
            this.catalogueId = 0;
          }
        })
        if (this.catalogueId == 0) {
          formData.append("catalogueId", '00000000000000000000000000000000');
        }  else{
          formData.append("catalogueId", this.catalogueId);
        }
        
        //   //指定用户 启用密级
        if (this.isSecretLevelt) {
          if (this.perOption == "全部人员") {
            formData.append("accessLimit", 1);
            let userIds = [];
            for (let item of this.peopleData) {
              userIds.push(item.userId);
            }
            formData.append("userIds", userIds);
          } else {
            formData.append("accessLimit", 2);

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
          formData.append("accessLimit", 1);
        }
        this.$app.post("/meetingDatum/saveDatum", formData).then((res) => {
          if (res.data.code == 0) {
            //console.log(i, newTopicFiles.length - 1);
            if (i == newTopicFiles.length - 1) {
              this.$Message.success("保存成功");
            }
            this.$refs.folderTreeRef.folderId = 0;
            //重新加载列表
            this.mockTableData("-1");
          } else {
            this.$Message.error(res.data.msg);
          }
          this.$store.commit("changeShowLoading", {
            status: false,
            text: "",
          });
        });
        // 直接跳转到上一个页面
        this.isList = true;
      }
    },
    backList() {
      this.isList = true;
      //表格自适应高度
      this.$nextTick(() => {
        this.$emit("windowSize");
      });
    },
    changeTopic(item) {
      // this.$store.commit("changeShowLoading", { status: true, text: "正在加载中" });
      this.$refs.folderTreeRef.folderId = 0;
      this.mockTableData("-1");
    },
    /**得到议题信息*/
    getTopicList(callBack) {
      this.$app
        .post("/meeting-appoint/topic-list", {
          meetingId: this.meetingId,
          title: this.topicSearch,
        })
        .then((res) => {
          if (res.data.code == 0) {
            var selectTopicsTemp = new Array();

            for (let i of res.data.data) {
              var selectTopic = {
                value: i.pkid,
                label: i.title,
              };
              selectTopicsTemp.push(selectTopic);
            }
            this.selectTopics = selectTopicsTemp;
            this.files.meetingTopicId = this.selectTopics[0].value;
            this.searchTopicId = this.selectTopics[0].value;
            this.$nextTick(()=>{
              this.mockTableData("-1");
            })
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    // 获取会议，租户配置
    getConfigList(){
      if (!this.meetingId) {
        return
      }
      var param={}
      param.businessConfigList=[{ 
        businessId:this.meetingId, 
        configNos: [
          this.$store.state.configNos.meetingConfigNos.disable_file_download,
          this.$store.state.configNos.meetingConfigNos.enable_file_authority,
        ] 
      }]
      this.$app.post("/config", param).then(res => {
          var businessConfigList=res.data.data.businessConfigList
          if (res.data.code == 0 && businessConfigList.length>0) {
            businessConfigList.map((item)=>{
              switch (item.configNo) {
                // 文件是否可以下载
                case this.$store.state.configNos.meetingConfigNos.disable_file_download:
                    this.fileControlOpen = item.configValue;
                  break;
                // 启用资料查看权限
                case this.$store.state.configNos.meetingConfigNos.enable_file_authority:
                    this.isSecretLevelt = item.configValue == 1;
                  break;
              
                default:
                  break;
              }
            })
          }
        })
    },
    /**切换议题**/
    switchTopicAndDatum(topicId) {
      // this.addShowFile = false
      //给议题赋值
      this.files.meetingTopicId = topicId;
      
      if (
        this.files.meetingDatumId != null &&
        this.files.meetingDatumId != ""
        // this.files.waitUploadFiles.length > 1
      ) {
        //console.log(this.files);
        this.files.topicFiles[0].meetingTopicId = topicId;
        // this
      } else {
        this.files.topicFiles = [];
        this.defaultList =  [],
        this.files.topicFiles.push({
          meetingTopicId: topicId,
          waitUploadFiles: [],
          isEditRemoveFile: false,
        });
      }
      
      this.selectTopics.map((item)=>{
        if (item.value == topicId) {
          this.$refs.folderTreeRef.initFolder(item.label,item.value);
        }
      })

      this.folderName = this.$refs.folderTreeRef.folderName;
      this.catalogueId = 0;

      this.getTopicUserTotal(this.files.meetingTopicId);
    },
    getMaxSort(meetingTopicId) {
      //获取排序最大值
      this.$misc.getMaxSort(
        this,
        "/meetingDatum/findMeetingDatumMaxSort",
        { topicId: meetingTopicId },
        (res) => {
          this.files.sort = res;
        }
      );
    },

    openPasswordModal(meetingDatum) {
      if (meetingDatum.hasPassword) {
        this.$Modal.confirm({
          render: (h) => {
            return h("Input", {
              props: {
                value: "",
                autofocus: true,
                placeholder: "请输入文档密码",
              },
              on: {
                input: (val) => {
                  this.value = val;
                },
              },
            });
          },
          onOk: () => {
            if (this.value) {
              this.retrySlicing(meetingDatum.pkid, this.value);
            } else {
              this.$Message.error("文档密码不能为空");
            }
          },
        });
      } else {
        this.retrySlicing(meetingDatum.pkid, null,meetingDatum.hasRedHeaderFile);
      }
    },

    retrySlicing(meetingDatumId, password, hasRedHeaderFile) {
      let processMethod = "";
      if (this.selectProcessMethod) {
        processMethod = this.selectProcessMethod;
      }
      this.$app
        .post("/meetingDatum/retrySlicing", {
          meetingDatumId: meetingDatumId,
          password: password,
          // 是否要处理红头文件
          hasRedHeaderFile: hasRedHeaderFile,
          processMethod: processMethod,
        })
        .then((res) => {
          if (res.data.code == 0) {
            const clientType = this.$store.state.app.enums.clientType;
            // this.$_commSocket.sendTo_Meeting_Client(
            //   "datumReload",
            //   { 
            //     topicId: this.topicID,
            //     meetingId:this.meetingID,
            //     topicIds:[],
            //     isDownload:false,
            //     delIds:[],
            //     fileIds:[],
            //   },
            //   this.meetingID,
            //   [
            //     clientType.ELEVATOR,
            //     clientType.ELEVATOR_BIG_SCREEN,
            //     clientType.PAD_BIG_SCREEN,
            //     clientType.PAD,
            //   ]
            // );
          } else {
            this.$Message.error(res.data.msg);
          }
          this.mockTableData();
        });
    },

    // 获取这个议题下所有的人员
    getTopicUserTotal(topicId,callBack) {
      if (this.isSecretLevelt) {
        this.$app
          .post("/meetingTopicUser/list?a=" + Math.random(), {
            topicIds: [topicId],
          })
          .then((response) => {
            if (response.data.code == 0) {
              //判断资料限制人员显示全部还是指定人员
              this.perOption = "全部人员";
              if (this.accessLimit == 2) {
                this.perOption = "指定人员";
              }
              this.peopleData = response.data.data;
              this.topicUserIds = [];

              // 查看人员
              this.viewUserData = [];
              // 修改人员
              this.modifyUserData = [];
              let datumAllowOpt = JSON.parse(sessionStorage.getItem('emums')).datumAllowOpt;
             
              response.data.data.map((list) => {
                this.topicUserIds.push(list.userId);
                this.accessLimitList.map((item)=>{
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
          });
      }
    },
  
    // 获取当前会议详情
    getMeetingInfo(){
      this.$app
        .post("/meeting-appoint/audit/detail", {
          meetingId: this.meetingId
        })
        .then(res => {
          if (res.data.code == 0) {
            this.detailInfoData = res.data.data;
          } else {
            this.$Message.error("出现错误")
          }
        })
    },
  },
  computed: {
    slicingOper() {
      return this.$store.state.app.slicingOper;
    },
    userImgUrl() {
      return this.$store.state.app.userImgUrl;
    },
    isDisabled(){
      return this.processMethodData.fileExt? this.processMethodData.fileExt.toLowerCase() !== "pdf": true;
    },
  },
  watch: {
    slicingOper: {
      deep: true,
      handler(newObj, oldObj) {
        let cropStatus;
        switch (newObj.slicingCode) {
          case 0:
            {
              cropStatus = 8;
            }
            break;
          case 1:
            {
              cropStatus = 9;
            }
            break;
          case 2:
            {
              cropStatus = 10;
            }
            break;
          case 3:
            {
              cropStatus = 3;
            }
            break;
          default:
            {
              cropStatus = 9;
            }
            break;
        }
        if (
          typeof newObj.operateId !== "undefined" &&
          newObj.operateId != null &&
          newObj.operateId != -1
        ) {
          this.data.map((item) => {
            if (item.pkid == newObj.operateId) item._disabled = false;
            item.pkid == newObj.operateId &&
              this.$set(item, "processStatus", cropStatus); //0成功 更改状态为8 否则9
          });
          this.$store.commit("initSlicingOper");
        }
      },
    },
  },
  created() {
    this.encryptLevelList=JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelList))

    var meetingEncryptLevel = localStorage.getItem("encryptLevel")? localStorage.getItem("encryptLevel"): this.encryptLevelList.find(item => item.isDisabled == false).optionValue;
    var encryptLevelList=[]
    this.encryptLevelList.map((item,idnex)=>{
      item.isDisabled=false
      if(item.optionValue>=meetingEncryptLevel){
        encryptLevelList.push(item)
      }
    })

    this.encryptLevelList=encryptLevelList;

    let emums = JSON.parse(sessionStorage.getItem('emums'));
    // 文件处理方式
    this.processMethodList = [
      {
        type:emums.fileProcessMethodEnum.CONVERT_PDF,
        name:"转pdf"
      },
      {
        type:emums.fileProcessMethodEnum.CONVERT_SLICING,
        name:"转图片"
      },
      {
        type:emums.fileProcessMethodEnum.CONVERT_HTML,
        name:"转html"
      },
      {
        type:emums.fileProcessMethodEnum.CONVERT_SMALL_PICTURE,
        name:"转小图"
      },
    ]
    if (
      this.$store.state.app.navigationMeetingId != null &&
      this.$store.state.app.navigationMeetingId != ""
    ) {
      this.meetingId = this.$store.state.app.navigationMeetingId;
      //给文件传meetingId
      this.files.meetingId = this.$store.state.app.navigationMeetingId;
    } else {
      //给文件传meetingId
      this.meetingId = this.$route.query.meetingId;
      this.files.meetingId = this.$route.query.meetingId;
    }
    //防止回调中this指向错误
    var that = this;
    //查询会议下议题信息
    this.getTopicList();
    this.getConfigList()
    this.getMeetingInfo();

    if (this.$misc.getSecrecySystem()) {
      var data = {
        title: "资料密级",
        key: "encryptLevel",
        width: 90,
        sortable: false,
        render: (h, params) => {
          
          var encryptLevel = params.row.encryptLevel;
          var encryptLevelName=''
          this.$store.commit("judgeMeetLevel", {vm:this,encryptLevel:encryptLevel,callback:(name)=>{
            encryptLevelName=name
          }} );
          return h("div", encryptLevelName);


      
        }
      };
      this.tableColumns.splice(3, 0, data);
    }
  },
  mounted() {
    // 设置VUE
    this.$store.commit("setNowVue", this);
    // IE浏览器专用
    var ua = navigator.userAgent.toLocaleLowerCase();
    if (ua.match(/msie/) != null || ua.match(/trident/) != null) {
      $(".ivu-select-input").focus(),
        setTimeout(() => {
          $(".ivu-select-input").blur();
        }, 120);
    }
    let meetingEncryptLevel = localStorage.getItem("encryptLevel");
    this.encryptLevelList.forEach((item)=>{
      if (item.leve < meetingEncryptLevel) {
        item.isDisabled = true;
      }
    })
  },
};
</script>
