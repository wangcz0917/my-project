<template>
  <div class="file-list h100">
    <meet-select></meet-select>
    <!-- 防止webview默认添加浏览器保存的账号密码 -->
    <div style="display: none">
      <input type="password" tabindex="-1" />
    </div>
    <Row type="flex" justify="center" class="advanced-router h100"> 
      <Spin fix v-if="fileLoadingStatus" class="fileLoading">加载中...</Spin>
      <Col span="5" style="background: #fff;height: 100%;">
        <FolderTree
          ref="folderTreeRef"
          :meetingID="meetingID"
          :topicID="topicID"
          :titleWidth="210"
          @getFileist="dataList"
          @operateTopic="operateTopic"
          :topicList="topicList">

          <template v-slot:header>

            <label>所属会议：</label>
            <Select
              v-model.trim="meetingID"
              filterable
              @on-change="initMeetingTopics"
              placeholder="请选择查看的会议"
              style="width: 63%"
            >
              <Option
                v-for="item in meetingList"
                :value="item.pkid"
                :key="item.pkid"
                >{{ item.meetingName }}</Option
              >
            </Select>

            <!-- <label>所属议题：</label>
            <Select
              v-model.trim="topicID"
              @on-change="switchTopic"
              placeholder="默认全部议题"
              ref="autocomplete"
              style="width: 200px; margin-right: 10px"
            >
              <Option
                v-for="item in topicList"
                :value="item.pkid"
                :key="item.pkid"
                >{{ item.title }}</Option
              >
            </Select> -->
          </template>

        </FolderTree>
      </Col>
      <Col span="19">
        <Card shadow="" style="margin-left: 10px;" class="h100">
          <Row slot="title" class="mainHeader">
            <Col span="8">
              <Row type="flex" justify="start" class="mainHeaderL">
                <Button style="margin-right: 10px;" type="warning" icon="plus" @click="addFile" v-if="meetingID">导入文件夹</Button>
                <Button type="primary" icon="plus" @click="addSubFile" v-if="meetingID">导入文件</Button>
                &nbsp;
              </Row>
            </Col>
            <Col span="16">
              <Row type="flex" justify="end" class="mainHeaderR">
                <!-- <label>所属会议：</label>
                <Select
                  v-model.trim="meetingID"
                  filterable
                  @on-change="initMeetingTopics"
                  placeholder="请选择查看的会议"
                  style="width: 200px"
                >
                  <Option
                    v-for="item in meetingList"
                    :value="item.pkid"
                    :key="item.pkid"
                    >{{ item.meetingName }}</Option
                  >
                </Select> -->
                <Input
                  v-model.trim="datumSearch"
                  placeholder="文件名称"
                  style="width: 200px"
                  @on-change="searchList"
                  clearable
                />
              </Row>
            </Col>
          </Row>
          <!--表格-->
          <Row justify="center" align="middle">
            <!-- <Table :data="tableData1" :columns="tableColumns1" @on-selection-change="changeChose"
                  @on-select-all="selectAll" @on-select="getTableChosedValue" stripe></Table> -->
            <DragableTable
              v-model="tableData1"
              :columns-list="tableColumns1"
              @on-selection-change="changeChose"
              @on-select-all="selectAll"
              @on-select="getTableChosedValue"
              @on-end="handleOnend"
              :tableHeight="tableHeight"
            >
            </DragableTable>
            <!--底部功能栏-->
            <Row class="mainFooter" type="flex" align="middle" justify="center">
              <Col span="7">
                <Row type="flex" justify="start" class="mainFooterL">
                  <Poptip
                    confirm
                    placement="top-start"
                    title="是否删除所选文件？"
                    @on-ok="ok"
                    @on-cancel="cancel"
                  >
                    <Button type="error" :disabled="endSelectData.length==0" icon="trash-a">删除</Button>
                  </Poptip>
                </Row>
              </Col>
              <Col span="7">
                <Row type="flex" justify="center" class="mainFooterC">
                  <!-- 文字描述 -->
                  可通过拖动列表行进行上下排序，文件上传后需要转换为专用文件格式可能需要一点时间等待
                </Row>
              </Col>
              <Col span="10">
                <Row type="flex" justify="end" class="mainFooterR">
                  <Page
                    :total="dataTotal"
                    :page-size="pageSize"
                    :current="currentPage"
                    @on-change="changePage"
                    show-sizer
                    @on-page-size-change="changePageSize"
                    :page-size-opts="pageSizeOpts"
                  ></Page>
                </Row>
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
                  type="error"
                  size="large"
                  long
                  :loading="modal_loading"
                  @click="del"
                  >删除</Button
                >
              </div>
            </Modal>
            <Modal v-model="passwordModal" :mask-closable="false" width="360">
              <p slot="header">
                <span>请输入文档密码</span>
              </p>
              <Input
                type="password"
                v-model="retryData.password"
                placeholder="请输入文档密码"
              />
              <Checkbox v-model="retryData.checked" style="margin-top: 10px"
                >清除密码</Checkbox
              >
              <div slot="footer">
                <Button
                  type="primary"
                  :loading="modal_loading"
                  @click="confirmRetry"
                  >确定</Button
                >
              </div>
            </Modal>
            <!-- 预览 -->
            <Modal
              :mask-closable="false"
              v-model="viewModal"
              title="预览"
              width="85%"
              class-name="previewModal vertical-center-modal"
              @on-cancel="onCancel"
            >
              <iframe :src="pdfUrl" width="100%" height="800px" v-if="pdfUrl"></iframe>  
              <div v-else>
                <Spin fix v-if="isShowSpin" style="top: 50px;">
                  <Icon type="load-c" size=22 class="demo-spin-icon-load"></Icon>
                  <div style="font-size: 16px;">加载中...</div>
                </Spin>

                <div :style="{ height: modalHeight + 'px' }">
                  <div
                    v-for="(item, index) in imgsList"
                    :key="index"
                    class="contentBox"
                  >
                    <img v-lazy="item.imgPath" />
                  </div>
                </div>
              </div>

              <div slot="footer"></div>
            </Modal>
            <!--邮箱发送人员弹框-->
            <!-- <PersonSelector ref="personSelector" @ok="saveUsers"></PersonSelector> -->
            <userSeletModal
              ref="userSeletModal"
              :peopleModal="addUserModal"
              @module-colse="addUserModal = false"
              @multiple-end="addSelectUser"
              componentType="multiple"
              :modelUserData="modelUserData"
              @getUserData="getUserData"
              :okLoading="okLoading"
              :isShowStyle="true"
              v-if="this.isFileMail == 1"
              >
            </userSeletModal>
          </Row>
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
        </Card>
      </Col>
    </Row>
  </div>
</template>
<script>
import MeetSelect from "@/components/meet-modelsel/meetModeSel";
import DragableTable from "@/components/dragable-table/dragable-table";
// 人员选择弹框
import userSeletModal from "@/components/userSelet-modal/userSeletModal";

import FolderTree from "../component/foldertree/foldertree";

export default {
  components: {
    DragableTable,
    MeetSelect,
    userSeletModal,
    FolderTree
  },
  data() {
    return {
      tableHeight: window.tableHeight,
      pdfUrl:"",
      isShowSpin:false,     // 是否显示图片加载
      datumIdList: [], // 添加参会人员框
      isFileMail: 0,
      passwordModal: false,
      retryData: {
        password: null,
        checked: false
      },
      selectDatumId: null,
      meetingList: [],
      topicList: [],
      imgsList: [], //预览文件
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      datumSearch: "",
      topicSearch: "",
      filesSearch: "",
      meetingID: "",
      test: "",
      topicID: "",
      modal2: false,
      viewModal: false,
      imgSrc: null,
      modal_loading: false,
      deleteId: null,
      SelectedDatas: null,
      endSelectData: [],
      modalHeight: "700",
      tableData1: [],
      tableColumns1: [
        {
          type: "selection",
          width: 35,
          align: "center"
        },
        {
          title: " ",
          key: "fileIcon",
          width: 50,
          sortable: false,
          render: (h, params) => {
            return h("div", [
              h("img", {
                attrs: {
                  src:
                    this.userImgUrl +
                    params.row.datum.fileFormatThumb
                },
                style: {
                  width: "auto",
                  height: "30px",
                  marginTop: "6px"
                },
                on: {
                  error: e => {
                    e.target.src = require("../../../images/errorImg1.png");
                  }
                }
              })
            ]);
          }
        },
        {
          title: "文件名称",
          key: "title",
          minWidth: 260,
          sortable: false,
          render: (h, params) => {
            const row = params.row;
            return h("span", {attrs: {title: row.datum.fTitle}}, row.datum.fTitle);
          }
        },
        {
          title: "文件大小",
          key: "size",
          width: 90,
          render: (h, params) => {
            const row = params.row;
            return h("div", this.formatSize(row.datum.fileSize));
          }
        },
        {
          title: "处理状态",
          key: "processStatus",
          sortable: false,
          width: 110,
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
              case 4:
                color = "#ed4014";
                text = "存在问题";
                break;
              case 7:
                color = "#ff9900";
                text = "处理中";
                // 判断百分比数据有效
                if (row.progress && row.progress > 0) {
                  // 则显示百分比数据
                  text = row.progress + "%";
                  this.endSelectData = []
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
                  color: color
                },
                style: {
                  cursor: "default",
                  minWidth: "54px",
                  textAlign: "center"
                }
              },
              text
            );
          }
        },
        {
          title: "查看范围",
          key: "accessLimit",
          sortable: false,
          width: 110,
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
                  color: color
                },
                style: {
                  cursor: "default",
                  minWidth: "54px",
                  textAlign: "center"
                }
              },
              text
            );
          }
        },

        {
          title: "创建者",
          key: "admin",
          width: 110,
          sortable: false,
          render: (h, params) => {
            return h("div", params.row.creatorUser.nickname);
          }
        },
        {
          title: "操作时间",
          key: "updateTime",
          width: 135,
          sortable: false
        },
        {
          title: "操作",
          key: "action",
          width: 220,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {

            let emums = JSON.parse(sessionStorage.getItem('emums'));
            //访问限制
            let limitOpt = parseInt(params.row.datum.limitOpt);
            //判断是否不能下载
            let isDownload = !((emums.fileFormatLimitOpt.DOWNLOAD & limitOpt) == emums.fileFormatLimitOpt.DOWNLOAD);
            //切图状态
            let processStatus = params.row.processStatus;
            //是否切图失败
            let cropStatusSuccess = [2, 3, 9].indexOf(processStatus) === -1;

            return h("div", [

              h("Button", {
                class: {
                  addressBox: true
                },
                props: {
                  type: "success",
                  icon: "edit",
                  size: "small",
                },
                style: {
                  margin: "0 2px"
                },
                on: {
                  click: () => {
                    let query = {
                      meetingID: this.meetingID?this.meetingID:params.row.meetingId,
                      topicID: params.row.topicId,
                      meetingDatumId: params.row.pkid,
                      catalogueId: params.row.catalogueId,
                      folderId: params.row.catalogueId,
                      folderName: this.$refs.folderTreeRef.folderName,
                    };
                    this.$router.push({
                      name: "file_edit",
                      query: query
                    });
                  }
                }
              },'修改'),

              h("Button", {
                class: {
                  addressBox: true
                },
                props: {
                  type: "info",
                  icon: "android-download",
                  size: "small",
                  disabled: isDownload || this.isFileEncrypt
                },
                style: {
                  margin: "0 2px"
                },
                on: {
                  click: () => {
                    this.downloadReport(params.index);
                  }
                }
              },'下载'),
              h('Dropdown',
                  {
                    props: {
                      transfer: true,
                    },
                  },
                 [
                  h('div', [
                    h('Button', {
                      props: {
                        type: 'primary',
                        size: 'small',
                        icon: "ios-more",
                      },
                      style: {
                        margin: "0 2px",
                      },
                      class: {
                        'dropdownIcon': true
                      },
                    },'更多')
                  ]),
                  h('DropdownMenu', {
                    slot: 'list'
                  }, [
                    h('DropdownItem', {
                      class: {
                        'dropdownIcon2': true
                      }
                    }, [
                      h("Button", {
                        class: {
                          addressBox: true
                        },
                        props: {
                          type: "warning",
                          icon: "load-d",
                          size: "small",
                          disabled: !(processStatus == 8 || processStatus == 9 || processStatus == 2 || processStatus == 3),
                        },
                        style: {
                          marginBottom: "5px!important",
                          display: 'block'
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
                          }
                        }
                      },'重新处理'),
                      // h("Button", {
                      //   class: {
                      //     addressBox: true
                      //   },
                      //   props: {
                      //     type: "error",
                      //     icon: "load-a",
                      //     size: "small",
                      //     disabled:
                      //       params.row.processStatus !== 8 ||
                      //       (params.row.hasRedHeaderFile !== "" &&
                      //         params.row.hasRedHeaderFile) ||
                      //       params.row.datum.fileExt.toLowerCase() !== "pdf"
                      //   },
                      //   style: {
                      //     display: 'block',
                      //     marginBottom: "5px!important",
                      //   },
                      //   on: {
                      //     click: () => {
                      //       // 设置为处理红头文件
                      //       params.row.hasRedHeaderFile = true;
                      //       // 重新处理
                      //       this.openPasswordModal(params.row);
                      //     }
                      //   }
                      // },'红头文件'),

                      h("Button", {
                        class: {
                          addressBox: true
                        },
                        props: {
                          type: "info",
                          icon: "android-send",
                          size: "small",
                          disabled:
                            this.isFileMail == 0
                        },
                        style: {
                          marginBottom: "5px!important",
                          display:
                            this.isFileMail == 1
                              ? "block"
                              : "none"
                        },
                        on: {
                          click: () => {
                            this.sendMail(params.row.datum.pkid);
                          }
                        }
                      },'发送邮件'),

                      h("Button", {
                        props: {
                          type: "primary",
                          icon: "eye",
                          size: "small",
                          // (params.row.processResult & 3): 只有pdf和切图，转小图方式，才可以预览
                          disabled: this.getIsDisabled(params,emums)
                            
                        },
                        style: {
                          display: "block",
                        },
                        on: {
                          click: () => {
                            this.pdfUrl = "";
                            let rowData = params.row.datum;
                            // pdf方式使用iframe打开文件
                            if (params.row.processResult == emums.fileProcessMethodEnum.CONVERT_PDF) {
                              let realPath = rowData.realPath.split('.')[0]+'.pdf';
                              this.pdfUrl = rowData.uploadUrl + realPath;
                              this.viewModal = true;
                            } else{
                              this.imgsList = [];
                              let type = rowData.fileExt.toLowerCase();
                              this.modalHeight = window.innerHeight - 100;
                              this.viewModal = true;
                              if (type == "jpg" || type == "png" || type == "gif" || type == "bmp" || type == "dwg") {
                                var dwgUrl=""
                                if(type == "dwg"){
                                  dwgUrl=rowData.realPath.split('.')[0]+'.jpg'
                                }
  
                                let img = new Image();
                                img.src = rowData.uploadUrl + (dwgUrl?dwgUrl:rowData.realPath);
                                this.isShowSpin = true;
                                img.onload = () => { 
                                  this.isShowSpin = false;
                                }
  
                                this.imgsList.push({
                                  imgPath: rowData.uploadUrl + (dwgUrl?dwgUrl:rowData.realPath)
                                });
                              } else {
                                this.previewFile(params.row.pkid);
                              }
                            }
                          }
                        }
                      },'预览文件')

                    ])
                  ])
                ]),
            ]);
          }
        }
      ],

      addUserModal: false,              // 添加参会人员框
      modelUserData: [],                // 人员选择器人员数据
      okLoading:false,                  // 人员选择器加载Loading
      ModalPageSize:200,
      ModalPageNo:1,
      hasRedHeaderFile:0,               // 红头文件

      processMethodModal:false,         // 文件处理方式弹框
      processMethodList:[],             // 文件处理方式
      processMethod:[],                 // 文件已选处理方式
      processMethodData:{},             // 重新处理时点击的文件数据
      selectProcessMethod:"",           // 传给后端处理方式
      folderId:0,                       // 文件夹id
      fileLoadingStatus:false,          // 文件加载中样式
      isFileEncrypt:false,              // 文件是否加密
    };
  },
  computed: {
    slicingOper() {
      return this.$store.state.app.slicingOper;
    },
    userImgUrl() {
      return this.$store.state.app.userImgUrl;
    },
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
    isDisabled(){
      return this.processMethodData.datum? this.processMethodData.datum.fileExt.toLowerCase() !== "pdf" : true;
    },
  },
  watch: {
    slicingOper: {
      deep: true,
      handler(newObj, oldObj) {
        if (
          typeof newObj.operateId !== "undefined" &&
          newObj.operateId != null &&
          newObj.operateId != -1
        ) {
          this.tableData1.map(item => {
            let processStatus;
            if (item.pkid == newObj.operateId) item._disabled = false;
            switch (newObj.slicingCode) {
              case 0:
                {
                  processStatus = 8;
                }
                break;
              case 1:
                {
                  processStatus = 9;
                }
                break;
              case 2:
                {
                  processStatus = 10;
                }
                break;
              case 3:
                {
                  processStatus = 3;
                }
                break;
              default:
                {
                  processStatus = 9;
                }
                break;
            }
            item.pkid == newObj.operateId &&
              this.$set(item, "processStatus", processStatus); //0成功 更改状态为8 否则9

            item.pkid == newObj.operateId &&
              this.$set(item, "processResult", newObj.processResult);
          });
          this.$store.commit("initSlicingOper");
        }
      }
    }
  },
  methods: {
    // 操作议题
    operateTopic(data){
      // 删除议题
      if (data.operateTopic == "removeTopic") {
        this.$app
          .post("/meetingTopic/deleteTopic", {
            deleteId: data.pkid,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.$Message.success(res.data.msg);
              this.initMeetingTopics(this.meetingID);
            }
            this.$store.commit("changeShowLoading", {
              status: false,
              text: "",
            });
          });
      } else{
        let step = {
          title: data.title,
          keySpeaker: data.keySpeaker,
          columnPeople: data.columnPeople,
          content: data.content,
          status: data.status,
          meetingId: this.meetingID,
          pkid: data.pkid,
        }
        // 修改议题名称
        this.$app.post("/meetingTopic/saveTopic", step).then(res => {
          this.$refs.folderTreeRef.saveLoading = false;
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
            this.initMeetingTopics(this.meetingID);
            const clientType = this.$store.state.app.enums.clientType;
            // 通知客户端、PAD、PAD大屏、候会室 门牌
            this.$_commSocket.sendTo_Meeting_Client("topicReload", {meetingId:this.meetingID}, this.meetingID, [clientType.ELEVATOR,clientType.ELEVATOR_BIG_SCREEN, clientType.PAD, clientType.PAD_BIG_SCREEN, clientType.WAIT_ROOM,clientType.DOORPLATE,clientType.WAIT_SCREEN]);
          } else {
            this.$Message.error(res.data.msg)
          }
        });
      }
    },
    getIsDisabled(params,emums){
      if (this.isFileEncrypt) {
        return true;
      }
      // 判断是否不能预览  processStatus切图状态   limitOpt文件格式操作限制，在文件格式管理中修改操作
      if ((emums.fileFormatLimitOpt.PREVIEW & params.row.datum.limitOpt) == emums.fileFormatLimitOpt.PREVIEW) {
        // 无需切图可以预览
        if (params.row.processStatus == emums.cropStatus.decline) {
          return false
        } else if (params.row.processStatus == emums.cropStatus.already 
          && params.row.processResult & (emums.fileProcessMethodEnum.CONVERT_PDF + emums.fileProcessMethodEnum.CONVERT_SLICING + emums.fileProcessMethodEnum.CONVERT_SMALL_PICTURE)
        ) {
          // 切图成功则需判断切图结果 是否是paf或者是图片方式
          return false
        } else{
          return true
        }
      } else{
        return true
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
      this.retrySlicing(this.processMethodData.pkid,this.processMethodData);
      this.processMethodModal = false;
    },
    onCancel(){
      this.imgsList = [];
    },
    // 根据部门、搜索名称获取人员
    getUserData(data,searchVal){
      if (!data) {
        data = [ { id:0 } ];
      }

      if(data[0].type){
        this.ModalPageNo++
      }else if(data[0].type==undefined){
        this.ModalPageNo=1
        this.modelUserData=[]
      }

      let userData = [];
      let userType = JSON.parse(sessionStorage.getItem("emums")).userType;
      this.$app
        .post("/meeting-appoint/selector-users?a=" + Math.random(), {
          "departmentId": data[0].id,
          "search": searchVal,
          "pageNo":this.ModalPageNo,
          "pageSize":this.ModalPageSize,
          "onlyMeetingServiceUser":false,     // 查询会务人员
          "userTypes": [userType.normal, userType.work, userType.clerk, userType.temp],   // 查询人员类型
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

          } else {
            //console.log(response.data.msg);
          }
        });
    },
    formatSize(fileSize) {
      let sizes = ["B", "KB", "MB", "GB", "TB"];
      let i = 0;
      if (fileSize < 1024) {
        return fileSize.toFixed(2) + sizes[0];
      }
      while (fileSize / 1024 > 1) {
        fileSize = fileSize / 1024;
        i++;
      }
      return fileSize.toFixed(2) + sizes[i];
    },
    dataList() {
      this.folderId = this.$refs.folderTreeRef.folderId;
      if (this.$refs.folderTreeRef.currentTopicId) {
        this.topicID = this.$refs.folderTreeRef.currentTopicId;
      }

      // 选择的时议题id时folderId重置为0，防止查询不到此议题下文件夹的资料
      let folderId = JSON.parse(JSON.stringify(this.folderId));
      
      if (folderId == 0) {
        folderId = "00000000000000000000000000000000";
      }

      this.topicList.map((item)=>{
        if (item.pkid == this.folderId) {
          this.folderId = 0;
          folderId = "00000000000000000000000000000000";
          this.topicID = item.pkid;
        }
      })
      
      this.fileLoadingStatus = true;
      this.$app
        .post("/meetingDatum/datumList", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          datumSearch: this.datumSearch,
          meetingID: this.meetingID,
          topicID: this.topicID,
          username: localStorage.getItem("userName1"),
          roomNo: this.getMeetingRoomNo,
          catalogueId: folderId,
        })
        .then(res => {
          if (res.data.code == 0) {
            if (res.data.data) {
              this.endSelectData = [];
              this.dataTotal = res.data.data.total;
              // 赋值百分比数据
              this.tableData1 = res.data.data.records.map(data => {
                data.progress = data.processStatus == 7 ? 0 : 100;
                data._disabled = data.processStatus == 7 ? true : false;
                return data;
              });
            }

            //console.log(this.tableData1);
          } else{
            this.$Message.error(res.data.msg);
          }
          this.fileLoadingStatus = false;
        });
    },
    // 预览文件
    previewFile(id) {
      this.$app
        .post("/meetingDatum/viewFilePreview", { meetingDatumId: id })
        .then(res => {
          if (res.data.code == 0) {
            let datas = res.data.data;
            this.imgsList = datas.map(item => {
              return { imgPath: item.imgPath+"?s="+Math.random() };
            });
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },

    //删除提示
    del() {
      this.modal_loading = true;
      this.$app
        .post("/meetingDatum/deleteDatum", {
          deleteId: this.deleteId
        })
        .then(res => {
          if (res.data.code == 0) {
            setTimeout(() => {
              this.modal_loading = false;
              this.modal2 = false;
              this.$Message.success("删除成功");
              this.clientDeleteFile(this.deleteId);
              this.changePage(1);
            }, 1000);
          } else {
            setTimeout(() => {
              this.modal_loading = false;
              this.modal2 = false;
              this.$Message.error("删除失败");
            }, 1000);
          }
        });
    },
    //选择删除
    ok() {
      let delIds = "";
      // 存放议题id的集合
      var topicIds = new Set();
      if (this.endSelectData == null) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
      for (let i = 0; i < this.endSelectData.length; i++) {
        delIds += this.endSelectData[i].pkid + ",";
        topicIds.add(this.endSelectData[i].topicId);
      }
      if (delIds.length > 0) {
        delIds = delIds.substring(0, delIds.length - 1);
        this.$app
          .post("/meetingDatum/deleteDatum", {
            deleteId: delIds
          })
          .then(res => {
            if (res.data.code == 0) {
              this.$Message.success("删除成功");
              this.clientDeleteFile(delIds, Array.from(topicIds));

              this.changePage(1);
            } else {
              setTimeout(() => {
                this.$Message.error("删除失败");
              }, 1000);
            }
          });
      } else {
        this.$Message.warning("请选择需要删除项！");
      }
    },
    //删除取消
    cancel() {
      this.endSelectData = [];
      this.SelectedDatas = null;
      this.dataList();
    },
    //搜索
    searchList() {
      this.currentPage = 1;
      this.$misc.debounce(this.dataList);
    },
    //翻页
    changePage(page) {
      this.currentPage = page;
      this.dataList();
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.dataList();
      }
    },
    // 添加子文件
    addSubFile(){
      this.folderId = this.$refs.folderTreeRef.folderId;
      let query = { meetingID: this.meetingID, topicID: this.topicID, type: "addFile", catalogueId: this.folderId, folderId: this.folderId};
      query.folderName = this.$refs.folderTreeRef.folderName;
      this.$router.push({
        name: "file_edit",
        query: query
      });
    },
    //添加
    addFile() {
      let query = { meetingID: this.meetingID, topicID: this.topicID, type: "addFolder", folderId: 0};
      query.folderName = this.$refs.folderTreeRef.folderName;
      this.$router.push({
        name: "file_edit",
        query: query
      });
      //console.log(this.topicID)
    },
    //排序
    changeList(e) {
      alert(e.value[e.to].title + "从" + e.from + "到" + e.to);
    },
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
    getTableChosedValue(selection, row) {
      //当多选的时候有变化的时候调用该方法
      this.selectall = false;
      this.SelectedDatas = selection;
    },
    selectAll(selection) {
      //全选
      this.selectall = true;
      this.SelectedDatas = selection;
    },
    // 发送邮件
    sendMail(data) {
      // 资料id集合初始化
      this.datumIdList = [];
      // 赋值选择的资料id
      this.datumIdList.push(data);
      // 弹出选择人员发送邮件的框
      this.addUserModal = true;
    },
    // 人员选择添加完成
    addSelectUser(userIdList) {
      // 人员确定请求接口发送邮件
      this.$app
        .post("/file/sendMail", {
          datumIdList: this.datumIdList,
          userIdList: userIdList
        })
        .then(res => {
          // 判断请求的数据是否成功
          if (res.data.code == 0) {
            // 判断返回发送的数据是否成功
            if (res.data.data) {
              this.$Message.success("发送成功");
            } else {
              this.$Message.error("发送失败");
            }
          } else {
            this.$Message.error("发送失败");
          }

          this.addUserModal = false;
        });
    },

    downloadReport(index) {
      let item = this.tableData1[index];
      let url = ajaxUrl + "/file/download";
      this.$store.commit("changeShowLoading", {
        status: true,
        text: "正在下载文件，请等待"
      });
      let fileName = item.datum.fTitle;
      // if (fileName.indexOf("ofd") > -1) {
      //   fileName = fileName.replace("ofd", "pdf");
      // }
      this.$app
        .getFiles(
          url,
          { datumId: item.datum.pkid, meetingId: item.meetingId },
          fileName
        )
        .then(() => {
          this.$store.commit("changeShowLoading", { status: false, text: "" });
        });
    },

    clientDeleteFile(delIds, topicIds) {
      const clientType = this.$store.state.app.enums.clientType;
      // 通知客户端 PAD大屏
      // this.$_commSocket.sendTo_Meeting_Client(
      //   "datumReload",
      //   { 
      //     topicId: this.topicID, 
      //     topicIds: topicIds, 
      //     fileIds:[],
      //     isDownload: false,
      //     delIds: delIds,
      //     meetingId:this.meetingID
      //   },
      //   this.meetingID,
      //   [
      //     clientType.ELEVATOR, 
      //     clientType.ELEVATOR_BIG_SCREEN, 
      //     clientType.PAD ,
      //     clientType.PAD_BIG_SCREEN
      //   ]
      // );
      // 客户端使用datumDel
      this.$_commSocket.sendTo_Meeting_Client(
        "datumDel",
        { topicId: this.topicID, delIds: delIds, topicIds: topicIds },
        this.meetingID,
        [clientType.ELEVATOR, clientType.PAD , clientType.ELEVATOR_BIG_SCREEN, clientType.PAD_BIG_SCREEN]
      );
    },

    initMeetings(callBack) {
      this.$app.post("/meeting/meetingList", { roomNo: this.getMeetingRoomNo }).then(res => {
        if (res.data.code == 0) {
          this.meetingList = res.data.data;
          if (this.meetingList.length == 0) {
            // this.$Message.error("暂无会议");
            this.$refs.folderTreeRef.tree1data = [];
            this.$refs.folderTreeRef.folderData = [];
            return
          }

          this.topicID = this.$route.query.topicId
            ? this.$route.query.topicId
            : "";
          this.$misc.manipulateMeetingId(
            this,
            this.$route.query.meetingId,
            meetingId => {
              this.meetingID = meetingId;
              let isBol = true;
              this.meetingList.forEach(item => {
                if (this.meetingID && item.pkid == this.meetingID) {
                  isBol = false;
                }
              })
              if (isBol) {
                this.meetingID = this.meetingList.length>0?this.meetingList[0].pkid:'';
              }

              this.initMeetingTopics(this.meetingID);
            }
          );
          
        }
      }).catch(ero =>{this.meetingID = "";this.initMeetingTopics(this.meetingID);});
    },

    initMeetingTopics(meetingId) {
      this.$app
        .post("/meetingTopic/getCurentTopicList", { meetingID: meetingId })
        .then(res => {
          if (res.data.code == 0) {
            this.topicList = res.data.data;
            let isBol = true;
            this.topicList.forEach(item => {
              if (item.pkid == this.topicID) {
                isBol = false;
              }
            });
            if (isBol) {
              this.topicID = this.topicList.length>0?this.topicList[0].pkid:'';
            }
            setTimeout(() => {
              this.topicList.map((item)=>{
                if (item.pkid == this.topicID) {
                  this.$refs.folderTreeRef.initFolder(item.title,item.pkid);
                }
              })
              // this.dataList();
            });

            // 获取配置数据
            this.getConfigurationData();
          }
        });
    },
    switchTopic(topicId) {
      this.topicID = topicId;
      //console.log("-------")
      //console.log(this.topicID)
      setTimeout(() => {
        if (this.$route.query.folderId) {
          this.$refs.folderTreeRef.folderId = this.$route.query.folderId;
        }
        this.topicList.map((item)=>{
          if (item.pkid == this.topicID) {
            this.$refs.folderTreeRef.initFolder(item.title,item.pkid);
          }
        })
        this.dataList();
      });
    },
    handleOnstart(from) {
      //console.log("on-start",from);
    },
    handleOnend(e) {
      this.$app
        .post("/meetingDatum/updateSort", {
          datumArr: e.value,
          pageNo: this.currentPage
        })
        .then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          }
          const clientType = this.$store.state.app.enums.clientType;
          // 通知客户端、PAD PAD大屏 仅改变排序，不下载文件
          this.$_commSocket.sendTo_Meeting_Client(
            "datumReloadNotDownLoad",
            { topicId: this.topicID, isDownload: false },
            this.meetingID,
            [
              clientType.ELEVATOR,
              clientType.ELEVATOR_BIG_SCREEN,
              clientType.PAD,
              clientType.PAD_BIG_SCREEN
            ]
          );
        });
      // e.value   拖拽后的列表数据顺序
    },

    openPasswordModal(meetingDatum) {
      this.selectDatumId = meetingDatum.pkid;
      this.retryData.password = null;
      this.retryData.checked = false;
      if (meetingDatum.hasPassword) {
        this.passwordModal = true;
        this.modal_loading = false;
      } else {
        this.retrySlicing(meetingDatum.pkid, {
          hasRedHeaderFile: meetingDatum.hasRedHeaderFile
        });
      }
    },

    confirmRetry() {
      if (this.retryData.password) {
        this.modal_loading = true;
        this.retrySlicing(this.selectDatumId, this.retryData);
      } else {
        this.$Message.error("文档密码不能为空");
      }
    },

    retrySlicing(meetingDatumId, params) {
      this.modal_loading = true;
      if (this.selectProcessMethod) {
        params.processMethod = this.selectProcessMethod;
      }
      this.$app
        .post("/meetingDatum/retrySlicing", {
          meetingDatumId: meetingDatumId,
          password: params.password,
          cleanPwd: !!params.checked,
          // 是否要处理红头文件
          hasRedHeaderFile: params.hasRedHeaderFile,
          processMethod:params.processMethod,
        })
        .then(res => {
          if (res.data.code == 0) {
            this.$Message.success(res.data.msg);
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
            //     clientType.PAD
            //   ]
            // );
          } else {
            this.$Message.error(res.data.msg);
          }
          this.passwordModal = false;
          this.dataList();
        });
    },
    // 获取配置数据
    getConfigurationData() {
      var param={}
      param.businessConfigList=[{
        businessId:this.$store.state.app.meetingRoomId,
        configNos: [
          this.$store.state.configNos.boardroomConfigNos.enable_file_send_email,
        ]
      }]
      this.$app.post("/config", param).then(res => {
          var businessConfigList=res.data.data.businessConfigList 
          if (res.data.code == 0 && businessConfigList.length>0) {
            businessConfigList.map((item)=>{
              switch (item.configNo) {
                // 是否启用文件发送邮件
                case this.$store.state.configNos.boardroomConfigNos.enable_file_send_email:
                    this.isFileMail = item.configValue;
                  break;

                default:
                  break;
              }
            })
          }
        })

      var param={}
      param.businessConfigList=[{
        businessId: this.meetingID,
        configNos: [
          this.$store.state.configNos.meetingConfigNos.datum_encrypt_config,
        ]
      }]
      this.$app.post("/config", param).then(res => {
          var businessConfigList=res.data.data.businessConfigList 
          if (res.data.code == 0 && businessConfigList.length>0) {
            businessConfigList.map((item)=>{
              switch (item.configNo) {
                // 是否开启文件加密
                case this.$store.state.configNos.meetingConfigNos.datum_encrypt_config:
                    try {
                      this.isFileEncrypt = JSON.parse(item.configValue).enable;
                    } catch (error) {
                      
                    }
                  break;

                default:
                  break;
              }
            })
          }
        })
    },
  },

  created() {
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

    this.initMeetings();
    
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
      this.tableColumns1.splice(3, 0, data);
    }
  },
  mounted() {
    // 设置VUE
    this.$store.commit("setNowVue", this);
    try {
      // 禁止浏览器填充账号密码s
      let inputObj = this.$refs.autocomplete.$el.childNodes[0].childNodes[2]
        .childNodes[3];
      inputObj.setAttribute("autocomplete", "new-password");
      inputObj.style.appearance = "none";
    } catch (e) {
      console.log(e.message);
    }
    // debugger
    // IE浏览器专用
    var ua = navigator.userAgent.toLocaleLowerCase();
    if (ua.match(/msie/) != null || ua.match(/trident/) != null) {
      $(".ivu-select-input").focus(),
        setTimeout(() => {
          $(".ivu-select-input").blur();
        }, 120);
    }
  },
};
</script>
<style lang="less">
.fileLoading{
  .ivu-spin-text{
    font-size: 20px;
  }
}
.file-list {
  .ivu-table-body {
    td {
      cursor: move !important;
    }
  }
}
.addressBox {
  :global(.ivu-icon) {
    line-height: 23px;
    text-align: center;
  }
}
.previewModal {
  overflow: hidden !important;
  display: -webkit-box;
  display: -ms-flexbox;
  display: flex;
  -webkit-box-align: center;
  -ms-flex-align: center;
  align-items: center;
  -webkit-box-pack: center;
  -ms-flex-pack: center;
  justify-content: center;

  .ivu-modal-footer {
    padding: 0;
    border: 0 none;
  }
  .contentBox {
    display: flex;
    align-items: center;
    justify-content: center;
    img {
      max-width: 100%;
      box-shadow: 0px 2px 20px 0px #ccc;
      -webkit-box-shadow: 0px 2px 20px 0px #ccc;
      -ms-box-shadow: 0px 2px 20px 0px #ccc;
      margin-bottom: 10px;
    }
  }
  .ivu-modal-body {
    padding: 10px;
    height: auto;
    overflow: auto;
  }
  .ivu-modal {
    top: 0 !important;
  }
}

.reprocessBox{
  .ivu-form-item{
    &:last-child{
      margin-bottom: 0;
    }
  }
}
</style>
