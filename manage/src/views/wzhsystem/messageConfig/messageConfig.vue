<template>
  <div class="base-config styleChanges">
    <!-- 阿里云短消息配置 -->
    <AlibabaCloudShortMessage></AlibabaCloudShortMessage>
    <!-- 阿里云语音消息配置 -->
    <AlibabaCloudVoice></AlibabaCloudVoice>
    <!-- 邮件消息配置 -->
    <MailMessage></MailMessage>
  </div>
</template>

<script>
import AlibabaCloudShortMessage from "../configComponents/AlibabaCloudShortMessage";
import AlibabaCloudVoice from "../configComponents/AlibabaCloudVoice";
import MailMessage from "../configComponents/MailMessage";

export default {
  components: {
    AlibabaCloudShortMessage,
    AlibabaCloudVoice,
    MailMessage
  },
  data() {
    return {

    };
  },
  mounted(){
  },
  methods: {
    
  },
  created() {

  }
};
</script>
<style lang="less">
.base-config.styleChanges {
  display: flex;
  flex-shrink: 0;
  flex-wrap: wrap;

  & > div {
    margin-top: 0px !important;
    display: flex;
    width: 50%;
    align-items: center;
    justify-content: space-evenly;
    margin: 5px 0;

    & > div {
      width: 100%;
    }

    & .ivu-card-body>div{
      min-height: 34px !important;
      height: auto !important;
    }
  }

  .alone {
    width: 100%;
    display: block;
  }

  .ivu-card {
    border-radius: 1px;
  }
}

</style>
