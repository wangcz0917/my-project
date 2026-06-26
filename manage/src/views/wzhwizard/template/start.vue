<template>
  <div class="h100">
    <div class="h100 startCard">
      <Card class="h100" shadow style="width:100%" v-if="meetingTemplates.length>0">
        <p style="height:4em; line-height:3em; font-size:1.4em; text-align:center;"> 请选择会议模板 </p>
        <Row  justify="space-between">
          <Col
            :xs="24"
            :sm="24"
            :md="24"
            :lg="12"
            v-for="(meetingTemplate, index) in meetingTemplates"
            :key="index"
            class="list"
          >
            <div class="meetingTemplate">
              <div class="content">
                <img :src="meetingTemplate.iconPath" :onerror="errorImg" alt style="width:95px;height:95px;flex-shrink: 0;">
                <div class="content-text">
                  <div class="content-text-title">
                    {{meetingTemplate.name}}
                  </div>
                  <p style="height:2em; line-height:2.5em; color:#999;"> 该模板创建会议流程包含以下功能： </p>
                  <div class="content-text-list">
                    <li v-for="(item,index) in meetingTemplate.navigationSettings" :key="index">{{item.navigationItemName}}</li>
                  </div>
                </div>
              </div>
              <div
                class="btn"
                @click="wizardFun(meetingTemplate.relMeetingId,meetingTemplate.meetingNavigationId,meetingTemplate.pkid,meetingTemplate)"
              >
                <Icon type="android-arrow-dropright-circle" color="rgba(32,151,243,1)" size="29"></Icon>
                <p>选择模板</p>
              </div>
            </div>
          </Col>
        </Row>
      </Card>
      <div v-else class="h100 noDataBox ivu-card ivu-card-dis-hover ivu-card-shadow">
        <img class="noDataImg" src="../../../images/defaultImg.png">
        <p class="noDataBoxTitle">当前没有可选的会议模板</p>
        <p class="noDataBoxTitle1">There is currently no optional meeting template</p>
        <Button type="primary" @click="toCreateTem">创建一个新模板</Button>
      </div>
    </div>
  </div>
</template>

<script>

export default {
  data() {
    return {
      meetingTemplates: Array,
      errorImg: 'this.src="' + require("../../../images/errorImg1.png") + '"'
    };
  },
  methods: {
    toCreateTem() {
      //跳转到选择向导里面
      this.$store.state.app.meetingRoomId=this.$route.query.roomId

      this.$misc.editCurrBoardRoom(this, this.$route.query.roomId, this.$route.query.roomNo, (res) => {
        this.$store.commit("setMeetingRoomId", res.data.pkid);
        this.$store.commit("setMeetingRoomNo", res.data.roomNo);
        this.$router.push({
          name: "meeting-template"
        });
      })
      //跳转到选择向导里面
      // this.$router.push({ name: "wizard-navigation-start" });
    },
    wizardFun(templateMeetingId, navigationId, meetingTemplateId,templateData) {
      let that = this;
      that.$store.commit("setNavigationMeetingId", null);
      that.$store.commit("setNavigationId", navigationId);
      let startT = that.$route.query.startTime
      let endT = that.$route.query.endTime

      let query = {
        templateMeetingId: templateMeetingId,
        navigationId: navigationId,
        meetingTemplateId: meetingTemplateId,
        startTime: startT,
        endTime: endT,
        add: true,
        roomNo: that.$route.query.roomNo
      };

      //修改当前操作的会议室
      // that.$misc.editCurrBoardRoom(that, that.$route.query.roomId, that.$route.query.roomNo, (res) => {
      //   if(res.code == 0){
          if(templateData.name=="普通会议"){
            query['rType']=1
          }
          let goBackUrl = this.$route.name
          query['goBackUrl']=goBackUrl

          that.$store.commit("setMeetingRoomId", that.$route.query.roomId);
          that.$store.commit("setMeetingRoomNo", that.$route.query.roomNo);
          //重新获取websocket地址
          // that.$misc.getSocketInfo(that, res => {
          //   if(res.code == 0){
          //     that.$store.commit("setServicePath", {address:res.data.wAddress,vm:that});
          //   }
          //   else{
          //     // that.$store.commit("setServicePath", "") ;
          //     that.$store.commit("setServicePath", {address:"",vm:that});
          //   }
          //   // that.$store.commit("toggleReload",{vm:that,fn:()=>{
          //   //   //如果是在终端切换会议室 也要刷新数据，强制将id改为0
          //   //   if(that.$route.query.id){
          //   //     that.$route.query.id = 0;
          //   //   }
          //   // }});
       
          // });


          that.$router.push({
            name: "wizard-template",
            query: query
          });

      //   }
      //   else{
      //     console.error("修改当前会议室失败");
      //   }
      // });

    }
  },
  computed: {
    userImgUrl() {
      return this.$store.state.app.userImgUrl;
    },
  },
  created() {
    let roomNo = "";
    this.$route.query.roomNo? roomNo = this.$route.query.roomNo : roomNo = this.$store.state.app.meetingRoomNo;
    this.$app.post("/meeting-appoint/meeting-template/list", {}).then(res => {
      let meetingTemplates = res.data.data;
      let navigationIds = [];
      if (meetingTemplates) {
        for (var j = 0, len = meetingTemplates.length; j < len; j++) {
          meetingTemplates[j].iconPath =
            this.userImgUrl + meetingTemplates[j].iconPath;

          navigationIds.push(meetingTemplates[j].meetingNavigationId);
        }

        this.meetingTemplates = meetingTemplates;
      }

      // this.$app.post("/navigation/list", { navigationIds:navigationIds }).then(res => {
      //   if (res.data.code == 0) {
      //     navigationIds.forEach((list,index)=>{
      //       res.data.data.forEach((item)=>{
      //         if (item.pkid == list) {
      //           meetingTemplates[index].itemArray = item.navigationSettings.sort((b1, b2)=>{
      //             return b1.navigationItemId - b2.navigationItemId
      //           })
      //         }
      //       })
      //     })

      //     console.log(meetingTemplates)
      //     this.meetingTemplates = meetingTemplates;
      //   }
      // })
    });
  }
};
</script>
<style lang="less">
@media (min-width: 735px) {
  .meetingTemplate {
    margin-right: 0px !important;
  }
}
@media (min-width: 1200px) {
  .list:nth-child(2n + 1) {
    .meetingTemplate {
      margin-right: 10px !important;
    }
  }
  .list:nth-child(2n) {
    .meetingTemplate {
      margin-left: 10px !important;
    }
  }
}

.meetingTemplate {
  min-width: 500px;
  height: 143px;
  margin-bottom: 20px;
  margin-right: 20px;
  position: relative;
  background: #fff;
  border-radius: 4px;
  font-size: 14px;
  position: relative;
  transition: all 0.2s ease-in-out;
  border: 1px solid #dddee1;
  border-color: #e9eaec;
  display: flex;
  .content {
    width: 80%;
    height: 100%;
    display: flex;
    align-items: center;
    img {
      width: 95px;
      height: auto;
      margin-left: 29px;
    }
    &-text {
      margin-left: 23px;
      width: 500px;
      &-title {
        font-size: 16px;
        font-family: MicrosoftYaHei-Bold;
        font-weight: bold;
        color: rgba(73, 80, 96, 1);
        span {
          width: 45px;
          height: 20px;
          background: rgba(32, 151, 243, 1);
          color: #fff;
          font-size: 12px;
          display: inline-block;
          text-align: center;
          line-height: 20px;
          border-radius: 3px;
          margin-right: 9px;
        }
      }
      &-list {
        display: flex;
        align-items: center;
        flex-wrap: wrap;
        justify-content: start;
        padding-left: 3px;
        margin-top: 5px;
        li {
          margin-right: 20px;
          font-size: 14px;
          color: rgba(139, 144, 152, 1);
        }
      }
    }
  }
  .btn {
    width: 20%;
    display: flex;
    justify-content: center;
    align-items: center;
    flex-direction: column;
    cursor: pointer;
    &::before {
      content: "";
      position: absolute;
      right: 20%;
      top: 0;
      width: 1px;
      height: 143px;
      background: #efeff0;
    }
    p {
      font-size: 14px;
      color: rgba(32, 151, 243, 1);
      margin-top: 15px;
    }
  }
}
</style>
<style lang="less" scoped>
.startCard /deep/ .ivu-card-body {
  height: 100%;
  overflow-y: auto;
  // &::-webkit-scrollbar {
  //   width: 13px;
  //   height: 13px;
  // }

  /*定义滚动条轨道 内阴影+圆角*/

  // &::-webkit-scrollbar-track {
  //   border-radius: 8px;
  //   background-color: #ffffff;
  // }

  // /*定义滑块 内阴影+圆角*/

  // &::-webkit-scrollbar-thumb {
  //   border-radius: 8px;
  //   background-color: #d6d6d6;
  // }
}
.noDataBox {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  .noDataBoxTitle {
    font-size: 30px;
  }
  .noDataBoxTitle1 {
    font-size: 14px;
    color: #abaaaa;
    margin-bottom: 15px;
  }
}
</style>
