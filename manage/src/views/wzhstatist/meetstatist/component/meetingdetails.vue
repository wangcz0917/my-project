<style lang="less" scoped>
</style>

<template>
    <!-- 弹出的内容 -->
    <div class="modelContent">
        <Modal
            v-model="modal1"
            @on-ok="remarkBol=false"
            @on-cancel="remarkBol=false"
            footer-hide width="610"
            :styles="{top: '28%'}">
            <p style="font-size: 16px; color: #333;" slot="header">会议详情</p>
            <div class="meetingBox">
                <Row class="meetingRow" align="top">
                    <Col span="12"><p>会议时间：</p></Col>
                </Row>
                <Row class="contentRow">
                    <Col span="12"><p>{{meetingDetail.meetingOpenDate}}</p></Col>
                </Row>
            </div>
            <div class="meetingAttend">
                <p class="titleTxt">出席人员：</p>
                <p class="peopleTxt">{{meetingDetail.signInUserList ? meetingDetail.signInUserList.join(",") || '暂无人员': '暂无人员'}}</p>
            </div>
            <div class="meetingAbsent">
                <p class="titleTxt">缺席人员：</p>
                <p class="peopleTxt">{{meetingDetail.absentUserList ? meetingDetail.absentUserList.join(",") || '暂无人员': '暂无人员'}}</p>
            </div>
            <div class="meetingLeave">
              <p class="titleTxt">请假人员：</p>
              <p  class="peopleTxt">{{meetingDetail.askOffUserList ? meetingDetail.askOffUserList.join(",") || '暂无人员': '暂无人员'}}</p>
            </div>
        </Modal>
    </div>
</template>

<script>
export default {
    props: {
        modal: false,
        meetingDetail: null
    },
    data() {
        return {
            modal1: false
        }
    },
    computed: {
        computeModal() {
            return this.modal;
        },
        // 监听弹框关闭
        computedModal1() {
            return this.modal1;
        }
    },
    watch: {
        //  监听弹框开启信息
        'modal': function(val) {
            this.modal1=val;
        },
        // 监听弹框关闭，上传弹框状态
        'modal1': function(val) {
            this.$emit('upModal',val);
        }
    },
}
</script>
<style lang="less" scoped>
.meetingBox{
    .meetingRow p{
        height:35px; font-size: 14px; color: #666
    }
    .contentRow p{
        height:30px; font-size: 14px; color: #333
    }
}
  .titleTxt{
      height:15px; font-size: 14px; color: #666; margin-top: 32px;
  }
  .peopleTxt {
      font-size: 14px; color: #333; width: 561px; margin-top: 18px;
  }
</style>

