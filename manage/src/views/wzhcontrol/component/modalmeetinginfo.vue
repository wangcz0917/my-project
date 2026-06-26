<template>
  <div>
    <Modal :mask-closable="false" v-model.trim="meetingInfoStatus" width="800">
      <p slot="header" style="color: #2d8cf0">
        <Icon type="information-circled"></Icon>
        <span>会议详情</span>
      </p>
      <div id="divMeetingInfo">
        <div
          id="divMeetingInfoStatus"
          :style="{
            'background-color': getStatusObj(meetingInfo.meetingStatus).style,
          }"
        >
          {{ getStatusObj(meetingInfo.meetingStatus).str }}
          <span
            :style="{
              'background-color': getStatusObj(meetingInfo.meetingStatus).style,
            }"
          ></span>
        </div>
        <div id="divMeetingInfoName" :title="meetingInfo.meetingName">
          {{ formatTxtLen(meetingInfo.meetingName, 25) + setEncryptLevelText(meetingInfo.encryptLevel) }}
        </div>
        <div id="divMeetingInfoTime">
          <span>
            <span>会议时间：</span>
            {{ meetingInfo.meetingTime }}
          </span>
          <span>
            <span>创建者：</span>
            {{ meetingInfo.creator }}
          </span>
        </div>
        <div id="divMeetingInfoTopicBox" class="scrollStyle">
          <!-- 第一层循环 -->
          <div
            class="divMeetingInfoTopicLi"
            v-for="(topicEn, index) in meetingInfo.topics"
            :key="topicEn.topicID"
            :data-topicid="topicEn.topicID"
          >
            <div class="divMeetingInfoTopicLiTitle" @click="toggleDatumBox">
              <span>No.{{ index + 1 }}</span>
              <span class="topicName" :title="topicEn.topicName">{{
                topicEn.topicName
              }}</span>
              <span
                @click="topicStatusClick($event,index)"
                :data-status="topicEn.topicStatus"
                class="topicStatus"
                :style="{
                  'background-color': getTopicStatusObj(topicEn.topicStatus)
                    .style,
                }"
                v-if="leastUnit == 'topic'"
              >
                {{ getTopicStatusObj(topicEn.topicStatus).str }}
                <!--<Icon type="arrow-down-b"></Icon>-->
              </span>
              <div class="topicStatusDiv">
                <li
                  class="topicStatus"
                  style="background: #19be6b"
                  @click="changeStatus('unstart', topicEn, index)"
                  data-style="label-success"
                >
                  未开始
                </li>
                <li
                  class="topicStatus"
                  style="background: rgb(241, 101, 67)"
                  @click="changeStatus('process', topicEn, index)"
                  data-style="label-danger"
                >
                  进行中
                </li>
                <li
                  class="topicStatus"
                  style="background: rgb(160, 160, 160)"
                  @click="changeStatus('end', topicEn, index)"
                  data-style="label-danger"
                >
                  已结束
                </li>
              </div>
            </div>
            <!-- 第二层循环 -->
            <div class="divMeetingInfoTopicDatumBox" style="overflow: visible">
              <div
                class="upFileBtn"
                @click="toAddDatumPage(meetingInfo.meetingID, topicEn.topicID)"
              >
                <img src="@/images/add.png" style="vertical-align: middle" />
              </div>
              <div
                class="topicDatumLi"
                v-for="(datumEn, j) in topicEn.topicDatums"
                :key="j"
              >
                <div :class="'topicDatumName' + (isClickFile?' topicDatumNameCursor': '')" :title="datumEn.datumTitle" @click="goFilePage(datumEn)">
                  <img :src="getImgSrc(datumEn)" />
                  {{ datumEn.datumTitle }}
                </div>
                <div>
                  <a
                    href="javascript:void(0);"
                    @click="downloadDatum(datumEn.datumId, datumEn.datumTitle)"
                    title="下载资料"
                    v-show="isLimitOptDownload(datumEn.fileFormatLimitOperate)"
                  >
                    <Icon
                      type="android-download"
                      color="#1e89e5"
                      size="24"
                    ></Icon>
                  </a>
                  <Poptip
                    placement="left"
                    confirm
                    title="请确认是否删除该资料吗？"
                    @on-ok="
                      deleteDatum(
                        datumEn.meetingDatumId,
                        topicEn.topicDatums,
                        topicEn.topicID
                      )
                    "
                  >
                    <a href="javascript:void(0);" title="删除资料">
                      <Icon type="trash-a" color="#dd5a43" size="24"></Icon>
                    </a>
                  </Poptip>
                </div>
              </div>
              <div class="noData" v-if="topicEn.topicDatums.length == 0">
                该议题无会议资料
              </div>
            </div>
          </div>
          <Alert type="warning" show-icon v-if="meetingInfo.topics.length == 0"
            >当前会议无议题
            <template slot="desc">请先添加议题！</template>
          </Alert>
        </div>
        <div id="divMeetingInfoAddTopic">
          <div @click="toAddTopicPage()">
            <i class="fa fa-pencil-square-o"></i>&nbsp;添加议题
          </div>
        </div>
      </div>
      <div slot="footer">
        <Button type="text" @click="meetingInfoStatus = false">关闭</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
export default {
  // 框-会议信息
  name: "modalMeetingInfo",
  props: {
    // 弹框状态
    meetingInfoModal: {
      type: Boolean,
      default: false,
    },
    // 会议状态
    getStatusObj: {
      default: {},
    },
    // 会议信息
    meetingInfo: {
      default: {},
    },
    // 最小单位
    leastUnit:{
      type:String,
      default:""
    },
    // 当前进行中的议题id
    topicId:{
      type:String,
      default:""
    }
  },
  computed:{
    isLimitOptDownload(){
      let emums = JSON.parse(sessionStorage.getItem('emums'));
      return ((fileFormatLimitOperate)=>{
        if (this.isFileEncrypt) {
          return false;
        }
        //访问限制
        let limitOpt = parseInt(fileFormatLimitOperate);
        //判断是否不能下载
        return ((emums.fileFormatLimitOpt.DOWNLOAD & limitOpt) == emums.fileFormatLimitOpt.DOWNLOAD);
      })
    },
    // 已选人员
    personList() {
      return this.$store.state.app.ControlCenter
        ? this.$store.state.app.ControlCenter.persons || []
        : [];
    },
    setEncryptLevelText(){
      return val =>{
        var encryptLevel = val;
        var encryptLevelName=''
        this.$store.commit("judgeMeetLevel", {vm:this,encryptLevel:encryptLevel,callback:(name)=>{
          encryptLevelName=name
        }} );
        return encryptLevelName? " (" + encryptLevelName + ")" : "";
      }
    },
  },
  data() {
    return {
      // 弹框状态
      meetingInfoStatus: false,
      oldStatus:0, //议题原状态
      isClickFile:false,    // 是否可以点击文件跳转修改
      isFileEncrypt:false,      // 是否开启文件加密
    };
  },
  mounted() {
    //点击其他地方关闭切换议题状态提示框
    $(window).click(() => {
      $(".topicStatusDiv").hide();
    });
  },
  methods: {
    getConfigList(meetingID) {
      var param={}
      param.businessConfigList=[{
        businessId: meetingID,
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
    // 跳转到修改资料页面
    goFilePage(datumEn){
      if (!this.isClickFile) {
        return;
      }
      let query = {
        meetingID: datumEn.meetingId,
        topicID: this.topicId,
        meetingDatumId: datumEn.meetingDatumId,
        catalogueId: datumEn.catalogueId,
        folderId: datumEn.catalogueId,
        type: "control",
      };
      this.$router.push({
        name: "file_edit",
        query: query
      });
    },
    // 显示弹框
    meetingInfoOpen() {
      this.meetingInfoStatus = true;
    },
    // 截取文本长度
    formatTxtLen(txt, num) {
      txt = txt || "";
      num = num || 0;
      return txt.length > num ? txt.substring(0, num) + "..." : txt;
    },
    // 折叠议题资料
    toggleDatumBox(e) {
      $(e.currentTarget).next(".divMeetingInfoTopicDatumBox").slideToggle();
    },
    // 议题状态切换
    topicStatusClick(event,index) {
      event.stopPropagation();
      this.oldStatus = event.target.dataset.status
      let statusDiv = $(".topicStatusDiv")[index]; //获取当前状态框
      $(statusDiv).css("display") == "none"
        ? $(statusDiv).show()
        : $(statusDiv).hide();
    },
    // 议题状态
    getTopicStatusObj(status) {
      let statusObj = {
        str: "已结束",
        style: "#a0a0a0",
      };

      if (status == 1) {
        statusObj = {
          str: "未开始",
          style: "#47cb89",
        };
      } else if (status == 2) {
        statusObj = {
          str: "进行中",
          style: "#f16543",
        };
      } else if (status == 3) {
        if (this.leastUnit == "topic") {
          statusObj = {
            str: "未开始",
            style: "#47cb89",
          };
        } else{
          statusObj = {
            str: "正常",
            style: "#47cb89",
          };
        }
      }

      return statusObj;
    },
    // 增加议题
    toAddTopicPage() {
      this.$router.push({ name: "topic-list" });
    },
    // 增加文件
    toAddDatumPage(meetingID, topicID) {
      this.$router.push({
        name: "files-list",
        query: {
          meetingID: meetingID,
          topicID: topicID,
        },
      });
    },

    // 改变议题状态
    changeStatus(status, topicEn, index) {
      event.stopPropagation();
      let that = this;
      let statusDiv = $(".topicStatusDiv")[index]; //获取当前状态框
      if (status === "unstart") {
        topicEn.topicStatus = 1;
      } else if (status === "process") {
        // 进行中切换进行中
        if(this.oldStatus == 2){
          this.$Message.info("状态未改变");
          $(statusDiv).hide();
           return 
        }
        for (let item of this.meetingInfo.topics) {
          if (item.topicStatus === 2) item.topicStatus = 0;
        }
        topicEn.topicStatus = 2;
      } else {
        topicEn.topicStatus = 0;
      }
      $(statusDiv).hide();

      // 请求
      var formData = new FormData();
      formData.append("status", topicEn.topicStatus);
      formData.append("topicId", topicEn.topicID);
      this.$app.post("meetingTopic/changeTopicStauts", formData).then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("修改成功");
          // this.topicId = topicEn.topicID;
          // 议题模式下重新刷新布局
          if(this.leastUnit == "topic"){
            that.$store.state.app.ControlCenter.switchMeeting(that.meetingInfo.meetingID);
          } else if (status === "process") { //判断是否是修改的进行中状态
            // 会议模式下议题切换之后刷新布局，以进行中的议题为第一个
            that.$store.state.app.ControlCenter.switchMeeting(that.meetingInfo.meetingID);
          }
          const clientType = this.$store.state.app.enums.clientType;

          let userIds = [];
          this.personList.map((item)=>{
            userIds.push(item.userID);
          })
          setTimeout(() => {
            // 通知客户端、PAD、茶水间、候会室
            this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
              "topicStart", 
              {
                meetingId: this.meetingInfo.meetingID,
                topicId: topicEn.topicID,
                topicStatus: topicEn.topicStatus,
              },
              [
                {
                  rooms: null,
                  meetings: [this.meetingInfo.meetingID],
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
                  users: userIds,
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
          }, 1000);
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    // 文件格式图片路径
    getImgSrc(datumEn) {
      try {
        return require("../../../images/index/" +
          datumEn.fileExt.toLowerCase() +
          ".png");
      } catch (e) {
        //未知文件
        return require("../../../images/file.png");
      }
    },
    // 下载资料
    downloadDatum(datumID, name) {
      this.$app
        .getFiles(
          "/file/download",
          { datumId: datumID, meetingId: this.meetingInfo.meetingID },
          name
        )
        .then(() => {});
    },
    // 删除资料
    deleteDatum(meetingDatumID, datumList, topicID) {
      this.$app
        .post("/meetingDatum/deleteDatum", { deleteId: meetingDatumID })
        .then((response) => {
          if (response.data.code == 0) {
            for (let i = datumList.length - 1; i >= 0; i--) {
              if (datumList[i].meetingDatumID == meetingDatumID) {
                datumList.splice(i, 1);
              }
            }
            this.$store.state.app.ControlCenter.message("删除成功！", 0);
            // this.meetingInfoStatus = false;
            this.$emit("deleteDatum");
            const clientType = this.$store.state.app.enums.clientType;
            // 通知客户端
            this.$_commSocket.sendTo_Meeting_Client(
              "datumDel",
              {
                topicId: topicID,
                delIds:meetingDatumID,
                fileIds:[],
                topicIds:[],
                isDownload:false,
                meetingId:this.meetingID
              },
              this.meetingID,
              [
                clientType.ELEVATOR,
                clientType.ELEVATOR_BIG_SCREEN,
                clientType.PAD_BIG_SCREEN,
                clientType.PAD,
              ]
            );
          } else {
            this.$store.state.app.ControlCenter.message("删除失败！", 1);
          }
        });
    },
  },
  watch: {
    // 父级激活
    meetingInfoModal: {
      deep: false,
      handler() {
        this.meetingInfoOpen();
      },
    },
    meetingInfo:{
      immediate: true, // 很重要！！
      deep:true,
      handler(val, oldVal) {
        if (val) {
          let userId = sessionStorage.getItem("setUserId");
          this.isClickFile = userId == this.$_isSpecialRole().CONFERENCE_COORDINATOR || this.meetingInfo.creatorId || userId == this.meetingInfo.originator;
          this.getConfigList(this.meetingInfo.meetingID);
        }
      }
    }
  },
};
</script>

<style lang="less" scoped>
  .topicDatumNameCursor{
    cursor: pointer;
  }
</style>
