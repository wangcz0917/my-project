<template>
  <div>
    <meet-select></meet-select>
    <Card shadow="">
      <Row slot="title"
           class="mainHeader">
        <Col span="6">
        <Row type="flex"
             justify="start"
             class="mainHeaderL">
          <Button type="primary"
                  icon="plus"
                  @click="addMeeting"
                  v-if="isCanAdd">预约会议</Button>
          <div v-else>&nbsp;</div>
        </Row>
        </Col>
        <Col span="18">
        <Row type="flex"
             justify="end"
             class="mainHeaderR">
          <!-- 所有会议筛选条件 -->
          <template>

            <DatePicker type="daterange"
                        placeholder="请选择起止时间"
                        format="yyyy-MM-dd"
                        @on-change="setOpenTime"
                        @on-clear="clearAndSearch"
                        style="width: 200px"></DatePicker>

            <Select v-model.trim="meetingStatuses"
                    ref="orderSelect"
                    @on-change="searchList"
                    placeholder="请选择会议状态"
                    clearable
                    style="width: 200px">
              <Option v-for="item of statusList"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"></Option>
            </Select>

            <Input v-model.trim="meetingSearch"
                   placeholder="请输入会议名称查询"
                   @on-change="searchList"
                   clearable
                   style="width: 200px" />
          </template>
        </Row>
        </Col>
      </Row>
      <!--表格-->
      <Row justify="center"
           align="middle"
           class="advanced-router">
        <Table ref="T1"
               :data="tableData1"
               :columns="tableColumns1"
               @on-selection-change="changeChose"
               @on-select-all="selectAll"
               @on-select="getTableChosedValue"
               stripe></Table>

        <!--底部功能栏-->
        <Row class="mainFooter"
             type="flex"
             align="middle"
             justify="center">
          <Col span="8">
          <Row type="flex"
               justify="start"
               class="mainFooterL">
            <Poptip confirm
                    title="是否删除所选会议？"
                    @on-ok="ok"
                    @on-cancel="cancel"
                    placement="top-start">
              <Button type="error"
                      :disabled="endSelectData.length==0"
                      class="meetingListDelete"
                      icon="trash-a">删除</Button>
            </Poptip>
          </Row>
          </Col>
          <Col span="8">
          <Row type="flex"
               justify="center"
               class="mainFooterC">
            <!-- 文字描述 -->
            会议可进行会前准备、会后导出等功能操作，如要进行人员排位请前往会议中控
          </Row>
          </Col>
          <Col span="8">
          <Row type="flex"
               justify="end"
               class="mainFooterR">
            <Page :total="dataTotal"
                  :page-size="pageSize"
                  :current="currentPage"
                  @on-change="changePage"
                  show-sizer
                  @on-page-size-change="changePageSize"
                  :page-size-opts="pageSizeOpts"></Page>
          </Row>
          </Col>
        </Row>

        <!--导出弹框-->
        <Modal :mask-closable="false"
               v-model.trim="exportModal"
               width="420"
               @on-cancel="removeExportValidate">
          <p slot="header">
            <span>请选择要生成导出的内容</span>
          </p>
          <div style="text-align: center">
            <Form ref="exportStep"
                  :model="exportStep"
                  :rules="exportStepRules"
                  :label-width="90"
                  label-position="right">
              <FormItem label="导出内容："
                        prop="exportContent">
                <CheckboxGroup v-model.trim="exportStep.exportContent"
                               style="display: flex; flex-wrap: wrap"
                               @on-change="checkAllGroupChange">
                  <Checkbox :indeterminate="indeterminate"
                            :value="checkAll"
                            @click.prevent.native="handleCheckAll">全选</Checkbox>
                  <Checkbox :label="1"
                            v-if="!judgeJB">签到</Checkbox>
                  <Checkbox :label="2"
                            v-if="!judgeJB">投票</Checkbox>
                  <Checkbox :label="3"
                            v-if="!judgeJB">文件</Checkbox>
                  <Checkbox :label="4"
                            v-if="!judgeJB && isShowVoice">会议记录</Checkbox>
                  <Checkbox :label="5"
                            v-if="!judgeJB && isShowVoice">语音</Checkbox>
                  <Checkbox :label="8"
                            v-if="!judgeJB">电子白板</Checkbox>
                  <Checkbox :label="9"
                            v-if="!judgeJB">会议纪要</Checkbox>
                </CheckboxGroup>
              </FormItem>
            </Form>
          </div>
          <div slot="footer">
            <Button type="text"
                    size="large"
                    @click="removeExportValidate">取消</Button>
            <Button type="primary"
                    size="large"
                    @click="saveExport">确认</Button>
          </div>
        </Modal>

        <Modal title="Title"
               v-model="videoShow"
               :mask-closable="false"
               @on-visible-change="hideAudio">
          <p slot="header">
            <span>查看语音</span>
          </p>
          <div style="display: flex; flex-direction: column; align-items: flex-end">
            <audio class="success"></audio>
            <Input v-model.trim="videoDataSearch"
                   placeholder="请输入要查询的人员名称："
                   @on-change="searchListVideo"
                   clearable
                   style="float: right; width: 200px; top: 0; margin-bottom: 0.5rem">
            <Button slot="append"
                    icon="ios-search"
                    @click="searchListVideo"></Button>
            </Input>
            <Table height="500"
                   :columns="columns1"
                   :data="list"
                   style="width: 100%"></Table>
          </div>
          <!--搜索-->

          <div slot="footer">
            <Page :total="videoNum"
                  :page-size="videoSize"
                  :current="videoPage"
                  @on-page-size-change="changeVideoPage"
                  @on-change="changeVideoPage1"
                  show-sizer></Page>
          </div>
        </Modal>
      </Row>
    </Card>
  </div>
</template>
<script>
import MeetSelect from "@/components/meet-modelsel/meetModeSel";
export default {
  components: {
    MeetSelect,
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data () {
    return {
      isShowVoice:false,
      isCanAdd:false,
      meetingOptions: 0, // 会议列表中选择的项目
      exportPkid: "", //导出的id
      exportMeetingName: "", //导出的会议名称
      exportModal: false, //导出弹框是否显示
      indeterminate: false, //全选控件
      checkAll: false, //全选控件
      exportStep: {
        exportContent: [],
      },
      exportStepRules: {
        exportContent: [
          {
            required: true,
            trigger: "change",
            validator: this.validateExportContent,
          },
        ],
      },
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      meetingSearch: "",
      openTime: "",
      closeTime: "",
      meetingStatuses: null,
      modal_loading: false,
      tableData1: [],
      deleteId: null,
      SelectedDatas: null,
      endSelectData: [],
      allCellSec: false, //表格全选
      judgeJB: false, // 判断是否是简报员
      // 我的会议状态数据
      statusList: [],

      // 表格加载数据动画
      loading: true,

      tableColumns1: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec,
                disabled:
                  this.tableData1.filter(
                    (item) => item.mStatus != 1 && item.mStatus != 5
                  ).length == 0,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec = value;
                  this.endSelectData = [];
                  this.tableData1.forEach((item) => {
                    //如果是禁用无法选择
                    if (item.mStatus != 1 && item.mStatus != 5) {
                      // setTimeout(() => {
                      item._checked = value;
                      // }, 50);
                      if (value) {
                        this.endSelectData.push(item);
                      }
                    }
                  });
                },
              },
            });
          },
          width: 60,
          align: "center",
          render: (h, params) => {
            return h(
              "Tooltip",
              {
                props: {
                  transfer: true,
                  content:
                    params.row.mStatus == 1
                      ? "该会议正在进行中"
                      : "该会议正在预开始",
                  placement: "right",
                  disabled:
                    params.row.mStatus == 1 || params.row.mStatus == 5
                      ? false
                      : true,
                },
              },
              [
                h("Checkbox", {
                  props: {
                    value: params.row._checked,
                    disabled:
                      params.row.mStatus == 1 || params.row.mStatus == 5,
                  },
                  on: {
                    "on-change": (value) => {
                      //与数据双向绑定
                      params.row._checked = value;
                      this.tableData1[params.index]._checked =
                        params.row._checked;
                      if (value) {
                        this.addChose(params.row);
                      } else {
                        this.removeChose(params.row);
                      }
                      let flag = true; //默认全部选中
                      //判断全选
                      this.tableData1.forEach((item) => {
                        if (!item._checked && item.mStatus != 1) {
                          flag = false;
                        }
                      });
                      this.allCellSec = flag;
                    },
                  },
                }),
              ]
            );
          },
        },
        {
          title: "会议名称",
          key: "meetingName",
          minWidth: 300,
          className: 'table-column-overflow',
          sortable: false,
        },
        {
          title: "创建人",
          key: "creatorName",
          minWidth: 120,
          sortable: false,
        },
        {
          title: "发起人",
          key: "originatorName",
          minWidth: 120,
          sortable: false,
        },
        {
          title: "状态",
          key: "mStatus",
          sortable: false,
          width: 150,
          render: (h, params) => {
            const row = params.row;
            let color = "";
            let text = "";
            let mStatus = row.mStatus //会议状态
            let auditStatus = row.auditStatus //审核状态
            let appointStatus = row.appointStatus //预约状态
            // case 0: "审批中"  case 1: "已通过"  case 2: "未通过"  case 3: "已取消"  case '': "无审核"   status = "无"; 审核
            // case 1: "审批中"  case 2: "已通过"  case 3: "未通过"  case 4: "已取消"  case '': "无审核"   status = "无"; 预约
            if (auditStatus === 0 || auditStatus === '0' || appointStatus == 1) { //预约和审核有一个是审批中 会议状态为审批
              mStatus = 9
            }
            if (auditStatus == 2 || appointStatus == 3) { //预约和审核有一个是未通过 会议状态已驳回
              mStatus = 10
            }
            if (auditStatus == 3 || appointStatus == 4) { //预约和审核有一个是已取消 会议状态已取消
              mStatus = 3
            }

            let statusObj = { //s为自行添加的字母 后面数字为状态
              s0: { color: "#82af6f", text: "未开始" },
              s1: { color: "#2d8cf0", text: "进行中" },
              s2: { color: "#abbac3", text: "已结束" },
              s3: { color: "#abbac3", text: "已取消" },
              s4: { color: "#abbac3", text: "禁用" },
              s5: { color: "#FFCC00", text: "预开始" },
              s8: { color: "#abbac3", text: "未启用" },
              s9: { color: "#f90", text: "审批中" },
              s: { color: "#ed3f14", text: "审核拒绝" }
            }
            let showobj;//返回的数字对象集合
            if (statusObj['s' + mStatus]) {
              showobj = statusObj['s' + mStatus]
            } else {
              showobj = statusObj['s']
            }
            return h(
              "Tag",
              {
                props: {
                  type: "border",
                  color: showobj.color,
                },
                style: {
                  cursor: "default",
                },
              },
              showobj.text
            );
          },
        },
        {
          title: "会议时间",
          key: "openTime",
          width: 200,
          sortable: false,
          render: (h, params) => {
            let timeText = params.row.openTime //合并预约会议开始时间及预约会议结束时间
            let closeTime = params.row.closeTime.split(' ')[1]
            return h(
              "div",
              timeText + '~' + closeTime
            );
          }
        },
        // {
        //   title: "创建者",
        //   sortable: false,
        //   width: 120,
        //   render: (h, params) => {
        //     //return h("div",params.row.createUser.nickname)
        //     return h("div", params.row.createName);
        //   },
        // },
        {
          title: "操作",
          key: "action",
          width: 420,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            let meetingPackageStatus = JSON.parse(sessionStorage.getItem("emums")).meetingPackageStatus;
            let that = this;
            const clientType = {
              CLIENT: 0,
              DOORPLATE: 8,
              ELEVATOR: 2,
              ELEVATOR_BIG_SCREEN: 4,
              GUIDE: 11,
              HG_DEVICE: 12,
              PAD: 3,
              PAD_BIG_SCREEN: 5,
              PAD_CONTROL: 9,
              SYSTEM: 1,
              TEA_ROOM: 7,
              TELEVISION: 10,
              WAIT_ROOM: 6,
            };
            var title='下载导出'
            if(params.row.isLoading){
              title='导出..'
            }

            var isDisabled = params.row.mStatus == 1 ? true : false;
            return h("div",
              [
                    h("Button", {
                      props: {
                        type: "success",
                        icon: "edit",
                        size: "small",
                        disabled: this.determineColumn('eidtMeeting', params)
                      },
                      style: {
                        margin: "0 2px",
                      },
                      on: {
                        click: () => {

                          let query = { id: params.row.pkid, meetingTemplateId: params.row.meetingTempId };
                          this.$router.push({
                            name: "meeting_edit",
                            query: query,
                          });
                        },
                      },
                    },'修改'),
                    h("Button", {
                      props: {
                        type: "warning",
                        icon: "android-desktop",
                        size: "small",
                        disabled: this.determineColumn('conferenceControl', params)
                      },
                      style: {
                        margin: "0 2px",
                      },
                      on: {
                        click: () => {
                          let query = { id: params.row.pkid };
                          if (params.row.mStatus == 1) {
                            //重连websocket
                            this.$misc.getSocketInfo(this, (res) => {
                              if (res.code == 0) {
                                this.$store.commit("setServicePath", {
                                  address: res.data.wAddress,
                                  vm: this,
                                });
                              } else {
                                this.$store.commit("setServicePath", {
                                  address: "",
                                  vm: this,
                                });
                              }
                            });
                          }
                          this.$router.push({
                            name: "control-page",
                            query: query,
                          });
                        },
                      },
                    },'中控'),
                    h("Button", {
                      props: {
                        type: "info",
                        icon: "document-text",
                        size: "small",
                        disabled: this.determineColumn('detailMeeting', params)
                      },
                      style: {
                        margin: "0 2px",
                      },
                      on: {
                        click: () => {
                          let emums = JSON.parse(sessionStorage.getItem("emums"));
                          let closeMeeting = this.determineColumn('closeMeeting', params)
                          let resendMeeting = this.determineColumn('resendMeeting', params)
                          let appointId = params.row.appointId
                          let meetingTemplateId = params.row.meetingTemplateId
                          let navigationId = params.row.navigationId
                          let rType = this.setRType()
                          this.$router.push({
                            name: "meeting_detail",
                            query: {
                              meetingId: params.row.pkid,
                              closeMeeting,
                              resendMeeting,
                              appointId,
                              rType,
                              meetingTemplateId,
                              navigationId ,
                              approvalId:params.row.pkid,
                              relationType: emums.WorkflowRelationTypeEnum.MEETING_ID,
                              creatorName:params.row.creatorName,
                              // 跳转列表标识，用于返回的时候跳转到那个列表中
                              jump: "allMeeting",
                            },
                          });
                        },
                      },
                    },'详情'),
                h(
                  "Tooltip",
                  {
                    props: {
                      transfer: true,
                      content: "查看议题",
                      placement: "top",
                    },
                  },
                  [
                    h("Button", {
                      props: {
                        type: "info",
                        icon: "clipboard",
                        size: "small",
                        disabled: this.determineColumn('getTopic', params)
                      },
                      style: {
                        margin: "0 2px",
                        display: "none",
                      },
                      on: {
                        click: () => {
                          let query = { meetingId: params.row.pkid };
                          this.$router.push({
                            name: "topic-list",
                            query: query,
                          });
                        },
                      },
                    },'议题'),
                  ]
                ),

                h("Button", {
                  props: {
                    type: "warning",
                    icon: "gear-a",
                    size: "small",
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {
                      let query = { id: params.row.pkid, meetingTemplateId: params.row.meetingTempId, type:"meeting"};
                      this.$router.push({
                        name: "meetingConfig_edit",
                        query: query,
                      });
                    },
                  },
                },'配置'),

                h(
                  "Tooltip",
                  {
                    props: {
                      transfer: true,
                      content: "查看语音",
                      placement: "top",
                    },
                    style: {
                      verticalAlign:'bottom'
                    }
                  },
                ),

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
                        props: {
                          type: "success",
                          size: "small",
                          disabled: this.determineColumn('resendMeeting', params)
                        },
                        style: {
                          marginBottom: "5px!important",
                          display: 'block'
                        },
                        on: {
                          click: () => {
                            let goBackUrl = this.$route.name;
                            let setRtype = this.setRType()
                            let roomName = this.$store.state.app.meetingRoomName;
                            this.$router.push({
                              name: "wizard-template",
                              query: {
                                roomName,
                                rType: setRtype ? setRtype : null,
                                meetingId: params.row.pkid,
                                isReissueAppoint: true,
                                goBackUrl,
                                meetingTemplateId: params.row.meetingTempId,
                                navigationId: params.row.navigationId,
                                isEdit: true,
                              },
                            });
                          },
                        },
                      }, '重新发起'),
                      h("Button", {
                        props: {
                          type: "error",
                          size: "small",
                          disabled: this.determineColumn('closeMeeting', params)
                        },
                        style: {
                          marginBottom: "5px!important",
                          display: 'block'
                        },
                        on: {
                          click: () => {
                            this.cancelAppoint(params.row.pkid);
                          },
                        },
                      }, '取消会议'),

                      h("Button", {
                        props: {
                          type: "success",
                          size: "small",
                          disabled: this.determineColumn('copyMeeting', params)
                        },
                        style: {
                          display: 'block',
                          marginBottom: "5px!important",
                        },
                        on: {
                          click: () => {
                            this.wizardFun(
                              params.row.pkid,
                              params.row.navigationId,
                              params.row.meetingTempId,
                              this.setRType()
                            );
                          },
                        },
                      }, '复制会议'),

                      h("Button", {
                        props: {
                          type: "info",
                          size: "small",
                          disabled: this.determineColumn('exportMeeting', params),
                        },
                        style: {
                          display: 'block',
                          marginBottom: "5px!important",
                        },
                        on: {
                          click: () => {
                            if (params.row.meetingPackageStatus == meetingPackageStatus.InPackaging) {
                              this.$Message.success("正在生成信息中！");
                              return
                            }
                            this.clickExport(params.row);
                          },
                        },
                      }, '生成导出'),

                      h("Button", {
                        props: {
                          type: "primary",
                          size: "small",
                          disabled: params.row.meetingPackageStatus == meetingPackageStatus.packaged ? false : true,
                          loading: params.row.isLoading?true:false,
                        },
                        style: {
                          display: 'block',
                          marginBottom: "5px!important",
                        },
                        class: {
                          "isLoadingStyle": true,
                        },
                        on: {
                          click: () => {
                            this.downloadExport(params.row);
                          },
                        },
                      }, title),

                      h("Button", {
                          props: {
                            type: "warning",
                            size: "small",
                          },
                          style: {
                            display: 'block'
                          },
                          on: {
                            click: () => {
                              this.meetingMinutes(params.row.pkid)
                            },
                          },
                        }, '会议纪要'),

                    ])
                  ])
                ]),
              ]);
          },
        },
      ],

      videoDataSearch: "", //语音列表中的搜索框的内容
      videoShow: false, //语音列表显示

      columns1: [
        {
          title: "姓名",
          key: "nickname",
          render: (h, params) => {
            return h("div", params.row.user.nickname);
          },
        },
        {
          title: "开始时间",
          key: "createTime",
          render: (h, params) => {
            return h("div", params.row.createTime);
          },
        },
        {
          title: "语音回顾",
          key: "address",
          render: (h, params) => {
            if (params.row.voicePath == "") {
              return h("div", "无音频内容");
            } else {
              return h("div", [
                h(
                  "Tooltip",
                  {
                    props: {
                      transfer: true,
                      content: "播放音频",
                      placement: "top",
                    },
                  },
                  [
                    h("Button", {
                      class: {
                        'addressBox': true
                      },
                      props: {
                        type: "success",
                        icon: "play",
                        size: "small",
                        shape: "circle",
                      },
                      style: {
                        lineHeight: "23px",
                        margin: "0 2px",
                        display:
                          params.row.videoShowT == true ? "block" : "none",
                        // display:this.$_has('M_Meeting_Update')?'inline-block':'none'
                      },
                      on: {
                        click: () => {
                          this.playVideo(params.row.voicePath, params.row.pkid);
                        },
                      },
                    }),
                  ]
                ),
                h(
                  "Tooltip",
                  {
                    props: {
                      transfer: true,
                      content: "暂停播放",
                      placement: "top",
                    },
                  },
                  [
                    h("Button", {
                      class: {
                        'addressBox': true
                      },
                      props: {
                        type: "error",
                        icon: "stop",
                        size: "small",
                        shape: "circle",
                      },
                      style: {
                        lineHeight: "23px",
                        margin: "0 2px",
                        display:
                          params.row.videoShowT == true ? "none" : "block",
                        // display:this.$_has('M_Meeting_Update')?'inline-block':'none'
                      },
                      on: {
                        click: () => {
                          // this.playVideo(params.row.voicePath)
                          this.stopVideo(params.row.pkid);
                        },
                      },
                    }),
                  ]
                ),
              ]);
            }
          },
        },
      ],

      list: [],
      videoGame: null,
      videoPage: 1,
      videoSize: 10,
      videoNum: 0,
    };
  },
  mounted () {
    // 判断简报人员的身份以及内容判断的调整
    this.$store.commit("judgeJB");
    this.judgeJB = this.$store.state.app.judgeJB;
    var that=this


    // 将vue中的刷新当前页面数据方法赋值给window
    window.refreshCurrentPageData = this.refreshCurrentPageData;
    // 将vue中的方法赋值给window
    window.getMeAuditList = this.getMeAuditList;

  },
  created () {
    let enums = JSON.parse(sessionStorage.getItem("emums"));
    // 得到预约状态
    for (let key in enums.meetingStatus) {
      let name = "";
      let sort = "";
      switch (key) {
        case "notStarted":
          name = "未开始";
          sort = 1;
          break;
        case "progress":
          name = "进行中";
          sort = 2;
          break;
        case "ended":
          name = "已结束";
          sort = 3;
        break;
        case "SHZ":
          name = "审批中";
          sort = 4;
          break;
        case "SHJJ":
          name = "审批拒绝";
          sort = 5;
        break;
        case "canceled":
          name = "已取消";
          sort = 6;
        break;

      }
      if (name) {
        this.statusList.push({
          value: enums.meetingStatus[key],
          label: name,
          sort :sort
        });

      }
    }


    this.statusList.sort(function(a, b) {
      return a.sort - b.sort; // 升序
    });

    // 重新获取数据
    this.dataList();
    if (this.$misc.getSecrecySystem()) {
      var data = {
        title: "会议密级",
        key: "encryptLevel",
        minWidth: 85,
        sortable: false,
        render: (h, params) => {
          var encryptLevel = params.row.encryptLevel;
          var encryptLevelName=''
          this.$store.commit("judgeMeetLevel", {vm:this,encryptLevel:encryptLevel,callback:(name)=>{
            encryptLevelName=name
          }} );
          return h("div", encryptLevelName);
        },
      };
      this.tableColumns1.splice(2, 0, data);
    }
    this.setEntrance();
    this.getConfigurationData();
  },
  methods: {
    // 获取配置数据
    getConfigurationData() {
      var param={}
      let tenantId = localStorage.getItem("tenantId");
      param.businessConfigList=[{
        businessId: tenantId,
        configNos: [
          this.$store.state.configNos.tenantonfigNos.enable_speech_recognition,
        ]
      }]
      this.$app.post("/config", param).then(res => {
          var businessConfigList=res.data.data.businessConfigList 
          if (res.data.code == 0 && businessConfigList.length>0) {
            businessConfigList.map((item)=>{
              switch (item.configNo) {
                // 是否开启文件加密
                case this.$store.state.configNos.tenantonfigNos.enable_speech_recognition:
                  this.isShowVoice = Number(item.configValue) != 0;
                  break;

                default:
                  break;
              }
            })
          }
        })
    },
    // 设置是否有预约按钮权限
    setEntrance(){
      this.isCanAdd = false;
      // 枚举对象
      let emums = JSON.parse(sessionStorage.getItem('emums'));
      // 判断是否是超级管理员
      if (sessionStorage.getItem("userType") == emums.userType.superManager) {
        this.isCanAdd = true;
        return
      }
      this.$app
        .post("/permissionInfo")
        .then((res)=>{
          if (!res.data.data.menus) {
            return
          }
          // for (let i = 0; i < res.data.data.menus.length; i++) {
            res.data.data.permissions.forEach((item)=>{
              this.showPageCon(item)
              // if(item.children){
              //   item.children.forEach((items)=>{
              //     this.showPageCon(items)
              //   })
              // }

            })
          // }
        })
    },

    showPageCon(item){
      // console.log(item.code)
      switch (item) {
        case "meeting:appointment:list":
          this.isCanAdd = true;
          break;

        default:
          break;
      }
    },
    // 所有表头操作按钮根据权限显示函数
    determineColumn (key, params) {

      //  0: "未开始（审核通过）1:  "进行中" 2: "已结束" 3: "已取消" 4: "禁用" 5: "预开始" 8: "未启用" 9: "审批中" 10: "已驳回"
      var isSelf = false //判断审核人是否是本人
      var isSelfT = false //判断审核人或发起人或创建人是否是本人
      let setUserId = sessionStorage.getItem("setUserId");
      let isAdmin = this.$_isAdmin() //是否是超级管理员
      if (params.row.originator == setUserId || params.row.creator == setUserId || params.row.currentAuditUserId == setUserId || isAdmin) {
        isSelfT = true
      }
      if (params.row.currentAuditUserId == setUserId || isAdmin) {
        isSelf = true
      }
      // let statusObj={ //s为自行添加的字母 后面数字为状态
      //       s0:{color:"#82af6f",text:"未开始"},
      //       s1:{color:"#2d8cf0",text:"进行中"},
      //       s2:{color:"#abbac3",text:"已结束"},
      //       s3:{color:"#abbac3",text:"已取消"},
      //       s4:{color:"#abbac3",text:"禁用"},
      //       s5:{color:"#FFCC00",text:"预开始"},
      //       s8:{color:"#abbac3",text:"未启用"},
      //       s9:{color:"#f90",text:"审批中"},
      //       s:{color:"#ed3f14",text:"审核拒绝"}
      //     }

      const enumerateColumn = {
        // 提前开始会议 （未开始）审核通过
        // 'advanceRun':params.row.mStatus == 0 ? "inline-block" : "none",
        'advanceRun': true,
        // 提前结束会议（进行中）审核通过
        // 'advanceStop':params.row.mStatus == 1 ? "inline-block" : "none",
        'advanceStop': true,
        // 会议中控 不做处理
        'conferenceControl': false,
        // 修改会议 （未开始、已结束）审核通过
        'eidtMeeting': params.row.mStatus == 0 || params.row.mStatus == 2 ? false : true,
        // 查看议题  不做处理
        'getTopic': true,
        // 会议导出 (已结束) 审核通过
        'exportMeeting': params.row.mStatus == 2 ? false : true,
        // 复制会议（已开始、已结束）审核通过
        'copyMeeting': params.row.mStatus == 1 || params.row.mStatus == 2 ? false : true,
        // 查看语音 (全局变量控制、审批中状态不显示)
        'getVoice': params.row.mStatus == 9 ? true : false,
        // 会议审核 （审核审批中）只能是审核人
        'auditMeeting': params.row.mStatus == 9 && isSelf ? false : true,
        // 审核记录 不做处理
        'auditRecord': false,
        // 会议详情 不做处理
        'detailMetting': false,
        // 取消会议 （审核审批中）只能是创建人或发起人或审核人
        'closeMeeting': params.row.mStatus == 9 && isSelfT ? false : true,
        // 重新发起 （已取消、拒绝）只能是创建人或发起人或审核人
        'resendMeeting': (params.row.mStatus == 3 || params.row.mStatus == 10) && isSelfT ? false : true,
      }
      return enumerateColumn[key]
    },
    // 取消预约
    cancelAppoint (id) {
      this.$app.post("/meeting/updateMStatus", { meetingId:id, meetingStatus: this.$store.state.app.enums.meetingStatus.canceled } ).then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("取消成功");
          // 获取会议列表数据
          this.dataList();
          // 设备接入枚举
          const clientType = this.$store.state.app.enums.clientType;
          // 通知预约门牌,变更审批
          this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
            "modifyApproval",
            "",
            this.$store.state.app.meetingRoomNo,
            null,
            null,
            null,
            [clientType.DOORPLATE],
            "Allow"
          );
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    // 刷新当前页面数据
    refreshCurrentPageData () {
      // 获取会议列表数据
      this.dataList();
    },
    // 下载导出文件
    downloadExport(row){
      // console.log(this.tableData1,row.pkid)
      this.tableData1.forEach((item)=>{
        if(item.pkid == row.pkid){
          item.isLoading = true
        }
      })
      this.$app.post("/meeting/meetingPackageDownload", {
        meetingId: row.pkid,
      }).then(async (res) => {
        if (res.data.code == 0) {
          this.$Message.success("正在导出会议文件");
          // 创建一个隐藏的 <a> 标签
          const link = document.createElement('a');
          link.href = res.data.data? res.data.data: res.data.msg;
          link.download = row.meetingName + ".zip";    // 设置下载文件的名称
          document.body.appendChild(link); // 将 <a> 标签添加到 DOM 中
          link.click(); // 触发点击事件
          document.body.removeChild(link); // 移除 <a> 标签
          setTimeout(() => {
            this.tableData1.forEach((item)=>{
              if(item.pkid == row.pkid){
                item.isLoading = false
              }
            })
          }, 3000);
        } else{
          this.$Message.error(res.data.msg);
        }
      });
    },
    //点击导出事件
    clickExport (row) {
      // 取消所有选中的内容
      this.$refs["exportStep"].resetFields();
      this.exportModal = true;
      // 初始化选中的状态值
      this.indeterminate = false;
      this.checkAll = false;
      this.exportPkid = row.pkid;
      this.exportMeetingName = row.meetingName;
    },
    // 清空导出表单验证，关闭模态框
    removeExportValidate () {
      this.exportModal = false;
      this.$refs["exportStep"].resetFields();
    },
    //选择内容确认导出
    saveExport () {
      this.$refs.exportStep.validate((valid) => {
        if (valid) {
          this.meetingExport(
            this.exportPkid,
            this.exportMeetingName,
            this.exportStep.exportContent.join(",")
          );
          this.exportModal = false;
        }
      });
    },
    //全选点击事件
    handleCheckAll () {
      if (this.indeterminate) {
        this.checkAll = false;
      } else {
        this.checkAll = !this.checkAll;
      }
      this.indeterminate = false;

      if (this.checkAll) {
        if (this.judgeJB) {
          this.exportStep.exportContent = [5];
        } else {
          if (this.isShowVoice) {
            this.exportStep.exportContent = [1, 2, 3, 4, 5 , 8, 9];
          } else{
            this.exportStep.exportContent = [1, 2, 3, 8, 9];
          }
        }
      } else {
        this.exportStep.exportContent = [];
      }
    },
    //单击复选框事件
    checkAllGroupChange (data) {
      // 选项数量
      var optionCount = 7;
      // 判断身份是否是简报员
      if (this.judgeJB) {
        // 是则只有一个语音的选项数量
        optionCount = 1;
      } else {
        // 有五个选项数量签到、投票、文件、会议记录、电子白板
        optionCount = 7;
      }
      // 判断选中的数量
      if (data.length === optionCount) {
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
    //选择导出的内容验证
    validateExportContent (rule, value, callback) {
      if (value == "") {
        return callback(new Error("请选择导出的内容"));
      } else {
        return callback();
      }
    },
    addChose (data) {
      //选项发生变化的时候使用
      this.endSelectData.push(data);
    },
    removeChose (data) {
      // if(data.pkid == this.endSelectDatad)
      this.endSelectData.forEach((item, index) => {
        if (item.pkid == data.pkid) {
          this.endSelectData.splice(index, 1);
        }
      });
    },
    changeChose (data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },

    // 获取音频数据并且渲染为列表
    openVideoList (data) {
      this.videoMeetingId = data.pkid;
      // var search=this.videoDataSearch;
      this.videoShow = true;
      // 获取语音的数据
      this.getVideoData();
    },

    changeVideoPage (page) {
      this.videoSize = page;
      // 获取语音的数据
      this.getVideoData();
    },

    changeVideoPage1 (page) {
      this.videoPage = page;
      // 获取语音的数据
      this.getVideoData();
    },

    // 获取语音的数据
    getVideoData () {
      this.$app
        .post("/voice/meetingVoices", {
          meetingId: this.videoMeetingId,
          search: this.videoDataSearch,
          pageNo: this.videoPage,
          pageSize: this.videoSize,
        })
        .then((res) => {
          if (res.data.code == 0) {
            if (this.videoGame != null) {
              this.videoGame.pause();
            }
            for (var i = 0; i < res.data.data.records.length; i++) {
              res.data.data.records[i].videoShowT = true;
            }

            this.list = res.data.data.records;
            this.videoNum = res.data.data.total;
          }
        });
    },

    // 关闭弹框时关闭语音
    hideAudio () {
      if (this.videoGame != null) {
        this.videoGame.pause();
      }
    },

    // 开始播放音频
    playVideo (url, id) {
      for (var i = 0; i < this.list.length; i++) {
        if (this.list[i].videoShowT == false) {
          this.videoGame.pause();
          this.list[i].videoShowT = true;
        }
        if (this.list[i].pkid == id) {
          this.list[i].videoShowT = false;
        }
      }
      this.videoGame = new Audio(ajaxUrl + url);
      this.videoGame.play();
    },

    stopVideo (id) {
      for (var i = 0; i < this.list.length; i++) {
        if (this.list[i].pkid == id) {
          this.list[i].videoShowT = true;
        }
      }
      this.videoGame.pause();
    },

    dataList () {
      let meetingStatuses = [];
      if (this.meetingStatuses !== null && this.meetingStatuses !== undefined) {
        meetingStatuses.push(this.meetingStatuses);
      }
      this.$app
        .post("/meeting/page", {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          meetingSearch: this.meetingSearch,
          meetingStatuses: meetingStatuses,
          openTime: (this.openTime =="" ? '' : this.openTime),
          endTime: (this.closeTime =="" ? '' : this.closeTime),
          roomNo: this.getMeetingRoomNo,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.endSelectData = [];
            this.SelectedDatas = [];
            this.dataTotal = res.data.data.total;
            this.tableData1 = res.data.data.records;
            this.tableData1.forEach((item) => {
              this.$set(item, "_checked", false);
              this.$set(item, "isLoading", false);
            });
            this.allCellSec = false;

            Window.meetlingListPageTableData = this.tableData1;
            /*this.tableData1.forEach(item=>{
                            //进行中的会议不能勾选
                            if(item.mStatus == 1){
                                this.$set(item,"_disabled",true)
                            }
                        });*/
          }
        });
    },
    // 删除会议
    removeMeeting (delIds) {
      this.$app.post("/meeting/delete", {
        deleteId: delIds,
      }).then((res) => {
        this.$store.commit('changeShowLoading', { status: false, text: "" });
        if (res.data.code == 0) {
          setTimeout(() => {
            this.$Message.success("删除成功");
            // 获取会议列表数据
            this.dataList();
          }, 1000);
          const clientType = this.$store.state.app.enums.clientType;
          //通知门牌、候会室
          this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
            "meetingReload",
            "",
            this.$store.state.app.meetingRoomNo,
            null,
            null,
            null,
            [clientType.DOORPLATE, clientType.WAIT_ROOM,clientType.WAIT_SCREEN],
            "Allow"
          );

          //通知导览屏
          this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
            "meetingReload",
            "",
            null,
            null,
            null,
            null,
            [clientType.GUIDE],
            "Allow"
          );
        } else {
          setTimeout(() => {
            this.$Message.error(res.data.msg);
          }, 1000);
        }
      });
    },

    //选择删除
    ok () {
      let delIds = "";
      if (this.endSelectData == null) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
      for (let i = 0; i < this.endSelectData.length; i++) {
        delIds += this.endSelectData[i].pkid + ",";
      }
      if (delIds.length > 0) {
        delIds = delIds.substring(0, delIds.length - 1);
        this.$store.commit('changeShowLoading', { status: true, text: "正在删除中" });
        // 删除会议
        this.removeMeeting(delIds);
      } else {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
    },
    //删除取消
    cancel () {
      this.endSelectData = [];
      this.SelectedDatas = null;
      this.dataList();
    },
    //搜索
    searchList () {
      this.currentPage = 1;
      // 防抖函数  获取会议列表数据
      this.$misc.debounce(this.dataList);
    },
    // 视频人员搜索
    searchListVideo () {
      this.videoPage = 1;
      this.getVideoData();
    },
    //翻页
    changePage (page) {
      this.currentPage = page;
      // 获取会议列表数据
      this.dataList();
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage != 1) {
        return
      }
      // 获取会议列表数据
      this.dataList();
    },
    //添加
    addMeeting () {
      this.$router.push({
        name: "addMeeting",
        query: {
          startTime: "",
          endTime: "",
          isEdit: true,
          add: true,
          roomNo: localStorage.meetingRoomNo,
          roomId: localStorage.meetingRoomId,
        },
      });
    },
    getTableChosedValue (selection, row) {
      //当多选的时候有变化的时候调用该方法
      this.selectall = false;
      this.SelectedDatas = selection;
    },
    selectAll (selection) {
      //全选
      this.selectall = true;
      this.SelectedDatas = selection;
    },
    setOpenTime: function (openTime) {
      if (openTime.length == 2) {
        this.openTime = openTime[0];
        if (typeof openTime[1] == "undefined") {
          this.closeTime = "";
        } else {
          this.closeTime = openTime[1];
        }
      }
      this.searchList();
    },
    //清空日期
    clearAndSearch () {
      this.openTime = "";

      this.searchList();
    },
    meetingExport (meetingId, meetingName, exportContent) {

      this.$app.post("/meeting/meetingPackage", {
        meetingId: meetingId,
        exportContent: exportContent,
      }).then((res) => {
        if (res.data.code == 0) {
          let meetingPackageStatus = JSON.parse(sessionStorage.getItem("emums")).meetingPackageStatus;
          this.tableData1.map((item)=>{
            if (item.pkid == meetingId) {
              item.meetingPackageStatus = meetingPackageStatus.InPackaging;
            }
          })
          this.$Message.success(res.data.msg);
        } else{
          this.$Message.error(res.data.msg);
        }
      });
    },
    // 复制会议
    wizardFun (templateMeetingId, navigationId, meetingTemplateId, rType) {
      this.$store.commit("setNavigationMeetingId", null);
      this.$store.commit("setNavigationId", navigationId);
      let goBackUrl = this.$route.name;
      let query = {
        templateMeetingId: templateMeetingId,
        navigationId: navigationId,
        meetingTemplateId: meetingTemplateId,
        isCopy: true,
        roomName:this.setRName(),
        goBackUrl,
        rType,
      };

      this.$router.push({
        name: "wizard-template",
        query: query,
      });
    },
    setRName () {
      let roomName = ""
      let roomList = this.$store.state.app.meetingRoomList
      let thisRoomNo = this.$store.state.app.meetingRoomNo
      roomList.forEach(item => {
        if (item.roomNo == thisRoomNo) {
          roomName = item.roomName
        }
      })
      return roomName
    },
    // 进入会议纪要
    meetingMinutes(id){
      let query = {
        "meetingId":id,
        "router":"meeting-list"
      }
      this.$router.push({
        name: "meeting_minutes",
        query: query,
      });
    },
    // 取会议室状态函数 rType
    setRType () {
      let rType = ""
      let roomList = this.$store.state.app.meetingRoomList
      let thisRoomNo = this.$store.state.app.meetingRoomNo
      roomList.forEach(item => {
        if (item.roomNo == thisRoomNo) {
          rType = item.rType
        }
      })
      return rType
    },
  },
};
</script>
<style lang="less" scoped>

/deep/.isLoadingStyle{
  .ivu-icon{
    line-height: 20px;
  }
}
// .advanced-router,
.addressBox {
  :global(.ivu-icon) {
    line-height: 23px;
    text-align: center;
  }
  :global(.dropdownIcon) {
    width: 24px;
    height: 24px;
    border-radius: 100%;
    line-height: 20px;
    :global(.ivu-icon) {
      line-height: 16px;
      text-align: center;
    }
  }
  :global(.dropdownIcon2) {
    :global(button) {
      width: 85px;
      margin: 2px 0 !important;
    }
  }
}
.meetingListDelete{
  :global(.ivu-icon) {
    line-height: 16px !important;
  }
}
.mainHeaderR {
  :globle(div) {
    width: 200px;
  }
}
.mainHeaderL {
  .promitText {
    margin-left: 10px;
  }
  .goAuidtList {
    line-height: 22px;
  }
}
</style>
