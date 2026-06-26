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

<template>
  <div style="overflow-x: auto;">
    <Row type="flex" justify="space-between">
      <Card shadow style="width:100%">
      <Col
        :xs="24"
        :sm="24"
        :md="24"
        :lg="12"
        v-for="(navigation, index) in navigations"
        :key="index"
        class="list"
      >
        <div class="meetingTemplate">
          <div class="content">
            <img :src="navigation.imgUrl" :onerror="defaultImg" alt>
            <div class="content-text">
              <div class="content-text-title">
                {{navigation.navName}}
              </div>
              <div class="content-text-list">
                <li v-for="(item,index) in navigation.navigationSettings" :key="index">{{item.navigationItemName}}</li>
              </div>
            </div>
          </div>
          <div class="btn" @click="wizardFun(navigation.pkid)">
            <Icon type="android-arrow-dropright-circle" color="rgba(32,151,243,1)" size="29"></Icon>
            <p>开始向导</p>
          </div>
        </div>
      </Col>
      </Card>
    </Row>
  </div>
</template>

<script>
export default {
  data() {
    return {
      navigations: Array,
      defaultImg: 'this.src="' + require("../../../images/errorImg1.png") + '"',
    };
  },
  computed: {
    userImgUrl() {
      return this.$store.state.app.userImgUrl;
    },
  },
  methods: {
    wizardFun(e) {
      this.$store.commit("setNavigationMeetingId", null);
      this.$store.commit("setMeetingTemplateId", null);

      let query = { navigationId: e };
      this.$router.push({
        name: "wizard-navigation",
        query: query
      });
    }
  },
  created() {
    this.$app.post("/navigation/list", {}).then(res => {
      this.navigations = res.data.data;
      this.navigations.forEach((item)=>{
        item.navigationSettings = item.navigationSettings.filter(item => item.navigationItemName !== "人员排座");
        item.navigationSettings.sort((b1, b2)=>{
          return b1.navigationItemId - b2.navigationItemId
        })
      })

      if(this.navigations){
        for(var j = 0,len = this.navigations.length; j < len; j++){
          this.navigations[j].imgUrl = this.userImgUrl + this.navigations[j].imgUrl;
        }
      }


    });
  }
};
</script>
