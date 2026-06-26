<template>
  <div>
    <seletUser
      ref="refSeletUser"
      componentType="multiple"
      :modelUserData="modelUserData"
      :selectDelUser="selectDelUser"
      @addPageCon="addPageCon"
      @getUserData="getUsersByDept"
      :isChoosepeople="true"
      :ScrollHeight="483">
    </seletUser>
    <div class="wizardBottom">
      <Button @click="handleSubmit('prev')"
              type="primary">上一步</Button>
      <Button @click="handleSubmit('next')"
              style="float:right;"
              type="primary">下一步</Button>
    </div>
  </div>
  <!-- scrollLoadUser -->
</template>

<script>
import seletUser from "@/components/userSelet-modal/seletUser";
export default {
  components:{
    seletUser
  },
  data(){
    return{
      modelUserData:[],
      selectDelUser:[],
      meetingId :null,  // 会议id

      pageNo:1,
      pageSize:200,
    }
  },
  methods: {
    handleSubmit (num) {
      // 点击下一步执行 保存参会议题人员
      //console.log("点击下一步执行 保存参会议题人员")
      if (num == "prev") {
        // this.$store.commit("setNavigationMeetingId", null);
        //跳转
        this.jumpsToTheSpecifiedLocation(num);
      } else {
        this.nextTopicUserSave(num);
      }
    },
    // 删除人员
    deleteTopicUserIds (userIds,callBack) {
      if (userIds.length == 0) {
        callBack()
        return
      }
      this.$app.post('/navigation/meetingRelatedUser/dels',
        {
          'meetingId': this.meetingId, //会议编号
          'userIds': userIds //人员编号
        }).then(res => {
          if (res.data.code == 0) {
            callBack()
          } else {
            this.$Message.error('删除人员失败!');
          }
        });
    },
    /**点击下一步  添加参加会议人员**/
    nextTopicUserSave (num) {
      let userIds = [];
      
      // 调用子组件方法返回数据
      this.$refs.refSeletUser.emitData((data)=>{
        data.map((item)=>{
          userIds.push(item.id)
        })
      })
      let delIds = [];
      this.selectDelUser.map((item)=>{
        if (userIds.indexOf(item.id) == -1) {
          delIds.push(item.id)
        }
      })

      this.deleteTopicUserIds(delIds,()=>{
        this.$store.commit('changeShowLoading', { status: true, text: "添加人员中" });
        //将会议下是否有与会人员赋值
        this.$app.post('/meeting-appoint/meeting-user/save',
          {
            'meetingId': this.meetingId, //会议编号
            'userIds': userIds.join(',') //人员编号逗号隔开
          }).then(res => {
            this.$store.commit('changeShowLoading', { status: false, text: "" });
            if (res.data.code == 0) {
              //添加成功 会议下人员赋为true
              this.$store.commit("setIsMeetingRelatedUserId", true);
              //跳转
              this.jumpsToTheSpecifiedLocation(num);
            } else {
              this.$Message.error(res.data.msg);
            }
          });
      })


    },
    /**跳转到下一步*/
    jumpsToTheSpecifiedLocation (num) {
      //跳转到指定位置
      let stepTemp = this.$store.state.app.wizardStepNumTemp;
      //console.log(stepTemp,this.stepNum,num)
      if (stepTemp > this.stepNum) {
        //事件监听到父级执行
        this.$emit('submitFun', stepTemp);
      } else {
        //事件监听到父级执行
        this.$emit('submitFun', num);
      }
    },
    /**页面默认初始化所有人员*/
    initPeopleData () {
      this.checkNotAll = false;
      this.$app.post('/meeting-appoint/meeting-user-list?rand=' + Math.random(), {
        'meetingId': this.meetingId, //会议编号
      }).then(res => {
        if (res.data.code == 0) {
          this.selectDelUser = [];
          res.data.data.map((item)=>{
            this.selectDelUser.push({
              id:item.pkid,
              nickname:item.nickname,
            })
          })
        }
      });
    },

    addPageCon(data,searchVal){
      if(data[0].type){
        this.pageNo++
      }else{
        this.pageNo--
      }
      this.getUsersByDept(data,searchVal)
    },


    getUsersByDept(data,searchVal){

      if(data[0].type==undefined){
        this.pageNo=1
        this.modelUserData=[]
      }

      this.checkNotAll = false
      this.leftCheckedLen = 0

      let userData = [];
      let userType = JSON.parse(sessionStorage.getItem("emums")).userType;
      this.$app
        .post("/meeting-appoint/selector-users?a=" + Math.random(), {
          "departmentId": data[0].id,
          "search": searchVal,
          "pageNo":this.pageNo,
          "pageSize":this.pageSize,
          "onlyMeetingServiceUser":false,     // 查询会务人员
          "userTypes": [userType.normal, userType.work, userType.clerk],   // 查询人员类型
        },false,true)
        .then((res) => {
          if (res.data.code == 0) {
            var data={}
            data.total=res.data.data.total
            data.userList=[]
            res.data.data.records.map((item,index)=>{
              data.userList.push({
                nickname:item.nickname,
                id:item.pkid,
                pkid:item.pkid,
                encryptLevel:item.encryptLevel,
                encryptLevelText:item.encryptLevelText,
                disabled: item.userType == 64,    // 临时人员不可选择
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

        }
      })
    },
  },
  created () {
    if (this.$store.state.app.navigationMeetingId != null && this.$store.state.app.navigationMeetingId != "") {
      this.meetingId = this.$store.state.app.navigationMeetingId;
    } else {
      this.meetingId = this.$route.query.meetingId;
    }
    //人员数据初始化加载
    this.initPeopleData();
  },
}
</script>

<style lang="less" scoped>
/deep/.resize-observer{
  display: none;
}
</style>