<template>
  <div>
    <Modal :mask-closable="false" v-model.trim="meetingChangeModalStatus" id="meetingModal" width="720">
      <p slot="header" style="color:#2d8cf0;">
        <Icon type="ios-list"></Icon>
        <span>选择会议</span>
      </p>
      <Card v-for="(item, i) in meetingList" :key="i" class="meetingBox">
        <Row>
          <Col span="5">
            <Card :bordered="false" dis-hover>
              <p class="meetingListLeft">{{item.meetingDate}}</p>
              <p class="meetingListLeft">{{item.week}}</p>
            </Card>
          </Col>
          <Col span="19" style="border-left: 1px solid #EEE;">
            <div
              class="meetingLi"
              v-for="(meeting, j) in item.meetings"
              :key="j"
              @click="switchMeeting(meeting.meetingID)"
            >
              <div class="meetingListDiv">
                <span class="meetingListDivTitle">{{meeting.meetingName}}</span>
                <Tag
                  style="margin-left: 20px;"
                  color="#2db7f5"
                  v-if="meeting.meetingID == meetingInfo.meetingID"
                >当前
                </Tag>
                <Tag
                  style="float: right"
                  :color="getStatusObj(meeting.meetingStatus).style"
                >{{getStatusObj(meeting.meetingStatus).str}}
                </Tag>
              </div>
              <div>
                <span class="grey">
                  <Icon type="ios-calendar" size="20"/>
                  <span>{{meeting.meetingTime}}</span>
                </span>
                <span class="grey">
                  <Icon type="ios-contact" size="20"/>
                  <span>{{meeting.creator}}</span>
                </span>
              </div>
              <p class="li-line" v-if="j != item.meetings.length - 1"></p>
            </div>
          </Col>
        </Row>
      </Card>
      <Alert type="warning" show-icon v-if="meetingList==null||meetingList.length == 0">当前会议室没有您可操作的会议
        <template slot="desc">请先添加会议！</template>
      </Alert>
      <div slot="footer">
        <Button type="text" @click="meetingChangeModalStatus=false">关闭</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
export default {
  // 框-会议切换
  name: "modalmeetingchange",
  props: {
    // 切换框的状态
    selMeetingModal: {
      type: Boolean,
      default: false
    },
    // 当前会议室中的会议列表
    meetingList: {
      default: {}
    },
    // 当前操作会议的信息
    meetingInfo: {
      default: {}
    },
    // 会议状态
    getStatusObj: {
      default: {}
    }
  },
  data () {
    return {
      // 弹框状态
      meetingChangeModalStatus: false,
    }
  },
  methods: {
    // 显示弹框
    meetingChangeOpen() {
      this.meetingChangeModalStatus=true;
    },
    // 切换会议
    switchMeeting (meetingID) {
      if (meetingID && meetingID != this.meetingInfo.meetingID) {
        this.meetingChangeModalStatus = false;
        this.$emit("switchMeeting",meetingID);
      }
    },
  },
  watch:{
    // 父级激活
    selMeetingModal:{
      deep:false,
      handler() {
        this.meetingChangeOpen()
      }
    }
  }
};
</script>

<style lang="less">
  #meetingModal {
    .ivu-modal-body {
      height: 600px;
      overflow-y: auto;

      &::-webkit-scrollbar-track {
        background: #eee;
        border-radius: 5px;
      }

      &::-webkit-scrollbar {
        width: 10px;
        height: 10px;
        border-radius: 5px;
      }

      &::-webkit-scrollbar-thumb {
        background: #ccc;
        border-radius: 5px;
      }
      .meetingBox {
        margin: 16px 0;

        &:first-child {
          margin-top: 0;
        }

        &:last-child {
          margin-bottom: 0;
        }

        .meetingListLeft {
          font-size: 16px;
          text-align: center;
          color: #666;
        }

        .meetingLi {
          margin-left: 16px;
          padding: 16px;
          cursor: pointer;
          position: relative;

          &:hover {
            background: #f1f1f1;
          }

          .meetingListDiv {
            margin-bottom: 10px;

            .meetingListDivTitle {
              font-size: 16px;
              color: #666;
              white-space: nowrap;
              text-overflow: ellipsis;
              overflow: hidden;
              max-width: 315px;
              vertical-align: middle;
              display: inline-block;
            }
          }

          .li-line {
            width: 70%;
            border: 1px none #eee;
            border-bottom-style: solid;
            position: absolute;
            bottom: 0;
            left: 15%;
          }
        }

        .grey {
          color: #adadad;
          font-weight: bold;
          display: inline-block;
          width: 180px;

          i {
            margin-right: 5px;
            display: inline-block;
            vertical-align: middle;
          }

          span {
            margin-right: 5px;
            display: inline-block;
            vertical-align: middle;
          }
        }
      }
    }
  }
</style>
