<template>
  <div class="detailPage">
    <!--详情内容页  -->
    <detailModal class="detail"
                 :meetingData="detailData"
                 :voteData="voteData?voteData:[]"
                 :themeData="themeData?themeData:[]"
                 :meetingId="$route.query.meetingId+''" />
    <div class="btnList">

      <Button type="success"
              icon="android-checkbox-outline"
              @click="aduitClick"
              v-if="auditStatus">审核</Button>
      <Button type="success"
              icon="refresh"
              @click="resendMeetingFc"
              v-if="resendMeeting">重新发起</Button>
      <Button type="error"
              icon="power"
              v-if="closeMeeting"
              @click="cancelAppoint">取消会议</Button>
      <Button class="goBack"
              @click="goBackPage()">返回</Button>
    </div>
    <!--  -->
    <Modal v-model="auditModal"
           title="审批"
           :mask-closable="false">
      <div class="modal-content">
        <Form ref="formItem"
              :model="formItem"
              :rules="ruleValidate"
              :label-width="80">
          <FormItem label="审核结果："
                    prop="auditStatus">
            <RadioGroup v-model="formItem.auditStatus">
              <Radio :label="1">通过</Radio>
              <Radio :label="2">不通过</Radio>
            </RadioGroup>
          </FormItem>
          <FormItem label="备注："
                    prop="auditRemark">
            <Input v-model.trim="formItem.auditRemark"
                   type="textarea"
                   :autosize="{ minRows: 5 }"
                   placeholder="请输入审核备注"></Input>
          </FormItem>
        </Form>
      </div>
      <div slot="footer">
        <Button type="text"
                @click="auditModal = false">取消</Button>
        <Button type="primary"
                :loading="auditLoading"
                @click="auditModalConfirm">确定</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
import detailModal from '../../components/detail-modal/index.vue';
export default {
  components: {
    detailModal
  },
  data () {
    return {
      themeData: [],//审核信息
      voteData: [],//投票信息
      detailData: {},//会议信息
      actionUrl: ajaxUrl,
      collapseValue: "", //默认展开第一个
      // 是否显示取消重启按钮
      closeMeeting: false,
      resendMeeting: false,
      //
      auditModal: false,
      ruleValidate: {
        auditRemark: [
          { required: true, message: "请输入备注", trigger: "blur" },
          { validator: this.$misc.validateEmoji, trigger: "blur" },
        ]
      },
      formItem: {
        auditStatus: 1,
        auditRemark: "",
        meetingId: ""
      },
      auditLoading: false,
      auditStatus: false,
    }
  },
  created () {
    this.getDetailData(this.getAllNodeList)
  },
  methods: {
    auditStautus (status) {
      switch (status) {
        case 0:
          return {
            status: "待审批",
            color: "#ff9900"
          }
          break
        case 2:
          return {
            status: "未通过",
            color: "#d15b47"
          }
          break
        case 3:
          return {
            status: "已取消",
            color: "#abbac3"
          }
          break
        case 1:
          return {
            status: "已通过",
            color: "#82af6f"
          }
          break
        default:
          return {
            status: "无",
            color: "#abbac3"
          }
      }
    },
    // 重新发起
    resendMeetingFc () {
      let goBackUrl = this.$route.name;
      let setRtype = this.$route.query["rType"];
      this.$router.push({
        name: "wizard-template",
        query: {
          roomName: this.detailData.roomName,
          rType: setRtype ? setRtype : null,
          meetingId: this.$route.query.meetingId,
          isReissueAppoint: true,
          goBackUrl,
          meetingTemplateId: this.$route.query.meetingTemplateId,
          navigationId: this.$route.query.navigationId,
          isEdit: true,
        },
      });
    },
    // 返回上一页面数据
    goBackPage() {
      // 获取跳转的标识
      let jump = this.$route.query.jump;
      let value = this.$route.query.value;
      // 判断标识是否有效
      if (jump) {
        // 有效跳转到会议列表中传入对应的标识
        this.$router.push({
          name: "meeting-list",
          query: {
            // 跳转列表标识，用于返回的时候跳转到那个列表中
            jump: jump,
          },
        });
      } else if(value){
        this.$router.push({
          name: "home_index",
          query: {
            value: value,
          },
        });
      } else {
        // 无效则返回上一页面数据
        this.$router.go(-1);
      }
    },
    // 取消预约
    cancelAppoint () {
      this.$app.post("/meeting/updateMStatus", { meetingId:this.$route.query.meetingId, meetingStatus: this.$store.state.app.enums.meetingStatus.canceled,} ).then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("取消成功");
          if (this.meetingOptions == 0) {
            // 获取会议列表数据
            this.dataList();
          } else if (this.meetingOptions == 1) {
            // 我的预约获取数据
            this.getmeOrderList();
          }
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
          this.$router.back()
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    aduitClick () {
      this.formItem.auditStatus = 1
      this.$refs.formItem.resetFields()
      this.formItem.meetingId = this.$route.query.meetingId
      this.auditModal = true
    },
    getDetailData (callBack) {
      let that = this
      this.closeMeeting = (this.$route.query.closeMeeting == "true" || this.$route.query.closeMeeting == true) ? false : true
      this.resendMeeting = (this.$route.query.resendMeeting == "true" || this.$route.query.resendMeeting == true) ? false : true
      this.$app.post("/navigation/vote/list", { meetingId: this.$route.query.meetingId })
        .then(res => {
          if (res.data.code == 0) {
            that.voteData = res.data.data;
          } else {
            that.$Message.error(res.data.msg);
          }
        });
      this.$app
        .post("/meeting/audit/detail", {
          meetingId: this.$route.query.meetingId,
          isPower: this.$route.query.isPower
        })
        .then(res => {
          if (res.data.code == 0) {
            that.detailData = res.data.data
            let userIds = [];

            userIds.push(that.detailData.creator);
            userIds.push(that.detailData.originator);
            
            that.$misc.getUserListLevel(that,userIds,(res)=>{
              res.data.map((item)=>{
                if (item.id == that.detailData.originator) {
                  that.detailData.originatorName += "(" + item.encryptLevelText + ")";
                }

                if (item.id == that.detailData.creator) {
                  that.detailData.createName += "(" + item.encryptLevelText + ")";
                }
              })
            })
            if (callBack) {
              callBack();
            }
            
          } else {
            this.$Message.error("出现错误")
          }
        })
    },
    auditModalConfirm () {
      let that = this
      this.$refs.formItem.validate(valid => {
        if (valid) {
          this.auditLoading = true
          this.$app.post("/meeting/appoint/audit", this.formItem).then(res => {
            if (res.data.code == 0) {
              this.getDetailData()
              //发送websocket命令
              {
                let clientTypeEnum = this.$store.state.app.enums.clientType

                //审核结果
                let auditResultStatus = this.formItem.auditStatus
                //审核的会议id
                let auditMeetingId = this.formItem.meetingId

                //通知导览屏
                let guideCommandData = {
                  auditResultStatus: auditResultStatus,
                  auditMeetingId: auditMeetingId
                }
                this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                  "meetingAudit",
                  guideCommandData,
                  null,
                  null,
                  null,
                  null,
                  [clientTypeEnum.GUIDE],
                  "Allow"
                )

                that.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                  "refreshData",
                  null,
                  that.$store.state.app.meetingRoomNo,
                  null,
                  null,
                  null,
                  null,
                  "Allow"
                );

                // 筛选获取当前会议室中审核人员数据id集合
                var auditUserIds =
                  that.$store.state.app.meetingRoomList.filter(function (
                    value,
                    index,
                    array
                  ) {
                    // 判断数据中的会议id与当前选则的会议id一致
                    return value.id === that.$store.state.app.meetingRoomId;
                  })[0].auditUserIds;
                // 获取当前用户id
                var userId = parseInt(sessionStorage.getItem("setUserId"));
                // 发送的数据
                var data = {
                  auditUserIds: auditUserIds.concat(res.data.data),
                  meetingId: this.formItem.meetingId,
                };
                // console.log(data.auditUserIds, "审核会议的创建人员与发起人员数据");
                // 审核过通知其他审核人刷新列表
                that.$_commSocket.sendTo_Meeting_Nodes_Users_VisitorUser_Client(
                  "afterTheAudit",
                  data,
                  null,
                  null,
                  null,
                  userId,
                  [clientTypeEnum.SYSTEM]
                );
              }

              this.$Message.success("审批成功")
              this.auditLoading = false
              this.auditModal = false
            } else {
              this.$Message.error(res.data.msg)
            }
          })
        }
      })
    },
  }
}
</script>

<style lang="less" scoped>
.detailPage {
  height: 100%;
  position: relative;
  // padding-bottom: 70px;
  :global(.ivu-select-dropdown) {
    width: 50px;
    margin: auto;
    top: -190px !important;
    // left: 50%;
    // transform: translateX(25px);
    .downBtnBox {
      min-width: 50px;
      width: 50px;
      button {
        margin: 2px 0px;
      }
    }
  }

  & > .detail {
    height: 100%;
    overflow: auto;
  }
  & > .btnList {
    position: absolute;
    bottom: 16px;
    right: 18px;
    padding: 0;
    width: 100%;
    text-align: right;
    & > .ivu-dropdown {
      width: 100px;
      text-align: center;
      background-color: #2d8cf0;
      border-color: #2d8cf0;
      padding: 6px 15px;
      font-size: 12px;
      border-radius: 4px;
      border: 1px solid transparent;
      vertical-align: top;
      :global(a) {
        color: #fff !important;
        .ivu-icon {
          margin-right: 5px;
        }
      }
    }
    & > button {
      width: 100px;
      margin-left: 20px;
    }
    // &>.goBack{
    //   width: 70px;
    // }
  }
  // display: flex;
}
.msgList {
  width: 100%;
  border-bottom: 1px solid #f3f3f3;
  padding: 0 15px;
}
.msgList /deep/ .ivu-form-item-label {
  font-size: 16px;
  font-weight: bold;
  color: #343434;
  min-width: 110px;
}
.msgList /deep/ .ivu-form-item-content {
  font-size: 16px;
  line-height: 20px;
  margin-left: 0 !important;
}
.msgCard /deep/ .ivu-card-body {
  padding: 0;
}
.msgList /deep/ .ivu-form-item {
  margin-bottom: 0;
  height: 50px;
  border-bottom: 1px solid #f4f4f4;
  display: flex;
  align-items: center;
}
.joinPeople /deep/ .ivu-form-item-label {
  min-width: 110px;
}
.joinPeople /deep/ .ivu-form-item-content {
  line-height: normal;
}
.formSpan {
  display: inline-block;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  overflow: hidden;
  /*! autoprefixer: off */
  -webkit-box-orient: vertical;
  /*! autoprefixer: on */
  word-break: break-all;
  width: 100%;
}
.cardTitle {
  font-size: 16px;
  color: #2097f3;
  display: flex;
  align-items: center;
}

.leftCard {
  width: 50%;
  .leftTopCard {
    height: 51%;
  }
  .leftBottomCard {
    height: 49%;
    .auditBox {
      height: 85%;
      overflow-y: auto;
    }
  }
}
.leftBottomCard /deep/ .ivu-card-body {
  height: 87%;
}

.rightCard {
  width: 50%;
  margin-left: 15px;
  .labelTitle {
    width: 110px;
    margin-left: 17px;
    height: 50px;
    display: block;
    line-height: 50px;
    border-bottom: 1px solid #f4f4f4;
    width: 100%;
  }
}
.rightCard /deep/ .ivu-card-body {
  height: 93%;
  overflow-y: auto;
}
.collapse {
  margin-bottom: 0;
  padding-bottom: 15px;
  .fileList {
    padding: 10px 0;
    display: flex;
    align-items: center;
    border-bottom: 1px solid #f4f4f4;
  }
  .fileList:last-child {
    border-bottom: none;
  }
}
.collapse /deep/ .ivu-collapse-content > .ivu-collapse-content-box {
  padding: 0;
}
.collapse /deep/ .ivu-collapse-header {
  font-size: 16px;
  background: #ecf1f5;
  color: #343434;
  font-weight: bold;
  height: 50px;
  line-height: 50px;
}
.collapse /deep/ .ivu-collapse > .ivu-collapse-item > .ivu-collapse-header > i {
  position: absolute;
  top: 50%;
  left: 15px;
  transform: translateY(-50%);
}
.collapse
  /deep/
  .ivu-collapse
  > .ivu-collapse-item.ivu-collapse-item-active
  > .ivu-collapse-header
  > i {
  transform: translateY(-50%) rotate(90deg);
}
.collapse /deep/ .ivu-collapse {
  border: none;
}
</style>
